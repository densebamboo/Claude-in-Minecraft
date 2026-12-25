package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.TempLedger;
import com.claudemod.entity.life.Watchdog;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Job;
import com.claudemod.mind.Mind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;

/** Stages 2916-2938: what his body tells his mind of a job is what happened (BODY-VS-MIND.md, the ten that matter): what went in is no failure, each part has its own reason, in words, and a part with nothing to show isn't done. */
final class JobStages {
    private JobStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        try { return switch (stage[0]) {
            case 2923 -> st2923(stage, t, c, h, level, mock);
            case 2924 -> st2924(stage, t, c, h, level, mock);
            case 2925 -> st2925(stage, t, c, h, level, mock);
            case 2926 -> st2926(stage, t, c, h, level, mock);
            case 2930 -> st2930(stage, t, c, h, level, mock);
            case 2916 -> st2916(stage, t, c, h, level, mock);
            case 2917 -> st2917(stage, t, c, h, level, mock);
            case 2931 -> st2931(stage, t, c, h, level, mock);
            case 3052 -> st3052(stage, t, c, h, level, mock);
            case 3053 -> st3053(stage, t, c, h, level, mock);
            case 2919 -> st2919(stage, t, c, h, level, mock);
            case 2932 -> st2932(stage, t, c, h, level, mock);
            case 2921 -> st2921(stage, t, c, h, level, mock);
            case 2929 -> st2929(stage, t, c, h, level, mock);
            case 2933 -> st2933(stage, t, c, h, level, mock);
            case 2934 -> st2934(stage, t, c, h, level, mock);
            case 2935 -> st2935(stage, t, c, h, level, mock);
            case 2693 -> st2693(stage, t, c, h, level, mock);
            case 2695 -> st2695(stage, t, c, h, level, mock);
            case 2699 -> st2699(stage, t, c, h, level, mock);
            case 2115 -> st2115(stage, t, c, h, level, mock);
            case 2120 -> st2120(stage, t, c, h, level, mock);
            case 2565 -> st2565(stage, t, c, h, level, mock);
            case 2567 -> st2567(stage, t, c, h, level, mock);
            case 2007 -> st2007(stage, t, c, h, level, mock);
            case 2008 -> st2008(stage, t, c, h, level, mock);
            case 2018, 2019 -> stLavaFall(stage, t, c, h, level, mock);
            case 2013 -> st2013(stage, t, c, h, level, mock);
            case 2014 -> st2014(stage, t, c, h, level, mock);
            case 2016 -> st2016(stage, t, c, h, level, mock);
            case 2020 -> st2020(stage, t, c, h, level, mock);
            case 2029 -> st2029(stage, t, c, h, level, mock);
            case 2031 -> st2031(stage, t, c, h, level, mock);
            case 2032 -> st2032(stage, t, c, h, level, mock);
            case 2937 -> st2937(stage, t, c, h, level, mock);
            case 2938 -> st2938(stage, t, c, h, level, mock);
            case 2610 -> st2610(stage, t, c, h, level, mock);
            case 2569 -> st2569(stage, t, c, h, level, mock);
            case 3097, 3098 -> st3097(stage, t, c, h, level, mock);
            default -> st2922(stage, t, c, h, level, mock);
        }; } catch (AssertionError e) { Mind.testHead = null; c.mind = null; com.claudemod.director.Structures.testPieces().removeIf(p -> p.id().equals("guild_hall")); throw e; }
    }

    // ---- a job handed straight to his hands
    private static int phase; private static Mob foe;
    private static BlockPos scene(int[] t, int z, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(53254, 160, z);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); ClaudeBodyTest.basePlatform(level, o, 14); phase = 0; foe = null; }
        for (var m : level.getEntitiesOfClass(Mob.class, new AABB(o).inflate(48))) if (m != foe) m.discard();
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 20) { ClaudeBodyTest.hStart(c, h, level, mock, o); Watchdog.teleported(c); c.jobs.clear(); c.lastStep = null; mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 6.5, 180f, 0f); }
        return o;
    }
    private static void job(ClaudeEntity c, String what, Task... parts) { Job.start(c, what, true); for (Task x : parts) c.tasks.add(x); Job.said(c, "at it"); }
    /** The end of the job begun at tick `from`; null: still on it. */
    private static String over(ClaudeEntity c, int[] t, int from, int secs) {
        Job j = Job.last(c); if (j != null && j.ended >= 0) return j.result;
        ClaudeBodyTest.check(t[0] < from + 20 * secs, "the job isn't over after " + secs + " s; " + c.currentTask + " " + c.tasks); return null;
    }
    private static Mob mob(ServerLevel level, EntityType<? extends Mob> k, BlockPos at, float health) {
        Mob m = k.create(level); m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0f, 0f); m.setNoAi(true); m.setPersistenceRequired(); m.setHealth(health); level.addFreshEntity(m); return foe = m;
    }
    /** Nothing to dig here, so nothing to tower up with: what is out of his reach stays there. */
    private static void bare(ServerLevel level, BlockPos o) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-17, -1, -17), o.offset(17, -1, 17))) if (!level.getBlockState(q).isAir()) level.setBlock(q, Blocks.BEDROCK.defaultBlockState(), 2); }
    private static void bed(ServerLevel level, BlockPos foot) {
        BlockState b = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.EAST); level.setBlock(foot, b.setValue(BedBlock.PART, BedPart.FOOT), 2 | 16); level.setBlock(foot.east(), b.setValue(BedBlock.PART, BedPart.HEAD), 2 | 16);
    }
    private static String xyz(BlockPos p) { return MindStages.xyz(p); }

    /** Stage 2923 (live 00:51 12-22, seven torches of his that were in, told as seven failures): a torch on a wall is another block than its item, and it's in; a block that stands in for the one he's out of is no miss either, and he's told which it was. */
    private static boolean st2923(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56350, c, h, level, mock), wall = o.offset(3, 1, 0), at = wall.west(), floor = o.offset(0, 0, 3);
        if (t[0] == 20) { level.setBlock(wall, Blocks.STONE.defaultBlockState(), 2); Perception.sawCell(c, level, wall); c.getInventory().add(new ItemStack(Items.TORCH, 4)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 4)); job(c, "a torch on the wall", new Task.Place(at, Items.TORCH)); }
        if (t[0] < 21) return true; String end = over(c, t, 20, 20); if (end == null) return true;
        if (phase == 0) { ClaudeBodyTest.check(level.getBlockState(at).is(Blocks.WALL_TORCH), "scene: no torch on the wall but " + level.getBlockState(at) + "; " + end); ClaudeBodyTest.check(!end.contains("did not do"), "a torch that is on the wall, told as: " + end);
            phase = 1; job(c, "a block down", new Task.Place(floor, Items.COBBLED_DEEPSLATE)); return true; }
        ClaudeBodyTest.check(level.getBlockState(floor).is(Blocks.COBBLESTONE), "scene: no cobblestone stands in but " + level.getBlockState(floor) + "; " + end); ClaudeBodyTest.check(!end.contains("did not do") && end.contains("set cobblestone at " + xyz(floor)), "a block that stands in for another, told as: " + end);
        ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, "a wall torch and a stand-in, both in: " + end); return true;
    }

    /** Stage 2924: two digs refused for the same reason. Both have it, in words: the second read "no reason given" (the first one's line, taken for one left over), the first "doBreak line 1475". */
    private static boolean st2924(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56450, c, h, level, mock), a = o.offset(2, 0, 2), b = o.offset(2, 0, -2);
        if (t[0] == 20) { bed(level, a); bed(level, b); Perception.sawCell(c, level, a); Perception.sawCell(c, level, b); job(c, "both beds up", new Task.Break(a), new Task.Break(b)); }
        if (t[0] < 21) return true; String end = over(c, t, 20, 20); if (end == null) return true;
        for (BlockPos p : new BlockPos[] {a, b}) ClaudeBodyTest.check(end.contains("the dig at " + xyz(p) + ": it's a bed: you take none up"), "why the bed at " + xyz(p) + " stands, as told: " + end);
        ClaudeBodyTest.check(!end.contains("no reason given") && !end.contains(" line "), "told: " + end);
        ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, "two refusals, each with its reason: " + end); return true;
    }

    /** Stage 2925: a fight that breaks in after a dig that failed. It was told with the dig's reason ("the fight with the husk: doBreak line 1475") though he killed it. */
    private static boolean st2925(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56550, c, h, level, mock), a = o.offset(2, 0, 3);
        if (t[0] == 20) { bed(level, a); Perception.sawCell(c, level, a); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); job(c, "the bed up, and a wait", new Task.Break(a), new Task.Wait(100, false)); }
        if (t[0] < 21) return true;
        if (phase == 0 && c.tasks.stream().noneMatch(x -> x instanceof Task.Break) && !(c.currentTask instanceof Task.Break)) { ClaudeBodyTest.check(c.currentTask == null, "scene: the wait had begun already"); phase = 1; c.urgentAttacker = mob(level, EntityType.HUSK, o.offset(2, 0, 0), 2).getUUID(); return true; }
        String end = over(c, t, 20, 30); if (end == null) return true;
        ClaudeBodyTest.check(foe != null && !foe.isAlive(), "scene: the husk is alive; " + end); ClaudeBodyTest.check(!end.contains("the fight with"), "a husk he killed, told as: " + end); ClaudeBodyTest.check(end.contains("You killed the Husk"), "the kill isn't told: " + end);
        ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, "the kill told as his, the bed with its own reason: " + end); return true;
    }

    /** Stage 2926: a fight that came to nothing (a chicken up on a bare pillar) isn't told as done, and says how it stands; one he won says so. */
    private static boolean st2926(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56650, c, h, level, mock), top = o.offset(5, 7, 0);
        if (t[0] == 20) { bare(level, o); for (int y = 0; y < 7; y++) level.setBlock(o.offset(5, y, 0), Blocks.BEDROCK.defaultBlockState(), 2); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); mob(level, EntityType.CHICKEN, top, 4); }
        if (t[0] == 60) { ClaudeBodyTest.check(level.getEntity(foe.getUUID()) != null, "scene: the chicken isn't in the world yet"); job(c, "the chicken", new Task.Attack(foe.getUUID(), 100)); } // (in the tick it was put down the land there was still loading, and the fight was with nobody)
        if (t[0] < 61) return true; String end = over(c, t, 60, 40); if (end == null) return true;
        if (phase == 0) { ClaudeBodyTest.check(foe.isAlive(), "scene: the chicken is dead"); ClaudeBodyTest.check(end.contains("the fight with the chicken: ") && !end.contains("no reason given") && !end.contains("You killed"), "a fight that came to nothing, told as: " + end);
            foe.discard(); phase = 1; job(c, "the cow", new Task.Attack(mob(level, EntityType.COW, o.offset(-3, 0, 0), 2).getUUID(), 300)); return true; }
        ClaudeBodyTest.check(!foe.isAlive() && end.contains("You killed the Cow"), "the cow alive: " + foe.isAlive() + ", told: " + end);
        ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, "a fight lost and one won, each told: " + end); return true;
    }

    /** Stage 2930: a pickup that comes away without the thing (wool shut in stone, nothing on him to mine it) says what it left and why; it was told as done. */
    private static boolean st2930(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56750, c, h, level, mock), in = o.offset(5, 0, 0);
        if (t[0] == 20) { for (BlockPos q : BlockPos.betweenClosed(in.offset(-1, 0, -1), in.offset(1, 1, 1))) if (!q.equals(in)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
            ItemEntity e = new ItemEntity(level, in.getX() + 0.5, in.getY() + 0.1, in.getZ() + 0.5, new ItemStack(Items.WHITE_WOOL)); e.setDeltaMovement(0, 0, 0); level.addFreshEntity(e); }
        if (t[0] == 40) job(c, "that wool", new Task.Pickup(200));
        if (t[0] < 41) return true; String end = over(c, t, 40, 40); if (end == null) return true;
        ClaudeBodyTest.check(c.inventory.count(s -> s.is(Items.WHITE_WOOL)) == 0, "scene: he has it"); ClaudeBodyTest.check(end.contains("left lying: 1 white wool at " + xyz(in) + ", "), "a pickup that got nothing, told as: " + end);
        ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, "what it left, and why: " + end); return true;
    }

    /** Stage 2916: a climb stopped by what's over his head says how far he got and what that is, to him ("you", x y z), not to his log ("he", "NO_PATH"). */
    private static boolean st2916(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56850, c, h, level, mock), foot = o.offset(4, 0, 0), lid = foot.above(6);
        if (t[0] == 20) { for (int y = 0; y < 7; y++) { level.setBlock(foot.offset(1, y, 0), Blocks.STONE.defaultBlockState(), 2); if (y < 6) level.setBlock(foot.above(y), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST), 2); } level.setBlock(lid, Blocks.BEDROCK.defaultBlockState(), 2); c.teleportTo(foot.getX() + 0.5, foot.getY(), foot.getZ() + 0.5); }
        if (t[0] == 30) job(c, "up the ladder", new Task.GoTo(foot.above(9), 0.5));
        if (t[0] < 31) return true; String end = over(c, t, 30, 50); if (end == null) return true;
        ClaudeBodyTest.check(end.contains("the walk to " + xyz(foot.above(9)) + ": ") && end.contains("bedrock at " + xyz(lid) + " over your head"), "a climb stopped by the bedrock over him, told as: " + end);
        ClaudeBodyTest.check(!end.matches("(?s).*\\b(he|his|him|he's)\\b.*") && !end.matches("(?s).*[A-Z]+_[A-Z]+.*"), "told in his log's words: " + end);
        ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, "what stopped the climb: " + end); return true;
    }

    /** Stage 2917: his body drops his work (his health falling, by no mob): he's told why, not the line of code that did it. */
    private static boolean st2917(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56950, c, h, level, mock);
        if (t[0] == 20) job(c, "over there", new Task.GoTo(o.offset(-12, 0, 0), 1));
        if (t[0] == 30) { ClaudeBodyTest.check(c.currentTask instanceof Task.GoTo, "scene: he isn't walking"); c.hurt(level.damageSources().cactus(), 5f); c.work.healthFalling(); }
        if (t[0] < 31) return true; String end = over(c, t, 30, 20); if (end == null) return true;
        ClaudeBodyTest.check(end.startsWith("stopped before its end") && end.contains("your health was falling, ") && end.contains("hurt by cactus") && !end.contains(".java"), "his walk dropped by his body, told as: " + end);
        ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, "why his walk was dropped: " + end); return true;
    }

    /** Stage 2922: a part that breaks in his own body is told as a fault of the body; it counted as done. */
    private static boolean st2922(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 57050, c, h, level, mock);
        if (t[0] == 20) job(c, "a broken part", new Task.Smelt(null, null, 1));
        if (t[0] < 21) return true; String end = over(c, t, 20, 20); if (end == null) return true;
        ClaudeBodyTest.check(end.contains("1 of 1 parts did not do") && end.contains("in your own body went wrong"), "a part that threw, told as: " + end);
        ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, "a fault told as one: " + end); return true;
    }

    // ---- through his mind's own tools
    /** Stage 2931 (BUGS N23, 01:16:28 12-22: "over after 0.1 s. Your pack is as it was", the leggings his a moment later): a thing too fresh to pick up. `take` is over when he has it. With no room in his pack it says so before he sets off. */
    private static boolean st2931(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57150, c, h, level, mock), at = o.offset(2, 0, 0);
        if (t[0] == 20) phaseAt = -1;
        if (t[0] == 20) MindStages.lead(said -> said.contains("that wool") ? MindStages.call("a1", "take", "\"what\":\"white_wool\"") : said.contains("the other one") ? MindStages.call("b1", "take", "\"what\":\"white_wool\"") : "");
        if (t[0] == 39) wool(level, at, 80);
        if (t[0] == 40) ChatListener.respond(mock[0], "grab that wool", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        if (all.contains("{a1}") && phaseAt < 0) { ClaudeBodyTest.check(all.contains("Got 1 white_wool"), "the wool taken, told as: " + all); phaseAt = t[0];
            for (int i = 0; i < 36; i++) c.getInventory().items.set(i, new ItemStack(Items.COBBLESTONE, 64)); wool(level, at.south(2), 0); }
        if (phaseAt > 0 && t[0] == phaseAt + 20) ChatListener.respond(mock[0], "and the other one", false);
        if (all.contains("{b1")) { MindStages.rules(); ClaudeBodyTest.check(all.contains("your pack is full: no room for the 1 white_wool at "), "no room for it, told as: " + all); phaseAt = -1; MindStages.done(stage, t, c, level, o, "over once he had it; no room said at once"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 40, "not done in 40 s; " + c.currentTask + " " + c.tasks + "; told: " + all); return true;
    }
    private static int phaseAt = -1;
    /** Stage 3053 (dragon run 10:41:29 12-22: "Not done: your food is 17, as before", after three porkchops and a salmon in the middle of a fight): what he ate counts, though the hunger is back where it was when he's through. */
    private static boolean st3053(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 60750, c, h, level, mock);
        if (t[0] == 20) MindStages.lead(said -> said.contains("have a bite") ? MindStages.call("a1", "skill", "\"name\":\"eat\",\"for\":\"me\"") : "");
        if (t[0] == 38) { c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 2)); c.getFoodData().setFoodLevel(6); c.getFoodData().setSaturation(0); }
        if (t[0] == 40) ChatListener.respond(mock[0], "have a bite", false);
        if (t[0] < 41) return true; if (c.getInventory().countItem(Items.COOKED_BEEF) < 2 && c.getFoodData().getFoodLevel() > 6) { c.getFoodData().setFoodLevel(6); c.getFoodData().setSaturation(0); }
        String all = MindStages.api.all(); ClaudeBodyTest.check(t[0] < 40 + 20 * 30, "not over in 30 s: " + c.currentTask + " " + c.tasks + "; told: " + all); if (!all.contains("{a1}")) return true;
        int ate = 2 - c.getInventory().countItem(Items.COOKED_BEEF); String told = all.substring(all.indexOf("{a1}")); ClaudeBodyTest.check(ate > 0, "setup: he ate nothing: " + told); c.getFoodData().setFoodLevel(20); c.getInventory().clearContent();
        ClaudeBodyTest.check(!told.contains("Not done"), ate + " steak(s) eaten, and told as: " + told); MindStages.rules(); MindStages.done(stage, t, c, level, o, ate + " eaten, told as done"); return true;
    }
    private static int s3052Case, s3052At; private static BlockPos s3052Lay; private static ItemEntity s3052One; private static double s3052Near; private static String s3052Said;
    /**
     * Stage 3052 (dragon run 10:48:04.7-10:48:15.3 12-22, death 6): the blaze rod he was sent for in his pack, and `take` walked on for ten seconds to the cell it had lain in, among the blazes. A wool 12 off comes to him on the way (a stream, a mob's push; here by hand):
     * the job is over within a second and he goes no nearer to the bare cell. Then two, the nearer one coming to him: straight on to the other.
     */
    private static boolean st3052(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 60650, c, h, level, mock);
        if (t[0] == 20) { s3052Case = 0; s3052At = -1; s3052Said = ""; s3052Lay = o.offset(12, 0, 0); MindStages.lead(said -> said.contains("that wool") ? MindStages.call("a1", "take", "\"what\":\"white_wool\"") : said.contains("those two") ? MindStages.call("b1", "take", "\"what\":\"white_wool\"") : ""); }
        if (t[0] == 38) s3052One = lay(level, s3052Lay);
        if (t[0] == 40) ChatListener.respond(mock[0], "grab that wool", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(), id = s3052Case == 0 ? "a1" : "b1"; double off = Math.sqrt(c.distanceToSqr(s3052Lay.getX() + 0.5, s3052Lay.getY(), s3052Lay.getZ() + 0.5));
        if (s3052At < 0) { ClaudeBodyTest.check(!all.contains("{" + id + "}"), "setup: over before the wool came to him: " + all); ClaudeBodyTest.check(t[0] < 2000, "setup: never on his way to the wool, " + off + " off it; told: " + all);
            if (off < 9 && off > 5 && s3052One.isAlive()) { s3052One.setPos(c.position()); s3052One.setDeltaMovement(0, 0, 0); } if (!s3052One.isAlive()) { s3052At = t[0]; s3052Near = off; } return true; }
        int n = t[0] - s3052At; double least = s3052Near - 1.5; boolean over = all.contains("{" + id + "}"); String now = String.format("%.1f s after it was his, %.1f from where it had lain (%.1f as he got it), doing %s, queue %s", n / 20.0, off, s3052Near, c.currentTask, c.tasks);
        ClaudeBodyTest.check(off > least, "the wool in his pack and on to the bare cell" + (s3052Case == 0 ? "" : ", the other wool waiting") + ": " + now + "; told: " + all);
        ClaudeBodyTest.check(n < (s3052Case == 0 ? 20 : 20 * 8), "the wool in his pack, `take` still on: " + now + "; told: " + all);
        if (!over) return true; ClaudeBodyTest.check(all.substring(all.indexOf("{" + id + "}")).contains(s3052Case == 0 ? "Got 1 white_wool" : "Got 2 white_wool"), "told as: " + all); s3052Said += (s3052Said.isEmpty() ? "" : "; ") + now;
        if (s3052Case++ == 0) { s3052At = -1; c.getInventory().clearContent(); c.moveTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0, 0); s3052Lay = o.offset(10, 0, 0); s3052One = lay(level, s3052Lay); lay(level, o.offset(-3, 0, 12)); ChatListener.respond(mock[0], "and those two over there", false); return true; }
        MindStages.rules(); MindStages.done(stage, t, c, level, o, "over as soon as it was his: " + s3052Said); return true;
    }
    private static ItemEntity lay(ServerLevel level, BlockPos p) { wool(level, p, 0); return level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(p)).get(0); }
    private static void wool(ServerLevel level, BlockPos p, int delay) { ItemEntity e = new ItemEntity(level, p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5, new ItemStack(Items.WHITE_WOOL)); e.setDeltaMovement(0, 0, 0); e.setPickUpDelay(delay); level.addFreshEntity(e); }

    /** Stage 2919 (BUGS N18, 01:01:58 12-22 "what was that achievment"): `know` reads him an advancement as its screen does; a hidden one keeps its secret. */
    private static boolean st2919(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57250, c, h, level, mock);
        if (t[0] == 20) MindStages.lead(said -> said.contains("achievement") ? MindStages.call("a1", "know", "\"about\":\"Stone Age\"") + "," + MindStages.call("a3", "know", "\"about\":\"fish\"") + "," + MindStages.call("a4", "know", "\"about\":\"Ruby Rod\"") + "," + MindStages.call("a2", "know", "\"about\":\"How Did We Get Here?\"") : ""); if (t[0] == 20) com.claudemod.body.Body.test = true;
        if (t[0] == 40) ChatListener.respond(mock[0], "what was that achievement", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        if (all.contains("{a2}")) { MindStages.rules(); ClaudeBodyTest.check(all.contains("\"Stone Age\" is an advancement") && all.contains("Mine Stone with your new Pickaxe"), "Stone Age, told as: " + all);
            ClaudeBodyTest.check(all.contains("It's a hidden one") && !all.contains("every effect applied"), "a hidden one, told as: " + all);
            ClaudeBodyTest.check(all.contains("{a4} othermod:rod_ruby: an item") && all.contains("Others go by that name too: othermod:ruby_rod."), "of two ruby rods the one that can be made isn't told first: " + all);
            ClaudeBodyTest.check(!all.contains("by rod at open water"), "the old body's skills, told as his: " + all); com.claudemod.body.Body.test = false; MindStages.done(stage, t, c, level, o, "an advancement read to him, a hidden one kept, and of fish what the game says"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 20, "no answer in 20 s: " + all); return true;
    }

    /** Stage 2932 (AUDIT-2026-12-22-head-body 6 and 7): a new job right after `stop`. The walk his body lets go of was the last job's, and so was the last step: neither is held against this one. */
    private static boolean st2932(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57350, c, h, level, mock), rock = o.offset(2, 0, 2);
        if (t[0] == 10) { level.setBlock(rock, Blocks.DIRT.defaultBlockState(), 2); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 4)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("that dirt") ? MindStages.call("a1", "dig", "\"at\":[\"" + xyz(rock) + "\"]") : said.contains("{a1}") ? MindStages.call("b1", "go", "\"to\":\"" + xyz(o.offset(-14, 0, 0)) + "\"")
                : said.contains("put that down") ? MindStages.call("c1", "stop", "") + "," + MindStages.call("c2", "put", "\"what\":\"cobblestone\",\"count\":4,\"to\":\"ground\"") : "");
        if (t[0] == 40) { MindStages.mark = -1; ChatListener.respond(mock[0], "dig that dirt, then off to the edge", false); }
        if (t[0] < 41) return true; String all = MindStages.api.all();
        if (MindStages.mark < 0 && Job.on(c) != null && Job.on(c).what.startsWith("go ") && c.currentTask instanceof Task.GoTo) { MindStages.mark = t[0]; ClaudeBodyTest.check(c.lastStep == null, "on the walk, and his last step is still " + c.lastStep); ChatListener.respond(mock[0], "stop, put that down", false); }
        if (all.contains("{c2}")) { MindStages.rules(); String end = all.substring(all.lastIndexOf("{c2}")); ClaudeBodyTest.check(end.contains("It is over after") && !end.contains("dropped the walk"), "the job after the stop, told as: " + end); MindStages.done(stage, t, c, level, o, "the new job answers for itself only"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 40, "not done in 40 s; " + c.currentTask + " " + c.tasks + "; told: " + all); return true;
    }

    /** Stage 2569 (Blaze, 12-22): on a walk his mind sent him on, at 4 health with nothing to eat, three zombies after him and not on him yet, wading through knee-deep water: no cover goes up in it, he runs to his person. The reflex may break in; the walk goes on from there once it's over. */
    private static boolean st2569(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57750, c, h, level, mock), far = o.offset(-13, 0, -10);
        if (t[0] == 10) for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -3, -16), o.offset(16, 0, 16))) level.setBlock(q, (q.getY() < o.getY() || Math.abs(q.getX() - o.getX()) == 16 || Math.abs(q.getZ() - o.getZ()) == 16 ? Blocks.BEDROCK : Blocks.WATER).defaultBlockState(), 2 | 16);
        if (t[0] == 20) { MindStages.mark = -1; MindStages.lead(said -> said.contains("off to the corner") ? MindStages.call("a1", "go", "\"to\":\"" + xyz(far) + "\"") : ""); }
        if (t[0] == 40) { c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 8)); ChatListener.respond(mock[0], "off to the corner", false); }
        if (t[0] < 41) return true; String all = MindStages.api.all(); Job j = Job.last(c);
        if (phaseAt2569 < 0 && j != null && j.ended < 0 && c.currentTask instanceof Task.GoTo) { phaseAt2569 = t[0]; c.setHealth(4); c.getFoodData().setFoodLevel(16); c.getFoodData().setSaturation(0); c.work.desperateTick = -100000;
            for (int i = 0; i < 3; i++) { Mob z = mob(level, EntityType.ZOMBIE, o.offset(-15, 0, 1 + 3 * i), 20); z.setNoAi(true); /* (seen, not on him yet: with one close his retreat has it, and that keeps the walk) */ z.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); z.setTarget(c); MindStages.foes.add(z); } }
        if (phaseAt2569 > 0 && (t[0] - phaseAt2569) % 8 == 0) for (Mob m : MindStages.foes) m.playAmbientSound();
        if (MindStages.mark < 0 && c.lastSkillLine != null && c.lastSkillLine.contains("went to them")) MindStages.mark = t[0];
        if (MindStages.mark > 0 && t[0] > MindStages.mark + 10 && c.distanceTo(mock[0]) < 6) { for (Mob m : MindStages.foes) m.discard(); MindStages.foes.clear(); c.setHealth(20); }
        if (MindStages.mark < 0 ? phaseAt2569 < 0 || t[0] < phaseAt2569 + 20 * 15 : j.ended < 0 && t[0] < MindStages.mark + 20 * 40) return true;
        int off = (int) Math.sqrt(c.blockPosition().distSqr(far)); String how = off + " off the spot, " + (t[0] - MindStages.mark) / 20 + " s after his run to them; " + (j == null ? "no job" : j.result) + "; " + c.currentTask + " " + c.tasks; int m0 = MindStages.mark; phaseAt2569 = -1;
        ClaudeBodyTest.check(m0 > 0, "scene: never ran to them, " + c.lastSkillLine + "; " + how + "; told: " + all); ClaudeBodyTest.check(off <= 2, "his run to them took the walk his mind gave him: " + how); MindStages.done(stage, t, c, level, o, "on with the walk after his run to them: " + how); return true;
    }
    private static int phaseAt2569 = -1;

    /** Stage 2921 (AUDIT row 16): no cover to be had (a creeper by him). He's told it failed, where it said "done". */
    private static boolean st2921(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57450, c, h, level, mock);
        if (t[0] == 10) { c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); MindStages.foes.add(mob(level, EntityType.CREEPER, o.offset(6, 0, 0), 20)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("take cover") ? MindStages.call("a1", "skill", "\"name\":\"shelter\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "take cover", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        if (all.contains("{a1}")) { MindStages.rules(); ClaudeBodyTest.check(all.contains("failed: no cover right now: a creeper within 8"), "no cover to be had, told as: " + all); MindStages.done(stage, t, c, level, o, "no cover, told as no cover"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 20, "no answer in 20 s; " + c.currentTask + "; told: " + all); return true;
    }

    // ---- what he broke of theirs on his way (Broken)
    private static final BlockState PLANKS = Blocks.OAK_PLANKS.defaultBlockState();
    /** A bedrock passage 8 long, a plank wall of theirs across its middle: the only way. */
    private static BlockPos[] passage(ServerLevel level, BlockPos o, ServerPlayer them) {
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, -1, -1), o.offset(9, 2, 1))) level.setBlock(q, (q.getY() == o.getY() || q.getY() == o.getY() + 1) && q.getZ() == o.getZ() && q.getX() >= o.getX() && q.getX() <= o.getX() + 8 ? Blocks.AIR.defaultBlockState() : Blocks.BEDROCK.defaultBlockState(), 2);
        BlockPos[] wall = {o.offset(4, 0, 0), o.offset(4, 1, 0)}; for (BlockPos q : wall) { level.setBlock(q, PLANKS, 2); if (them != null) com.claudemod.entity.life.Owners.put(them, level, q); } return wall;
    }
    private static void clear(ServerLevel level, BlockPos o) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, 0, -1), o.offset(9, 2, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); }
    private static String after(String all, String mark) { int i = all.lastIndexOf(mark); return i < 0 ? "" : all.substring(i); }

    /** Stage 2933 (BUGS N32, 01:42:35 12-22: two blocks of the Guild's roof, "3 of 89 parts missed, the last: the cobblestone_slab to go down"): his way goes through their wall, his pack full. The end says first what he broke, whose, what isn't back and why; his look at himself shows it till he has put it back, by his own call. */
    private static boolean st2933(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57550, c, h, level, mock), low = o.offset(4, 0, 0), top = low.above(); String who = mock[0] == null ? "" : mock[0].getGameProfile().getName();
        if (t[0] == 12) { passage(level, o, mock[0]); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); }
        if (t[0] == 21) { /* (his mind leads: the old head threw a stack of it away for room) */ c.getInventory().clearContent(); for (int i = 0; i < 36; i++) c.getInventory().items.set(i, i == 0 ? new ItemStack(Items.IRON_AXE) : i == 1 ? new ItemStack(Items.IRON_PICKAXE) : new ItemStack(Items.FLINT, 64)); }
        if (t[0] == 20) { phaseAt = -1; MindStages.lead(said -> said.contains("other end") ? MindStages.call("a1", "go", "\"to\":\"" + xyz(o.offset(8, 0, 0)) + "\",\"permission\":\"" + THROUGH + "\"") : said.contains("{a1}") ? MindStages.call("b1", "look", "\"at\":\"me\"")
                : said.contains("put the wall back") ? MindStages.call("c1", "place", "\"at\":\"" + xyz(low) + "\",\"item\":\"oak_planks\"") + "," + MindStages.call("c2", "place", "\"at\":\"" + xyz(top) + "\",\"item\":\"oak_planks\"") : said.contains("{c2}") ? MindStages.call("d1", "look", "\"at\":\"me\"") : ""); }
        if (t[0] == 40) ChatListener.respond(mock[0], THROUGH, false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        if (phaseAt < 0 && all.contains("{b1}")) {
            ClaudeBodyTest.check(level.getBlockState(low).isAir() && level.getBlockState(top).isAir(), "scene: their wall isn't open"); String end = after(all.substring(0, all.lastIndexOf("{b1}")), "{a1}"), me = after(all, "{b1}");
            ClaudeBodyTest.check(end.contains("On the way you broke through blocks that are " + who + "'s: ") && end.contains("oak_planks at " + xyz(low)) && end.contains("oak_planks at " + xyz(top)), "their wall, broken by him, told as: " + end);
            ClaudeBodyTest.check(end.contains("Not back: oak_planks at ") && end.contains("there's no room for it in your pack") && !end.contains("did not do what they were for"), "why it isn't back, told as: " + end);
            ClaudeBodyTest.check(me.contains("Broken by you on your way and still open: ") && me.contains(xyz(low)) && me.contains(xyz(top)), "his look at himself: " + me);
            phaseAt = t[0]; for (int i = 2; i < 36; i++) c.getInventory().items.set(i, ItemStack.EMPTY); c.getInventory().add(new ItemStack(Items.OAK_PLANKS, 2)); }
        if (phaseAt > 0 && t[0] == phaseAt + 20) ChatListener.respond(mock[0], "put the wall back", false);
        if (all.contains("{d1}")) { MindStages.rules(); ClaudeBodyTest.check(level.getBlockState(low).is(Blocks.OAK_PLANKS) && level.getBlockState(top).is(Blocks.OAK_PLANKS), "scene: the wall isn't back: " + after(all, "{c1}"));
            ClaudeBodyTest.check(!after(all, "{d1}").contains("still open"), "back, and his look at himself still has it: " + after(all, "{d1}")); clear(level, o); MindStages.done(stage, t, c, level, o, "their wall broken and why it isn't back told first, shown till he put it back"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 90, "not done in 90 s; " + c.currentTask + " " + c.tasks + "; told: " + all); return true;
    }

    /** Stage 2934 (BUGS N32, 01:43:26 12-22: he stopped the job to answer, and the put-back was gone with it): stopped with their wall open. The stop's end says so, once; his look at himself keeps it; nothing sends him back to it. */
    private static boolean st2934(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57650, c, h, level, mock), low = o.offset(4, 0, 0), top = low.above(); String who = mock[0] == null ? "" : mock[0].getGameProfile().getName();
        if (t[0] == 12) { passage(level, o, mock[0]); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.getInventory().add(new ItemStack(Items.IRON_AXE)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); }
        if (t[0] == 20) { phaseAt = -1; MindStages.mark = -1; MindStages.lead(said -> said.contains("other end") ? MindStages.call("a1", "go", "\"to\":\"" + xyz(o.offset(8, 0, 0)) + "\",\"permission\":\"" + THROUGH + "\"") : said.contains("hold on") ? MindStages.call("b1", "stop", "") : said.contains("how are you") ? MindStages.call("c1", "look", "\"at\":\"me\"") : ""); }
        if (t[0] == 40) ChatListener.respond(mock[0], THROUGH, false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); boolean open = level.getBlockState(low).isAir() || level.getBlockState(top).isAir();
        if (MindStages.mark < 0 && open) { MindStages.mark = t[0]; ChatListener.respond(mock[0], "hold on", false); }
        if (phaseAt < 0 && all.contains("{b1}")) { phaseAt = t[0]; ClaudeBodyTest.check(open, "scene: the wall was shut again before he stopped"); }
        if (phaseAt > 0 && t[0] == phaseAt + 200) { ClaudeBodyTest.check(open && Job.on(c) == null && com.claudemod.director.ClaudeLife.handsFree(c), "10 s after his stop, by nobody's call: the wall open " + open + ", on " + c.currentTask + " " + c.tasks); ChatListener.respond(mock[0], "how are you", false); }
        if (all.contains("{c1}")) { MindStages.rules(); String told = "On the way you broke through blocks that are " + who + "'s: oak_planks at "; int at = all.indexOf(told, all.indexOf("{b1}") < 0 ? 0 : Math.min(all.indexOf("{b1}"), all.lastIndexOf("{a1}")));
            ClaudeBodyTest.check(at >= 0 && all.substring(at).contains("Not back: oak_planks at "), "stopped with their wall open, told as: " + all); ClaudeBodyTest.check(all.indexOf(told, at + 1) < 0, "told more than once: " + all);
            ClaudeBodyTest.check(after(all, "{c1}").contains("Broken by you on your way and still open: oak_planks at "), "his look at himself: " + after(all, "{c1}")); clear(level, o); MindStages.done(stage, t, c, level, o, "stopped with their wall open: told once, kept in his look at himself, left to him"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 60, "not done in 60 s; " + c.currentTask + " " + c.tasks + "; told: " + all); return true;
    }

    /** Stage 2929 (BUGS N35: "morning, where u at" with them three blocks off): the morning says who is on and where, as he sees it. */
    private static boolean st2929(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57750, c, h, level, mock);
        if (t[0] == 20) { MindStages.lead(said -> ""); level.setDayTime(18000); }
        if (t[0] == 80) level.setDayTime(24000);
        if (t[0] < 81) return true; String all = MindStages.api.all();
        if (all.contains("It's morning.")) { level.setDayTime(1000); MindStages.rules(); ClaudeBodyTest.check(all.contains("It's morning. " + mock[0].getGameProfile().getName() + ": "), "the morning, told as: " + after(all, "It's morning.")); MindStages.done(stage, t, c, level, o, "who is there with the morning: " + after(all, "It's morning.").lines().findFirst().orElse("")); return true; }
        ClaudeBodyTest.check(t[0] < 80 + 20 * 10, "no word of the morning in 10 s: " + all); return true;
    }

    // ---- what he did is measured, and so is whether it's done (Broken, Asked)

    /** Stage 2935 (the user, 12-22 01:50: "this is more of a root cause thing. body issue?"): something in his body breaks a plank of a building, puts a stone down and pours water in the middle of a walk, with no word of it. The walk's end has all three: what isn't his first, then what's gone and what stands there now. The stone, and one his body put down before any job (audit 3: 60 of 80 were left over from covers), are told as put down only for now: once, then in his look at himself till he digs them up. */
    private static boolean st2935(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57850, c, h, level, mock), plank = o.offset(-6, 0, 3), set = o.offset(-6, 0, -3), pre = o.offset(3, 0, -3), pit = o.offset(1, -1, 0); var pieces = com.claudemod.director.Structures.testPieces();
        if (t[0] == 10) { pieces.removeIf(p -> p.id().equals("guild_hall")); pieces.add(new com.claudemod.director.Structures.Piece("guild_hall", new net.minecraft.world.level.levelgen.structure.BoundingBox(plank.getX() - 1, plank.getY(), plank.getZ() - 1, plank.getX() + 1, plank.getY() + 2, plank.getZ() + 1)));
            level.setBlock(plank, PLANKS, 2); for (Direction d : Direction.values()) if (d != Direction.UP) level.setBlock(pit.relative(d), Blocks.STONE.defaultBlockState(), 2); level.setBlock(pit, Blocks.AIR.defaultBlockState(), 2); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 4)); c.getInventory().add(new ItemStack(Items.WATER_BUCKET)); }
        if (t[0] == 20) { phaseAt = -1; MindStages.lead(said -> said.contains("over there") ? MindStages.call("a1", "go", "\"to\":\"" + xyz(o.offset(-6, 0, 0)) + "\"") : said.contains("{a1}") ? MindStages.call("b1", "look", "\"at\":\"me\"") + "," + MindStages.call("b2", "dig", "\"at\":[\"" + xyz(set) + "\",\"" + xyz(pre) + "\"]") : said.contains("{b2}") ? MindStages.call("d1", "look", "\"at\":\"me\"") : ""); }
        if (t[0] == 22) c.tasks.add(new Task.Place(pre, Items.COBBLESTONE));
        if (t[0] == 100) { ClaudeBodyTest.check(level.getBlockState(pre).is(Blocks.COBBLESTONE) && TempLedger.has(c, pre), "scene: no stone of his on the list at " + xyz(pre) + ": " + level.getBlockState(pre)); ChatListener.respond(mock[0], "go over there", false); }
        if (t[0] < 101) return true; String all = MindStages.api.all();
        if (phaseAt < 0 && Job.on(c) != null) { phaseAt = t[0]; c.hold(s -> s.is(Items.WATER_BUCKET)); c.getLookControl().faceNow(net.minecraft.world.phys.Vec3.atBottomCenterOf(pit)); c.useHeld(); ClaudeBodyTest.check(level.getBlockState(pit).is(Blocks.WATER), "scene: the water isn't in the pit: " + level.getBlockState(pit)); c.setAirSupply(c.getMaxAirSupply() - 40); c.tasks.add(new Task.Break(plank)); /* (short of air: a reflex asks nobody, and is told of after) */ c.tasks.add(new Task.Place(set, Items.COBBLESTONE)); }
        if (all.contains("{d1}")) { MindStages.rules(); String end = after(all.substring(0, all.lastIndexOf("{b1}")), "{a1}"), me = after(all.substring(0, all.lastIndexOf("{b2}")), "{b1}"), dug = after(all.substring(0, all.lastIndexOf("{d1}")), "{b2}"), me2 = after(all, "{d1}"), low = "Put down by you only for now and still standing: "; pieces.removeIf(p -> p.id().equals("guild_hall")); ClaudeBodyTest.check(level.getBlockState(plank).isAir(), "scene: the plank " + level.getBlockState(plank));
            ClaudeBodyTest.check(end.contains("On the way you broke through a building that isn't yours: oak_planks at " + xyz(plank) + ". Not back: "), "a plank out of a building, told as: " + end);
            ClaudeBodyTest.check(end.contains("Changed by your hand: 1 oak_planks (at " + xyz(plank) + ") gone; 1 water (at " + xyz(pit) + ") set."), "what he changed, told as: " + end);
            ClaudeBodyTest.check(end.contains(low + "2 cobblestone as a step (") && end.contains(xyz(set)) && end.contains(xyz(pre)), "two stones he put down for now, told as: " + end); ClaudeBodyTest.check(me.contains(low + "2 cobblestone as a step; the nearest "), "his look at himself with them standing: " + me);
            ClaudeBodyTest.check(!dug.contains(low) && !me2.contains(low) && level.getBlockState(set).isAir() && level.getBlockState(pre).isAir(), "both dug up, told as: " + dug + " | " + me2);
            MindStages.done(stage, t, c, level, o, "a plank, a stone and water, none of them reported by what did it, all told: " + end.lines().findFirst().orElse("")); return true; }
        ClaudeBodyTest.check(t[0] < 100 + 20 * 60, "not done in 60 s; " + c.currentTask + " " + c.tasks + "; told: " + all); return true;
    }

    /** The line that lets him through their wall, said in chat and put in his call word for word. */
    private static final String THROUGH = "go to the other end, you can go through my wall";
    private static String go(String id, BlockPos to, String more) { return MindStages.call(id, "go", "\"to\":\"" + xyz(to) + "\"" + more); }
    private static String end(String all, String id) { int i = all.indexOf("{" + id + "}"); if (i < 0) return ""; int n = all.indexOf("{", i + 1); return n < 0 ? all.substring(i) : all.substring(i, n); }

    /** Stage 2693 (audit 12-22, 2; the Guild's roof 01:42:35: a walk his body took through a building, his mind told after): the only way goes through a wall of a building no list of ours names. The walk stops with the wall whole and asks, with whose it is and what it costs. The same call again goes through that wall; a second one that came since is asked about first. Another walk through the same wall is asked again. */
    private static boolean st2693(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58150, c, h, level, mock), low = o.offset(4, 0, 0), top = low.above(), low2 = o.offset(6, 0, 0), top2 = low2.above(), far = o.offset(8, 0, 0); var pieces = com.claudemod.director.Structures.testPieces();
        if (t[0] == 12) { passage(level, o, null); pieces.removeIf(p -> p.id().equals("guild_hall")); pieces.add(new com.claudemod.director.Structures.Piece("guild_hall", new net.minecraft.world.level.levelgen.structure.BoundingBox(o.getX() + 3, o.getY(), o.getZ() - 1, o.getX() + 7, o.getY() + 2, o.getZ() + 1)));
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.getInventory().add(new ItemStack(Items.IRON_AXE)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); }
        if (t[0] == 20) { phaseAt = 0; MindStages.lead(said -> said.contains("other end") ? go("a1", far, "") : said.contains("carry on") ? go("b1", far, "") : said.contains("yes, both") ? go("c1", far, "") : said.contains("back here") ? go("d1", o, "") : ""); }
        if (t[0] == 40) ChatListener.respond(mock[0], "go to the other end", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); boolean one = level.getBlockState(low).is(Blocks.OAK_PLANKS) && level.getBlockState(top).is(Blocks.OAK_PLANKS), two = level.getBlockState(low2).is(Blocks.OAK_PLANKS) && level.getBlockState(top2).is(Blocks.OAK_PLANKS);
        if (phaseAt == 0) { ClaudeBodyTest.check(one, "a wall of a building broken by a walk that never named it, and nobody asked: " + all); String a = end(all, "a1"); if (a.contains("Job ") && Job.on(c) == null) { phaseAt = 1;
            ClaudeBodyTest.check(a.contains("something is in the way that isn't yours and that this call didn't name: oak_planks at ") && a.contains(xyz(low)) && a.contains(xyz(top)) && a.contains("(part of a building). Nothing of it is broken. Through it: ") && a.contains(" of digging"), "a building in the way, told as: " + a);
            ClaudeBodyTest.check(a.contains("each goes back in behind you") && a.contains("you didn't find another way") && !a.contains("only way") && a.contains("The same call again goes through"), "what each way costs, told as: " + a);
            level.setBlock(low2, PLANKS, 2); level.setBlock(top2, PLANKS, 2); ChatListener.respond(mock[0], "carry on", false); } }
        else if (phaseAt == 1) { ClaudeBodyTest.check(two, "the second wall broken unasked, on a yes to the first: " + all); String b = end(all, "b1"); if (b.contains("Job ") && Job.on(c) == null) { phaseAt = 2;
            ClaudeBodyTest.check(b.contains("something is in the way") && b.contains(xyz(low2)) && b.contains(xyz(top2)) && !b.contains("oak_planks at " + xyz(low) + ",") && !b.contains(xyz(top)), "a wall that came since, told as: " + b); ChatListener.respond(mock[0], "yes, both", false); } }
        else if (phaseAt == 2) { String e = end(all, "c1"); if (e.contains("Job ") && Job.on(c) == null) { phaseAt = 3;
            ClaudeBodyTest.check(!e.contains("something is in the way") && c.blockPosition().closerThan(far, 2) && e.contains("On the way you broke through a building that isn't yours: "), "the same call a third time, a yes to both walls: he's at " + xyz(c.blockPosition()) + ", told as: " + e);
            for (BlockPos q : new BlockPos[] {low, top, low2, top2}) level.setBlock(q, PLANKS, 2); ChatListener.respond(mock[0], "come back here", false); } }
        else { ClaudeBodyTest.check(one && two, "another walk through it, on a yes to the last one: " + all); String d = end(all, "d1"); if (d.contains("Job ") && Job.on(c) == null) { MindStages.rules(); pieces.removeIf(p -> p.id().equals("guild_hall"));
            ClaudeBodyTest.check(d.contains("something is in the way") && d.contains(xyz(low)) && d.contains(xyz(low2)), "another walk through the same walls, told as: " + d); clear(level, o); MindStages.done(stage, t, c, level, o, "a building in the way: asked first, the same call a yes to what was named and for that walk alone; " + end(all, "a1")); return true; } }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 90, "not done in 90 s, at step " + phaseAt + "; " + c.currentTask + " " + c.tasks + "; told: " + all); return true;
    }

    /** Stage 2695 (audit 12-22, 2): the only way goes through a wall somebody put there. It stops and asks, with whose it is; the same call again is no yes for what is theirs; with their own line it goes through. */
    private static boolean st2695(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58250, c, h, level, mock), low = o.offset(4, 0, 0), top = low.above(), far = o.offset(8, 0, 0); String who = mock[0] == null ? "" : mock[0].getGameProfile().getName();
        if (t[0] == 12) { passage(level, o, mock[0]); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.getInventory().add(new ItemStack(Items.IRON_AXE)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); }
        if (t[0] == 20) { phaseAt = 0; MindStages.lead(said -> said.contains("through my wall") ? go("c1", far, ",\"permission\":\"" + THROUGH + "\"") : said.contains("get over there") ? go("a1", far, "") : said.contains("{a1}") ? go("b1", far, "") : ""); }
        if (t[0] == 40) ChatListener.respond(mock[0], "get over there", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); boolean whole = level.getBlockState(low).is(Blocks.OAK_PLANKS) && level.getBlockState(top).is(Blocks.OAK_PLANKS);
        if (phaseAt == 0) { ClaudeBodyTest.check(whole, "their wall broken by a walk that never named it, without their word: " + all); String a = end(all, "a1"), b = end(all, "b1"); if (b.contains("Job ") && Job.on(c) == null) { phaseAt = 1;
            for (String e : new String[] {a, b}) ClaudeBodyTest.check(e.contains("something is in the way that isn't yours") && e.contains("(" + who + "'s). Nothing of it is broken.") && e.contains("only on their word") && e.contains("`permission`") && !e.contains("The same call again goes through"), "their wall in the way, told as: " + e);
            ChatListener.respond(mock[0], THROUGH, false); } }
        else { String e = end(all, "c1"); if (e.contains("Job ") && Job.on(c) == null) { MindStages.rules();
            ClaudeBodyTest.check(!e.contains("something is in the way") && c.blockPosition().closerThan(far, 2) && e.contains("On the way you broke through blocks that are " + who + "'s: "), "with their word: he's at " + xyz(c.blockPosition()) + ", told as: " + e); clear(level, o); MindStages.done(stage, t, c, level, o, "their wall in the way: asked first, only their own line opens it; " + end(all, "a1")); return true; } }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 90, "not done in 90 s, at step " + phaseAt + "; " + c.currentTask + " " + c.tasks + "; told: " + all); return true;
    }

    /** Stage 2699 (BUGS G5, 02:27:26 12-22: "wanna continue that", his mind called strip_mine, "kit first (missing 29 coal)", 101 s at a tree till they told him to stop): short of coal, a tree six blocks off. He digs, the tree stands, and he hears what he set out short of as he starts. */
    private static boolean st2699(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58350, c, h, level, mock), tree = o.offset(6, 0, 0);
        if (t[0] == 12) { for (int y = 0; y < 5; y++) level.setBlock(tree.above(y), Blocks.OAK_LOG.defaultBlockState(), 3); for (BlockPos q : BlockPos.betweenClosed(tree.offset(-1, 4, -1), tree.offset(1, 5, 1))) if (level.getBlockState(q).isAir()) level.setBlock(q, Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true), 3);
            c.getInventory().clearContent(); for (ItemStack i : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_AXE), new ItemStack(Items.STONE_SWORD), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.COAL, 3), new ItemStack(Items.TORCH, 9), new ItemStack(Items.COOKED_BEEF, 20), new ItemStack(Items.COBBLESTONE, 16)}) c.getInventory().add(i); }
        if (t[0] == 20) { phaseAt = -1; MindStages.lead(said -> said.contains("continue that") ? MindStages.call("a1", "skill", "\"name\":\"strip_mine\",\"target\":\"iron\"") : said.contains("that's enough") ? MindStages.call("b1", "stop", "") : ""); }
        if (t[0] == 40) ChatListener.respond(mock[0], "wanna continue that", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); int logs = 0, dug = 0; for (int y = 0; y < 5; y++) if (level.getBlockState(tree.above(y)).is(Blocks.OAK_LOG)) logs++;
        ClaudeBodyTest.check(logs == 5, "asked to mine, he's at the tree (" + (5 - logs) + " logs down, " + (t[0] - 40) / 20 + " s on); " + c.currentTask + " " + c.tasks + " " + c.skillQueue + "; told: " + all);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -3, -16), o.offset(16, -1, 16))) if (level.getBlockState(q).isAir()) dug++;
        if (phaseAt < 0 && dug >= 2) { phaseAt = t[0]; ClaudeBodyTest.check(all.contains("[body] You start on strip_mine with what's on you: ") && all.contains("Short of what your body packs for a trip like that: ") && all.contains(" coal"), "digging, and nothing said of what he's short of: " + all); ChatListener.respond(mock[0], "that's enough", false); }
        if (all.contains("{b1}") && Job.on(c) == null) { MindStages.rules(); ClaudeBodyTest.check(MindStages.api.heard.stream().allMatch(x -> x.indexOf("[body] You start on") == x.lastIndexOf("[body] You start on")), "told more than once: " + all); /* (each request says again what he hasn't answered) */
            for (BlockPos q : BlockPos.betweenClosed(tree.offset(-1, 0, -1), tree.offset(1, 5, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); MindStages.done(stage, t, c, level, o, "asked to mine, he mined, " + (phaseAt - 40) / 20 + " s on, short of coal and told so"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 30 || phaseAt > 0 && t[0] < phaseAt + 200, "nothing dug in 30 s; " + c.currentTask + " " + c.tasks + " " + c.skillQueue + "; told: " + all); return true;
    }

    // ---- what else his body used to do first (G5's other errands): told, not done

    private static net.minecraft.world.entity.Mob foe(ServerLevel level, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> kind, BlockPos at) {
        var m = kind.create(level); m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0); m.setNoAi(true); m.setPersistenceRequired(); m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET)); level.addFreshEntity(m); MindStages.foes.add(m); return m;
    }
    private static boolean queued(ClaudeEntity c, String... skills) { for (String s : skills) if (c.skillQueue.stream().anyMatch(x -> x.skill().equals(s)) || c.lastStep != null && c.lastStep.skill().equals(s)) return true; return false; }
    private static String doing(ClaudeEntity c) { return c.lastSkillLine + "; " + c.currentTask + " " + c.tasks + " " + c.skillQueue; }

    /** Stage 2115: iron in his sight, two zombies heard behind the rock by it, 10 health. His mind calls strip_mine: no box to heal in first, that is told, and he goes on with it. */
    private static boolean st2115(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58550, c, h, level, mock), ore = o.offset(8, 1, 0);
        if (t[0] == 12) { for (BlockPos q : BlockPos.betweenClosed(o.offset(8, 0, -3), o.offset(13, 3, 3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); level.setBlock(ore, Blocks.IRON_ORE.defaultBlockState(), 2); for (BlockPos q : BlockPos.betweenClosed(o.offset(10, 0, -1), o.offset(11, 1, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            c.getInventory().clearContent(); for (ItemStack i : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE, 1), new ItemStack(Items.COOKED_BEEF, 20), new ItemStack(Items.COBBLESTONE, 40)}) c.getInventory().add(i); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); }
        if (t[0] == 20) { phaseAt = -1; for (int z = -1; z <= 1; z += 2) foe(level, net.minecraft.world.entity.EntityType.ZOMBIE, o.offset(10, 0, z)); MindStages.lead(said -> said.contains("some iron") ? MindStages.call("a1", "skill", "\"name\":\"strip_mine\",\"target\":\"iron\",\"count\":1") : said.contains("that's enough") ? MindStages.call("b1", "stop", "") : ""); }
        if (t[0] >= 20 && t[0] <= 41) c.setHealth(10); if (t[0] >= 20 && t[0] % 10 == 0) for (var m : MindStages.foes) com.claudemod.entity.life.Perception.noteHeardTest(c, m);
        if (t[0] == 40) ChatListener.respond(mock[0], "get some iron", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        ClaudeBodyTest.check(!queued(c, "shelter"), "asked for iron, he's off to heal in a box first: " + doing(c) + "; told: " + all);
        if (phaseAt < 0 && t[0] >= 40 + 20 * 12) { phaseAt = t[0]; ClaudeBodyTest.check(all.contains("by your body's sums heal first") && all.contains("isn't done first unless you call for it"), "at 10 health by two zombies, and nothing said of it: " + doing(c) + "; told: " + all); ChatListener.respond(mock[0], "that's enough", false); }
        if (all.contains("{b1}") && Job.on(c) == null) { MindStages.rules(); ClaudeBodyTest.check(MindStages.api.heard.stream().allMatch(x -> x.indexOf("heal first") == x.lastIndexOf("heal first")), "told more than once: " + all); String got = doing(c); boolean mined = !level.getBlockState(ore).is(Blocks.IRON_ORE);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(8, 0, -3), o.offset(13, 3, 3))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, ItemStack.EMPTY); MindStages.done(stage, t, c, level, o, "at 10 health he went for it (the ore " + (mined ? "mined" : "still there, " + got) + ") and heard what healing first is worth"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 30, "not over in 30 s: " + doing(c) + "; told: " + all); return true;
    }

    /** Stage 2120: his pile 12 off at night, nothing to fight with on him, stone and sticks for a sword. His mind calls recover_drops: straight to the pile, and told what a sword would take. */
    private static boolean st2120(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58650, c, h, level, mock), pile = o.offset(12, 0, 0);
        if (t[0] == 12) { level.setDayTime(18000); c.getInventory().clearContent(); for (ItemStack i : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 8), new ItemStack(Items.STICK, 4), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.COOKED_BEEF, 6)}) c.getInventory().add(i); }
        if (t[0] == 20) { phaseAt = -1; MindStages.lead(said -> said.contains("your stuff") ? MindStages.call("a1", "skill", "\"name\":\"recover_drops\"") : ""); }
        if (t[0] >= 60 && phaseAt < 0 && c.tickCount % 100 == 50) { phaseAt = t[0]; /* (right after DeathLog.tick's own look, which sends him to a pile by itself: BODY-VS-MIND) */ c.teleportTo(pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5); for (ItemStack s : new ItemStack[] {new ItemStack(Items.ENDER_PEARL, 13), new ItemStack(Items.DIAMOND_CHESTPLATE)}) { var it = new net.minecraft.world.entity.item.ItemEntity(level, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, s); it.setDeltaMovement(0, 0, 0); it.setPickUpDelay(60); level.addFreshEntity(it); }
            com.claudemod.director.ClaudeLife.markOwnDrops(c); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); Watchdog.teleported(c); ClaudeBodyTest.check(com.claudemod.entity.life.DeathLog.next(c, "overworld") != null, "scene: the pile isn't on his list");
            ChatListener.respond(mock[0], "go get your stuff", false); return true; }
        if (t[0] < 21 || phaseAt < 0) return true; String all = MindStages.api.all();
        ClaudeBodyTest.check(!queued(c, "craft", "obtain") && c.inventory.count(s -> s.is(Items.STONE_SWORD)) == 0, "asked for his things, he's making a sword first: " + doing(c) + "; told: " + all);
        if (all.contains("{a1} Job ") && Job.on(c) == null) { MindStages.rules(); int pearls = c.inventory.count(s -> s.is(Items.ENDER_PEARL)); com.claudemod.entity.life.DeathLog.reset(c); level.setDayTime(1000);
            ClaudeBodyTest.check(pearls == 13, "his pile: " + pearls + " of 13 pearls on him; told: " + all); ClaudeBodyTest.check(all.contains("You've no proper weapon on you; a stone sword is ~") && all.contains("isn't done first unless you call for it"), "no weapon on him, and nothing said of it: " + all);
            MindStages.done(stage, t, c, level, o, "straight to his pile, back in " + (t[0] - phaseAt) / 20 + " s, told of the sword"); return true; }
        ClaudeBodyTest.check(t[0] < phaseAt + 20 * 30, "not over in 30 s: " + doing(c) + "; told: " + all); return true;
    }

    /** Stage 2565: night, an enderman in his sight, no meal on him. His mind calls ender_pearls: he fights it, and hears what his body would have seen to first. */
    private static boolean st2565(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58750, c, h, level, mock);
        if (t[0] == 12) { level.setDayTime(18000); com.claudemod.entity.life.HuntPatrol.forgetReadied(c); c.getInventory().clearContent(); for (ItemStack i : new ItemStack[] {new ItemStack(Items.STONE_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 20)}) c.getInventory().add(i); }
        if (t[0] == 20) { foe(level, net.minecraft.world.entity.EntityType.ENDERMAN, o.offset(9, 0, 2)); MindStages.lead(said -> said.contains("some pearls") ? MindStages.call("a1", "skill", "\"name\":\"ender_pearls\",\"count\":2") : said.contains("that's enough") ? MindStages.call("b1", "stop", "") : ""); phaseAt = -1; }
        if (t[0] == 40) ChatListener.respond(mock[0], "get us some pearls", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); var em = MindStages.foes.isEmpty() ? null : MindStages.foes.get(0);
        ClaudeBodyTest.check(!queued(c, "gear_up", "eat", "collect", "obtain", "fish", "farm"), "asked for pearls with an enderman in sight, he's off for the kit or food: " + doing(c) + "; told: " + all);
        if (phaseAt < 0 && em != null && (!em.isAlive() || em.getHealth() < em.getMaxHealth())) { phaseAt = t[0]; ClaudeBodyTest.check(all.contains("[body] ") && all.contains("make an enderman dear") && all.contains("isn't done first unless you call for it"), "at it with no meal on him, and nothing said of it: " + all); ChatListener.respond(mock[0], "that's enough", false); }
        if (phaseAt > 0 && all.contains("{b1}") && Job.on(c) == null) { MindStages.rules(); level.setDayTime(1000); MindStages.done(stage, t, c, level, o, "at the enderman " + (phaseAt - 40) / 20 + " s on, told what would come first"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 40, "not at it in 40 s: " + doing(c) + "; told: " + all); return true;
    }

    /** Stage 2567: in the Nether by his portal, an iron sword and nothing on. His mind calls blaze_rods: no trip home for the kit, that is told, and he stays at it. */
    private static boolean st2567(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58850, c, h, level, mock), n = new BlockPos(12600, 64, 8300); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        if (t[0] == 1 || t[0] % 10 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(n), 3, n);
        if (t[0] > 10 && t[0] % 10 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(n).inflate(40))) m.discard();
        if (t[0] == 12) { com.claudemod.entity.life.HuntPatrol.forgetReadied(c); var net = com.claudemod.entity.life.PortalMap.net(c); net.portals.clear(); net.edges.clear(); com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, n.west(60), "him", "lit");
            for (BlockPos q : BlockPos.betweenClosed(n.offset(-7, -3, -7), n.offset(7, 4, 7))) nl.setBlock(q, (q.getY() < n.getY() || q.getY() == n.getY() + 4 || Math.abs(q.getX() - n.getX()) == 7 || Math.abs(q.getZ() - n.getZ()) == 7 ? Blocks.NETHERRACK : Blocks.AIR).defaultBlockState(), 2);
            c.getInventory().clearContent(); for (ItemStack i : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 3)}) c.getInventory().add(i);
            c.teleportTo(nl, n.getX() + 0.5, n.getY(), n.getZ() + 0.5, 0f, 0f); Watchdog.teleported(c); }
        if (t[0] == 20) { phaseAt = -1; MindStages.lead(said -> said.contains("some rods") ? MindStages.call("a1", "skill", "\"name\":\"blaze_rods\",\"count\":6") : said.contains("that's enough") ? MindStages.call("b1", "stop", "") : ""); }
        if (t[0] == 40) ChatListener.respond(mock[0], "get some rods", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        ClaudeBodyTest.check(!queued(c, "enter_portal", "gear_up"), "asked for rods, he's off home for the kit: " + doing(c) + "; told: " + all);
        if (phaseAt < 0 && t[0] >= 40 + 20 * 8) { phaseAt = t[0]; ClaudeBodyTest.check(all.contains("By your body's sums the fight as you are") && all.contains("isn't done first unless you call for it"), "after blazes with no armor on, and nothing said of it: " + doing(c) + "; told: " + all); ChatListener.respond(mock[0], "that's enough", false); }
        if (all.contains("{b1}") && Job.on(c) == null) { MindStages.rules(); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); com.claudemod.entity.life.PortalMap.net(c).edges.clear(); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true;
            for (BlockPos q : BlockPos.betweenClosed(n.offset(-7, -3, -7), n.offset(7, 4, 7))) nl.setBlock(q, Blocks.AIR.defaultBlockState(), 2); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); Watchdog.teleported(c); MindStages.done(stage, t, c, level, o, "at the rods as he is, told what the trip home is worth"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 30, "not over in 30 s: " + doing(c) + "; told: " + all); return true;
    }

    /** A lit portal of his, 5 off; or gone again, and he's back by it. */
    static void portal(ClaudeEntity c, ServerLevel level, BlockPos o, boolean up) {
        for (int x = 0; x < 4; x++) for (int y = -1; y < 4; y++) { boolean in = x % 3 != 0 && y >= 0 && y < 3; level.setBlock(o.offset(4 + x, y, 3), !up ? (y < 0 ? Blocks.STONE : Blocks.AIR).defaultBlockState() : in ? Blocks.NETHER_PORTAL.defaultBlockState().setValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS, Direction.Axis.X) : Blocks.OBSIDIAN.defaultBlockState(), 2 | 16); }
        var net = com.claudemod.entity.life.PortalMap.net(c); net.portals.clear(); net.edges.clear(); if (up) com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.dim(level), o.offset(5, 0, 3), "him", "lit");
        else if (c.level() != level) { c.tasks.clear(); c.skillQueue.clear(); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); Watchdog.teleported(c); }
    }

    /** Stage 2007: sent into the Nether in an iron chestplate with 3 steaks and 12 cobblestone, his chest with iron, gold and planks beside him. He hears what's on him for it and what each thing he lacks costs from here, before he's through, once; his body fetches none of it. */
    private static boolean st2007(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58950, c, h, level, mock), chest = o.offset(-3, 0, 0), table = o.offset(-3, 0, 2);
        if (t[0] == 12) { portal(c, level, o, true); level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2); level.setBlock(table, Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
            var box = (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(chest); box.setItem(0, new ItemStack(Items.IRON_INGOT, 20)); box.setItem(1, new ItemStack(Items.GOLD_INGOT, 5)); box.setItem(2, new ItemStack(Items.OAK_PLANKS, 8));
            c.storageChests.clear(); c.storageChests.add(chest); com.claudemod.entity.life.ChestLedger.reset(c); com.claudemod.entity.life.ChestLedger.look(c, level, chest); com.claudemod.director.Kit.forgetFoodAsk(c);
            c.getInventory().clearContent(); for (ItemStack i : new ItemStack[] {new ItemStack(Items.STONE_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COOKED_BEEF, 3), new ItemStack(Items.COBBLESTONE, 12)}) c.getInventory().add(i); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); }
        if (t[0] == 20) { phaseAt = -1; MindStages.lead(said -> said.contains("off to the nether") ? MindStages.call("a1", "skill", "\"name\":\"enter_portal\",\"target\":\"my portal\"") : ""); }
        if (t[0] == 40) ChatListener.respond(mock[0], "off to the nether with you", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        ClaudeBodyTest.check(!queued(c, "gear_up", "obtain", "craft", "collect", "eat"), "sent through the portal, he's off for the kit first: " + doing(c) + "; told: " + all);
        if (phaseAt < 0 && all.contains("You set out for the Nether")) phaseAt = t[0];
        if (c.level() != level) { String did = doing(c); portal(c, level, o, false); level.setBlock(chest, Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(table, Blocks.AIR.defaultBlockState(), 2); c.storageChests.clear(); com.claudemod.entity.life.ChestLedger.reset(c); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, ItemStack.EMPTY);
            ClaudeBodyTest.check(phaseAt > 0, "through the portal with 3 meals, one piece of armor, 12 blocks and no gold, and nothing said of it (" + did + "); told: " + all); MindStages.rules(); String s = all.substring(all.indexOf("You set out for the Nether")).split("\n")[0];
            for (String must : new String[] {"health 20", "3 meals \\(\\d+ short of a long trip\\)", "armor 6 \\(iron_chestplate; bare: head, legs, feet\\), so a piglin's hit of 7 takes \\d\\.\\d", "stone_sword; no shield; 12 blocks", "no gold on: piglins that see you attack", "iron_helmet, iron_leggings ~\\d+ s \\(out of your chests\\)", "shield ~\\d+ s \\(out of your chests\\)", "cobblestone 64 ~\\d+ s \\(collect cobblestone", "golden_boots ~\\d+ s \\(out of your chests\\)", "all of these but the food in one go ~\\d+ s", "None of it is done first unless you call for it"})
                ClaudeBodyTest.check(java.util.regex.Pattern.compile(must).matcher(s).find(), "setting out for the Nether he isn't told \"" + must + "\": " + s);
            ClaudeBodyTest.check(MindStages.api.heard.stream().allMatch(x -> x.indexOf("You set out for the Nether") == x.lastIndexOf("You set out for the Nether")), "told more than once: " + all);
            MindStages.done(stage, t, c, level, o, "told what's on him and what the rest costs " + (t[0] - phaseAt) / 20.0 + " s before he was through"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 40, "not through in 40 s: " + doing(c) + "; told: " + all); return true;
    }

    /** Stage 2008: on his way into the Nether he stands in the portal when his mind says stop: he steps out and stays this side. */
    private static boolean st2008(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59050, c, h, level, mock);
        if (t[0] == 12) portal(c, level, o, true);
        if (t[0] == 20) { phaseAt = -1; MindStages.lead(said -> said.contains("not yet") ? MindStages.call("b1", "stop", "") : said.contains("off to the nether") ? MindStages.call("a1", "skill", "\"name\":\"enter_portal\",\"target\":\"my portal\"") : ""); }
        if (t[0] == 40) ChatListener.respond(mock[0], "off to the nether with you", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); boolean in = c.level() == level && level.getBlockState(c.blockPosition()).is(Blocks.NETHER_PORTAL);
        if (phaseAt < 0 && in) { phaseAt = t[0]; ChatListener.respond(mock[0], "wait, not yet", false); }
        if (c.level() != level) { portal(c, level, o, false); ClaudeBodyTest.check(false, phaseAt < 0 ? "through before he was seen in it" : "stopped in the portal, and through it " + (t[0] - phaseAt) / 20.0 + " s after; told: " + all); }
        if (phaseAt > 0 && t[0] >= phaseAt + 20 * 8) { String did = doing(c); BlockPos at = c.blockPosition(); portal(c, level, o, false); MindStages.rules(); ClaudeBodyTest.check(all.contains("{b1}") && Job.on(c) == null && !in, "stopped in the portal: " + (in ? "still in it" : "not stopped") + " 8 s on at " + at.toShortString() + ", " + did + "; told: " + all);
            MindStages.done(stage, t, c, level, o, "stopped in the portal, out of it and still in the Overworld 8 s on"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 40, "not in the portal in 40 s: " + doing(c) + "; told: " + all); return true;
    }

    /**
     * Stages 2018 and 2019 (BUGS G34, his death in the dragon run, the Nether, -271 58 -253, 06:09:49-06:10:00 12-22), the cave as it was: his tunnel (z -1), his way up out of it (o, the
     * ledge a block up south of it) and a lava fall behind the wall west of it, fed from the cell over it.
     * 2018: he's in the shaft, the fall comes down on him, his feet 0.1 under the ledge. The jump up let go there: he hung under it for 7 s and burned. A player is on it within 2 s.
     * 2019: in the tunnel, the shaft to dig. The last of its blocks bares the fall. He shut the fall off at that height and kept the way open: it ran over the plug and down on him. A player
     * puts the block back and goes up somewhere else.
     */
    private static int inLava, dry; private static float low;
    private static boolean stLavaFall(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); boolean out = stage[0] == 2018; BlockPos o = new BlockPos(11800, 61, out ? 8110 : 8210), ledge = o.offset(0, 1, 1), goal = o.offset(3, 2, 3);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); inLava = dry = 0; low = 20; }
        ClaudeBodyTest.nsTick(nl, c, o, t); if (t[0] % 10 == 0 || t[0] < 10) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 5) {
            for (int x = -5; x <= 7; x++) for (int z = -6; z <= 6; z++) for (int y = -4; y <= 8; y++) nl.setBlock(o.offset(x, y, z), (y > 1 ? Blocks.AIR : Blocks.NETHERRACK).defaultBlockState(), 2);
            for (int x = 0; x <= 4; x++) for (int y = -1; y <= 0; y++) nl.setBlock(o.offset(x, y, -1), Blocks.AIR.defaultBlockState(), 2);
            nl.setBlock(ledge, Blocks.AIR.defaultBlockState(), 2); if (out) for (BlockPos q : new BlockPos[] {o, o.above(), o.offset(0, 1, -1)}) nl.setBlock(q, Blocks.AIR.defaultBlockState(), 2); else nl.setBlock(o.offset(-1, 1, 0), Blocks.AIR.defaultBlockState(), 2);
            for (int[] q : new int[][] {{-3, 0}, {-2, -1}, {-2, 1}, {-1, -1}, {-1, 1}}) nl.setBlock(o.offset(q[0], 2, q[1]), Blocks.NETHERRACK.defaultBlockState(), 2);
            nl.setBlock(o.offset(-2, 2, 0), Blocks.LAVA.defaultBlockState(), 3);
            ClaudeBodyTest.nsKit(c); c.getInventory().add(new ItemStack(Items.NETHERRACK, 64)); c.prefs.put("stay_close", "no"); c.teleportTo(nl, o.getX() + 3.5, o.getY() - 1, o.getZ() - 0.5, 90f, 0f); c.fallDistance = 0;
        }
        if (t[0] < 100) { c.nextPlanTick = c.tickCount + 20 * 600; c.setHealth(20); return true; }
        if (t[0] == 100) {
            ClaudeBodyTest.check(nl.getFluidState(out ? o.above() : o.offset(-1, 1, 0)).is(net.minecraft.tags.FluidTags.LAVA), "setup: no lava fall where it belongs"); c.tasks.clear(); c.skillQueue.clear(); c.clearFire();
            if (out) { c.teleportTo(nl, o.getX() + 0.6, o.getY() + 0.85, o.getZ() + 0.6, 0f, 0f); c.tasks.add(new Task.GoTo(ledge, 0.9)); }
            else { c.teleportTo(nl, o.getX() + 0.5, o.getY() - 1, o.getZ() - 0.5, 0f, 0f); for (BlockPos q : new BlockPos[] {o.offset(0, 1, -1), o, o.above()}) c.tasks.add(new Task.Break(q)); for (BlockPos q : new BlockPos[] {o, ledge, goal}) c.tasks.add(new Task.GoTo(q, 0.9)); }
        }
        c.nextPlanTick = c.tickCount + 20 * 600; c.skillQueue.clear(); int n = t[0] - 100; if (c.isInLava()) { inLava++; dry = 0; } else dry++; low = Math.min(low, c.getHealth());
        String at = String.format(java.util.Locale.ROOT, "%.2f %.2f %.2f off o", c.getX() - o.getX(), c.getY() - o.getY(), c.getZ() - o.getZ()) + ", " + inLava + " ticks in lava, health " + c.getHealth() + " (low " + low + "), " + c.currentTask + " " + c.tasks;
        boolean over = out ? n > 5 && dry >= 5 || inLava > 45 : c.blockPosition().closerThan(goal, 1.5) || inLava > 0 || n >= 20 * 40; if (!over) return true;
        c.clearFire(); c.setHealth(20); ClaudeBodyTest.nsHome(c, h, level); for (int x = -5; x <= 7; x++) for (int z = -6; z <= 6; z++) for (int y = 8; y >= -4; y--) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        for (var e : nl.getEntitiesOfClass(ItemEntity.class, new AABB(o).inflate(20))) e.discard();
        if (out) ClaudeBodyTest.check(inLava <= 45, "in a lava fall 0.1 under a ledge he isn't out in " + n / 20.0 + " s: " + at);
        else { ClaudeBodyTest.check(inLava == 0, "the fall he shut off beside his way came down on it: " + at); ClaudeBodyTest.check(n < 20 * 40, "no way up past the fall in 40 s: " + at); }
        ClaudeBodyTest.pass(stage, t, (out ? "out of the fall in " + inLava + " ticks: " : "up past the fall in " + n / 20.0 + " s, never in it: ") + at); return true;
    }

    /** His things at p, filed as a death files them. */
    static java.util.List<ItemEntity> pile(ClaudeEntity c, ServerLevel level, BlockPos p, ItemStack... what) {
        com.claudemod.entity.life.DeathLog.reset(c); java.util.List<ItemEntity> fell = new java.util.ArrayList<>();
        for (ItemStack s : what) { ItemEntity i = new ItemEntity(level, p.getX() + 0.5, p.getY() + 0.2, p.getZ() + 0.5, s, 0, 0, 0); level.addFreshEntity(i); fell.add(i); }
        com.claudemod.entity.life.DeathLog.died(c, level, p, fell); return fell;
    }
    private static boolean lies(ServerLevel level, BlockPos p) { return !level.getEntitiesOfClass(ItemEntity.class, new AABB(p).inflate(4), ItemEntity::isAlive).isEmpty(); }
    static void unpile(ClaudeEntity c, ServerLevel level, BlockPos p) { level.getEntitiesOfClass(ItemEntity.class, new AABB(p).inflate(6)).forEach(ItemEntity::discard); com.claudemod.entity.life.DeathLog.reset(c); for (var s : net.minecraft.world.entity.EquipmentSlot.values()) if (s.isArmor()) c.setItemSlot(s, ItemStack.EMPTY); }

    /** Stage 2013: on a dig he was sent on, his iron lies where he died, 18 off, its clock running. The dig is his to finish: his body takes it off him for nothing. He hears once what lies there, how long, the way, what's known there and what it costs to get again. He says nothing: his hands free, his body goes and gets it. */
    private static boolean st2013(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59150, c, h, level, mock), at = o.offset(-13, 0, -13); BlockPos[] rock = {o.offset(5, 0, 1), o.offset(5, 0, 2), o.offset(5, 0, 3)};
        if (t[0] == 12) { for (BlockPos r : rock) level.setBlock(r, Blocks.OBSIDIAN.defaultBlockState(), 2); c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); }
        if (t[0] == 20) { phaseAt = -1; MindStages.lead(said -> said.contains("dig those three") ? MindStages.call("a1", "dig", "\"at\":[\"" + xyz(rock[0]) + "\",\"" + xyz(rock[1]) + "\",\"" + xyz(rock[2]) + "\"]") : ""); }
        if (t[0] == 40) ChatListener.respond(mock[0], "dig those three", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); boolean dug = all.contains("{a1}");
        if (t[0] == 70) { ClaudeBodyTest.check(Job.on(c) != null, "setup: not on the dig; told: " + all); pile(c, level, at, new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.IRON_SWORD), new ItemStack(Items.RAW_IRON, 30), new ItemStack(Items.COOKED_BEEF, 8), new ItemStack(Items.COBBLESTONE, 40)); }
        if (t[0] < 71) return true;
        if (!dug) ClaudeBodyTest.check(!queued(c, "recover_drops") && Job.on(c) != null && Job.on(c).cut.isEmpty(), "his dig is dropped for his things: " + (Job.last(c) == null ? "no job" : Job.last(c).cut) + "; " + doing(c) + "; told: " + all);
        if (phaseAt < 0 && dug) { phaseAt = t[0]; for (BlockPos r : rock) ClaudeBodyTest.check(level.getBlockState(r).isAir(), "the dig is over with obsidian still at " + xyz(r) + "; told: " + all); }
        if (dug && !lies(level, at)) { MindStages.rules(); int n = all.indexOf("Your things lie where you died"); ClaudeBodyTest.check(n >= 0, "he heard nothing of them: " + all); String s = all.substring(n).split("\n")[0];
            for (String must : new String[] {xyz(at), "iron_chestplate", "raw_iron 30", "\\d+ s left on them", "~\\d+ s there", "nothing known there", "Getting it all again: ~\\d+ s", "recover_drops"}) ClaudeBodyTest.check(java.util.regex.Pattern.compile(must).matcher(s).find(), "of his things he isn't told \"" + must + "\": " + s);
            ClaudeBodyTest.check(MindStages.api.heard.stream().allMatch(x -> x.indexOf("Your things lie where you died") == x.lastIndexOf("Your things lie where you died")), "told more than once: " + all);
            unpile(c, level, at); MindStages.done(stage, t, c, level, o, "the dig done first, told of his things once, and with no word from him they're back " + (t[0] - phaseAt) / 20.0 + " s after it"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 90, (dug ? "his hands are free, he said nothing, and his things still lie there: " : "the dig isn't over: ") + doing(c) + "; told: " + all); return true;
    }

    /** Stage 2014: he died and came back, and hears of what lies there with it. Three dirt, by his body's sums not worth the walk: he calls for them all the same, and gets them. Then his iron, 18 off: he has a look round and leaves it, and his body leaves it too. */
    private static boolean st2014(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59250, c, h, level, mock), at = o.offset(-13, 0, -13), at2 = at.offset(18, 0, 0);
        if (t[0] == 20) c.getInventory().clearContent();
        if (t[0] == 60) { phaseAt = -1; ItemEntity i = pile(c, level, at, new ItemStack(Items.DIRT, 3), new ItemStack(Items.GOLD_INGOT, 2)).get(1); i.igniteForSeconds(15); i.hurt(level.damageSources().lava(), 10); // (as the lava he died in took his boots, 06:10:00 12-22)
            MindStages.lead(said -> said.contains("fetch it") ? MindStages.call("a1", "skill", "\"name\":\"recover_drops\"") : said.contains("iron_chestplate") ? MindStages.call("b1", "look", "") : ""); c.justRespawned = true; }
        if (t[0] == 100) ChatListener.respond(mock[0], "fetch it", false);
        if (t[0] < 101) return true; String all = MindStages.api.all();
        if (phaseAt < 0) { if (all.contains("{a1}")) { ClaudeBodyTest.check(!lies(level, at) && c.getInventory().countItem(Items.DIRT) == 3, "he called for his things and his body turned him down: " + after(all, "{a1}")); int n = all.indexOf("[body] You died"); ClaudeBodyTest.check(n >= 0 && all.substring(n).split("\n")[0].contains("dirt 3"), "back from his death he isn't told what lies there: " + all); String d = all.substring(n).split("\n")[0]; ClaudeBodyTest.check(d.contains("Burned there already: gold_ingot 2") && d.indexOf("gold_ingot") == d.lastIndexOf("gold_ingot"), "two gold ingots burned where he died, told as: " + d);
                phaseAt = t[0]; c.lastStep = null; pile(c, level, at2, new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.RAW_IRON, 30)); }
            ClaudeBodyTest.check(t[0] < 100 + 20 * 40, "not over in 40 s: " + doing(c) + "; told: " + all); return true; }
        boolean heard = all.contains("iron_chestplate"); ClaudeBodyTest.check(!queued(c, "recover_drops") && lies(level, at2), "he " + (heard ? "looked round and left his things" : "wasn't told of his things") + ", and his body went for them: " + doing(c) + "; told: " + all);
        if (t[0] >= phaseAt + 20 * 45) { MindStages.rules(); unpile(c, level, at2); ClaudeBodyTest.check(heard && all.contains("{b1}"), "not told of his things in 45 s: " + all); MindStages.done(stage, t, c, level, o, "fetched on his word, and the next left on his word"); }
        return true;
    }

    private static BlockPos s2029At; private static int s2029T, s2029Legs; private static final java.util.List<BlockPos> s2029Way = new java.util.ArrayList<>();
    /** The share of that region's 23 x 23 start chunks his way has passed within 4 chunks of. */
    private static double gone2029(int x0, int z0) { int n = 0; for (int i = 0; i < 23; i++) for (int j = 0; j < 23; j++) { int cx = x0 + i * 16 + 8, cz = z0 + j * 16 + 8; if (s2029Way.stream().anyMatch(p -> Math.abs(p.getX() - cx) <= 72 && Math.abs(p.getZ() - cz) <= 72)) n++; } return n / 529.0; }
    private static void go2029(ClaudeEntity c, ServerLevel nl, BlockPos to) { BlockPos f = s2029At; int n = Math.max(1, (int) Math.sqrt(f.distSqr(to)) / 8); for (int k = 0; k <= n; k++) { BlockPos p = new BlockPos(f.getX() + (to.getX() - f.getX()) * k / n, to.getY(), f.getZ() + (to.getZ() - f.getZ()) * k / n); s2029Way.add(p); com.claudemod.entity.life.Atlas.coverTest(c, nl, p.getX(), p.getZ()); } s2029At = to.immutable(); s2029T = 0; }
    /** Stage 2029 (BUGS G35, live 06:02-06:05:30 12-22): six legs up the west side of a region and in to 39 off its middle, most of it through rock, a third of its ground gone over: "the regions round here are scouted", 393 blocks west to the next. A region holds one complex for certain: he goes over the rest of this one first. Leg by leg as he picks them, each walked for him. */
    private static boolean st2029(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); int x0 = 50 * 432, z0 = 30 * 432;
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 3600; com.claudemod.entity.life.FortressScout.reset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); com.claudemod.entity.life.PortalMap.net(c).segments.clear(); s2029Way.clear(); s2029Legs = 0;
            s2029At = new BlockPos(x0 + 60, 56, z0 + 360); go2029(c, nl, new BlockPos(x0 + 60, 56, z0 + 169)); go2029(c, nl, new BlockPos(x0 + 145, 56, z0 + 175)); }
        nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(s2029At), 6, s2029At); BlockPos at = s2029At;
        for (int k = -80; k <= 80; k += 16) if (!nl.isLoaded(at.offset(k, 0, 0)) || !nl.isLoaded(at.offset(0, 0, k))) { ClaudeBodyTest.check(t[0] < 20 * 600, "setup: the ground round " + at + " never loaded"); return true; }
        if (s2029T++ == 0) { for (BlockPos p : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 2, 1))) nl.setBlock(p, p.getY() < at.getY() ? Blocks.NETHERRACK.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.getInventory().clearContent(); ClaudeBodyTest.nsKit(c); c.getInventory().add(new ItemStack(Items.NETHERRACK, 64)); c.setHealth(20); }
        c.teleportTo(nl, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0f, 0f); if (s2029T < 5) return true;
        String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "find_fortress", "", 1); BlockPos to = com.claudemod.entity.life.FortressScout.legTo(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; s2029Legs++;
        double gone = gone2029(x0, z0); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2029 leg {} from {}: {}% of the region gone over: {}", s2029Legs, at.toShortString(), (int) (100 * gone), r);
        boolean off = to == null || r.contains("next region") || Math.floorDiv(to.getX(), 432) != 50 || Math.floorDiv(to.getZ(), 432) != 30;
        if (off || s2029Legs >= 30) { com.claudemod.entity.life.FortressScout.reset(c); com.claudemod.entity.life.Atlas.reset(c); ClaudeBodyTest.nsHome(c, h, level); ClaudeBodyTest.check(gone >= 0.67, "he leaves the region with " + (int) (100 * gone) + "% of it gone over, after " + s2029Legs + " leg(s): " + r); ClaudeBodyTest.pass(stage, t, (int) (100 * gone) + "% of the region gone over in " + s2029Legs + " leg(s) from there before the next: " + r); return true; }
        go2029(c, nl, to.atY(Math.max(40, Math.min(90, to.getY())))); return true;
    }

    /**
     * Stage 2031 (dragon run, 08:00:12-08:02:59 12-22 at the blaze spawner at 122 57 59): on his look along the deck blazes shot him, self-defence took the fight, the rest of the look queued behind it, and armed it again 15 times in 2 min 44 s: 38 fireballs on his shield, one hit in,
     * no kill, 3 blazes grown to 12. The rods skill, which knows the pocket, the crowd let be and its own cover, was never asked. A spawner with 8 blazes about it on his way, a wall to get behind; one with a line on him shoots each 1.5 s. The skill is asked, and he's out of their sight.
     */
    private static final java.util.List<net.minecraft.world.entity.monster.Blaze> s2031B = new java.util.ArrayList<>(); private static int s2031Hit, s2031Ask, s2031Clear, s2031N; private static String s2031Said;
    private static boolean st2031(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(13000, 70, 9400), sp = o.offset(20, 1, 6);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); com.claudemod.entity.life.FortressFight.reset(c); com.claudemod.entity.life.FortressFight.crowdForgetTest(c); com.claudemod.entity.life.Perception.reset(c); s2031B.clear(); s2031Hit = s2031Ask = s2031Clear = s2031N = 0; s2031Said = null; }
        if (t[0] > 10 && t[0] % 10 == 0) for (var e : nl.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(o).inflate(70))) if (!s2031B.contains(e)) e.discard(); // (his own blazes stay)
        if (t[0] % 10 == 0 || t[0] < 10) for (int x = -32; x <= 64; x += 16) for (int z = -48; z <= 48; z += 16) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(x, 0, z)), 1, o.offset(x, 0, z));
        if (t[0] == 10) {
            for (BlockPos p : BlockPos.betweenClosed(o.offset(-30, -2, -46), o.offset(44, 8, 46))) nl.setBlock(p, (p.getY() < o.getY() ? Blocks.NETHER_BRICKS : Blocks.AIR).defaultBlockState(), 2);
            for (BlockPos p : BlockPos.betweenClosed(o.offset(2, 0, -30), o.offset(2, 8, 30))) if (Math.abs(p.getZ() - o.getZ()) > 1) nl.setBlock(p, Blocks.NETHER_BRICKS.defaultBlockState(), 2); // (a wall 18 back from the spawner, the doorway he comes through in it)
            nl.setBlock(sp, Blocks.SPAWNER.defaultBlockState(), 2);
            for (var e : nl.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(o).inflate(70))) e.discard();
            ClaudeBodyTest.nsKit(c); c.getInventory().clearContent(); for (var i : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.COOKED_BEEF, 23), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.SHIELD)}) c.getInventory().add(i);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.prefs.put("stay_close", "no"); c.teleportTo(nl, o.getX() - 6.5, o.getY(), o.getZ() + 0.5, -90f, 0f); c.fallDistance = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear();
        }
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 30) return true;
        if (t[0] == 30) for (int i = 0; i < 8; i++) { var b = EntityType.BLAZE.create(nl); double a = i * Math.PI / 4; b.moveTo(sp.getX() + 0.5 + 3.5 * Math.cos(a), sp.getY() + i % 3, sp.getZ() + 0.5 + 3.5 * Math.sin(a), 90, 0); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); nl.addFreshEntity(b); s2031B.add(b); }
        if (t[0] == 40) { c.lastSkillLine = ""; c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("blaze_rods", "blaze_rod", 7, "near_you")); c.tasks.add(new Task.GoTo(o.offset(24, 0, 0), 1.0)); } // (the skill's look along the deck, under way)
        if (t[0] <= 40) return true;
        var on = s2031B.stream().filter(b -> b.isAlive() && b.distanceTo(c) < 40 && b.hasLineOfSight(c)).min(java.util.Comparator.comparingDouble(b -> b.distanceTo(c))).orElse(null);
        s2031Clear = on == null ? s2031Clear + 1 : 0;
        if (on != null && t[0] % 30 == 0) { s2031N++; if (s2031Hit == 0) s2031Hit = t[0]; on.setTarget(c); var f = new net.minecraft.world.entity.projectile.SmallFireball(nl, on, c.position().subtract(on.position()).normalize()); f.setPos(on.getX(), on.getEyeY(), on.getZ()); c.hurt(nl.damageSources().fireball(f, on), 5f); c.setHealth(20); c.clearFire(); }
        if (s2031Hit == 0) { ClaudeBodyTest.check(t[0] < 40 + 20 * 30, "setup: no blaze had a line on him on his look, at " + c.blockPosition().toShortString()); return true; }
        if (s2031Ask == 0 && c.lastSkillLine != null && c.lastSkillLine.contains("blaze_rods")) { s2031Ask = t[0]; s2031Said = c.lastSkillLine; }
        int s = (t[0] - s2031Hit) / 20; boolean out = s2031Ask > 0 && s2031Clear >= 20 * 5;
        if (t[0] % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2031 {} s after the first shot: {} shot(s), at {}, doing {}, {} queued, the skill {}", s, s2031N, c.blockPosition().toShortString(), c.currentTask, c.tasks.size(), s2031Ask > 0 ? "asked after " + (s2031Ask - s2031Hit) / 20 + " s: " + s2031Said : "not asked");
        boolean late = s2031Ask == 0 && s >= 20; if (!out && !late && s < 60) return true;
        String at = c.blockPosition().toShortString(), doing = c.currentTask + ", " + c.tasks.size() + " queued"; int n = s2031N, ask = (s2031Ask - s2031Hit) / 20;
        for (var b : s2031B) b.discard(); s2031B.clear(); com.claudemod.entity.life.FortressFight.crowdForgetTest(c); com.claudemod.entity.life.FortressFight.reset(c); com.claudemod.entity.life.Atlas.reset(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
        for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().clearContent();
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-30, -2, -46), o.offset(44, 8, 46))) nl.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        ClaudeBodyTest.nsHome(c, h, level);
        ClaudeBodyTest.check(!late, "shot at on his look for blazes, 8 of them at a spawner: " + s + " s and " + n + " shot(s) on, the rods skill hasn't been asked: at " + at + ", " + doing);
        ClaudeBodyTest.check(out, "the rods skill asked after " + ask + " s (" + s2031Said + "), and " + s + " s and " + n + " shot(s) on he's still in their sight: at " + at + ", " + doing);
        ClaudeBodyTest.pass(stage, t, "the rods skill asked " + ask + " s after the first shot (" + s2031Said + "), out of their sight after " + (s - 5) + " s and " + n + " shot(s), at " + at); return true;
    }

    /**
     * Stage 2032 (dragon run, 07:55:03 12-22): the fortress found, one brick of it at the end of his own tunnel, and blaze_rods asked that second: "no part of the fortress i've seen left to look in". Its wall seen from outside counted as looked in. His tunnel in the rock ending at a pier, the cavern with the deck behind it: he goes on past the wall, sees the deck and is on it.
     */
    private static int s2032T;
    private static boolean st2032(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(13400, 64, 8100);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.FortressFight.reset(c); com.claudemod.entity.life.FortressScout.deckReset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.Atlas.reset(c); s2032T = -1; }
        ClaudeBodyTest.nsTick(nl, c, o, t); if (t[0] % 10 == 0 || t[0] < 10) for (int x = -16; x <= 64; x += 16) for (int z = -16; z <= 16; z += 16) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(x, 0, z)), 1, o.offset(x, 0, z));
        if (t[0] == 10) {
            for (var e : nl.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(o).inflate(64))) e.discard();
            for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, -3, -12), o.offset(60, 14, 12))) { int x = p.getX() - o.getX(), y = p.getY() - o.getY(), z = p.getZ() - o.getZ();
                boolean tunnel = z == 0 && y >= 0 && y <= 1 && x >= 0 && x <= 6, pier = x >= 7 && x <= 9 && Math.abs(z) <= 1, cavern = x >= 14 && x <= 58 && y >= 0 && y <= 12 && Math.abs(z) <= 10, deck = x >= 22 && x <= 58 && y == -1 && Math.abs(z) <= 1;
                nl.setBlock(p, (tunnel || cavern ? Blocks.AIR : pier || deck ? Blocks.NETHER_BRICKS : Blocks.NETHERRACK).defaultBlockState(), 2); }
            ClaudeBodyTest.nsKit(c); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); c.getInventory().add(new ItemStack(Items.NETHERRACK, 64)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.prefs.put("stay_close", "no"); c.teleportTo(nl, o.getX() + 3.5, o.getY(), o.getZ() + 0.5, -90f, 0f); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear();
        }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 20) { c.setYRot(-90f); c.setYHeadRot(-90f); c.setXRot(0f); com.claudemod.entity.life.FarSight.scan(c, nl, true); }
        if (t[0] == 30) { int n = 0; for (var s : com.claudemod.entity.life.Perception.sightings(c)) if (s.dim() == nl.dimension() && s.id().contains("fortress")) n++;
            ClaudeBodyTest.check(n > 0, "setup: the pier at the end of his tunnel not seen as a fortress"); c.lastSkillLine = ""; c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("blaze_rods", "blaze_rod", 7, "near_you")); s2032T = t[0]; }
        if (s2032T < 0 || t[0] <= s2032T) return true;
        boolean on = com.claudemod.entity.life.FortressScout.onFortress(c) && c.getX() >= o.getX() + 21, failed = c.lastSkillLine != null && c.lastSkillLine.contains("blaze_rods") && c.lastSkillLine.contains("failed"); int s = (t[0] - s2032T) / 20;
        if (!on && !failed && s < 60) return true;
        String at = c.blockPosition().toShortString(), line = c.lastSkillLine; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-8, -3, -12), o.offset(60, 14, 12))) nl.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        ClaudeBodyTest.nsHome(c, h, level); ClaudeBodyTest.check(on, "a fortress of which he's seen its wall, the deck behind it: " + (failed ? "given up" : "not on it") + " after " + s + " s, at " + at + " (" + line + ")");
        ClaudeBodyTest.pass(stage, t, "past the wall and on the deck in " + s + " s, at " + at); return true;
    }

    /** Stage 2020 (BUGS G39, live 06:24:05-06:24:37 12-22: "waiting: 3 mob(s) still standing over my things and I've nothing proper to fight with", 32 s of their 5 minutes, after his call for them): his iron 18 off, three zombies past it, nothing on him. He has heard what stands there, what he has against it and how long his things last; he calls for them, and in he goes. */
    private static boolean st2020(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59650, c, h, level, mock), at = o.offset(-13, 0, -13);
        if (t[0] == 50) { c.getInventory().clearContent(); for (int i = 0; i < 3; i++) foe(level, EntityType.ZOMBIE, at.offset(-7, 0, -2 - 2 * i)); }
        if (t[0] == 110) MindStages.foes.forEach(m -> com.claudemod.entity.life.Perception.noteSeenTest(c, m)); // (their chunk ticks a while after its ticket, this server far ahead of the clock: put down at once they weren't there to know of)
        if (t[0] == 120) { ClaudeBodyTest.check(com.claudemod.entity.life.DeathLog.knownAt(c, at, true).size() == 3, "setup: he knows of " + com.claudemod.entity.life.DeathLog.knownAt(c, at, true).size() + " of the three by his things"); pile(c, level, at, new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.RAW_IRON, 30)); c.justRespawned = true; MindStages.lead(said -> said.contains("fetch it") ? MindStages.call("a1", "skill", "\"name\":\"recover_drops\"") : ""); }
        if (t[0] == 160) ChatListener.respond(mock[0], "fetch it", false);
        if (t[0] < 161) return true; String all = MindStages.api.all(); boolean has = c.getInventory().countItem(Items.RAW_IRON) == 30;
        if (all.contains("{a1}")) { MindStages.rules(); unpile(c, level, at); int n = all.indexOf("Your things lie where you died"); String s = n < 0 ? "" : all.substring(n).split("\n")[0]; ClaudeBodyTest.check(has, "he called for his things, and it's over without them: " + after(all, "{a1}"));
            for (String must : new String[] {"3 hostile\\(s\\) known there", "On you for a fight: no proper weapon, armor 0", "\\d+ s left on them"}) ClaudeBodyTest.check(java.util.regex.Pattern.compile(must).matcher(s).find(), "of his things he isn't told \"" + must + "\": " + all);
            MindStages.done(stage, t, c, level, o, "told what stands there and what he has against it, and in on his word: back in " + (t[0] - 160) / 20.0 + " s"); return true; }
        ClaudeBodyTest.check(t[0] < 160 + 20 * 30, "he called for his things, and 30 s on they " + (has ? "are on him, the call not over: " : "still lie there: ") + doing(c) + "; told: " + all); return true;
    }

    /** Stage 2016: his mind's `go` to the portal, then along with somebody who stands in it. Either way into the Nether he has heard what's on him for it first, or he stays this side: only `enter_portal` goes through. */
    private static boolean st2016(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59350, c, h, level, mock); String who = mock[0].getGameProfile().getName();
        if (t[0] == 12) portal(c, level, o, true);
        if (t[0] == 20) MindStages.lead(said -> said.contains("over to the portal") ? MindStages.call("a1", "go", "\"to\":\"my portal\"") : said.contains("with me now") ? MindStages.call("b1", "go", "\"to\":\"" + who + "\",\"follow\":true") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "over to the portal", false);
        if (t[0] == 40 + 20 * 15) { mock[0].teleportTo(level, o.getX() + 5.5, o.getY(), o.getZ() + 3.5, 0f, 0f); ChatListener.respond(mock[0], "come with me now", false); }
        if (t[0] > 40 + 20 * 15 && t[0] < 40 + 20 * 30 && t[0] % 5 == 0) mock[0].teleportTo(level, o.getX() + 5.5, o.getY(), o.getZ() + 3.5, 0f, 0f);
        if (t[0] < 41) return true; String all = MindStages.api.all(); boolean toldOf = all.contains("You set out for the Nether");
        if (t[0] % 20 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2016 at {} s: {} {}, in the portal {}, told {}", t[0] / 20, c.level() == level ? "this side" : "the Nether", String.format(java.util.Locale.ROOT, "%.1f %.1f %.1f", c.getX(), c.getY(), c.getZ()), c.level().getBlockState(c.blockPosition()).is(Blocks.NETHER_PORTAL), toldOf);
        if (c.level() != level) { portal(c, level, o, false); ClaudeBodyTest.check(toldOf, "through the portal by " + (t[0] < 40 + 20 * 15 ? "`go`" : "going along with somebody") + " and told nothing: " + all); MindStages.done(stage, t, c, level, o, "told before he was through"); return true; }
        if (t[0] >= 40 + 20 * 32) { portal(c, level, o, false); MindStages.rules(); ClaudeBodyTest.check(all.contains("{a1}") && all.contains("{b1}"), "not told the ends of his calls: " + all); MindStages.done(stage, t, c, level, o, "neither `go` nor going along takes him through"); }
        return true;
    }

    /** Stage 2938: done is what is so in the world. One of two digs can't be (bedrock): not done, and which still stands. A block put down: done. A turn on the spot: it can't be told. */
    private static boolean st2938(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57950, c, h, level, mock), rock = o.offset(3, 0, 1), bed = o.offset(3, 0, -1), at = o.offset(-2, 0, 2);
        if (t[0] == 10) { level.setBlock(rock, Blocks.DIRT.defaultBlockState(), 2); level.setBlock(bed, Blocks.BEDROCK.defaultBlockState(), 2); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 4)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("those two") ? MindStages.call("a1", "dig", "\"at\":[\"" + xyz(rock) + "\",\"" + xyz(bed) + "\"]") : said.contains("{a1}") ? MindStages.call("b1", "place", "\"at\":\"" + xyz(at) + "\",\"item\":\"cobblestone\"") : said.contains("{b1}") ? MindStages.call("c1", "skill", "\"name\":\"move\",\"target\":\"turn around\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "dig those two", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        if (all.contains("{c1}")) { MindStages.rules(); String a = after(all.substring(0, all.lastIndexOf("{b1}")), "{a1}"), b = after(all.substring(0, all.lastIndexOf("{c1}")), "{b1}"), d = after(all, "{c1}");
            ClaudeBodyTest.check(a.contains(" Not done: 1 of 2 still stand: bedrock at " + xyz(bed) + "."), "one dug, one bedrock, told as: " + a); ClaudeBodyTest.check(b.contains(" Done.") && b.contains("Changed by your hand: 1 cobblestone (at " + xyz(at) + ") set.") && !b.contains("only for now") && level.getBlockState(at).is(Blocks.COBBLESTONE), "a stone he was told to put down, told as: " + b);
            ClaudeBodyTest.check(d.contains("can't be told from here"), "a turn, told as: " + d); MindStages.done(stage, t, c, level, o, "not done, done, and can't be told"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 60, "not done in 60 s; " + c.currentTask + " " + c.tasks + "; told: " + all); return true;
    }

    /** Stage 2610 (BUGS G17, live 02:46:39 12-22: collect iron_ore 5 over after 6 s as "done: already have 2 raw iron", two more ores before him). Two raw iron on him, two ores in his sight, five asked for: a strip mine takes those two as well. Then a collect with one more ore there: the fifth, and five raw iron are the five he asked for. */
    private static boolean st2610(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58450, c, h, level, mock), fifth = o.offset(-4, 0, 0);
        if (t[0] == 10) { for (int z = 0; z < 2; z++) level.setBlock(o.offset(4, 0, z), Blocks.IRON_ORE.defaultBlockState(), 2); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.RAW_IRON, 2)); phase = 0; }
        if (t[0] == 20) MindStages.lead(said -> said.contains("some iron") ? MindStages.call("a1", "skill", "\"name\":\"strip_mine\",\"target\":\"iron_ore\",\"count\":5") : said.contains("{a1}") ? MindStages.call("b1", "skill", "\"name\":\"collect\",\"target\":\"iron_ore\",\"count\":5") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "get us some iron", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); int raw = c.getInventory().countItem(Items.RAW_IRON);
        if (phase == 0 && raw == 4) { phase = 1; level.setBlock(fifth, Blocks.IRON_ORE.defaultBlockState(), 2); }
        if (all.contains("{a1}")) ClaudeBodyTest.check(phase == 1, "two ores in his sight, two raw iron on him, five asked for: " + raw + " on him, told as: " + after(all, "{a1}"));
        if (all.contains("{b1}")) { MindStages.rules(); String b = after(all, "{b1}"); ClaudeBodyTest.check(raw == 5 && b.contains(" Done."), raw + " raw iron on him of the five asked for, told as: " + b); MindStages.done(stage, t, c, level, o, "the two in sight, then the fifth, and five are five"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 90, "not done in 90 s; " + raw + " raw iron; " + c.currentTask + " " + c.tasks + "; told: " + all); return true;
    }

    private static int ran3097, lay3097;
    /**
     * Stage 3097 (dragon run 11:46:38 and 13:15:48 12-22): a run dropped his mind's job by a price asked once ("back among 4 ~4221 s against 60": his way to the portal), and he heard of it at the job's end, "you left it to get away from ...". Only a `go` was kept (2945).
     * Here: told to get 12 tuff; with four of them on him three zombies come up behind him, one hits, 5 health, and he runs. Clear of them he goes on with it: 12, told as done, and told as he ran that it goes on and what being back there costs.
     * Stage 3098 (dragon run 11:18:52-11:20:57): his tasks wiped with the step still to come, and it begins again: that job was never stopped, and isn't told so.
     */
    private static boolean st3097(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean wiped = stage[0] == 3098; BlockPos o = MindStages.scene(t, wiped ? 61750 : 61650, c, h, level, mock);
        if (t[0] == 10) { ran3097 = -1; for (BlockPos q : BlockPos.betweenClosed(o.offset(-36, -1, -36), o.offset(36, -1, 36))) level.setBlock(q, Blocks.BEDROCK.defaultBlockState(), 2); for (int i = 0; i < 14; i++) level.setBlock(o.offset(6 + i / 7, 0, i % 7 - 3), Blocks.TUFF.defaultBlockState(), 2); }
        if (t[0] == 15) c.getInventory().add(new ItemStack(Items.STONE_PICKAXE));
        if (t[0] == 20) MindStages.lead(said -> said.contains("some tuff") ? MindStages.call("a1", "skill", "\"name\":\"collect\",\"target\":\"tuff\",\"count\":12") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "get us some tuff", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); int n = c.getInventory().countItem(Items.TUFF); Job j = Job.last(c);
        if (ran3097 < 0 && n >= 4 && j != null && j.ended < 0) { ran3097 = t[0]; lay3097 = n;
            if (wiped) { var st = Job.step(c); com.claudemod.director.ClaudeLife.clearTasks(c, "something came up"); com.claudemod.director.ClaudeLife.dropCurrent(c); c.skillQueue.addFirst(st); }
            else { c.setHealth(5); for (int i = 0; i < 3; i++) { Mob z = mob(level, EntityType.ZOMBIE, c.blockPosition().offset(-3, 0, 2 * i - 2), 20); z.setNoAi(true); z.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); z.setTarget(c); MindStages.foes.add(z); } c.hurt(level.damageSources().mobAttack(MindStages.foes.get(1)), 1); } }
        if (ran3097 > 0 && !MindStages.foes.isEmpty() && t[0] > ran3097 + 40 && MindStages.foes.stream().allMatch(m -> m.distanceTo(c) > 12)) { MindStages.foes.forEach(net.minecraft.world.entity.Entity::discard); MindStages.foes.clear(); }
        if ((ran3097 < 0 || j.ended < 0) && t[0] < 40 + 20 * 150) return true;
        String how = n + " tuff after " + (t[0] - 40) / 20 + " s, " + lay3097 + " when it was broken into; " + (j == null ? "no job" : j.result) + "; " + c.currentTask + " " + c.tasks; boolean left = !MindStages.foes.isEmpty();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-36, -1, -36), o.offset(36, 0, 36))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        ClaudeBodyTest.check(ran3097 > 0 && !left, "scene: he never " + (left ? "got clear of them: " : "had four: ") + how); ClaudeBodyTest.check(n >= 12 && !j.result.contains("stopped before its end") && j.result.contains(" Done"), "his job broken into by " + (wiped ? "a wipe" : "a run") + ": " + how);
        ClaudeBodyTest.check(wiped || all.contains("Your job goes on once you're clear of them"), "not told that it goes on: " + all); MindStages.rules(); MindStages.done(stage, t, c, level, o, how); return true;
    }

    /** Stage 2937: a fight's end is whether it's dead: a cow he kills, a chicken up on bare bedrock he can't get at. */
    private static boolean st2937(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58050, c, h, level, mock);
        if (t[0] == 10) { bare(level, o); for (int y = 0; y < 7; y++) level.setBlock(o.offset(5, y, 0), Blocks.BEDROCK.defaultBlockState(), 2); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); MindStages.foes.add(mob(level, EntityType.CHICKEN, o.offset(5, 7, 0), 4)); MindStages.foes.add(mob(level, EntityType.COW, o.offset(-3, 0, 0), 2)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("that cow") ? MindStages.call("a1", "attack", "\"target\":\"cow\"") : said.contains("{a1}") ? MindStages.call("b1", "attack", "\"target\":\"chicken\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "get that cow, then the chicken", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        if (all.contains("{b1}")) { MindStages.rules(); String a = after(all.substring(0, all.lastIndexOf("{b1}")), "{a1}"), b = after(all, "{b1}"); ClaudeBodyTest.check(a.contains(" Done: the cow is dead."), "a cow he killed, told as: " + a);
            ClaudeBodyTest.check(b.contains(" Not done: the chicken "), "a chicken he can't reach, told as: " + b); MindStages.done(stage, t, c, level, o, "one dead, one not, each told as it is"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 120, "not done in 2 min; " + c.currentTask + " " + c.tasks + "; told: " + all); return true;
    }
}
