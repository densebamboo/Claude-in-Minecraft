package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The stronghold's small half (the user, via Day to Day): eyes of ender thrown as a player throws them, the stronghold found from where
 * they fly, and a staircase dug down to its stone bricks.
 * <ul>
 * <li>A throw is his right click with an eye in hand (vanilla EnderEyeItem): he watches where it flies; 25 ticks on, the heading from
 * where he threw it to where it is, and whether it rose (the stronghold far off) or went down (within 12: vanilla's eye flies to it).
 * It drops back 80% of the time; he picks it up.</li>
 * <li>Two headings from throws ~200 blocks apart (the second off the first heading by 45 degrees; read exactly, half a degree between them is enough) give the
 * spot where they cross (the speedrunner's triangulation). He walks there and throws again; when the eye goes down he's on it.</li>
 * <li>There, a staircase down (never straight down: one step down per block along, three cells cut each step, turned away from any
 * fluid) till he sees stone bricks, mossy, cracked or infested stone, or iron bars beside a cell he opened. Then he stops and says so.</li>
 * </ul>
 * Each throw is logged with where from, the heading and the estimate.
 */
public final class EyeHunt {
    private EyeHunt() {}

    /** A throw: where from (his eyes), the heading (radians, atan2 of z over x), where the eye was when read, and whether it went down. */
    public record Throw(Vec3 from, double angle, Vec3 at, boolean down) {}
    static final class Hunt {
        final List<Throw> throwsMade = new ArrayList<>();
        UUID eye; Vec3 eyeFrom; long thrownAt; Vec3 lastAt; long pickupBy;
        BlockPos second, digAt, found, spot, via; Direction dig; int steps;
        int shore, tunnelY; BlockPos stepAt; // (the stronghold under the sea: dug to from the shore, level under its floor)
        boolean wetSeen, fromDry; int wetY, shoreMin; BlockPos prevAt; BlockPos goodStart; final List<BlockPos> badStarts = new ArrayList<>(); // (goodStart: the dry start whose tunnel reached the spot; badStarts: dry starts that flooded at once, left for good; stage 1981) // (prevAt: the cell his last step left, so a dry way never takes him straight back into it) // (the water his staircase met, its lowest cell; the stronghold under water too much for his stone: dug to from dry ground shoreMin+ off, level under that water, stage 1976)
        boolean viaTried, viaKit; // (the Nether way: taken once a hunt; its kit asked for once)
        BlockPos viaSaid; // (the estimate the walk-over-Nether choice was last said for: once an estimate)
    }
    private static Map<UUID, Hunt> hunts; // per bot (static: fields added live start null)
    static Hunt hunt(ClaudeEntity g) { if (hunts == null) hunts = new HashMap<>(); return hunts.computeIfAbsent(g.getUUID(), k -> new Hunt()); }
    public static void reset(ClaudeEntity g) { if (hunts != null) hunts.remove(g.getUUID()); }
    /** The hunt across a relaunch, saved with his mine: the throws (so the estimate), the Nether leg, the eye's spot, the staircase, the stronghold once found. An eye in the air is not kept. Live 02:15 12-05: memory only, so a relaunch on the Nether leg would have forgotten where the stronghold was (stage 1885). */
    public static net.minecraft.nbt.CompoundTag save(ClaudeEntity g) {
        Hunt h = hunt(g); var t = new net.minecraft.nbt.CompoundTag(); var tw = new net.minecraft.nbt.ListTag();
        for (Throw w : h.throwsMade) { var c = new net.minecraft.nbt.CompoundTag(); c.putDouble("fx", w.from().x); c.putDouble("fy", w.from().y); c.putDouble("fz", w.from().z); c.putDouble("angle", w.angle()); c.putDouble("ax", w.at().x); c.putDouble("ay", w.at().y); c.putDouble("az", w.at().z); c.putBoolean("down", w.down()); tw.add(c); }
        t.put("throws", tw);
        java.util.function.BiConsumer<String, BlockPos> pos = (k, v) -> { if (v != null) t.putLong(k, v.asLong()); };
        pos.accept("second", h.second); pos.accept("digAt", h.digAt); pos.accept("found", h.found); pos.accept("spot", h.spot); pos.accept("via", h.via); pos.accept("stepAt", h.stepAt);
        if (h.dig != null) t.putString("dig", h.dig.getName());
        t.putInt("steps", h.steps); t.putInt("shore", h.shore); t.putInt("tunnelY", h.tunnelY); t.putBoolean("viaTried", h.viaTried); t.putBoolean("viaKit", h.viaKit); if (h.goodStart != null) t.putLong("goodStart", h.goodStart.asLong()); t.putLongArray("badStarts", h.badStarts.stream().mapToLong(BlockPos::asLong).toArray()); t.putBoolean("wetSeen", h.wetSeen); t.putBoolean("fromDry", h.fromDry); t.putInt("wetY", h.wetY); t.putInt("shoreMin", h.shoreMin);
        return t;
    }
    public static void load(ClaudeEntity g, net.minecraft.nbt.CompoundTag t) {
        reset(g); Hunt h = hunt(g);
        for (var e : t.getList("throws", 10)) { var c = (net.minecraft.nbt.CompoundTag) e; h.throwsMade.add(new Throw(new Vec3(c.getDouble("fx"), c.getDouble("fy"), c.getDouble("fz")), c.getDouble("angle"), new Vec3(c.getDouble("ax"), c.getDouble("ay"), c.getDouble("az")), c.getBoolean("down"))); }
        java.util.function.Function<String, BlockPos> pos = k -> t.contains(k) ? BlockPos.of(t.getLong(k)) : null;
        h.second = pos.apply("second"); h.digAt = pos.apply("digAt"); h.found = pos.apply("found"); h.spot = pos.apply("spot"); h.via = pos.apply("via"); h.stepAt = pos.apply("stepAt");
        h.dig = t.contains("dig") ? Direction.byName(t.getString("dig")) : null;
        h.steps = t.getInt("steps"); h.shore = t.getInt("shore"); h.tunnelY = t.getInt("tunnelY"); h.viaTried = t.getBoolean("viaTried"); h.viaKit = t.getBoolean("viaKit"); h.goodStart = t.contains("goodStart") ? BlockPos.of(t.getLong("goodStart")) : null; for (long v : t.getLongArray("badStarts")) h.badStarts.add(BlockPos.of(v)); h.wetSeen = t.getBoolean("wetSeen"); h.fromDry = t.getBoolean("fromDry"); h.wetY = t.getInt("wetY"); h.shoreMin = t.getInt("shoreMin");
        if (!h.throwsMade.isEmpty() || h.found != null) ClaudeMod.LOGGER.info("[Claude eye] the hunt read back after a relaunch: {} throws, estimate {}, Nether leg {}, stronghold {} (EyeHunt.load)", h.throwsMade.size(), estimate(h) == null ? "none" : estimate(h).toShortString(), h.via == null ? "none" : h.via.toShortString(), h.found == null ? "not found yet" : h.found.toShortString());
    }
    static long now(ClaudeEntity g) { return g.getServer() == null ? g.tickCount : g.getServer().getTickCount(); }

    /**
     * Test hook only: the test world is superflat and has no stronghold, so vanilla's eye never flies there. When set, a throw that
     * produced no eye gets one made the way vanilla makes it, sent to this spot. Null in the game.
     */
    public static java.util.function.Function<ClaudeEntity, BlockPos> testStronghold;

    public static Throw lastThrow(ClaudeEntity g) { var h = hunt(g); return h.throwsMade.isEmpty() ? null : h.throwsMade.get(h.throwsMade.size() - 1); }
    public static int throwCount(ClaudeEntity g) { return hunt(g).throwsMade.size(); }
    public static BlockPos found(ClaudeEntity g) { return hunt(g).found; }
    public static BlockPos estimateOf(ClaudeEntity g) { return estimate(hunt(g)); }

    public static String skill(ClaudeEntity g, ServerPlayer player, ServerLevel level, Skills.Step st) {
        Hunt h = hunt(g);
        Skills.Step again = new Skills.Step("find_stronghold", st.target(), st.count(), st.where());
        if (level.dimension() == Level.NETHER && h.via != null) return netherLeg(g, h, again);
        if (level.dimension() != Level.OVERWORLD) return "failed: strongholds are in the Overworld (I'm in the " + level.dimension().location().getPath() + ")";
        if (h.found != null) return "found: stone bricks at " + h.found.toShortString() + ", the stronghold (" + h.throwsMade.size() + " throws)"; // (its spot found, not a step with nothing to do: a "done:" cleared the plan's light_end_portal after it, three plans running, live 02:43 12-10; stage 1999)
        // an eye in the air: read it
        if (h.eye != null) {
            long age = now(g) - h.thrownAt;
            var e = level.getEntity(h.eye);
            if (e instanceof EyeOfEnder eye && eye.isAlive() && age < 25) { g.getLookControl().setLookAt(eye); g.tasks.add(new Task.Wait((int) (25 - age), false)); g.skillQueue.addFirst(again); return "watching the eye fly"; }
            h.eye = null;
            if (e instanceof EyeOfEnder eye && eye.isAlive()) {
                Vec3 at = eye.position(); double dx = at.x - h.eyeFrom.x, dz = at.z - h.eyeFrom.z;
                boolean down = at.y < h.eyeFrom.y + 0.5 || Math.sqrt(dx * dx + dz * dz) < 1.5;
                Throw tw = new Throw(h.eyeFrom, Math.atan2(dz, dx), at, down); h.throwsMade.add(tw); h.lastAt = at; h.pickupBy = now(g) + 100;
                BlockPos est = estimate(h);
                ClaudeMod.LOGGER.info("[Claude eye] throw {} from {}: heading {} ({} deg), {} (the eye {} up, {} along); estimate {} (EyeHunt)", h.throwsMade.size(), BlockPos.containing(h.eyeFrom).toShortString(),
                        Perception.compassOf(new Vec3(Math.cos(tw.angle()), 0, Math.sin(tw.angle()))), (int) Math.toDegrees(tw.angle()), down ? "it went DOWN: the stronghold is right here" : "it rose: the stronghold is farther on",
                        String.format("%.1f", at.y - h.eyeFrom.y), String.format("%.1f", Math.sqrt(dx * dx + dz * dz)), est == null ? "none yet" : est.toShortString());
                g.tasks.add(new Task.Wait(60, false)); g.skillQueue.addFirst(again); // (it falls or breaks at 80 ticks)
                return "the eye flew " + Perception.compassOf(new Vec3(Math.cos(tw.angle()), 0, Math.sin(tw.angle()))) + (down ? " and went down: the stronghold is here" : "") + (est == null ? "" : "; my estimate " + est.toShortString());
            }
            ClaudeMod.LOGGER.info("[Claude eye] the eye was gone before I could read it (EyeHunt)");
        }
        // a dropped eye: back in the pack
        if (h.lastAt != null && now(g) < h.pickupBy + 200) {
            var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(BlockPos.containing(h.lastAt)).inflate(24, 16, 24), i -> i.isAlive() && i.getItem().is(Items.ENDER_EYE));
            var drop = drops.stream().filter(i -> FortressFight.clear(level, g.getEyePosition(), i.position().add(0, 0.2, 0), g)).min(java.util.Comparator.comparingDouble(i -> i.distanceToSqr(g))).orElse(null); // (one he can see: an eye that went down into the ground is lost to him, as to a player)
            Throw lt0 = lastThrow(g);
            if (drop == null && !drops.isEmpty() && lt0 != null && lt0.down() && h.spot == null) { h.spot = BlockPos.containing(drops.get(0).getX(), g.getY(), drops.get(0).getZ()); h.lastAt = null; ClaudeMod.LOGGER.info("[Claude eye] the eye went down into the ground at {}: that's the spot (EyeHunt)", h.spot.toShortString()); }
            if (drop != null) { h.lastAt = null; Throw lt = lastThrow(g); if (lt != null && lt.down()) h.spot = drop.blockPosition().immutable(); /* (it went down: vanilla flew it onto the stronghold; where it drops is the spot) */ g.tasks.add(new Task.GoTo(drop.blockPosition(), 1.0)); g.tasks.add(new Task.Pickup(60)); g.skillQueue.addFirst(again);
                ClaudeMod.LOGGER.info("[Claude eye] the eye dropped at {}: picking it back up (EyeHunt)", drop.blockPosition().toShortString()); return "picking the eye back up at " + drop.blockPosition().toShortString(); }
            if (now(g) >= h.pickupBy) { h.lastAt = null; ClaudeMod.LOGGER.info("[Claude eye] the eye broke (no drop): {} eyes left (EyeHunt)", eyes(g)); }
            else { g.tasks.add(new Task.Wait(20, false)); g.skillQueue.addFirst(again); return "waiting for the eye to come down"; }
        }
        // digging down at the spot
        if (h.digAt != null) return dig(g, level, h, again);
        Throw last = lastThrow(g);
        if (last != null && last.down()) {
            BlockPos spot = h.spot != null ? h.spot : BlockPos.containing(last.at().x, g.getY(), last.at().z);
            BlockPos from = spot;
            if (level.isLoaded(spot) && (h.fromDry || !level.getFluidState(surface(level, spot).below()).isEmpty())) { // (land not loaded: looked at once he's there, not loaded from 1,600 off; stage 1968) under the sea: no dry staircase there (every cut touches the water); from the nearest shore, as a player would
                from = h.fromDry && h.goodStart != null ? h.goodStart : shore(level, spot, h.fromDry ? Math.max(h.shoreMin, Math.max(16, surface(level, spot).getY() - h.tunnelY + 8)) : 2, 96, h.badStarts); // (the start that worked again; else the nearest dry ground far enough off to be down at the tunnel's level before the spot, never one that flooded: live 16:58 12-09 a reset left the least distance 0 and he dug 2 off the spot, 17:49 the 16-block jumps skipped the start that had worked twice)
                if (from == null) return h.fromDry ? "failed: the stronghold's under water at " + spot.toShortString() + " (y " + h.wetY + "), no dry ground " + h.shoreMin + " to 96 off to dig down from" : "failed: the stronghold's under the sea at " + spot.toShortString() + ", no shore within 96 to dig down from";
                if (horiz(g.position(), Vec3.atCenterOf(from)) > 3) { g.tasks.add(new Task.GoTo(surface(level, from), 1.0)); g.skillQueue.addFirst(again);
                    ClaudeMod.LOGGER.info("[Claude eye] the eye went down at {}, {}: to the {} at {} ({} off) to dig to it from there (EyeHunt)", spot.toShortString(), h.fromDry ? "over water too much for his stone (y " + h.wetY + ")" : "under the sea", h.fromDry ? "dry ground" : "shore", from.toShortString(), (int) horiz(Vec3.atCenterOf(from), Vec3.atCenterOf(spot)));
                    return (h.fromDry ? "water under the eye's spot " + spot.toShortString() + ": to dry ground at " : "the stronghold's under the sea at " + spot.toShortString() + ": to the shore at ") + from.toShortString() + " to dig to it from there"; }
                h.spot = spot.immutable(); h.shore = (int) horiz(Vec3.atCenterOf(from), Vec3.atCenterOf(spot)); h.tunnelY = Math.min(h.fromDry ? h.tunnelY : Integer.MAX_VALUE, floorMin(level, from, spot) - 6); // (feet 6 under the sea floor: 4 of rock over his head; the lowest floor on the whole way from his start, not the spot's own: live 06:42 12-12 the floor y 55 at the spot, y 50 and lower by the shore, the tunnel at y 50 into the sea; stage 2128)
                h.digAt = g.blockPosition(); h.dig = toward(g.blockPosition(), spot).getOpposite(); // (down on the dry land first, the first leg away from the water: dig())
                ClaudeMod.LOGGER.info("[Claude eye] at the {} {}: a staircase down here first (a spiral, its first leg {}, away from the water), then level at y {} to the spot {} under the {} ({}) (EyeHunt)", h.fromDry ? "dry ground" : "shore", h.digAt.toShortString(), h.dig.getName(), h.tunnelY, spot.toShortString(), h.fromDry ? "water his staircase met" : "sea", h.fromDry ? "the lowest of it y " + h.wetY + ", the sea floor's lowest on the way y " + floorMin(level, from, spot) : "its floor's lowest on the way y " + floorMin(level, from, spot));
                return dig(g, level, h, again);
            }
            if (horiz(g.position(), Vec3.atCenterOf(spot)) > 3) { g.tasks.add(new Task.GoTo(surface(level, spot), 1.0)); g.skillQueue.addFirst(again); return "to where the eye went down, " + spot.toShortString(); }
            h.digAt = g.blockPosition(); h.dig = g.getDirection();
            ClaudeMod.LOGGER.info("[Claude eye] at the spot the eye went down, {}: a staircase down to the stronghold, heading {} (EyeHunt)", h.digAt.toShortString(), h.dig.getName());
            return dig(g, level, h, again);
        }
        // eyes on hand
        if (eyes(g) == 0) {
            boolean canCraft = g.inventory.count(x -> x.is(Items.ENDER_PEARL)) > 0 && g.inventory.count(x -> x.is(Items.BLAZE_POWDER) || x.is(Items.BLAZE_ROD)) > 0;
            if (!canCraft) return "failed: no eyes of ender and nothing to make one (a pearl and blaze powder each): " + h.throwsMade.size() + " throws so far";
            g.skillQueue.addFirst(again); g.skillQueue.addFirst(new Skills.Step("obtain", "ender_eye", 1));
            return "out of eyes: making one (a pearl and blaze powder)";
        }
        // where to throw from
        Vec3 me = g.getEyePosition();
        BlockPos est = estimate(h);
        if (last == null) return throwEye(g, level, h, again, "the first throw");
        if (est == null) {
            if (h.second == null) { double a = last.angle() + Math.PI / 4, d = st.count() > 1 ? st.count() : 200; h.second = BlockPos.containing(last.from().x + Math.cos(a) * d, g.getY(), last.from().z + Math.sin(a) * d);
                if (h.throwsMade.size() >= 2) { a = last.angle(); h.second = BlockPos.containing(last.from().x + Math.cos(a) * d, g.getY(), last.from().z + Math.sin(a) * d); } // (two that don't cross: on along the last one, then again)
                ClaudeMod.LOGGER.info("[Claude eye] one heading so far: the next throw from {}, {} off it, so the two lines cross (EyeHunt)", h.second.toShortString(), (int) d); }
            if (horiz(g.position(), Vec3.atCenterOf(h.second)) > 6) return walkToward(g, level, h.second, again, "to throw again from " + h.second.toShortString());
            h.second = null; return throwEye(g, level, h, again, "the second throw, off the first line");
        }
        double toEst = horiz(g.position(), Vec3.atCenterOf(est));
        if (toEst > 300 && !h.viaTried) { String n = viaNether(g, h, est, toEst, again); if (n != null) return n; }
        if (toEst > 24) return walkToward(g, level, est, again, "to the estimate " + est.toShortString() + " (" + (int) toEst + " off)");
        if (horiz(last.from(), me) < 16) { h.throwsMade.remove(h.throwsMade.size() - 1); } // (thrown here already and it rose: the estimate is off; that throw counts again as a fresh line from here)
        return throwEye(g, level, h, again, "at the estimate");
    }

    /** Far off: through his nearest lit portal, est/8 in the Nether, a portal built there from carried obsidian, out by the estimate (an expert's 8:1). Null: walking is cheaper. */
    static String viaNether(ClaudeEntity g, Hunt h, BlockPos est, double toEst, Skills.Step again) {
        PortalMap.Portal p = null; double pd = Double.MAX_VALUE;
        for (PortalMap.Portal q : PortalMap.net(g).portals) if (PortalMap.OW.equals(q.dim) && "lit".equals(q.state)) { double d = horiz(g.position(), Vec3.atCenterOf(q.at)); if (d < pd) { pd = d; p = q; } }
        if (p == null) return null;
        BlockPos ne = PortalMap.partnerSpot(p), to = new BlockPos(Math.floorDiv(est.getX(), 8), ne.getY(), Math.floorDiv(est.getZ(), 8));
        int obs = g.inventory.count(x -> x.is(Items.OBSIDIAN)); boolean lighter = g.inventory.count(x -> x.is(Items.FLINT_AND_STEEL) || x.is(Items.FIRE_CHARGE)) > 0;
        boolean kit = obs >= 10 && lighter;
        double cost = pd + horiz(Vec3.atCenterOf(ne), Vec3.atCenterOf(to)) * com.claudemod.entity.nav.NetherRoute.offRoad(g) + 100 + (kit ? 0 : 300); // (+100: the frame and two crossings; +300: the kit got first)
        if (cost >= toEst) { if (h.viaSaid == null || !h.viaSaid.equals(est)) { h.viaSaid = est.immutable(); ClaudeMod.LOGGER.info("[Claude eye] estimate {} is {} off: walking; the Nether way by portal #{} {} off prices {} (its {} in the Nether x{} the Nether's off-road, the frame and two crossings 100{}) (EyeHunt.viaNether)", est.toShortString(), (int) toEst, p.id, (int) pd, (int) cost, (int) horiz(Vec3.atCenterOf(ne), Vec3.atCenterOf(to)), String.format("%.1f", com.claudemod.entity.nav.NetherRoute.offRoad(g)), kit ? "" : ", the kit got first 300: " + obs + " obsidian of 10, lighter " + lighter); } return null; } // (a silent path is a bug: World 20 walked 1,451 blocks at 15:45 12-13 and nothing said why)
        if (!kit) {
            if (h.viaKit) { ClaudeMod.LOGGER.info("[Claude eye] the Nether way to {} would save {} blocks but the kit didn't come ({} obsidian of 10, lighter {}): walking (EyeHunt.viaNether)", est.toShortString(), (int) (toEst - cost), obs, lighter); return null; }
            h.viaKit = true; g.skillQueue.addFirst(again);
            if (!lighter) g.skillQueue.addFirst(new Skills.Step("obtain", "flint_and_steel", 1));
            if (obs < 10) g.skillQueue.addFirst(new Skills.Step("make_obsidian", "obsidian", 10 - obs));
            ClaudeMod.LOGGER.info("[Claude eye] estimate {} is {} off: the Nether is about {} by portal #{}; first the kit for a portal out there ({} obsidian of 10, lighter {}) (EyeHunt.viaNether)", est.toShortString(), (int) toEst, (int) cost, p.id, obs, lighter);
            return "the stronghold's " + (int) toEst + " off: through the Nether is shorter, so " + (obs < 10 && !lighter ? (10 - obs) + " obsidian and a flint and steel" : obs < 10 ? (10 - obs) + " more obsidian" : "a flint and steel") + " first, for a portal out by it";
        }
        h.viaTried = true; h.via = to;
        g.tasks.add(new Task.GoTo(p.at, 3)); g.skillQueue.addFirst(again); g.skillQueue.addFirst(new Skills.Step("enter_portal", "", 1));
        ClaudeMod.LOGGER.info("[Claude eye] estimate {} is {} off: through portal #{} at {}, to {}, {} in the Nether, a portal there out (about {} against {} walking) (EyeHunt.viaNether)", est.toShortString(), (int) toEst, p.id, p.where(), to.getX(), to.getZ(), (int) cost, (int) toEst);
        return "the stronghold's " + (int) toEst + " off: through my portal and " + (int) horiz(Vec3.atCenterOf(ne), Vec3.atCenterOf(to)) + " in the Nether to " + to.getX() + ", " + to.getZ() + ", a portal out there";
    }

    /** In the Nether on the way: to est/8 (at his own height), then a portal from his obsidian, out, and the hunt goes on. */
    static String netherLeg(ClaudeEntity g, Hunt h, Skills.Step again) {
        BlockPos to = new BlockPos(h.via.getX(), g.getBlockY(), h.via.getZ()); double off = horiz(g.position(), Vec3.atCenterOf(to));
        if (off > 16) { g.tasks.add(new Task.GoTo(to, 4)); g.skillQueue.addFirst(again); return "through the Nether to " + to.getX() + ", " + to.getZ() + ", under the stronghold estimate (" + (int) off + " to go)"; }
        h.via = null;
        g.skillQueue.addFirst(again); g.skillQueue.addFirst(new Skills.Step("enter_portal", "", 1)); g.skillQueue.addFirst(new Skills.Step("build_portal", "", 1));
        ClaudeMod.LOGGER.info("[Claude eye] in the Nether under the estimate at {}: a portal from my obsidian, then out (EyeHunt.netherLeg)", g.blockPosition().toShortString());
        return "under the stronghold estimate in the Nether: a portal here from my obsidian, then out";
    }

    /** Test hook: a throw on record as if watched. */
    public static void testThrow(ClaudeEntity g, Throw t) { hunt(g).throwsMade.add(t); }

    static Direction toward(BlockPos from, BlockPos to) { int dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ(); return Math.abs(dx) >= Math.abs(dz) ? (dx >= 0 ? Direction.EAST : Direction.WEST) : (dz >= 0 ? Direction.SOUTH : Direction.NORTH); }

    /** The nearest dry ground within r of the spot, 2 back from any water, in loaded chunks; null: none. */
    static BlockPos shore(ServerLevel level, BlockPos spot, int rMin, int r, List<BlockPos> bad) {
        for (int d = Math.max(2, rMin + (rMin & 1)); d <= r; d += 2) { BlockPos best = null; double bd = Double.MAX_VALUE;
            for (int x = -d; x <= d; x += 2) for (int z = -d; z <= d; z += 2) { if (Math.max(Math.abs(x), Math.abs(z)) != d) continue;
                BlockPos q = spot.offset(x, 0, z); if (!level.hasChunkAt(q)) continue; boolean nearBad = false; for (BlockPos b : bad) if (Math.abs(b.getX() - q.getX()) <= 8 && Math.abs(b.getZ() - q.getZ()) <= 8) nearBad = true; if (nearBad) continue;
                BlockPos top = surface(level, q); if (level.getBlockState(top.below()).getCollisionShape(level, top.below()).isEmpty()) continue;
                boolean wet = false; for (int a = -2; a <= 2 && !wet; a++) for (int b = -2; b <= 2 && !wet; b++) wet = !level.getFluidState(surface(level, top.offset(a, 0, b)).below()).isEmpty(); // (2 back from the water's edge: the first steps down mustn't touch it)
                if (wet) continue;
                double dq = x * x + z * z; if (dq < bd) { bd = dq; best = top.immutable(); } }
            if (best != null) return best; }
        return null;
    }

    /** The sea floor's lowest point between his start and the spot (the box they span, every other block): the level tunnel runs under all of it. What a player reads off the water on the way across. */
    static int floorMin(ServerLevel level, BlockPos from, BlockPos spot) {
        int lo = Integer.MAX_VALUE;
        for (int x = Math.min(from.getX(), spot.getX()); x <= Math.max(from.getX(), spot.getX()); x += 2) for (int z = Math.min(from.getZ(), spot.getZ()); z <= Math.max(from.getZ(), spot.getZ()); z += 2) { BlockPos q = new BlockPos(x, spot.getY(), z);
            if (!level.hasChunkAt(q) || level.getFluidState(surface(level, q).below()).isEmpty()) continue; // (dry land on the way: no sea floor)
            lo = Math.min(lo, level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, q).getY()); }
        return lo == Integer.MAX_VALUE ? level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, spot).getY() : lo;
    }

    static int eyes(ClaudeEntity g) { return g.inventory.count(x -> x.is(Items.ENDER_EYE)); }
    static double horiz(Vec3 a, Vec3 b) { double dx = a.x - b.x, dz = a.z - b.z; return Math.sqrt(dx * dx + dz * dz); }
    static BlockPos surface(ServerLevel level, BlockPos p) { return level.isLoaded(p) ? level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p) : p; } // (land not loaded reads as the world's floor: the point's own height instead; live 12:30 12-09, a walk to 527, -64, 1567 dug a stair toward bedrock 1,600 off; stage 1968)

    /** Where two rising throws' lines cross, ahead of both: of all his throws the pair whose lines cross widest. A heading is read off the eye itself (exact: vanilla flies it straight at the stronghold), so lines half a degree apart cross true; throws along one line don't. Null with fewer than two, or none half a degree apart. (Was the last two, 5 degrees: a second throw 141 off the line reads under 5 for any stronghold past 1600 blocks, live 12-04: "estimate none yet" 6 throws running, an eye at risk each; stage 1850.) */
    static BlockPos estimate(Hunt h) {
        List<Throw> up = new ArrayList<>(); for (Throw t : h.throwsMade) if (!t.down()) up.add(t);
        Throw a = null, b = null; double widest = Math.sin(Math.toRadians(0.5));
        for (int i = 0; i < up.size(); i++) for (int j = i + 1; j < up.size(); j++) { double d = Math.abs(Math.sin(up.get(j).angle() - up.get(i).angle())); if (d >= widest) { widest = d; a = up.get(i); b = up.get(j); } }
        if (a == null) return null;
        double ax = Math.cos(a.angle()), az = Math.sin(a.angle()), bx = Math.cos(b.angle()), bz = Math.sin(b.angle());
        double den = ax * bz - az * bx;
        double wx = b.from().x - a.from().x, wz = b.from().z - a.from().z;
        double ta = (wx * bz - wz * bx) / den, tb = (wx * az - wz * ax) / den;
        if (ta < 0 || tb < 0) return null; // (they cross behind him: not where the eyes went)
        return BlockPos.containing(a.from().x + ax * ta, a.from().y, a.from().z + az * ta);
    }

    static String walkToward(ClaudeEntity g, ServerLevel level, BlockPos to, Skills.Step again, String why) {
        Vec3 d = Vec3.atCenterOf(to).subtract(g.position()); double len = Math.sqrt(d.x * d.x + d.z * d.z), leg = Math.min(len, 96);
        BlockPos step = surface(level, BlockPos.containing(g.getX() + d.x / len * leg, g.getY(), g.getZ() + d.z / len * leg));
        g.tasks.add(new Task.GoTo(step, 2.0)); g.skillQueue.addFirst(again);
        return "walking " + why + ", " + (int) len + " to go";
    }

    static String throwEye(ClaudeEntity g, ServerLevel level, Hunt h, Skills.Step again, String which) {
        if (!g.onGround() && !g.isInWater()) { g.tasks.add(new Task.Wait(10, false)); g.skillQueue.addFirst(again); return "landing first, then the throw"; } // (mid-jump only: afloat he never lands, and a player throws an eye treading water; live 12-02 the throw spot was open water and the wait ran till it was stopped as a circle, stage 1843)
        if (!level.canSeeSky(g.blockPosition().above()) && surface(level, g.blockPosition()).getY() > g.blockPosition().getY() + 1) { BlockPos up = surface(level, g.blockPosition()); g.tasks.add(new Task.GoTo(up, 2.0)); g.skillQueue.addFirst(again); ClaudeMod.LOGGER.info("[Claude eye] {} from under a roof at {}: up to open sky at {} first, where he can watch it fly (EyeHunt)", which, g.blockPosition().toShortString(), up.toShortString()); return "up to the surface first, an eye's thrown under open sky"; } // (the user: "he threw an eye from inside of his mine"; a roof is ground over him: on the ground with only leaves above he throws, as a player under a tree does, the eye flies through them. Live 12-04 16:33 a mangrove canopy: "up to open sky" at his own feet 42 times, stage 1849)
        g.getNavigation().stop();
        if (!g.hold(s -> s.is(Items.ENDER_EYE))) return "failed: couldn't get an eye in hand";
        g.setXRot(-20f);
        int before = eyes(g); Vec3 from = new Vec3(g.getX(), g.getY(0.5), g.getZ());
        g.useHeld(); // (vanilla EnderEyeItem: the eye flies to the nearest stronghold, or nothing happens with none in the world)
        EyeOfEnder eye = level.getEntitiesOfClass(EyeOfEnder.class, g.getBoundingBox().inflate(3), e -> e.isAlive() && e.tickCount < 3).stream().findFirst().orElse(null);
        if (eye == null && testStronghold != null) { BlockPos target = testStronghold.apply(g);
            if (target != null) { ItemStack st = g.getMainHandItem(); eye = new EyeOfEnder(level, g.getX(), g.getY(0.5), g.getZ()); eye.setItem(st); eye.signalTo(target); level.addFreshEntity(eye); st.shrink(1); } } // (the test world's stand-in for the world's own stronghold: vanilla's eye, made as vanilla makes it)
        if (eye == null) { ClaudeMod.LOGGER.info("[Claude eye] threw an eye at {} and it didn't fly: no stronghold in this world, or not this dimension (EyeHunt)", g.blockPosition().toShortString()); return "failed: the eye didn't fly: there's no stronghold it can find from here"; }
        h.eye = eye.getUUID(); h.eyeFrom = from; h.thrownAt = now(g);
        ClaudeMod.LOGGER.info("[Claude eye] {}: threw an eye at {} ({} eyes left) (EyeHunt)", which, g.blockPosition().toShortString(), eyes(g));
        g.tasks.add(new Task.Wait(25, false)); g.skillQueue.addFirst(again);
        return "threw an eye of ender (" + which + "), watching where it goes";
    }

    static boolean strongholdBlock(net.minecraft.world.level.block.state.BlockState s) {
        return s.is(Blocks.STONE_BRICKS) || s.is(Blocks.MOSSY_STONE_BRICKS) || s.is(Blocks.CRACKED_STONE_BRICKS) || s.is(Blocks.CHISELED_STONE_BRICKS) || s.is(Blocks.INFESTED_STONE_BRICKS) || s.is(Blocks.INFESTED_MOSSY_STONE_BRICKS) || s.is(Blocks.INFESTED_CRACKED_STONE_BRICKS) || s.is(Blocks.IRON_BARS) || s.is(Blocks.END_PORTAL_FRAME);
    }

    /** A step of the staircase, or done: stronghold blocks beside a cell he opened. */
    static String dig(ClaudeEntity g, ServerLevel level, Hunt h, Skills.Step again) {
        BlockPos f = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ());
        for (BlockPos q : BlockPos.betweenClosed(f.offset(-2, -2, -2), f.offset(2, 3, 2))) {
            if (!strongholdBlock(level.getBlockState(q))) continue;
            var hit = level.clip(new net.minecraft.world.level.ClipContext(g.getEyePosition(), Vec3.atCenterOf(q), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g));
            if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK || !hit.getBlockPos().equals(q)) continue; // (seen: the first block on the line from his eyes; never one behind the stone, even with the room's own air on its far side)
            h.found = q.immutable();
            ClaudeMod.LOGGER.info("[Claude eye] stone bricks at {} ({}), {} steps down from {}: the stronghold. Stopping here (EyeHunt)", h.found.toShortString(), level.getBlockState(q).getBlock().getName().getString(), h.steps, h.digAt.toShortString());
            return "done: broke into the stronghold, " + level.getBlockState(q).getBlock().getName().getString().toLowerCase() + " at " + h.found.toShortString() + " (" + h.steps + " steps down)";
        }
        if (h.steps > 0 && horiz(Vec3.atCenterOf(f), Vec3.atCenterOf(h.stepAt != null ? h.stepAt : h.digAt)) > 6 + 3 && restartAtSpot(g, h, f, "he's away from his staircase")) { g.skillQueue.addFirst(again); return "back to the eye's spot to dig down there"; } // (the planner's "explore" took him 90 blocks off up a new stair; the next run dug on from there)
        if ((h.steps > stairCap(level, h) || f.getY() <= level.getMinBuildHeight() + 5) && restartAtSpot(g, h, f, "no bricks in " + h.steps + " steps")) { g.skillQueue.addFirst(again); return "back to the eye's spot to dig down there"; }
        if (h.steps > stairCap(level, h) || f.getY() <= level.getMinBuildHeight() + 5) { String why = "failed: " + h.steps + " steps down and no stone bricks (at " + f.toShortString() + ")"; h.digAt = null; h.steps = 0; h.stepAt = null; h.shore = 0; return why; } // (the dig given up starts over on the next try: kept, every find_stronghold after it failed at once with the same 127 steps, live 16:02 12-09)
        if (h.fromDry && h.wetSeen) h.tunnelY = Math.min(h.tunnelY, Math.max(level.getMinBuildHeight() + 6, h.wetY - 6)); // (the tunnel 6 under the lowest water met so far: deep water across his level ahead lowers it, and he steps on down under it, as a player does; live 16:01 12-09 at y 45 it closed the way north and he went back and forth east and west, 82 "steps" in one place, stage 1977)
        boolean across = h.shore > 0 && h.spot != null && horiz(Vec3.atCenterOf(f), Vec3.atCenterOf(h.spot)) > 6; // (from the shore: on toward the spot, level once under the sea floor; the spiral at the spot)
        if (h.fromDry && h.shore > 0 && !across && h.digAt != null && !h.digAt.equals(h.goodStart)) { h.goodStart = h.digAt.immutable(); ClaudeMod.LOGGER.info("[Claude eye] the tunnel from {} got under the water to the eye's spot: that start kept for another try (EyeHunt)", h.goodStart.toShortString()); }
        boolean descent = across && f.getY() > h.tunnelY; // (from the shore: down to the tunnel's level where he stands, on dry land, as a player does; toward the sea on the way down, each start 2 back of the water's edge had the sea in his own cell 6 steps down, three starts in 15 min, live 06:42-06:57 12-12; stage 2128)
        if (across && !descent) h.dig = toward(f, h.spot); Direction aim = h.dig; String aimWhy = null; StringBuilder shut = new StringBuilder(); boolean waterShut = false;
        for (int pass = 0; pass < 2; pass++) for (int turn = 0; turn < 4; turn++) { // a dry way first; else water by the cut walled off with his stone and dug on, as a player digs past an aquifer (live 12:16 12-09: "fluid or bedrock every way" at y 52 and 55 under a beach, the stronghold given up; stage 1969). Lava still turns him.
            Direction d = h.dig; boolean level0 = across && f.getY() <= h.tunnelY; BlockPos next = level0 ? f.relative(d) : f.relative(d).below();
            BlockPos[] cut = level0 ? new BlockPos[] {f.relative(d).above(), f.relative(d)} : new BlockPos[] {f.relative(d).above(), f.relative(d), next};
            java.util.Set<BlockPos> wet = new java.util.LinkedHashSet<>(); boolean ok = true, openBelow = false; String why = null;
            BlockPos fl = next.below(); var flf = level.getFluidState(fl);
            if (level.getBlockState(fl).getCollisionShape(level, fl).isEmpty()) { boolean deepFl = flf.isSource() && level.getFluidState(fl.below()).isSource(); if (deepFl && flf.is(net.minecraft.tags.FluidTags.WATER)) { h.wetY = h.wetSeen ? Math.min(h.wetY, fl.below().getY()) : fl.below().getY(); h.wetSeen = true; } if (pass == 1 && !flf.isEmpty() && !flf.is(net.minecraft.tags.FluidTags.LAVA) && !deepFl) wet.add(fl.immutable()); else if (pass == 1 && flf.isEmpty()) openBelow = true; /* (open space under the step: opened, looked over, dropped into when fit; stage 1980) */ else { ok = false; why = flf.isEmpty() ? "no floor at " + fl.toShortString() : deepFl ? "deep water under its floor at " + fl.toShortString() : flf.is(net.minecraft.tags.FluidTags.LAVA) ? "lava under its floor" : "water under its floor"; } } // (a floor over deep water is a step onto a lake: no floor of his stone there, the way is closed like a step into it; the floor block's stand spot was down in the lake, stage 1976)
            if (across && pass == 0 && h.prevAt != null && (f.relative(d).equals(h.prevAt) || next.equals(h.prevAt))) { ok = false; why = "straight back the way he came"; } // (toward the spot a dry way never doubles back: live 16:01 and 16:32 12-09 at 534, 45, 1575 water beside the way north failed its dry pass, east was dry, toward() then said west, back: 80 "steps" in two cells, twice; stage 1979)
            for (BlockPos c : cut) { if (level.getBlockState(c).getDestroySpeed(level, c) < 0) { ok = false; why = "unbreakable at " + c.toShortString(); }
                if (level.getFluidState(c).isSource() && level.getFluidState(c.below()).isSource()) { ok = false; why = "deep water at " + c.toShortString(); if (level.getFluidState(c.below()).is(net.minecraft.tags.FluidTags.WATER)) { h.wetY = h.wetSeen ? Math.min(h.wetY, c.below().getY()) : c.below().getY(); h.wetSeen = true; } } // (the step itself into deep water, a source over a source, a lake or an aquifer (a layer's water run down into the cell under it is a flow, not deep): no wall of his stone keeps that out, the way goes into it, not past it; a single layer is filled and dug through. Live 14:58 12-09: 16 and 17 cells "walled off" a step, into the aquifer; stage 1976)
                for (Direction n : Direction.values()) { BlockPos q = c.relative(n); var fs = level.getFluidState(q); if (fs.isEmpty()) continue; if (pass == 0 || fs.is(net.minecraft.tags.FluidTags.LAVA)) { ok = false; if (why == null || fs.is(net.minecraft.tags.FluidTags.LAVA)) why = (fs.is(net.minecraft.tags.FluidTags.LAVA) ? "lava" : "water") + " by it at " + q.toShortString(); } else wet.add(q.immutable()); } }
            net.minecraft.world.item.Item plug = null; if (ok && !wet.isEmpty()) for (net.minecraft.world.item.Item it : new net.minecraft.world.item.Item[] {Items.COBBLESTONE, Items.COBBLED_DEEPSLATE, Items.DIRT, Items.NETHERRACK}) if (g.getInventory().countItem(it) >= wet.size()) { plug = it; break; }
            for (BlockPos q : wet) { h.wetY = h.wetSeen ? Math.min(h.wetY, q.getY()) : q.getY(); h.wetSeen = true; } // (the water met, walled off or not: its lowest cell sets the level to pass under it)
            if (!ok || !wet.isEmpty() && plug == null) { if (ok) why = wet.size() + " water cells by it, more than his stone"; if (d == aim && aimWhy == null) aimWhy = why; if (pass == 1) { shut.append(d.getName()).append(": ").append(why).append("; "); if (why != null && why.contains("water")) waterShut = true; } h.dig = h.dig.getClockWise(); continue; }
            if (across && d != aim) ClaudeMod.LOGGER.info("[Claude eye] the way {} from {} toward the spot {} closed ({}): going {} (pass {}) (EyeHunt)", aim.getName(), f.toShortString(), h.spot.toShortString(), aimWhy, d.getName(), pass == 0 ? "dry" : "walled"); // (why the tunnel left its line, said: two live failures at that corner left no reason in the log)
            if (openBelow) { // open space under the step (a cave, a ravine): open it, look over the edge, drop in when the fall is fit to take, the bucket clutch counted, as a player does (live 17:18 12-09: the spiral at 530, 31, 1569 over a cave 18 deep, "no floor" every way, the search failed; stage 1980)
                BlockPos col = f.relative(d); boolean opened = true; for (BlockPos c : cut) if (!level.getBlockState(c).getCollisionShape(level, c).isEmpty()) opened = false;
                if (!opened) {
                    for (BlockPos q : wet) g.tasks.add(new Task.Place(q, plug));
                    for (BlockPos c : cut) if (!level.getBlockState(c).isAir()) g.tasks.add(new Task.Break(c.immutable()));
                    g.skillQueue.addFirst(again); ClaudeMod.LOGGER.info("[Claude eye] open space under the way {} from {} (no floor at {}): opening it to look over the edge (EyeHunt)", d.getName(), f.toShortString(), fl.toShortString());
                    return "opening the way " + d.getName() + ": open space under it, a look over the edge next";
                }
                var fd = com.claudemod.entity.nav.Leaps.drop(g, level, f, col, 0);
                if (!fd.ok()) { why = "open space under it: " + fd.why(); if (d == aim && aimWhy == null) aimWhy = why; shut.append(d.getName()).append(": ").append(why).append("; "); h.dig = h.dig.getClockWise(); continue; }
                g.tasks.add(new Task.Leap(f.immutable(), fd.land(), com.claudemod.entity.nav.Leaps.DROP, fd.down(), fd.hp())); h.steps++; h.stepAt = fd.land(); h.prevAt = f.immutable(); g.skillQueue.addFirst(again);
                ClaudeMod.LOGGER.info("[Claude eye] open space under the way {} from {}: a drop of {} onto {} ({} HP) into it (EyeHunt)", d.getName(), f.toShortString(), fd.down(), fd.onto(), com.claudemod.entity.nav.Leaps.fmt(fd.hp()));
                return "dropping into the open space under the staircase: " + fd.down() + " down onto " + fd.onto();
            }
            for (BlockPos q : wet) g.tasks.add(new Task.Place(q, plug));
            if (!wet.isEmpty()) ClaudeMod.LOGGER.info("[Claude eye] water by the staircase at {} going {}: walling off {} with {} and digging on: {} (EyeHunt)", f.toShortString(), d.getName(), wet.size(), net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(plug).getPath(), wet.stream().map(q -> q.toShortString() + (level.getFluidState(q).isSource() ? " source" : " flow") + (q.equals(f) || q.equals(f.above()) ? " (his own cell)" : "")).toList()); // (the cells named: live 13:51-13:54 12-09 his own cell was among them, water in the staircase from somewhere unnamed)
            for (BlockPos c : cut) if (!level.getBlockState(c).isAir()) g.tasks.add(new Task.Break(c.immutable()));
            g.tasks.add(new Task.GoTo(next.immutable(), 0.3)); h.steps++; h.stepAt = next.immutable(); h.prevAt = f.immutable(); g.skillQueue.addFirst(again);
            if (h.steps % 3 == 0 && (!across || descent)) h.dig = h.dig.getClockWise(); // a square spiral round the spot, 3 steps a side, 12 down a turn: straight on, he'd be 50 blocks off the eye's spot by y 20 (the user: "shouldn't he wrap?")
            if (h.steps % 5 == 0) for (Direction side : new Direction[]{d.getClockWise(), d.getCounterClockWise()}) { BlockPos w = f.relative(d).relative(side); if (level.getBlockState(w).isFaceSturdy(level, w, side.getOpposite())) { g.tasks.add(new Task.WallTorch(f.relative(d).immutable(), side)); break; } } // a torch every 5 steps on the side wall, like a player's stairs (the user: "torches for sure")
            if (h.steps % 8 == 1) ClaudeMod.LOGGER.info("[Claude eye] staircase step {} going {}, down to y {} (EyeHunt)", h.steps, d.getName(), next.getY());
            return "digging a staircase down to the stronghold (step " + h.steps + ", y " + next.getY() + ")";
        }
        ClaudeMod.LOGGER.info("[Claude eye] every way from {} closed: {}(EyeHunt)", f.toShortString(), shut); // (said: at 531, 31, 1566 live 16:46 12-09 the spiral stopped with no reason in the log, and the water fallback took it 62 off)
        if (restartAtSpot(g, h, f, "fluid or bedrock every way")) { g.skillQueue.addFirst(again); return "fluid all round here: back to the eye's spot to dig down there"; }
        BlockPos spot0 = h.spot != null ? h.spot : h.digAt;
        if (h.wetSeen && spot0 != null && waterShut) { // water every way and more of it than his stone walls off: as a player goes round an aquifer, from dry ground farther off, down to under the lowest water met and level to the spot (the sea's shore way; live 14:58 12-09, World 18: 16 and 17 water cells a step under the beach at 527, 66, 1567, 11 cobblestone, "fluid or bedrock every way", then 27 min lost to the stone for it; stage 1976)
            if (h.shore > 0 && h.digAt != null) { h.badStarts.add(h.digAt.immutable()); if (h.digAt.equals(h.goodStart)) h.goodStart = null; ClaudeMod.LOGGER.info("[Claude eye] the dry start {} flooded on the way: left for good ({} left so far) (EyeHunt)", h.digAt.toShortString(), h.badStarts.size()); }
            int ty = Math.max(level.getMinBuildHeight() + 6, h.wetY - 6), min = Math.max(16, surface(level, spot0).getY() - ty + 8); // (far enough off to be down at the tunnel's level before the spot: a step down a block on)
            if (min <= 96 && shore(level, spot0, min, 96, h.badStarts) != null) {
                ClaudeMod.LOGGER.info("[Claude eye] water by the staircase at {} every way, lowest y {}, more than his stone walls off: from dry ground {}+ off the eye's spot {}, level at y {} under it (EyeHunt)", f.toShortString(), h.wetY, min, spot0.toShortString(), ty);
                h.spot = spot0.immutable(); h.fromDry = true; h.shoreMin = min; h.tunnelY = ty; h.digAt = null; h.steps = 0; h.stepAt = null; h.shore = 0; g.skillQueue.addFirst(again);
                return "water every way under the eye's spot, more than my stone: from dry ground " + min + "+ off, under it at y " + ty;
            }
        }
        h.digAt = null; h.steps = 0; h.stepAt = null; h.shore = 0; h.shoreMin = 0; // (the next try starts over, the dry ground's ring with it: kept, every find_stronghold after it failed at once at the same dry start, live 16:47 12-09)
        return "failed: every way from " + f.toShortString() + " closed (" + shut.toString().trim() + ")";
    }

    /** The staircase ended away from where the eye went down (the old straight one ran 71 blocks off it, live 00:24): back to the spot, a fresh spiral from there. Once only (steps reset; the spot is kept). */
    /**
     * The steps a staircase gets before it's given up: down from where it began to the bottom of the world (a stronghold's top sits
     * anywhere from there up to y 53: vanilla puts it below sea level at random), and eye.stair_slack_steps for steps across. Was a
     * flat 80: World 20, 16:01 12-13, "81 steps down and no stone bricks (at 1246, -6, 1040)" with the stronghold's top at y -28
     * under that spot, then a new staircase from the top, stopped the same way, three times (stage 2351).
     */
    static int stairCap(ServerLevel level, Hunt h) { return (h.digAt == null ? 80 : Math.max(0, h.digAt.getY() - (level.getMinBuildHeight() + 5))) + (int) Weights.w("eye.stair_slack_steps", 20) + h.shore; }
    static boolean restartAtSpot(ClaudeEntity g, Hunt h, BlockPos f, String why) {
        if (h.spot == null && h.digAt != null) h.spot = h.digAt.immutable(); // (the staircase began at the eye's spot; h.spot stays null when his pickup reflex took the eye first, and the restart never fired, live 00:26)
        if (h.spot == null || h.shore > 0 || horiz(Vec3.atCenterOf(f), Vec3.atCenterOf(h.spot)) <= 6) return false; // (dug to from the shore: back at the spot is the sea)
        ClaudeMod.LOGGER.info("[Claude eye] staircase at {} stopped ({}), {} off the eye's spot {}: back there for a spiral down (EyeHunt)", f.toShortString(), why, (int) horiz(Vec3.atCenterOf(f), Vec3.atCenterOf(h.spot)), h.spot.toShortString());
        h.digAt = null; h.steps = 0; h.stepAt = null; return true;
    }
}
