package com.claudemod.test;

import static com.claudemod.test.MindStages.call;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.life.Task;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Job;
import com.claudemod.mind.Mind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Stages 2025, 2027, 2028 (the dragon run's rehearsal, 06:20:44-06:23:59 12-22, G37 and G38): shut in his cover, zombies outside, his mind at work from in there. A scripted head stands in for the model (MindStages). */
final class ShutInStages {
    private ShutInStages() {}
    private static final List<String> bad = new ArrayList<>(); private static int at; private static float low; private static Mob zombie; private static ItemEntity flesh;

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        try { return switch (stage[0]) { case 2025 -> st2025(stage, t, c, h, level, mock); case 2027 -> st2027(stage, t, c, h, level, mock); default -> st2028(stage, t, c, h, level, mock); }; }
        catch (AssertionError e) { Mind.testHead = null; c.mind = null; throw e; }
    }
    private static boolean solid(ServerLevel level, BlockPos p) { return !level.getBlockState(p).getCollisionShape(level, p).isEmpty(); }
    private static String at(BlockPos p) { return "\"" + MindStages.xyz(p) + "\""; }
    /** His cell cut in a mass of rock to the west of the open ground, two dirt blocks of his own its east wall. */
    private static void box(ServerLevel level, BlockPos o, Block rock) {
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-9, 0, -4), o.offset(0, 4, 4))) level.setBlock(q, rock.defaultBlockState(), 2);
        for (int y = 0; y < 2; y++) { level.setBlock(o.above(y), Blocks.AIR.defaultBlockState(), 2); level.setBlock(o.offset(1, y, 0), Blocks.DIRT.defaultBlockState(), 2); }
    }
    /** A zombie at that cell's middle and a hair further off (his eyes to its eyes run past the wall's corner, as there). */
    private static Mob zombie(ServerLevel level, BlockPos p, boolean ai) { var z = EntityType.ZOMBIE.create(level); z.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.55, 180f, 0f); z.setNoAi(!ai); z.setPersistenceRequired(); level.addFreshEntity(z); MindStages.foes.add(z); return z; }
    private static void hold(ClaudeEntity c) { for (Mob z : MindStages.foes) { z.setRemainingFireTicks(0); z.setTarget(c); } }
    private static void kit(ClaudeEntity c) { bad.clear(); at = -1; for (var s : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.DIRT, 8)}) c.getInventory().add(s); c.getFoodData().setFoodLevel(17); c.getFoodData().setSaturation(0); }

    /**
     * Stage 2025 (G37, 06:21:16 and 06:23:52): his mind's `dig` opened a cell of his cover's wall, and 0.2 s later his body's block there was turned away, "their opening stays", the zombie outside hitting him through it.
     * The word that opened a cell holds against his mine's upkeep: never against a wall for his life, lava in the cell, or the block his own way steps on.
     */
    private static boolean st2025(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59150, c, h, level, mock), top = o.offset(1, 1, 0), lava = o.offset(1, 0, 0), way = o.offset(-1, 1, 0), upkeep = o.offset(0, 1, -1);
        if (t[0] == 10) { kit(c); box(level, o, Blocks.STONE); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("the wall") ? call("a1", "dig", "\"at\":[" + at(top) + "]") : said.contains("those three") ? call("b1", "dig", "\"at\":[" + at(lava) + "," + at(way) + "," + at(upkeep) + "]") : "");
        if (t[0] == 25) zombie(level, o.offset(1, 0, 1), false);
        if (t[0] > 25 && t[0] < 200) hold(c);
        if (t[0] == 30) { c.setHealth(4); c.work.shutInForTest(o, List.of(lava, top)); }
        if (t[0] == 40) ChatListener.respond(mock[0], "open the wall", false);
        if (t[0] < 45) return true;
        if (at < 0 && !solid(level, top)) { at = t[0]; c.work.digInForTest(); }
        if (at < 0) { ClaudeBodyTest.check(t[0] < 140, "scene: his mind's dig never opened " + top.toShortString() + ": " + MindStages.api.all()); return true; }
        if (t0(t) == 40) { ClaudeBodyTest.check(solid(level, top), "2 s after his mind's dig opened his cover's wall at " + top.toShortString() + ", a zombie at it and 4 health, it's open still: last " + c.tasks);
            MindStages.foes.forEach(net.minecraft.world.entity.Entity::discard); MindStages.foes.clear(); c.setHealth(20); c.tasks.clear(); c.dropCurrent = true; }
        if (t0(t) == 60) { level.setBlock(lava, Blocks.STONE.defaultBlockState(), 2); ChatListener.respond(mock[0], "dig out those three", false); }
        if (t0(t) == 160) { for (BlockPos p : new BlockPos[] {lava, way, upkeep}) ClaudeBodyTest.check(!solid(level, p), "scene: his mind's dig left " + p.toShortString() + " standing: " + MindStages.api.all());
            level.setBlock(lava, Blocks.LAVA.defaultBlockState(), 3); fill(c, lava, "ClaudeLife.poolGuard:1"); fill(c, way, "WorkGoal.walkTo:1"); fill(c, upkeep, "ClaudeLife.bpReconcile:1"); }
        if (t0(t) < 200) return true;
        if (!solid(level, lava)) bad.add("lava in a cell his dig opened, and his plug was turned away"); if (!solid(level, way)) bad.add("the block his own way steps on was turned away in a cell his dig opened"); if (solid(level, upkeep)) bad.add("his mine's upkeep filled a cell his mind had just opened");
        level.setBlock(lava, Blocks.AIR.defaultBlockState(), 3); ClaudeBodyTest.check(bad.isEmpty(), String.join(" | ", bad)); MindStages.rules();
        MindStages.done(stage, t, c, level, o, "his cover's wall, a plug in lava and his way's block go into a cell his mind opened; his mine's upkeep leaves it"); return true;
    }
    private static int t0(int[] t) { return t[0] - at; }
    private static void fill(ClaudeEntity c, BlockPos p, String by) { var x = new Task.Place(p, Items.COBBLESTONE); ClaudeEntity.ORIGIN.put(x, by); c.tasks.add(x); }

    /**
     * Stage 2027 (G38, 06:23:45): at 2 health, two zombies the other side of his wall and solid rock to the west, `go` west was "no way found there on foot, digging allowed" six times: the cover's cells were no way in any mode,
     * and every block within 2 of a zombie "opened onto it", rock behind him too. His mind's walk goes out by the side away from them, shuts it behind him, and he gets there unhurt.
     */
    private static boolean st2027(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59250, c, h, level, mock), to = o.offset(-7, 0, 0); List<BlockPos> east = List.of(o.offset(1, 0, 0), o.offset(1, 1, 0)), west = List.of(o.offset(-1, 0, 0), o.offset(-1, 1, 0));
        if (t[0] == 10) { kit(c); box(level, o, Blocks.STONE); for (int y = 0; y < 2; y++) level.setBlock(to.above(y), Blocks.AIR.defaultBlockState(), 2); for (BlockPos q : west) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("get out of there") ? call("a1", "go", "\"to\":" + at(to) + ",\"within\":0.5") : "");
        if (t[0] == 25) { zombie(level, o.offset(1, 0, 1), true); zombie(level, o.offset(2, 0, 0), true); }
        if (t[0] > 25) hold(c);
        if (t[0] == 30) { c.setHealth(low = 6); var put = new ArrayList<>(west); put.addAll(east); c.work.shutInForTest(o, put); }
        if (t[0] == 40) ChatListener.respond(mock[0], "get out of there", false);
        if (t[0] < 45) return true;
        if (c.getHealth() < low - 0.01f) bad.add("hurt at " + c.blockPosition().toShortString() + ", " + low + " -> " + c.getHealth()); low = c.getHealth();
        for (BlockPos q : east) if (!solid(level, q) && bad.size() < 6) bad.add("his wall on their side open at " + q.toShortString());
        Job j = Job.last(c); boolean over = j != null && j.ended >= 0;
        if (!over && t[0] < 45 + 20 * 40) return true;
        String all = MindStages.api.all();
        ClaudeBodyTest.check(over && c.blockPosition().closerThan(to, 1.5), "shut in with zombies on one side and rock on the other, he isn't there " + (t[0] - 40) / 20 + " s on, at " + c.blockPosition().toShortString() + ": " + all);
        for (BlockPos q : west) if (!solid(level, q)) bad.add("the way out through his cover left open at " + q.toShortString());
        ClaudeBodyTest.check(bad.isEmpty(), String.join(" | ", bad)); MindStages.rules();
        MindStages.done(stage, t, c, level, o, "out through the side away from them in " + (t[0] - 40) / 20 + " s, unhurt, shut behind him"); return true;
    }

    /**
     * Stage 2028 (G37, 06:20:56 and 06:21:01): bedrock round him but for his own wall, a zombie at its corner. His `take` of what lies past it dug the wall out on a guess and left it open; told now that the zombie is what keeps him in, the wall stays.
     * Then with the hole there, `attack zombie` was "it has no way to him and he can't hit it" at 2.0 off with a diamond sword: any part of it past the corner in his sword's reach is a hit.
     */
    private static boolean st2028(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59350, c, h, level, mock), low1 = o.offset(1, 0, 0), top = low1.above(), lies = o.offset(5, 0, 0); // (5 off: nearer, the wall's lower block hides it from his eyes)
        if (t[0] == 10) { kit(c); box(level, o, Blocks.BEDROCK); for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, -1, -1), o.offset(1, -1, 1))) level.setBlock(q, Blocks.BEDROCK.defaultBlockState(), 2); level.setBlock(top, Blocks.AIR.defaultBlockState(), 2); flesh = new ItemEntity(level, lies.getX() + 0.5, lies.getY() + 0.1, lies.getZ() + 0.5, new ItemStack(Items.ROTTEN_FLESH, 2), 0, 0, 0); flesh.setNeverPickUp(); level.addFreshEntity(flesh); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("the flesh") ? call("a1", "take", "\"what\":\"rotten_flesh\"") : said.contains("hit it") ? call("b1", "attack", "\"target\":\"zombie\"") : "");
        if (t[0] == 36) zombie = zombie(level, o.offset(1, 0, 1), false); // (once he's shut in, as there: met before it, his fight with it holds his body 15 s)
        if (t[0] > 36) hold(c);
        if (t[0] >= 20 && t[0] < 35) { c.getLookControl().faceNow(flesh.position()); Perception.lookAll(c); } // (seen lying there through the hole, before the wall is shut)
        if (t[0] == 34) ClaudeBodyTest.check(Perception.lastSeen(c, flesh) != null, "scene: he never saw the flesh: alive " + flesh.isAlive() + " at " + flesh.position() + ", his eyes at " + c.getEyePosition() + ", pose " + c.getPose() + ", the hole " + level.getBlockState(top) + ", a clear line " + Perception.clear(level, c.getEyePosition(), flesh.getBoundingBox().getCenter()) + ", loaded " + level.isPositionEntityTicking(flesh.blockPosition()) + ", found " + !level.getEntities(c, c.getBoundingBox().inflate(16), e -> e == flesh).isEmpty());
        if (t[0] == 35) { level.setBlock(top, Blocks.DIRT.defaultBlockState(), 3); flesh.setNoPickUpDelay(); c.setHealth(3); c.work.shutInForTest(o, List.of(low1, top)); }
        if (t[0] == 45) ChatListener.respond(mock[0], "get the flesh", false);
        if (t[0] < 50) return true; Job j = Job.last(c); String all = MindStages.api.all();
        if (at < 0) {
            for (BlockPos q : List.of(low1, top)) ClaudeBodyTest.check(solid(level, q), "his `take` opened his own wall at " + q.toShortString() + " with a zombie at it and 3 health, " + (t[0] - 45) / 20.0 + " s on");
            if (j == null || j.ended < 0) { ClaudeBodyTest.check(t[0] < 45 + 20 * 15, "his `take` still at it 15 s on: " + all); return true; }
            if (t[0] < 45 + 20 * 5) return true;
            ClaudeBodyTest.check(all.contains("{a1") && !all.contains("you see no rotten_flesh"), "scene: he never knew of it: " + all);
            ClaudeBodyTest.check(j.result.contains("shut in") && j.result.contains("Zombie"), "his mind isn't told what keeps him from it: " + j.result);
            at = t[0]; c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setBlock(top, Blocks.AIR.defaultBlockState(), 3); return true;
        }
        if (t0(t) == 5) ChatListener.respond(mock[0], "hit it", false);
        if (zombie.isAlive() && t0(t) < 20 * 12) return true;
        ClaudeBodyTest.check(!zombie.isAlive(), "a zombie " + String.format("%.1f", zombie.distanceTo(c)) + " off past the corner of the hole, " + zombie.getHealth() + " health left after 12 s, a diamond sword on him: " + all); MindStages.rules();
        MindStages.done(stage, t, c, level, o, "his wall stays shut for a take, his mind told of the zombie behind it; and the zombie hit through the hole, dead in " + t0(t) / 20 + " s"); return true;
    }
}
