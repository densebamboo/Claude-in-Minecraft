package com.claudemod.entity.life;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.Tags;

/**
 * What he knows of the things around him, the way a player does (the user, 2026-10-29: "the senses of the player"): what he SEES,
 * what he HEARS, and what is right on him. Everything else in the world is unknown to him, whatever the server knows.
 *
 * Sight: a player's screen at Quake Pro FOV (110 degrees vertical, 16:9, so about 137 across) about where his head points,
 * out to 20 chunks for blocks and to each entity type's own client tracking range (what a player's client is even sent), with
 * the line of sight blocked by anything opaque (glass, leaves, fences and water let it through; lava doesn't). Something he saw
 * stays known for 10 s where he last saw it (it went round the corner, it's still there).
 * Hearing: every sound the server plays, within that sound's vanilla range (16 blocks at volume 1, more when louder), through
 * walls as in the game; the source placed from the sound alone: exact close by, the error growing with distance (about a tenth
 * of it across, a quarter up and down, the way stereo and loudness tell a player). Heard things stay known for 5 s.
 * Touch: anything within 2.5 blocks, and whatever hits him (with a turn of the head toward it, like the screen tilt).
 * He turns his head to a hostile he hears but can't see, the way a player turns to a groan behind him.
 */
public final class Perception {
    private Perception() {}

    public static final double FOV_V = 110, ASPECT = 16.0 / 9.0;
    static final double TAN_V = Math.tan(Math.toRadians(FOV_V / 2)), TAN_H = TAN_V * ASPECT; // half-height, half-width of the view at distance 1
    public static final int RENDER = 20 * 16; // 20 chunks
    static final double TOUCH = 2.5;
    static final int SEEN_MEMORY = 200, HEARD_MEMORY = 100, FELT_MEMORY = 100, TURN_FOR = 30;

    public enum How { SEEN, HEARD, FELT }
    /** One thing he knows of: what, where he believes it is, when, and how he knows. lies: of a thing on the ground, what he saw it is; once somebody has taken it the game has nothing in it any more. */
    public record Contact(UUID id, EntityType<?> type, Vec3 at, int tick, How how, String sound, ItemStack lies) {
        Contact(UUID id, EntityType<?> type, Vec3 at, int tick, How how, String sound) { this(id, type, at, tick, how, sound, ItemStack.EMPTY); }
        Contact(Entity e, int tick) { this(e.getUUID(), e.getType(), e.position(), tick, How.SEEN, null, e instanceof ItemEntity i ? i.getItem().copy() : ItemStack.EMPTY); }
    }

    static final class Mind { // what he saw, heard and felt with this body in this world: gone with either (mind())
        final int body; final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> world; Mind(ClaudeEntity g) { body = g.getId(); world = g.level().dimension(); }
        final Map<UUID, Contact> seen = new HashMap<>(), heard = new HashMap<>(), felt = new HashMap<>();
        Vec3 view, viewed; int viewTick, cameTick = -100; Entity came; // (his last look: which way, from where; who turned up in it)
        final Map<UUID, Contact> tagged = new HashMap<>(); // players whose nametag he saw (their spot only)
        int spinLeft, spinEnd = -100000; UUID askFor; // a full turn round in progress, when the last one ended, whom to ask after it
        final ArrayDeque<Contact> sounds = new ArrayDeque<>(); // the latest sounds, for his account of what's about
        final ArrayDeque<HeardLava> lava = new ArrayDeque<>();
        Vec3 turnTo; int turnTick = -1000;
        final java.util.Map<java.util.UUID, double[]> lookedFor = new java.util.HashMap<>(); // per source he turned to and didn't see: x, y, z, distance then
        int turns; // (tests: how many times a sound turned him)
        final Map<UUID, Integer> lookedEmpty = new HashMap<>(); // a creeper's last spot seen without it, when (it makes no sound standing: only that says it left)
    }
    private static final Map<UUID, Mind> minds = new HashMap<>();
    private static final List<WeakReference<ClaudeEntity>> listeners = new ArrayList<>();
    static Mind mind(ClaudeEntity g) { return minds.compute(g.getUUID(), (k, m) -> m != null && m.body == g.getId() && m.world == g.level().dimension() ? m : new Mind(g)); }

    // ---- sight ----

