package com.claudemod.entity.nav;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Boats as a player knows them: where one sits, how fast it goes there, the keys that steer it, and the one his wood makes. */
public final class Boats {
    private Boats() {}

    /** A boat can sit with its rider here: the water's top at these feet (open over it), or ice under them. */
    public static boolean sits(Level lv, BlockPos feet) {
        if (!open(lv, feet.above())) return false;
        if (lv.getFluidState(feet).is(FluidTags.WATER)) return lv.getFluidState(feet.above()).isEmpty() && open(lv, feet);
        return lv.getBlockState(feet.below()).is(BlockTags.ICE) && open(lv, feet) && lv.getFluidState(feet).isEmpty();
    }
    private static boolean open(Level lv, BlockPos p) { return lv.getBlockState(p).getCollisionShape(lv, p).isEmpty(); }

    /** Flat out, blocks a second (vanilla's boat: 0.04 a tick of push against its friction): 8 on water, 40 on ice, 72.7 on blue ice. */
    public static double bps(Level lv, BlockPos feet) {
        if (lv.getFluidState(feet).is(FluidTags.WATER)) return com.claudemod.entity.life.Weights.w("boat.water_bps", 8.0);
        return lv.getBlockState(feet.below()).is(Blocks.BLUE_ICE) ? 72.7 : com.claudemod.entity.life.Weights.w("boat.ice_bps", 40.0);
    }

    /** One tick of a rider's keys toward (tx, tz): turn with left/right (the turn's own coast counted, so it settles on the line, not past it), forward once it points near enough. */
    public static void steer(Boat b, double tx, double tz) {
        float want = (float) (Math.atan2(tz - b.getZ(), tx - b.getX()) * 180 / Math.PI) - 90f;
        float err = Mth.wrapDegrees(want - b.getYRot()), rate = Mth.wrapDegrees(b.getYRot() - b.yRotO);
        double f = b.level().getBlockState(b.blockPosition().below()).is(BlockTags.ICE) || b.level().getBlockState(b.blockPosition()).is(BlockTags.ICE) ? 0.98 : 0.9; // (the turn decays as the boat slides: x0.9 a tick on water, x0.98 on ice)
        double ahead = err - rate * f / (1 - f);
        b.setInput(ahead < -2, ahead > 2, Math.abs(err) < 45, false);
    }

    /** A crossing's cells (one level, launch first) as the points a boat is steered to in straight lines: from each, the farthest cell on (48 at most) with the boat's whole width, 0.7 each side of the line, on water or ice the way there. */
    public static java.util.List<BlockPos> straight(Level lv, java.util.List<BlockPos> run) {
        java.util.List<BlockPos> out = new java.util.ArrayList<>(); int a = 0;
        while (a < run.size() - 1) { int b = Math.min(run.size() - 1, a + 48); while (b > a + 1 && !clear(lv, run.get(a), run.get(b))) b--; out.add(run.get(b)); a = b; }
        if (out.isEmpty()) out.add(run.get(run.size() - 1));
        return out;
    }
    static boolean clear(Level lv, BlockPos a, BlockPos b) {
        double ax = a.getX() + 0.5, az = a.getZ() + 0.5, dx = b.getX() + 0.5 - ax, dz = b.getZ() + 0.5 - az, len = Math.hypot(dx, dz); if (len < 1e-3) return true;
        double px = -dz / len * 0.7, pz = dx / len * 0.7;
        for (double s = 0; s <= len; s += 0.3) { double x = ax + dx * s / len, z = az + dz * s / len; for (int k = -1; k <= 1; k++) if (!sits(lv, BlockPos.containing(x + px * k, a.getY(), z + pz * k))) return false; }
        return true;
    }

    public static boolean has(com.claudemod.entity.ClaudeEntity g) { return g.inventory.count(s -> s.getItem() instanceof BoatItem) > 0; }

    /** The boat his wood makes (5 planks of one kind; a log is 4), the wood he has most of; null when no kind comes to 5. Crimson and warped make none. */
    public static Item makes(com.claudemod.entity.ClaudeEntity g) {
        java.util.Map<String, Integer> planks = new java.util.HashMap<>();
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) {
            var s = g.inventory.items.getItem(i); if (s.isEmpty()) continue;
            String path = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath(), wood = null; int per = 0;
            if (s.is(ItemTags.PLANKS)) { wood = path.replace("_planks", ""); per = 1; }
            else if (s.is(ItemTags.LOGS)) { wood = path.replace("stripped_", "").replaceAll("_(log|wood|stem|hyphae|block)$", ""); per = 4; }
            if (wood != null) planks.merge(wood, s.getCount() * per, Integer::sum);
        }
        Item best = null; int most = 4;
        for (var e : planks.entrySet()) {
            if (e.getValue() <= most) continue;
            Item b = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(e.getKey().equals("bamboo") ? "bamboo_raft" : e.getKey() + "_boat"));
            if (b instanceof BoatItem) { best = b; most = e.getValue(); }
        }
        return best;
    }

    /** Wood for a table too when there's none in his pack (4 planks of any kind more). */
    public static boolean tableToo(com.claudemod.entity.ClaudeEntity g) {
        if (g.inventory.count(s -> s.is(Items.CRAFTING_TABLE)) > 0) return true;
        int all = g.inventory.count(s -> s.is(ItemTags.PLANKS)) + 4 * g.inventory.count(s -> s.is(ItemTags.LOGS));
        return all >= 9;
    }
}
