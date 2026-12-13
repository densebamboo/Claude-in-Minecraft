package com.claudemod.director;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.life.WatchBuild;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * design_build of a wall or fence round their field ("a 7 by 9 cobblestone wall around my farm, 3 high, with a gate facing
 * my house"): a ring fitted to the field's exact cells as he sees them (WatchBuild.fields), their size in whichever way round
 * fits the field (or one block clear of it all round), their height, the material they name (a "cobblestone wall" is
 * cobblestone blocks), a gate on the side they name or toward them, its opening two high. Designed (Design) and built at its
 * exact cell (build_blueprint at). The house designer read the same words as a 9 by 11 house (request bench 31 by chat).
 * Null: not an ask of this kind, the house designer takes it. Logs "[Claude enclose] ... (Enclose.tryBuild)".
 * shortcut: fields only; round a house, a pen or a base needs their outline read the same way.
 */
final class Enclose {
    private Enclose() {}
    static final Pattern ROUND = Pattern.compile("\\b(wall|walls|fence|fencing|ring|enclosure)\\b.*?\\b(around|round|enclosing|surrounding)\\s+(?:my|the|our|their|his|this|that)?\\s*(farm|field|fields|crops|wheat|garden|plot)\\b");
    static final Pattern SIZE = Pattern.compile("\\b(\\d+)\\s*(?:by|x)\\s*(\\d+)\\b");
    static final Pattern HIGH = Pattern.compile("\\b(\\d+)\\s*(?:blocks?\\s+)?(?:high|tall)\\b");
    static final Pattern GATE = Pattern.compile("\\bgate\\b[^.;]*?\\b(?:facing|toward|towards|on the|to the)\\s+(?:the\\s+)?(north|south|east|west|my house|the house|our house|his house|me|you|us|them|my base|the base)");

    static String tryBuild(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        String w = st.target() == null ? "" : st.target().toLowerCase(Locale.ROOT).replace('_', ' ');
        Matcher m = ROUND.matcher(w); if (!m.find()) { String p = pen(g, w, st); return p != null ? p : straight(g, w, st); }
        var fields = WatchBuild.fields(g);
        if (fields.isEmpty()) return Hands.refuse("design_build", "design_build " + st.target(), "I can't see their " + m.group(3) + " from here: no farmland in my sight to fit it round (bring me to it, or point at it)");
        WatchBuild.Field f = fields.get(0); double best = Double.MAX_VALUE;
        for (var c : fields) { double d = Math.pow((c.x1() + c.x2()) / 2.0 - player.getX(), 2) + Math.pow((c.z1() + c.z2()) / 2.0 - player.getZ(), 2); if (d < best) { best = d; f = c; } }
        int fw = f.x2() - f.x1() + 1, fd = f.z2() - f.z1() + 1, ax, az;
        Matcher s = SIZE.matcher(w);
        if (s.find()) { int a = Integer.parseInt(s.group(1)), b = Integer.parseInt(s.group(2));
            if (a >= fw + 2 && b >= fd + 2) { ax = a; az = b; } else if (b >= fw + 2 && a >= fd + 2) { ax = b; az = a; }
            else return Hands.refuse("design_build", "design_build " + st.target(), "a " + a + " by " + b + " ring can't go round their " + fw + " by " + fd + " field: round it is " + (fw + 2) + " by " + (fd + 2) + " at the least"); }
        else { ax = fw + 2; az = fd + 2; }
        boolean fence = w.contains("fenc");
        Matcher hm = HIGH.matcher(w); int h = hm.find() ? Math.max(1, Math.min(8, Integer.parseInt(hm.group(1)))) : fence ? 1 : 2;
        Item mat = material(w, fence);
        Direction side = null;
        if (w.contains("gate")) { Matcher gm = GATE.matcher(w); String to = gm.find() ? gm.group(1) : "them";
            side = switch (to) { case "north" -> Direction.NORTH; case "south" -> Direction.SOUTH; case "east" -> Direction.EAST; case "west" -> Direction.WEST; default -> null; };
            if (side == null) { double cx = f.x1() - (ax - fw) / 2 + (ax - 1) / 2.0 + 0.5, cz = f.z1() - (az - fd) / 2 + (az - 1) / 2.0 + 0.5;
                net.minecraft.world.phys.Vec3 toward = to.contains("house") || to.contains("base") ? house(g, player, f, ax, az) : null; String why = toward == null ? "toward them" : "toward their house at " + (int) toward.x + " " + (int) toward.z;
                if (toward == null) toward = player.position();
                double dx = toward.x - cx, dz = toward.z - cz; // (bench 31 by chat: "facing my house" went east, toward where they stood, their house south)
                side = Math.abs(dx) / ax > Math.abs(dz) / az ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
                ClaudeMod.LOGGER.info("[Claude enclose] the gate {}: the {} side (Enclose.tryBuild)", why, side.getName()); } }
        int x0 = f.x1() - (ax - fw) / 2, z0 = f.z1() - (az - fd) / 2, y0 = f.y() + 1;
        String id = BuiltInRegistries.ITEM.getKey(mat).getPath(), top = (h - 1) + "";
        StringBuilder spec = new StringBuilder("field ring: ");
        spec.append("0..").append(ax - 1).append(" 0..").append(top).append(" 0 ").append(id).append("; ");
        spec.append("0..").append(ax - 1).append(" 0..").append(top).append(" ").append(az - 1).append(" ").append(id).append("; ");
        spec.append("0 0..").append(top).append(" 1..").append(az - 2).append(" ").append(id).append("; ");
        spec.append(ax - 1).append(" 0..").append(top).append(" 1..").append(az - 2).append(" ").append(id);
        String gateAt = "";
        if (side != null) { int gx = side == Direction.EAST ? ax - 1 : side == Direction.WEST ? 0 : (ax - 1) / 2, gz = side == Direction.SOUTH ? az - 1 : side == Direction.NORTH ? 0 : (az - 1) / 2;
            String gid = fence && mat != Items.OAK_FENCE ? id.replace("_fence", "_fence_gate") : "oak_fence_gate"; if (BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(gid)) == Items.AIR) gid = "oak_fence_gate";
            spec.append("; ").append(gx).append(" 0 ").append(gz).append(" ").append(gid).append("[facing=").append(side.getName()).append("]");
            if (h > 1) spec.append("; ").append(gx).append(" 1 ").append(gz).append(" air");
            gateAt = ", its gate on the " + side.getName() + " side at " + (x0 + gx) + " " + y0 + " " + (z0 + gz); }
        String designed = Design.skill(g, new Skills.Step("design", spec.toString(), 1, st.where()));
        if (designed == null || designed.startsWith("failed")) { ClaudeMod.LOGGER.info("[Claude enclose] the ring's design failed: {} (Enclose.tryBuild)", designed); return designed; }
        g.skillQueue.addFirst(new Skills.Step("build_blueprint", "field ring at " + x0 + " " + y0 + " " + z0, 1, "exact"));
        String what = "a " + ax + " by " + az + " " + id.replace('_', ' ') + " ring " + h + " high round their " + fw + " by " + fd + " field (x " + f.x1() + ".." + f.x2() + ", z " + f.z1() + ".." + f.z2() + ")" + gateAt;
        ClaudeMod.LOGGER.info("[Claude enclose] \"{}\": {}; its 0 0 0 cell at {} {} {}; spec {} (Enclose.tryBuild)", st.target(), what, x0, y0, z0, spec);
        return what + ": designed, building it now";
    }

    static final Pattern PEN = Pattern.compile("\\b(pen|pens|corral|paddock|enclosure|animal ring|fenced area|fence ring)\\b");
    /** A pen by their measures ("a 9 by 7 pen for the cows here"): a fence ring that size, a gate in the middle of its front side, put up where they asked as a learned build is (Day to Day 12-13, the audit: the house designer read it as a house; stage 2287). Null: no pen with a size. */
    static String pen(ClaudeEntity g, String w, Skills.Step st) {
        if (!PEN.matcher(w).find() || BUILDING.matcher(w).find()) return null;
        Matcher s = SIZE.matcher(w); if (!s.find()) return null;
        int ax = Math.max(3, Math.min(32, Integer.parseInt(s.group(1)))), az = Math.max(3, Math.min(32, Integer.parseInt(s.group(2))));
        String id = BuiltInRegistries.ITEM.getKey(material(w.contains("fenc") ? w : w + " fence", true)).getPath(); if (!id.endsWith("_fence")) id = "oak_fence";
        String gid = id.replace("_fence", "_fence_gate"); if (BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(gid)) == Items.AIR) gid = "oak_fence_gate";
        String name = "pen " + ax + " by " + az, sp = name + ": 0.." + (ax - 1) + " 0 0 " + id + "; 0.." + (ax - 1) + " 0 " + (az - 1) + " " + id + "; 0 0 1.." + (az - 2) + " " + id + "; " + (ax - 1) + " 0 1.." + (az - 2) + " " + id + "; " + ((ax - 1) / 2) + " 0 0 " + gid + "[facing=north]";
        String designed = Design.skill(g, new Skills.Step("design", sp, 1, st.where()));
        if (designed == null || designed.startsWith("failed")) { ClaudeMod.LOGGER.info("[Claude enclose] the pen's design failed: {} (Enclose.pen)", designed); return designed; }
        g.skillQueue.addFirst(new Skills.Step("build_blueprint", name, 1, st.where()));
        ClaudeMod.LOGGER.info("[Claude enclose] \"{}\": a {} by {} {} pen, its gate mid-front, put up {} (Enclose.pen)", st.target(), ax, az, id, st.where());
        return "a " + ax + " by " + az + " " + id.replace('_', ' ') + " pen with a gate: designed, building it now";
    }

    static final Pattern LONG = Pattern.compile("\\b(\\d+)\\s*(?:blocks?\\s+)?(?:long|wide|across)\\b");
    static final Pattern BUILDING = Pattern.compile("\\b(house|cabin|hut|shed|home|room|roof|tower|lookout|barn|base|shelter|castle|fort)\\b");
    /** A straight wall or fence by their measures ("a 9 long, 3 high cobblestone wall right here"): its length, height and material, put up where they asked as a learned build is (near_them, looked_at, near_you). Null: not one (a building is the house designer's). The house designer read this ask as a house, a bed and chests to gather (request bench 35 by chat). */
    static String straight(ClaudeEntity g, String w, Skills.Step st) {
        if (!w.matches("(?s).*\\b(wall|walls|fence|fencing)\\b.*") || BUILDING.matcher(w).find() || w.contains("gate")) return null;
        Matcher lm = LONG.matcher(w); if (!lm.find()) return null;
        int len = Math.max(1, Math.min(64, Integer.parseInt(lm.group(1))));
        boolean fence = w.contains("fenc"); Matcher hm = HIGH.matcher(w); int h = hm.find() ? Math.max(1, Math.min(8, Integer.parseInt(hm.group(1)))) : fence ? 1 : 2;
        String id = BuiltInRegistries.ITEM.getKey(material(w, fence)).getPath(), name = (fence ? "fence " : "wall ") + len + " by " + h;
        String designed = Design.skill(g, new Skills.Step("design", name + ": 0.." + (len - 1) + " 0.." + (h - 1) + " 0 " + id, 1, st.where()));
        if (designed == null || designed.startsWith("failed")) { ClaudeMod.LOGGER.info("[Claude enclose] the straight wall's design failed: {} (Enclose.straight)", designed); return designed; }
        g.skillQueue.addFirst(new Skills.Step("build_blueprint", name, 1, st.where()));
        ClaudeMod.LOGGER.info("[Claude enclose] \"{}\": a straight {} of {} {} long and {} high, put up {} (Enclose.straight)", st.target(), fence ? "fence" : "wall", id, len, h, st.where());
        return "a " + len + " long, " + h + " high " + id.replace('_', ' ') + " " + (fence ? "fence" : "wall") + ": designed, building it now";
    }

    /** Their house as he knows it: their base by his owner book, else the middle of the made blocks he sees round the field (planks, doors, beds, chests, glass, outside the ring). Null: none. */
    static net.minecraft.world.phys.Vec3 house(ClaudeEntity g, ServerPlayer player, WatchBuild.Field f, int ax, int az) {
        if (g.level() instanceof net.minecraft.server.level.ServerLevel level) { var tb = com.claudemod.entity.life.BaseChoice.theirs(g, level, player); if (tb != null) return net.minecraft.world.phys.Vec3.atCenterOf(tb.centre()); }
        int x0 = f.x1() - (ax - f.x2() + f.x1() - 1) / 2, z0 = f.z1() - (az - f.z2() + f.z1() - 1) / 2; double sx = 0, sz = 0; int n = 0;
        for (net.minecraft.core.BlockPos q : net.minecraft.core.BlockPos.betweenClosed(x0 - 12, f.y(), z0 - 12, x0 + ax + 11, f.y() + 6, z0 + az + 11)) {
            if (q.getX() >= x0 - 1 && q.getX() <= x0 + ax && q.getZ() >= z0 - 1 && q.getZ() <= z0 + az) continue;
            var s = g.level().getBlockState(q);
            if (s.is(net.minecraft.tags.BlockTags.PLANKS) || s.is(net.minecraft.tags.BlockTags.DOORS) || s.is(net.minecraft.tags.BlockTags.BEDS) || s.is(net.minecraft.world.level.block.Blocks.CHEST) || s.is(net.minecraft.world.level.block.Blocks.GLASS) || s.is(net.minecraft.world.level.block.Blocks.GLASS_PANE)) { sx += q.getX() + 0.5; sz += q.getZ() + 0.5; n++; } }
        return n >= 6 ? new net.minecraft.world.phys.Vec3(sx / n, f.y(), sz / n) : null;
    }

    /** Their material: a "cobblestone wall" is cobblestone blocks (the thin wall block only when they say "wall blocks"); a fence their wood's fence. */
    static Item material(String w, boolean fence) {
        Item it = ClaudeLife.itemNamedIn(w);
        if (it != null && !(it instanceof BlockItem)) it = null;
        if (it != null && !w.contains("wall block")) { String k = BuiltInRegistries.ITEM.getKey(it).getPath();
            if (k.endsWith("_wall")) { String base = k.substring(0, k.length() - 5); Item b = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(base)); if (b == Items.AIR) b = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(base + "s")); if (b != Items.AIR) it = b; }
            if (k.endsWith("_gate")) it = null; }
        return it != null ? it : fence ? Items.OAK_FENCE : Items.COBBLESTONE;
    }
}
