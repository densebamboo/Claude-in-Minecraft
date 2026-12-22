package com.claudemod.entity.body;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * What a player's hands do on a keyboard and mouse: where they look, which way they walk, when they jump.
 * The brain asks for these each tick (same calls the old mob body had); {@link #apply} turns them into
 * the player's rotation and movement inputs before the real player physics run.
 */
public final class Controls {
    private static final java.util.Map<java.util.UUID, net.minecraft.core.BlockPos> FALLING = new java.util.HashMap<>(); // (an unplanned fall under way: logged once)
    private Controls() {}

    /** Mouse: turn toward a point, a little each tick like a person (not a snap). */
    /** Times the walk was sent back to a skipped step (stage 946 counts them). */
    public static int backToSkipped;
    /** His height for a step's rise: on a stair's low half (y .5), its top half (y+1), a walk up, no jump (live 07:19 11-07: fortress stairs read as 2 up, "back to" the step he stood in, 3x a second; stage 946). */
    static double stairY(net.minecraft.world.entity.Entity p) { return p.level().getBlockState(p.blockPosition()).getBlock() instanceof net.minecraft.world.level.block.StairBlock ? Math.max(p.getY(), p.getBlockY() + 1.0) : p.getY(); }
    public static final class Look {
        private final Player p;
        private Vec3 want;
        private int setTick = -10;
        private boolean soft; // a look-where-you-are-going target (not a mob, not them): walking never goes backwards to keep facing it

        public Look(Player p) { this.p = p; }

        public void setLookAt(Entity e) { setLookAt(e.getX(), e.getEyeY(), e.getZ()); soft = false; }
        public void setLookAt(Entity e, float yawSpeed, float pitchSpeed) { setLookAt(e); }
        public void setLookAt(Vec3 v) { setLookAt(v.x, v.y, v.z); }
        public void setLookAt(double x, double y, double z, float yawSpeed, float pitchSpeed) { setLookAt(x, y, z); }
        public void setLookAt(double x, double y, double z) { want = new Vec3(x, y, z); setTick = p.tickCount; soft = true; }

        /** Snap straight to it (aiming a click, where a person would have lined it up already). */
        public void faceNow(Vec3 v) {
            setLookAt(v);
            float[] yp = anglesTo(v);
            p.setYRot(yp[0]); p.setXRot(yp[1]); p.setYHeadRot(yp[0]); p.yBodyRot = yp[0];
        }
        /** His crosshair on what he holds a button on: it stays there whichever way he steps. Taken for a waypoint, each step back against the water in his pocket turned him to the wall, 18 of 22 obsidian dug facing it (rr-audit 03:06-03:10 12-22, "you're facing the wrong way when you mine"; stage 3010). */
        public void hold(Vec3 v) { faceNow(v); soft = false; }

        boolean active() { return want != null && p.tickCount - setTick <= 2; }
        /** What he'd look at now, or null. */
        public Vec3 wanted() { return active() ? want : null; }

        /** Turn toward the look target, or (walking with nothing to look at) the way he's going. */
        void apply(Vec3 walking) {
            boolean moving = walking != null && walking.lengthSqr() > 1e-4;
            Vec3 at = active() ? want : moving ? p.getEyePosition().add(walking.x * 4, 0, walking.z * 4) : null;
            if (active() && soft && moving) { // looking at a waypoint behind him: a player turns and walks forward, no moonwalking
                Vec3 toLook = new Vec3(want.x - p.getX(), 0, want.z - p.getZ());
                if (toLook.lengthSqr() > 1e-4 && toLook.normalize().dot(walking.normalize()) < -0.2) at = p.getEyePosition().add(walking.x * 4, 0, walking.z * 4);
                else if (toLook.lengthSqr() > 1e-4 && toLook.length() < 4) { Vec3 eye = p.getEyePosition(); Vec3 far = toLook.normalize().scale(4); at = new Vec3(eye.x + far.x, want.y, eye.z + far.z); } // a waypoint close by: the same height, 4 out (a step a block below and a block ahead tipped his head straight down at every step and back up: the "head bob" on stairs)
            }
            if (at == null) return;
            float[] yp = anglesTo(at);
            float yaw = Mth.approachDegrees(p.getYRot(), yp[0], 40.0f);
            float pitch = Mth.approachDegrees(p.getXRot(), yp[1], 30.0f);
            p.setYRot(yaw); p.setXRot(pitch); p.setYHeadRot(yaw);
            p.yBodyRot = Mth.approachDegrees(p.yBodyRot, yaw, 30.0f);
        }

        private float[] anglesTo(Vec3 v) {
            Vec3 eye = p.getEyePosition();
            double dx = v.x - eye.x, dy = v.y - eye.y, dz = v.z - eye.z;
            float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0f;
            float pitch = (float) -(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG);
            return new float[] {Mth.wrapDegrees(yaw), Mth.clamp(pitch, -90.0f, 90.0f)};
        }
    }

    private static final java.util.Map<java.util.UUID, String> LAST_GROUND = new java.util.HashMap<>();
    private static final java.util.Map<java.util.UUID, Integer> JUMP_HELD_SAID = new java.util.HashMap<>(); // (the held jump at a step down: said once in 2 s)
    private static final java.util.Map<java.util.UUID, net.minecraft.core.BlockPos> LAST_GROUND_AT = new java.util.HashMap<>(); // the block he last stood on: a big fall logs the ledge round it (death 46: the incident kept only the lava 27 below, the ledge was lost, no repro)
    /** The blocks round a cell, 7x7, its layer and the two above and one below: # solid, . open, ~ fluid, G the cell, @ his feet now. */
    static String ledgeGrid(net.minecraft.world.entity.LivingEntity p, net.minecraft.core.BlockPos at) {
        StringBuilder b = new StringBuilder(); net.minecraft.core.BlockPos me = p.blockPosition();
        for (int dy = -1; dy <= 2; dy++) { b.append(" y").append(at.getY() + dy).append(":");
            for (int dz = -3; dz <= 3; dz++) { for (int dx = -3; dx <= 3; dx++) { net.minecraft.core.BlockPos c = at.offset(dx, dy, dz);
                    b.append(c.equals(at) ? 'G' : c.equals(me) ? '@' : !p.level().getFluidState(c).isEmpty() ? '~' : p.level().getBlockState(c).getCollisionShape(p.level(), c).isEmpty() ? '.' : '#'); }
                if (dz < 3) b.append('|'); } }
        return b.toString();
    }
    private static final java.util.Set<java.util.UUID> LIP_SNEAK = new java.util.HashSet<>(); // (the sneak a held lip put on)
    private static final java.util.Set<java.util.UUID> CURRENT_SNEAK = new java.util.HashSet<>(); // (the sneak the edge-in-a-current guard put on)
    /** His sneak at an edge in a current is on: the reflexes leave it (in water they took every sneak off, and the current carried him over: stage 2725). */
    public static boolean edgeSneak(Player p) { return CURRENT_SNEAK.contains(p.getUUID()); }
    private static final java.util.Set<java.util.UUID> MAGMA_SNEAK = new java.util.HashSet<>(); // (the sneak the magma guard put on, taken off once he's off it)
    private static java.util.Map<java.util.UUID, Integer> refused; // when his body last refused the path's own step (2+ up, lava ahead or below) (static: fields added live start null)
    static void refusedStep(Player p) { if (refused == null) refused = new java.util.HashMap<>(); refused.put(p.getUUID(), p.tickCount); if (refusedWhy != null) refusedWhy.remove(p.getUUID()); stepRefused(p, "2+ up, or lava"); }
    private static net.minecraft.core.BlockPos stepTo; // the path's next node this apply() is steering for (one entity at a time, on the server thread)
    private static java.util.Map<java.util.UUID, java.util.Map<Long, Object[]>> refusedSteps; // the steps his body refused: from his cell to the node -> tick, why
    private static void stepRefused(Player p, String why) { if (stepTo == null) return; if (refusedSteps == null) refusedSteps = new java.util.HashMap<>(); var m = refusedSteps.computeIfAbsent(p.getUUID(), k -> new java.util.HashMap<>()); if (m.size() > 32) m.clear(); m.put(p.blockPosition().asLong() * 31 + stepTo.asLong(), new Object[] {p.tickCount, why, p.blockPosition().asLong(), cellsAt(p.level(), stepTo)}); }
    /** The blocks at a step's target, its floor and the cell under that, and its head (by block, not state: a fire's age ticks on): a refusal holds for the world it was made in. */
    private static int cellsAt(net.minecraft.world.level.Level lv, net.minecraft.core.BlockPos to) { int h = 1; for (int dy = -2; dy <= 1; dy++) h = h * 31 + System.identityHashCode(lv.getBlockState(to.above(dy)).getBlock()); return h; }
    /** The cells he stood in when his body refused a step, within {@code ticks}: null none (the planner's quick look before refusedStepWhy). */
    public static it.unimi.dsi.fastutil.longs.LongOpenHashSet refusedFrom(Player p, int ticks) { var m = refusedSteps == null ? null : refusedSteps.get(p.getUUID()); if (m == null || m.isEmpty()) return null; it.unimi.dsi.fastutil.longs.LongOpenHashSet s = null; for (Object[] v : m.values()) { int age = p.tickCount - (int) v[0]; if (age >= 0 && age <= ticks) { if (s == null) s = new it.unimi.dsi.fastutil.longs.LongOpenHashSet(); s.add((long) v[2]); } } return s; }
    /** Why his body refused the step from {@code from} to {@code to} within {@code ticks}, or null: the planner leaves such a step out (the re-plan handed back the step refused at the lip, 20 s, rehearsal s1-17cebccb 5:49:50; stage 2770). */
    public static String refusedStepWhy(Player p, net.minecraft.core.BlockPos from, net.minecraft.core.BlockPos to, int ticks) { var m = refusedSteps == null ? null : refusedSteps.get(p.getUUID()); Object[] v = m == null ? null : m.get(from.asLong() * 31 + to.asLong()); if (v == null) return null; if (v.length > 3 && (int) v[3] != cellsAt(p.level(), to)) return null; /* (the blocks there changed since: a block put over the fire under the lip ends it, stage 2799) */ int age = p.tickCount - (int) v[0]; return age >= 0 && age <= ticks ? v[1] + ", " + age / 20 + " s ago" : null; }
    public static void refusedStepForTest(Player p, net.minecraft.core.BlockPos from, net.minecraft.core.BlockPos to, String why) { if (refusedSteps == null) refusedSteps = new java.util.HashMap<>(); refusedSteps.computeIfAbsent(p.getUUID(), k -> new java.util.HashMap<>()).put(from.asLong() * 31 + to.asLong(), new Object[] {p.tickCount, why, from.asLong()}); }
    public static void forgetRefusedStepsForTest(Player p) { if (refusedSteps != null) refusedSteps.remove(p.getUUID()); }
    private static java.util.Map<java.util.UUID, String> refusedWhy; // what the last refusal was, when it says more than 2+ up or lava (the lip: Stall named a stem by the node for it, review 42/51)
    static void refusedStep(Player p, String why) { refusedStep(p); if (refusedWhy == null) refusedWhy = new java.util.HashMap<>(); refusedWhy.put(p.getUUID(), why); stepRefused(p, why); }
    public static String refusedWhy(Player p) { String w = refusedWhy == null ? null : refusedWhy.get(p.getUUID()); return w != null ? w : "2+ up, or lava"; }
    private static java.util.Map<java.util.UUID, String> jumpTaken; // tick|which guard took the last jump his task asked for
    /** The guard that last took a jump he was asked for, and how long ago, or null (the tower's "jump too low" line names it). */
    public static String jumpTakenBy(Player p) { String v = jumpTaken == null ? null : jumpTaken.get(p.getUUID()); if (v == null) return null; int bar = v.indexOf('|'); return v.substring(bar + 1) + ", " + (p.tickCount - Integer.parseInt(v.substring(0, bar))) + " ticks ago"; }
    private static java.util.Map<java.util.UUID, long[]> lipHold; // the node the lip guard keeps refusing: node, since, logged, last tick
    /** A hit now would put him over this edge, sneaking or not, and the fall would leave him under 4 HP: hurt by something in the last 3 s, or a hostile he knows of has a line to him. (Over lava he never sneaks on: its own guard refuses the step.) */
    public static boolean hitOffLip(Player p, int fall) {
        if (p.getHealth() - Math.max(0, fall - 3) >= 4) return false;
        if (p.hurtTime > 0 || p.getLastHurtByMob() != null && p.tickCount - p.getLastHurtByMobTimestamp() < 60) return true;
        return p instanceof com.claudemod.entity.ClaudeEntity ce && !com.claudemod.entity.life.Perception.known(ce, net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(24), m -> m.isAlive() && com.claudemod.director.MobCard.threat(m, p) && m.hasLineOfSight(p)).isEmpty();
    }
    /** The lip guard refused this node again: held on the same node 20+ ticks, logged once with what made the path (review 42/51: a node 4 down held him and no line could say why the path had it). */
    private static int lipHeld(Player p, net.minecraft.world.level.pathfinder.Node n, PlayerNav nav) {
        if (lipHold == null) lipHold = new java.util.HashMap<>();
        long key = n == null ? Long.MIN_VALUE : net.minecraft.core.BlockPos.asLong(n.x, n.y, n.z); long[] h = lipHold.get(p.getUUID());
        if (h == null || h[0] != key || p.tickCount < h[3] || p.tickCount - h[3] > 5) { lipHold.put(p.getUUID(), new long[] {key, p.tickCount, 0, p.tickCount}); return 0; }
        h[3] = p.tickCount; int held = (int) (p.tickCount - h[1]); if (h[2] != 0 || held < 20) return held; h[2] = 1;
        var lv = p.level(); var bb = p.getBoundingBox(); StringBuilder corners = new StringBuilder();
        for (double cx : new double[] {bb.minX + 1e-3, bb.maxX - 1e-3}) for (double cz : new double[] {bb.minZ + 1e-3, bb.maxZ - 1e-3}) { var q = net.minecraft.core.BlockPos.containing(cx, bb.minY - 0.01, cz); corners.append(q.toShortString()).append(' ').append(lv.getBlockState(q).getBlock().getName().getString()).append("; "); }
        var path = nav.getPath(); StringBuilder nodes = new StringBuilder(); String start = "no path";
        if (path != null) { for (int i = 0; i < Math.min(path.getNodeCount(), 40); i++) { var m = path.getNode(i); nodes.append(i == path.getNextNodeIndex() ? "[" : "").append(m.x).append(',').append(m.y).append(',').append(m.z).append(i == path.getNextNodeIndex() ? "]" : "").append(' '); }
            var s0 = path.getNode(0); var cell = p.blockPosition(); var under = cell.below();
            start = s0.x + "," + s0.y + "," + s0.z + (s0.x == cell.getX() && s0.z == cell.getZ() ? " (his own column" : " (not his column: vanilla's start moves to a box corner when his own cell is open air") + "; his cell " + cell.toShortString() + " over " + lv.getBlockState(under).getBlock().getName().getString() + ", target " + (path.getTarget() == null ? "-" : path.getTarget().toShortString()) + ")"; }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude move] the lip held him {} ticks on node {}: at {}, {}, {}; under his box's corners: {}path {}; probe start {} (Controls.lipHeld)", p.tickCount - h[1], n == null ? "none" : n.x + "," + n.y + "," + n.z,
            String.format("%.3f", p.getX()), String.format("%.3f", p.getY()), String.format("%.3f", p.getZ()), corners, nodes, start);
        return held;
    }
    /** His body refused the path's step within the last {@code ticks}: the path doesn't really reach, whatever it says (the walk's own planner takes it). */
    public static boolean refusedLately(Player p, int ticks) { Integer t = refused == null ? null : refused.get(p.getUUID()); return t != null && p.tickCount - t <= ticks && p.tickCount >= t; }
    /** Something to stand on (a collision shape, water, a ladder or vine) at the cell or within {@code max} under it. */
    /** A planned step 4-8 down whose fall leaves him his margin (Leaps.damage, Leaps.margin): the drop a player takes (death 00:22:21 11-12: held at a 4-down lip, 1 HP, 25 s under blaze fire; stage 1078). */
    static boolean fallKept(Player p, net.minecraft.world.level.pathfinder.Node n) {
        int down = p.getBlockY() - n.y; if (down < 4 || down > 8 || !(p instanceof com.claudemod.entity.ClaudeEntity g) || !(p.level() instanceof net.minecraft.server.level.ServerLevel lv)) return false;
        var land = new net.minecraft.core.BlockPos(n.x, n.y - 1, n.z); if (lv.getBlockState(land).getCollisionShape(lv, land).isEmpty()) return false;
        return com.claudemod.entity.nav.Leaps.health(g) - com.claudemod.entity.nav.Leaps.damage(g, lv, down, lv.getBlockState(land)) >= com.claudemod.entity.nav.Leaps.margin(g);
    }
    static boolean groundUnder(Player p, net.minecraft.core.BlockPos cell, int max) {
        var lv = p.level();
        for (int k = 0; k <= max; k++) { var q = cell.below(k + 1); var c = cell.below(k);
            if (!lv.getFluidState(c).isEmpty() && lv.getFluidState(c).is(net.minecraft.tags.FluidTags.WATER) || lv.getBlockState(c).is(net.minecraft.tags.BlockTags.CLIMBABLE)) return true;
            if (!lv.getBlockState(q).getCollisionShape(lv, q).isEmpty()) return true; }
        return false;
    }
    /** Keys: walk straight at a point (a ledge step, a bridge block), when there's no path to follow. */
    public static final class Move {
        private final Player p;
        private Vec3 wanted;
        private double speed;
        private int setTick = -100;

        public Move(Player p) { this.p = p; }
        public String debug() { return wanted == null ? "none" : String.format("%.2f %.2f %.2f set %d ticks ago", wanted.x, wanted.y, wanted.z, p.tickCount - setTick); }

        public void setWantedPosition(double x, double y, double z, double speed) {
            wanted = new Vec3(x, y, z);
            this.speed = speed;
            setTick = p.tickCount;
        }

        public void clear() { wanted = null; }

        /** Horizontal direction to walk this tick, or null when there's nowhere to go. */
        Vec3 steer() {
            if (wanted == null || p.tickCount - setTick > 20) { wanted = null; return null; } // a step, not a journey
            Vec3 d = new Vec3(wanted.x - p.getX(), 0, wanted.z - p.getZ());
            if (d.lengthSqr() < 0.15 * 0.15) return null; // over it already (keep it: swimming straight down still needs the target)
            return d.normalize();
        }

        double speed() { return speed; }
        double wantedY() { return wanted == null ? Double.NaN : wanted.y; }
        double wantedDist() { return wanted == null ? 0 : Math.sqrt(Math.pow(wanted.x - p.getX(), 2) + Math.pow(wanted.z - p.getZ(), 2)); }
    }

    /** Tests: the sprint-jump he runs with live, for a stage that needs it (1879). */
    public static boolean hopInTests;
    /** Open ground for a sprint-jump: headroom (not a 2-high branch), no wall and no 2+ drop in the next three blocks (a one-block step is what the jump is for). */
    /** Lava at his feet level in that cell, or as its floor (lava under an open cell). */
    public static boolean lavaCell(Player p, net.minecraft.core.BlockPos c) {
        if (p.level().getBlockState(c).is(net.minecraft.world.level.block.Blocks.END_PORTAL)) return false; // (an End portal over its pool: the portal takes him first)
        var l = p.level();
        return l.getFluidState(c).is(net.minecraft.tags.FluidTags.LAVA) || l.getFluidState(c.below()).is(net.minecraft.tags.FluidTags.LAVA) && l.getBlockState(c.below()).getCollisionShape(l, c.below()).isEmpty();
    }

    // ponytail: live 15:27, a fight's sideways slide (v -0.28 while the walk said +0.15) carried him off a ledge 35 over the lava sea; the slide guard saw lava only 1 down
    /** His box moved {@code d} along {@code dir} as vanilla moves it (a face in the way stops that part of the move: the step back into the wall at 108, 76 went on only along x, off the ledge): anything under it to stand on (a box over an open cell is held by a neighbour's edge). */
    static boolean heldAt(Player p, Vec3 dir, double d) { var bb = p.getBoundingBox().move(net.minecraft.world.entity.Entity.collideBoundingBox(p, new Vec3(dir.x * d, 0, dir.z * d), p.getBoundingBox(), p.level(), java.util.List.of())); return !p.level().noCollision(p, new net.minecraft.world.phys.AABB(bb.minX, bb.minY - 0.1, bb.minZ, bb.maxX, bb.minY, bb.maxZ)); }
    static boolean hurtingDrop(Player p, net.minecraft.core.BlockPos c) {
        var l = p.level(); if (!l.isLoaded(c)) return false; /* (ground the game has not loaded is not read: a read there loads its chunk on the server thread, stage chain 848,1222 froze on it) */ if (l.getBlockState(c).is(net.minecraft.world.level.block.Blocks.END_PORTAL) || l.getBlockState(c.below()).is(net.minecraft.world.level.block.Blocks.END_PORTAL)) return false; /* (into an End portal: no drop, the End) */ if (!l.getBlockState(c).getCollisionShape(l, c).isEmpty()) return false;
        int d = 0; var q = c.below();
        while (d < 40 && l.getBlockState(q).getCollisionShape(l, q).isEmpty()) { var f = l.getFluidState(q); if (!f.isEmpty()) return f.is(net.minecraft.tags.FluidTags.LAVA); d++; q = q.below(); }
        return d >= 4; // (the walk-line lip rule: 4+ open, no water at the bottom)
    }
    /** The open drop beside a diagonal step from his cell (x, fy, z) to (tx, ty, tz), or null: going up (the step's face stops him across, his body slides along it) or level with the other side shut, he ends up in the open side; vanilla's plain route takes a drop beside a diagonal as no bar. The one answer: his body refuses the step (apply), his plain route goes by the other side or not at all (PlayerNav). Rehearsal s1-e9256173-1 09:48:31-09:49:21: the plain route's step up beside the drop refused at 83, 42, 39 for 50 s, re-made each time; stage 2778. */
    public static net.minecraft.core.BlockPos diagonalDrop(Player p, int x, int fy, int z, int tx, int ty, int tz) {
        if (Math.abs(tx - x) != 1 || Math.abs(tz - z) != 1 || ty < fy) return null;
        var ld = p.level(); net.minecraft.core.BlockPos sa = new net.minecraft.core.BlockPos(tx, fy, z), sb = new net.minecraft.core.BlockPos(x, fy, tz);
        boolean oa = ld.getBlockState(sa).getCollisionShape(ld, sa).isEmpty(), ob = ld.getBlockState(sb).getCollisionShape(ld, sb).isEmpty();
        if (ty == fy && oa && ob) return null;
        return oa && hurtingDrop(p, sa) ? sa : ob && hurtingDrop(p, sb) ? sb : null;
    }

    public static boolean openGround(Player p, Vec3 dir) {
        var lvl = p.level();
        for (int i = 0; i <= 4; i++) { // (4: a sprint-jump lands 3-4 out)
            var c = net.minecraft.core.BlockPos.containing(p.getX() + dir.x * i, p.getY(), p.getZ() + dir.z * i);
            if (lavaCell(p, c) || lavaCell(p, c.relative(net.minecraft.core.Direction.getNearest(-dir.z, 0, dir.x))) || lavaCell(p, c.relative(net.minecraft.core.Direction.getNearest(dir.z, 0, -dir.x)))) return false; // lava on the line or beside it: walked, never jumped (the jump's landing and its slide are past the lava guard)
            if (lvl.getBlockState(c.below()).is(net.minecraft.world.level.block.Blocks.FARMLAND) || lvl.getBlockState(c).getBlock() instanceof net.minecraft.world.level.block.CropBlock) return false; // a farm is walked, never jumped across (a landing tramples farmland)
            if (!lvl.getBlockState(c.above(2)).getCollisionShape(lvl, c.above(2)).isEmpty()) return false;
            if (i > 0 && !lvl.getBlockState(c.above()).getCollisionShape(lvl, c.above()).isEmpty()) return false;
            int drop = 0; var q = c.below();
            while (drop < 2 && lvl.getBlockState(q).getCollisionShape(lvl, q).isEmpty() && lvl.getFluidState(q).isEmpty()) { drop++; q = q.below(); }
            if (drop >= 2) return false;
        }
        return true;
    }

    /**
     * His sprint-jump from where he stands flown ahead along dir with the game's own numbers (0.42 up, gravity 0.08 and its 0.98; along: what he has, the sprint's 0.2 and the ground's push on the take-off tick, the ground's 0.546 after it, then the air's 0.026 and 0.91; each tick down first, then along, as the game moves him):
     * 1 it comes down on ground no more than a block under his feet with nothing met on the way; -1 his box meets a block's face coming down, or there is no such ground under the arc; 0 it meets one going up (too near to clear, or a roof).
     * A step up is cleared from about 1.2 to 2.9 short of its face: nearer he is against it before he is over it, further he comes down against it, stops dead and jumps again from a stand (70 of 321 ticks on rough open ground, stage 1880).
     */
    public static int hopArc(Player p, Vec3 dir, double input) {
        var lvl = p.level(); var box = p.getBoundingBox(); Vec3 dm = p.getDeltaMovement();
        double v = dm.x * dir.x + dm.z * dir.z + 0.2 + 0.13 * input, x = 0, y = 0, vy = 0.42;
        for (int k = 0; k < 16; k++) {
            double ny = y + vy;
            if (!lvl.noCollision(p, box.move(dir.x * x, ny, dir.z * x))) return vy > 0 ? 0 : ny > -1.6 ? 1 : -1; // (a roof going up; ground coming down)
            double nx = x + v;
            if (!lvl.noCollision(p, box.move(dir.x * nx, ny, dir.z * nx))) return vy > 0 ? 0 : -1; // (a block's face)
            x = nx; y = ny; v = v * (k == 0 ? 0.546 : 0.91) + 0.026 * input; vy = (vy - 0.08) * 0.98;
        }
        return -1;
    }

    /** Space bar. */
    public static final class Jump {
        private final Player p;
        private int jumpTick = -10;

        public Jump(Player p) { this.p = p; }

        public void jump() { jumpTick = p.tickCount; }

        public boolean pressed() { return p.tickCount - jumpTick <= 1; }
    }

    /**
     * Turns this tick's intent into a player's inputs: look first (so "forward" is up to date), then the
     * walking direction as forward/strafe relative to where he's facing, so he can look at one thing and
     * walk toward another like a real player. Sneaking walks at sneak speed; holding space swims up.
     */
    private static final java.util.Map<java.util.UUID, int[]> TRACE = new java.util.HashMap<>(); // (until tick, last cell's hash)
    /** Log his moves for the next ticks (cell by cell: where the steer came from and what the lava guard said); World 17 22:07:10, death 240: after "his body refused the path's step" he was in lava a block off his cell, nothing said how. */
    public static void traceMoves(Player p, int ticks) { TRACE.put(p.getUUID(), new int[] {p.tickCount + ticks, 0}); }
    public static void apply(Player p, Look look, Move move, Jump jump, PlayerNav nav) {
        String guard = "not run (no walk)", from = "nav";
        if (p instanceof com.claudemod.entity.ClaudeEntity ce0) { // a fall is never silent (live 10:53 World 15: 4.5 s with no line from a Nether ledge into a lava lake 18 down)
            if (p.onGround() || p.isInWater() || p.isInLava()) { if (FALLING.remove(p.getUUID()) != null && p.isInLava()) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] the fall ended in lava at {} (Controls.apply)", p.blockPosition().toShortString()); }
            else if (p.fallDistance > 3 && !FALLING.containsKey(p.getUUID()) && com.claudemod.entity.nav.Leaps.control(p) == null) { FALLING.put(p.getUUID(), p.blockPosition().immutable()); int depth = 0; net.minecraft.core.BlockPos q = p.blockPosition(); while (depth < 64 && p.level().getBlockState(q).getCollisionShape(p.level(), q).isEmpty() && p.level().getFluidState(q).isEmpty()) { depth++; q = q.below(); }
                com.claudemod.ClaudeMod.LOGGER.info("[Claude move] falling at {} ({} so far, {} more to {} at {}), doing {} (Controls.apply)", p.blockPosition().toShortString(), String.format("%.1f", p.fallDistance), depth, net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(p.level().getBlockState(q).getBlock()).getPath(), q.toShortString(), ce0.currentTask == null ? "-" : ce0.currentTask.getClass().getSimpleName());
                StringBuilder near = new StringBuilder(); for (net.minecraft.world.entity.Entity e : p.level().getEntities(p, p.getBoundingBox().inflate(8, 12, 8))) { if (e instanceof net.minecraft.world.entity.item.FallingBlockEntity fb) near.append(" falling ").append(fb.getBlockState().getBlock().getName().getString()).append(" at ").append(e.blockPosition().toShortString()).append(";"); else if (e instanceof net.minecraft.world.entity.monster.EnderMan em && em.getCarriedBlock() != null) near.append(" enderman carrying ").append(em.getCarriedBlock().getBlock().getName().getString()).append(" at ").append(e.blockPosition().toShortString()).append(";"); } // ponytail: what took the floor (floating gravel, an enderman's pick), proved not guessed (live 19:53 a still fall into lava, walk none)
                com.claudemod.ClaudeMod.LOGGER.info("[Claude move] the last tick on the ground or a climb before that fall: {}; round him now:{} (Controls.apply)", LAST_GROUND.getOrDefault(p.getUUID(), "?"), near.length() == 0 ? " no falling block, no enderman holding one" : near);;
                net.minecraft.core.BlockPos lg = LAST_GROUND_AT.get(p.getUUID()); if (lg != null && depth >= 4) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] the ledge he left, round {} (x {}..{} across, z {}..{} down):{} (Controls.apply)", lg.toShortString(), lg.getX() - 3, lg.getX() + 3, lg.getZ() - 3, lg.getZ() + 3, ledgeGrid(p, lg)); }
        }
        { net.minecraft.core.BlockPos mb = net.minecraft.core.BlockPos.containing(p.getX(), p.getY() - 1e-3, p.getZ()).below(); double gap = p.getY() - (mb.getY() + 1);
          boolean onMagma = p.onGround() && p.level().getBlockState(p.blockPosition().below()).is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK) // (vanilla: magma never hurts a player sneaking on it; World 15 stage 538 he stood in a magma pit till he died)
              || !p.onGround() && p.getDeltaMovement().y <= 0 && gap <= 1.0 && p.level().getBlockState(mb).is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK); // coming down onto it: the sneak held before he lands, as a player does (the burn fires in the landing move, before a sneak on the ground: 1 HP each breath in a magma bubble column, live 12:51-13:01 11-29 death 489, stage 1818)
          if (onMagma && !p.isShiftKeyDown()) { p.setShiftKeyDown(true); MAGMA_SNEAK.add(p.getUUID()); if (p instanceof com.claudemod.entity.ClaudeEntity ce2 && ce2.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] on magma at {}: sneaking, it doesn't burn a sneaking player (Controls.apply)", p.blockPosition().toShortString()); }
          else if (!onMagma && MAGMA_SNEAK.remove(p.getUUID()) && p.isShiftKeyDown()) p.setShiftKeyDown(false);
          long[] lh = LIP_SNEAK.contains(p.getUUID()) ? lipHold.get(p.getUUID()) : null; if (lh != null && (p.tickCount - lh[3] > 5 || p.tickCount - lh[1] >= 60 || p.tickCount < lh[3])) { LIP_SNEAK.remove(p.getUUID()); if (!onMagma) p.setShiftKeyDown(false); } } // (past the edge, or 2.5 s of it got him nowhere)
        p.xxa = 0; p.zza = 0;
        if (p instanceof com.claudemod.entity.ClaudeEntity rc && rc.rideForward != 0) { if (p.isPassenger()) p.zza = rc.rideForward; rc.rideForward = 0; } // (mounted: the forward key his ride holds, read by the mount under him)
        { var lc = com.claudemod.entity.nav.Leaps.control(p); // a drop or a jump running (Leaps.tick): its hands this tick, exactly, no lip guard, no auto sprint-jump, no path
          if (lc != null) {
              if (CURRENT_SNEAK.remove(p.getUUID()) && p.isShiftKeyDown() && !MAGMA_SNEAK.contains(p.getUUID()) && !LIP_SNEAK.contains(p.getUUID())) p.setShiftKeyDown(false); // (a leap of his own: no edge sneak left on to hold it back)
              if (lc.walk() != null && lc.walk().lengthSqr() > 1e-6) { double yaw = p.getYRot() * Mth.DEG_TO_RAD; double fx = -Math.sin(yaw), fz = Math.cos(yaw), rx = Math.cos(yaw), rz = Math.sin(yaw); float sc = (float) Mth.clamp(lc.scale(), 0.0, 1.0);
                  p.zza = (float) (lc.walk().x * fx + lc.walk().z * fz) * sc; p.xxa = (float) (lc.walk().x * rx + lc.walk().z * rz) * sc; }
              if (lc.sprint() != p.isSprinting()) p.setSprinting(lc.sprint());
              p.setJumping(lc.jump());
              return;
          } }
        boolean jumpNow = jump.pressed(); String jumpOff = null; // (which guard took a jump his task asked for: review 52, a tower's jumps gone 30 ticks, no line named the taker)
        Vec3 walk = nav.steer();
        double speed = nav.speed();
        { boolean edge = false; // standing still in water beside a drop of 4+: he sneaks, as a player holds shift there (vanilla's edge guard, Player.maybeBackOffFromEdge, holds a sneaking player on the ground against a current: no lift in it). Idle on his Bore's bridge block in flowing water, the current took him off its end, 9-10 down, 20 -> 10: rehearsal s1-b0e6 06:10:21, stage 2725; his lip guards ride on a walk of his own, and not in water
          if ((walk == null || walk.lengthSqr() < 1e-4) && move.wanted == null /* (never against a move of his, a breath or a swim: at air 119 by his footing in a lake, the breath's swim back held 15 s by this sneak, drowned; rehearsal s1-f81f 19:22:37, stage 2753) */ && (p.onGround() || p.isInWater() && !p.level().getBlockState(net.minecraft.core.BlockPos.containing(p.getX(), p.getY() - 0.7, p.getZ())).getCollisionShape(p.level(), net.minecraft.core.BlockPos.containing(p.getX(), p.getY() - 0.7, p.getZ())).isEmpty()) && p.isInWater()) { net.minecraft.core.BlockPos f = p.blockPosition(); var l = p.level(); // (bobbing in water over his block counts: sneaking sinks him onto it) (water only, its current: any idle tick still moving by a lava lake had him sneaking, his leaps held by it, 28 s slower to his pile across the lava, stage 2471)
              for (int dx = -1; dx <= 1 && !edge; dx++) for (int dz = -1; dz <= 1 && !edge; dz++) { if (dx == 0 && dz == 0) continue; net.minecraft.core.BlockPos c = f.offset(dx, 0, dz); if (!l.isLoaded(c) || !l.getBlockState(c).getCollisionShape(l, c).isEmpty()) continue; int d = 0; net.minecraft.core.BlockPos q = c.below(); while (d < 8 && l.getBlockState(q).getCollisionShape(l, q).isEmpty()) { d++; q = q.below(); } edge = d >= 4; } } // (to solid ground, water or not: falling water over a column he lands beside took 10 HP)
          if (edge && !p.isShiftKeyDown()) { p.setShiftKeyDown(true); CURRENT_SNEAK.add(p.getUUID()); if (p instanceof com.claudemod.entity.ClaudeEntity ce3 && ce3.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] standing still in water at {} by a drop of 4+: sneaking, the edge holds him against its current (Controls.apply)", p.blockPosition().toShortString()); }
          else if (!edge && CURRENT_SNEAK.remove(p.getUUID()) && p.isShiftKeyDown() && !MAGMA_SNEAK.contains(p.getUUID()) && !LIP_SNEAK.contains(p.getUUID())) p.setShiftKeyDown(false); }
        if (nav.wantsJump()) jumpNow = true;
        if (walk == null) {
            walk = move.steer(); from = "move";
            speed = move.speed();
        }
        double moveEnd = Double.MAX_VALUE; // a short move ends where it's set (it lets go 0.15 short; his slide and half-width past that): the lips and the lava past its end are no part of it. The look-aheads below read 0.7 to 1.3 on whatever the move, into the cell a bridge's Place was about to floor, so its walk there was a sneak under the slide guard's 0.04 a tick, 0.74 blocks/s (stage 2130)
        { Vec3 v0 = p.getDeltaMovement(); double hv0 = Math.sqrt(v0.x * v0.x + v0.z * v0.z);
          double end = "move".equals(from) && move.wanted != null ? move.wantedDist() : "nav".equals(from) ? nav.steerEnd : Double.MAX_VALUE; // (a tenth of a block back to the middle of his own cell, read 0.7 on into the hole beside it: 2 min at his own open door, rehearsed 12-15 20:14:50; stage 2440)
          if (end < Double.MAX_VALUE && hv0 <= 0.2 && !p.isSprinting() && p.onGround() && p.level().getBlockState(p.getOnPos()).getBlock().getFriction() <= 0.6f /* (ice and slime slide him on: read as far as ever) */ && (walk == null || hv0 < 0.04 || (v0.x * walk.x + v0.z * walk.z) / hv0 > 0.9)) moveEnd = end + 0.4; } // (at a walk, his slide along the move or none: a sprint or a slide across it reads as far as ever)
        look.apply(walk);
        { var p0 = nav.getPath(); if (p0 != null && !p0.isDone()) { var n0 = p0.getNextNode(); int off = Math.max(Math.abs(n0.x - p.getBlockX()), Math.abs(n0.z - p.getBlockZ())); // a path from before he was moved (a teleport, a respawn, a portal): its next step, far off, is no step of this walk, and the jump guard below read every cell of the line to it, loading the world along it (7 million blocks: the server thread never came back)
            if (off > 64) { com.claudemod.ClaudeMod.LOGGER.info("[Claude move] the path's next step at {},{},{} is {} blocks from him at {}: a path from before he was moved, dropped (Controls.apply)", n0.x, n0.y, n0.z, off, p.blockPosition().toShortString()); nav.stop(); } } }
        net.minecraft.world.level.pathfinder.Path planned = nav.getPath(); net.minecraft.world.level.pathfinder.Node nextNode = planned != null && !planned.isDone() ? planned.getNextNode() : null;
        stepTo = nextNode == null ? null : new net.minecraft.core.BlockPos(nextNode.x, nextNode.y, nextNode.z);
        if (walk != null && walk.lengthSqr() > 1e-4) guard = p.isInLava() ? "skipped (in lava)" : "clear";
        if (walk != null && walk.lengthSqr() > 1e-4 && !p.isInLava()) { /* lava ahead is never a step: live 01:05 and 01:22 a spin by the Nether portal walked him into the same lava pocket at -10 70 -5 twice (the lip guard below only knew drops) */
            Vec3 ld = walk.normalize();
            double hv = Math.sqrt(p.getDeltaMovement().x * p.getDeltaMovement().x + p.getDeltaMovement().z * p.getDeltaMovement().z);
            double[] reaches = p.isSprinting() || hv > 0.2 ? new double[] {0.45, 0.9, 1.4} : new double[] {0.45, 0.9}; // (at a sprint he slides a block on: 0.9 was seen too late)
            Vec3 sd = new Vec3(-ld.z, 0, ld.x).scale(0.3); // his shoulders, either side
            double reachCap = "move".equals(from) && hv <= 0.2 ? move.wantedDist() + 0.3 : Double.MAX_VALUE; // a short move's own end, his half-width past it: no farther (review 151, stage 1407: "into the middle" of his own block was refused for lava 0.9 ahead, past the move's end)
            boolean sneakEdge = p.isShiftKeyDown() && p.onGround() && !jumpNow; // vanilla keeps a sneaking player on his block: lava under the next cell is no fall (the lean to place a bridge block was refused, review 151)
            outer:
            for (double reach : reaches) for (int k = -1; k <= 1; k++) {
                if (reach > reachCap) continue;
                net.minecraft.core.BlockPos ah = net.minecraft.core.BlockPos.containing(p.getX() + ld.x * reach + sd.x * k, p.getY() + 0.1, p.getZ() + ld.z * reach + sd.z * k);
                if (ah.equals(p.blockPosition())) continue;
                boolean lavaAt = lavaCell(p, ah) && !(sneakEdge && !p.level().getFluidState(ah).is(net.minecraft.tags.FluidTags.LAVA));
                if (lavaAt && k != 0) { walk = ld.subtract(sd.scale(k * 2.0)).normalize(); guard = "steered off lava at his shoulder " + ah.toShortString() + " (the new way not looked at)"; continue outer; } // (only his shoulder would touch it: steered off that side, not stopped; walking a lava hole's edge stalled him dead) // ponytail: live 19:13 -153,51,-956: a shoulder hit at reach 0.45 stopped him dead 40+ s, the lava beside him not ahead
                if (lavaAt && nextNode != null && Math.abs(nextNode.x - p.getBlockX()) == 1 && Math.abs(nextNode.z - p.getBlockZ()) == 1 && Math.abs(nextNode.y - p.getBlockY()) <= 1) { // a diagonal step whose corner is over lava: round the other corner, one straight step then the next, like a player (stage 538: the path's diagonal past a lava pool's corner and the guard's stop, 2 min stood still at -49 102 89)
                    net.minecraft.core.BlockPos corner = null;
                    for (net.minecraft.core.BlockPos cc : new net.minecraft.core.BlockPos[] {new net.minecraft.core.BlockPos(nextNode.x, p.getBlockY(), p.getBlockZ()), new net.minecraft.core.BlockPos(p.getBlockX(), p.getBlockY(), nextNode.z)}) {
                        if (cc.equals(ah) || lavaCell(p, cc) || !p.level().getBlockState(cc).getCollisionShape(p.level(), cc).isEmpty() || !p.level().getBlockState(cc.above()).getCollisionShape(p.level(), cc.above()).isEmpty() || p.level().getBlockState(cc.below()).getCollisionShape(p.level(), cc.below()).isEmpty()) continue;
                        corner = cc; break; }
                    if (corner != null) { walk = new Vec3(corner.getX() + 0.5 - p.getX(), 0, corner.getZ() + 0.5 - p.getZ()); p.setSprinting(false);
                        if (p instanceof com.claudemod.entity.ClaudeEntity ce && ce.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] the diagonal to {},{},{} cuts lava's corner at {}: round by {} (Controls.apply)", nextNode.x, nextNode.y, nextNode.z, ah.toShortString(), corner.toShortString());
                        break outer; }
                }
                if (lavaAt) {
                    p.setSprinting(false); walk = null; refusedStep(p); guard = "stopped: lava ahead at " + ah.toShortString();
                    Vec3 v = p.getDeltaMovement(); if (reach < 1.0 && v.x * ld.x + v.z * ld.z > 0) p.setDeltaMovement(0, v.y, 0); // (and his slide stopped: the inputs off alone still carried him in)
                    if (p instanceof com.claudemod.entity.ClaudeEntity ce && ce.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] lava ahead at {}: not stepping (Controls.apply)", ah.toShortString());
                    break outer;
                }
            }
        }
        if (walk != null && walk.lengthSqr() > 1e-4 && !p.isInLava()) { // his box itself a step on: lava in a cell beside his own at his feet or head is never brushed (review 116, stage 1159: a bridge's turn round a lava fall's corner, the three points above missed the corner his box's side clipped)
            Vec3 ld = walk.normalize(); net.minecraft.world.phys.AABB nb = p.getBoundingBox().move(ld.x * 0.3, 0, ld.z * 0.3).inflate(0.05, 0, 0.05); int fy = p.getBlockY();
            for (int x = Mth.floor(nb.minX); x <= Mth.floor(nb.maxX); x++) for (int z = Mth.floor(nb.minZ); z <= Mth.floor(nb.maxZ); z++) {
                if (x == p.getBlockX() && z == p.getBlockZ()) continue;
                net.minecraft.core.BlockPos q = new net.minecraft.core.BlockPos(x, fy, z);
                if (!p.level().getFluidState(q).is(net.minecraft.tags.FluidTags.LAVA) && !p.level().getFluidState(q.above()).is(net.minecraft.tags.FluidTags.LAVA)) continue;
                Vec3 away = new Vec3(p.getX() - Mth.clamp(p.getX(), x, x + 1), 0, p.getZ() - Mth.clamp(p.getZ(), z, z + 1));
                if (away.lengthSqr() < 1e-6) continue; away = away.normalize();
                double into = -ld.dot(away); Vec3 nd = (into > 0 ? ld.add(away.scale(into)) : ld).add(away.scale(0.3)); // the part of his walk toward it dropped, a nudge off it: along the lava's edge, like a player
                ld = nd.lengthSqr() > 1e-6 ? nd.normalize() : away; walk = ld.scale(walk.length()); p.setSprinting(false); guard = "kept his box off lava at " + q.toShortString();
                if (p instanceof com.claudemod.entity.ClaudeEntity ce && ce.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] his box a step on would brush lava at {} (he's at {}, {}): along its edge instead (Controls.apply)", q.toShortString(), String.format("%.2f", p.getX()), String.format("%.2f", p.getZ()));
            }
        }
        if (walk != null && walk.lengthSqr() > 1e-4 && p.onGround() && !p.isInWater() && !p.isInLava()) { // lava anywhere under the open cell ahead: never a step, whatever the path says (live 10:53 World 15: a path's next node 2 down off a Nether ledge, "safe" to the path, the lake 18 under it)
            Vec3 ld0 = walk.normalize();
            for (double reach : p.isSprinting() ? new double[] {0.7, 1.4} : new double[] {0.7}) {
                net.minecraft.core.BlockPos ah0 = net.minecraft.core.BlockPos.containing(p.getX() + ld0.x * Math.min(reach, moveEnd), p.getY(), p.getZ() + ld0.z * Math.min(reach, moveEnd));
                if (ah0.equals(p.blockPosition()) || !p.level().getBlockState(ah0).getCollisionShape(p.level(), ah0).isEmpty()) continue;
                if (p.level().getBlockState(ah0).is(net.minecraft.world.level.block.Blocks.END_PORTAL) || p.level().getBlockState(ah0.below()).is(net.minecraft.world.level.block.Blocks.END_PORTAL)) continue; // (an End portal: stepping into it takes him to the End before any lava under it; fight_dragon's way in)
                if (nextNode != null && nextNode.y == (int) Math.floor(p.getY() + 0.2) /* (his feet's level as the path reads it: on soul sand getBlockY is the soul sand's layer, live 11:14-11:23 12-11 on a soul-sand lip over a lava sea, 9 min; stage 1747) */ && Math.abs(nextNode.x - p.getBlockX()) == 1 && Math.abs(nextNode.z - p.getBlockZ()) == 1 && groundUnder(p, new net.minecraft.core.BlockPos(nextNode.x, nextNode.y, nextNode.z), 1)
                        && ((ah0.getX() == nextNode.x && ah0.getZ() == p.getBlockZ()) || (ah0.getZ() == nextNode.z && ah0.getX() == p.getBlockX()))) continue; // ponytail: a flat diagonal to a floored node: his box stays over the two floors, the corner cell is no step (live 17:06, froze at -83 78 -919 over lava 10 down)
                int dn = 0; net.minecraft.core.BlockPos q0 = ah0.below(); boolean lv0 = false;
                while (dn < 48 && p.level().getBlockState(q0).getCollisionShape(p.level(), q0).isEmpty()) { if (p.level().getFluidState(q0).is(net.minecraft.tags.FluidTags.LAVA)) { lv0 = true; break; } if (!p.level().getFluidState(q0).isEmpty()) break; dn++; q0 = q0.below(); }
                if (lv0) { p.setSprinting(false); walk = null; refusedStep(p); /* (on record, as lava ahead and 2+ up are: his walker plans round it; unrecorded, it kept the path for 45 s, review 89, stage 1287) */ if (p instanceof com.claudemod.entity.ClaudeEntity ce && ce.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] lava {} below the open cell at {}: not stepping off (Controls.apply)", dn + 1, ah0.toShortString()); break; }
            }
        }
        { Vec3 v = p.getDeltaMovement(); double hv = Math.sqrt(v.x * v.x + v.z * v.z); // his own slide, whatever the walk says: a spin or a stall's recovery step carried him into lava past the guard on the walk's line (World 15 21:27, 115 48 -46)
          if (hv > 0.04 && !p.isInLava() && !p.isInWater()) { double vx = v.x / hv, vz = v.z / hv; boolean lv = false;
              for (double r : new double[] {0.35, 0.7, Math.min(2.0, 0.35 + hv * 5)}) { net.minecraft.core.BlockPos c0 = net.minecraft.core.BlockPos.containing(p.getX() + vx * Math.min(r, moveEnd), p.getY() + 0.1, p.getZ() + vz * Math.min(r, moveEnd)); if (!c0.equals(p.blockPosition()) && (lavaCell(p, c0) || hurtingDrop(p, c0))) { lv = true; break; } }
              if (lv) { p.setDeltaMovement(0, Math.min(v.y, 0), 0); p.setSprinting(false); p.setJumping(false); jumpNow = false; jumpOff = "sliding toward lava"; if (walk != null && walk.x * vx + walk.z * vz > 0) walk = null;
                  if (p instanceof com.claudemod.entity.ClaudeEntity ce && ce.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] sliding toward lava at {}: stopped (Controls.apply)", p.blockPosition().toShortString()); } } }
        if (nextNode != null && walk != null && p.onGround() && !p.onClimbable() && !p.level().getBlockState(new net.minecraft.core.BlockPos(nextNode.x, nextNode.y - 1, nextNode.z)).is(net.minecraft.tags.BlockTags.CLIMBABLE) && !p.level().getBlockState(new net.minecraft.core.BlockPos(nextNode.x, nextNode.y, nextNode.z)).is(net.minecraft.tags.BlockTags.CLIMBABLE) && nextNode.y - stairY(p) > 1.25 && /* (his real height: off 82.88, a top of 84 is a 1.1 jump, World 15 04:4x; on a stair, its top half, stage 946) */  Math.abs(nextNode.x + 0.5 - p.getX()) <= 1.6 && Math.abs(nextNode.z + 0.5 - p.getZ()) <= 1.6) { // the path's next step is 2+ up: no jump makes that (1.25 at most); jumped at, the hop carried him off a 1-block bridge 18 up (stage 538: 15 HP). Stood still: the walk's own planner cuts steps or towers
            walk = null; jumpNow = false; jumpOff = "the path's next step 2+ up"; p.setJumping(false); p.setSprinting(false);
            int ni = planned.getNextNodeIndex(); net.minecraft.world.level.pathfinder.Node prev = ni > 0 ? planned.getNode(ni - 1) : null;
            if (prev != null && prev.y - p.getY() <= 1.25 && prev.y - p.getY() > 0.4 && Math.abs(prev.x + 0.5 - p.getX()) <= 1.6 && Math.abs(prev.z + 0.5 - p.getZ()) <= 1.6) { // the step before it was skipped, never stood on (live 01:17: a 1-up stair at -864,36,1679 passed, then the next 2 up): back to it
                planned.setNextNodeIndex(ni - 1); backToSkipped++;
                { var lv0 = p.level(); var cA = new net.minecraft.core.BlockPos(prev.x, p.getBlockY(), p.getBlockZ()); var cB = new net.minecraft.core.BlockPos(p.getBlockX(), p.getBlockY(), prev.z); // (the cells round the way back to it, at his feet and head: 11:15 11-05 it went "back to that one" 139 times in 7.5 s and the log couldn't say what kept him off it)
                  com.claudemod.ClaudeMod.LOGGER.info("[Claude move] the path's next step at {},{},{} is 2 up from {}; the step before it at {},{},{} was skipped: back to that one (he's at {}, {}, {}, moving {}, {}; on the way back: {} {} / {} {} beside, {} over his head, {} over the step; {} / {} a block higher beside; steer: {}) (Controls.apply)", nextNode.x, nextNode.y, nextNode.z, p.blockPosition().toShortString(), prev.x, prev.y, prev.z,
                      String.format("%.2f", p.getX()), String.format("%.2f", p.getY()), String.format("%.2f", p.getZ()), String.format("%.2f", p.getDeltaMovement().x), String.format("%.2f", p.getDeltaMovement().z),
                      lv0.getBlockState(cA).getBlock().getName().getString(), lv0.getBlockState(cA.above()).getBlock().getName().getString(), lv0.getBlockState(cB).getBlock().getName().getString(), lv0.getBlockState(cB.above()).getBlock().getName().getString(),
                      lv0.getBlockState(p.blockPosition().above(2)).getBlock().getName().getString(), lv0.getBlockState(new net.minecraft.core.BlockPos(prev.x, prev.y + 1, prev.z)).getBlock().getName().getString(), lv0.getBlockState(cA.above(2)).getBlock().getName().getString(), lv0.getBlockState(cB.above(2)).getBlock().getName().getString(), nav.steerWhy.isEmpty() ? "-" : nav.steerWhy); } // (review 65: 16 s on soul sand, the cell over his head beside him unlogged)
            } else refusedStep(p);
            if (p instanceof com.claudemod.entity.ClaudeEntity ce1 && ce1.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] the path's next step at {},{},{} is {} up from {}: no jump makes that, not jumped at (Controls.apply)", nextNode.x, nextNode.y, nextNode.z, nextNode.y - (int) Math.floor(p.getY() + 0.01), p.blockPosition().toShortString());
        }
        if (jumpNow && p.onGround() && !p.isInWater() && !p.onClimbable() && nextNode != null && Math.max(Math.abs(nextNode.x - p.getBlockX()), Math.abs(nextNode.z - p.getBlockZ())) >= 2) { // a jump at a node a cell or more off, over what's between: a gap jump no planner priced (the walk planner prices those and runs them as Leaps); over a fall that hurts or lava, held, his own plan takes it (live 17:46 11-13: the path's next node 1 up across a gap, the walk stopped at the lip but the jump went on, steered over in the air, into the lava 19 down; stage 1719)
            double tx = nextNode.x + 0.5 - p.getX(), tz = nextNode.z + 0.5 - p.getZ(), len = Math.sqrt(tx * tx + tz * tz); net.minecraft.core.BlockPos gap = null;
            for (double r = 0.3; r < Math.min(len, 8) && gap == null; r += 0.3) /* (8: no jump is longer; never a scan down a line of any length) */ { net.minecraft.core.BlockPos q = net.minecraft.core.BlockPos.containing(p.getX() + tx / len * r, p.getY() + 0.1, p.getZ() + tz / len * r); if (!q.equals(p.blockPosition()) && !(q.getX() == nextNode.x && q.getZ() == nextNode.z) && hurtingDrop(p, q)) gap = q.immutable(); }
            if (gap != null) { jumpNow = false; jumpOff = "a jump across the gap at " + gap.toShortString() + " toward " + nextNode.x + "," + nextNode.y + "," + nextNode.z + " (a fall that hurts, or lava, under it)"; p.setJumping(false); p.setSprinting(false); walk = null; refusedStep(p, jumpOff);
                if (p instanceof com.claudemod.entity.ClaudeEntity ce3 && ce3.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] at {}: not jumping: {} (Controls.apply)", p.blockPosition().toShortString(), jumpOff); }
        }
        if (walk != null && p.onGround() && !p.isInWater() && !p.onClimbable() && nextNode != null && Math.abs(nextNode.x - p.getBlockX()) == 1 && Math.abs(nextNode.z - p.getBlockZ()) == 1 && nextNode.y >= (int) Math.floor(p.getY() + 0.2)) { int fy = (int) Math.floor(p.getY() + 0.2); // (his feet's level as the path reads it: on soul sand, 7/8 high, he stands at y .875 and getBlockY is the soul sand's own layer; the path's level step onto a full block read as a step up beside the drop and refused, 50 s of re-planned steps, live 10:41/10:54 12-11, stage 1746) // a diagonal step beside an open drop: going up (the step's face stops him across, his body slides along it) or with the other side shut, he ends up in the open side; vanilla's path takes a drop beside a diagonal as no bar. Refused, his own planner goes round it straight (D2D death-54, live 13:37:37 11-14: the diagonal 1 up to 300,65,484 beside 301,_,484 open 33 down to lava; stood over it, stepped back, jumped again, off; stage 1734)
            net.minecraft.core.BlockPos edge = diagonalDrop(p, p.getBlockX(), fy, p.getBlockZ(), nextNode.x, nextNode.y, nextNode.z); /* (the one answer: his plain route asks it too and goes by the other side, PlayerNav; stage 2778) */
            if (edge != null) { walk = null; jumpNow = false; jumpOff = "a diagonal step " + (nextNode.y > fy ? "up " : "") + "to " + nextNode.x + "," + nextNode.y + "," + nextNode.z + " beside the open drop at " + edge.toShortString(); p.setJumping(false); p.setSprinting(false); refusedStep(p, jumpOff);
                if (p instanceof com.claudemod.entity.ClaudeEntity ce4 && ce4.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] at {}: not taking {} (a fall that hurts, or lava, under it): his own way round (Controls.apply)", p.blockPosition().toShortString(), jumpOff); }
        }
        boolean safeStep = nextNode != null && (nextNode.y >= p.getBlockY() - 3 || fallKept(p, nextNode)) && Math.abs(nextNode.x + 0.5 - p.getX()) <= 1.6 && Math.abs(nextNode.z + 0.5 - p.getZ()) <= 1.6 && groundUnder(p, new net.minecraft.core.BlockPos(nextNode.x, nextNode.y, nextNode.z), 3); // (and ground really is under that step, 3 or less: stage 538, a node off a 2-cell pillar top passed as safe, 15 blocks of air under it, he walked off it to 5 HP) // his path's next step is right there and at most 3 down: the pathfinder already judged that fall; the lip check below cut across a corner of a hillside and had him shuffling at the edge (the user)
        if (jumpNow && walk != null && walk.lengthSqr() > 1e-4 && p.onGround() && !p.isInWater() && !p.onClimbable() && (nextNode == null || nextNode.y <= p.getBlockY()) && p instanceof com.claudemod.entity.ClaudeEntity gj && p.level() instanceof net.minecraft.server.level.ServerLevel lj) { // a jump at a step down falls the step and the jump's own 1.25 (vanilla's apex) on top: the path judged its step walked off (3 down, 0 HP) and safeStep waves it through, so the jump is priced here as his walker prices a drop, against what he keeps. Live 20:24:09 12-12 World 20: fleeing a witch at 1 HP, doFlee's bump jump at 223, 19, -249 toward the node 3 down, 4.3 fallen, 2 HP, dead; stage 2316
            Vec3 dj = walk.normalize();
            for (double reach : new double[] {0.7, 1.4}) {
                net.minecraft.core.BlockPos a = net.minecraft.core.BlockPos.containing(p.getX() + dj.x * Math.min(reach, moveEnd), p.getY(), p.getZ() + dj.z * Math.min(reach, moveEnd));
                if (a.equals(p.blockPosition()) || !lj.getBlockState(a).getCollisionShape(lj, a).isEmpty()) continue;
                int d = 0; net.minecraft.core.BlockPos q = a.below(); while (d < 40 && lj.getBlockState(q).getCollisionShape(lj, q).isEmpty() && lj.getFluidState(q).isEmpty()) { d++; q = q.below(); }
                if (d < 2 || !lj.getFluidState(q).isEmpty()) continue; // (1 down jumped is 2.25 fallen: no harm; a fluid under it is no fall, lava the guards above)
                float hurt = com.claudemod.entity.nav.Leaps.damage(gj, lj, d + 1.25f, lj.getBlockState(q)), hp = com.claudemod.entity.nav.Leaps.health(gj), keep = com.claudemod.entity.nav.Leaps.margin(gj);
                if (hurt <= 0 || hp - hurt >= keep) continue;
                jumpNow = false; jumpOff = "a jump off the " + d + "-down step at " + a.toShortString() + " (" + com.claudemod.entity.nav.Leaps.fmt(hurt) + " HP from its top: he's at " + com.claudemod.entity.nav.Leaps.fmt(hp) + ", under the " + (int) keep + " he keeps)"; p.setJumping(false);
                if (gj.tickCount - JUMP_HELD_SAID.getOrDefault(gj.getUUID(), -1000) >= 40 || gj.tickCount < JUMP_HELD_SAID.getOrDefault(gj.getUUID(), 0)) { JUMP_HELD_SAID.put(gj.getUUID(), gj.tickCount); com.claudemod.ClaudeMod.LOGGER.info("[Claude move] at {}: not jumping: {}; walking off it instead, {} down (next node {}, doing {}) (Controls.apply)", p.blockPosition().toShortString(), jumpOff, d, nextNode == null ? "none" : nextNode.x + "," + nextNode.y + "," + nextNode.z, gj.currentTask == null ? "-" : gj.currentTask.getClass().getSimpleName()); }
                break;
            }
        }
        if (walk != null && walk.lengthSqr() > 1e-4 && p.onGround() && !p.isInWater() && !p.onClimbable() && (nextNode != null ? nextNode.x != p.getBlockX() || nextNode.z != p.getBlockZ() : "move".equals(from) && move.wanted != null && !p.isShiftKeyDown() /* (sneaking, vanilla holds him on the block: a bridging lean to its edge) */ && !heldAt(p, walk.normalize(), 0.3) /* (a step that keeps something under his box is no slide off: back onto the ledge is the way out) */) && hurtingDrop(p, p.blockPosition())) { /* (and a move goal with no path, a fight's step back or its close-in: his body over the shaft at 108, 75, held by 0.004 of the ledge's block, the step on toward 108.26, 77.24 took him off it into the lava; rehearsal 2832 05:42:15, stage 2832's area, stage 2833) */ // ponytail: live 17:37 -123,77,-962: perched on a neighbour's corner over a 43-deep shaft, the step 1 up across it slid him off (the lip rule below never checks his own cell); his own planner (refusedStep) takes the step instead
            walk = null; jumpNow = false; jumpOff = "on an edge over an open drop"; p.setJumping(false); p.setSprinting(false); refusedStep(p);
            net.minecraft.world.phys.AABB bb = p.getBoundingBox(); net.minecraft.core.BlockPos sup = null; // ponytail: live 20:36 -111 84 -907, perched on a corner the planner (starting from his air cell) kept replanning the same flat step across the gap: step back onto the block that holds him so the next plan starts from real footing
            for (int sx = -1; sx <= 1 && sup == null; sx++) for (int sz = -1; sz <= 1 && sup == null; sz++) { net.minecraft.core.BlockPos c = p.blockPosition().offset(sx, -1, sz);
                if ((sx != 0 || sz != 0) && bb.maxX > c.getX() && bb.minX < c.getX() + 1 && bb.maxZ > c.getZ() && bb.minZ < c.getZ() + 1 && !p.level().getBlockState(c).getCollisionShape(p.level(), c).isEmpty()) sup = c.above(); }
            if (sup != null) walk = new Vec3(sup.getX() + 0.5 - p.getX(), 0, sup.getZ() + 0.5 - p.getZ());
            if (p instanceof com.claudemod.entity.ClaudeEntity ce2 && ce2.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] standing on an edge over the open drop at {}: not walking off it toward {}; back onto {} (Controls.apply)", p.blockPosition().toShortString(), nextNode != null ? nextNode.x + "," + nextNode.y + "," + nextNode.z : String.format("%.2f,%.2f,%.2f (a move goal, no path)", move.wanted.x, move.wanted.y, move.wanted.z), sup == null ? "nothing found" : sup.toShortString());
        }
        if (walk != null && walk.lengthSqr() > 1e-4 && p.onGround() && !p.isInWater()) { // ponytail: live 13:48, the next node 3 down was safe but the fight's walk took him off the lip a column over, 17 down: a safe node licenses only its own column // (a jump too: a crit's hop at a fortress deck's edge carried him off it into the lava 31 down, World 15 22:48; leaps run on their own, above) // the lip of a drop that would hurt (4+ blocks, no water below): no walking off it; the step-down rules cut a way instead (falls hurt him now, like anyone)
            Vec3 dir = walk.normalize();
            lipReach: for (double reach : p.isSprinting() ? new double[] {0.7, 1.4} : new double[] {0.7}) { // at a sprint he covers the last block in three ticks: the lip has to be seen a block sooner, and the sprint dropped so he stops in time
                net.minecraft.core.BlockPos ahead0 = net.minecraft.core.BlockPos.containing(p.getX() + dir.x * Math.min(reach, moveEnd), p.getY(), p.getZ() + dir.z * Math.min(reach, moveEnd));
                java.util.List<net.minecraft.core.BlockPos> cells = new java.util.ArrayList<>(java.util.List.of(ahead0)); // (a move goal with no path: the corner cells its line cuts too, his box brushes them on the way; a path's own corners are licensed by it, stage 2740)
                if ("move".equals(from)) for (net.minecraft.core.BlockPos sc : new net.minecraft.core.BlockPos[] {new net.minecraft.core.BlockPos(ahead0.getX(), ahead0.getY(), p.getBlockZ()), new net.minecraft.core.BlockPos(p.getBlockX(), ahead0.getY(), ahead0.getZ())}) if (!sc.equals(ahead0) && !cells.contains(sc)) cells.add(sc);
                for (net.minecraft.core.BlockPos ahead : cells) { if (walk == null) break;
                boolean nodeCol = safeStep && ahead.getX() == nextNode.x && ahead.getZ() == nextNode.z; // (the path's own next node: licensed by the path, and still asked of the planner below: one answer for drops, stage 2740)
                if (safeStep && nextNode.x != p.getBlockX() && nextNode.z != p.getBlockZ() && dir.dot(new Vec3(nextNode.x + 0.5 - p.getX(), 0, nextNode.z + 0.5 - p.getZ()).normalize()) > 0.9
                        && ((ahead.getX() == nextNode.x && ahead.getZ() == p.getBlockZ()) || (ahead.getZ() == nextNode.z && ahead.getX() == p.getBlockX()))) continue; // ponytail: live 14:09, a safe diagonal step 3 down off a pillar top: his box brushes the two side columns on the way, their deep drop froze him at the lip for a minute; heading for the node, they are part of that step
                if (ahead.equals(p.blockPosition()) || !p.level().getBlockState(ahead).getCollisionShape(p.level(), ahead).isEmpty()) continue;
                if (p.level().getBlockState(ahead).is(net.minecraft.world.level.block.Blocks.END_PORTAL) || p.level().getBlockState(ahead.below()).is(net.minecraft.world.level.block.Blocks.END_PORTAL)) continue; // (an End portal: no lip to fall off, the End)
                int drop = 0; boolean water = false, lava = false; net.minecraft.core.BlockPos q = ahead.below();
                while (drop < 40 && p.level().getBlockState(q).getCollisionShape(p.level(), q).isEmpty()) { if (p.level().getBlockState(q).is(net.minecraft.world.level.block.Blocks.POWDER_SNOW)) { water = true; break; } /* (powder snow takes a fall like water, no damage: he sinks in and breaks out, stage 1989) */ var fq = p.level().getFluidState(q); if (!fq.isEmpty()) { if (fq.is(net.minecraft.tags.FluidTags.LAVA)) { lava = true; break; } water = !(p.level() instanceof net.minecraft.server.level.ServerLevel sl) || com.claudemod.entity.nav.Leaps.waterCatches(sl, q, drop + 1); if (water) break; } drop++; q = q.below(); } // (water a landing only where he can't miss it, as his plan reads it: Leaps.waterCatches, stage 2737) // (only water is a landing: live 10:53 World 15 the lava lake 18 under a Nether ledge passed as "water below", he walked off it with his whole kit)
                if (!lava && !water && com.claudemod.entity.nav.ActionPath.unstable(p.level(), q) && com.claudemod.entity.nav.ActionPath.lavaUnder(p.level(), q)) lava = true; // (his footing a falling block over lava: no floor, the lava under it is (rehearsal s1-944e0434 05:10:43, stage 2830))
                if (lava) { p.setSprinting(false); walk = null; jumpNow = false; jumpOff = "lava " + (drop + 1) + " below the lip at " + ahead.toShortString(); p.setJumping(false); /* (the walk stopped but the path's jump went on: a standing hop toward a node 1 up across a gap, steered over it in the air, into the lava 19 down, live 17:46 11-13, stage 1719) */ refusedStep(p); if (p instanceof com.claudemod.entity.ClaudeEntity ce && ce.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] lava {} below the lip at {}: not stepping off (Controls.apply)", drop + 1, ahead.toShortString()); break lipReach; } // (the whole column: water at the bottom of a deep drop is a fine landing, like any player jumping into a pool)
                String dropNo = drop >= 1 && p instanceof com.claudemod.entity.ClaudeEntity ce3 && p.level() instanceof net.minecraft.server.level.ServerLevel sl3 ? com.claudemod.entity.nav.ActionPath.walkOffWhy(ce3, sl3, p.blockPosition(), ahead) : !nodeCol && drop >= 4 && !water ? "" : null; // (the planner's own answer for this drop, any reason it turns one down; rehearsal s1-c12f 09:01:39 the walker alone took one it had refused)
                if (dropNo != null) { jumpNow = false; jumpOff = "the lip at " + ahead.toShortString() + " (" + drop + " down, walk from " + from + " toward " + String.format("%.2f %.2f", dir.x, dir.z) + ", reach " + reach + (dropNo.isEmpty() ? "" : "; the planner: " + dropNo) + ")"; p.setJumping(false); if (reach > 1) { p.setSprinting(false); walk = walk.scale(0.3); } else { int held = lipHeld(p, nextNode, nav); boolean hit = safeStep && held >= 10 && hitOffLip(p, drop + 1); if (safeStep && !nodeCol && held >= 10 && held < 60 && !hit) { /* (a column his box brushes on the way to the path's safe step: sneaking on to it; the step itself turned down by the planner is a stop, stage 2740) */ p.setSprinting(false); if (!p.isShiftKeyDown()) { p.setShiftKeyDown(true); LIP_SNEAK.add(p.getUUID()); com.claudemod.ClaudeMod.LOGGER.info("[Claude move] held {} ticks at the lip {} ({} down), his step to {},{},{} a safe one: sneaking on, no edge lets a sneaking player go (Controls.apply)", held, ahead.toShortString(), drop + 1, nextNode.x, nextNode.y, nextNode.z); } break; } /* (the refusal alone changed nothing: his walker planned the same step again, 75 times, stage 2440) */ walk = null; refusedStep(p, "a fall of " + drop + " off the lip at " + ahead.toShortString() + (hit ? ", no sneaking on: a hit would put him over it" : "")); /* (on record like lava and 2+ up: unrecorded, Stall named a stem by the node, review 42/51) */ if (p instanceof com.claudemod.entity.ClaudeEntity ce && ce.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] stopped at the lip {}: {} down, {} (next node {}, safe step {}: {} down, ground under it {}) (Controls.apply)", ahead.toShortString(), drop + 1, dropNo.isEmpty() ? "no water" : "the planner turns it down: " + dropNo, nextNode == null ? "none" : nextNode.x + "," + nextNode.y + "," + nextNode.z, safeStep, nextNode == null ? "-" : p.getBlockY() - nextNode.y, nextNode == null ? "-" : groundUnder(p, new net.minecraft.core.BlockPos(nextNode.x, nextNode.y, nextNode.z), 3)); } break lipReach; } } // a block out: ease off; at the lip: stop (logged: live 19:27-19:32 11-08 four minutes on one cell with a node 4 down and no line said why)
            }
        }
        { int[] tr = TRACE.get(p.getUUID()); if (tr != null) { if (p.tickCount > tr[0]) TRACE.remove(p.getUUID()); else { int cell = p.blockPosition().hashCode() * 31 + guard.hashCode(); if (cell != tr[1]) { tr[1] = cell;
            com.claudemod.ClaudeMod.LOGGER.info("[Claude move] trace: at {}, {}, {} ({}), moving {}, {}, {}, on ground {}, in lava {}; steer from {} {}, next node {}; lava guard: {} (Controls.apply)", String.format("%.2f", p.getX()), String.format("%.2f", p.getY()), String.format("%.2f", p.getZ()), p.blockPosition().toShortString(), String.format("%.2f", p.getDeltaMovement().x), String.format("%.2f", p.getDeltaMovement().y), String.format("%.2f", p.getDeltaMovement().z), p.onGround(), p.isInLava(), from, walk == null ? "none" : String.format("%.2f %.2f", walk.x, walk.z), nextNode == null ? "none" : nextNode.x + "," + nextNode.y + "," + nextNode.z, guard); } } } }
        if (p.onGround() && p instanceof com.claudemod.entity.ClaudeEntity) LAST_GROUND_AT.put(p.getUUID(), p.getOnPos().immutable());
        if ((p.onGround() || p.onClimbable()) && p instanceof com.claudemod.entity.ClaudeEntity) LAST_GROUND.put(p.getUUID(), String.format((p.onGround() ? "on " + p.level().getBlockState(p.getOnPos()).getBlock().getName().getString() + " at " + p.getOnPos().toShortString() : "climbing, in " + p.level().getBlockState(p.blockPosition()).getBlock().getName().getString() + " at " + p.blockPosition().toShortString()) + ", at %.3f %.2f %.3f, v %.2f %.2f %.2f, walk %s, next node %s, sprint %s, jump %s, safeStep %s, move goal %s", p.getX(), p.getY(), p.getZ(), p.getDeltaMovement().x, p.getDeltaMovement().y, p.getDeltaMovement().z, walk == null ? "none" : String.format("%.2f %.2f", walk.x, walk.z), nextNode == null ? "none" : nextNode.x + "," + nextNode.y + "," + nextNode.z, p.isSprinting(), jumpNow, safeStep, move.debug())); // (what carried him off an edge: proved from this, not guessed)
        if (walk != null && walk.lengthSqr() > 1e-4) {
            double yaw = p.getYRot() * Mth.DEG_TO_RAD;
            double fx = -Math.sin(yaw), fz = Math.cos(yaw); // where he's facing
            double rx = Math.cos(yaw), rz = Math.sin(yaw);  // his left
            float scale = (float) Mth.clamp(speed, 0.2, 1.0);
            if (p.isShiftKeyDown() || p.isVisuallyCrawling()) scale *= 0.3f;        // sneaking (and crawling under a low ceiling) is slow, the same as the vanilla client
            if (p.isUsingItem()) scale *= 0.2f;           // using something (a shield up, eating) is slower still, the same as the vanilla client
            if (p.isInWater() && !p.isSwimming()) { // a current: aim into it, so his way over the ground (his push plus the water's) points where he's going, as a player steers across one (aimed at the node alone the drip's flow carried him sideways onto a wall pocket's corner in his wet mine row, food 5, stage 1776)
                Vec3 push = currentPush(p), w = new Vec3(walk.x, 0, walk.z).normalize(); double a = 0.0196 * Math.min(1.0, walk.length() * scale); // (vanilla's water walk: 0.02 a tick per unit of input, input x0.98)
                Vec3 perp = push.subtract(w.scale(push.dot(w))); double s = Math.min(0.95, perp.length() / a);
                if (s > 1e-3) walk = w.scale(Math.sqrt(1 - s * s)).subtract(perp.normalize().scale(s)).scale(walk.length());
            }
            p.zza = (float) (walk.x * fx + walk.z * fz) * scale;
            p.xxa = (float) (walk.x * rx + walk.z * rz) * scale;
            // a player sprints wherever he's going (the user: sprinting and sprint-jumping are the default), walks only for the last couple of blocks, sneaking, eating, a shield up, or an empty stomach
            var path = nav.getPath();
            double left = path != null && !path.isDone() ? Math.sqrt(p.blockPosition().distSqr(path.getEndNode().asBlockPos())) : move.wantedDist(); // (to where the path he is on ends, not to the place it was asked for: a path that stops short of a pile 33 under the ground read as "33 to go" at its last node, the sprint and the hop kept, and he hopped over that node and back for 23 s, rehearsal 5 23:52 12-04; stage 1879)
            if (path != null && !path.isDone() && p instanceof com.claudemod.entity.ClaudeEntity ce && ce.currentTask instanceof com.claudemod.entity.life.Task.GoTo cur && ce.tasks.peek() instanceof com.claudemod.entity.life.Task.GoTo nx) { // (a leg of a longer way: what is left runs on into the next leg where that goes on ahead. At each 10-block leg's end he dropped the sprint 2.5 short and the hop 4 short, 12 ticks a leg at a walk; stage 1880)
                var end = path.getEndNode().asBlockPos(); double ax = end.getX() + 0.5 - p.getX(), az = end.getZ() + 0.5 - p.getZ(), bx = nx.pos().getX() - end.getX(), bz = nx.pos().getZ() - end.getZ(), al = Math.hypot(ax, az), bl = Math.hypot(bx, bz);
                if (end.distSqr(cur.pos()) <= 6.25 && bl > 1 && Math.abs(nx.pos().getY() - end.getY()) <= 2 && (al < 0.5 || (ax * bx + az * bz) / (al * bl) > 0.7)) left += bl;
            }
            boolean sprint = (speed > 1.1 || left > 2.5 || p.isUnderWater() || p.isSwimming()) && p.zza > 0.5f && !p.isShiftKeyDown() && p.getFoodData().getFoodLevel() > 6 && !p.isUsingItem()
                    && (!p.isInWater() || p.isUnderWater() || p.isSwimming()); // (vanilla's client: no sprint in water with his head out unless swimming; the server alone let him keep the sprint's water speed paddling at the surface) (swimming, kept to the leg's end: let go, the pose ends, and with his eyes out at the waterline only a dip under starts it again, 1.5 s a leg, stage 2240)
            if (sprint != p.isSprinting()) p.setSprinting(sprint); // (under water always: a player sprint-swims, and only the swim pose fits a 1-high flooded gap; 11-04 17:35 and 17:37 he drowned twice at 535,13,117 pressed under one, standing, 2 cells from air)
            int arc = sprint && p.onGround() && !p.isInWater() && (!com.claudemod.entity.ClaudeSpawner.testing || hopInTests) ? hopArc(p, walk.normalize(), 0.98 * scale) : 0; // (his jump from here flown ahead, hopArc)
            if (jumpNow && arc < 0 && nav.wantsJump() && !jump.pressed() && !p.horizontalCollision) jumpNow = false; // (a step up ahead and this jump comes down against its face: on at a run, the jump that lands on it is a tick or two off; against the face it is taken as ever)
            if (sprint && left > 4 && arc > 0 && p.onGround() && !p.isInWater() && !jumpNow && p.getFoodData().getFoodLevel() >= 10 && (!com.claudemod.entity.ClaudeSpawner.testing || hopInTests) && openGround(p, walk.normalize())) jumpNow = true; // (off in the test box: its stages are a few blocks each, and a hop at a stage's edge reads as the wrong move) // sprint-jumping on open ground: faster, at a hunger price he can afford
            if (jumpNow) p.setJumping(true);
        } else if (p.isSwimming() && p instanceof com.claudemod.entity.ClaudeEntity cw && !(cw.work != null && cw.tickCount - cw.work.noSwimTick <= 2) /* (not when his walk just refused the swim at its goal: W held carried him on into a roofed flood past his breath, stage 2752) */ && (cw.currentTask instanceof com.claudemod.entity.life.Task.GoTo gt && gt.pos().distToCenterSqr(p.position()) > 4 || cw.currentTask == null && cw.tasks.peek() instanceof com.claudemod.entity.life.Task.GoTo)) {
            p.zza = 1f; // one walk handing over to the next mid-swim: W stays held, as a player's does (the gap tick let go of the sprint and the swim pose with it; head out, he had to dip under again: 1.5 s a 10-block leg, stage 2240)
        } else if (p.isSprinting()) {
            p.setSprinting(false);
        }
        // In water, like a player: swim toward where he's going. Going up (or nowhere): hold space and stay afloat.
        // Going down (a flooded staircase, a lake bed): dive. Running out of air: up for a breath no matter what.
        if (p.isInWater() && (p.getFluidHeight(net.minecraft.tags.FluidTags.WATER) > p.getFluidJumpThreshold() || p.isSwimming())) { // (swimming too: at the top with his eyes out the swim box is under 0.4 in, and with this skipped nothing held him at the waterline, the path's jump took him out of the water and the pose with it, stage 2240)
            var path = nav.getPath();
            net.minecraft.core.BlockPos goal = path != null && !path.isDone() ? path.getNextNodePos()
                    : Double.isNaN(move.wantedY()) ? null : net.minecraft.core.BlockPos.containing(move.wanted);
            // only dive for somewhere underwater; a lower spot on dry land (past a river bank) means swim across and climb out
            boolean roofed = true, rockOver = false; for (int dy = 1; dy <= 16; dy++) { net.minecraft.core.BlockPos q = p.blockPosition().above(dy); if (!p.level().getFluidState(q).isEmpty()) continue; roofed = rockOver = !p.level().getBlockState(q).getCollisionShape(p.level(), q).isEmpty(); break; } // rock over the water, or no air within 16 up: up is no breath (only 4 looked at: live 23:05 11-04 World 17, the water ran on past them to rock, "up no matter what" floated him over the way back down till he drowned)
            net.minecraft.core.BlockPos next = goal == null ? null : new net.minecraft.core.BlockPos(p.getBlockX() + Integer.signum(goal.getX() - p.getBlockX()), goal.getY(), p.getBlockZ() + Integer.signum(goal.getZ() - p.getBlockZ()));
            net.minecraft.core.BlockPos cornerX = goal == null ? null : new net.minecraft.core.BlockPos(next.getX(), goal.getY(), p.getBlockZ()), cornerZ = goal == null ? null : new net.minecraft.core.BlockPos(p.getBlockX(), goal.getY(), next.getZ()); // (a diagonal step passes both side cells: next is the goal itself there, and the rock over the two sides went unseen, death 1488 live 12:45 11-19, stage 1782)
            int room = 1, body = (int) Math.ceil(p.getBbHeight()); while (goal != null && room <= body && p.level().getBlockState(goal.above(room)).getCollisionShape(p.level(), goal.above(room)).isEmpty() && p.level().getBlockState(next.above(room)).getCollisionShape(p.level(), next.above(room)).isEmpty() && p.level().getBlockState(cornerX.above(room)).getCollisionShape(p.level(), cornerX.above(room)).isEmpty() && p.level().getBlockState(cornerZ.above(room)).getCollisionShape(p.level(), cornerZ.above(room)).isEmpty()) room++; // the first rock over the goal, the next cell toward it or the side cells a diagonal step passes, within his body's height
            boolean swimInto = goal != null && goal.getY() >= p.getBlockY() && p.level().getFluidState(goal).is(net.minecraft.tags.FluidTags.WATER) && !p.level().getBlockState(goal.above()).getCollisionShape(p.level(), goal.above()).isEmpty() && p.getFoodData().getFoodLevel() > 6 && !(p.isSwimming() && goal.getY() == p.getBlockY() && p.getY() > goal.getY() + 1 - p.getBbHeight() - 0.1); /* (level with it and swimming too high for it: down till he fits, as for any low gap; his press on the rock over it held jump, 17 s, drowned: rehearsed World 21 12-15 14:14, stage 2435) */ // the goal itself a 1-high flooded cell (rock right over it): only his swim box fits in it, and a dive "till his body fits under it" only takes him under the cell, never into it; a player sprint-swims in (live 15:01-15:28 12-09: 530, 54, 1565 under his own plug, dived to 530, 53, back to the shore and the same way again, 27 min; stage 1975)
            boolean lowGap = !swimInto && goal != null && room <= body && p.getY() > goal.getY() + room - p.getBbHeight() - 0.1; // rock that low: down in his cell till his body fits under it (his swim box is 0.6 high; standing, 1.8: food 5, no sprint, no swim pose, he pressed into a 2-high tunnel's roof and the press's jump held him there, death 43 live 04:11 11-18, stage 1770)
            net.minecraft.core.BlockPos ahead = goal == null || goal.getY() > p.getBlockY() ? null : new net.minecraft.core.BlockPos(next.getX(), p.getBlockY(), next.getZ()); int over = 1; while (ahead != null && over <= body && p.level().getBlockState(ahead.above(over)).getCollisionShape(p.level(), ahead.above(over)).isEmpty()) over++;
            boolean gapHere = !(swimInto && ahead != null && ahead.equals(goal)) && ahead != null && !ahead.equals(p.blockPosition()) && over <= body && p.getY() > p.getBlockY() + over - p.getBbHeight() - 0.1 && p.level().getFluidState(ahead).is(net.minecraft.tags.FluidTags.WATER); // the flooded cell toward the goal at his own level, rock over it lower than his body: down to fit under it, whatever the goal past it is (the dry cells two off past a 1-high gap: no dive for a dry goal, the hcoll jump held him up on that rock 16 s, death 395 live 04:49 11-29, stage 1814)
            boolean diving = goal != null && (goal.getY() < p.getBlockY() || lowGap || gapHere) && (p.getAirSupply() > 60 || roofed || lowGap || gapHere) // (low on air under a rock roof the way out can be down: "up no matter what" held him floating a cell over it, 12:02 11-04) // a block below his feet block, not half a block below his y: afloat at y+0.5 in a 2-deep pool every goal on his own level read as a dive and pinned him to the bottom
                    && (gapHere || diveReach(p, goal) && p.level().getFluidState(goal).is(net.minecraft.tags.FluidTags.WATER));
            boolean mining = p instanceof com.claudemod.entity.ClaudeEntity ce && ce.currentTask instanceof com.claudemod.entity.life.Task.Break bk && p.getEyePosition().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(bk.pos())) <= ce.blockInteractionRange() + 0.5 && bottomReaches(p, bk.pos(), ce.blockInteractionRange()); // (the bottom only where it is a place to mine it from: stage 1923) // (a break still past his reach is a walk to it: up and out like any walk; reviews 430/42, live 12:37 11-08: held against a bank 30 s on the way to his furnace 8 off, the jump held back for the break)
            boolean swimOn = !diving && !mining && goal != null && p.zza > 0.5f && !p.isShiftKeyDown() && p.getFoodData().getFoodLevel() > 6 && !p.isUsingItem() && p.getAirSupply() > 100 && (goal.getY() <= p.getBlockY() || goal.getY() == p.getBlockY() + 1 && p.level().getFluidState(goal.below()).is(net.minecraft.tags.FluidTags.WATER)) && diveReach(p, goal) && p.level().getFluidState(goal).is(net.minecraft.tags.FluidTags.WATER) && p.level().getFluidState(p.blockPosition().below()).is(net.minecraft.tags.FluidTags.WATER); // across deep water to water ahead (a cell up only where it's deep water too: a film of water on a ledge a cell up is a climb out, jump held, not a swim on: he hung under the lip of a waterfall's top, stage 1779): no jump held, he slips under into the swim pose and sprint-swims, as fast as a sprint on land (a player never paddles across holding space; review 190, stage 1175); his air and the way out (the next step on land) take jump back
            if (swimInto && !diving && goal.getX() == p.getBlockX() && goal.getZ() == p.getBlockZ() && goal.getY() == p.getBlockY() + 1 && p.isUnderWater() && p.getAirSupply() > 60) { // right under that 1-high flooded cell, eyes under: a player looks up and sprint-swims into it, his swim box rising where he looks (Player.travel); standing or crouched he only presses on its rock, no forward input, no sprint, no swim pose (stage 1975)
                if (p.zza < 0.6f) p.zza = 0.6f; if (!p.isSprinting()) p.setSprinting(true); p.setXRot(-60f); jumpNow = false; jumpOff = "swimming up into a 1-high cell";
            }
            if (swimOn && p instanceof com.claudemod.entity.ClaudeEntity ce1 && ce1.tickCount % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] sprint-swimming at {} toward {} (air {}, swimming {}) (Controls.apply)", p.blockPosition().toShortString(), goal.toShortString(), p.getAirSupply(), p.isSwimming());
            if (!diving && rockOver && (goal == null || goal.getY() <= p.getBlockY()) && p.isSwimming() && p.getXRot() < 0) p.setXRot(0); // under rock with nothing above to go to: swim level (a swimmer goes where he looks; looking up he climbed the flooded cave to its roof, death 39, stage 1766)
            if (diving && jumpNow && p.horizontalCollision && p instanceof com.claudemod.entity.ClaudeEntity ced && ced.tickCount % 20 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude move] diving at {} (y {}, toward {}, low gap {}, swimming {}, hcoll {}) with jump held: pressed {}, path's jump {} (Controls.apply)", p.blockPosition().toShortString(), String.format("%.2f", p.getY()), goal.toShortString(), lowGap, p.isSwimming(), p.horizontalCollision, jump.pressed(), nav.wantsJump()); // (death 45 live 15:37 11-18: pinned under a ledge at y 20.6 jumping while the dive pushed down; no stage repro yet, so the source first)
            if (diving) { if (jumpNow) { jumpNow = false; jumpOff = "diving (a held jump and the dive cancel out: he floats in place)"; } p.setDeltaMovement(p.getDeltaMovement().add(0, -0.04, 0)); /* (death 1488 live 12:45 11-19: the reflex's jump at the air two cells off held him at the rock over the 1-high gap while the dive pushed down, 12 s; death 45's "jumping while the dive pushed down" too; stage 1782) */ if (p.isSwimming()) p.setXRot(net.minecraft.util.Mth.approachDegrees(p.getXRot(), 60f, 30f)); } // the same push down a sneaking swimmer gets; a swimming player's sink follows his look (Player.travel), so look down like one
            else if (swimOn) { jumpNow = false; jumpOff = "swimming on"; if (!p.isSwimming()) p.setDeltaMovement(p.getDeltaMovement().add(0, -0.04, 0));
                else if (!roofed && p.level().getFluidState(goal.above()).isEmpty()) { // open sky and his way on at the top: eyes just out at the waterline, he breathes on the move (under it his air ran down and the breath reflex stopped him 2.5 s a time, then the dip again: stage 2241, live 12-12 12:58 "in water 15.8 s ... 44 swum")
                    double top = waterTop(p), eye = p.getEyeY(), vy = p.getDeltaMovement().y;
                    if (eye + vy * 4 < top + 0.12) { jumpNow = true; jumpOff = null; } // (a swimmer rises where he looks only with his head's point in water (Player.travel); 0.3 under, it is in the air over the lake and only a held jump lifts him: pressed till the coast (x0.8 a tick) brings his eyes out)
                    p.setXRot(eye > top + 0.3 ? 8f : 0f); // (level holds his height, sprinting has no sink; a touch down when too high, his box would leave the water and the pose with it)
                }
            } // (the path's own jump in water held him afloat too; afloat, his eyes stay out and vanilla never starts the swim: a dip, as a player's sprint at the surface does)
            else if (!mining && !swimOn && (!wading(p) && !((rockOver || roofed && goal != null) && (goal == null || goal.getY() <= p.getBlockY())) || (p.horizontalCollision && goal != null && !(p instanceof com.claudemod.entity.ClaudeEntity ce0 && (ce0.staying || ce0.currentTask instanceof com.claudemod.entity.life.Task.Place))))) jumpNow = true; /* (no air within 16 up is no breath up there either: with his way on at his level or below, no jump held; standing (hunger 5, no swim pose) the held jump floated him a half block over the floor he had to be on to fit under the next roof, the way searched again with every bob, aim flipping, death 83 live 19:44 11-21, stage 1789) */ // Stay on the bottom while mining: automatic swimming adds the airborne mining penalty. (under rock, space only toward a goal above him: up there is no surface, only the roof; a walk with no swim to its end floated him y19 -> y31 into a sealed flooded cave on full air, death 39 live 13:35 11-17, stage 1766)
        }
        if (jumpNow && CURRENT_SNEAK.contains(p.getUUID()) && !p.isUnderWater()) { jumpNow = false; jumpOff = "held at an edge in a current: no jump that lifts him over it"; } // (vanilla's edge guard holds only a move with no rise in it: the stay-afloat jump at the bridge's edge lifted him and the current took him over, stage 2725)
        p.setJumping(jumpNow);
        if (jump.pressed() && !jumpNow && jumpOff != null) { if (jumpTaken == null) jumpTaken = new java.util.HashMap<>(); jumpTaken.put(p.getUUID(), p.tickCount + "|" + jumpOff); }
    }

    /** Standing on the bottom of the water under him, the block still in his reach: "stay on the bottom while mining" holds there (a flooded tunnel, a pool he stands in). A deep hole's bottom is no place to mine a block on its bank from: let go there, he sank 5 down, out of reach, his eyes under (a twenty-fifth of a dig's speed), up for air every 15 s. Live 01:26:50-01:34:28 12-06: his furnace on the ice beside his fishing hole, 7.5 min; stage 1923. */
    static boolean bottomReaches(Player p, net.minecraft.core.BlockPos b, double reach) {
        var lv = p.level(); net.minecraft.core.BlockPos q = p.blockPosition(); int n = 0;
        while (lv.getFluidState(q.below()).is(net.minecraft.tags.FluidTags.WATER) && lv.getBlockState(q.below()).getCollisionShape(lv, q.below()).isEmpty()) { if (++n > 16) return false; q = q.below(); }
        if (new Vec3(p.getX(), q.getY() + 1.62, p.getZ()).distanceTo(Vec3.atCenterOf(b)) > reach) return false;
        if (!lv.getFluidState(q.above()).is(net.minecraft.tags.FluidTags.WATER)) return true; // (a pool he stands in with his eyes out: the dig at full speed down there)
        net.minecraft.core.BlockPos s = p.blockPosition(); int k = 0; while (lv.getFluidState(s).is(net.minecraft.tags.FluidTags.WATER)) { if (++k > 16) return true; s = s.above(); }
        if (!lv.getBlockState(s).getCollisionShape(lv, s).isEmpty()) return true; // (rock over the water, a flooded tunnel: no surface to dig from, the bottom it is)
        return new Vec3(p.getX(), s.getY() + 0.3, p.getZ()).distanceTo(Vec3.atCenterOf(b)) > reach; // (afloat at the surface his eyes are out: a fifth of the speed, no air spent; down there, eyes under, the same fifth and his air. Live 06:11-06:14+ 12-06: cobbled deepslate 2 under the surface, in reach from it, dug from 3 under, sinking, crack 0.002 a tick, up for air every 15 s and the dig lost each time; stage 1932)
    }
    /** The water's push on him this tick, flat, as vanilla works it out for a player (Entity.updateFluidHeightAndDoFluidPushing): the flows of the water cells his box is in, averaged, x0.014. */
    static Vec3 currentPush(Player p) {
        var b = p.getBoundingBox().deflate(0.001); Vec3 sum = Vec3.ZERO; int k = 0;
        for (var q : net.minecraft.core.BlockPos.betweenClosed(Mth.floor(b.minX), Mth.floor(b.minY), Mth.floor(b.minZ), Mth.ceil(b.maxX) - 1, Mth.ceil(b.maxY) - 1, Mth.ceil(b.maxZ) - 1)) {
            var fs = p.level().getFluidState(q); if (!fs.is(net.minecraft.tags.FluidTags.WATER)) continue;
            double d = q.getY() + fs.getHeight(p.level(), q) - b.minY; if (d < 0) continue;
            Vec3 f = fs.getFlow(p.level(), q); sum = sum.add(d < 0.4 ? f.scale(d) : f); k++;
        }
        return k == 0 ? Vec3.ZERO : new Vec3(sum.x, 0, sum.z).scale(0.014 / k);
    }

    /** A water cell lower than him is under this water only a short swim across (16): his pile's cell, water in a flooded shaft 214 off and 26 lower, read as this lake's and he dove for it down the bed, breath after breath, till it despawned (rehearsal 12-04, stage 1873). Farther across: over the top first, like a player. */
    /** The height of the water's top over him: the last water cell up from his feet and its fluid's own height. */
    static double waterTop(net.minecraft.world.entity.Entity p) { var lv = p.level(); net.minecraft.core.BlockPos q = p.blockPosition(); if (lv.getFluidState(q).isEmpty()) q = q.below(); for (int i = 0; i < 4 && !lv.getFluidState(q.above()).isEmpty(); i++) q = q.above(); return q.getY() + lv.getFluidState(q).getHeight(lv, q); }
    public static boolean diveReach(net.minecraft.world.entity.Entity p, net.minecraft.core.BlockPos goal) { double dx = goal.getX() + 0.5 - p.getX(), dz = goal.getZ() + 0.5 - p.getZ(), r = com.claudemod.entity.life.Weights.w("swim.dive_across", 16); return dx * dx + dz * dz <= r * r; }

    /** In shallow water, head out and the bottom right under him: a player just stands and walks there (full mining speed). */
    public static boolean wading(net.minecraft.world.entity.Entity p) {
        if (!p.isInWater() || p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)) return false;
        net.minecraft.core.BlockPos under = net.minecraft.core.BlockPos.containing(p.getX(), p.getY() - 0.6, p.getZ());
        return !p.level().getBlockState(under).getCollisionShape(p.level(), under).isEmpty();
    }
}
