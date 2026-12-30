package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.PlaceAim;
import com.claudemod.mind.Job;
import com.claudemod.mind.Tools;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Set;
import java.util.function.IntConsumer;
import java.util.function.Predicate;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Setting a block down: the click that makes it stand as he was told, from where his crosshair can be on what it's set against. */
final class Place implements Move {
    static final Act ACT = new Act("place", "Set a block from your pack down. Your body goes to where it can reach the spot. Into the cell you stand in: you jump and set it under you, if there's room over you.",
        "{\"type\":\"object\",\"properties\":{\"item\":{\"type\":\"string\",\"description\":\"the block; to have it stand a certain way, as in /setblock: oak_stairs[facing=east,half=top], candle[candles=3]\"},\"at\":{\"type\":\"string\",\"description\":\"x y z; left out: beside you, wherever there's room\"}," + Order.SAYS + "},\"required\":[\"item\"]}",
        (m, in) -> {
            BlockPos q = Tools.xyz(Tools.str(in, "at")); if (q == null && in.has("at")) return "failed: `at` is a spot, like 12 64 -30.";
            String[] w = Tools.str(in, "item").split("(?=\\[)", 2); String n = w[0].trim(); ResourceLocation id = ResourceLocation.tryParse(n.toLowerCase(java.util.Locale.ROOT).replace(' ', '_')); int slot = slot(m.g, s -> Stacks.is(s, n)); var own = id == null ? net.minecraft.world.level.block.Blocks.AIR : hangs(BuiltInRegistries.BLOCK.get(id), w.length == 1 ? "" : w[1]);
            if (!((id != null && BuiltInRegistries.ITEM.get(id) instanceof BlockItem i ? i : own.asItem() instanceof BlockItem i ? i : slot < 0 ? null : m.g.getInventory().getItem(slot).getItem()) instanceof BlockItem b)) return "failed: " + w[0] + " isn't a block, nor is anything on you that's called so. What isn't one, `use` is for.";
            BlockPos p = q != null ? q : Station.room(m.g, new ItemStack(b)); if (p == null) return "failed: there's no room beside you to set " + w[0] + " down.";
            boolean its = own.asItem() == b && (own != b.getBlock() || !BuiltInRegistries.ITEM.getKey(b).equals(id)); /* (wall_torch, oak_wall_sign, redstone_wire: a name only the block has, and looks give him that) */ if (w.length == 1) return new Place(p, b, s -> !its || s.is(own), w[0]).called(its ? null : n).said();
            try { var r = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), BuiltInRegistries.BLOCK.getKey(its ? own : b.getBlock()) + w[1], false); Predicate<BlockState> is = s -> (!its || s.is(own)) && r.properties().entrySet().stream().allMatch(e -> s.hasProperty(e.getKey()) && s.getValue(e.getKey()).equals(e.getValue())); Place put = new Place(p, b, s -> is.test(s) || PlaceAim.growsInto(s, r.blockState()), w[0] + w[1]); put.all = is; return put.called(its ? null : n).said(); }
            catch (CommandSyntaxException e) { return "failed: " + e.getMessage(); }
        });

    /** One item, two blocks: a torch that stands has no facing, one that hangs has. Told which way, he means the one that can face it. */
    private static net.minecraft.world.level.block.Block hangs(net.minecraft.world.level.block.Block b, String how) { return !how.contains("facing=") || b.getStateDefinition().getProperty("facing") != null ? b : BuiltInRegistries.BLOCK.stream().filter(x -> x.asItem() == b.asItem() && x.getStateDefinition().getProperty("facing") != null).findFirst().orElse(b); }

    private BlockPos at, /** Where he sees that: a ship's cells lie elsewhere. */ shown; private FarSight.Ship ship; private final BlockItem item; private final Predicate<BlockState> ok; private final String what; private final boolean foot; private Predicate<BlockState> all = s -> true; private Walk walk; private int how, jumps, leans; private BlockPos cell;
    /** opens: something beside that cell opens under a click, so he crouches for a click on it; known once he's near. any (false only where crouching makes a difference): how it comes out from that will do, though upright it would have come out another way he'd take too; it won't while there may be a spot for the other, on foot. */
    private Boolean opens; private boolean any = true, /** Crouched it never comes out as told: so he clicks standing up, whatever that block does with it. */ stands;
    Place(BlockPos at, BlockItem item, Predicate<BlockState> ok, String what) { this(at, item, ok, what, false); }
    /** ok: how it's to stand. foot: he gets to it with nothing broken and nothing else set down. */
    Place(BlockPos at, BlockItem item, Predicate<BlockState> ok, String what, boolean foot) { this.foot = foot; this.at = shown = at; this.item = item; this.ok = ok; this.what = what; }

    /** What's against a block going there by that click, asked of the game as the click asks it. "": nothing of its own. */
    static String stops(ClaudeEntity g, InteractionHand hand, BlockHitResult on) {
        if (on.getType() != HitResult.Type.BLOCK || !(g.getItemInHand(hand).getItem() instanceof BlockItem i)) return ""; var by = i.updatePlacementContext(new net.minecraft.world.item.context.BlockPlaceContext(g, hand, g.getItemInHand(hand), on)); if (by == null) return "";
        BlockPos p = by.getClickedPos(); BlockState there = g.level().getBlockState(p); String spot = " " + Job.xyz(FarSight.shown(g, p)) + ", where it would go"; if (!there.canBeReplaced(by)) return Way.name(there) + " is at" + spot;
        if (!by.canPlace()) return "something is in the way at" + spot; /* (a mod's own no: a wall beside a ship) */ BlockState as = i.getBlock().getStateForPlacement(by); if (as == null || !as.canSurvive(g.level(), p)) return "it doesn't hold at" + spot + ", by the game's own rule for it"; var size = net.minecraft.world.phys.shapes.CollisionContext.of(g);
        return g.level().isUnobstructed(as, p, size) ? "" : g.level().getEntities((Entity) null, as.getCollisionShape(g.level(), p, size).bounds().move(p)).stream().filter(e -> e.blocksBuilding && !e.isRemoved()).findFirst().map(e -> e == g ? "you stand" : e.getName().getString() + " stands").orElse("somebody stands") + " in the way at" + spot;
    }
    /** Only one of that name: an item's id fits all of its kind, what a stack bears (its wood, its colour) that one. */
    private Place called(String name) { called = name; return this; }
    private String called;
    /** What was in that cell before his click, and what he clicked. */ private BlockState was; private BlockHitResult on;
    /** It may go on a ship. */ Place said() { said = true; return this; } private boolean said;
    /** It goes on the ship he sees there, when more of that lies round the spot than of the land. (Which of the two it became he hears.) */
    private void aboard(ClaudeEntity g) {
        if (ship == null && g.tickCount % 20 != 0 && walk != null) return; var by = FarSight.ship(g, g.serverLevel(), shown); if (by == null) return;
        if (ship == null) { BlockPos p = BlockPos.containing(by.in(Vec3.atCenterOf(at))); if (sides(g, p) <= sides(g, at)) return; at = p; walk = null; } ship = by; shown = BlockPos.containing(by.out(Vec3.atCenterOf(at)));
    }
    /** Where it stands, as it lies. */ BlockPos at() { return at; }
    /** A click from here sets that one down in this cell on the ship. */
    static boolean aboard(ClaudeEntity g, FarSight.Ship ship, BlockPos shown, ItemStack t) { BlockPos p = BlockPos.containing(ship.in(Vec3.atCenterOf(shown))); return g.level().getBlockState(p).canBeReplaced() && click(g, g.getEyePosition(), g.getEyeHeight(), p, t, s -> true, true, ship) != null; }
    private static long sides(ClaudeEntity g, BlockPos p) { return Direction.stream().map(p::relative).filter(q -> !g.level().getBlockState(q).getShape(g.level(), q).isEmpty()).count(); }
    private boolean is(ItemStack t) { return t.is(item) && (called == null || Stacks.is(t, called)); }
    /** Only from where that holds. */
    Place only(Predicate<Vec3> from) { only = from; return this; }
    private Predicate<Vec3> only = v -> true;
    /** From that cell and no other: with a jump, or out over its edge. */
    Place from(BlockPos cell) { this.cell = cell; return this; }

    @Override public String now() { return walk != null ? walk.now() + " to set " + what + " down" : "setting " + what + " down at " + Job.xyz(shown); }

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (said && how == 0) aboard(g); BlockState s = g.level().getBlockState(at); String spot = Job.xyz(shown) + (ship == null ? "" : ", on what can move");
        if (how > 0 && s == was && Window.up(g)) Client.of(g).close(); if (how > 0 && s == was) return End.cant("the " + Way.name(g.level().getBlockState(on.getBlockPos())) + " at " + Job.xyz(FarSight.cell(on)) + " took your click for itself: nothing new stands at " + spot);
        if (how > 0 && !all.test(s)) how = 0; // (one of three candles)
        if (how > 0) return End.done(Way.name(g, at) + " stands at " + spot + (s.getValues().isEmpty() || !Boolean.TRUE.equals(opens) && Direction.Plane.HORIZONTAL.stream().noneMatch(d -> g.level().getBlockState(at.relative(d)).is(s.getBlock())) ? "" : " " + s.toString().substring(s.toString().indexOf('[')))); // (how it goes with what's beside it, he judges)
        if (how < 0) return End.cant("the game doesn't let you set " + what + " down at " + spot + (Client.of(g).taken.isEmpty() ? "" : ": " + Client.of(g).taken));
        End there = (ship != null || Way.seen(g, at)) && s.getBlock().asItem() == item && ok.test(s) && is(Way.item(g, at)) ? End.done(Way.name(g, at) + " stands at " + spot + " already") : null; // (what's already so is done: what he ordered behind it goes on)
        int slot = slot(g, this::is); if (slot < 0) return there != null ? there : End.cant("there's no " + (called == null ? Job.id(item) : called) + " on you");
        ItemStack t = g.getInventory().getItem(slot); boolean thin = item.getBlock().defaultBlockState().getCollisionShape(g.level(), at).isEmpty(); Entity by = thin ? null : in(g, shown); // (a torch has nobody in its way, not even the sand that falls through there)
        if (opens == null && shown.closerToCenterThan(g.position(), 8)) { opens = false; for (Direction d : Direction.values()) if (ClaudeEntity.usableBlock(g.serverLevel(), at.relative(d))) { opens = true; Vec3 on = Vec3.atCenterOf(at).relative(d, 0.5); any &= PlaceAim.predict(g, g.serverLevel(), g.getEyePosition(), at, t, at.relative(d), d.getOpposite(), on, true) == PlaceAim.predict(g, g.serverLevel(), g.getEyePosition(), at, t, at.relative(d), d.getOpposite(), on, false); } if (!any) walk = null; if (opens) stands = Direction.stream().noneMatch(d -> gives(g, at, t, d, false).stream().anyMatch(ok)) && Direction.stream().anyMatch(d -> gives(g, at, t, d, false, true).stream().anyMatch(ok)); } // (cobblestone comes out the same either way)
        BlockHitResult h = by == g || !only.test(g.position()) ? null : click(g, g.getEyePosition(), g.getEyeHeight(), at, t, this::does, any, ship, stands);
        if (cell != null) { Vec3 v = stretch(g, cell, at, t, ok); boolean out = v != null && v.y == cell.getY(); k.sneak |= out; if (h == null) { if (v == null || jumps++ > 60) return End.cant("there's nothing in your reach to set a block against there"); if (out) k.walk = v.subtract(g.position()).multiply(1, 0, 1); else up(g, k, cell); return null; } }
        if (h != null && thin && g.level().getBlockState(at.above()).getBlock() instanceof net.minecraft.world.level.block.Block b && b instanceof net.minecraft.world.level.block.Fallable && g.level().getBlockTicks().hasScheduledTick(at.above(), b)) return null; // (it lets go within two ticks and breaks on the torch; a torch that's there before that holds it up. Stage 3430)
        if (h != null) { walk = null; if (by != null && (!by.isAlive() || by instanceof net.minecraft.world.entity.item.FallingBlockEntity)) return null; /* (what he just killed is in the way for a second more; gravel on its way down, less) */ if (by != null) return End.cant("the " + by.getName().getString() + " is standing in " + spot); was = s; on = h; set(g, k, h, slot, stands, r -> how = r); return null; }
        if (jumps < 40 && by == g && shown.equals(g.blockPosition()) && s.canBeReplaced() && g.level().noCollision(g, g.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(Vec3.atBottomCenterOf(shown.above())))) { jumps++; walk = null; up(g, k, shown); return null; } // (two seconds of it: on honey he doesn't get that high, and steps aside)
        Vec3 over = (g.onGround() || g.isInWater()) && leans < 40 ? edge(g, g.position(), t) : null; if (over != null) { leans++; walk = null; if (over.y > g.getY() + 0.6) up(g, k, g.blockPosition()); else { k.walk = over.subtract(g.position()).multiply(1, 0, 1); k.sneak = true; } return null; }
        if (ship != null || Way.seen(g, at)) {
            if (!s.canBeReplaced() && Direction.stream().allMatch(f -> PlaceAim.predict(g, g.serverLevel(), Vec3.atCenterOf(at).relative(f, 2), at, t, at, f, Vec3.atCenterOf(at).relative(f, 0.5)) == null)) { BlockPos free = there != null ? null : Station.room(g, t); return there != null ? there : End.cant(Way.name(g, at) + " stands at " + spot + (free == null ? "" : "; free beside you is " + Job.xyz(free))); }
            if (Direction.stream().allMatch(d -> g.level().getBlockState(at.relative(d)).getShape(g.level(), at.relative(d)).isEmpty())) return End.cant("there's nothing beside " + spot + " to set it against");
            String half = walk != null ? null : half(g, t); if (half != null) return End.cant("no click sets " + what + " down as a " + half + " one there: that takes the " + (half.equals("top") ? "upper half of a side, or an underside" : "lower half of a side, or a top") + ", and nothing beside " + spot + " has one free");
            if (s.canBeReplaced() && !item.getBlock().defaultBlockState().canSurvive(g.level(), at) && Direction.stream().allMatch(d -> PlaceAim.predict(g, g.serverLevel(), Vec3.atCenterOf(at), at, t, at.relative(d), d.getOpposite(), Vec3.atCenterOf(at).relative(d, 0.5)) == null)) return End.cant(what + " doesn't hold at " + spot + ", by the game's own rule for it" + (Way.seen(g, at.below()) ? ": under it is " + Way.name(g.level().getBlockState(at.below())) + ", and light " + g.level().getRawBrightness(at, 0) + " of 15 in it" : ""));
        }
        if (walk == null) walk = new Walk(() -> shown, 6, v -> only.test(v) && !g.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(v).intersects(new AABB(shown)) && (click(g, Dig.eye(g, v), Dig.eye(g, v).y - v.y, at, t, this::does, any, ship, stands) != null || leans < 40 && edge(g, v, t) != null), foot || !any).known(foot || !any).why(v -> Dig.ends(g, Dig.eye(g, v), Vec3.atCenterOf(shown), shown));
        End e = walk.tick(g, k); if (e != null && !e.ok() && !any) { any = true; walk = null; return null; } return e == null || e.ok() ? null : End.cant("you find no spot round " + spot + " to stand on from where a click sets " + what + " down there: " + e.says() + (other.isEmpty() ? "" : ". What you could click there sets it as " + other.stream().limit(3).map(BlockState::toString).map(x -> x.substring(x.indexOf(':') + 1).replace("}", "")).collect(java.util.stream.Collectors.joining(" or ")) + ", not as it's to stand"));
    }
    private boolean does(BlockState s) { if (ok.test(s)) return true; other.add(s); return false; }
    /** How it would have come out by the clicks that wouldn't do. (A log to stand over water, with only a slab beside it: against that it lies. He heard "from no spot does it work", and tried it twice more) */
    private final java.util.Set<BlockState> other = new java.util.LinkedHashSet<>();

    /** Whatever he clicks beside it, it comes out the other way up (a lower slab's side ends where the upper half begins): the half he can't have, "top" or "bottom"; null: a click may do. */
    private String half(ClaudeEntity g, ItemStack t) {
        String no = null; if (!g.level().getBlockState(at).getShape(g.level(), at).isEmpty()) return null; // (grass in that cell: he can click that)
        for (Direction d : Direction.values()) for (BlockState s : gives(g, at, t, d, false)) { if (ok.test(s)) return null;
                if (s.hasProperty(BlockStateProperties.SLAB_TYPE) && s.getValue(BlockStateProperties.SLAB_TYPE) != SlabType.DOUBLE) { SlabType o = s.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.TOP ? SlabType.BOTTOM : SlabType.TOP; if (ok.test(s.setValue(BlockStateProperties.SLAB_TYPE, o))) no = o.getSerializedName(); }
                if (s.hasProperty(BlockStateProperties.HALF)) { Half o = s.getValue(BlockStateProperties.HALF) == Half.TOP ? Half.BOTTOM : Half.TOP; if (ok.test(s.setValue(BlockStateProperties.HALF, o))) no = o.getSerializedName(); } }
        return no;
    }
    /** The faces of the block on that side of its cell that a click sets it there by. Scaffolding goes up on its side and along on its top: not beside the face. */
    private static Direction[] faces(ItemStack t, Direction d) { return t.getItem() instanceof net.minecraft.world.item.ScaffoldingBlockItem ? Direction.values() : new Direction[] {d.getOpposite()}; }
    /** How it comes out by a click on that side of its cell, high or low, from wherever he'd stand: on what's there, or (whole) on a full block he'd set there first. */
    static Set<BlockState> gives(ClaudeEntity g, BlockPos at, ItemStack t, Direction d, boolean whole) { return gives(g, at, t, d, whole, false); }
    private static Set<BlockState> gives(ClaudeEntity g, BlockPos at, ItemStack t, Direction d, boolean whole, boolean stands) {
        Set<BlockState> all = new java.util.LinkedHashSet<>(); BlockPos by = at.relative(d), on = FarSight.real(g, by); if (!on.equals(by)) { at = FarSight.real(g, at); d = Direction.fromDelta(on.getX() - at.getX(), on.getY() - at.getY(), on.getZ() - at.getZ()); if (d == null) return all; } /* (a ship's: as its blocks lie) */ var shape = whole ? net.minecraft.world.phys.shapes.Shapes.block() : g.level().getBlockState(on).getShape(g.level(), on); if (shape.isEmpty()) return all; AABB b = shape.bounds().move(on);
        for (Direction f : faces(t, d)) for (BlockPos from : BlockPos.betweenClosed(-1, -1, -1, 1, 1, 1)) if (!from.equals(BlockPos.ZERO)) for (double u : new double[] {0.1, 0.9}) for (double v : new double[] {0.1, 0.9}) {
            var x = f.getAxis(); double face = f.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 : 0; Vec3 to = new Vec3(b.minX + (x == Direction.Axis.X ? face : u) * b.getXsize(), b.minY + (x == Direction.Axis.Y ? face : v) * b.getYsize(), b.minZ + (x == Direction.Axis.Z ? face : x == Direction.Axis.X ? u : v) * b.getZsize());
            BlockState s = PlaceAim.predict(g, g.serverLevel(), Vec3.atCenterOf(at).add(Vec3.atLowerCornerOf(from).scale(2)), at, t, whole ? at : on, f, to, !stands && ClaudeEntity.usableBlock(g.level(), whole ? at : on)); if (s != null) all.add(s);
        }
        return all;
    }
    /** Beside the block he's on, or afloat over it, as a bridge goes on: from where on it he gets at that; null: from nowhere there. */
    private Vec3 edge(ClaudeEntity g, Vec3 v, ItemStack t) { BlockPos on = BlockPos.containing(v.x, v.y - 0.5, v.z); boolean wet = g.level().getFluidState(BlockPos.containing(v)).is(net.minecraft.tags.FluidTags.WATER); if (on.getY() > at.getY() && v.y < at.getY() + 3 && wet) on = on.atY(at.getY()); // (the rehearsal of 12-24, 07:12:54: he trod water over that edge and never came down on it)
        return on.getY() == at.getY() && on.distManhattan(at) == 1 && (wet || !g.level().getBlockState(on).getCollisionShape(g.level(), on).isEmpty() /* (his middle over the gap he was to bridge, he leaned out from a block that wasn't there yet) */) ? stretch(g, on.above(), at, t, ok) : null; }

    // ------------------------------------------------------------------ for every move that sets blocks

    /** Up off the middle of that cell: the block goes under him as his feet are past it. */
    static void up(ClaudeEntity g, Keys k, BlockPos p) { Vec3 d = Vec3.atBottomCenterOf(p).subtract(g.position()); double off = d.horizontalDistance(); k.walk = off < 0.05 ? Vec3.ZERO : new Vec3(d.x, 0, d.z); k.sneak |= g.onGround() && off > 0.2; k.jump = off < 0.2 && g.getDeltaMovement().horizontalDistance() < 0.1; }
    /** What he can't click from the middle of that cell: where he can, with a jump or crouched out over the edge (as on a bridge); null: neither. */
    static Vec3 stretch(ClaudeEntity g, BlockPos cell, BlockPos at, ItemStack t, Predicate<BlockState> ok) {
        Vec3 m = Vec3.atBottomCenterOf(cell), up = m.add(0, 1.2, 0); var tall = g.getDimensions(net.minecraft.world.entity.Pose.STANDING); var low = g.getDimensions(net.minecraft.world.entity.Pose.CROUCHING);
        if (g.level().noCollision(g, tall.makeBoundingBox(up)) && click(g, up.add(0, tall.eyeHeight(), 0), tall.eyeHeight(), at, t, ok, true, null) != null) return up;
        for (Direction d : Direction.Plane.HORIZONTAL) { Vec3 v = m.relative(d, 0.77); if (g.level().noCollision(g, low.makeBoundingBox(v)) && click(g, v.add(0, low.eyeHeight(), 0), low.eyeHeight(), at, t, ok, true, null) != null) return v; }
        return null;
    }
    /** His other hand, as the game numbers it: his keys take what's in there over with F (Keys.press). */ static final int OTHER = net.minecraft.world.entity.player.Inventory.SLOT_OFFHAND;
    /** The slots of all he can use: his pack, his hand in it, and his other hand last. */ static final int[] SLOTS = java.util.stream.IntStream.concat(java.util.stream.IntStream.range(0, 36), java.util.stream.IntStream.of(OTHER)).toArray();
    static java.util.List<ItemStack> has(ClaudeEntity g) { return java.util.Arrays.stream(SLOTS).mapToObj(g.getInventory()::getItem).toList(); }
    /** The first slot, his hand's before the others, that holds such a thing; -1: it isn't on him. */
    static int slot(ClaudeEntity g, Predicate<ItemStack> is) { var inv = g.getInventory(); if (is.test(inv.getSelected())) return inv.selected; for (int i : SLOTS) if (is.test(inv.getItem(i))) return i; return -1; }
    /** Who stands where that block would be; null: nobody. */
    static Entity in(ClaudeEntity g, BlockPos p) { return g.level().getEntities((Entity) null, new AABB(p), e -> e.blocksBuilding && !e.isSpectator() /* (12-28 22:42:50: one looked on out of his tunnel's wall, and it stayed open) */).stream().findFirst().orElse(null); }

    /** The right button on that this tick, crouched where it would open what it's on. then: 1 it stands, -1 the game didn't take it. */
    static void set(ClaudeEntity g, Keys k, BlockHitResult h, int slot, IntConsumer then) { set(g, k, h, slot, false, then); }
    private static void set(ClaudeEntity g, Keys k, BlockHitResult h, int slot, boolean stands, IntConsumer then) {
        k.slot = slot; k.look = FarSight.seen(h); k.exact = true; k.on = FarSight.cell(h);
        BlockPos c = h.getBlockPos().relative(h.getDirection()); Vec3 d = Vec3.atCenterOf(c).subtract(g.getEyePosition()); Direction past = d.horizontalDistance() < 0.5 ? d.y > 0 ? Direction.UP : Direction.DOWN : Direction.getNearest(d.x, 0, d.z); for (int n = 1; n < 5; n++) Way.seen(g, c.relative(past, n)); // (what it will hide he has seen: behind his own wall he knew of no cave, and dug out into it)
        if (stands ? g.isShiftKeyDown() : ClaudeEntity.usableBlock(g.serverLevel(), h.getBlockPos())) { k.sneak = !stands; if (g.isShiftKeyDown() == stands) return; } // (crouched first, or up from it, the click a tick later)
        k.work = () -> { boolean took = Client.of(g).asks(1, InteractionHand.MAIN_HAND) && Keys.click(g, InteractionHand.MAIN_HAND, h).consumesAction(); if (took) g.swing(InteractionHand.MAIN_HAND); then.accept(took ? 1 : -1); };
    }

    /** The click from that eye that sets it there so that `ok` holds, by the game's own placement rule; null: none. */
    static BlockHitResult click(ClaudeEntity g, Vec3 eye, BlockPos at, ItemStack t, Predicate<BlockState> ok) { return click(g, eye, g.getEyeHeight(), at, t, ok, true, null); }
    /** high: how far over his feet that eye is. What opens under a click he clicks on crouched (set), so it's seen from there. (Over the door he saw it only upright: he crouched, stood up, crouched, for five minutes.)
     *  any: else not the one that comes out other than upright only because he crouches for it, when upright would do as well: a chest on a chest stood by itself, beside its like (12-24 18:03:53).
     *  ship: the one that cell belongs to; its blocks are asked among themselves, with his eyes where they are from there. */
    private static BlockHitResult click(ClaudeEntity g, Vec3 up, double high, BlockPos at, ItemStack t, Predicate<BlockState> ok, boolean any, FarSight.Ship ship) { return click(g, up, high, at, t, ok, any, ship, false); }
    private static BlockHitResult click(ClaudeEntity g, Vec3 up, double high, BlockPos at, ItemStack t, Predicate<BlockState> ok, boolean any, FarSight.Ship ship, boolean stands) {
        Vec3 low = up.add(0, Math.min(0, g.getEyeHeight(net.minecraft.world.entity.Pose.CROUCHING) - high), 0); if (ship != null) { up = ship.in(up); low = ship.in(low); } Vec3 eye = up; double r = g.blockInteractionRange(); if (eye.distanceToSqr(Vec3.atCenterOf(at)) > (r + 1.5) * (r + 1.5)) return null;
        for (int n = 0; n < 7; n++) { BlockPos on = n == 6 ? at : at.relative(Direction.values()[n]); var shape = g.level().getBlockState(on).getShape(g.level(), on); if (shape.isEmpty()) continue; AABB b = shape.bounds(); eye = !stands && ClaudeEntity.usableBlock(g.serverLevel(), on) ? low : up; // (6: the grass in that cell, the slab a second one goes on)
            for (Direction f : n == 6 ? Direction.values() : faces(t, Direction.values()[n])) for (double u : Dig.AT) for (double v : Dig.AT) {
                var x = f.getAxis(); double px = x == Direction.Axis.X ? f.getStepX() > 0 ? 1 : 0 : u, py = x == Direction.Axis.Y ? f.getStepY() > 0 ? 1 : 0 : x == Direction.Axis.X ? u : v, pz = x == Direction.Axis.Z ? f.getStepZ() > 0 ? 1 : 0 : v;
                Vec3 to = new Vec3(on.getX() + b.minX + px * b.getXsize(), on.getY() + b.minY + py * b.getYsize(), on.getZ() + b.minZ + pz * b.getZsize()); if (eye.distanceToSqr(to) > r * r) continue;
                BlockHitResult h = ship == null ? Dig.clip(g, eye, to) : Dig.clip(g, ship.out(eye), ship.out(to)); if (h.getType() == HitResult.Type.MISS || !h.getBlockPos().equals(on) || h.getDirection() != f || h.getLocation().distanceToSqr(eye) > r * r) continue;
                BlockState s = PlaceAim.predict(g, g.serverLevel(), eye, at, t, on, f, h.getLocation(), eye == low); if (s == null || !ok.test(s) || Keys.before(g, ship == null ? eye : ship.out(eye), ship == null ? h.getLocation() : ship.out(h.getLocation())) != null) continue;
                if (!any && eye == low) { BlockState other = PlaceAim.predict(g, g.serverLevel(), eye, at, t, on, f, h.getLocation(), false); if (other != null && other != s && ok.test(other)) continue; }
                return ship == null ? h : new FarSight.Aboard(h, ship.out(h.getLocation()), BlockPos.containing(ship.out(Vec3.atCenterOf(on))));
            } }
        return null;
    }
}
