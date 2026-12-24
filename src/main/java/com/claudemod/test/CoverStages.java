package com.claudemod.test;

import com.claudemod.body.Body;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Stage 3185, what his body sets to cover him (deaths 1 and 2 of the fresh world, 12-23 16:01 and 16:04): of rubble, not of the wood for his shield; and no job of his opens it again, or the shelter he sits in, without a word first. */
final class CoverStages {
    /** most: in ticks, from the first call. calls null: nothing ordered, looked at when that time is up. late: once his second job is on. */
    private record Scene(String name, int most, Runnable set, List<String> calls, BooleanSupplier ok, Runnable late) { Scene(String name, int most, Runnable set, List<String> calls, BooleanSupplier ok) { this(name, most, set, calls, ok, null); } }
    private static List<Scene> scenes; private static List<String> table; private static int at, from, sent; private static final int[] opened = new int[2]; private static final boolean[] stood = new boolean[2]; private static String next = ""; private static float hp; private static String heard = ""; private static boolean came;

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 55850, c, h, level, mock), wall = o.offset(1, 0, 0);
        if (t[0] == 1) { Body.test = true; at = 0; from = -1; table = new ArrayList<>(); scenes = scenes(c, level, o).stream().filter(s -> s.name.contains(System.getProperty("claude.leg", ""))).toList(); }
        if (t[0] == 20) MindStages.lead(said -> { heard += said; String r = next; next = ""; return r; });
        if (t[0] < 40) return true;
        java.util.concurrent.locks.LockSupport.parkNanos(45_000_000); // (his eyes go by the clock, the ticks here don't)
        Scene s = scenes.get(at); if (from < 0) {
            clear(); c.getInventory().clearContent(); c.removeAllEffects(); for (var e : EquipmentSlot.values()) c.setItemSlot(e, ItemStack.EMPTY); level.setDayTime(18000); c.body = null; c.jobs.clear(); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90, 0); c.setDeltaMovement(Vec3.ZERO); c.getFoodData().setFoodLevel(16); c.getFoodData().setSaturation(0); c.setHealth(20);
            WalkStages.fill(level, o.offset(-20, -5, -12), o.offset(20, 8, 12), Blocks.STONE.defaultBlockState()); WalkStages.fill(level, o, o.offset(16, 1, 0), Blocks.AIR.defaultBlockState()); // (a passage one wide to the east, its end at his back)
            mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 9, o.getZ() + 0.5, 0, 0); s.set.run(); hp = c.getHealth(); came = false; heard = ""; from = t[0]; sent = 0; java.util.Arrays.fill(opened, 0); java.util.Arrays.fill(stood, false); return true; }
        int n = t[0] - from; for (var e : MindStages.foes) if (e instanceof Mob m && m.isAlive()) m.setTarget(c); if (c.getHealth() < hp) c.setHealth(hp); // (the scene goes on, whatever hits him)
        if (s.late != null && !came && c.jobs.size() == 2) { came = true; s.late.run(); }
        for (int y = 0; y < 2; y++) { boolean is = !level.getBlockState(wall.above(y)).isAir(); if (stood[y] && !is) opened[y]++; stood[y] = is; }
        long done = c.jobs.stream().filter(j -> j.ended >= 0).count(); if (n >= 10 && s.calls != null && sent < s.calls.size() && done >= sent && next.isEmpty()) { next = s.calls.get(sent++); com.claudemod.llm.ChatListener.respond(mock[0], "now", false); return true; }
        boolean over = s.calls != null && done >= s.calls.size(); if (!over && n < s.most) return true;
        boolean ok = (s.calls == null || over) && s.ok.getAsBoolean(); String line = "| " + (ok ? "ok " : "BAD") + " " + s.name + ": " + n + " ticks, his wall opened " + opened[0] + " times below, " + opened[1] + " above; on him " + c.getInventory().items.stream().filter(i -> !i.isEmpty()).map(ItemStack::toString).toList() + "; " + c.jobs.stream().map(j -> j.what + ": " + (j.result == null ? "still at it" : j.result)).toList(); com.claudemod.ClaudeMod.LOGGER.info("[walk] {}", line); table.add(line);
        from = -1; if (++at < scenes.size()) return true;
        clear(); Body.test = false; next = ""; c.body = null; c.setHealth(20); ClaudeBodyTest.check(table.stream().noneMatch(r -> r.startsWith("| BAD")), String.join("\n", table)); MindStages.done(stage, t, c, level, o, table.size() + " scenes"); return true;
    }
    private static void clear() { MindStages.foes.forEach(net.minecraft.world.entity.Entity::discard); MindStages.foes.clear(); }
    private static Mob mob(ServerLevel l, EntityType<? extends Mob> k, BlockPos p, boolean still) { Mob m = k.create(l); m.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 90, 0); m.setPersistenceRequired(); m.setNoAi(still); if (k == EntityType.SKELETON) m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); l.addFreshEntity(m); MindStages.foes.add(m); com.claudemod.entity.life.Perception.noteSeenTest((ClaudeEntity) l.players().stream().filter(ClaudeEntity.class::isInstance).findFirst().orElseThrow(), m); return m; }

    private static List<Scene> scenes(ClaudeEntity c, ServerLevel l, BlockPos o) {
        var pack = c.getInventory(); BlockPos wall = o.offset(1, 0, 0); String shut = MindStages.call("a1", "shut_in", ""), east = "\"way\":\"east\",\"length\":5,\"width\":1,\"height\":2", west = east.replace("east", "west");
        Runnable logs = () -> { pack.add(new ItemStack(Items.SPRUCE_LOG, 6)); c.setHealth(7); Body.of(c); com.claudemod.body.Reflex.word(c, "{\"back_off_below\":8}"); mob(l, EntityType.SKELETON, o.offset(9, 0, 0), false); }, stone = () -> { pack.add(new ItemStack(Items.STONE_PICKAXE)); pack.add(new ItemStack(Items.COBBLESTONE, 16)); };
        Runnable gap = () -> { WalkStages.fill(l, o.offset(2, -5, 0), o.offset(7, -1, 0), Blocks.AIR.defaultBlockState()); pack.add(new ItemStack(Items.SPRUCE_LOG, 8)); }; List<String> over = List.of(MindStages.call("a1", "go", "\"to\":\"" + Job.xyz(o.offset(10, 0, 0)) + "\"")); // (six wide, five deep)
        BooleanSupplier whole = () -> !l.getBlockState(wall).isAir() && !l.getBlockState(wall.above()).isAir();
        return List.of(
            // (death 1: six spruce_log set as cover, cobblestone on him, and no planks for the shield)
            new Scene("cover, 6 logs and 4 cobblestone", 120, () -> { logs.run(); pack.add(new ItemStack(Items.COBBLESTONE, 4)); }, null, () -> pack.countItem(Items.SPRUCE_LOG) == 6 && pack.countItem(Items.COBBLESTONE) < 4),
            new Scene("cover, 6 logs, 4 sandstone", 120, () -> { logs.run(); pack.add(new ItemStack(Items.SANDSTONE, 4)); }, null, () -> pack.countItem(Items.SPRUCE_LOG) == 6 && pack.countItem(Items.SANDSTONE) < 4),
            new Scene("cover, nothing but logs", 120, logs, null, () -> pack.countItem(Items.SPRUCE_LOG) < 6),
            // (death 2: his own wall out, the open cave behind it, a zombie 12 off)
            new Scene("out of his shelter into the cave, a zombie in it", 200, () -> { stone.run(); mob(l, EntityType.ZOMBIE, o.offset(6, 0, 0), true); }, List.of(shut, MindStages.call("a2", "tunnel", east)), () -> whole.getAsBoolean() && c.jobs.peekLast().result.startsWith("not done") && c.jobs.peekLast().result.contains("open cave") && c.jobs.peekLast().result.contains("a zombie 6 off") && c.jobs.peekLast().result.contains("north, south, west, down")),
            new Scene("out of his shelter into rock", 400, () -> { stone.run(); mob(l, EntityType.ZOMBIE, o.offset(6, 0, 0), true); }, List.of(shut, MindStages.call("a2", "tunnel", west)), () -> whole.getAsBoolean() && c.jobs.peekLast().result.startsWith("done")),
            new Scene("out of his shelter into the cave, and he says so", 400, stone, List.of(shut, MindStages.call("a2", "tunnel", east + ",\"open\":true")), () -> c.jobs.peekLast().result.startsWith("done")),
            new Scene("out of his shelter into rock, one is heard behind it", 400, () -> { stone.run(); WalkStages.fill(l, o.offset(-4, 0, 0), o.offset(-3, 1, 0), Blocks.AIR.defaultBlockState()); }, List.of(shut, MindStages.call("a2", "tunnel", west)), () -> !l.getBlockState(o.offset(-1, 1, 0)).isAir() && c.jobs.peekLast().result.startsWith("not done") && c.jobs.peekLast().result.contains("right behind that wall") && !c.jobs.peekLast().result.contains("west, down"), () -> mob(l, EntityType.ZOMBIE, o.offset(-3, 0, 0), true)),
            // (death 3: 3 planks and 2 logs of his went into a bridge, and he heard of it when they were gone)
            new Scene("over a gap, 6 cobblestone on him too", 300, () -> { gap.run(); pack.add(new ItemStack(Items.COBBLESTONE, 6)); }, over, () -> !heard.contains("of them your") && c.jobs.peekLast().result.startsWith("done")),
            new Scene("over a gap, wood, 3 obsidian and 2 cobblestone on him", 300, () -> { gap.run(); pack.add(new ItemStack(Items.OBSIDIAN, 3)); pack.add(new ItemStack(Items.COBBLESTONE, 2)); }, over, () -> heard.matches("(?s).*4 of them your spruce_log: .*only 2 on you.*") && pack.countItem(Items.OBSIDIAN) == 3 && c.jobs.peekLast().result.startsWith("done")),
            // (death 1: the tunnel took it out, the reflex put it back, the tunnel took it out again)
            new Scene("he says so, and a bow shoots in", 400, () -> { stone.run(); c.setHealth(7); Body.of(c); com.claudemod.body.Reflex.word(c, "{\"back_off_below\":8}"); }, List.of(shut, MindStages.call("a2", "tunnel", east + ",\"open\":true")), () -> opened[0] < 2 && opened[1] < 2 && c.jobs.peekLast().result.startsWith("not done") && c.jobs.peekLast().result.contains("to cover you"), () -> mob(l, EntityType.SKELETON, o.offset(5, 0, 0), false).getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0)));
    }
}
