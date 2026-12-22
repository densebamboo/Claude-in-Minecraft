package com.claudemod.test;

import static com.claudemod.test.MindStages.call;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Job;
import com.claudemod.mind.Mind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Stages 2036 on: where his eyes are, and what of what's round him his mind is told. A scripted head stands in for the model (MindStages). */
final class EyesStages {
    private EyesStages() {}
    private static final List<String> bad = new ArrayList<>();

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        try { return switch (stage[0]) { case 2037 -> st2037(stage, t, c, h, level, mock); default -> st2036(stage, t, c, h, level, mock); }; }
        catch (AssertionError e) { Mind.testHead = null; c.mind = null; throw e; }
    }
    private static String xyz(BlockPos p) { return p.getX() + " " + p.getY() + " " + p.getZ(); }
    /** How far off his line of view a spot is, in degrees. */
    private static int off(ClaudeEntity c, Vec3 at) { return (int) Math.toDegrees(Math.acos(Math.min(1, c.getViewVector(1f).dot(at.subtract(c.getEyePosition()).normalize())))); }
    private static void on(ClaudeEntity c, Vec3 at, String when) { int d = off(c, at); if (d > 12) bad.add(when + ": his eyes are " + d + " degrees off"); }

    /**
     * Stage 2036 (rr-audit 03:00:07-03:01:11 12-22, G20): "watch and learn", "ur not even looking lmao", "you're staring at a wall". A `look` gave him the facts and never turned
     * his head. Who speaks has his eyes, and keeps them walking round him; a look at a block turns him to it; a facing he's told to take stays, till they speak again.
     */
    private static boolean st2036(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57550, c, h, level, mock), gold = o.offset(-6, 0, -3); Vec3 away = Vec3.atCenterOf(o.offset(0, 1, -6));
        if (t[0] == 10) { bad.clear(); level.setBlock(gold, Blocks.GOLD_BLOCK.defaultBlockState(), 2); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("the gold block") ? call("a1", "look", "\"at\":\"gold_block\"") : said.contains("face north") ? call("b1", "skill", "\"name\":\"move\",\"target\":\"face north\"") : "");
        if (t[0] == 30) c.getLookControl().faceNow(away);
        if (t[0] == 31) ChatListener.respond(mock[0], "watch and learn", false);
        if (t[0] == 70) { on(c, mock[0].getEyePosition(), "they said \"watch and learn\" behind him"); mock[0].teleportTo(level, o.getX() + 5.5, o.getY(), o.getZ() + 3.5, 90f, 0f); }
        if (t[0] == 100) { on(c, mock[0].getEyePosition(), "they walked on round him"); ChatListener.respond(mock[0], "look at the gold block", false); }
        if (t[0] == 150) { ClaudeBodyTest.check(MindStages.api.all().contains("{a1}"), "scene: he never looked: " + MindStages.api.all()); on(c, Vec3.atCenterOf(gold), "he looked at the gold block"); ChatListener.respond(mock[0], "now face north", false); }
        if (t[0] == 260) { ClaudeBodyTest.check(Job.last(c) != null && Job.last(c).ended >= 0, "scene: he never turned north: " + MindStages.api.all()); on(c, c.getEyePosition().add(0, 0, -6), "told to face north"); ChatListener.respond(mock[0], "nice", false); }
        if (t[0] < 300) return true;
        on(c, mock[0].getEyePosition(), "they spoke again"); MindStages.rules(); ClaudeBodyTest.check(bad.isEmpty(), String.join(" | ", bad));
        MindStages.done(stage, t, c, level, o, "his eyes on who speaks, on the block he looked at, north as told, and back on them"); return true;
    }

    /** Stage 2037 (rr-audit 03:05:12-03:05:47 12-22, G21): they threw him a water bucket and their pick. "they tossed him 1 water_bucket" went in the log and not to his mind, which made a second bucket and asked for theirs. One line, all of it in, and it wakes him. */
    private static boolean st2037(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57650, c, h, level, mock); String who = mock[0].getGameProfile().getName();
        if (t[0] == 20) MindStages.lead(said -> "");
        for (int i = 0; i < 3; i++) if (t[0] == 30 + i * 8) { var e = mock[0].drop(i == 0 ? new ItemStack(Items.WATER_BUCKET) : i == 1 ? new ItemStack(Items.DIAMOND_PICKAXE) : new ItemStack(Items.TORCH, 16), false, true); e.setNoPickUpDelay(); e.setDeltaMovement(Vec3.ZERO); e.setPos(c.position()); }
        if (t[0] == 60) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, c.getX(), c.getY(), c.getZ(), new ItemStack(Items.DIRT, 5))); // (nobody's: no line)
        if (t[0] < 140) return true; String all = MindStages.api.all();
        ClaudeBodyTest.check(c.getInventory().countItem(Items.WATER_BUCKET) == 1 && c.getInventory().countItem(Items.DIAMOND_PICKAXE) == 1 && c.getInventory().countItem(Items.TORCH) == 16 && c.getInventory().countItem(Items.DIRT) == 5, "scene: not all of it picked up: " + c.getInventory().items.stream().filter(s -> !s.isEmpty()).toList());
        ClaudeBodyTest.check(all.contains("what " + who + " threw: 1 water_bucket, 1 diamond_pickaxe, 16 torch"), "handed him a bucket, a pick and torches, and he was told: " + (all.isEmpty() ? "nothing" : all));
        ClaudeBodyTest.check(all.split(who + " threw", -1).length == 2 && !all.contains("dirt"), "more than the one line: " + all); MindStages.rules();
        MindStages.done(stage, t, c, level, o, "what they threw him, in one line to his mind"); return true;
    }
}
