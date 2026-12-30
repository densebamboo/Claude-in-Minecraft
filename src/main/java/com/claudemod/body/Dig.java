package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Harm;
import com.claudemod.entity.life.Owners;
import com.claudemod.entity.life.Perception;
import com.claudemod.mind.Job;
import com.claudemod.mind.Tools;
import java.util.List;
import java.util.Optional;
import java.util.function.IntConsumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Breaking a block: from where his crosshair can be on it, by the game's own clock. */
final class Dig implements Move {
    static final Act ACT = new Act("dig", "Break a block, or with `to` all there is between two corners: a tunnel, a room, a pit. Your body goes to where it can reach it, and takes what's quickest on you and still gets the drop. What drops lies there: `pick_up` fetches it. The block under you goes from beside it unless you've seen ground close under that; where there's no beside, straight down, you fall into whatever is there: `tunnel` with `to_y` doesn't. With `to`, one you'd fall deep with stays, and you hear it.",
        "{\"type\":\"object\",\"properties\":{\"at\":{\"type\":\"string\",\"description\":\"x y z\"},\"to\":{\"type\":\"string\",\"description\":\"x y z, the other corner\"},\"crouch\":{\"type\":\"boolean\"}," + Until.SAYS + "," + Order.SAYS + "},\"required\":[\"at\"]}",
        (m, in) -> { BlockPos p = Tools.xyz(Tools.str(in, "at")); if (p == null) return "failed: `at` is a spot, like 12 64 -30."; boolean low = in.has("crouch") && in.get("crouch").getAsBoolean(); if (!in.has("to")) return new Dig(p).careful().said().low(low);
            BlockPos q = Tools.xyz(Tools.str(in, "to")); if (q == null) return "failed: `to` is a spot, like 12 64 -30."; long n = (Math.abs(p.getX() - q.getX()) + 1L) * (Math.abs(p.getY() - q.getY()) + 1) * (Math.abs(p.getZ() - q.getZ()) + 1);
            return n > DigOut.MOST ? "failed: that's " + n + " blocks; " + DigOut.MOST + " is the most at a time." : new DigOut(p, q, false).low(low); });

    private BlockPos at, /** Where he sees it: a ship's block lies elsewhere (FarSight.on). */ cell; private final boolean foot; private boolean careful, says, low; private Walk walk, aside; private BlockState was; private String named; private int how;
    Dig(BlockPos at) { this(at, false); }
    /** foot: he gets to it with nothing else broken and nothing set down. */
    Dig(BlockPos at, boolean foot) { this.at = cell = at; this.foot = foot; }

    /** From beside it while he stands on it and hasn't seen ground close under it; with no beside, all the same, but not down a drop he sees when it's one of many: that's his to say. */
    Dig careful() { careful = true; return this; }
    /** A means to something else: what of somebody's goes with it is told as broken on the way (Broken). */
    Dig way() { way = true; return this; } private boolean way;
    /** His mind's own order: gone already is done. (For what's part of a job it's a cell that gave nothing.) */
    private Dig said() { says = true; return this; }
    /** Part of his order all the same: an ore that gives nothing so stays, and is put in here. goes: the kinds he has said it twice for, no more asked about. */
    Dig leaves(java.util.Set<BlockPos> poor, java.util.Set<net.minecraft.world.level.block.Block> goes) { this.poor = poor; this.goes = goes; return this; } private java.util.Set<BlockPos> poor; private java.util.Set<net.minecraft.world.level.block.Block> goes = java.util.Set.of();
    /** Crouched from a tick before the blow till it's broken, and at it from where he sees it crouched. (12-24: with some mods a tree comes down whole so: what it's good for is his to know.) */
    Dig low(boolean low) { this.low = low; return this; }
    /** Where his eyes are for it, at that spot. */
    private Vec3 eyes(ClaudeEntity g, Vec3 v) { Vec3 e = eye(g, v); return low ? new Vec3(v.x, Math.min(e.y, v.y + g.getEyeHeight(Pose.CROUCHING)), v.z) : e; }
    /** Hanging there he comes down with it, and no ground close under him: it's what he hangs on, or that hangs from it. A ladder holds by itself, a vine by a wall of its own. (Main, 12-28 to 12-29: four to six down at every vine of a column, climbed into for the top one; stage 3988) */
    private boolean hangs(ClaudeEntity g, Vec3 v) {
        BlockPos f = BlockPos.containing(v); if (f.getX() != at.getX() || f.getZ() != at.getZ() || f.getY() > at.getY()) return false;
        for (BlockPos p = f; p.getY() <= at.getY(); p = p.above()) { BlockState s = g.level().getBlockState(p); if (!s.is(net.minecraft.tags.BlockTags.CLIMBABLE) || !p.equals(at) && holds(g, p, s)) return false; }
        return Window.deep(g, g.getDimensions(Pose.STANDING).makeBoundingBox(v));
    }
    private static boolean holds(ClaudeEntity g, BlockPos p, BlockState s) { return s.getBlock() instanceof net.minecraft.world.level.block.LadderBlock || s.getBlock() instanceof net.minecraft.world.level.block.VineBlock && Direction.Plane.HORIZONTAL.stream().anyMatch(d -> s.getValue(net.minecraft.world.level.block.VineBlock.getPropertyForFace(d)) && net.minecraft.world.level.block.VineBlock.isAcceptableNeighbour(g.level(), p.relative(d), d)); }
    /** Off that block, to where he still has it in sight, breaking and setting nothing. */
    static Walk aside(ClaudeEntity g, BlockPos at) { return new Dig(at).off(g); }
    private Walk off(ClaudeEntity g) { return new Walk(() -> cell, 4, v -> !Collect.on(v, cell) && !hangs(g, v) && see(g, eye(g, v)) != null, true).known(true); }
    /** The point of it his crosshair can be on from there; null: none in reach. */
    private BlockHitResult see(ClaudeEntity g, Vec3 eye) { if (at.equals(cell)) return sight(g, eye, at); var h = Use.aboard(g, eye, at, cell); return h == null ? null : new BlockHitResult(h.seen, h.getDirection(), at, false); }