    /** Every 4 ticks: what is in view now. Called after his work's own tick, so a turn to a sound wins over the idle head. */
    public static void tick(ClaudeEntity g) {
        if (g.level().isClientSide) return;
        if (listeners.stream().noneMatch(r -> r.get() == g)) { listeners.removeIf(r -> r.get() == null || r.get().isRemoved()); listeners.add(new WeakReference<>(g)); }
        Mind m = mind(g); ServerLevel level = (ServerLevel) g.level(); int now = g.tickCount;
        if (m.spinLeft > 0) { // the turn round: 12 degrees a tick, a full circle in 1.5 s, his sight with it
            m.spinLeft--; float yaw = g.getYRot() + 12f; if (com.claudemod.body.Body.on()) g.getLookControl().setLookAt(g.getEyePosition().add(Vec3.directionFromRotation(0, yaw).scale(8))); else { g.setYRot(yaw); g.yBodyRot = yaw; g.setYHeadRot(yaw); } lookNow(g); // (the new body turns him itself, while he's at nothing: Body.tick)
            if (m.spinLeft % 5 == 0) { scanFluids(g, level); scanStructures(g, level); scanSigns(g, level); } // (a look round sees what faces him as he turns, 60 degrees a scan inside his view: the lava and water, a structure's blocks, a spawner; never all round at once)
            if (m.spinLeft % 10 == 0) FarSight.scan(g, level, false); // (and the horizon all round)
            if (m.spinLeft == 0) {
                m.spinEnd = now; com.claudemod.ClaudeMod.LOGGER.info("[Claude sense] looked all the way round (Perception.tick)");
                if (m.askFor != null) { UUID id = m.askFor; m.askFor = null; var pl = level.getPlayerByUUID(id); if (pl != null) Whereabouts.askWhere(g, pl); } // nothing turned up: now he asks (askWhere checks again)
            }
            return;
        }
        if (m.turnTo != null && now - m.turnTick <= TURN_FOR && !precise(g)) {
            g.getLookControl().setLookAt(m.turnTo.x, m.turnTo.y, m.turnTo.z);
            if (!com.claudemod.body.Body.on() && g.getNavigation().isDone() && !(g.currentTask instanceof Task.GoTo)) { // standing: the whole of him turns (a head alone stops at the shoulder), about a quarter turn a tick like a flick of the mouse
                float want = (float) Math.toDegrees(Math.atan2(-(m.turnTo.x - g.getX()), m.turnTo.z - g.getZ()));
                float yaw = g.getYRot() + net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(want - g.getYRot()), -45f, 45f);
                g.setYRot(yaw); g.yBodyRot = yaw; g.setYHeadRot(yaw);
            }
        }
        if (now % 20 == 2) scanFluids(g, level); // (the lava and water he can see, each second)
        if (now % 20 == 9) drips(g, level); // (the drips he can see under a block with lava or water on it, each second: the client's own particles)
        if (now % 20 == 12) scanStructures(g, level); // (the structures he can see, each second)
        if (now % FarSight.SCAN_EVERY == 23) FarSight.scan(g, level, false); // (far off, every 3 s: his rays out to 320, the Nether's fog at 96)
        else if (now % 15 == 8 && com.claudemod.body.Body.on()) FarSight.scan(g, level, false, Math.floorMod(now - 23, FarSight.SCAN_EVERY) / 15); // (and between them right, behind and left of him: an arena 45 off behind him he never knew of, stage 3124)
        if (com.claudemod.body.Body.on()) { FarSight.ships(g, level); if (now % 100 == 61) FarSight.names(g, level); if (g.mind != null) g.mind.heart.tick(g, level); }
        if (now % 20 == 7) scanSigns(g, level); // (the hazard blocks he can see, each second)
        if (now % 20 == 17) earLava(g, level); // (the lava he can hear, each second: the client's own sampling)
        if (now % 4 != 0) return;
        lookNow(g); if (now % 20 == 0) for (Contact c : new ArrayList<>(m.seen.values())) if (now - c.tick <= 8 && level.getEntity(c.id) instanceof net.minecraft.world.entity.Mob mob) Bestiary.watch(g, mob);
        if (now % 200 == 0) { int keep = (int) (20 * Math.max(60, Weights.w("perception.creeper_memory_s", 120))); m.seen.values().removeIf(c -> now - c.tick > (c.type() == EntityType.CREEPER ? keep : 20 * 60)); m.heard.values().removeIf(c -> now - c.tick > (c.type() == EntityType.CREEPER ? keep : 20 * 60)); m.felt.values().removeIf(c -> now - c.tick > 20 * 60); m.lookedEmpty.values().removeIf(k -> now - k > keep); }
    }

    /** A look round where his head points, now (each 4 ticks, and when he turns to set off somewhere). */
    public static void lookNow(ClaudeEntity g) {
        Mind m = mind(g); int now = g.tickCount; Vec3 f = g.getViewVector(1f), of = m.view, from = m.viewed; boolean on = of != null && now - m.viewTick <= 8 && now - m.cameTick > TURN_FOR; var was = on ? new HashMap<>(m.seen) : null; lookAlong(g, f); m.view = f; m.viewed = g.getEyePosition(); m.viewTick = now; if (!on) return;
        Vec3 r = of.cross(new Vec3(0, 1, 0)); r = r.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : r.normalize(); Vec3 u = r.cross(of).normalize();
        for (Contact c : m.seen.values()) if (c.tick == now && (!was.containsKey(c.id) || now - was.get(c.id).tick > SEEN_MEMORY) && inView(from, of, r, u, c.at) && ((ServerLevel) g.level()).getEntity(c.id) instanceof LivingEntity e && !(e instanceof net.minecraft.world.entity.decoration.ArmorStand)) { m.came = e; m.cameTick = now; return; } // (his last look had that spot in it, and nobody there: what only his own turn brings into view hasn't turned up)
    }
    /** Who or what has just turned up before his eyes, for the moment a noise would have them; null: nobody. */
    public static Entity came(ClaudeEntity g) { Mind m = mind(g); return m.came != null && g.tickCount - m.cameTick <= TURN_FOR && seesNow(g, m.came) ? m.came : null; }

    /** A look round, the four quarters, as a player does before choosing where to hole up (a second's turn of the mouse). */
    public static void glance(ClaudeEntity g) {
        float yaw = g.getYRot();
        for (int k = 0; k < 4; k++) { double a = Math.toRadians(yaw + 90 * k); lookAlong(g, new Vec3(-Math.sin(a), 0, Math.cos(a))); }
    }

    /** The same with his head up and down too: what a player does who looks for a thing. */
    public static void lookAll(ClaudeEntity g) {
        glance(g); for (int k = 0; k < 8; k++) lookAlong(g, Vec3.directionFromRotation(k < 4 ? -50 : 50, g.getYRot() + 90 * k));
    }

    static void lookAlong(ClaudeEntity g, Vec3 f) {
        Mind m = mind(g); ServerLevel level = (ServerLevel) g.level(); int now = g.tickCount;
        Vec3 eye = g.getEyePosition();
        Vec3 r = f.cross(new Vec3(0, 1, 0)); r = r.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : r.normalize(); Vec3 u = r.cross(f).normalize();
        for (net.minecraft.world.entity.player.Player pl : level.players()) if (pl != g && tagSeen(level, pl, eye, f, r, u)) m.tagged.put(pl.getUUID(), new Contact(pl.getUUID(), pl.getType(), pl.position(), now, How.SEEN, "nametag"));
        for (Entity e : level.getEntities(g, g.getBoundingBox().inflate(RENDER), e -> e.isAlive() && !(e instanceof ExperienceOrb))) {
            if (sees(g, level, e, eye, f, r, u)) { m.seen.put(e.getUUID(), new Contact(e, now)); if (e instanceof net.minecraft.world.entity.npc.Villager) FarSight.villager(g, level, e.position()); }
            else if (e.distanceTo(g) <= TOUCH) m.felt.put(e.getUUID(), new Contact(e.getUUID(), e.getType(), e.position(), now, How.FELT, null));
        }
        for (UUID id : new ArrayList<>(m.heard.keySet())) checkSpot(level, m, id, eye, f, r, u, now);
        for (UUID id : new ArrayList<>(m.seen.keySet())) checkSpot(level, m, id, eye, f, r, u, now);
    }
    /** A creeper's last spot in his view, clear to it, and no creeper seen this look: the spot is empty, it has moved on. */
    private static void checkSpot(ServerLevel level, Mind m, UUID id, Vec3 eye, Vec3 f, Vec3 r, Vec3 u, int now) {
        Contact c = null; for (Contact k : new Contact[] {m.seen.get(id), m.heard.get(id), m.felt.get(id)}) if (k != null && (c == null || k.tick() > c.tick())) c = k; // (its latest spot only: an older one is empty because it moved)
        if (c == null || c.type() != EntityType.CREEPER || c.tick() >= now) return;
        Vec3 p = c.at().add(0, 0.9, 0); if (inView(eye, f, r, u, p) && clear(level, eye, p)) m.lookedEmpty.put(c.id(), now);
    }
    /** Where he last sensed it, however long ago (null: never). */
    public static Vec3 lastAt(ClaudeEntity g, Entity e) { Mind m = mind(g); Contact best = null; for (Contact c : new Contact[] {m.seen.get(e.getUUID()), m.heard.get(e.getUUID()), m.felt.get(e.getUUID())}) if (c != null && (best == null || c.tick > best.tick)) best = c; return best == null ? null : best.at; }

    /** How long since he last saw, heard or felt it, in seconds (never: forever). */
    public static double quietS(ClaudeEntity g, Entity e) { Mind m = mind(g); int last = Integer.MIN_VALUE; for (Contact c : new Contact[] {m.seen.get(e.getUUID()), m.heard.get(e.getUUID()), m.felt.get(e.getUUID())}) if (c != null) last = Math.max(last, c.tick); return last == Integer.MIN_VALUE ? Double.POSITIVE_INFINITY : (g.tickCount - last) / 20.0; }
    /** How long a silent one still counts as about to him: three of its own sound gaps. */
    public static double keptS(net.minecraft.world.entity.Mob m) { return Math.max(HEARD_MEMORY, m.getAmbientSoundInterval() * 3) / 20.0; }
    /** Nothing of it is on the screen: a spectator, or an invisible one. Of that one the game still draws what it wears and holds, its fire and its glow, and near by its potion's swirls (main, 12-23 13:16: the user in full iron 4 blocks before him, and six times "nobody there"; stage 3374). */
    static boolean undrawn(ClaudeEntity g, Entity e) {
        return e.isSpectator() || e.isInvisibleTo(g) && !e.isOnFire() && !e.isCurrentlyGlowing() && !(e instanceof LivingEntity l && (java.util.Arrays.stream(EquipmentSlot.values()).anyMatch(l::hasItemInSlot) || l.distanceTo(g) < 32 && l.getActiveEffects().stream().anyMatch(MobEffectInstance::isVisible)));
    }
    /** In his view right now: in the screen's frustum, within its type's range, no farther than the game draws one its size, less far in the dark, nothing opaque between (any of its eye, middle, feet). f null: whichever way he turns. */
    public static boolean sees(ClaudeEntity g, ServerLevel level, Entity e, Vec3 eye, Vec3 f, Vec3 r, Vec3 u) {
        if (undrawn(g, e)) return false;
        double range = Math.min(FarSight.reach(g), Math.max(4, e.getType().clientTrackingRange()) * 16);
        if (e.getBoundingBox().getCenter().distanceTo(eye) > range) return false;
        // shortcut: in the dark as far as it's drawn, times how bright the screen shows it (a zombie in pitch dark 17 blocks, on a clear night 53, by day 128): reckoned, not measured on a player; take it up when he misses what a player beside him sees
        // (a dropped item, measured on a player's own screen, 4 to 38 off: at dusk and at midnight as plain as it's drawn far, dim with no light at all, but there; stage 2034)
        double lit = e instanceof ItemEntity || e.isOnFire() || e.getLightLevelDependentMagicValue() >= 1 || g.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION) ? 1 : light(level, BlockPos.containing(e.getEyePosition()));
        if (!e.shouldRenderAtSqrDistance(e.distanceToSqr(eye) * Mth.square(Entity.getViewScale() / DRAWN / lit))) return false;
        for (Vec3 p : new Vec3[] {e.getEyePosition(), e.getBoundingBox().getCenter(), e.position().add(0, 0.1, 0)}) {
            if ((f == null || inView(eye, f, r, u, p)) && clear(level, eye, p)) return true;
        }
        return false;
    }
    /** The game's view scale at 20 chunks and "Entity Distance" 100 %, what a player has who touched nothing (LevelRenderer sets it for the one at the screen, and a server has none). */
    private static final double DRAWN = 2.5;
    /** How bright the screen shows that spot, 0 to 1, at the standard "Brightness": the sums of LightTexture, which only a client has, in grey. */
    static double light(ServerLevel l, BlockPos p) {
        double sun = 1 - 0.8 * l.getSkyDarken() / 11, x = 1.5 * glow(l, LightLayer.BLOCK, p) + glow(l, LightLayer.SKY, p) * (sun * 0.95 + 0.05) * (sun * 0.65 + 0.35);
        x = l.dimensionType().effectsLocation().equals(BuiltinDimensionTypes.END_EFFECTS) ? Math.min(1, x) * 0.75 + 0.25 : Math.min(1, x * 0.96 + 0.03); // (the End is lit all over)
        x = (x + 1 - Math.pow(1 - x, 4)) / 2; return x * 0.96 + 0.03;
    }
    private static double glow(ServerLevel l, LightLayer of, BlockPos p) { double f = l.getBrightness(of, p) / 15.0; return Mth.lerp(l.dimensionType().ambientLight(), f / (4 - 3 * f), 1); }
    public static final double NAMETAG = 64; // vanilla's label distance for players
    /** Their nametag in his view: within 64, in the frustum; a standing player's label through blocks (see-through), a sneaking one's only in the open; none for an invisible one. A spectator's counts (the user's ruling). */
    static boolean tagSeen(ServerLevel level, net.minecraft.world.entity.player.Player p, Vec3 eye, Vec3 f, Vec3 r, Vec3 u) {
        if (p.isRemoved() || (p.isInvisible() && !p.isSpectator())) return false;
        Vec3 tag = p.position().add(0, p.getBbHeight() + 0.5, 0);
        if (tag.distanceTo(eye) > NAMETAG || !inView(eye, f, r, u, tag)) return false;
        return !p.isDiscrete() || clear(level, eye, tag);
    }
    /** Their nametag seen within the last {@code ticks}: where it was. Null otherwise. */
    public static Contact taggedWithin(ClaudeEntity g, Entity e, int ticks) { Contact c = mind(g).tagged.get(e.getUUID()); return c != null && g.tickCount - c.tick() <= ticks && c.tick() <= g.tickCount ? c : null; }
    /** A full turn round (1.5 s), and whom to ask after it if it turns up nothing. */
    public static void lookRound(ClaudeEntity g, UUID askAfter) { Mind m = mind(g); if (m.spinLeft <= 0) { m.spinLeft = 30; com.claudemod.ClaudeMod.LOGGER.info("[Claude sense] looking all the way round (Perception.lookRound)"); } if (askAfter != null) m.askFor = askAfter; }
    /** He finished a turn round within the last {@code ticks}. */
    public static boolean lookedRound(ClaudeEntity g, int ticks) { Mind m = mind(g); return m.spinLeft == 0 && g.tickCount - m.spinEnd <= ticks; }
    public static boolean turningRound(ClaudeEntity g) { return mind(g).spinLeft > 0; }
    public static void forget(ClaudeEntity g, Entity e) { Mind m = mind(g); UUID id = e.getUUID(); m.seen.remove(id); m.heard.remove(id); m.felt.remove(id); m.tagged.remove(id); } // (tests: out of mind)
    static boolean inView(Vec3 eye, Vec3 f, Vec3 r, Vec3 u, Vec3 p) {
        Vec3 v = p.subtract(eye); double z = v.dot(f);
        return z > 0.05 && Math.abs(v.dot(r) / z) <= TAN_H && Math.abs(v.dot(u) / z) <= TAN_V;
    }
    /** Nothing opaque on the line (stops(); two layers of leaves seen through, the third stops it, as FarSight.cast; lava: not). */
    public static boolean clear(ServerLevel level, Vec3 from, Vec3 to) {
        if (from.distanceToSqr(to) > 512.0 * 512.0) return false; // (past any view distance: no sight, and no ray stepping across the world)
        BlockPos fromCell = BlockPos.containing(from), toCell = BlockPos.containing(to); int[] leaves = {0};
        Boolean ok = BlockGetter.traverseBlocks(from, to, level, (lv, pos) -> {
            if (pos.equals(fromCell) || pos.equals(toCell)) return null;
            if (!FarSight.there(level, pos.getX() >> 4, pos.getZ() >> 4)) return Boolean.FALSE; // land not loaded: no sight into it, as for a player, and no chunk loaded to look (Loops 11-08: a sight line to the mock millions off loaded every chunk on the way, the test server hung)
            var s = lv.getBlockState(pos); if (s.isAir()) return null;
            if (lv.getFluidState(pos).is(FluidTags.LAVA)) return Boolean.FALSE;
            if (s.is(net.minecraft.tags.BlockTags.LEAVES) && ++leaves[0] >= 3) return Boolean.FALSE; // (a forest is a wall)
            return stops(s, lv, pos).clip(from, to, pos) != null ? Boolean.FALSE : null;
        }, lv -> Boolean.TRUE);
        return ok == null || ok;
    }
    /** Where his eyes can be without a step: as he stands, or leaning out over an edge, sneaking. */
    public static List<Vec3> eyes(ClaudeEntity g) {
        ServerLevel l = g.serverLevel(); Vec3 eye = g.getEyePosition(); List<Vec3> out = new ArrayList<>(List.of(eye));
        for (int k = 0; k < 4; k++) { Vec3 e = eye.add(k == 0 ? 0.79 : k == 1 ? -0.79 : 0, -0.35, k == 2 ? 0.79 : k == 3 ? -0.79 : 0); if (clear(l, eye, e) && !l.getBlockState(BlockPos.containing(e)).canOcclude()) out.add(e); }
        return out;
    }
    /** That cell seen from there, however far off: a side it turns to that eye is open, and nothing opaque before its middle or that side. */
    public static boolean sees(ServerLevel level, Vec3 eye, BlockPos q) {
        Vec3 at = Vec3.atCenterOf(q), d = eye.subtract(at); List<Vec3> to = new ArrayList<>();
        for (var a : net.minecraft.core.Direction.Axis.values()) { double off = d.get(a); BlockPos by = q.relative(a, off > 0 ? 1 : -1); if (Math.abs(off) > 0.51 && FarSight.there(level, by) && !level.getBlockState(by).isSolidRender(level, by)) to.add(at.with(a, at.get(a) + 0.49 * Math.signum(off))); }
        return !to.isEmpty() && (clear(level, eye, at) || to.stream().anyMatch(p -> clear(level, eye, p)));
    }
    /**
     * What of a block a look stops at. One the game takes for solid: its shape. The others: what its own camera stops at, so a door, a shulker box, a bed; nothing of glass, bars and whatever he walks through.
     * And see-through besides: ice and the like, what's climbed (a ladder's rungs), leaves (clear() counts them).
     */
    static VoxelShape stops(BlockState s, BlockGetter l, BlockPos p) {
        return s.canOcclude() ? s.getShape(l, p) : s.getBlock() instanceof HalfTransparentBlock || s.getRenderShape() == net.minecraft.world.level.block.RenderShape.INVISIBLE && !s.hasBlockEntity() /* (a barrier: nobody sees one) */ || s.is(BlockTags.CLIMBABLE) || s.is(BlockTags.LEAVES) || s.is(Tags.Blocks.GLASS_BLOCKS) ? Shapes.empty() : s.getVisualShape(l, p, CollisionContext.empty());
    }
    /** A block in his view now (in the frustum, out to 20 chunks, its centre or an open face with nothing opaque before it). */
    public static boolean seesBlock(ClaudeEntity g, ServerLevel level, BlockPos b) {
        Vec3 eye = g.getEyePosition(), f = g.getViewVector(1f), c = Vec3.atCenterOf(b);
        if (c.distanceTo(eye) > FarSight.reach(g)) return false;
        Vec3 r = f.cross(new Vec3(0, 1, 0)); r = r.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : r.normalize(); Vec3 u = r.cross(f).normalize();
        if (!inView(eye, f, r, u, c)) return false;
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            BlockPos n = b.relative(d); if (!FarSight.there(level, n, n) || level.getBlockState(n).canOcclude()) continue; // (a covered face)
            Vec3 face = c.add(d.getStepX() * 0.49, d.getStepY() * 0.49, d.getStepZ() * 0.49);
            if (clear(level, eye, face)) return true;
        }
        return false;
    }

    /** Doing something with his hands at a block or a station: his eyes are on that, not turned to a sound. */
    static boolean precise(ClaudeEntity g) {
        Task t = g.currentTask;
        return t instanceof Task.Break || t instanceof Task.Place || t instanceof Task.Pillar || t instanceof Task.FurnaceLoad || t instanceof Task.FurnaceTake || t instanceof Task.Deposit || t instanceof Task.Attack || t instanceof Task.WallTorch
                || g.isUsingItem() && g.getUseItem().is(net.minecraft.world.item.Items.SHIELD); // a raised shield faces what it's up for: an arrow from behind doesn't swing it round (live 08:18 World 17: turned to the skeleton that hit him 3 ticks before the creeper's bang)
    }

    // ---- hearing ----

    public static void onSoundAt(net.neoforged.neoforge.event.PlayLevelSoundEvent.AtPosition e) { heard(e.getLevel(), e.getPosition(), null, e.getSound(), e.getSource(), e.getNewVolume()); }
    public static void onSoundFrom(net.neoforged.neoforge.event.PlayLevelSoundEvent.AtEntity e) { if (e.getEntity() != null) heard(e.getLevel(), e.getEntity().position(), e.getEntity(), e.getSound(), e.getSource(), e.getNewVolume()); }

    /** What the game sends as a number, and only a client knows the sound to (LevelRenderer.levelEvent; left out: what only the one who does it hears, and a jukebox). (Death 37 on 12-23: a blaze's shots from 30 off, out of his view, threw him off his bridge, and not a sound of them.) */
    public static void heardEvent(ClaudeEntity g, int id, BlockPos pos, int data) {
        var s = switch (id) {
            case 1000 -> SoundEvents.DISPENSER_DISPENSE; case 1001 -> SoundEvents.DISPENSER_FAIL; case 1002 -> SoundEvents.DISPENSER_LAUNCH; case 1004 -> SoundEvents.FIREWORK_ROCKET_SHOOT; case 1009 -> SoundEvents.FIRE_EXTINGUISH;
            case 1015 -> SoundEvents.GHAST_WARN; case 1016 -> SoundEvents.GHAST_SHOOT; case 1017 -> SoundEvents.ENDER_DRAGON_SHOOT; case 1018 -> SoundEvents.BLAZE_SHOOT; case 1019 -> SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR; case 1020 -> SoundEvents.ZOMBIE_ATTACK_IRON_DOOR; case 1021 -> SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR; case 1022 -> SoundEvents.WITHER_BREAK_BLOCK;
            case 1023 -> SoundEvents.WITHER_SPAWN; case 1024 -> SoundEvents.WITHER_SHOOT; case 1025 -> SoundEvents.BAT_TAKEOFF; case 1026 -> SoundEvents.ZOMBIE_INFECT; case 1027 -> SoundEvents.ZOMBIE_VILLAGER_CONVERTED; case 1028 -> SoundEvents.ENDER_DRAGON_DEATH; case 1029 -> SoundEvents.ANVIL_DESTROY; case 1030 -> SoundEvents.ANVIL_USE; case 1031 -> SoundEvents.ANVIL_LAND;
            case 1033 -> SoundEvents.CHORUS_FLOWER_GROW; case 1034 -> SoundEvents.CHORUS_FLOWER_DEATH; case 1035 -> SoundEvents.BREWING_STAND_BREW; case 1038 -> SoundEvents.END_PORTAL_SPAWN; case 1039 -> SoundEvents.PHANTOM_BITE; case 1040 -> SoundEvents.ZOMBIE_CONVERTED_TO_DROWNED; case 1041 -> SoundEvents.HUSK_CONVERTED_TO_ZOMBIE; case 1042 -> SoundEvents.GRINDSTONE_USE; case 1044 -> SoundEvents.SMITHING_TABLE_USE; case 1045 -> SoundEvents.POINTED_DRIPSTONE_LAND;
            case 1048 -> SoundEvents.SKELETON_CONVERTED_TO_STRAY; case 1049 -> SoundEvents.CRAFTER_CRAFT; case 1050 -> SoundEvents.CRAFTER_FAIL; case 1501 -> SoundEvents.LAVA_EXTINGUISH; case 1503 -> SoundEvents.END_PORTAL_FRAME_FILL; case 2001 -> net.minecraft.world.level.block.Block.stateById(data).getSoundType().getBreakSound(); case 2006 -> SoundEvents.DRAGON_FIREBALL_EXPLODE; case 2002, 2007 -> SoundEvents.SPLASH_POTION_BREAK;
            case 3000 -> SoundEvents.END_GATEWAY_SPAWN; case 3001 -> SoundEvents.ENDER_DRAGON_GROWL; case 3007 -> SoundEvents.SCULK_SHRIEKER_SHRIEK; case 3012 -> SoundEvents.TRIAL_SPAWNER_SPAWN_MOB; case 3013, 3019 -> SoundEvents.TRIAL_SPAWNER_DETECT_PLAYER; case 3014 -> SoundEvents.TRIAL_SPAWNER_EJECT_ITEM; case 3015 -> SoundEvents.VAULT_ACTIVATE; case 3016 -> SoundEvents.VAULT_DEACTIVATE; case 3020 -> SoundEvents.TRIAL_SPAWNER_OMINOUS_ACTIVATE; case 3021 -> SoundEvents.TRIAL_SPAWNER_SPAWN_ITEM; default -> null; };
        if (s == null) return; Vec3 at = Vec3.atCenterOf(pos), eye = g.getEyePosition(); if (id == 1023 || id == 1028 || id == 1038) at = eye.add(at.subtract(eye).normalize().scale(2)); // (heard all over the world, only which way: LevelRenderer.globalLevelEvent)
        heard(g, g.level(), at, null, net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(s), SoundSource.HOSTILE, id == 3001 ? 64 : id >= 1015 && id <= 1017 || id == 3000 ? 10 : id >= 1018 && id <= 1048 || id == 3007 ? 2 : 1);
    }
    /** A blast: its packet goes to all within 64, and only their own game makes the sound of it (ClientLevel.explode by ClientPacketListener). */
    public static void heardBlast(ClaudeEntity g, net.minecraft.network.protocol.game.ClientboundExplodePacket x) { Vec3 at = new Vec3(x.getX(), x.getY(), x.getZ()), est = estimate(g, at, g.getEyePosition().distanceTo(at)); mind(g).sounds.addFirst(new Contact(null, null, est, g.tickCount, How.HEARD, x.getExplosionSound().value().getLocation().getPath())); if (tells(g)) g.mind.heard(x.getExplosionSound(), null, est); }
    /** What a sound is to his ear, by its own name: what lives or stands there where it's their everyday voice ("zombie", "lava"), else what it does too ("chest open", "zombie attack_wooden_door"). */
    public static String name(String sound) { return sound.startsWith("block.") && sound.endsWith(".step") ? "steps" : sound.replaceFirst("^(entity|block)\\.(generic\\.)?", "").replaceFirst("(?<=.)\\.(ambient|step|hurt|death|pop)(_[a-z_]+)?$", "").replace('.', ' '); }
    /** What kind he takes it for: the one his eyes have had, else the one its sound names (a cave spider's is a spider's). Null: neither, only steps or a blow. */
    public static EntityType<?> kind(ClaudeEntity g, Entity e) { Mind m = mind(g); return m.seen.containsKey(e.getUUID()) ? e.getType() : m.heard.containsKey(e.getUUID()) ? byEar(m.heard.get(e.getUUID())) : null; }
    private static EntityType<?> byEar(Contact c) {
        var all = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE; if (c.type != null) for (String s : c.sound.split("\\.")) for (String mod : List.of(all.getKey(c.type).getNamespace(), "minecraft")) { var k = all.getOptional(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(mod, s)); if (k.isPresent()) return k.get(); }
        return null;
    }
    /** One he knows of, for all that's told of it: "a zombie 4 off, south", "a spider about 11 south-east, above (by ear)". Where he last had it, not where it is. (12-25: "a cave_spider 11 off (out of your sight)" through solid rock, and he had never seen one) */
    public static String about(ClaudeEntity g, Entity e) {
        Mind m = mind(g); boolean seen = m.seen.containsKey(e.getUUID()), heard = m.heard.containsKey(e.getUUID()); var kind = kind(g, e); Vec3 at = believedAt(g, e); if (at == null) at = lastAt(g, e); if (at == null) at = e.position();
        return (kind != null ? "a " + com.claudemod.director.Knowledge.id(kind) : heard ? name(m.heard.get(e.getUUID()).sound) : "something") + (seen ? " " : " about ") + Math.round(at.distanceTo(g.position())) + (seen ? " off, " : " ") + compassOf(at.subtract(g.position())) + (!seen ? heard ? " (by ear)" : "" : seesNow(g, e) || g.sees(e) ? "" : " (out of your sight)");
    }
    /** What his ears wrote down out of his sight a second ago, for the check that his mind has it (Mind.untold). */
    public static List<Contact> lately(ClaudeEntity g) { return mind(g).sounds.stream().filter(c -> c.how == How.HEARD && c.type != EntityType.PLAYER && g.tickCount - c.tick >= 20 && g.tickCount - c.tick < 40).toList(); }
    /** That spot is before his eyes now, nothing in between. */
    public static boolean before(ClaudeEntity g, Vec3 at) { if (!FarSight.there(g.level(), g.blockPosition(), BlockPos.containing(at))) return false; Vec3 f = g.getViewVector(1f), r = f.cross(new Vec3(0, 1, 0)); r = r.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : r.normalize(); return inView(g.getEyePosition(), f, r, r.cross(f).normalize(), at) && clear((ServerLevel) g.level(), g.getEyePosition(), at); }
    /** The creatures before his eyes this moment. */
    public static List<net.minecraft.world.entity.Mob> inSight(ClaudeEntity g) { return mind(g).seen.values().stream().filter(c -> g.tickCount - c.tick <= 8).map(c -> ((ServerLevel) g.level()).getEntity(c.id)).filter(e -> e instanceof net.minecraft.world.entity.Mob && e.isAlive()).map(e -> (net.minecraft.world.entity.Mob) e).toList(); }
    /** He has heard it since that many ticks ago: its shot, as it went off. */
    public static boolean heardSince(ClaudeEntity g, Entity e, int ticks) { Contact h = mind(g).heard.get(e.getUUID()); return h != null && g.tickCount - h.tick <= ticks; }

    static void heard(net.minecraft.world.level.Level lv, Vec3 at, Entity from, Holder<SoundEvent> sound, SoundSource src, float volume) { heard(null, lv, at, from, sound, src, volume); }
    /** (only: for him alone, as a packet to him is; null: for all of them) */
    private static void heard(ClaudeEntity only, net.minecraft.world.level.Level lv, Vec3 at, Entity from, Holder<SoundEvent> sound, SoundSource src, float volume) {
        if (lv.isClientSide || sound == null || src == SoundSource.MUSIC || src == SoundSource.RECORDS || src == SoundSource.WEATHER || src == SoundSource.AMBIENT || src == SoundSource.VOICE) return;
        double range = sound.value().getRange(volume);
        for (var ref : listeners) {
            ClaudeEntity g = ref.get(); if (g == null || only != null && g != only || g.isRemoved() || g.level() != lv) continue;
            double d = g.getEyePosition().distanceTo(at); if (d > range) continue;
            Entity src0 = from;
            if (src0 == null && (g.clicking() || src != SoundSource.HOSTILE && g.position().distanceToSqr(at) < 0.01)) continue; // his own: the sound of a click of his in mid-use (his bucket poured or filled, a block set), or a sound from the very spot he stands on (his steps, his meal, his bucket, his throw: that one's on the channel of the creatures, stage 3142). "Whatever stands where the sound came from" gave those to the zombie standing on him, and his sword was drawn for it in the middle of the bucket's use (World 21's copy 12-17 08:13:04, stage 2583)
            if (src0 == null) { // whose it is: whatever stands where the sound came from
                double best = 1.0;
                for (Entity e : lv.getEntities(g, new AABB(at, at).inflate(1.0), Entity::isAlive)) { double dd = e.position().distanceTo(at); if (dd < best) { best = dd; src0 = e; } }
                if (src0 == null && g.position().distanceTo(at) < 1.0) continue; // (his own steps and digging)
            }
            if (src0 == g) continue;
            Vec3 est = estimate(g, at, d);
            String id = sound.value().getLocation().getPath();
            if (src0 == null && id.startsWith("block.lava")) { heardLava(g, at, d, id); continue; } // lava popping, a lava bucket, lava hissing: a spot by ear
            Mind m = mind(g); int now = g.tickCount;
            Contact c = new Contact(src0 == null ? null : src0.getUUID(), src0 == null ? null : src0.getType(), est, now, How.HEARD, id);
            if (src0 != null) m.heard.put(src0.getUUID(), c);
            if (src0 instanceof net.minecraft.world.entity.npc.Villager) FarSight.villager(g, (ServerLevel) lv, est);
            if (src0 != null) FortressScout.heard(g, est, src0.getType(), d); // (a blaze or wither skeleton: a fortress by ear)
            boolean inView = src0 == null ? before(g, at) || FarSight.there(lv, g.blockPosition(), BlockPos.containing(at)) && seesBlock(g, (ServerLevel) lv, BlockPos.containing(at)) : m.seen.containsKey(src0.getUUID()) && now - m.seen.get(src0.getUUID()).tick <= 8; /* (a chest he sees open is no news by ear) */ m.sounds.addFirst(inView ? new Contact(c.id, c.type, est, now, How.SEEN, id) : c); while (m.sounds.size() > 24) m.sounds.removeLast();
            heardSign(g, lv, est, d, src0, id); // (a sculk sensor's clicks, a spawner's mobs: a hazard known by ear)
            boolean hostile = com.claudemod.director.MobCard.threat(src0, g); // (zombified piglins, endermen, a mod's that starts nothing, a piglin with gold on him: no threat till after someone)
            boolean seenNow = inView;
            if (!seenNow && !(src0 instanceof net.minecraft.world.entity.player.Player) && tells(g)) g.mind.heard(sound, src0, est); // (where people are is Whereabouts' to say)
            if (src0 != null && seenNow) m.lookedFor.remove(src0.getUUID()); // (seen: the next time it's out of sight is news again)
            double[] lf = src0 == null ? null : m.lookedFor.get(src0.getUUID());
            if (hostile && !seenNow && d <= 24 && lf != null && est.distanceTo(new Vec3(lf[0], lf[1], lf[2])) <= 4 && d > lf[3] - 3) { if (now % 200 < 2) com.claudemod.ClaudeMod.LOGGER.info("[Claude sense] heard the {} again {} blocks off, where he looked for it already (not closer): not turning (Perception.heard)", src0.getType().getDescription().getString(), (int) d); continue; } // a groan through rock he's placed: no new look
            if (hostile && !seenNow && d <= 24 && src0 != null) { m.lookedFor.put(src0.getUUID(), new double[] {est.x, est.y, est.z, d}); m.turns++; if (m.lookedFor.size() > 32) m.lookedFor.clear(); }
            if (hostile && d <= 6 && !com.claudemod.body.Body.on()) com.claudemod.entity.goals.WorkGoal.drawFor(g, src0, d); // (heard close: the sword out before it's on him)
            if (hostile && !seenNow && d <= 24) { if (m.turnTo == null || now - m.turnTick > 40) com.claudemod.ClaudeMod.LOGGER.info("[Claude sense] heard a {} {} blocks off (about {}), not in sight: turning to it", src0 == null ? "mob" : src0.getType().getDescription().getString(), (int) d, net.minecraft.core.BlockPos.containing(est).toShortString()); m.turnTo = est.add(0, 1, 0); m.turnTick = now; } // a groan behind him: he turns to it
        }
    }
    public static int soundTurns(ClaudeEntity g) { return mind(g).turns; } // (tests)
    /** Where he places a sound heard from d away: exact close by, a tenth of the distance off across and a quarter up or down far off. */
    public static final double EAR_V = 0.25; // (his ear's height error a block past 2)
    static Vec3 estimate(ClaudeEntity g, Vec3 at, double d) {
        java.util.Random rnd = new java.util.Random(Double.doubleToLongBits(at.x) * 31 + Double.doubleToLongBits(at.z) * 17 + g.tickCount);
        double h = 0.1 * Math.max(0, d - 2), v = EAR_V * Math.max(0, d - 2);
        double a = rnd.nextDouble() * Math.PI * 2, rr = rnd.nextDouble() * h;
        return at.add(Math.cos(a) * rr, (rnd.nextDouble() * 2 - 1) * v, Math.sin(a) * rr);
    }

    /**
     * The enemies he sensed lately (seen, heard or felt), within r of where he sensed them, for as long as three of that mob's own
     * sound gaps: under a lid a zombie is only heard, and one silent for 5 s is still standing on it to a player.
     */
    public static List<net.minecraft.world.entity.Mob> lately(ClaudeEntity g, double r) {
        Mind m = mind(g); int now = g.tickCount; List<net.minecraft.world.entity.Mob> out = new ArrayList<>();
        for (Entity e : g.level().getEntities(g, g.getBoundingBox().inflate(r + 16), x -> x.isAlive() && com.claudemod.director.MobCard.threat(x, g))) {
            net.minecraft.world.entity.Mob mob = (net.minecraft.world.entity.Mob) e; Contact last = null;
            // (a calm zombified piglin or enderman, a spider in the light, is no threat: World 17 05:31, 3+ min in his hole at 2 HP for one heard 7 off, stage 764; 04:24, 16 min on his tower at 3 HP for a spider wandering in the sun, stage 1031)
            for (Contact c : new Contact[] {m.seen.get(e.getUUID()), m.heard.get(e.getUUID()), m.felt.get(e.getUUID())}) if (c != null && (last == null || c.tick > last.tick)) last = c;
            boolean silent = mob instanceof net.minecraft.world.entity.monster.Creeper; // (no sound standing: three quiet ambient intervals say nothing about it leaving; World 17 02:50 11-09, forgotten 12 s after it was heard at his pillar's foot, he dug down onto it; stage 1148)
            if (silent && last != null && m.lookedEmpty.getOrDefault(e.getUUID(), -1) > last.tick) continue; // (its spot seen empty since: gone)
            int mem = silent ? (int) (20 * Weights.w("perception.creeper_memory_s", 120)) : (int) (20 * keptS(mob)); // shortcut: a capped wait, not a peek over the edge of his cover, when its spot is out of his sight; upgrade with an edge-lean move
            if (last != null && now - last.tick <= mem && last.at.distanceTo(g.position()) <= r && !caveBelow(g, mob, last.at)) out.add(mob);
        }
        return out;
    }

    // ---- touch ----

    /** Hit by something: he knows it, and his head turns to it (the screen tilts toward a hit). */
    public static void felt(ClaudeEntity g, Entity by) {
        if (by == null || by == g) return;
        Mind m = mind(g);
        m.felt.put(by.getUUID(), new Contact(by.getUUID(), by.getType(), by.position(), g.tickCount, How.FELT, null));
        m.turnTo = by.getEyePosition(); m.turnTick = g.tickCount;
    }

    // ---- what the rest of him asks ----

    /** He knows it's there: seen in the last 10 s, heard in the last 5 s, felt in the last 5 s, or right on him. */
    public static boolean aware(ClaudeEntity g, Entity e) {
        if (e == g) return true;
        if (e.distanceTo(g) <= TOUCH) return true;
        Mind m = mind(g); int now = g.tickCount; UUID id = e.getUUID();
        Contact s = m.seen.get(id), h = m.heard.get(id), t = m.felt.get(id);
        return s != null && now - s.tick <= SEEN_MEMORY || h != null && now - h.tick <= HEARD_MEMORY || t != null && now - t.tick <= FELT_MEMORY;
    }
    /** It came from his own hands (what a block he broke let fall): as good as seen, though he turns away the same tick. */
    public static void shown(ClaudeEntity g, Entity e) { mind(g).seen.put(e.getUUID(), new Contact(e, g.tickCount)); }
    /** Somebody (by; null: no creature) took a thing off the ground, n of it (0: all): he sees it fly to them, if it or they are before his eyes. */
    public static void took(ClaudeEntity g, ItemEntity i, Entity by, String who, int n) {
        if (!seesNow(g, i) && (by == null || !seesNow(g, by))) return; Contact s = mind(g).seen.get(i.getUUID()); var what = s == null ? i.getItem() : s.lies;
        if (what.isEmpty()) com.claudemod.ClaudeMod.LOGGER.info("[Claude look] {} took a thing at {} he hadn't seen lying there: he can't tell what (Perception.took)", who, i.blockPosition().toShortString()); else com.claudemod.mind.Job.took(g, i, who, by != null && by == g.owner(), what.getItem(), n > 0 ? n : what.getCount());
    }
    /**
     * What his game draws over a creature for a number it's sent, each class its own (handleEntityEvent): over one he sees, or right by him. What it means is his to tell. Over the one he's clicking it comes with what that click did; else by itself: always over what he sits on, over others once a kind in two minutes.
     * shortcut: a mod's own numbers and the sparks it sends by itself aren't told, till one matters.
     */
    public static void drawn(ClaudeEntity g, net.minecraft.world.entity.Mob e, int id) {
        boolean tames = e instanceof net.minecraft.world.entity.TamableAnimal || e instanceof net.minecraft.world.entity.animal.horse.AbstractHorse, folk = e instanceof net.minecraft.world.entity.npc.Villager;
        String s = id == 7 && tames || id == 12 && folk || id == 18 && (e instanceof net.minecraft.world.entity.animal.Animal || e instanceof net.minecraft.world.entity.animal.allay.Allay) ? "hearts" : id == 6 && tames ? "smoke" : id == 13 && folk ? "angry clouds" : id == 14 && folk ? "green sparkles" : null;
        if (s == null || !seesNow(g, e) && e.distanceTo(g) > TOUCH || com.claudemod.body.Body.of(g).shown(e, s) || !tells(g)) return; boolean his = e == g.getVehicle(); String of = e.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT);
        if (g.mind.warned(s + " over " + (his ? e.getUUID() : of))) com.claudemod.ClaudeMod.LOGGER.info("[Claude look] {} over a {} again, not told (Perception.drawn)", s, of); else g.mind.event("[world] " + Character.toUpperCase(s.charAt(0)) + s.substring(1) + " over the " + of + " at " + com.claudemod.mind.Job.xyz(e.blockPosition()) + ".", his);
    }
    /** A thing gone with nobody taking it, where a hopper or the like stands: that has it. The game says so to nobody, he sees it go. (Merged with one beside it, or run over by a player, its stack is another one, shrunk to nothing.) */
    public static void gone(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e) {
        if (!(e.getEntity() instanceof ItemEntity i) || !(e.getLevel() instanceof ServerLevel l) || i.getRemovalReason() != Entity.RemovalReason.DISCARDED || i.getItem() != ItemStack.EMPTY) return;
        BlockPos p = l.getBlockEntity(i.blockPosition()) != null ? i.blockPosition() : i.blockPosition().below(); if (l.getBlockEntity(p) != null) for (var g : l.players()) if (g instanceof ClaudeEntity c) took(c, i, null, "the " + com.claudemod.director.Knowledge.id(l.getBlockState(p).getBlock()) + " at " + com.claudemod.mind.Job.xyz(p), 0);
    }
    /** Where he last had it in his eyes, within the minute he keeps it; null: never, or longer ago. */
    public static Vec3 lastSeen(ClaudeEntity g, Entity e) { Contact s = mind(g).seen.get(e.getUUID()); return s != null && g.tickCount - s.tick <= 1200 ? s.at : null; }
    /** In his view this moment (or a tick or two ago): for aiming, chasing, judging exactly where it is. */
    public static boolean seesNow(ClaudeEntity g, Entity e) { Contact s = mind(g).seen.get(e.getUUID()); return s != null && g.tickCount - s.tick <= 8; }
    /** His eyes haven't had it in the last 10 s: what he knows of it is a sound, or a blow. */
    public static boolean unseen(ClaudeEntity g, Entity e) { Contact s = mind(g).seen.get(e.getUUID()); return e.distanceTo(g) > TOUCH && (s == null || g.tickCount - s.tick > SEEN_MEMORY); }
    /** Where he believes it is: where he sees it, where he last saw it, or where he heard it. Null: he doesn't know of it. */
    public static Vec3 believedAt(ClaudeEntity g, Entity e) {
        if (seesNow(g, e) || e.distanceTo(g) <= TOUCH) return e.position();
        Mind m = mind(g); Contact s = m.seen.get(e.getUUID()), h = m.heard.get(e.getUUID()), t = m.felt.get(e.getUUID());
        Contact best = null; for (Contact c : new Contact[] {s, h, t}) if (c != null && (best == null || c.tick > best.tick)) best = c;
        return best == null || !aware(g, e) ? null : best.at;
    }
    /**
     * The things of a kind in the box that he knows of: the drop-in for level.getEntitiesOfClass in his rules (a creeper behind
     * a wall he can neither see nor hear is no reason to run). ponytail: returns the live entity, so a rule reading its exact
     * position after only hearing it knows a little more than the ear says; believedAt() is there for the rules that aim.
     */
    public static <T extends Entity> List<T> known(ClaudeEntity g, Class<T> cls, AABB box, Predicate<? super T> p) {
        return g.level().getEntitiesOfClass(cls, box, e -> p.test(e) && (cls != net.minecraft.world.entity.monster.Monster.class || com.claudemod.director.MobCard.threat(e, g)) && /* ("monsters about?": one that starts nothing on him is none, whatever its class; stage 2885. Ask for Mob to find a calm one) */ (aware(g, e) || e instanceof net.minecraft.world.entity.item.ItemEntity && lastSeen(g, e) != null) /* (a thing lying about stays where it lay: a minute) */ && !caveBelow(g, e, believedAt(g, e)));
    }
    /** By day, up top: a hostile he only hears, in the ground under him (deeper than his ear could be wrong by), has to find a cave's way up into the sun first: no threat out here till he sees it, as a player on the surface lets cave sounds be (live 09:10-09:55 11-29 World 17: the whole day in dirt covers for zombies and skeletons heard 5-13 down, none ever seen; stage 1817). */
    static boolean caveBelow(ClaudeEntity g, Entity e, Vec3 at) {
        var lv = g.level(); if (at == null || !(e instanceof net.minecraft.world.entity.monster.Enemy) || lv.dimensionType().hasFixedTime() || !lv.isDay() || e.distanceTo(g) <= TOUCH) return false;
        Mind m = mind(g); Contact s = m.seen.get(e.getUUID()), t = m.felt.get(e.getUUID()); int now = g.tickCount;
        if (s != null && now - s.tick <= SEEN_MEMORY || t != null && now - t.tick <= FELT_MEMORY) return false;
        BlockPos me = g.blockPosition(), p = BlockPos.containing(at); var hm = net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        double deep = EAR_V * Math.max(0, g.getEyePosition().distanceTo(at) - 2) + 2; // (deeper than his ear's own error by 2: a blaze level with him 12 off was heard 3 down, stage 1238)
        return me.getY() >= lv.getHeight(hm, me.getX(), me.getZ()) - 4 && at.y < g.getY() - deep && at.y < lv.getHeight(hm, p.getX(), p.getZ()) - deep; // (he's up top, and it's in the rock under him)
    }
    public static <T extends Entity> List<T> known(ClaudeEntity g, Class<T> cls, AABB box) { return known(g, cls, box, e -> true); }
    /** The same as far as his eyes and ears go, the nearest first: the one look for all his tools and his body, so none has a range of its own. */
    public static <T extends Entity> List<T> known(ClaudeEntity g, Class<T> cls, Predicate<? super T> p) { List<T> l = known(g, cls, g.getBoundingBox().inflate(RENDER), e -> e != g && e.isAlive() && p.test(e)); l.sort(java.util.Comparator.comparingDouble(g::distanceToSqr)); return l; }

    /** For his planner: what he sees and hears, with a compass direction and distance, nearest first. */
    public static String describe(ClaudeEntity g) {
        Mind m = mind(g); int now = g.tickCount; Vec3 me = g.position();
        List<String> see = new ArrayList<>(), hear = new ArrayList<>(); int items = 0;
        List<Contact> s = new ArrayList<>(m.seen.values()); s.sort(java.util.Comparator.comparingDouble(c -> c.at.distanceTo(me)));
        for (Contact c : s) {
            if (now - c.tick > SEEN_MEMORY || c.type == null) continue;
            if (c.type == EntityType.ITEM) { if (now - c.tick <= 8) items++; continue; }
            if (c.type == EntityType.ARROW || c.type == EntityType.EXPERIENCE_ORB || see.size() >= 10 || c.type == EntityType.PLAYER && now - c.tick > 8) continue; // (where a person was is Whereabouts' to say: it knows their name tag and their word too)
            String is = now - c.tick > 8 ? "last seen " + (now - c.tick) / 20 + " s ago" : looks(((ServerLevel) g.level()).getEntity(c.id));
            see.add(c.type.getDescription().getString().toLowerCase() + " " + (int) c.at.distanceTo(me) + " " + compass(me, c.at) + (is.isEmpty() ? "" : " (" + is + ")"));
        }
        java.util.Set<UUID> told = new java.util.HashSet<>();
        for (Contact c : m.sounds) {
            if (now - c.tick > HEARD_MEMORY || hear.size() >= 8 || (c.sound != null && c.sound.startsWith("block.lava"))) continue; // (lava: its own line)
            if (c.id != null && (!told.add(c.id) || (m.seen.containsKey(c.id) && now - m.seen.get(c.id).tick <= 8))) continue; // (in view: told as seen)
            hear.add(c.sound.replace('.', ' ').replace('_', ' ') + " about " + Math.round(c.at.distanceTo(me)) + " " + compass(me, c.at));
        }
        return "you see: " + (see.isEmpty() ? "no creatures" : String.join(", ", see)) + (items > 0 ? "; " + items + " dropped item(s) in view" : "")
                + "\nyou hear: " + (hear.isEmpty() ? "nothing much" : String.join(", ", hear)) + "\n" + lavaHeardLine(g) + "\n" + modCards(g, s, now);
    }
    /** For his planner: the card of each other mod's kind of mob in sight (up to 3), with his own record of it: what a player would look up in the mod's wiki the first time one shows up, and what it did to him before. Vanilla's he knows. The planner adds what it knows of the mod itself, checked against these (rr-audit 12-20: Glacons and a Frost killed him 15 times, every one a mob he knew nothing of). */
    private static String modCards(ClaudeEntity g, List<Contact> s, int now) {
        java.util.Set<EntityType<?>> types = new java.util.LinkedHashSet<>(); for (Contact c : s) if (c.type != null && now - c.tick <= SEEN_MEMORY && types.size() < 3 && !net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(c.type).getNamespace().equals("minecraft")) types.add(c.type);
        StringBuilder sb = new StringBuilder(); for (EntityType<?> t : types) { var card = com.claudemod.director.MobCard.of((net.minecraft.server.level.ServerLevel) g.level(), t); if (card == null) continue; String exp = Bestiary.line(g, t), all = card.line((net.minecraft.server.level.ServerLevel) g.level()) + (exp.isEmpty() ? "" : "; " + exp); if (com.claudemod.mind.Mind.on(g) && !com.claudemod.mind.Mind.of(g).cards.add(all)) continue; sb.append(sb.length() == 0 ? "WHAT THE MOD MOBS IN SIGHT ARE (read off the game; your own record after):\n" : "").append("- ").append(all).append("\n"); }
        return sb.toString();
    }
    /** What a creature shows of itself besides its kind, by the game's own interfaces, so any mod's does too. That it's tame only a collar shows: a parrot has none, nor a horse. */
    public static String looks(Entity e) {
        List<String> is = new ArrayList<>(); if (e instanceof LivingEntity l && l.isBaby()) is.add("young"); if (e instanceof net.minecraft.world.entity.TamableAnimal t) { if (t.isTame() && java.util.Arrays.stream(t.getClass().getMethods()).anyMatch(m -> m.getName().equals("getCollarColor"))) is.add("tame"); if (t.isInSittingPose()) is.add("sitting"); }
        if (e instanceof net.minecraft.world.entity.Saddleable s && s.isSaddled()) is.add("saddled"); if (e instanceof net.minecraft.world.entity.Leashable l && l.isLeashed()) is.add("on a lead"); return String.join(", ", is);
    }
    public static String compassOf(Vec3 dir) { return compass(Vec3.ZERO, dir); }
    static String compass(Vec3 from, Vec3 to) {
        double dx = to.x - from.x, dz = to.z - from.z, dy = to.y - from.y;
        String[] n = {"south", "south-west", "west", "north-west", "north", "north-east", "east", "south-east"}; // (Minecraft: +z is south)
        int i = (int) Math.floorMod(Math.round(Math.toDegrees(Math.atan2(-dx, dz)) / 45.0), 8);
        return n[i] + (dy > 3 ? ", above" : dy < -3 ? ", below" : "");
    }
    /** A test's clean slate. */
    public static void reset(ClaudeEntity g) { minds.remove(g.getUUID()); fluids.remove(g.getUUID()); if (sighted != null) sighted.remove(g.getUUID()); if (signsSeen != null) signsSeen.keySet().removeIf(k -> k.startsWith(g.getUUID() + "|")); if (signsHeard != null) signsHeard.keySet().removeIf(k -> k.startsWith(g.getUUID() + "|")); if (spawnerEars != null) spawnerEars.remove(g.getUUID()); if (dripsSeen != null) dripsSeen.remove(g.getUUID()); FarSight.reset(g); }

    // ---- the fluid he has seen: a player knows the lava and water he has looked at, never what's inside the rock ----
    static final class Fluids { final Map<BlockPos, Integer> lava = new HashMap<>(), water = new HashMap<>(); }
    private static final Map<UUID, Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, Fluids>> fluids = new HashMap<>(); // one record per world (live 09:22: Overworld lava at y -58 read in the Nether)
    static Fluids fl(ClaudeEntity g) { return fluids.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).computeIfAbsent(g.level().dimension(), k -> new Fluids()); }
    public static boolean knowsLava(ClaudeEntity g, BlockPos p) { return fl(g).lava.containsKey(p); }
    /**
     * This lava cell is one body with lava he has seen or noted: a flood through lava from it (6-way, up to 512 cells) reaches a
     * cell on his fluid record, or within 1 of a pool he noted (ClaudeLife.lavaSeen: saved, so it holds over a restart). A
     * player who has seen a pool knows it runs on behind the rock round it. Lava with no such tie is unknown to him.
     */
    public static boolean knowsLavaBody(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (knowsLava(g, p)) return true;
        if (!level.getFluidState(p).is(FluidTags.LAVA)) return false;
        var noted = com.claudemod.director.ClaudeLife.lavaSeen(g); Fluids m = fl(g);
        java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>(); java.util.Set<BlockPos> seen = new java.util.HashSet<>();
        q.add(p.immutable()); seen.add(p.immutable());
        while (!q.isEmpty() && seen.size() <= 512) {
            BlockPos c = q.poll();
            if (m.lava.containsKey(c)) return true;
            for (BlockPos n0 : noted) if (n0.distManhattan(c) <= 1) return true;
            for (Direction d : Direction.values()) { BlockPos nb = c.relative(d); if (seen.contains(nb) || !FarSight.there(level, nb) || !level.getFluidState(nb).is(FluidTags.LAVA)) continue; seen.add(nb.immutable()); q.add(nb.immutable()); }
        }
        return false;
    }
    public static boolean knowsWater(ClaudeEntity g, BlockPos p) { return fl(g).water.containsKey(p); }
    public static java.util.Set<BlockPos> knownWater(ClaudeEntity g) { return fl(g).water.keySet(); }
    public static void forgetWater(ClaudeEntity g, BlockPos p) { fl(g).water.remove(p); }
    /** Every lava cell he has seen (and not seen gone since). */
    public static java.util.Set<BlockPos> knownLava(ClaudeEntity g) { return fl(g).lava.keySet(); }

    // ---- lava by ear: vanilla plays lava's pop and rumble on the client only (LavaFluid.animateTick, lava with air over it, in the
    // ---- client's random-tick box round the camera), so the server never fires them: his ear samples the same way. A heard lava is a rough spot.
    public record HeardLava(Vec3 at, int tick, double dist, String sound) {}
    public static ArrayDeque<HeardLava> lavaHeard(ClaudeEntity g) { return mind(g).lava; }
    /** Once a second: vanilla's client looks at 667 cells a tick round the camera (each axis nextInt(16) - nextInt(16)); lava with air over it pops 1 in 100, rumbles 1 in 200. A second's worth: the same cells, 20 times the odds. Range 16 (its volume is under 1). */
    static void earLava(ClaudeEntity g, ServerLevel level) {
        var rnd = g.getRandom(); BlockPos c = BlockPos.containing(g.getEyePosition()); BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 667; i++) {
            q.set(c.getX() + rnd.nextInt(16) - rnd.nextInt(16), c.getY() + rnd.nextInt(16) - rnd.nextInt(16), c.getZ() + rnd.nextInt(16) - rnd.nextInt(16));
            if (!FarSight.there(level, q, q) || !level.getFluidState(q).is(FluidTags.LAVA)) continue;
            BlockPos up = q.above(); var us = level.getBlockState(up); if (!us.isAir() || us.isSolidRender(level, up)) continue;
            int roll = rnd.nextInt(100); String id = roll < 20 ? "block.lava.pop" : roll < 30 ? "block.lava.ambient" : null; if (id == null) continue;
            Vec3 at = Vec3.atCenterOf(q); double d = g.getEyePosition().distanceTo(at); if (d > 16) continue;
            heardLava(g, at, d, id);
        }
    }
    /** A lava sound heard from d away: placed by estimate() (exact close by, a tenth across and a quarter up/down far off), kept with the closer hearing of the same spot. */
    static void heardLava(ClaudeEntity g, Vec3 at, double d, String id) {
        Vec3 est = estimate(g, at, d); Mind m = mind(g); int now = g.tickCount;
        m.sounds.addFirst(new Contact(null, null, est, now, How.HEARD, id)); while (m.sounds.size() > 24) m.sounds.removeLast();
        var ear = lavaHeard(g); HeardLava near = null; for (HeardLava h : ear) if (h.at().distanceTo(est) <= 4) { near = h; break; }
        boolean news = near == null || now - near.tick() > 20 * 60 || near.tick() > now;
        if (near != null) ear.remove(near);
        boolean keepOld = near != null && !news && near.dist() < d;
        ear.addFirst(new HeardLava(keepOld ? near.at() : est, now, keepOld ? near.dist() : d, id)); while (ear.size() > 16) ear.removeLast();
        if (news) com.claudemod.ClaudeMod.LOGGER.info("[Claude sense] heard lava ({}) about {}, {} blocks off, {} (Perception.heardLava)", id, BlockPos.containing(est).toShortString(), (int) d, rough(g, est));
        BlockPos by = BlockPos.containing(est); if (!tells(g) || g.mind.knows("lava", by)) return; if (knownLava(g).stream().anyMatch(q -> q.closerThan(by, 8))) g.mind.has("lava", by); /* (the lake before his eyes) */ else g.mind.heard(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.LAVA_POP), null, est);
    }
    /** What his senses catch goes to his head, not only on a record. (The dragon run of 12-23, 16:55 to 17:08: 378 rows dug `until lava`, lava popped 9 to 16 beside him 17 times, only the log had it, and he gave the search up. Stage 3140.) */
    private static boolean tells(ClaudeEntity g) { return g.mind != null && com.claudemod.body.Body.on(); }
    /** What his ears, or a drip, had of a thing of that name in the last ten minutes, the nearest: for when he sees none; "" for nothing. */
    public static String sensed(ClaudeEntity g, String name) {
        Mind m = mind(g); Vec3 me = g.position(); var blocks = com.claudemod.director.Knowledge.blocksNamed(name); var kind = com.claudemod.director.Knowledge.entity(name); Map<Vec3, Integer> by = new HashMap<>();
        if (blocks.contains(net.minecraft.world.level.block.Blocks.LAVA)) for (HeardLava h : m.lava) by.put(h.at(), h.tick()); if (kind != null) for (Contact c : m.heard.values()) if (byEar(c) == kind) by.put(c.at, c.tick);
        String ear = by.entrySet().stream().filter(e -> e.getValue() <= g.tickCount && g.tickCount - e.getValue() <= 20 * 600).min(java.util.Comparator.comparingDouble(e -> e.getKey().distanceToSqr(me))).map(e -> " You heard " + name + " near " + com.claudemod.mind.Job.xyz(BlockPos.containing(e.getKey())) + ", " + Math.round(e.getKey().distanceTo(me)) + " blocks off, " + (g.tickCount - e.getValue()) / 20 + " s ago.").orElse("");
        return ear + dripSet(g).stream().filter(q -> blocks.contains(net.minecraft.world.level.block.Blocks.LAVA) && knowsLava(g, q) || blocks.contains(net.minecraft.world.level.block.Blocks.WATER) && knowsWater(g, q)).min(java.util.Comparator.comparingDouble(q -> q.distSqr(g.blockPosition()))).map(q -> " You saw " + name + " drip through the ceiling from " + com.claudemod.mind.Job.xyz(q) + ".").orElse("");
    }
    /** The lava he heard within r of `around` in the last `ticks` (the latest), or null. */
    public static HeardLava lavaHeardNear(ClaudeEntity g, Vec3 around, double r, int ticks) { for (HeardLava h : lavaHeard(g)) if (g.tickCount - h.tick() <= ticks && h.tick() <= g.tickCount && h.at().distanceTo(around) <= r) return h; return null; }
    /** For his prompts: the lava he heard lately, roughly where from his facing; or that he heard none (so he never says he does). */
    public static String lavaHeardLine(ClaudeEntity g) {
        HeardLava h = null; for (HeardLava x : lavaHeard(g)) if (g.tickCount - x.tick() <= 20 * 120 && x.tick() <= g.tickCount) { h = x; break; }
        if (h == null) return "lava by ear: none heard lately (don't say you hear lava)";
        return "lava by ear: you heard lava " + rough(g, h.at()) + " (" + compass(g.getEyePosition(), h.at()) + ", " + (g.tickCount - h.tick()) / 20 + " s ago; a rough spot from the sound, not seen)";
    }
    /** Where a spot is from him the way a player says it: ahead / to the left / behind, up or down, maybe how far. */
    static String rough(ClaudeEntity g, Vec3 at) {
        Vec3 eye = g.getEyePosition(), f = g.getViewVector(1f); double dx = at.x - eye.x, dz = at.z - eye.z, dy = at.y - eye.y, hd = Math.sqrt(dx * dx + dz * dz), fl = Math.sqrt(f.x * f.x + f.z * f.z);
        String side;
        if (hd < 1.5) side = "right here";
        else { double cos = fl < 1e-6 ? 1 : (f.x * dx + f.z * dz) / (fl * hd), cross = f.x * dz - f.z * dx; String lr = cross > 0 ? "right" : "left";
            side = cos > 0.7 ? "ahead" : cos > 0.3 ? "ahead and to your " + lr : cos < -0.7 ? "behind you" : "to your " + lr; }
        String vert = dy < -4 ? ", well below" : dy < -1.5 ? " and a bit down" : dy > 4 ? ", well above" : dy > 1.5 ? " and a bit up" : "";
        return side + vert + ", maybe " + Math.max(1, Math.round(Math.sqrt(hd * hd + dy * dy))) + " blocks";
    }
    /** A cell he's looking at, or one a dig of his just opened beside him: its fluid on record (off it when he sees it's gone). */
    public static void sawCell(ClaudeEntity g, ServerLevel level, BlockPos p) {
        var f = level.getFluidState(p); Fluids m = fl(g); BlockPos k = p.immutable();
        if (f.is(FluidTags.LAVA)) { m.lava.put(k, g.tickCount); m.water.remove(k); }
        else if (f.is(FluidTags.WATER)) { m.water.put(k, g.tickCount); m.lava.remove(k); }
        else { m.lava.remove(k); m.water.remove(k); }
        BlockPos me = g.blockPosition(); // over the cap: the far cells go first, the lava by him stays known (a Nether lava sea filled it in minutes and the clear forgot the pool behind him)
        if (m.lava.size() > 4096) { m.lava.keySet().removeIf(q -> q.distSqr(me) > 64 * 64); if (m.lava.size() > 4096) m.lava.clear(); }
        if (m.water.size() > 8192) { m.water.keySet().removeIf(q -> q.distSqr(me) > 64 * 64); if (m.water.size() > 8192) m.water.clear(); }
    }
    /** The cells from there to there, only in land that's there: land just ordered the server waits for at each read (right after a teleport; stages 3176, 3214). */
    private static Iterable<BlockPos> there(ServerLevel level, BlockPos a, BlockPos b) { return com.google.common.collect.Iterables.filter(BlockPos.betweenClosed(a, b), q -> FarSight.there(level, q.getX() >> 4, q.getZ() >> 4)); }
    /** Each second: the fluid cells within 10 in his view with nothing opaque between (and the known ones there checked again). */
    static void scanFluids(ClaudeEntity g, ServerLevel level) {
        Vec3 eye = g.getEyePosition(), f = g.getViewVector(1f);
        Vec3 r = f.cross(new Vec3(0, 1, 0)); r = r.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : r.normalize(); Vec3 u = r.cross(f).normalize();
        BlockPos c = g.blockPosition(); Fluids m = fl(g);
        for (BlockPos q : there(level, c.offset(-10, -6, -10), c.offset(10, 6, 10))) {
            boolean fluid = !level.getFluidState(q).isEmpty();
            if (!fluid && !m.lava.containsKey(q) && !m.water.containsKey(q)) continue;
            Vec3 cc = Vec3.atCenterOf(q);
            if (!inView(eye, f, r, u, cc) || !clear(level, eye, cc)) continue;
            sawCell(g, level, q);
        }
    }
    /** The middle of a fluid cell's open top, or null when fluid lies over it: what shows of the first water past a bank's lip, its middle hidden behind the lip (request bench 21). */
    static Vec3 surface(ServerLevel level, BlockPos q) {
        var fs = level.getFluidState(q); if (fs.isEmpty() || !level.getFluidState(q.above()).isEmpty()) return null;
        return new Vec3(q.getX() + 0.5, q.getY() + fs.getHeight(level, q) - 0.01, q.getZ() + 0.5);
    }
    /** A fluid cell within 16 he has a clear line to: its middle or its open top (he turns his head, so no view cone). */
    public static boolean seesFluid(ClaudeEntity g, ServerLevel level, BlockPos q) {
        if (level.getFluidState(q).isEmpty()) return false;
        Vec3 eye = g.getEyePosition(), cc = Vec3.atCenterOf(q), top = surface(level, q);
        return eye.distanceTo(cc) <= 16 && (clear(level, eye, cc) || top != null && clear(level, eye, top));
    }

    // ---- drips: vanilla hangs dripping lava / water under a block with fluid on it, on the client only (ClientLevel.doAnimateTick ->
    // ---- trySpawnDripParticles), so the server never fires them: his eye samples the same way. A drip says "fluid right over this block", nothing more.
    private static Map<UUID, java.util.Set<BlockPos>> dripsSeen; // (static: fields added live start null) the fluid cells he's seen drip, logged once each
    static java.util.Set<BlockPos> dripSet(ClaudeEntity g) { if (dripsSeen == null) dripsSeen = new HashMap<>(); return dripsSeen.computeIfAbsent(g.getUUID(), k -> new java.util.HashSet<>()); }
    /** He has seen the fluid at this cell drip through the block under it. */
    public static boolean sawDrip(ClaudeEntity g, BlockPos fluid) { return dripsSeen != null && dripSet(g).contains(fluid); }
    /** Where vanilla hangs the drip of the fluid at f (trySpawnDripParticles, mirrored): the drip's y, or NaN when it hangs none. */
    static double dripY(ServerLevel level, BlockPos f) {
        var fs = level.getFluidState(f);
        if (!fs.is(FluidTags.LAVA) && !fs.is(FluidTags.WATER)) return Double.NaN; // (FluidState.getDripParticle: lava and water only)
        BlockPos b = f.below(); var bs = level.getBlockState(b);
        if (!bs.getFluidState().isEmpty()) return Double.NaN;
        var shape = bs.getCollisionShape(level, b); double top = shape.max(Direction.Axis.Y);
        if (top < 1.0) return level.getBlockState(f).isFaceSturdy(level, f, Direction.DOWN) ? b.getY() + 1 - 0.05 : Double.NaN; // (a waterlogged block with a sturdy bottom over an open cell: under its own face)
        if (bs.is(net.minecraft.tags.BlockTags.IMPERMEABLE)) return Double.NaN; // (glass: no drip through it)
        double bot = shape.min(Direction.Axis.Y);
        if (bot > 0.0) return b.getY() + bot - 0.05;
        BlockPos c = b.below(); var cs = level.getBlockState(c);
        return cs.getCollisionShape(level, c).max(Direction.Axis.Y) < 1.0 && cs.getFluidState().isEmpty() ? b.getY() - 0.05 : Double.NaN;
    }
    /** The odds that vanilla hangs a drip from the fluid at f within a second, the player's feet at feet: 667 draws a tick in each box (16, 32), each axis nextInt(r) - nextInt(r); a fluid cell drawn drips 1 in 10. */
    static double dripOdds(BlockPos feet, BlockPos f) {
        int dx = Math.abs(f.getX() - feet.getX()), dy = Math.abs(f.getY() - feet.getY()), dz = Math.abs(f.getZ() - feet.getZ());
        double tick = 1;
        for (int r : new int[] {16, 32}) if (dx < r && dy < r && dz < r) { double p = (double) (r - dx) * (r - dy) * (r - dz) / Math.pow(r, 6); tick *= Math.pow(1 - p * 0.1, 667); }
        return 1 - Math.pow(tick, 20);
    }
    /** Each second: the drip points within 16 above his eye, in his view, nothing opaque between, each rolled at vanilla's odds; a drip seen tells him the fluid over that block (drip). */
    static void drips(ClaudeEntity g, ServerLevel level) {
        Vec3 eye = g.getEyePosition(), f = g.getViewVector(1f);
        Vec3 r = f.cross(new Vec3(0, 1, 0)); r = r.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : r.normalize(); Vec3 u = r.cross(f).normalize();
        BlockPos feet = g.blockPosition(), c = BlockPos.containing(eye); var rnd = g.getRandom();
        com.claudemod.director.ClaudeLife.dripCheck(g, level); // (drip lava on his list he hasn't seen yet: checked by sight)
        for (BlockPos q : there(level, c.offset(-16, 0, -16), c.offset(16, 17, 16))) {
            if (level.getFluidState(q).isEmpty()) continue;
            double y = dripY(level, q); if (Double.isNaN(y) || y <= eye.y) continue; // (none hangs there, or it's under a face he's above)
            Vec3 pt = new Vec3(q.getX() + 0.5, y, q.getZ() + 0.5);
            if (pt.distanceTo(eye) > 16 || !inView(eye, f, r, u, pt) || !clear(level, eye, pt)) continue;
            if (rnd.nextDouble() >= dripOdds(feet, q)) continue; // (no drip hung there this second)
            drip(g, level, q, pt);
        }
    }
    /** A drip he saw at `at` from the fluid at `fluid`: that fluid on his fluid record; lava on his lava list too (ClaudeLife.lavaByDrip). Logged once a spot. */
    static void drip(ClaudeEntity g, ServerLevel level, BlockPos fluid, Vec3 at) {
        BlockPos k = fluid.immutable(); boolean lava = level.getFluidState(k).is(FluidTags.LAVA);
        var set = dripSet(g); if (set.size() > 2048) { set.removeIf(q -> q.distSqr(g.blockPosition()) > 64 * 64); if (set.size() > 2048) set.clear(); } boolean news = set.add(k); // ponytail: a cap, not an age-out
        boolean knew = lava ? knowsLava(g, k) : knowsWater(g, k); sawCell(g, level, k); // (knowsLava / knowsLavaBody: the dig guard and the walk planner hold the block; knowsWater: the bucket and the mine)
        if (!news) return;
        BlockPos from = BlockPos.containing(at.x, at.y + 0.1, at.z);
        com.claudemod.ClaudeMod.LOGGER.info("[Claude sense] {} dripping from the ceiling at {} ({}): {} above at {} (Perception.drips)", lava ? "lava" : "water", from.toShortString(), level.getBlockState(from).getBlock().getName().getString(), lava ? "lava" : "water", k.toShortString());
        if (!knew && tells(g)) g.mind.sensed(lava ? net.minecraft.world.level.block.Blocks.LAVA : net.minecraft.world.level.block.Blocks.WATER, (lava ? "lava" : "water") + " drips", from, 16, "[world] " + (lava ? "Lava" : "Water") + " drips from the ceiling at ",  com.claudemod.mind.Job.xyz(from) + ", " + Math.round(at.distanceTo(g.position())) + " " + compass(g.position(), at) + ", out of " + com.claudemod.mind.Job.xyz(k) + " right above it", false);
        if (lava) com.claudemod.director.ClaudeLife.lavaByDrip(g, level, k);
    }

    // ---- the structures he has seen: by their own blocks in his view (FarSight: close by cell by cell, far off by his rays), never the server's structure data ----
    /**
     * A structure he has seen, as much of it as he saw: what he took it for (a Structures key: "fortress", "mineshaft"...), the cells
     * of it he saw (up to 512), their box, and that box grown by 2 for what a player works out round what he sees (a corridor's walls
     * round its rails, a bridge's sides). Live 17:05: the worldgen piece's box handed him a fortress's layout he had never seen.
     */
    public static final class Sighting {
        public static final int INFER = 2;
        final String id; final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim; final BlockPos saw;
        int tick; String block; boolean sure; int minX, minY, minZ, maxX, maxY, maxZ;
        final java.util.LinkedHashSet<BlockPos> cells = new java.util.LinkedHashSet<>();
        Sighting(String id, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, BlockPos at, int tick, String block, boolean sure) {
            this.id = id; this.dim = dim; this.saw = at.immutable(); this.block = block; this.sure = sure; this.tick = tick;
            minX = maxX = at.getX(); minY = maxY = at.getY(); minZ = maxZ = at.getZ(); add(at, tick);
        }
        /** In words: what it looks like, by what, and how far it goes as far as he has seen. */
        public String told() { return (sure ? "" : "maybe ") + "a " + id.replace('_', ' ') + " (by its " + block + "), from " + minX + " " + minY + " " + minZ + " to " + maxX + " " + maxY + " " + maxZ + " as far as you've seen"; }
        void add(BlockPos p, int now) {
            if (cells.size() < 4096) cells.add(p.immutable()); // (a fortress is thousands of bricks: its first 512 seen were all the search had to go on)
            minX = Math.min(minX, p.getX()); minY = Math.min(minY, p.getY()); minZ = Math.min(minZ, p.getZ()); maxX = Math.max(maxX, p.getX()); maxY = Math.max(maxY, p.getY()); maxZ = Math.max(maxZ, p.getZ());
            tick = Math.max(tick, now);
        }
        public String id() { return id; }
        public net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim() { return dim; }
        /** The first block of it that told him. */
        public BlockPos saw() { return saw; }
        /** When he last saw some of it. */
        public int tick() { return tick; }
        /** The block that says what it is ("nether brick"). */
        public String block() { return block; }
        /** A sure sign (nether brick, a bell), not a maybe (mossy cobblestone, obsidian). */
        public boolean sure() { return sure; }
        /** How many blocks of it he has seen. */
        public int size() { return cells.size(); }
        public java.util.Collection<BlockPos> cells() { return java.util.Collections.unmodifiableCollection(cells); }
        /** The box of the cells he saw. */
        public net.minecraft.world.level.levelgen.structure.BoundingBox seen() { return new net.minecraft.world.level.levelgen.structure.BoundingBox(minX, minY, minZ, maxX, maxY, maxZ); }
        /** That box grown by what a player works out round it (INFER). */
        public net.minecraft.world.level.levelgen.structure.BoundingBox box() { return seen().inflatedBy(INFER); }
        /** A cell of it he saw within r (each axis) of p. */
        public boolean near(BlockPos p, int r) { for (BlockPos c : cells) if (Math.abs(c.getX() - p.getX()) <= r && Math.abs(c.getY() - p.getY()) <= r && Math.abs(c.getZ() - p.getZ()) <= r) return true; return false; }
        /** The cell of it he saw nearest `from`. */
        public BlockPos nearestCell(Vec3 from) { BlockPos best = saw; double bd = Double.MAX_VALUE; for (BlockPos c : cells) { double d = c.distToCenterSqr(from); if (d < bd) { bd = d; best = c; } } return best; }
        @Override public String toString() { return id + " (" + block + ", " + cells.size() + " cells seen, " + seen() + ")"; }
    }
    private static Map<UUID, List<Sighting>> sighted; // (static: fields added live start null)
    static List<Sighting> sightList(ClaudeEntity g) { if (sighted == null) sighted = new HashMap<>(); return sighted.computeIfAbsent(g.getUUID(), k -> new ArrayList<>()); }
    public static java.util.Collection<Sighting> sightings(ClaudeEntity g) { return sightList(g); }
    /** The structures and landmarks he has seen in the dimension he's in (the nether scout's list). */
    public static List<Sighting> landmarks(ClaudeEntity g) { List<Sighting> out = new ArrayList<>(); for (Sighting s : sightList(g)) if (s.dim == g.level().dimension()) out.add(s); return out; }
    /** The nearest one of a kind he has seen here ("fortress", "bastion_remnant", "temple", "portal", "*" any), by its nearest seen cell; null: none seen. */
    public static Sighting nearestLandmark(ClaudeEntity g, String kind) {
        Sighting best = null; double bd = Double.MAX_VALUE; Vec3 at = g.getEyePosition();
        int bw = Integer.MIN_VALUE; // (the stronger sign first, then the nearer: the planks by his own chests were "the village" 9 blocks off while a village's dirt paths sat on his record 280 off, live 15:24 12-04, stage 1845)
        for (Sighting s : landmarks(g)) { if (!FarSight.kindMatches(kind, s.id)) continue; int w = FarSight.weight(g, s); double d = s.nearestCell(at).distToCenterSqr(at); if (w > bw || w == bw && d < bd) { bw = w; bd = d; best = s; } }
        return best;
    }
    /** Each second: the structure blocks close by in his view (FarSight.nearScan). */
    public static void scanStructures(ClaudeEntity g, ServerLevel level) { FarSight.nearScan(g, level); }

    // ---- the hazard signs he knows of: seen (in his line of sight) or heard (a sculk sensor's clicks, a shrieker's shriek, a trial spawner's hum, a spawner's mobs), never read through rock ----
    private static Map<String, Map<BlockPos, String>> signsSeen, signsHeard; // per bot and world, "uuid|dimension": a sign seen in one world is no sign at the same x y z in another (World 20, 23:48 12-12: the overworld dungeon spawner he broke at 216, 23, -230 sent his Nether scout tunnelling to that spot for a fortress, six legs; stage 2346) (static: fields added live start null)
    static String signKey(ClaudeEntity g, String dim) { return g.getUUID() + "|" + dim; }
    private static Map<UUID, Map<BlockPos, Map<UUID, Integer>>> spawnerEars; // per spawner, the mobs heard about it lately and when
    static Map<BlockPos, String> seenSigns(ClaudeEntity g) { return seenSigns(g, g.level().dimension().location().toString()); }
    static Map<BlockPos, String> seenSigns(ClaudeEntity g, String dim) { if (signsSeen == null) signsSeen = new HashMap<>(); return signsSeen.computeIfAbsent(signKey(g, dim), k -> new HashMap<>()); }
    static Map<BlockPos, String> heardSigns(ClaudeEntity g) { if (signsHeard == null) signsHeard = new HashMap<>(); return signsHeard.computeIfAbsent(signKey(g, g.level().dimension().location().toString()), k -> new HashMap<>()); }
    /** The hazard he knows at this cell (seen there, or heard from about there), or null. */
    /** (tests) A sign he saw earlier: on his record as if seen. */
    /** Tests: he has just seen {@code e} (a stage's blaze, known to his planner without the wait for his eyes). */
    public static void noteHeardTest(ClaudeEntity g, Entity e) { mind(g).heard.put(e.getUUID(), new Contact(e.getUUID(), e.getType(), e.position(), g.tickCount, How.HEARD, "entity." + net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath() + ".ambient")); }
    public static void noteSeenTest(ClaudeEntity g, Entity e) { shown(g, e); }
    public static void noteLandmarkTest(ClaudeEntity g, String id, BlockPos p) { sightList(g).add(new Sighting(id, g.level().dimension(), p, g.tickCount, id, true)); }
    public static void noteSignTest(ClaudeEntity g, BlockPos p, String what) { seenSigns(g).put(p.immutable(), what); }
    /** The signs he has seen, kept across a relaunch like his seen ore (live 12:09 11-10: the relaunch dropped death 76's spawner and the spiders came again). Heard ones are only a guess at where: not kept. */
    /** The structures he has seen (villages, fortresses, temples: all his sightings, every dimension), for his save: a player back in his world still knows where the village was. Each with how long ago he last saw it. */
    public static net.minecraft.nbt.ListTag saveSightings(ClaudeEntity g) {
        var out = new net.minecraft.nbt.ListTag();
        for (Sighting s : sightList(g)) {
            var t = new net.minecraft.nbt.CompoundTag(); t.putString("id", s.id); t.putString("dim", s.dim.location().toString()); t.putLong("saw", s.saw.asLong());
            if (s.block != null) t.putString("block", s.block);
            t.putBoolean("sure", s.sure); t.putInt("age", Math.max(0, g.tickCount - s.tick)); t.putLongArray("cells", s.cells.stream().mapToLong(BlockPos::asLong).toArray()); out.add(t);
        }
        return out;
    }
    /** His sightings back from his save, in place of what he holds (his ticks start over at a relaunch: each is as old as it was). */
    public static void loadSightings(ClaudeEntity g, net.minecraft.nbt.ListTag list) {
        List<Sighting> l = sightList(g); l.clear();
        for (int i = 0; i < list.size(); i++) {
            var t = list.getCompound(i); int tick = g.tickCount - t.getInt("age");
            try {
                Sighting s = new Sighting(t.getString("id"), net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(t.getString("dim"))), BlockPos.of(t.getLong("saw")), tick, t.contains("block") ? t.getString("block") : null, t.getBoolean("sure"));
                if ((s.id().equals("ancient_city") || s.id().equals("trial_chambers")) && s.dim() == net.minecraft.world.level.Level.OVERWORLD && s.saw().getY() >= 0) { com.claudemod.ClaudeMod.LOGGER.info("[Claude see] a sighting on file left out: {} at {}, above y 0 where none can be (a building's blocks read by their id alone, before FarSight.deep) (Perception.loadSightings)", s.id(), s.saw().toShortString()); continue; }
                for (long c : t.getLongArray("cells")) s.add(BlockPos.of(c), tick);
                l.add(s);
            } catch (net.minecraft.ResourceLocationException e) { com.claudemod.ClaudeMod.LOGGER.warn("[Claude see] a sighting on file left unread: its dimension {} is no id (Perception.loadSightings)", t.getString("dim")); }
        }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude see] {} structure sightings back from his save: {} (Perception.loadSightings)", l.size(), l);
    }
    public static net.minecraft.nbt.CompoundTag saveSigns(ClaudeEntity g) { var t = new net.minecraft.nbt.CompoundTag(); String pre = g.getUUID() + "|";
        if (signsSeen != null) signsSeen.forEach((k, m) -> { if (!k.startsWith(pre)) return; var d = new net.minecraft.nbt.CompoundTag(); m.forEach((p, w) -> d.putString(Long.toString(p.asLong()), w)); t.put(k.substring(pre.length()), d); }); // (one compound a world)
        return t; }
    public static void loadSigns(ClaudeEntity g, net.minecraft.nbt.CompoundTag t) { int old = 0;
        for (String k : t.getAllKeys()) { if (t.contains(k, net.minecraft.nbt.Tag.TAG_COMPOUND)) { var d = t.getCompound(k); var m = seenSigns(g, k); for (String q : d.getAllKeys()) { try { m.put(BlockPos.of(Long.parseLong(q)), d.getString(q)); } catch (NumberFormatException ignored) {} } }
            else { try { seenSigns(g, "minecraft:overworld").put(BlockPos.of(Long.parseLong(k)), t.getString(k)); old++; } catch (NumberFormatException ignored) {} } } // (a save from before 12-13 kept no world: read as the overworld's)
        if (old > 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude sense] {} sign(s) from a save that kept no world: read as the overworld's (Perception.loadSigns)", old); }
    /** The nearest spawner he has seen (heard ones are only a guess at where) within r of p and still standing there, or null. */
    public static BlockPos seenSpawner(ClaudeEntity g, ServerLevel level, BlockPos p, int r) {
        BlockPos best = null; double bd = (double) r * r;
        for (var e : seenSigns(g).entrySet()) { if (!"a mob spawner".equals(e.getValue())) continue; double d = e.getKey().distSqr(p); if (d <= bd && FarSight.there(level, e.getKey()) && level.getBlockState(e.getKey()).is(net.minecraft.world.level.block.Blocks.SPAWNER)) { bd = d; best = e.getKey(); } }
        return best;
    }
    public static String signAt(ClaudeEntity g, BlockPos p) { String s = seenSigns(g).get(p); return s != null ? s : heardSigns(g).get(p); }
    /** The nearest sign of {@code what} ("the deep dark", "a trial chamber"...) he has seen or heard within r of p, or null. */
    public static BlockPos nearestSign(ClaudeEntity g, BlockPos p, int r, String what) {
        BlockPos best = null; double bd = (double) r * r;
        for (var m : java.util.List.of(seenSigns(g), heardSigns(g))) for (var e : m.entrySet()) { if (!what.equals(e.getValue())) continue; double d = e.getKey().distSqr(p); if (d <= bd) { bd = d; best = e.getKey(); } }
        return best;
    }
    /** Each second: the hazard blocks within 10 (6 up and down) in his line of sight go on record; a known one seen gone comes off. */
    public static void scanSigns(ClaudeEntity g, ServerLevel level) {
        BlockPos c = g.blockPosition(); Map<BlockPos, String> m = seenSigns(g);
        for (BlockPos q : there(level, c.offset(-10, -6, -10), c.offset(10, 6, 10))) {
            String hz = com.claudemod.director.ClaudeLife.hazardAt(level, q, level.getBlockState(q));
            if (hz == null && !m.containsKey(q)) continue;
            if (!seesBlock(g, level, q)) continue;
            if (hz == null) { m.remove(q); continue; }
            if ("a mob spawner".equals(hz)) heardSigns(g).entrySet().removeIf(e -> hz.equals(e.getValue()) && e.getKey().distSqr(q) <= 12 * 12); /* (the one he had by ear only: the same one, 4 off it and his ear's error) */
            if (m.put(q.immutable(), hz) == null) com.claudemod.ClaudeMod.LOGGER.info("[Claude sense] saw {} at {} from {}: {} (Perception.scanSigns)", level.getBlockState(q).getBlock().getName().getString(), q.toShortString(), c.toShortString(), hz);
        }
        if (m.size() > 4096) { m.keySet().removeIf(q -> q.distSqr(g.blockPosition()) > 64 * 64); if (m.size() > 4096) m.clear(); } // (far ones first)
    }
    /** A sound that tells a player of a hazard: any sculk sound (a sensor's clicks, a shrieker): the deep dark; a trial spawner's or vault's: a trial chamber; two or more mobs heard within a minute about the same spawner: a mob spawner. Put where the sound seemed to come from. */
    static void heardSign(ClaudeEntity g, net.minecraft.world.level.Level lv, Vec3 est, double d, Entity src, String id) {
        String what = id.startsWith("block.sculk") ? "the deep dark" : id.startsWith("block.trial_spawner") || id.startsWith("block.vault") ? "a trial chamber" : null;
        if (what == null && src instanceof net.minecraft.world.entity.monster.Enemy) {
            BlockPos sp = null, sc = src.blockPosition();
            for (BlockPos q : BlockPos.betweenClosed(sc.offset(-4, -4, -4), sc.offset(4, 4, 4))) if (lv.getBlockState(q).is(net.minecraft.world.level.block.Blocks.SPAWNER)) { sp = q.immutable(); break; }
            if (sp == null || "a mob spawner".equals(seenSigns(g).get(sp))) return; /* (one he has seen: its blaze's voice 7 off it went down as a second spawner, "keeps sending them: no end to it" by a box that was out of the real one's reach, and out he came at 6 HP: death 08:20:58 12-22, stage 2069) */
            if (spawnerEars == null) spawnerEars = new HashMap<>();
            var ears = spawnerEars.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).computeIfAbsent(sp, k -> new HashMap<>());
            int now = g.tickCount; ears.values().removeIf(t0 -> now - t0 > 20 * 60 || t0 > now); ears.put(src.getUUID(), now);
            if (ears.size() < 2) return; // one mob groaning is a mob; two or more about one spot within a minute is a spawner's work
            what = "a mob spawner";
        }
        if (what == null) return;
        BlockPos k = BlockPos.containing(est); Map<BlockPos, String> m = heardSigns(g);
        for (var e : m.entrySet()) if (e.getValue().equals(what) && e.getKey().distSqr(k) <= 4 * 4) return; // (heard there already)
        m.put(k, what);
        if (m.size() > 2048) { m.keySet().removeIf(q -> q.distSqr(g.blockPosition()) > 64 * 64); if (m.size() > 2048) m.clear(); } // (far ones first)
        com.claudemod.ClaudeMod.LOGGER.info("[Claude sense] heard {} ({}) about {}, {} blocks off: {} (Perception.heard)", id, src == null ? "a block" : src.getType().getDescription().getString(), k.toShortString(), (int) d, what);
    }
}
