package com.claudemod.director;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.life.Task;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * "build me a 5x5 wheat farm right here": a field their size where they are, the player's way (request bench 55 by chat 12-13: the
 * house designer read it as a 7 by 7 house; his own farm is 9 by 9 plots by his home): the cells in front of them, a water block
 * in the middle (one wets 4 out each way, so up to 9 by 9), the rest tilled and planted with the crop they named (wheat unless).
 */
final class FieldBuild {
    private FieldBuild() {}
    static final Pattern FIELD = Pattern.compile("\\b(farm|field|plot|garden|crop patch|patch)\\b");
    static final Pattern SIZE = Pattern.compile("\\b(\\d+)\\s*(?:by|x)\\s*(\\d+)\\b");
    private static final Map<UUID, Object[]> SITE = new HashMap<>(); // {corner, along, across, w, d, seed}

    static String step(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        if (!(g.level() instanceof ServerLevel level)) return null;
        String w0 = st.target() == null ? "" : st.target().toLowerCase(Locale.ROOT).replace('_', ' ');
        Object[] s = SITE.get(g.getUUID());
        if (!w0.startsWith("@")) {
            if (!FIELD.matcher(w0).find() || Enclose.BUILDING.matcher(w0).find() || w0.matches("(?s).*\\b(wall|fence|pen|ring)\\b.*")) return null;
            Matcher m = SIZE.matcher(w0); if (!m.find()) return null;
            int w = Integer.parseInt(m.group(1)), d = Integer.parseInt(m.group(2));
            if (w < 1 || d < 1 || w > 9 || d > 9) return Hands.refuse("design_build", "design_build " + st.target(), "a field I lay with one water block in its middle goes up to 9 by 9 (water wets 4 out each way), not " + w + " by " + d);
            Item seed = w0.contains("carrot") ? Items.CARROT : w0.contains("potato") ? Items.POTATO : w0.contains("beet") ? Items.BEETROOT_SEEDS : Items.WHEAT_SEEDS;
            ServerPlayer who = player != null && !"near_you".equals(st.where()) ? player : null;
            Direction along = who != null ? who.getDirection() : g.getDirection(), across = along.getClockWise();
            BlockPos feet = (who != null ? who.blockPosition() : g.blockPosition()), corner = feet.relative(along, 1).relative(across, -(w - 1) / 2).below();
            s = new Object[] {corner.immutable(), along, across, w, d, seed}; SITE.put(g.getUUID(), s);
            ClaudeMod.LOGGER.info("[Claude field] \"{}\": a {} by {} field of {} from {} along {}, its water in the middle (FieldBuild)", st.target(), w, d, net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(seed).getPath(), corner.toShortString(), along.getName());
        }
        if (s == null) return null;
        BlockPos corner = (BlockPos) s[0]; Direction along = (Direction) s[1], across = (Direction) s[2]; int w = (int) s[3], d = (int) s[4]; Item seed = (Item) s[5];
        boolean water = w >= 3 && d >= 3; BlockPos mid = corner.relative(across, (w - 1) / 2).relative(along, (d - 1) / 2);
        Runnable again = () -> g.skillQueue.addFirst(new Skills.Step(st.skill(), "@field", st.count(), st.where()));
        List<BlockPos> cells = new ArrayList<>(); for (int a = 0; a < w; a++) for (int b = 0; b < d; b++) { BlockPos q = corner.relative(across, a).relative(along, b); if (!(water && q.equals(mid))) cells.add(q.immutable()); }
        if (water && !level.getFluidState(mid).is(net.minecraft.tags.FluidTags.WATER) && !level.getBlockState(mid).isAir()) { g.tasks.add(new Task.Break(mid)); again.run(); return "the field's water hole dug at " + mid.toShortString(); } // the middle dug first
        int till = 0, plant = 0, bad = 0;
        for (BlockPos q : cells) { var bs = level.getBlockState(q);
            if (bs.is(Blocks.FARMLAND)) continue;
            if ((bs.is(Blocks.GRASS_BLOCK) || bs.is(BlockTags.DIRT)) && level.getBlockState(q.above()).canBeReplaced()) { if (!level.getBlockState(q.above()).isAir()) g.tasks.add(new Task.Break(q.above())); g.tasks.add(new Task.Till(q)); till++; } else bad++; }
        if (till > 0) { again.run(); return "tilling the field: " + till + " cell(s)" + (bad > 0 ? " (" + bad + " not tillable)" : ""); }
        if (water && !level.getFluidState(mid).is(net.minecraft.tags.FluidTags.WATER)) { // then its water, into a hole ringed by farmland (his bucket reflex leaves a field's water be; poured before the tilling it was scooped back)
            if (g.inventory.count(x -> x.is(Items.WATER_BUCKET)) == 0) return "failed: the field wants a water block in its middle and I've no water bucket (a bucket, and I'll fill it)";
            BlockPos stand = mid.above().relative(along.getOpposite(), (d - 1) / 2 + 1);
            if (g.blockPosition().distSqr(mid.above()) > 3 * 3) { g.tasks.add(new Task.GoTo(stand, 0.8)); again.run(); return "to the field to pour its water"; }
            if (!g.hold(x -> x.is(Items.WATER_BUCKET))) return "failed: can't get the water bucket in hand";
            g.getLookControl().faceNow(Vec3.atCenterOf(mid).add(0, -0.45, 0)); g.useHeld(); again.run(); return "the field's water poured at " + mid.toShortString();
        }
        int have = g.inventory.count(x -> x.is(seed));
        for (BlockPos q : cells) { if (plant >= have) break; if (level.getBlockState(q).is(Blocks.FARMLAND) && level.getBlockState(q.above()).isAir()) { g.tasks.add(new Task.Place(q.above(), seed)); plant++; } }
        if (plant > 0) { again.run(); return "planting the field: " + plant + " " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(seed).getPath(); }
        SITE.remove(g.getUUID());
        int planted = 0; for (BlockPos q : cells) if (level.getBlockState(q.above()).getBlock() instanceof net.minecraft.world.level.block.CropBlock) planted++;
        return "done: a " + w + " by " + d + " field, " + planted + " planted" + (water ? ", its water in the middle" : "") + (bad > 0 ? " (" + bad + " cell(s) weren't tillable ground)" : "") + (planted < cells.size() - bad ? " (out of seeds for the rest)" : "");
    }
}