    @Override public String now() { return walk != null ? walk.now() + " to dig" : "digging " + (was == null ? "" : named + " at ") + Job.xyz(cell); }
    @Override public End soon(ClaudeEntity g) { return was == null ? null : End.done("the " + named + " at " + Job.xyz(cell) + (gets(was, best(g, was)) ? "" : ", which gives nothing with what's on you")); }
    @Override public double left(ClaudeEntity g) { double n = walk == null ? 0 : walk.left(g); return was == null || n < 0 ? -1 : n + wets(g, ticks(g, was, was.getDestroySpeed(g.level(), at), best(g, was))) * (1 - (at.equals(Body.of(g).left.at) ? Body.of(g).left.done : 0)); }

    @Override public End tick(ClaudeEntity g, Keys k) {
        BlockState s = g.level().getBlockState(at);
        if (was == null && at.equals(cell) && (at.closerThan(g.blockPosition(), 10_000) ? (!asked || says && g.tickCount % 5 == 0) && s.getShape(g.level(), at).isEmpty() : !asked) /* (so far off: a ship's, as it lies) */) { asked = true; var ship = com.claudemod.entity.life.FarSight.on(g, g.serverLevel(), at); if (ship != null && (says || poor != null) && Body.order(g).meant != null && !Body.order(g).meant.test(at, ship.getKey())) return End.cant("what stands there now, " + Way.name(g.level().getBlockState(ship.getKey())) + ", is on what can move and wasn't there when you gave the order"); if (ship != null) { at = ship.getKey(); cell = ship.getValue(); s = g.level().getBlockState(at); } } // (nothing of the land's there: a ship's, that he sees there)
        if (!at.equals(cell)) { BlockPos by = com.claudemod.entity.life.FarSight.drives(g, g.serverLevel(), at, cell); if (by != null) cell = by; }
        if (how == 0 && was != null && s.getBlock() != was.getBlock() && at.equals(Body.of(g).left.at)) how = 1; // (his button was on it till now: the game broke it in a tick of its own)
        if (how > 0) return End.done(named + " at " + Job.xyz(cell) + (at.equals(cell) ? "" : ", on what can move,") + " is broken" + dropped(g));
        if (was != null && tool(g, s) < 0) return End.cant(none(g)); // (it broke, or he gave it away)
        if (how < 0) { var on = Harm.on(g, at, cell); if (on != null) return End.cant(Harm.stays(g, on, at, "the " + Way.name(s) + " at " + Job.xyz(cell))); }
        if (how < 0) return End.cant("the game doesn't let you break the " + Way.name(s) + " at " + Job.xyz(cell) + (Client.of(g).taken.isEmpty() ? "" : ": " + Client.of(g).taken));
        boolean leaps = walk != null && !g.onGround() && !g.isInWater() && !g.onClimbable() || !g.onGround() && sees(g, low ? eyes(g, g.position()) : g.getEyePosition()) && (walk == null ? swims(g, g.position()) : slow(g, g.position())); // (his way there comes first: in the jump to set a block under himself he saw the ore, dug at it, came down on no block and began again, 103 times)
        BlockHitResult h = leaps || walk != null && g.isInWater() && see(g, eyes(g, g.position())) == null /* (swimming flat he saw it, let go, and his eyes were a block higher: out of reach again, at every step of the dive) */ ? null : see(g, low ? eyes(g, g.position()) : g.getEyePosition());
        if ((was == null || s.getBlock() != was.getBlock()) && (h != null || !at.equals(cell) || Way.seen(g, at))) { String no = no(g, s); if (no != null) return s.isAir() && says ? End.done(no) : End.cant(no); if (was == null && wet(g)) { near = true; walk = null; } /* (now he knows what it is, and how long afloat) */ was = s; named = Way.name(g, at); slow(g); }
        if (careful && aside == null && walk == null && !Body.stands(g) && over(g) && Tidy.drops(g, cell)) return null; // (he comes down on it first. In the air he's on none, and he took the next one down as if he stood beside it: 12 deep; stage 3213)
        if (careful && (aside != null || h != null && (Collect.on(g, cell) && !Tidy.shallow(g, cell) || hangs(g, g.position())))) { if (aside == null) aside = off(g); if (aside.tick(g, k) == null) return null; careful = false; aside = null; if (hangs(g, g.position())) { String it = "what comes down with the " + Way.name(s) + " at " + Job.xyz(cell); if (!says) return End.cant("you hang on " + it + ", with no spot to step aside to: `dig` that one alone and you go down with it"); Body.tell(g, "You hang on " + it + " yourself, with no spot to step aside to: it breaks, and you go down with it.", true); return null; } if (says && Collect.on(g, cell)) Body.tell(g, "You stand on the " + Way.name(s) + " at " + Job.xyz(cell) + " yourself, with no spot to step aside to: it breaks, and you go down with it, " + Tidy.deep(g, cell) + ".", true); return says || !Collect.on(g, cell) || !Tidy.drops(g, cell) ? null : End.cant("you stand on it, with no way off and no ground close under it" + (Way.seen(g, at.below()) ? "" : " that you've seen") + ": `dig` that one alone and you go down with it"); }
        BlockHitResult leaf = h != null || leaps ? null : through(g, low ? eyes(g, g.position()) : g.getEyePosition(), at); if (h != null || leaf != null) { BlockPos p = h != null ? cell : leaf.getBlockPos(); var on = Harm.on(g, h != null ? at : p, p); if (on != null) return End.cant(Harm.stays(g, on, h != null ? at : p, "the " + Way.name(h != null ? s : g.level().getBlockState(p)) + " at " + Job.xyz(p))); }
        if (low && (h != null || leaf != null)) { k.sneak = true; if (!g.isShiftKeyDown() && !g.isPassenger()) { walk = null; return null; } }
        if (leaf != null) { walk = null; hold(g, k, leaf, tool(g, g.level().getBlockState(leaf.getBlockPos())), r -> how = Math.min(r, 0)); return null; }
        var on = h == null && walk == null ? Keys.before(g, g.getEyePosition(), Vec3.atCenterOf(cell)) : null; if (on != null && shy++ < 20) { k.look = Vec3.atCenterOf(cell); if (shy == 1) Body.why(g, "the " + on.getName().getString().toLowerCase(java.util.Locale.ROOT) + " stands between you and the " + Way.name(s) + " at " + Job.xyz(cell) + ", your click would go into it", "{} stands before {} (Dig.tick)", on, at); return null; } // (a second for it to go, then round it)
        if (h == null) {
            if ((walk == null || g.tickCount % 10 == 0) && at.equals(cell)) { String no = covered(g, at); if (no != null) return End.cant(no); } // (on his way too: what lies behind the thing on top of it he sees only from there)
            if (walk == null) { String it = "the " + Way.name(s) + " at " + Job.xyz(cell); if (deep && !afloat && see(g, g.getEyePosition()) != null) Body.why(g, "you see " + it + ", but afloat it takes you about " + secs(g) + " s: over to where there's ground to stand on for it", "{} takes {} s afloat from {}: over to where there's ground (Dig.tick)", it, secs(g), g.position());
                else Body.why(g, (g.isInWater() && !g.onGround() ? "you're afloat, and from where the water holds you" : "from where you stand") + " there's no sight of " + it, "no sight of {} from {}: over to where there is (Dig.tick)", it, g.position()); }
            if (walk == null) walk = new Walk(() -> cell, 6, v -> { Vec3 eye = eyes(g, v), back = eye.add(eye.subtract(Vec3.atCenterOf(cell)).multiply(1, 0, 1).normalize().scale(0.1)); /* (he comes to stand a few hundredths off the middle: just in reach from there, and out of it from where he stood, 140 s long. And from back there alone isn't enough: over an edge he'd have seen it so, and stood 61 s where he didn't) */ return (sees(g, eye) && sees(g, back) || !foot && !Body.order(g).foot && bares(g, v)) && !swims(g, v) && !hangs(g, v); }, foot).known(foot || near && !afloat && wet(g)).why(v -> hangs(g, v) ? "hanging there you'd come down with it" : ends(g, eyes(g, v), Vec3.atCenterOf(cell), cell));
            if (dry) walk.known(true); // (it can be dug: nothing to go and look for)
            End e = walk.tick(g, k); k.airs = Math.max(k.airs, airs(g)); if (e != null) all = walk.all; if (e == null || e.ok()) return null; boolean lasts = dry || deep && (secs(g) <= g.getMaxAirSupply() / 20 || !Body.of(g).reflex.breathes() || MobEffectUtil.hasWaterBreathing(g));
            if (near && wet(g) && !lasts) { near = false; walk = null; return null; } // (no ground he knows of, and one breath doesn't do: he looks further)
            if (!deep || afloat) return front == null ? e : End.cant(e.says() + "; the " + Way.name(g.level().getBlockState(front)) + " at " + Job.xyz(com.claudemod.entity.life.FarSight.shown(g, front)) + " is in front of it, and that one stays till you `dig` it by name");
            // no ground for it anywhere: afloat, then. That it takes long is his to weigh; only what the game doesn't give is a no. (Death 5 of 12-23: "no sight" of his own block, right before him under water, and he hung there till he was dead)
            if (!lasts) return End.cant("there's no ground to stand on for the " + Way.name(was) + " at " + Job.xyz(cell) + ", and afloat under water it takes about " + secs(g) + " s: one breath lasts " + g.getMaxAirSupply() / 20);
            afloat = true; walk = null; Body.why(g, "there's no ground to stand on for it, so you dig it afloat: about " + secs(g) + " s", "{} afloat, {} s: {} (Dig.tick)", now(), secs(g), e.says()); return null;
        }
        if (afloat && g.getAirSupply() > air + 20 && ++dives > 3) return End.cant("three times you had to come up for air before the " + Way.name(s) + " at " + Job.xyz(cell) + " broke: afloat it takes about " + secs(g) + " s");
        air = g.getAirSupply(); if (walk != null || stand == null) { stand = walk == null ? null : walk.end(); if (stand == null || stand.distanceTo(g.position()) > 1.2) stand = g.position().add(g.getDeltaMovement().scale(4)); if (g.isInWater()) { Vec3 down = net.minecraft.world.entity.Entity.collideBoundingBox(g, new Vec3(0, -0.5, 0), g.getBoundingBox().move(stand.subtract(g.position())), g.level(), List.of()); if (down.y > -0.5) stand = stand.add(0, down.y - 0.1, 0); } } // (or where he comes to rest; in water right down on the ground under it, and a little into it: he brakes a tenth before it, bobbed there and dug at a fifth of the pace)
        walk = null; k.airs = airs(g); Job j = Job.on(g); if (j != null && !way) j.after = at; Body.order(g).digs(g, s); hold(g, k, h, tool(g, s), r -> how = r); k.on = cell; if (g.isInWater() && stand.distanceTo(g.position()) < 1.5) Walk.hold(g, k, stand);
        return null;
    }
    private boolean over(ClaudeEntity g) { return Math.abs(g.getX() - cell.getX() - 0.5) < 0.8 && Math.abs(g.getZ() - cell.getZ() - 0.5) < 0.8 && g.getY() > cell.getY(); }
    /** Two seconds and more by hand: how long, before he's at it. (48 jungle logs so, 12-23, with twelve on him and no axe: he had never heard what one takes.) */
    private void slow(ClaudeEntity g) { ItemStack t = best(g, was); double one = ticks(g, was, was.getDestroySpeed(g.level(), at), t); if (one >= 40 && t.getDestroySpeed(was) <= 1 && !com.claudemod.mind.Mind.of(g).warned("by hand " + was.getBlock())) Body.tell(g, Way.name(was).replace(' ', '_') + " takes you " + Math.round(one / 20) + " s a block by hand" + (Place.has(g).stream().noneMatch(i -> i.getDestroySpeed(was) > t.getDestroySpeed(was)) ? ", nothing on you is quicker." : "."), false); }
    /** His tool broke at a block: what each of those takes him now, and what it took with that. (12-26 12:44: he heard the first half and waited; the second came by itself and didn't wake him: 64 s of planks by hand) shortcut: enchanted it was quicker still. */
    static String without(ClaudeEntity g, net.minecraft.world.item.Item broke) {
        BlockPos p = Body.of(g).left.at; if (p == null) return ""; BlockState s = g.level().getBlockState(p); ItemStack was = new ItemStack(broke), t = best(g, s); if (was.getDestroySpeed(s) <= 1) return ""; float hard = s.getDestroySpeed(g.level(), p); boolean hand = t.getDestroySpeed(s) <= 1; if (hand) com.claudemod.mind.Mind.of(g).warned("by hand " + s.getBlock());
        return ": a block of the " + Way.name(s) + " you're at takes " + Math.round(ticks(g, s, hard, t) / 2) / 10.0 + " s " + (hand ? "by hand" : "with your " + Job.id(t.getItem())) + ", with it " + Math.round(ticks(g, s, hard, was) / 2) / 10.0;
    }
    private Vec3 stand;
    /** afloat: he digs it so, there's no ground for it. deep: that's what kept him from it, here or at a spot he looked at. dry: at such a spot his head is in the air. */
    private boolean afloat, deep, dry, near = true, asked; private int dives, air, shy;
    private boolean wet(ClaudeEntity g) { return Direction.stream().anyMatch(d -> g.level().getFluidState(at.relative(d)).is(FluidTags.WATER)); }
    private boolean swims(ClaudeEntity g, Vec3 v) { boolean d = !afloat && floats(g, v); deep |= d; dry |= d && !under(g, v); return slow(g, v); }
    /** As he counts it now. On his way he learns nothing by it: his head came over the water once, and the ground he was on his way to wasn't good enough for him any more when he stood on it. */
    private boolean slow(ClaudeEntity g, Vec3 v) { return !afloat && floats(g, v) || dry && g.level().getFluidState(foot(v).above()).is(FluidTags.WATER) /* (his head under it he's no quicker, not even on the ground) */; }
    /** That many ticks a block, as he is just now: his head under water, and afloat. */
    static double wets(ClaudeEntity g, double t) { return Math.max(t, (t - 6) / (g.isUnderWater() ? g.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED) : 1) * (g.onGround() || !g.isInWater() ? 1 : 5) + 6); }
    /** What it takes him afloat: a fifth of the pace, and with his head under a fifth of that. */
    private double drifts(ClaudeEntity g, boolean under) { return (ticks(g, was, was.getDestroySpeed(g.level(), at), best(g, was)) - 6) * 5 / (under ? g.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED) : 1); }
    private long secs(ClaudeEntity g) { return Math.max(1, Math.round(drifts(g, !dry) / 20)); }
    /** Walk.all, when there was no way to it. */
    List<BlockPos> all;
    /** Over it lies air: with that block gone he's out of the water (ice). In how many ticks; 0: it isn't so. (Reflex.out leaves him at it, then: death 6) */
    private int airs(ClaudeEntity g) {
        BlockPos over = at.above(); double n = walk == null ? 0 : walk.left(g); if (was == null || n < 0 || !g.isUnderWater() || !g.level().getBlockState(over).isAir() || !Way.seen(g, over)) return 0;
        return 1 + (int) (n + drifts(g, true) / (walk != null || g.onGround() ? 5 : 1) * (at.equals(Body.of(g).left.at) ? 1 - Body.of(g).left.done : 1) + 10 * Math.max(0, over.getY() - g.getEyeY()));
    }
    /** In water with nothing to stand on, where it takes 5 times as long, his head under it 25 times: he's out of air before it breaks. (Stone 8 deep: he hung at the end of his reach, came up for air and began again, 28 s for the one. Obsidian from a thin fall of water, two over it: 47 s instead of 9) */
    private boolean floats(ClaudeEntity g, Vec3 v) { BlockPos p = foot(v); return was != null && g.level().getFluidState(p).is(FluidTags.WATER) && g.level().getBlockState(p.below()).getCollisionShape(g.level(), p.below()).isEmpty() && drifts(g, under(g, v)) > 50; }
    private static BlockPos foot(Vec3 v) { return BlockPos.containing(v.x, v.y + 0.62 /* (his eyes a block over that: at the surface his feet bob into the cell below, and two minutes long he saw no furnace right in front of him) */, v.z); }
    private static boolean under(ClaudeEntity g, Vec3 v) { BlockPos p = foot(v).above(); return g.level().getFluidState(p).is(FluidTags.WATER) || !g.level().getBlockState(p).getCollisionShape(g.level(), p).isEmpty(); /* (or rock over him: he lies flat there, his eyes under) */ }
    private boolean sees(ClaudeEntity g, Vec3 eye) {
        if (see(g, eye) != null || through(g, eye, at) != null) return true; Vec3 to = Vec3.atCenterOf(cell); if (eye.distanceTo(to) > g.blockInteractionRange()) return false;
        BlockPos in = clip(g, eye, to).getBlockPos(); if (!in.equals(at) && Owners.light(g.level(), in, g.level().getBlockState(in))) front = in; return false;
    }
    /** Gone at a touch, and in the way at a spot he looked at. */ private BlockPos front;
    /** Right by it, in rock he digs out to stand there: then he sees it. */
    private boolean bares(ClaudeEntity g, Vec3 v) { BlockPos p = BlockPos.containing(v.x, v.y + 0.5, v.z); return at.distSqr(p) <= 1 && (g.level().getBlockState(p).isCollisionShapeFullBlock(g.level(), p) || g.level().getBlockState(p.above()).isCollisionShapeFullBlock(g.level(), p.above())); }
    /** Nothing of it is open, and what lies between it and the open is what he's to keep his hands off: that's for him to say, no reason to dig in to it from another side. Null: it isn't so, or he can't tell. */
    static String covered(ClaudeEntity g, BlockPos at) {
        var l = g.serverLevel(); Order o = Body.order(g); BlockPos no = null; Predicate<BlockPos> seen = p -> Way.seen(g, p), open = p -> seen.test(p) && l.getBlockState(p).getCollisionShape(l, p).isEmpty(), off = p -> seen.test(p) && o.off(l.getBlockState(p));
        for (Direction d : Direction.values()) {
            BlockPos p = at.relative(d), up = p, out = p, last = null; for (int i = 0; i < 8 && !seen.test(up); i++) up = up.above();
            if (up == p ? !Block.isFaceFull(l.getBlockState(p).getShape(l, p), d.getOpposite()) : !seen.test(up) || open.test(up)) return null; // (he gets at it there; or he may, he hasn't seen that side)
            if (up == p && !off.test(p) && Body.stays(g, p) == null && Direction.stream().anyMatch(e -> open.test(p.relative(e)))) return null; // (one block of another kind to take first)
            for (int i = 0; i < 8 && (!seen.test(out) || off.test(out)); i++) { if (seen.test(out)) last = out; out = out.relative(d); }
            if (no == null && last != null && open.test(out)) no = last;
        }
        return no == null ? null : Way.name(l.getBlockState(no)) + " covers it (" + Job.xyz(no) + "), what you keep your hands off";
    }
    private String no(ClaudeEntity g, BlockState s) {
        if (s.getShape(g.level(), at).isEmpty()) return "there's nothing to break at " + Job.xyz(cell) + ": " + Way.name(s);
        if (s.getDestroySpeed(g.level(), at) < 0) return "nothing breaks the " + Way.name(s) + " at " + Job.xyz(cell);
        String stays = Body.stays(g, at); if (stays != null) return "the " + Way.name(s) + " at " + Job.xyz(cell) + " is " + stays + " and stands as it was";
        if (tool(g, s) < 0) return none(g); ItemStack t = best(g, s);
        // (an ore that gives nothing so: broken before he could answer a word about it, so it waits for his second)
        if (!says && poor == null || !s.is(net.neoforged.neoforge.common.Tags.Blocks.ORES) || gets(s, t) || goes.contains(s.getBlock())) return null;
        if ((poor == null || !poor.contains(at)) && com.claudemod.mind.Mind.of(g).warned("gives nothing " + Job.xyz(cell))) { if (poor != null) goes.add(s.getBlock()); return null; } if (poor != null) poor.add(at);
        ItemStack b = g.getInventory().getItem(pick(g, s, null, Order.NONE)); return (says ? "the " + Way.name(s) + " at " + Job.xyz(cell) + " still stands: " : Way.name(s) + ", ") + "with " + (t.isEmpty() ? "a bare hand" : "your " + Job.id(t.getItem())) + " it gives nothing, " + (gets(s, b) ? "your " + Job.id(b.getItem()) + " gets what's in it" : "and nothing on you gets what's in it") + ". The same call again and it goes all the same";
    }
    /** Only leaves, grass or snow between him and it, as thin as his hand goes through: the first of them, to go before it. (Not what somebody grows or has put there. 12-26, main: the foot of a sugar cane went for the one behind it, and nobody had named it) */
    static BlockHitResult through(ClaudeEntity g, Vec3 eye, BlockPos at) {
        Vec3 to = Vec3.atCenterOf(at); if (eye.distanceTo(to) > g.blockInteractionRange()) return null; BlockHitResult[] first = {null};
        return BlockGetter.traverseBlocks(eye, to, g.level(), (l, p) -> { BlockState s = l.getBlockState(p); BlockHitResult h = s.getShape(l, p, CollisionContext.of(g)).clip(eye, to, p.immutable()); if (h == null) return null; if (first[0] == null) first[0] = h;
            return p.equals(at) ? Optional.of(first[0]) : (s.is(BlockTags.LEAVES) || s.canBeReplaced()) && Body.stays(g, p.immutable()) == null ? null : Optional.<BlockHitResult>empty(); }, l -> Optional.<BlockHitResult>empty()).filter(h -> Keys.before(g, eye, h.getLocation()) == null).orElse(null);
    }
    private String dropped(ClaudeEntity g) {
        var l = new java.util.LinkedHashMap<String, Integer>(); drops(g).forEach(i -> l.merge(com.claudemod.director.Knowledge.id(i.getItem()), i.getItem().getCount(), Integer::sum));
        return !l.isEmpty() ? "; there lies " + String.join(", ", l.entrySet().stream().map(e -> e.getValue() + " " + e.getKey()).toList()) : was.requiresCorrectToolForDrops() && !g.getMainHandItem().isCorrectToolForDrops(was) ? "; it gave nothing, that takes another tool than " + (g.getMainHandItem().isEmpty() ? "a bare hand" : "your " + Job.id(g.getMainHandItem().getItem())) : "";
    }

    // ------------------------------------------------------------------ for every move that digs

    /** Lava he sees against that cell. (No reason to leave the block in it: obsidian never lies anywhere else. 12-23 17:15, `collect obsidian` for his portal, over in 0.2 s.) */
    static BlockPos lava(ClaudeEntity g, BlockPos p, java.util.Set<BlockPos> but) { return Direction.stream().map(p::relative).filter(q -> !but.contains(q) && g.level().getFluidState(q).is(FluidTags.LAVA) && Way.seen(g, q)).findFirst().orElse(null); }
    /** What closes it, before he breaks that block or right as he has, from where he gets to on foot (a way dug along a lava lake for it opened the next hole: death 3 of 12-24 09:14); null: there's none, or he has nothing for it, and then he's told so. tried: where he has been at that. */
    static Place dam(ClaudeEntity g, BlockPos p, java.util.Set<BlockPos> tried) {
        BlockPos q = lava(g, p, tried); if (q == null) return null; tried.add(q);
        int slot = Walk.block(g, Tunnel::rubble); String it = "lava against " + Job.xyz(p); com.claudemod.ClaudeMod.LOGGER.info("[Claude body] {}: {} (Dig.dam)", it, slot < 0 ? "nothing to close it with" : "closed first, at " + Job.xyz(q));
        if (slot < 0) { if (tried.size() == 1) Body.tell(g, "There's " + it + ", and no stone or dirt on you" + Walk.but(g, Tunnel::rubble) + " to close it with: it runs in there. You go on.", true); return null; }
        var i = (net.minecraft.world.item.BlockItem) g.getInventory().getItem(slot).getItem(); return new Place(q, i, s -> true, Job.id(i), true);
    }
    /** What block let it fall. */
    private static final java.util.Map<ItemEntity, net.minecraft.world.level.block.Block> OF = new java.util.WeakHashMap<>();
    static { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockDropsEvent e) -> e.getDrops().forEach(i -> OF.put(i, e.getState().getBlock()))); }
    /** What has just come out of the block he broke, wherever it fell: a bed's lies where its head was, broken at the foot. (Main, 12-23, 23:31:52: "gave nothing", and it lay a block further on.) */
    List<ItemEntity> drops(ClaudeEntity g) { List<ItemEntity> l = g.level().getEntitiesOfClass(ItemEntity.class, new AABB(cell).inflate(2), i -> i.getAge() < 3 && (i.blockPosition().equals(cell) || was != null && OF.get(i) == was.getBlock())); l.forEach(i -> Perception.shown(g, i)); return l; }
    /** And of that what the block itself gives, without what lay in it; all of it, where the game names none. (Dragon run 12-24, 07:46: `collect furnace` had its beef and was done, the furnace lay there.) */
    List<ItemEntity> its(ClaudeEntity g) { var all = drops(g); var l = all.stream().filter(i -> was != null && OF.get(i) == was.getBlock()).toList(); return l.isEmpty() ? all : l; }

    /** His left button on that this tick, his eyes with it. then: what came of it (Button.hold). */
    static void hold(ClaudeEntity g, Keys k, BlockHitResult h, int slot, IntConsumer then) {
        k.slot = slot; k.look = h.getLocation(); k.exact = true; k.on = h.getBlockPos(); k.work = () -> then.accept(Body.of(g).left.dig(g, h));
    }

    /** Where his eyes are once he's at that spot, as he fits in there: upright, crouched under a low roof, flat in water under a block. (By the height they had just then, as he swam: at the surface, upright, he saw nothing of it, 80 times in 59 s before one ore.) */
    static Vec3 eye(ClaudeEntity g, Vec3 v) {
        Pose as = Pose.STANDING; for (Pose p : new Pose[] {Pose.STANDING, Pose.CROUCHING, Pose.SWIMMING}) if ((p != Pose.SWIMMING || g.level().getFluidState(BlockPos.containing(v)).is(FluidTags.WATER)) && !g.level().getBlockCollisions(g, g.getDimensions(p).makeBoundingBox(v).deflate(0.001)).iterator().hasNext()) { as = p; break; }
        return v.add(0, g.getEyeHeight(as == Pose.STANDING && creeps(g, v) ? Pose.CROUCHING : as), 0);
    }
    /** His body crouches there by itself: holding on to what he climbs, or on a floor that burns whoever walks on it. (Main, 12-26: by his upright eyes he was where the click could be made from, by the ones he had there he wasn't, and he hung on his ladder for 62 s) */
    static boolean creeps(ClaudeEntity g, Vec3 v) {
        BlockPos in = BlockPos.containing(v); if (!g.level().noBlockCollision(g, g.getDimensions(Pose.STANDING).makeBoundingBox(v.add(0, -0.05, 0)))) return Body.of(g).reflex.creeps(g.level().getBlockState(BlockPos.containing(v.add(0, -0.2, 0))));
        return g.level().getBlockState(in).is(net.minecraft.tags.BlockTags.CLIMBABLE) && g.level().getFluidState(in).isEmpty();
    }
    /** A point of that block his crosshair can be on from there, nothing between; null: none in reach. */
    static BlockHitResult sight(ClaudeEntity g, Vec3 eye, BlockPos p) { return sight(g, eye, p, g.level().getBlockState(p).getShape(g.level(), p, CollisionContext.of(g)).toAabbs(), ClipContext.Fluid.NONE); }
    static BlockHitResult sight(ClaudeEntity g, Vec3 eye, BlockPos p, List<AABB> of, ClipContext.Fluid through) {
        double r = g.blockInteractionRange(); BlockHitResult best = null; if (eye.distanceToSqr(Vec3.atCenterOf(p)) > (r + 1) * (r + 1)) return null;
        for (AABB b : of) for (double x : SEES) for (double y : SEES) for (double z : SEES) {
            Vec3 to = new Vec3(p.getX() + b.minX + x * b.getXsize(), p.getY() + b.minY + y * b.getYsize(), p.getZ() + b.minZ + z * b.getZsize());
            BlockHitResult h = clip(g, eye, to, through); if (h.getType() == HitResult.Type.MISS || !h.getBlockPos().equals(p) || h.getLocation().distanceToSqr(eye) > r * r || !Keys.faces(g, h.getLocation()) || best != null && !(x == 0.5 && y == 0.5 && z == 0.5) || Keys.before(g, eye, h.getLocation()) != null) continue;
            if (x == 0.5 && y == 0.5 && z == 0.5) return h; best = h;
        }
        return best;
    }
    /** What his look at that point of a block ends on, with his eyes there, or how far off it is; "": it's that block itself. */
    static String ends(ClaudeEntity g, Vec3 eye, Vec3 to, BlockPos at) {
        double r = g.blockInteractionRange(); if (eye.distanceTo(to) > r) return String.format(java.util.Locale.ROOT, "it's %.1f from your eyes, and your hand reaches %.1f", eye.distanceTo(to), r);
        BlockHitResult h = clip(g, eye, to); BlockPos p = h.getBlockPos(); return h.getType() == HitResult.Type.MISS || p.equals(at) ? "" : "your look at it ends on " + (Way.seen(g, p) ? "the " + Way.name(g.level().getBlockState(p)) : "what you haven't seen yet") + " at " + Job.xyz(p);
    }
    static final double[] AT = {0.5, 0.1, 0.9}; private static final double[] SEES = {0.5, 0.02, 0.98}; // (right behind its faces: along a wall he sees one at a slant)
    /** What his crosshair is on when he looks at that point. */
    static BlockHitResult clip(ClaudeEntity g, Vec3 eye, Vec3 to) { return clip(g, eye, to, ClipContext.Fluid.NONE); }
    private static BlockHitResult clip(ClaudeEntity g, Vec3 eye, Vec3 to, ClipContext.Fluid through) { return g.level().clip(new ClipContext(eye, to.add(to.subtract(eye).normalize()), ClipContext.Block.OUTLINE, through, g)); }

    /** The slot of what gets its drop and is quickest at it, at the same pace what's on his bar and doesn't wear down on it, his hand's before the others; what he spares (`stance`) only if nothing else gets it; what he said to dig with, only that. -1: it isn't on him. */
    static int tool(ClaudeEntity g, BlockState s) { return pick(g, s, Body.order(g).with, Body.order(g)); }
    static ItemStack best(ClaudeEntity g, BlockState s) { int n = tool(g, s); return n < 0 ? ItemStack.EMPTY : g.getInventory().getItem(n); }
    /** That what he's to dig with isn't on him. */
    static String none(ClaudeEntity g) { String w = Body.order(g).with; return w == null || w.isEmpty() ? "no hand of yours is free for it: there's something in every slot" : "there's no " + w + " on you"; }
    private static int pick(ClaudeEntity g, BlockState s, String with, Order o) {
        var inv = g.getInventory(); int best = -1; double most = 0; boolean wears = s.getDestroySpeed(g.level(), g.blockPosition()) != 0;
        for (int n = -1; n < Place.SLOTS.length; n++) { int i = n < 0 ? inv.selected : Place.SLOTS[n]; ItemStack t = inv.getItem(i); if (with != null && !named(t, with)) continue;
            double v = 1 / ticks(g, s, 1, t) + (gets(s, t) ? 1000 : 0) - (i > 8 ? 2e-6 : wears && t.isDamageableItem() ? 1e-6 : 0); if (best >= 0 && v <= most + 1e-9) continue;
            /* (what goes by names is asked last: a way asks this for each block, and some names are made anew each time) */ if (with == null && (o.off(t) || Body.of(g).wide(t))) continue; if (with == null && Body.of(g).reflex.spares(t)) v -= 500; if (best < 0 || v > most + 1e-9) { best = i; most = v; } }
        return best;
    }
    static boolean gets(BlockState s, ItemStack t) { return !s.requiresCorrectToolForDrops() || t.isCorrectToolForDrops(s); }
    /** That thing goes by that name; "": an empty hand. */
    static boolean named(ItemStack t, String name) { return name.isEmpty() ? t.isEmpty() : Stacks.is(t, name); }
    /** Ticks from one block of that kind to the next with that in his hand, standing on dry ground (Player.getDigSpeed, BlockStateBase.getDestroyProgress, Button). shortcut: haste and fatigue left out, they only sway what a way is reckoned to cost. */
    static double ticks(ClaudeEntity g, BlockState s, float hard, ItemStack t) {
        double[] f = {t.getDestroySpeed(s)}; if (f[0] > 1) t.forEachModifier(EquipmentSlot.MAINHAND, (a, x) -> { if (a.is(Attributes.MINING_EFFICIENCY)) f[0] += x.amount(); });
        double n = hard * (gets(s, t) ? 30 : 100) / f[0]; return n <= 1 ? 1 : Math.ceil(n) + 6;
    }

    /** The left button on a block as the game's client counts it (MultiPlayerGameMode.continueDestroyBlock): a tick to begin, its ticks to break, five more before the next. One that breaks at a touch has no wait. */
    static final class Button {
        private BlockPos at; private ItemStack with; private float done; private int wait; private boolean held;

        /** This tick of it would be the last. */
        boolean breaks(ClaudeEntity g, BlockPos p) { float step = g.level().getBlockState(p).getDestroyProgress(g, g.level(), p); return step >= 1 || wait == 0 && (p.equals(at) ? done : 0) + step >= 1; }
        /** A tick of it: 1 broken, -1 the game doesn't give it up, 0 still at it. click: he lets go and clicks anew for each block, and that tick counts already; else the button stays down, the pause comes first and the tick after it only begins (MultiPlayerGameMode: 13 ticks a stone, or 14). */
        int hold(ClaudeEntity g, BlockHitResult h, boolean click) { keeps = false;
            ServerLevel l = g.serverLevel(); BlockPos p = h.getBlockPos(); BlockState s = l.getBlockState(p); float step = s.getDestroyProgress(g, l, p); held = true; Client c = Client.of(g); if (!c.asks(0, InteractionHand.MAIN_HAND)) return -1; g.swing(InteractionHand.MAIN_HAND);
            if (!p.equals(at) || with != g.getMainHandItem()) { if (!click && wait > 0) { wait--; return 0; } off(g); at = p; with = g.getMainHandItem(); done = 0; if (!Keys.left(g, Action.START_DESTROY_BLOCK, p, h.getDirection())) { at = null; return -1; } if (!l.getBlockState(p).is(s.getBlock()) /* (redstone ore lights up at the first blow: another state, and he took it for broken) */) { at = null; return 1; } if (!click) return 0; }
            if (wait > 0) { wait--; return 0; }
            if (!c.digs(p, h.getDirection(), false)) return -1; float was = done; if ((done += step) < 1) return 0;
            if (was < 1) Keys.left(g, Action.STOP_DESTROY_BLOCK, p, h.getDirection()); boolean there = l.getBlockState(p) == s;
            if (there && waits(g)) return 0; // (it counts it all at the pace of now, off the ground a fifth, and breaks it by itself once that's enough: ServerPlayerGameMode.tick)
            at = null; wait = 5; return there ? -1 : 1;
        }
        /** His own digging: a click for each block, and the button stays down through the pause after it. */
        int dig(ClaudeEntity g, BlockHitResult h) { int is = hold(g, h, true); keeps = true; return is; } private boolean keeps;
        /** The game has taken the dig over and isn't through with it. (Reckoned here, it was a tick early as he came down from a jump: "still there after you dug right through it", nine times on 12-23, and it broke right after.) */
        private static boolean waits(ClaudeEntity g) { try { return WAITS.getBoolean(g.gameMode); } catch (IllegalAccessException e) { throw new IllegalStateException(e); } }
        private static final java.lang.reflect.Field WAITS; static { try { WAITS = net.minecraft.server.level.ServerPlayerGameMode.class.getDeclaredField("hasDelayedDestroy"); WAITS.setAccessible(true); } catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); } }
        /** He had it down on a block till now, and that one stands. */
        boolean digs() { return at != null; }
        /** Each tick, after his keys. */
        void tick(ClaudeEntity g, Keys k) {
            if (!held) { off(g); if (keeps && wait > 0 && k.hit == null && k.use == null && !g.isUsingItem() && Held.aimed(g, g.getEyePosition(), g.getEyePosition().add(g.getViewVector(1))).getType() == net.minecraft.world.phys.HitResult.Type.BLOCK /* (a creature before it: the client's button does nothing there. Past the spider in his face he swung his sword at the floor, twice, and its charge was gone; stage 3528) */ && Client.of(g).asks(0, InteractionHand.MAIN_HAND)) { wait--; g.swing(InteractionHand.MAIN_HAND); } } held = false; // (the pause after a block runs only with the button down on one: he keeps it down that long)
        }
        private void off(ClaudeEntity g) { if (at != null) Keys.left(g, Action.ABORT_DESTROY_BLOCK, at, net.minecraft.core.Direction.UP); at = null; }
    }
}
