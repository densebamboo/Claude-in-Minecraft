package com.claudemod.entity.life;

import java.util.Set;

import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Placing a block so it comes out the way a plan wants it (a stair's facing and half, a door's facing and hinge, a log's axis, a
 * slab's half): the game decides those from the click, his look and the face he clicks, exactly as for any player. So he works out,
 * before clicking, which face and which spot on it give that state (the game's own placement rule, run on the click he'd make),
 * and only clicks a face his eyes reach first; if no click from where he stands does it, the nearest spot he can stand that does.
 * Mind of an AI (the exact outcome of each click), body of a player (only faces he sees, in reach, his look the way he faces).
 */
public final class PlaceAim {
    private PlaceAim() {}

    /** A click: the block clicked, its face, the point on it. */
    public record Click(BlockPos clicked, Direction face, Vec3 hit) {}

    /** The properties a click decides: these must come out as planned. The rest follow the neighbours (a stair's shape, a fence's arms). */
    public static final Set<Property<?>> CLICK = Set.of(BlockStateProperties.FACING, BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.FACING_HOPPER,
            BlockStateProperties.AXIS, BlockStateProperties.HORIZONTAL_AXIS, BlockStateProperties.HALF, BlockStateProperties.SLAB_TYPE,
            BlockStateProperties.DOOR_HINGE, BlockStateProperties.ATTACH_FACE, BlockStateProperties.ROTATION_16, BlockStateProperties.ORIENTATION,
            BlockStateProperties.DOUBLE_BLOCK_HALF, BlockStateProperties.BED_PART, BlockStateProperties.VERTICAL_DIRECTION);

    /** Anything about this block that the click decides. */
    public static boolean directional(BlockState want) {
        for (Property<?> p : want.getProperties()) if (CLICK.contains(p)) return true;
        return false;
    }

    /** The same block, with every click-decided property as planned. */
    public static boolean same(BlockState got, BlockState want) {
        if (got == null || want == null) return got == want;
        if (want.isAir()) return got.isAir() || got.canBeReplaced() && got.getFluidState().isEmpty() && !got.blocksMotion();
        if (got.getBlock() != want.getBlock()) return false;
        for (Property<?> p : want.getProperties()) {
            if (!CLICK.contains(p) || !got.hasProperty(p) || got.getValue(p).equals(want.getValue(p))) continue;
            if (p == BlockStateProperties.HORIZONTAL_FACING && want.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock && ((net.minecraft.core.Direction) got.getValue(p)).getAxis() == ((net.minecraft.core.Direction) want.getValue(p)).getAxis()) continue; // a gate in the same gap, swinging the other way: the same gate (request bench 31: "facing south" wanted a click from inside their fenced farm, over his new wall and down into the wheat)
            return false;
        }
        return true;
    }

    /** Fewer of them in the cell than planned, candles, snow layers, a slab for a double one: another click on it adds one. */
    public static boolean growsInto(BlockState now, BlockState want) {
        if (now.getBlock() == want.getBlock()) for (var p : now.getProperties()) if (p instanceof net.minecraft.world.level.block.state.properties.IntegerProperty n && now.getValue(n) < want.getValue(n) && same(now.setValue(n, want.getValue(n)), want)) return true;
        return want.hasProperty(BlockStateProperties.SLAB_TYPE) && want.getValue(BlockStateProperties.SLAB_TYPE) == net.minecraft.world.level.block.state.properties.SlabType.DOUBLE
                && now.getBlock() == want.getBlock() && now.getValue(BlockStateProperties.SLAB_TYPE) != net.minecraft.world.level.block.state.properties.SlabType.DOUBLE;
    }

    static final double REACH = 4.4;
    static final double[] GRID = {0, -0.35, 0.35};

    /** A click from this eye that gives {@code want} at {@code pos}: a face he sees first, in reach, the game's rule giving that state. Null: none from here. */
    public static Click from(ClaudeEntity g, ServerLevel level, Vec3 eye, BlockPos pos, ItemStack stack, BlockState want) {
        if (!(stack.getItem() instanceof BlockItem)) return null;
        for (int k = -1; k < 6; k++) {
            Direction d = k < 0 ? null : Direction.values()[k];
            BlockPos clicked = d == null ? pos : pos.relative(d); // (the cell itself: a second slab on the first)
            BlockState cs = level.getBlockState(clicked);
            if (cs.isAir() || !cs.getFluidState().isEmpty()) continue;
            if (d == null && !growsInto(cs, want)) continue;
            if (d != null && cs.canBeReplaced()) continue; // (grass in the cell beside: no face to click)
            Direction[] faces = d == null ? Direction.values() : new Direction[] {d.getOpposite()};
            for (Direction face : faces) {
                Vec3 c = Vec3.atCenterOf(clicked).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
                Direction.Axis ax = face.getAxis();
                Vec3 u = ax == Direction.Axis.X ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0), v = ax == Direction.Axis.Z ? new Vec3(0, 1, 0) : new Vec3(0, 0, 1);
                for (double a : GRID) for (double b : GRID) {
                    Vec3 hit = c.add(u.scale(a)).add(v.scale(b));
                    if (eye.distanceTo(hit) > REACH) continue;
                    if (!firstSeen(g, level, eye, clicked, face, hit)) continue;
                    BlockState got = predict(g, level, eye, pos, stack, clicked, face, hit);
                    if (got != null && (same(got, want) || growsInto(got, want))) return new Click(clicked.immutable(), face, hit);
                }
            }
        }
        return null;
    }

    /** The nearest spot he can stand (feet cell) from where some click gives {@code want}; null: nowhere near. */
    public static BlockPos standFor(ClaudeEntity g, ServerLevel level, BlockPos pos, ItemStack stack, BlockState want) {
        java.util.List<BlockPos> ok = new java.util.ArrayList<>(); BlockPos me = g.blockPosition();
        boolean tall = want.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF);
        for (BlockPos q : BlockPos.betweenClosed(pos.offset(-4, -3, -4), pos.offset(4, 2, 4))) {
            BlockPos sp = q.immutable();
            if (!standable(level, sp)) continue;
            net.minecraft.world.phys.AABB body = new net.minecraft.world.phys.AABB(sp.getX() + 0.2, sp.getY(), sp.getZ() + 0.2, sp.getX() + 0.8, sp.getY() + 1.8, sp.getZ() + 0.8);
            if (body.intersects(new net.minecraft.world.phys.AABB(pos)) || tall && body.intersects(new net.minecraft.world.phys.AABB(pos.above()))) continue; // (never where the block goes)
            Vec3 eye = Vec3.atBottomCenterOf(sp).add(0, g.getEyeHeight(), 0);
            if (eye.distanceTo(Vec3.atCenterOf(pos)) > REACH + 0.9) continue;
            boolean all = true; // from anywhere in that cell (a step ends within a little of its middle): a click that gives it (a spot on the line where his facing flips is no spot)
            for (double[] off : new double[][] {{0, 0}, {0.2, 0.2}, {-0.2, 0.2}, {0.2, -0.2}, {-0.2, -0.2}}) if (from(g, level, eye.add(off[0], 0, off[1]), pos, stack, want) == null) { all = false; break; }
            if (all) ok.add(sp);
        }
        if (ok.isEmpty()) return null;
        ok.sort(java.util.Comparator.comparingDouble(sp -> sp.distSqr(me)));
        for (int i = 0; i < ok.size() && i < 16; i++) { BlockPos sp = ok.get(i); // the nearest he can walk to, as a player picks his spot: the nearest by a straight line sat inside their fenced farm, over his new wall and down into the wheat (request bench 31)
            if (sp.distSqr(me) <= 2) return sp; var path = g.getNavigation().createPath(sp, 0); if (path != null && path.canReach()) return sp; }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude life] no spot whose click gives {} at {} that a plain walk reaches: the nearest, {} (PlaceAim.standFor)", want, pos.toShortString(), ok.get(0).toShortString());
        return ok.get(0);
    }

    /** As standFor, from a pillar of his own: the feet cell 1-2 up over a spot he can stand, from where a click gives {@code want} (a piston third up: its click is the top of the one below, seen only from above it). Null: none. */
    public static BlockPos raisedFor(ClaudeEntity g, ServerLevel level, BlockPos pos, ItemStack stack, BlockState want) {
        BlockPos best = null; double bd = Double.MAX_VALUE; BlockPos me = g.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(pos.offset(-4, -3, -4), pos.offset(4, 1, 4))) {
            BlockPos sp = q.immutable(); if (!standable(level, sp)) continue;
            for (int h = 1; h <= 2; h++) {
                BlockPos up = sp.above(h);
                if (!level.getBlockState(up.above()).getCollisionShape(level, up.above()).isEmpty() || up.equals(pos) || up.above().equals(pos) || sp.above(h - 1).equals(pos)) break; // (no headroom, or his pillar or his body where the block goes)
                double dd = sp.distSqr(me) + h; if (dd >= bd) continue;
                Vec3 eye = Vec3.atBottomCenterOf(up).add(0, g.getEyeHeight(), 0);
                if (eye.distanceTo(Vec3.atCenterOf(pos)) > REACH + 0.9) continue;
                boolean all = true;
                for (double[] off : new double[][] {{0, 0}, {0.2, 0.2}, {-0.2, 0.2}, {0.2, -0.2}, {-0.2, -0.2}}) if (from(g, level, eye.add(off[0], 0, off[1]), pos, stack, want) == null) { all = false; break; }
                if (all) { best = up; bd = dd; }
            }
        }
        return best;
    }

    private static java.lang.reflect.Method placement; private static boolean placementFailed;
    /** The item's own placement rule (BlockItem.getPlacementState, the game's, protected): which of its two blocks, and how it sits. */
    static BlockState itemState(BlockItem bi, BlockPlaceContext ctx) {
        try {
            if (placement == null) { placement = BlockItem.class.getDeclaredMethod("getPlacementState", BlockPlaceContext.class); placement.setAccessible(true); }
            return (BlockState) placement.invoke(bi, ctx);
        } catch (ReflectiveOperationException | RuntimeException e) {
            if (!placementFailed) { placementFailed = true; com.claudemod.ClaudeMod.LOGGER.warn("[Claude life] the item's own placement rule can't be read ({}): wall torches and signs are predicted as their standing block (PlaceAim.itemState)", e.toString()); }
            return bi.getBlock().getStateForPlacement(ctx);
        }
    }

    public static boolean standable(ServerLevel level, BlockPos sp) {
        var in = level.getBlockState(sp).getCollisionShape(level, sp); // (a carpet, 1 px: he stands in its cell all the same; stage 2852)
        return (in.isEmpty() || in.max(net.minecraft.core.Direction.Axis.Y) <= 0.1) && level.getBlockState(sp.above()).getCollisionShape(level, sp.above()).isEmpty()
                && !level.getBlockState(sp.below()).getCollisionShape(level, sp.below()).isEmpty() && (fullTop(level.getBlockState(sp.below()).getCollisionShape(level, sp.below())) || lowGround(level.getBlockState(sp.below()))) && level.getFluidState(sp).isEmpty(); // (a top at the cell's full height: on a bed, a chest or a low slab his feet are below the cell he'd be walking to, and the walk never arrives: 45 s on his own bed, stage 2055)
    }

    /** Farmland or a dirt path: ground a player walks on, its top 1 px under the cell's floor (his feet still read as in the cell). A precise walk to a farm's cell stopped a block short, "that is there", request bench 24. */
    public static boolean lowGround(net.minecraft.world.level.block.state.BlockState s) { return s.getBlock() instanceof net.minecraft.world.level.block.FarmBlock || s.getBlock() instanceof net.minecraft.world.level.block.DirtPathBlock; }

    /** A top to stand on at the cell's full height, over its middle: not a bed, a chest or a low slab (his feet end up below the cell he'd walk to), nor a ladder, a fence or a pane (a sliver along one side). */
    public static boolean fullTop(net.minecraft.world.phys.shapes.VoxelShape shape) {
        return !shape.isEmpty() && shape.max(Direction.Axis.Y) >= 1.0 && shape.min(Direction.Axis.X) <= 0.3 && shape.max(Direction.Axis.X) >= 0.7 && shape.min(Direction.Axis.Z) <= 0.3 && shape.max(Direction.Axis.Z) >= 0.7;
    }
    /** The face is the first thing his eyes meet on the way to that point (what the crosshair would be on). */
    static boolean firstSeen(ClaudeEntity g, ServerLevel level, Vec3 eye, BlockPos clicked, Direction face, Vec3 hit) {
        Vec3 in = hit.subtract(face.getStepX() * 0.05, face.getStepY() * 0.05, face.getStepZ() * 0.05);
        BlockHitResult r = level.clip(new ClipContext(eye, in, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, g));
        return r.getType() == HitResult.Type.BLOCK && r.getBlockPos().equals(clicked) && r.getDirection() == face;
    }

    /** What the game would put at pos for this click, his look along eye->hit (the rule each block runs for any player); null: nothing there. */
    public static BlockState predict(ClaudeEntity g, ServerLevel level, Vec3 eye, BlockPos pos, ItemStack stack, BlockPos clicked, Direction face, Vec3 hit) { return predict(g, level, eye, pos, stack, clicked, face, hit, ClaudeEntity.usableBlock(level, clicked)); } // (the real click sneaks against a door or chest)
    public static BlockState predict(ClaudeEntity g, ServerLevel level, Vec3 eye, BlockPos pos, ItemStack stack, BlockPos clicked, Direction face, Vec3 hit, boolean crouched) {
        double dx = hit.x - eye.x, dy = hit.y - eye.y, dz = hit.z - eye.z;
        float yaw = Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0f), pitch = Mth.clamp((float) -(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG), -90f, 90f); // (Controls.Look's own angles: the click faces exactly this way)
        float y0 = g.getYRot(), x0 = g.getXRot(), h0 = g.getYHeadRot(); boolean s0 = g.isShiftKeyDown();
        try {
            g.setYRot(yaw); g.setXRot(pitch); g.setYHeadRot(yaw);
            g.setShiftKeyDown(crouched);
            BlockPlaceContext ctx = new BlockPlaceContext(g, InteractionHand.MAIN_HAND, stack, new BlockHitResult(hit, face, clicked, false));
            BlockItem bi = (BlockItem) stack.getItem();
            ctx = bi.updatePlacementContext(ctx);
            if (ctx == null || !ctx.canPlace() || !ctx.getClickedPos().equals(pos)) return null;
            BlockState s = bi instanceof net.minecraft.world.item.StandingAndWallBlockItem ? itemState(bi, ctx) : bi.getBlock().getStateForPlacement(ctx); // (a torch, a sign: the item picks the wall block or the standing one by his look; the standing block alone never gave a wall torch, request bench 8)
            return s == null || !s.canSurvive(level, pos) ? null : s;
        } catch (RuntimeException e) {
            return null;
        } finally { g.setYRot(y0); g.setXRot(x0); g.setYHeadRot(h0); g.setShiftKeyDown(s0); }
    }
}
