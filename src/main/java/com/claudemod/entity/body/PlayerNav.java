package com.claudemod.entity.body;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/**
 * Finding and walking routes, for a player body. Minecraft's pathfinder only works for mobs, so routes are
 * worked out by a stand-in (a zombie that is never added to the world, standing where he stands, about his
 * size); then he walks them himself with player inputs, node by node, jumping up steps.
 * Same calls as the old mob navigation, so the rest of the code doesn't care which body he has.
 */
public final class PlayerNav {
    private final Player p;
    private Zombie probe;
    private Path path;
    private double speed = 1.0;
    private boolean jump;
    // progress watchdog: no closer to the next node for a while = stuck, drop the path (callers re-path)
    private int nodeIndex = -1;
    private double bestToNode = Double.MAX_VALUE;
    private int noProgressTicks;
    private int lastDoorClick = -100; // the last tick he clicked a door open on his way

    public PlayerNav(Player p) { this.p = p; }

    private Zombie probe() {
        if (probe == null || probe.level() != p.level()) {
            probe = new Zombie(p.level()) { // (its walk typed by what hurts him on contact: HarmTyped)
                @Override protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(net.minecraft.world.level.Level lv) {
                    return new net.minecraft.world.entity.ai.navigation.GroundPathNavigation(this, lv) {
                        @Override protected net.minecraft.world.level.pathfinder.PathFinder createPathFinder(int n) { this.nodeEvaluator = new HarmTyped(); this.nodeEvaluator.setCanPassDoors(true); return new net.minecraft.world.level.pathfinder.PathFinder(this.nodeEvaluator, n); } }; } };
            var range = probe.getAttribute(Attributes.FOLLOW_RANGE);
            if (range != null) range.setBaseValue(100.0); // routes up to ~100 blocks
            probe.setPathfindingMalus(PathType.UNPASSABLE_RAIL, 0.0f);
            probe.setPathfindingMalus(PathType.POWDER_SNOW, -1.0f);
            probe.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, -1.0f); // a cell over powder snow: vanilla rates it walkable (malus 0), but he sinks into it in any boots but leather (live 21:52 12-09: walked onto a patch, sank and froze; stage 1987)

            probe.getNavigation().setCanFloat(true); // he swims across water like a player
            if (probe.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation gn) { gn.setCanOpenDoors(true); gn.setCanPassDoors(true); } // a player opens doors on his way (the zombie probe can't: closed doors read as walls)
            probe.setPathfindingMalus(PathType.DOOR_WOOD_CLOSED, 0.0f);
            probe.setPathfindingMalus(PathType.DOOR_OPEN, 0.0f);
        }
        boolean fragile = p instanceof com.claudemod.entity.ClaudeEntity c && com.claudemod.director.ClaudeLife.fragile(c); // one tick of anything takes him: a cell beside a hazard is his life, never a dear-but-fine way (rr-audit 18:14:02 12-20: the path's node beside a village fire at under 1 HP, a drift into it, dead)
        { com.claudemod.entity.ClaudeEntity ce = p instanceof com.claudemod.entity.ClaudeEntity c0 ? c0 : null; double burn = com.claudemod.entity.life.Weights.w("contact.burn_hp", 4); // (what hurts on contact, priced by his health now as ActionPath prices it: ContactHarm; were -1, -1 and a flat 8, and at 0.8 HP the 8 a cell beside a fire walked him past one, rr-audit death 2 12-20 18:14)
          probe.setPathfindingMalus(PathType.DAMAGE_OTHER, malus(com.claudemod.entity.life.ContactHarm.crossS(ce, 2), 2)); // a berry bush, a cactus, a wither rose walked through
          probe.setPathfindingMalus(PathType.DAMAGE_FIRE, malus(com.claudemod.entity.life.ContactHarm.crossS(ce, 2 + burn), 2 + burn)); // fire, magma, a lit campfire
          probe.setPathfindingMalus(PathType.DANGER_FIRE, fragile ? -1.0f : Math.max(8f, malus(com.claudemod.entity.life.ContactHarm.brushS(ce, 2 + burn), 0))); // beside fire or lava: never when one tick of it is his life (fragile, rr-audit 18:14:02), else 8 at the least (a route along a lava-sea shore beat a short way round, and a knock or a slip on it burned him)
          probe.setPathfindingMalus(PathType.DANGER_OTHER, fragile ? -1.0f : Math.max(8f, malus(com.claudemod.entity.life.ContactHarm.brushS(ce, 2), 0))); } // beside a bush or cactus: never when fragile, else vanilla's 8 at the least
        probe.setPathfindingMalus(PathType.DAMAGE_CAUTIOUS, fragile ? -1.0f : 8.0f); // pointed dripstone: dear, not forbidden (a stalactite hanging into the cave under his floor walled off his own branch mouth; a player walks past it) (set here, not only at the probe's birth: the live one is already made)
        probe.moveTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), 0);
        probe.setOnGround(true); // the pathfinder only plans from solid footing
        return probe;
    }

    @Nullable public Path createPath(BlockPos pos, int accuracy) { return keepsOffFarmland(byStraights(probe().getNavigation().createPath(pos, accuracy))); }
    @Nullable public Path createPath(Entity e, int accuracy) { return keepsOffFarmland(byStraights(probe().getNavigation().createPath(e, accuracy))); }
    private int diagSaid = -100;
    /** A plain route's diagonal his body won't take (Controls.diagonalDrop: a step up, or level with a side shut, beside an open drop) goes by the other side cell as two straight steps, as his planner walks it; with no floor to stand on there, no plain route: his planned way takes it. Rehearsal s1-e9256173-1 09:48:31-09:49:21: the route re-made with the step and refused at 83, 42, 39 for 50 s; stage 2778. */
    @Nullable private Path byStraights(@Nullable Path path) {
        if (path == null) return null;
        java.util.List<Node> ns = null; var l = p.level();
        for (int i = 1; i < path.getNodeCount(); i++) { Node a = path.getNode(i - 1), b = path.getNode(i);
            BlockPos edge = l.getFluidState(new BlockPos(a.x, a.y, a.z)).isEmpty() ? Controls.diagonalDrop(p, a.x, a.y, a.z, b.x, b.y, b.z) : null; /* (his body's guard holds on dry ground: in water he swims it) */
            if (edge != null) {
                BlockPos side = edge.getX() == b.x ? new BlockPos(a.x, a.y, b.z) : new BlockPos(b.x, a.y, a.z);
                boolean ok = l.getBlockState(side).getCollisionShape(l, side).isEmpty() && l.getBlockState(side.above()).getCollisionShape(l, side.above()).isEmpty() && (b.y == a.y || l.getBlockState(side.above(2)).getCollisionShape(l, side.above(2)).isEmpty()) /* (room to stand, and to jump the step from) */
                        && !l.getBlockState(side.below()).getCollisionShape(l, side.below()).isEmpty() && !Controls.lavaCell(p, side);
                if (p.tickCount - diagSaid > 100 || p.tickCount < diagSaid) { diagSaid = p.tickCount; com.claudemod.ClaudeMod.LOGGER.info("[Claude walk] the plain route's diagonal step{} from {} {} {} to {} {} {} runs beside the open drop at {}: {} (PlayerNav.createPath)", b.y > a.y ? " up" : "", a.x, a.y, a.z, b.x, b.y, b.z, edge.toShortString(), ok ? "by " + side.toShortString() + " instead, two straight steps" : "no floor to step by at " + side.toShortString() + ", no plain route: his planned way takes it"); }
                if (!ok) return null;
                if (ns == null) { ns = new java.util.ArrayList<>(); for (int k = 0; k < i; k++) ns.add(path.getNode(k)); }
                Node c = new Node(side.getX(), side.getY(), side.getZ()); c.type = PathType.WALKABLE; ns.add(c);
            }
            if (ns != null) ns.add(b);
        }
        return ns == null ? path : new Path(ns, path.getTarget(), path.canReach());
    }
    private int trampleSaid = -100; public static int trampleRefused; // (tests: plain routes refused for a trample)
    /** The height his feet stand at in that cell: a low block's own top (farmland, 15/16), else the top of what's under it. */
    private double stand(int x, int y, int z) {
        var l = p.level(); BlockPos c = new BlockPos(x, y, z); var s = l.getBlockState(c).getCollisionShape(l, c);
        if (!s.isEmpty()) return y + s.max(net.minecraft.core.Direction.Axis.Y);
        BlockPos u = c.below(); var su = l.getBlockState(u).getCollisionShape(l, u); return su.isEmpty() ? y : y - 1 + su.max(net.minecraft.core.Direction.Axis.Y);
    }
    /** A plain route whose step down lands on farmland tramples it (the game: a fall past half a block turns it to dirt, its crop popped) and is no route: the walker's planned way goes round, or prices the trample where there's no other (stage 2260: down off a ledge into their wheat). */
    /** Seconds as the plain route's malus (blocks at a sprint), -1 (never) when the HP alone would kill him; 400 at most, a dear cell, never a search's end. */
    private float malus(double s, double hp) { return hp > 0 && hp >= p.getHealth() ? -1f : (float) Math.min(400, s * com.claudemod.entity.life.Weights.w("path.dig_per_s", 5.6)); }
    /** Vanilla's walk types, and a cell they call plain ground that hurts on contact by his own reads (a damaging kind's class under a mod's name, his record): DAMAGE_OTHER, priced by his health as the game's own are (ContactHarm). */
    private int refusedSaid = -1000;
    /** How high the block in this cell stands at its middle, by its real shape; -infinity nothing there. */
    private static double mid(net.minecraft.world.level.BlockGetter lv, BlockPos q) { return lv.getBlockState(q).getCollisionShape(lv, q).max(net.minecraft.core.Direction.Axis.Y, 0.5, 0.5); }
    /** A thin plate on a cell's edge (a trapdoor hanging open, a mod's panel) across the straight step from one node to the next, his body's width to it: vanilla reads such a cell as open and never looks at the edge between two (rr-audit 18:37:33-54 12-21: the diagonal past a ladder's foot into the plate beside it, 20 s; stage 2858). shortcut: level steps only. */
    private static boolean plateAcross(net.minecraft.world.level.BlockGetter lv, Node a, Node b) {
        if (a.y != b.y) return false;
        for (int x = Math.min(a.x, b.x); x <= Math.max(a.x, b.x); x++) for (int z = Math.min(a.z, b.z); z <= Math.max(a.z, b.z); z++) for (int y = a.y; y <= a.y + 1; y++) {
            BlockPos q = new BlockPos(x, y, z); var s = lv.getBlockState(q); var sh = s.getCollisionShape(lv, q);
            if (sh.isEmpty() || mid(lv, q) >= 0 || s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock || s.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock) continue; // (doors and gates he opens; a block in the middle is the cell's own type)
            for (var bb : sh.move(x, y, z).toAabbs()) { if (bb.maxY - a.y <= 0.6) continue;
                for (double k = 0; k <= 1.001; k += 0.125) { double cx = a.x + 0.5 + (b.x - a.x) * k, cz = a.z + 0.5 + (b.z - a.z) * k; if (bb.intersects(cx - 0.29, a.y + 0.1, cz - 0.29, cx + 0.29, a.y + 1.8, cz + 0.29)) return true; } } }
        return false;
    }
    private final class HarmTyped extends net.minecraft.world.level.pathfinder.WalkNodeEvaluator {
        /** The steps his body refused lately left out (Controls.refusedStepWhy, 30 s), as ActionPath leaves them: the plain route heard no refusal and handed the pickup the same step off the lip over a fire 8 times, 17 s, and pile B was lost with the boots 1 off him (rehearsal s1-c976322f 00:43:38-55, stage 2799). */
        @Override public int getNeighbors(net.minecraft.world.level.pathfinder.Node[] out, net.minecraft.world.level.pathfinder.Node node) {
            int n = 0; for (int i = 0, all = super.getNeighbors(out, node); i < all; i++) if (!plateAcross(currentContext.level(), node, out[i])) out[n++] = out[i];
            var from = Controls.refusedFrom(p, 20 * 30); if (from == null || !from.contains(BlockPos.asLong(node.x, node.y, node.z))) return n;
            BlockPos a = new BlockPos(node.x, node.y, node.z); int k = 0;
            for (int i = 0; i < n; i++) { var b = out[i]; String no = Controls.refusedStepWhy(p, a, new BlockPos(b.x, b.y, b.z), 20 * 30); if (no == null) { out[k++] = b; continue; }
                if (p.tickCount - refusedSaid > 100) { refusedSaid = p.tickCount; com.claudemod.ClaudeMod.LOGGER.info("[Claude walk] the plain route leaves out the step {} -> {}, {}, {}: his body refused it ({}) (PlayerNav.createPath)", a.toShortString(), b.x, b.y, b.z, no); } }
            return k;
        }
        @Override public PathType getPathType(net.minecraft.world.level.pathfinder.PathfindingContext c, int x, int y, int z) {
            PathType t = super.getPathType(c, x, y, z);
            if (t == PathType.DAMAGE_FIRE && mid(c.level(), new BlockPos(x, y, z)) > 0.6) return PathType.BLOCKED; // a solid block that burns (magma) is a wall: the game types it as burning before it asks whether it's solid (two minutes at one in his tunnel, stage 3055)
            if (t != PathType.OPEN && t != PathType.WALKABLE && t != PathType.TRAPDOOR) return t;
            var lv = c.level(); BlockPos q = new BlockPos(x, y, z);
            if (!lv.getBlockState(q).is(net.minecraft.tags.BlockTags.CLIMBABLE) && mid(lv, q) > 0.6) return PathType.BLOCKED; // a block in the cell's middle higher than he steps (a trapdoor shut in its top half, a table): a floor for the cell over it, no cell to walk in, whatever its type says (45 s of shuffle at a chest under a shut trapdoor, rr-audit 18:35-18:36 12-21, stage 2853)
            if (t == PathType.TRAPDOOR) return t;
            if (t == PathType.WALKABLE && mid(lv, q) < 0 && mid(lv, q.below()) < 0 && lv.getFluidState(q.below()).isEmpty()) return PathType.OPEN; /* nothing under its middle to stand on (a trapdoor hanging open is a plate on its edge) */
            com.claudemod.entity.ClaudeEntity ce = p instanceof com.claudemod.entity.ClaudeEntity c0 ? c0 : null;
            if (com.claudemod.entity.life.ContactHarm.in(ce, lv, q, lv.getBlockState(q)) > 0 || t == PathType.WALKABLE && com.claudemod.entity.life.ContactHarm.on(ce, lv, q.below(), lv.getBlockState(q.below())) > 0) return PathType.DAMAGE_OTHER;
            return t;
        }
    }
    @Nullable private Path keepsOffFarmland(@Nullable Path path) {
        if (path == null || path.getNodeCount() <= 2) return path; // (one step: the made way's own leg, its landing already priced by the planner; refused, it re-planned the same leg three times a second)
        for (int i = 1; i < path.getNodeCount(); i++) { var a = path.getNode(i - 1); var b = path.getNode(i);
            if (stand(a.x, a.y, a.z) - stand(b.x, b.y, b.z) > 0.5 && (p.level().getBlockState(new BlockPos(b.x, b.y - 1, b.z)).getBlock() instanceof net.minecraft.world.level.block.FarmBlock || p.level().getBlockState(new BlockPos(b.x, b.y, b.z)).getBlock() instanceof net.minecraft.world.level.block.FarmBlock) && p.level().getFluidState(new BlockPos(b.x, b.y, b.z)).isEmpty()) { trampleRefused++; // (the real drop: grass onto farmland in the same field is 1/16, no trample; the game tramples past half a block. Day to Day's review: every plain route into a field was refused)
                if (p.tickCount - trampleSaid > 100) { trampleSaid = p.tickCount; com.claudemod.ClaudeMod.LOGGER.info("[Claude walk] the plain route steps down onto farmland at {} {} {} (the fall tramples it): left to the planned way (PlayerNav.createPath)", b.x, b.y - 1, b.z); }
                return null; } }
        return path;
    }

    public boolean moveTo(double x, double y, double z, double speed) { return moveTo(createPath(BlockPos.containing(x, y, z), 1), speed); }
    public boolean moveTo(Entity e, double speed) { return moveTo(createPath(e, 1), speed); }

    /** His box can walk the flat line from where he stands to that node's middle (a node skipped is one he walks past, not the step round a trunk's corner; stage 2761). */
    private boolean flatClear(Vec3 pos, Node to) { double fx = to.x + 0.5 - pos.x, fz = to.z + 0.5 - pos.z, fl = Math.sqrt(fx * fx + fz * fz); for (double s = 0.2; fl > 1e-3 && s < fl + 0.1; s += 0.2) if (!p.level().noCollision(p, p.getBoundingBox().move(fx / fl * Math.min(s, fl), 0.01, fz / fl * Math.min(s, fl)))) return false; return true; }
    public boolean moveTo(@Nullable Path path, double speed) {
        if (path != null && p instanceof com.claudemod.entity.ClaudeEntity ce && p.onGround() && (ce.pillarBlocks.contains(p.blockPosition().below()) || com.claudemod.entity.life.TempLedger.towerBlock(ce, p.blockPosition().below())) && this.path == null) { var fr = StackWalker.getInstance().walk(st -> st.skip(1).filter(f0 -> !f0.getClassName().endsWith("PlayerNav")).limit(2).map(f0 -> f0.getMethodName() + ":" + f0.getLineNumber()).toList()); com.claudemod.ClaudeMod.LOGGER.info("[Claude tower] a walk to {} set from his tower top at {} by {} (PlayerNav.moveTo)", path.getTarget().toShortString(), p.blockPosition().below().toShortString(), fr); } // (logging only: the hunt's tower left for a herd 22 off not after him, his walk set with no line saying by what, stage 2723)
        this.path = path;
        this.speed = speed;
        nodeIndex = -1;
        if (path != null) { // a fresh path starts at the cell he's leaving: nodes he's already level with or past go, never a turn back to touch them (the 300-degree spins on his stairs, the user)
            Vec3 pos = p.position();
            while (path.getNextNodeIndex() + 1 < path.getNodeCount()) {
                Node n = path.getNextNode(), after = path.getNode(path.getNextNodeIndex() + 1);
                double dx = n.x + 0.5 - pos.x, dz = n.z + 0.5 - pos.z;
                boolean behind = dx * dx + dz * dz < 1.0 && Math.abs(n.y - Math.floor(pos.y + 0.01)) <= 1 && (-dx) * (after.x - n.x) + (-dz) * (after.z - n.z) >= 0 && (after.y > Math.floor(pos.y + 0.01) || flatClear(pos, after)); // (only one he can walk on past: the step up beside a crimson stem read as behind him 0.05 off its line, the next node across the trunk's corner, a spin 3 min; rehearsal s1-6dac 22:38, stage 2761)
                if (!behind) break;
                path.advance();
            }
        }
        return path != null;
    }

    public void stop() { path = null; }
    public boolean isDone() { return path == null || path.isDone(); }
    @Nullable public Path getPath() { return path; }
    public void setCanFloat(boolean canFloat) {}

    double speed() { return speed; }
    boolean wantsJump() { return jump; }
    /** Height of the node he's walking toward, or null when not on a route. */
    @Nullable Double targetY() { return path == null || path.isDone() ? null : (double) path.getNextNode().y; }

    /** Why this tick's steer went where it did, and the path's nodes round the next one (the loop line reads them: a corner shuffle in his mine, live 02:40 11-08, would not repro, stage 987). */
    public String steerWhy = "";
    /** How far this tick's steer goes, when it ends short of the node (back to his cell's middle). */
    double steerEnd = Double.MAX_VALUE;
    public String around() {
        if (path == null) return "no path";
        StringBuilder sb = new StringBuilder(); int i0 = path.getNextNodeIndex();
        for (int i = Math.max(0, i0 - 3); i < Math.min(path.getNodeCount(), i0 + 4); i++) { Node m = path.getNode(i); sb.append(i == i0 ? "[" : "").append(m.x).append(",").append(m.y).append(",").append(m.z).append(i == i0 ? "]" : "").append(" "); }
        return sb.append("(").append(i0).append(" of ").append(path.getNodeCount()).append(")").toString();
    }
    /** This tick: the horizontal direction to walk along the route (null when not walking), and whether to jump. */
    /** The node before the next one, a flat step from his cell with a clear line to it: made the next again. */
    private boolean backToSkipped(Vec3 pos, BlockPos here) {
        Node pn = path.getNode(path.getNextNodeIndex() - 1);
        if (pn.y != here.getY() || pn.x == here.getX() && pn.z == here.getZ() || Math.abs(pn.x - here.getX()) + Math.abs(pn.z - here.getZ()) > 1) return false;
        double fx = pn.x + 0.5 - pos.x, fz = pn.z + 0.5 - pos.z, fl = Math.sqrt(fx * fx + fz * fz); if (fl < 1e-3) return false;
        for (double s0 = 0.2; s0 < fl + 0.1; s0 += 0.2) if (!p.level().noCollision(p, p.getBoundingBox().move(fx / fl * Math.min(s0, fl), 0.01, fz / fl * Math.min(s0, fl)))) return false;
        path.setNextNodeIndex(path.getNextNodeIndex() - 1); return true;
    }
    @Nullable Vec3 steer() {
        jump = false; steerWhy = ""; steerEnd = Double.MAX_VALUE;
        if (isDone()) { path = null; return null; }
        Vec3 pos = p.position();
        // reached the next node? (close enough sideways, about the same height) then on to the one after
        while (!path.isDone()) {
            Node n = path.getNextNode();
            double dx = n.x + 0.5 - pos.x, dz = n.z + 0.5 - pos.z;
            double r0 = p.isSprinting() ? 0.5 : 0.35; // (at a sprint he covers 0.28 a tick) // (at a sprint he covers 0.28 a tick: a 0.35 window was overshot and he turned back for it)
            boolean there = dx * dx + dz * dz < r0 * r0 && Math.abs(n.y - pos.y) < (p.onGround() ? 1.2 : 2.3) && /* (in the air over it: a hop's top is 1.25 over the ground it left, 2.25 over a node a step down; not "there", he steered back for it in the air, stage 1880) */ !(p.onGround() && pos.y - n.y > 0.6); // (standing a block over it, on the lip of the block beside: not there till he has stepped down. Live 12-04 18:26 the_nether -69, 56, 3: "there" 0.26 short of a pole top one down, his box still on his own block beside it, the dig of that block refused under him; stage 1859)
            // or already past it toward the one after (cutting a corner like a person)
            boolean passed = false;
            if (!there && path.getNextNodeIndex() + 1 < path.getNodeCount()) {
                Node after = path.getNode(path.getNextNodeIndex() + 1);
                passed = Math.abs(after.y - n.y) <= 1 && Math.abs(n.y - Math.floor(pos.y + 0.01)) <= (p.onGround() ? 1 : 2) // (a hillside: the node one up or down from the next; flat-only made him turn back to touch each one, the 280-degree spins)
                        && pos.distanceToSqr(after.x + 0.5, pos.y, after.z + 0.5) < pos.distanceToSqr(n.x + 0.5, pos.y, n.z + 0.5)
                        && dx * dx + dz * dz < 1.0
                        && !dropOnLine(pos, after) // (never across the corner of a pit's mouth: the node is walked to first)
                        && (after.y > Math.floor(pos.y + 0.01) || flatClear(pos, after)); // (nor across a block's corner the node took him round: stage 2761)
            }
            if (there || passed) path.advance(); else break;
        }
        if (path.isDone()) { path = null; return null; }

        Node n = path.getNextNode();
        // Walk like a person, not along the grid: head for the farthest node ahead he can walk to in a straight
        // line (flat, clear, solid ground the whole way). Nodes he cuts past count as reached.
        int far = path.getNextNodeIndex();
        for (int i = path.getNextNodeIndex() + 1; i < Math.min(path.getNodeCount(), path.getNextNodeIndex() + 10); i++) {
            Node m = path.getNode(i);
            if (m.y != n.y || n.y != Math.floor(pos.y + 0.01) || !straightWalk(pos, m)) break;
            far = i;
        }
        if (far > path.getNextNodeIndex()) {
            Node m = path.getNode(far);
            Vec3 toFar = new Vec3(m.x + 0.5 - pos.x, 0, m.z + 0.5 - pos.z);
            if (toFar.lengthSqr() < 0.6 * 0.6) path.setNextNodeIndex(far); // already there: skip the corners
            n = m;
        }
        double ax = 0.5, az = 0.5; // where in the node's cell he heads for: its middle, or the middle of what a door's panel leaves open
        { BlockPos nc = new BlockPos(n.x, n.y, n.z); var ns = p.level().getBlockState(nc);
          if (ns.getBlock() instanceof net.minecraft.world.level.block.DoorBlock || ns.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock) {
              var sh = ns.getCollisionShape(p.level(), nc);
              if (!sh.isEmpty()) { var b = sh.bounds(); // (an open door's panel down one side: the gap is 13/16 wide and he's 0.6, so the cell's middle left him 1/80 of a block; a hair off it he walked into the panel's end and hopped on the step for 8 s, the house's bed given up, stages 84/85)
                  if (b.maxX - b.minX < 0.5) ax = b.minX < 0.01 ? (b.maxX + 1) / 2 : b.minX / 2;
                  if (b.maxZ - b.minZ < 0.5) az = b.minZ < 0.01 ? (b.maxZ + 1) / 2 : b.minZ / 2; } } }
        { // a flat step whose straight line catches a block's corner (his box off the cell's middle, over the next row): back to the middle of his cell first, like a player stepping round (16:20 11-07: pressed into a birch trunk's corner 65 s, stage 1010)
            double ex = n.x + ax - pos.x, ez = n.z + az - pos.z, el = Math.sqrt(ex * ex + ez * ez);
            BlockPos here = BlockPos.containing(pos.x, pos.y + 0.01, pos.z); double cx = here.getX() + 0.5 - pos.x, cz = here.getZ() + 0.5 - pos.z;
            if (el > 0.5 && n.y == here.getY() && !p.level().noCollision(p, p.getBoundingBox().move(ex / el * 0.4, 0.01, ez / el * 0.4))) {
                Node n0 = path.getNextNode(); double fx = n0.x + 0.5 - pos.x, fz = n0.z + 0.5 - pos.z, fl = Math.sqrt(fx * fx + fz * fz);
                boolean clear0 = n0 != n && n0.y == here.getY() && fl > 1e-3; for (double s = 0.2; clear0 && s < fl + 0.1; s += 0.2) clear0 = p.level().noCollision(p, p.getBoundingBox().move(fx / fl * Math.min(s, fl), 0.01, fz / fl * Math.min(s, fl))); // (the whole line to it: a corner past the first step is the one stage 1010 pressed into)
                if (clear0) { n = n0; ax = 0.5; az = 0.5; } // the far node's line clips a block (a leaf at head height over the diagonal): the next node on the grid first, never back to the cell's middle and out at the diagonal again, a 50 s spin (D2D review 87, live 20:08 11-07; stage 1016)
                else if (path.getNextNodeIndex() > 0 && backToSkipped(pos, here)) { n = path.getNextNode(); ax = 0.5; az = 0.5; steerWhy = "back to the node he'd passed, " + n.x + "," + n.y + "," + n.z + ": the line past it clips a block"; } // (marked passed while he was knocked about, then pushed back to his cell's far corner: the bend's own node first; live 06:14 11-09, review 110, 18 s at a tunnel bend; stage 1240)
                else if (cx * cx + cz * cz > 0.1 * 0.1 && p.level().noCollision(p, p.getBoundingBox().move(cx, 0.01, cz))) { steerWhy = "back to his cell's middle: the line to " + n.x + "," + n.y + "," + n.z + " clips a block"; steerEnd = Math.sqrt(cx * cx + cz * cz); return new Vec3(cx, 0, cz).normalize(); }
                else steerWhy = "on at " + n.x + "," + n.y + "," + n.z + " though its line clips a block (at his cell's middle, the next node not clear either)";
            }
        }
        { int fy = (int) Math.floor(pos.y + 0.01); // a step up ahead and no room to jump where he stands (a block 2 over his floor): to a cell beside the step with room over it, and up from there, as a player does (live 12:23 11-09: 18 s of hops to +0.2 under one, stage 1264)
          if (p.onGround() && n.y == fy + 1 && !p.level().noCollision(p, p.getBoundingBox().move(0, 1.02, 0))) {
              BlockPos off = null; double od = Double.MAX_VALUE;
              for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                  BlockPos c = new BlockPos(n.x, fy, n.z).relative(dir);
                  if (p.level().getBlockState(c.below()).getCollisionShape(p.level(), c.below()).isEmpty()) continue; // ground to take off from
                  var box = p.getBoundingBox().move(c.getX() + 0.5 - pos.x, c.getY() - pos.y, c.getZ() + 0.5 - pos.z);
                  if (!p.level().noCollision(p, box) || !p.level().noCollision(p, box.move(0, 1.02, 0))) continue; // room to stand and to jump
                  double cd = c.distToCenterSqr(pos.x, c.getY() + 0.5, pos.z); if (cd < od) { od = cd; off = c; }
              }
              if (off != null && od <= 2.5 * 2.5) { double tx = off.getX() + 0.5 - pos.x, tz = off.getZ() + 0.5 - pos.z, tl = Math.sqrt(tx * tx + tz * tz);
                  steerWhy = "to " + off.getX() + "," + off.getY() + "," + off.getZ() + " to take off: no room to jump up to " + n.x + "," + n.y + "," + n.z + " where he stands";
                  return tl < 1e-3 ? Vec3.ZERO : new Vec3(tx / tl, 0, tz / tl); }
          } }
        double dx = n.x + ax - pos.x, dz = n.z + az - pos.z;
        double d = Math.sqrt(dx * dx + dz * dz);
        // stuck check
        if (path.getNextNodeIndex() != nodeIndex) { nodeIndex = path.getNextNodeIndex(); bestToNode = d; noProgressTicks = 0; }
        else if (d < bestToNode - 0.05) { bestToNode = d; noProgressTicks = 0; }
        else if (++noProgressTicks > 60) { path = null; return null; }
        // a wooden door or fence gate in his way: right-click it, like a player, and walk on
        if (p instanceof net.minecraft.server.level.ServerPlayer sp && p.tickCount - lastDoorClick > 10) {
            BlockPos nb = new BlockPos(n.x, n.y, n.z), aheadB = BlockPos.containing(pos.x + dx / Math.max(d, 1e-3) * 0.8, pos.y, pos.z + dz / Math.max(d, 1e-3) * 0.8);
            for (BlockPos q : new BlockPos[] {aheadB, aheadB.above(), nb, nb.above()}) {
                var st = p.level().getBlockState(q);
                if (!clickToPass(st, p.level(), q, Math.abs(dx) >= Math.abs(dz) ? net.minecraft.core.Direction.Axis.X : net.minecraft.core.Direction.Axis.Z) || q.distToCenterSqr(p.getEyePosition()) > 4.5 * 4.5) continue;
                lastDoorClick = p.tickCount;
                Vec3 hit = Vec3.atCenterOf(q);
                if (!(sp instanceof com.claudemod.entity.ClaudeEntity ce) || ce.mayWork(q)) sp.gameMode.useItemOn(sp, sp.serverLevel(), net.minecraft.world.item.ItemStack.EMPTY, net.minecraft.world.InteractionHand.MAIN_HAND, // (a click the game turns away, as a player's)
                        new net.minecraft.world.phys.BlockHitResult(hit, net.minecraft.core.Direction.getNearest(pos.x - hit.x, 0, pos.z - hit.z), q, false));
                sp.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                com.claudemod.ClaudeMod.LOGGER.info("[Claude move] clicked the {} at {} on his path: now {} (PlayerNav)", st.getBlock().getName().getString(), q.toShortString(), p.level().getBlockState(q).hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN) && p.level().getBlockState(q).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN) ? "open" : "shut");
                break;
            }
        }
        // a step up ahead (or walking into a wall on the way to it): jump, the way a player taps space
        if (p.onGround() && (n.y > pos.y + 0.5 || (p.horizontalCollision && n.y >= Math.floor(pos.y)))) jump = true;
        if (d < 1e-3) return Vec3.ZERO;
        if (!steerWhy.startsWith("on at")) steerWhy = "to " + n.x + "," + n.y + "," + n.z + (far > path.getNextNodeIndex() ? " (cut ahead from the next node)" : "");
        return new Vec3(dx / d, 0, dz / d);
    }

    /** A drop of 2+ under the straight line from here to that node (the corner of a hole's mouth). */
    private boolean dropOnLine(Vec3 from, Node to) {
        var level = p.level(); int fy = (int) Math.floor(from.y + 0.01);
        double dx = to.x + 0.5 - from.x, dz = to.z + 0.5 - from.z, len = Math.sqrt(dx * dx + dz * dz);
        for (double s = 0.25; s < len; s += 0.25) {
            for (int k = -1; k <= 1; k++) { // lava on the line at his feet or under them, his shoulders too: the corner cut goes through it, not round (a cut across a shore cell)
                double sx = -dz / len * 0.3 * k, sz = dx / len * 0.3 * k;
                BlockPos f = BlockPos.containing(from.x + dx * s / len + sx, fy, from.z + dz * s / len + sz);
                if (level.getFluidState(f).is(net.minecraft.tags.FluidTags.LAVA) || level.getFluidState(f.below()).is(net.minecraft.tags.FluidTags.LAVA) && level.getBlockState(f.below()).getCollisionShape(level, f.below()).isEmpty()) return true;
            }
            BlockPos q = BlockPos.containing(from.x + dx * s / len, fy - 1, from.z + dz * s / len);
            if (level.getBlockState(q).getCollisionShape(level, q).isEmpty() && level.getBlockState(q.below()).getCollisionShape(level, q.below()).isEmpty() && level.getFluidState(q).isEmpty()) return true;
        }
        return false;
    }
    /**
     * Can he walk straight from here to that node's center? Checks along the line (and his shoulders either
     * side): room for his body at the same level, and solid ground under every step (no hidden drops).
     */
    private boolean straightWalk(Vec3 from, Node to) {
        var level = p.level();
        Vec3 target = new Vec3(to.x + 0.5, to.y, to.z + 0.5);
        Vec3 line = target.subtract(from.x, target.y, from.z).multiply(1, 0, 1);
        double len = line.length();
        if (len < 1e-3) return true;
        Vec3 dir = line.scale(1 / len);
        Vec3 side = new Vec3(-dir.z, 0, dir.x).scale(0.3); // half his width
        for (double s = 0.5; s <= len; s += 0.5) {
            for (int k = -1; k <= 1; k++) {
                double x = from.x + dir.x * s + side.x * k, z = from.z + dir.z * s + side.z * k;
                BlockPos feet = BlockPos.containing(x, to.y, z);
                if (!level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()) return false;
                if (!level.getBlockState(feet.above()).getCollisionShape(level, feet.above()).isEmpty()) return false;
                BlockPos ground = feet.below();
                if (!level.getBlockState(ground).isFaceSturdy(level, ground, net.minecraft.core.Direction.UP)) return false;
                if (!level.getFluidState(feet).isEmpty()) return false; // water/lava: follow the route instead
            }
        }
        return true;
    }

    /** A wooden door or fence gate to click before walking on along {@code along}: a gate when shut; a door when its panel lies across that way, open or shut (one hung sideways stands open across its doorway: his own house door, live 10:01-13:26 12-10, stage 1178; "closed means in the way" had him and this follower click it shut and open in turn). Iron doors never: no hand opens them. */
    public static boolean clickToPass(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.BlockGetter level, BlockPos q, net.minecraft.core.Direction.Axis along) {
        if (s.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock) return !s.getValue(net.minecraft.world.level.block.FenceGateBlock.OPEN);
        if (!(s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock) || s.is(net.minecraft.world.level.block.Blocks.IRON_DOOR)) return false;
        var b = s.getCollisionShape(level, q).bounds(); return (along == net.minecraft.core.Direction.Axis.X ? b.getXsize() : b.getZsize()) < 0.5;
    }
}
