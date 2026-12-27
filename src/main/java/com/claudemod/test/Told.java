package com.claudemod.test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

import com.claudemod.ClaudeMod;
import com.claudemod.body.Body;
import com.claudemod.body.End;
import com.claudemod.director.Knowledge;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import com.claudemod.mind.Mind;
import com.claudemod.mind.Tools;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * What a job of his new body changed (blocks by his hand, his pack, his health) held against the words his mind got of it: in every scene of the new body, at the shared end (ClaudeBodyTest.pass).
 * Most scenes hand him a move with no job round it; in play there is one, so here he gets one too, and hears what he'd hear there. What changed comes from the game's own events, not from what the body
 * says of itself. And whether his body knows why, when he gets nowhere (still). One line a scene, "[Claude told]"; -Dclaude.told=red: what he wasn't told of is red. shortcut: a bucket's water and lava raise no such event, they aren't in it; Broken.poured has them if it's needed.
 */
final class Told {
    private Told() {}
    private static ClaudeEntity g; private static Job job; private static boolean ours; private static float health, low;
    /** One cell by his hand, with what stood there and the job it was in: the next one can begin in the tick the last one ends. */ private record Cell(BlockPos at, BlockState was, Job in) {}
    private static final List<Cell> cells = new ArrayList<>(); private static final StringBuilder words = new StringBuilder(); private static final List<String> out = new ArrayList<>(); private static int jobs;

    /** Each scene's first tick. */
    static void on(ClaudeEntity c) {
        out.clear(); jobs = 0; job = null; if (g == c) return; boolean first = g == null; g = c; if (!first) return;
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Pre e) -> tick());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (BlockEvent.BreakEvent e) -> { if (e.getPlayer() == g) got(e.getPos().immutable(), 0); if (e.getPlayer() == g) cells.add(new Cell(e.getPos().immutable(), e.getState(), Job.on(g))); });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (BlockEvent.EntityPlaceEvent e) -> { if (e.getEntity() == g) got(e.getPos().immutable(), 0); if (e.getEntity() == g) cells.add(new Cell(e.getPos().immutable(), e.getBlockSnapshot().getState(), Job.on(g))); });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.LeftClickBlock e) -> { if (e.getEntity() == g && e.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) got("dig " + e.getPos(), (int) Math.min(9999, 1 / g.level().getBlockState(e.getPos()).getDestroyProgress(g, g.level(), e.getPos()))); }); // (begun on the first time: as long as it takes)
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false); // (every word to his mind is a line of the log: an answer, or an event)
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("told", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { String m = e.getMessage().getFormattedMessage(); if (m.startsWith("[Claude body] untold: ")) synchronized (out) { out.add("what his body does: " + m.substring(22, m.indexOf(" for over"))); } if (m.startsWith("[Claude mind] untold: ")) synchronized (out) { out.add("what his ears had: " + m.substring(22, m.indexOf(" at "))); } if (m.startsWith("[Claude guard] the server waits") && (Mind.on(g) || !m.contains(": ClaudeLife."))) /* (without his new head it's the old body that asks there, in a scene's first ticks) */ synchronized (out) { out.add(m.substring(15)); } if (m.startsWith("[Claude mind] ") && (m.contains("-> ") || m.startsWith("[Claude mind] event"))) synchronized (words) { words.append(m).append('\n'); } } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers();
    }
    /** Between a scene's own tick and his body's: a move he has just got gets its job, one that's over is looked at. */
    private static void tick() {
        if (!Body.on()) { job = null; return; }
        if (job != null) { still(); low = Math.min(low, g.getHealth()); if (ours && job.end != null && job.ended < 0) close(); else if (job.ended >= 0) look(); }
        if (job != null) return;
        Job j = Job.on(g); Body b = Body.of(g); String now = b.now(); ours = j == null; if (ours && (now.isEmpty() || g.mind != null && !Body.test)) return;
        job = ours ? Job.start(g, now, true) : j; health = low = g.getHealth(); cells.removeIf(x -> x.in != job); synchronized (words) { words.setLength(0); } had.clear(); been.clear(); most.clear(); gotAt = g.tickCount; still = false;
    }
    private static final Set<Object> had = new HashSet<>(); private static final Map<Object, Integer> been = new HashMap<>(); private static final Map<Item, Integer> most = new HashMap<>(); private static int gotAt; private static boolean still;
    /** He got somewhere, by the world alone: that ground or block for the first time in this job. */
    private static void got(Object what, int ticks) { if (g != null && had.add(what)) gotAt = Math.max(gotAt, g.tickCount + ticks); }
    private static Object crack(String field) { return net.neoforged.fml.util.ObfuscationReflectionHelper.getPrivateValue(net.minecraft.server.level.ServerPlayerGameMode.class, g.gameMode, field); }
    /** Nowhere for more than 5 s, and his body has no reason for it (Body.why) that his mind could hear: 323 s of 31 minutes, the dragon run of 12-23. What his reflexes do with him he hears as it begins; a meal, a bow, a fire and a line in the water take their time. */
    private static void still() {
        Body b = Body.of(g); int t = g.tickCount; String now = b.now(); Integer was = been.put(List.of(g.getBlockX() >> 1, g.getBlockY() >> 1, g.getBlockZ() >> 1), t); if (was == null || t - was > 160) gotAt = Math.max(gotAt, t); /* (by twos: 17 round under the ice stayed inside two cubes of four; and ground he left 8 s ago is new again, so the way back out of a dead end counts and to and fro on a spot doesn't: stage 3211) */
        got(List.of("crack", crack("destroyPos"), crack("lastSentState")), 0); // (a dig begun on his feet and ended afloat takes five times what it said at its start; the crack grows all the same, stages 3211, 3213)
        if (t % 10 == 0) Job.pack(g).forEach((i, n) -> { if (n > most.getOrDefault(i, 0)) { most.put(i, n); gotAt = Math.max(gotAt, t); } });
        if (g.getLastHurtMobTimestamp() > gotAt || b.reflex.does != null || !g.landed() || g.isUsingItem() || g.fishing != null || g.isSleeping() || now.isEmpty() || now.equals("a scene") || now.contains("smelting") || now.contains("in the fire") || now.contains("till it throws you")) gotAt = Math.max(gotAt, t);
        if (still || t - gotAt <= 110 || !b.why(false).isEmpty()) return;
        still = true; out.add("why he gets nowhere: " + now.replaceAll("-?\\d+ -?\\d+ -?\\d+", "x y z")); ClaudeMod.LOGGER.info("[Claude told] nowhere for {} s and no reason: {}, at {}", (t - gotAt) / 20, now, g.position());
    }

    /** Stage 3134 (main, 12-23, 13:20:55: 11.4 s of nothing for everybody on the server): obsidian seen far off, and its land isn't there any more. Nobody has it built for a look. Nor for a `go` there, right to it, near it or by two numbers, nor to say where somebody out there stands (main, 12-26, 10:17: 1.3 s for a `go` 280 off). */
    static boolean st3134(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) Body.test = true; BlockPos o = MindStages.scene(t, 54950, c, h, level, mock); if (t[0] == 1) com.claudemod.entity.body.Guard.WAITS.clear(); if (t[0] == 20) com.claudemod.entity.life.Perception.noteLandmarkTest(c, "obsidian", o.offset(3000, 0, 0));
        BlockPos far = o.offset(3000, 0, 0); String[] to = {"right to it", "\"to\":\"" + Job.xyz(far) + "\",\"within\":0", "near it", "\"to\":\"" + Job.xyz(far) + "\",\"within\":5", "by two numbers", "\"to\":\"" + far.getX() + " " + far.getZ() + "\""};
        if (t[0] == 20) MindStages.lead(said -> { for (int i = 0; i < 6; i += 2) if (said.contains("off you go " + to[i])) return MindStages.call("s" + i, "stop", "") + "," + MindStages.call("g" + i, "go", to[i + 1]); return ""; });
        for (int i = 0; i < 3; i++) if (t[0] == 120 + 60 * i) com.claudemod.llm.ChatListener.respond(mock[0], "off you go " + to[2 * i], false);
        if (t[0] < 300) return true; ClaudeBodyTest.check(c.jobs.stream().filter(j -> j.what.startsWith("go ")).count() == 3, "sent there three times, he had: " + c.jobs.stream().map(j -> j.what + " -> " + j.result).toList());
        com.claudemod.entity.life.Whereabouts.toldQuiet(c, mock[0], net.minecraft.world.phys.Vec3.atBottomCenterOf(far.above(9))); BlockPos under = com.claudemod.director.ClaudeLife.groundUnder(c, mock[0]);
        ClaudeBodyTest.check(far.above(9).equals(under), "somebody's word that he's at " + Job.xyz(far.above(9)) + ", nobody sees the ground there, and he takes it to be at " + under);
        var by = com.claudemod.entity.body.Guard.WAITS.stream().filter(w -> !w.startsWith("ClaudeEntity.") && !w.startsWith("ClaudeSpawner.")).toList(); ClaudeBodyTest.check(by.isEmpty(), "the server had to wait for land for " + by); Body.test = false;
        MindStages.done(stage, t, c, level, o, "obsidian 3000 off, and its land stays as it is; others that had the server wait: " + com.claudemod.entity.body.Guard.WAITS); return true;
    }

    /** Stage 3135 (main, 12-23, 13:12: crouched for 20 s, and he said "standing tall"): afloat with nothing to do, then where it's too low to stand, then a way round a long wall. He feels each in his line about himself, hears of it once, and the way's end says where it led. */
    static boolean st3135(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) Body.test = true; BlockPos o = MindStages.scene(t, 54950, c, h, level, mock), pool = o.offset(8, 0, 0), low = o.offset(-8, 0, 0); var glass = net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState();
        if (t[0] == 15) {
            for (BlockPos p : BlockPos.betweenClosed(pool.offset(-1, 0, -1), pool.offset(1, 4, 1))) level.setBlock(p, p.getX() != pool.getX() || p.getZ() != pool.getZ() ? glass : p.getY() < o.getY() + 3 ? net.minecraft.world.level.block.Blocks.WATER.defaultBlockState() : p.getY() == o.getY() + 4 ? glass : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos p : BlockPos.betweenClosed(low.offset(-1, 0, -1), low.offset(1, 0, 1))) { level.setBlock(p, net.minecraft.world.level.block.Blocks.STONE_SLAB.defaultBlockState(), 2); level.setBlock(p.above(2), glass, 2); }
            for (BlockPos p : BlockPos.betweenClosed(o.offset(3, 0, -16), o.offset(3, 3, 13))) level.setBlock(p, net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState(), 2);
        }
        if (t[0] == 20) { MindStages.lead(said -> said.contains("off you go") ? MindStages.call("a1", "go", "\"to\":\"" + Job.xyz(o.offset(6, 0, -8)) + "\"") : "{\"type\":\"text\",\"text\":\"Yes.\"}"); c.teleportTo(pool.getX() + 0.5, o.getY() + 1, pool.getZ() + 0.5); }
        if (t[0] == 90) { String you = Tools.you(c); ClaudeBodyTest.check(you.contains(" Afloat") && you.contains("you tread water"), "afloat, with nothing to do, and he feels: " + you); c.teleportTo(low.getX() + 0.5, o.getY() + 0.5, low.getZ() + 0.5); }
        if (t[0] == 160) { String you = Tools.you(c); ClaudeBodyTest.check(you.contains(" Crouched on stone slab") && you.contains("no room to stand up"), "on a slab with a block and a half over it, and he feels: " + you); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() - 7.5); }
        if (t[0] == 170) { String you = Tools.you(c); ClaudeBodyTest.check(you.contains(" Standing on grass block.") && !you.contains("By itself"), "on his feet, and he feels: " + you); com.claudemod.llm.ChatListener.respond(mock[0], "off you go", false); }
        if (t[0] < 175) return true; if (c.jobs.isEmpty() || c.jobs.peekLast().ended < 0) { ClaudeBodyTest.check(t[0] < 170 + 20 * 40, "he never got there"); return true; }
        String end = c.jobs.peekLast().result, all = MindStages.api.all(); Body.test = false; MindStages.rules();
        for (String s : List.of("you tread water, your head over it.", "there's no room to stand up here.")) ClaudeBodyTest.check(all.split(Pattern.quote("for 2 s now: ") + "[^.]*" + Pattern.quote(s), -1).length == 2, "told once: " + s + " He heard: " + all);
        ClaudeBodyTest.check(end.contains("the way led ") && end.contains(" blocks for 6"), "round a wall of thirty: " + end); MindStages.done(stage, t, c, level, o, "afloat, crouched, round a wall: he feels it, hears it once, and the way says where it led"); return true;
    }

    /** Stage 3136 (the dragon run of 12-23, 14:15:29, death 69): a way through a dark hall by where he died before: he hears it as he sets out, once, and goes on; a short one in the light says nothing. Then three come at him while he waits, and that wakes him, once. */
    static boolean st3136(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) Body.test = true; BlockPos o = MindStages.scene(t, 54750, c, h, level, mock), far = o.offset(0, 0, 70), fell = far.offset(9, 0, 0); var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(); var log = com.claudemod.entity.life.DeathLog.of(c);
        if (t[0] == 12) { ClaudeBodyTest.basePlatform(level, o.offset(0, 0, 36), 44); for (BlockPos p : BlockPos.betweenClosed(o.offset(-2, 0, 4), o.offset(2, 4, 74))) if (p.getX() == o.getX() - 2 || p.getX() == o.getX() + 2 || p.getY() == o.getY() + 4 || p.getZ() == o.getZ() + 74) level.setBlock(p, stone, 2); }
        if (t[0] == 40) { level.setDayTime(1000); log.clear(); c.mind = null; Mind.of(c).diedOf = "Claude was shot by Skeleton"; com.claudemod.entity.life.DeathLog.died(c, level, fell, List.of()); var d = log.get(0); log.set(0, d.ago(83 * 1200));
            MindStages.lead(said -> said.contains("off you go") ? MindStages.call("a1", "go", "\"to\":\"" + Job.xyz(far) + "\"") : said.contains("a step aside") ? MindStages.call("a2", "go", "\"to\":\"" + Job.xyz(o.offset(-9, 0, 0)) + "\"") : said.contains("wait here") ? MindStages.call("a3", "wait", "\"timeout_seconds\":60") : ""); }
        if (t[0] == 50) com.claudemod.llm.ChatListener.respond(mock[0], "a step aside", false);
        if (t[0] == 110) { ClaudeBodyTest.check(!MindStages.api.all().contains("Your way to "), "a few steps in the light: " + MindStages.api.all()); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.llm.ChatListener.respond(mock[0], "off you go", false); }
        if (t[0] == 140) { String all = MindStages.api.all(); ClaudeBodyTest.check(Pattern.compile("Your way to " + Job.xyz(far) + " takes about 1\\d s, \\d+ of them in pitch dark\\. You died 9 off it, 83 min ago: \"Claude was shot by Skeleton\"\\. You go on\\.").matcher(all).find() && all.contains("is still running"), "he set out into the dark, by where he died, and heard: " + all); }
        if (t[0] < 145) return true; Job j = c.jobs.peekLast(); if (t[0] < 1000 && j != null && j.ended < 0) return true; if (t[0] < 1000) { ClaudeBodyTest.check(j != null && j.result.contains("done") && c.blockPosition().closerThan(far, 3), "the way itself: " + (j == null ? "none" : j.result)); t[0] = 1000; log.clear(); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() - 5.5); c.mind = null; MindStages.lead(said -> said.contains("wait here") ? MindStages.call("a3", "wait", "\"timeout_seconds\":60") : ""); return true; }
        if (t[0] == 1020) com.claudemod.llm.ChatListener.respond(mock[0], "wait here", false);
        if (t[0] == 1040) for (int i = -1; i < 2; i++) { var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.setNoAi(true); z.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER_HELMET)); z.setPersistenceRequired(); z.moveTo(o.getX() + 0.5 + 3 * i, o.getY(), o.getZ() - 14.5); level.addFreshEntity(z); MindStages.foes.add(z); com.claudemod.entity.life.Perception.noteSeenTest(c, z); }
        if (t[0] > 1040) MindStages.foes.forEach(m -> { ((net.minecraft.world.entity.Mob) m).setTarget(c); com.claudemod.entity.life.Perception.noteSeenTest(c, m); }); if (t[0] < 1240) return true;
        String all = MindStages.api.all(); Body.test = false; MindStages.rules(); long n = MindStages.api.heard.stream().filter(s -> s.contains(" on you at once: a zombie ")).count();
        ClaudeBodyTest.check(n == 1, "three on him for ten seconds, and he heard it " + n + " times: " + all); MindStages.done(stage, t, c, level, o, "into the dark and by where he died: told as he sets out; three on him at once: told once"); return true;
    }

    /** Stage 3137: his own list. Two lines on it, one about the Nether; he reads the one about a spot as he sets out for there, the Nether's as he goes to a portal, all of it after a death, with a question to himself; and it's still his after a restart. */
    static boolean st3137(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) Body.test = true; BlockPos o = MindStages.scene(t, 54750, c, h, level, mock), hole = o.offset(9, 0, 9), gate = o.offset(-10, 0, 0); String boots = "\"gold boots on first\" (137 30 56, the_nether)", creeper = "\"a creeper sat in here\" (" + Job.xyz(hole) + ", overworld)";
        if (t[0] == 20) { com.claudemod.entity.life.DeathLog.of(c).clear(); level.setDayTime(1000); c.mind = null; level.setBlock(gate, net.minecraft.world.level.block.Blocks.NETHER_PORTAL.defaultBlockState(), 2);
            MindStages.lead(said -> said.contains("one:") ? MindStages.call("a1", "note", "\"add\":\"gold boots on first\",\"at\":\"137 30 56 in the nether\"") : said.contains("two:") ? MindStages.call("a2", "note", "\"add\":\"a creeper sat in here\",\"at\":\"" + Job.xyz(hole) + "\"") : said.contains("three:") ? MindStages.call("a3", "note", "\"out\":7") : said.contains("four:") ? MindStages.call("a4", "go", "\"to\":\"" + Job.xyz(o.offset(9, 0, 0)) + "\"") : said.contains("five:") ? MindStages.call("a5", "go", "\"to\":\"" + Job.xyz(gate.offset(2, 0, 0)) + "\"") : ""); }
        String[] say = {"one:", "two:", "three:", "four:", "five:"}; if (t[0] >= 40 && t[0] < 40 + 100 * say.length && (t[0] - 40) % 100 == 0) com.claudemod.llm.ChatListener.respond(mock[0], say[(t[0] - 40) / 100], false);
        if (t[0] == 559) { BlockPos end = o.offset(0, 0, 12); level.setBlock(end, net.minecraft.world.level.block.Blocks.END_PORTAL.defaultBlockState(), 2); String to = Mind.of(c).noted(List.of(end)); level.setBlock(end, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2); ClaudeBodyTest.check(!to.contains(boots), "at an End portal he heard of the Nether: " + to); }
        if (t[0] == 560) { level.setBlock(gate, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2); c.justRespawned = true; } if (t[0] < 600) return true;
        String all = MindStages.api.all(), list = Mind.of(c).list(); var kept = Mind.of(c).keep(); c.mind = null; Mind.of(c).back(kept); String after = Mind.of(c).list(); Body.test = false; MindStages.rules();
        ClaudeBodyTest.check(list.equals("\nYour list: 1. " + boots + "; 2. " + creeper + "."), "his list: " + list); ClaudeBodyTest.check(after.equals(list), "after a restart: " + after); ClaudeBodyTest.check(all.contains("there's no line 7 on it."), "a line that isn't there: " + all);
        ClaudeBodyTest.check(all.contains(" s. On your list about it: " + creeper + ". You go on."), "off to the creeper's hole he heard: " + all); ClaudeBodyTest.check(all.contains(" s. On your list about it: " + boots + ". You go on."), "off to the portal, seconds after the creeper's hole, he heard: " + all);
        ClaudeBodyTest.check(all.contains(list + "\nWhat led to it, and what will you do differently?"), "after his death he heard: " + all); var log = com.claudemod.entity.life.DeathLog.of(c); log.clear(); var fell = new net.minecraft.world.entity.item.ItemEntity(level, o.getX() + 6.5, o.getY(), o.getZ() + 0.5, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 3)); level.addFreshEntity(fell); com.claudemod.entity.life.DeathLog.died(c, level, o, List.of(fell)); com.claudemod.entity.life.DeathLog.died(c, level, fell.blockPosition(), List.of());
        boolean his = com.claudemod.entity.life.DeathLog.itemsOf(c, level, log.get(0)).contains(fell); fell.discard(); log.clear(); ClaudeBodyTest.check(his, "he died again with nothing on him, nearer to his things, and they were no longer his pile's"); MindStages.done(stage, t, c, level, o, "his own list: told by the spot, at a portal, after a death, and still there after a restart"); return true;
    }

    private static int salmon;
    /** Stage 3491 (main, 12-25, 01:02 and 02:52: told how to branch, he dug six that way, his talk was shortened, and he had to ask for all of it once more). His chat window is there for him as for any player: the last hundred lines, and with words all there ever were; his own lines too, nothing he wasn't sent. */
    static boolean st3491(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) Body.test = true; BlockPos o = MindStages.scene(t, 55350, c, h, level, mock); var all = level.getServer().getPlayerList();
        java.util.function.Consumer<String> says = x -> all.broadcastChatMessage(net.minecraft.network.chat.PlayerChatMessage.unsigned(mock[0].getUUID(), x), mock[0], net.minecraft.network.chat.ChatType.bind(net.minecraft.network.chat.ChatType.CHAT, mock[0]));
        if (t[0] == 20) { says.accept("Branches three apart, torch in every fifth"); MindStages.lead(said -> said.contains("zero:") ? MindStages.call("a0", "say", "\"text\":\"three apart then\"") : said.contains("one:") ? MindStages.call("a1", "look", "\"at\":\"chat\"") : said.contains("two:") ? MindStages.call("a2", "look", "\"at\":\"chat branches torch\"") : said.contains("three:") ? MindStages.call("a3", "look", "\"at\":\"chat 12 pineapple\"") : ""); }
        if (t[0] == 40) { for (int i = 1; i <= 120; i++) says.accept("line " + i + " of many"); mock[0].sendSystemMessage(net.minecraft.network.chat.Component.literal("not for his eyes")); c.sendSystemMessage(net.minecraft.network.chat.Component.literal("over his hotbar"), true); }
        String[] say = {"zero:", "one:", "two:", "three:"}; if (t[0] >= 60 && t[0] < 60 + 30 * say.length && (t[0] - 60) % 30 == 0) com.claudemod.llm.ChatListener.respond(mock[0], say[(t[0] - 60) / 30], false); if (t[0] < 60) return true; String read = MindStages.api.all();
        if (t[0] == 118) ClaudeBodyTest.check(read.contains("line 120 of many | ") && read.contains(": three apart then") && !read.contains("line 21 of many") && !read.contains("Branches three apart"), "the last hundred lines, he read: " + read); if (t[0] < 180) return true;
        Body.test = false; MindStages.rules(); ClaudeBodyTest.check(read.contains(": Branches three apart, torch in every fifth"), "asked for branches and torch: " + read); ClaudeBodyTest.check(read.matches("(?s).*No line in your chat has [^a-z]*12 pineapple.*"), "of what nobody wrote: " + read);
        ClaudeBodyTest.check(!read.contains("not for his eyes") && !read.replace("[game] \"over his hotbar\"", "").contains("over his hotbar"), "what no chat window of his held: " + read); MindStages.done(stage, t, c, level, o, "he reads his chat window, and with words what was written long before it"); return true;
    }
    /** Stage 3229 (main, 12-25, 02:41: "you've been eating my pineapple garden", and he said he had, then that he hadn't; he'd had one, and nothing to look it up in). He eats one, asks the game's own statistics, and its number is right, also in what the game has saved for the next start. */
    static boolean st3229(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) Body.test = true; BlockPos o = MindStages.scene(t, 54750, c, h, level, mock); var fish = net.minecraft.world.item.Items.COOKED_SALMON; var eaten = net.minecraft.stats.Stats.ITEM_USED.get(fish);
        if (t[0] == 20) { salmon = c.getStats().getValue(eaten); c.awardStat(net.minecraft.stats.Stats.ENTITY_KILLED_BY.get(net.minecraft.world.entity.EntityType.HUSK)); c.getInventory().clearContent(); c.getInventory().add(new net.minecraft.world.item.ItemStack(fish, 3)); c.getFoodData().setFoodLevel(14);
            MindStages.lead(said -> said.contains("one:") ? MindStages.call("a1", "look", "\"at\":\"statistics cooked salmon\"") : said.contains("two:") ? MindStages.call("a2", "look", "\"at\":\"statistics husks\"") : said.contains("three:") ? MindStages.call("a3", "look", "\"at\":\"statistics\"") : said.contains("four:") ? MindStages.call("a4", "look", "\"at\":\"statistics pineapple\"") : ""); }
        if (t[0] == 100) ClaudeBodyTest.check(c.getInventory().countItem(fish) == 2, "setup: he hasn't eaten one");
        String[] say = {"one:", "two:", "three:", "four:"}; if (t[0] >= 110 && t[0] < 110 + 30 * say.length && (t[0] - 110) % 30 == 0) com.claudemod.llm.ChatListener.respond(mock[0], say[(t[0] - 110) / 30], false); if (t[0] < 240) return true;
        String all = MindStages.api.all(); Body.test = false; MindStages.rules(); level.getServer().getPlayerList().saveAll(); var saved = new net.minecraft.stats.ServerStatsCounter(level.getServer(), level.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_STATS_DIR).resolve(c.getUUID() + ".json").toFile());
        ClaudeBodyTest.check(all.contains("eaten or used cooked_salmon " + (salmon + 1)), "asked how many he has eaten, he read: " + all); ClaudeBodyTest.check(all.contains("killed by husk " + c.getStats().getValue(net.minecraft.stats.Stats.ENTITY_KILLED_BY.get(net.minecraft.world.entity.EntityType.HUSK))), "asked about husks: " + all);
        ClaudeBodyTest.check(all.matches("(?s).*Time Played [\\d.]+ .*"), "the general page: " + all); ClaudeBodyTest.check(all.contains("The game has counted nothing with \\\"pineapple\\\" in it") || all.contains("The game has counted nothing with \"pineapple\" in it"), "of what he never had: " + all);
        ClaudeBodyTest.check(saved.getValue(eaten) == salmon + 1, "saved for the next start: " + saved.getValue(eaten) + " of " + (salmon + 1)); MindStages.done(stage, t, c, level, o, "the game's own count of what he has eaten, of a mob's kills, the general page, and it outlasts a restart"); return true;
    }

    private static int early, there;
    /** Stage 3138: set down on land nobody has been to, a move of his at the ready. Till that land is let go, and its creatures can be found, he presses nothing; then he goes on with it. */
    static boolean st3138(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = true; early = there = 0; } BlockPos o = MindStages.scene(t, 54750, c, h, level, mock), far = o.offset(7000 + c.getRandom().nextInt(200) * 32, 0, 0);
        if (t[0] == 12) MindStages.lead(said -> ""); if (t[0] == 40) { level.setBlock(far.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2); c.teleportTo(far.getX() + 0.5, far.getY(), far.getZ() + 0.5);
            Body.of(c).take(new com.claudemod.body.Move() { @Override public com.claudemod.body.End tick(ClaudeEntity g, com.claudemod.body.Keys k) { if (level.isPositionEntityTicking(g.blockPosition())) there++; else early++; return null; } @Override public String now() { return "a scene"; } }); }
        if (t[0] < 41 || there < 20 && t[0] < 600) return true; Body.of(c).stop(); Body.test = false; MindStages.rules();
        ClaudeBodyTest.check(early == 0, "a hand at work for " + early + " ticks on land the game finds no creature in yet"); ClaudeBodyTest.check(there >= 20, "and then he never went on: " + there + " ticks"); MindStages.done(stage, t, c, level, o, "no key on land that isn't let go yet, and then on with it"); return true;
    }

    private static int over; private static net.minecraft.server.level.ServerLevel to;
    /** Stage 3586 (main, 12-27: one tick of 4.7 s as he came back through a portal): his world changes in the middle of his own tick, by a portal, then by something that hurts him in his step and sends him off. The rest of that tick asks nothing of the block he stood on over there: the land around that spot isn't fetched in the world he came to. */
    static boolean st3586(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = true; over = 0; wrong.clear(); } BlockPos o = MindStages.scene(t, 54750, c, h, level, mock), in = o.offset(0, 0, over == 0 ? -4 : 60); var B = net.minecraft.world.level.block.Blocks.OBSIDIAN; if (t[0] == 12) { MindStages.lead(said -> ""); to = null; }
        if (t[0] == 20) for (int x = -1; x <= 2; x++) for (int y = -1; y <= 3; y++) level.setBlock(in.offset(x, y, 0), (over > 0 ? y < 0 ? net.minecraft.world.level.block.Blocks.MAGMA_BLOCK /* (hurt by what stands in his box, the game itself goes on to look at the next spot of it, for any player) */ : net.minecraft.world.level.block.Blocks.AIR : x < 0 || x > 1 || y < 0 || y > 2 ? B : net.minecraft.world.level.block.Blocks.NETHER_PORTAL).defaultBlockState(), 2 | 16);
        if (t[0] == 40) { left = new net.minecraft.world.level.ChunkPos(in).toLong(); who = ""; c.setHealth(20); c.setPortalCooldown(0); if (over > 0) { to = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); to.getChunk(0, 0); } c.teleportTo(level, in.getX() + 0.5, in.getY(), in.getZ() + 0.5, 0f, 0f); }
        if (t[0] < 41 || c.level() == level && t[0] < 1200) return true; String how = over == 0 ? "through a portal" : "sent off in his step"; to = null;
        if (c.level() == level) wrong.add(how + ": he never went"); else if (((net.minecraft.server.level.ServerLevel) c.level()).getChunkSource().getChunkNow(in.getX() >> 4, in.getZ() >> 4) != null) wrong.add(how + ": the land round the spot he left was fetched in the " + c.level().dimension().location().getPath() + ": " + who);
        ClaudeMod.LOGGER.info("[Claude test] 3586 {}: {} ticks, red so far {}", how, t[0], wrong); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); if (over++ == 0) { t[0] = 13; return true; }
        Body.test = false; MindStages.rules(); ClaudeBodyTest.check(wrong.isEmpty(), wrong.toString()); MindStages.done(stage, t, c, level, o, "a portal and a hurt that sends him off, both in his own tick, and no land fetched for the spot he left"); return true;
    }
    /** Who asked for the land there. */ private static long left = Long.MAX_VALUE; private static String who = "";
    static { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ChunkEvent.Load e) -> { if (e.getChunk().getPos().toLong() == left && e.getLevel() instanceof net.minecraft.server.level.ServerLevel l && l.dimension() == net.minecraft.world.level.Level.NETHER) who = StackWalker.getInstance().walk(s -> s.map(f -> f.getClassName().replaceFirst(".*\\.", "") + "." + f.getMethodName() + ":" + f.getLineNumber()).filter(f -> f.matches("(Entity|LivingEntity|Player|ServerPlayer|ClaudeEntity|BlockCollisions)\\..*")).limit(9).toList()).toString(); }); }
    static { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) -> { if (to == null || !(e.getEntity() instanceof ClaudeEntity c)) return; var there = to; to = null; e.setCanceled(true); c.changeDimension(new net.minecraft.world.level.portal.DimensionTransition(there, new net.minecraft.world.phys.Vec3(8.5, 120, 8.5), net.minecraft.world.phys.Vec3.ZERO, 0, 0, net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING)); }); }
    private static final java.util.List<String> wrong = new java.util.ArrayList<>();
    private static int poured, woke;
    /** Stage 3140 (the dragon run of 12-23, 16:55 to 17:08: 378 rows `until lava`, lava popping beside him, and he was told of none). A pool closed off beside his tunnel: he hears of it while he digs, once, the tunnel goes on, and `look lava` says it too. Lava that drips through a ceiling before him: told, once. A zombie behind rock that he watches for: by ear it wakes him too. */
    static boolean st3140(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = true; poured = woke = 0; } BlockPos o = MindStages.scene(t, 54750, c, h, level, mock), pool = o.offset(8, 0, -9), roof = o.offset(0, 5, 3); var B = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(); var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(); var lava = net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState();
        if (t[0] == 12) { WalkStages.fill(level, o.offset(2, -1, -12), o.offset(24, 6, 6), B); c.getInventory().setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE)); c.getInventory().setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 64));
            MindStages.lead(said -> { if (woke == 0 && said.contains("By ear, out of your sight: lava")) woke = t[0]; return said.contains("dig on") ? MindStages.call("a1", "tunnel", "\"way\":\"east\",\"length\":14,\"until\":\"lava\"") : said.contains("sight: lava") ? MindStages.call("a2", "look", "\"at\":\"lava\"") : said.contains("mind the zombies") ? MindStages.call("a3", "look", "\"at\":\"zombie\",\"watch\":true") : said.contains("sight: zombie") ? MindStages.call("a4", "look", "\"at\":\"zombie\"") : ""; }); }
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "dig on", false); if (t[0] < 1500 && poured == 0) { if (t[0] > 80 && c.getX() > o.getX() + 2 || t[0] == 400) { WalkStages.fill(level, pool, pool.offset(4, 1, 3), air); WalkStages.fill(level, pool, pool.offset(4, 0, 3), lava); poured = t[0]; } return true; }
        Job j = c.jobs.peekLast(); if (t[0] < 1500) { if (j == null || j.ended < 0) return true; String all = MindStages.api.all(); ClaudeBodyTest.check(woke > 0 && woke - poured < 200, "a pool of lava behind the wall of his tunnel at " + poured + ", and he heard of it at " + woke + ": " + all); ClaudeBodyTest.check(j.result.contains("done") && !j.result.contains("so you stopped"), "the tunnel itself: " + j.result);
            ClaudeBodyTest.check(MindStages.api.heard.stream().filter(x -> x.contains("By ear, out of your sight: lava, about ")).count() == 1 && all.contains(" You heard lava near "), "told once, and in his look: " + all);
            t[0] = 1500; WalkStages.fill(level, o.offset(2, 0, -12), o.offset(24, 6, 6), air); WalkStages.fill(level, roof.offset(-2, -1, -2), roof.offset(2, 1, 2), B); WalkStages.fill(level, roof.offset(-1, 0, -1), roof.offset(1, 0, 1), lava); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() - 2.5, 0f, 0f); return true; }
        if (t[0] == 1800) { com.claudemod.llm.ChatListener.respond(mock[0], "mind the zombies", false); WalkStages.fill(level, o.offset(8, 0, -9), o.offset(12, 4, -5), B); WalkStages.fill(level, o.offset(10, 0, -7), o.offset(10, 1, -7), air); }
        if (t[0] == 1840) { var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.setNoAi(true); z.setPersistenceRequired(); z.moveTo(o.getX() + 10.5, o.getY(), o.getZ() - 6.5); level.addFreshEntity(z); MindStages.foes.add(z); level.playSound(null, z.getX(), z.getY(), z.getZ(), net.minecraft.sounds.SoundEvents.ZOMBIE_AMBIENT, net.minecraft.sounds.SoundSource.HOSTILE, 1, 1); }
        if (t[0] < 1900) return true; String all = MindStages.api.all(); Body.test = false; MindStages.rules();
        ClaudeBodyTest.check(MindStages.api.heard.stream().filter(x -> x.contains("[world] Lava drips from the ceiling at ")).count() == 1, "lava dripped through the ceiling before him, and he heard: " + all); ClaudeBodyTest.check(all.contains("By ear, out of your sight: zombie, about 1") && all.contains(" You heard zombie near "), "a zombie behind the rock, watched for, and he heard: " + all);
        MindStages.done(stage, t, c, level, o, "lava by ear beside his tunnel, lava dripping through the ceiling, a zombie by ear: told, each once"); return true;
    }

    private static Object late; private static Object read() { try { var f = com.claudemod.director.Lore.class.getDeclaredField("readFor"); f.setAccessible(true); return f.get(null); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } }
    /** Stage 3141 ("everything should get to his head", the user, 12-23, 17:17): all his senses in one scene, while he stands by. A cow before him; a zombie in the rock, then the same at a third of the way; a blast, a sculk shrieker and a block broken behind his back; an effect that hurts as it begins and a good one as it's about to end, at once; a shield three blows have taken 18 of 200 uses off. Each once, and nothing his ears had is untold (Mind.untold: red by itself). */
    static boolean st3141(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = true; poured = woke = 0; } BlockPos o = MindStages.scene(t, 54780, c, h, level, mock); var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        if (t[0] == 12) { WalkStages.fill(level, o.offset(3, 0, -3), o.offset(18, 5, 3), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()); for (int x : new int[] {5, 15}) WalkStages.fill(level, o.offset(x, 0, 0), o.offset(x, 1, 0), air); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f);
            MindStages.lead(said -> { if (said.contains("On you: Slowness")) woke = t[0]; if ((said.contains("On you: Speed, 9 s.") || said.contains("On you: Speed, 10 s.")) && poured == 0) poured = t[0]; return said.contains("stand by") ? MindStages.call("a1", "wait", "\"timeout_seconds\":60") : said.contains("well?") ? "{\"type\":\"text\",\"text\":\"Well.\"}" : MindStages.call("b" + t[0], "wait", "\"timeout_seconds\":60"); }); }
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "stand by", false);
        if (t[0] == 50) { late = read(); var rm = level.getServer().getRecipeManager(); rm.replaceRecipes(List.copyOf(rm.getRecipes())); } if (t[0] == 470) ClaudeBodyTest.check(late != null && read() != null && read() != late, "a mod put its recipes in late, and nobody read them anew before he asks: he'd stand the server still for it"); // (Lore.ahead)
        if (t[0] == 60) { var cow = net.minecraft.world.entity.EntityType.COW.create(level); cow.setNoAi(true); cow.moveTo(o.getX() + 0.5, o.getY(), o.getZ() + 9.5); level.addFreshEntity(cow); MindStages.foes.add(cow); }
        if (t[0] == 140 || t[0] == 200) { double x = o.getX() + (t[0] == 140 ? 15.5 : 5.5); if (t[0] == 140) { var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.setNoAi(true); z.setPersistenceRequired(); z.moveTo(x, o.getY(), o.getZ() + 0.5); level.addFreshEntity(z); MindStages.foes.add(z); } else MindStages.foes.get(1).moveTo(x, o.getY(), o.getZ() + 0.5); level.playSound(null, x, o.getY(), o.getZ() + 0.5, net.minecraft.sounds.SoundEvents.ZOMBIE_AMBIENT, net.minecraft.sounds.SoundSource.HOSTILE, 1, 1); }
        if (t[0] == 180) com.claudemod.llm.ChatListener.respond(mock[0], "stand by", false); if (t[0] == 230) level.playSound(null, o.getX() + 5.5, o.getY(), o.getZ() + 0.5, net.minecraft.sounds.SoundEvents.ZOMBIE_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 1, 1);
        if (t[0] == 260) { c.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 500)); c.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 300)); }
        if (t[0] == 300) { var shield = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHIELD); shield.setDamageValue(136); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, shield); } if (t[0] == 340 || t[0] == 350 || t[0] == 360) c.getOffhandItem().setDamageValue(c.getOffhandItem().getDamageValue() + 6);
        if (t[0] == 390) { level.levelEvent(3007, o.offset(0, 1, -12), 0); level.levelEvent(2001, o.offset(0, 1, -8), net.minecraft.world.level.block.Block.getId(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState())); }
        if (t[0] == 400) level.explode(null, o.getX() + 0.5, o.getY() + 1, o.getZ() - 20.5, 1, net.minecraft.world.level.Level.ExplosionInteraction.NONE);
        if (t[0] == 440) com.claudemod.llm.ChatListener.respond(mock[0], "well?", false); if (t[0] < 480) return true;
        List<String> heard = MindStages.api.heard; String all = MindStages.api.all(); Body.test = false; MindStages.rules(); MindStages.foes.forEach(net.minecraft.world.entity.Entity::discard); MindStages.foes.clear();
        for (String s : List.of("Your shield is going fast: 1\\d\\d of 336 uses left, 6 each time, gone in about \\d\\d s at this rate", "New to your eyes: cow at ", "zombie, about 1\\d east(, \\w+)?, near [^;.]*(;|\\.)", "zombie, about \\d east[^;.]*, nearer than before", "explode, about \\d\\d north", "sculk_shrieker shriek, about 1\\d north", "stone break, about \\d north")) { long n = heard.stream().mapToLong(x -> Pattern.compile(s).matcher(x).results().count()).sum(); ClaudeBodyTest.check(n == 1, "\"" + s + "\" " + n + " times: " + all); }
        ClaudeBodyTest.check(woke > 260 && woke < 300 && poured > 340 && poured < 400, "Slowness begun at 260, heard at " + woke + "; Speed down to 10 s at 360, heard at " + poured + ": " + all);
        MindStages.done(stage, t, c, level, o, "a cow, a zombie by ear and nearer, a blast, a shrieker, a block broken, Slowness as it began, Speed as it ran out: told, each once"); return true;
    }

    /** Stage 3142 (the dragon run of 12-23, 20:45 to 20:54: his own eye of ender came back to him as "By ear, out of your sight: ender_eye launch, about 2 south", five times; and a herd he watched for woke him animal by animal, ten answers of nothing but `wait` in 30 s). What he throws himself is no news. The first cow he watches for wakes him; one beside it a second later and its moo ride along; one far from both wakes him again. */
    static boolean st3142(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = true; poured = woke = 0; } BlockPos o = MindStages.scene(t, 54810, c, h, level, mock);
        if (t[0] == 12) { c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); MindStages.lead(said -> said.contains("mind the cows") ? MindStages.call("a1", "look", "\"at\":\"cow\",\"watch\":true") : "{\"type\":\"text\",\"text\":\"Well.\"}"); }
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "mind the cows", false);
        if (t[0] == 80) { var eye = new net.minecraft.world.entity.projectile.EyeOfEnder(level, c.getX(), c.getY(0.5), c.getZ()); eye.setItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ENDER_EYE)); eye.signalTo(o.offset(0, 0, 60)); level.addFreshEntity(eye); level.playSound(null, c.getX(), c.getY(), c.getZ(), net.minecraft.sounds.SoundEvents.ENDER_EYE_LAUNCH, net.minecraft.sounds.SoundSource.NEUTRAL, 0.5f, 0.4f); } // (as EnderEyeItem.use does it)
        if (t[0] == 239) woke = MindStages.api.heard.size(); if (t[0] == 339) poured = MindStages.api.heard.size();
        if (t[0] == 240 || t[0] == 270 || t[0] == 340) { var cow = net.minecraft.world.entity.EntityType.COW.create(level); cow.setNoAi(true); cow.moveTo(o.getX() + (t[0] == 270 ? 4.5 : 0.5), o.getY(), o.getZ() + (t[0] == 340 ? 48.5 : 9.5)); level.addFreshEntity(cow); MindStages.foes.add(cow); }
        if (t[0] == 300) level.playSound(null, o.getX() + 0.5, o.getY(), o.getZ() - 4.5, net.minecraft.sounds.SoundEvents.COW_AMBIENT, net.minecraft.sounds.SoundSource.NEUTRAL, 1, 1); // (behind his back)
        if (t[0] < 400) return true; int end = MindStages.api.heard.size(); String all = MindStages.api.all(); Body.test = false; MindStages.rules(); MindStages.foes.forEach(net.minecraft.world.entity.Entity::discard); MindStages.foes.clear();
        ClaudeBodyTest.check(!all.contains("ender_eye launch"), "his own throw came to his ears as somebody's: " + all);
        ClaudeBodyTest.check(poured - woke == 1, "a cow, another beside it, a moo: " + (poured - woke) + " times awake: " + all);
        ClaudeBodyTest.check(end - poured == 1 && all.contains("watching for: cow at ") && all.lastIndexOf("watching for: cow at ") != all.indexOf("watching for: cow at "), "one 39 blocks further on: " + (end - poured) + " times awake: " + all);
        MindStages.done(stage, t, c, level, o, "his own throw no news, a herd wakes him once, one far from it again"); return true;
    }

    private static int leg, since; private static final String OTHERS = "Picked up by others: ";
    /** That player takes all of it that can be taken, as the game has it when he runs over it. */
    private static void takes(net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer who, BlockPos o, Item what) { level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(20), i -> i.getItem().is(what)).forEach(i -> i.playerTouch(who)); }
    private static void lay(net.minecraft.server.level.ServerLevel level, BlockPos p, Item what, int n) { var i = new net.minecraft.world.entity.item.ItemEntity(level, p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5, new net.minecraft.world.item.ItemStack(what, n), 0, 0, 0); i.setPickUpDelay(10); level.addFreshEntity(i); }
    private static void beast(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> k, BlockPos p) { var m = k.create(level); m.setNoAi(true); m.setPersistenceRequired(); m.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5); level.addFreshEntity(m); MindStages.foes.add(m); }
    /**
     * Stage 3143 (main, 12-23, 23:31:52: two beds he was asked to take, broken at their foot; they fell at the head's cell and the player picked them up beside him. He heard "The white_bed gave nothing", "0 of 2", and had to ask who had them).
     * What a block of two cells lets fall is his wherever it falls. Who takes a thing before his eyes he sees, and how many: in a job's result, and what whom he's with took counts as fetched, a fox's doesn't; with his hands free in one line, once; behind a wall not at all.
     */
    static boolean st3143(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = true; leg = 0; since = 40; } BlockPos o = MindStages.scene(t, 54840, c, h, level, mock); if (t[0] < 12) return true; var at = o.offset(7, 0, 0);
        if (t[0] == 12) { c.setTarget(mock[0]); for (int z = -1; z < 1; z++) for (var part : net.minecraft.world.level.block.state.properties.BedPart.values()) level.setBlock(o.offset(part == net.minecraft.world.level.block.state.properties.BedPart.FOOT ? 4 : 5, 0, z), net.minecraft.world.level.block.Blocks.WHITE_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.EAST).setValue(net.minecraft.world.level.block.BedBlock.PART, part), 2 | 16);
            WalkStages.fill(level, o.offset(-10, 0, -1), o.offset(-8, 2, 1), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()); level.setBlock(o.offset(-9, 0, 0), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            MindStages.lead(said -> said.contains("take the beds") ? MindStages.call("a1", "collect", "\"what\":\"white_bed\",\"count\":2,\"theirs\":true") : said.contains("the sponges now") ? MindStages.call("b1", "collect", "\"what\":\"sponge\",\"count\":2,\"theirs\":true") : said.contains("fetch the bones") ? MindStages.call("c1", "pick_up", "\"what\":\"bone\"") : "{\"type\":\"text\",\"text\":\"Well.\"}"); }
        mock[0].teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 90f, 0f); int s = t[0] - since; Job j = c.jobs.peekLast(); boolean over = j != null && j.ended >= 0; ClaudeBodyTest.check(s < 20 * 30, "leg " + leg + " never ended: " + MindStages.api.all());
        switch (leg) {
            case 0 -> { if (s == 0) com.claudemod.llm.ChatListener.respond(mock[0], "take the beds", false); takes(level, mock[0], o, net.minecraft.world.item.Items.WHITE_BED); if (!over) return true;
                ClaudeBodyTest.check(!MindStages.api.all().contains("gave nothing"), "two beds lay there, and he heard: " + MindStages.api.all()); ClaudeBodyTest.check(j.end.ok() && j.result.contains(OTHERS + "test-mock-player 2 white_bed."), "they took both beds before his eyes, and it is " + j.result); }
            case 1 -> { if (s == 5) { c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); beast(level, net.minecraft.world.entity.EntityType.FOX, o.offset(8, 0, 5)); beast(level, net.minecraft.world.entity.EntityType.VILLAGER, o.offset(8, 0, -5)); beast(level, net.minecraft.world.entity.EntityType.FOX, o.offset(-9, 0, 0)); level.setBlock(o.offset(10, 0, 2), net.minecraft.world.level.block.Blocks.HOPPER.defaultBlockState(), 2); }
                if (s == 20) { lay(level, o.offset(8, 0, 5), net.minecraft.world.item.Items.FEATHER, 1); lay(level, o.offset(8, 0, -5), net.minecraft.world.item.Items.WHEAT, 3); lay(level, o.offset(-9, 0, 0), net.minecraft.world.item.Items.STICK, 1); lay(level, o.offset(10, 6, 2), net.minecraft.world.item.Items.DIRT, 2); }
                if (s == 20 || s == 60) lay(level, o.offset(6, 0, -2), net.minecraft.world.item.Items.COBBLESTONE, 2); takes(level, mock[0], o, net.minecraft.world.item.Items.COBBLESTONE);
                if (s == 100) com.claudemod.llm.ChatListener.respond(mock[0], "any news", false); if (s < 140) return true; String all = MindStages.api.all(), line = all.lines().filter(x -> x.contains("[body] " + OTHERS)).findFirst().orElse("");
                for (String w : List.of("test-mock-player 4 cobblestone", "the fox 1 feather", "the villager 3 wheat", "the hopper at " + Job.xyz(o.offset(10, 0, 2)) + " 2 dirt")) ClaudeBodyTest.check(line.contains(w), "\"" + w + "\" isn't in what he heard: " + all); ClaudeBodyTest.check(!all.contains("stick"), "he saw through a wall: " + all); }
            case 2 -> { if (s == 5) { MindStages.foes.forEach(net.minecraft.world.entity.Entity::discard); MindStages.foes.clear(); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); for (int z : new int[] {-3, 3}) level.setBlock(o.offset(4, 0, z), net.minecraft.world.level.block.Blocks.SPONGE.defaultBlockState(), 2); beast(level, net.minecraft.world.entity.EntityType.FOX, o.offset(5, 0, 3)); }
                if (s == 10) com.claudemod.llm.ChatListener.respond(mock[0], "the sponges now", false); level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o.offset(4, 0, -3)).inflate(2), i -> i.getItem().is(net.minecraft.world.item.Items.SPONGE)).forEach(i -> i.playerTouch(mock[0])); if (j.id < 2 || !over) return true;
                ClaudeBodyTest.check(!j.end.ok() && j.result.contains("1 of 2") && j.result.contains("test-mock-player 1 sponge") && j.result.contains("the fox 1 sponge"), "one sponge went to whom he's with and one to a fox, and it is " + j.result); }
            default -> { if (s == 5) { c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); for (int z = -3; z < 4; z += 3) lay(level, o.offset(12, 0, z), net.minecraft.world.item.Items.BONE, 1); }
                if (s == 20) com.claudemod.llm.ChatListener.respond(mock[0], "fetch the bones", false); if (j.id < 3 || !over && c.tickCount - j.began < 8) return true; takes(level, mock[0], o, net.minecraft.world.item.Items.BONE); if (!over) return true; String all = MindStages.api.all(); Body.test = false; MindStages.rules(); MindStages.foes.forEach(net.minecraft.world.entity.Entity::discard); MindStages.foes.clear();
                ClaudeBodyTest.check(j.end.ok() && j.result.contains(OTHERS + "test-mock-player 3 bone."), "they took the bones he was on his way to, and it is " + j.result);
                MindStages.done(stage, t, c, level, o, "who took what before his eyes, in a job's result and out of one: the player, a fox, a villager, a hopper; not behind a wall"); return true; }
        }
        leg++; since = t[0]; return true;
    }

    private static final String WHY = "isn't getting on: you don't get a blow at the zombie"; private static int times;
    /** Stage 3132 (the dragon run of 12-23, 12:09:19: 62 s before two hoglins without a blow, and all he heard after 30 s was "nothing gained"): one hangs in the air over his reach. He hears why within 8 s, once, and the failed end names it. */
    static boolean st3132(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) Body.test = true; BlockPos o = MindStages.scene(t, 54950, c, h, level, mock);
        if (t[0] == 10) { var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.setNoAi(true); z.setNoGravity(true); z.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER_HELMET)); z.setPersistenceRequired(); z.moveTo(o.getX() + 4.5, o.getY() + 6, o.getZ() + 0.5); level.addFreshEntity(z); MindStages.foes.add(z); com.claudemod.entity.life.Perception.noteSeenTest(c, z); }
        if (t[0] == 20) { MindStages.lead(said -> { if (said.contains(WHY)) times++; return said.contains("get it") ? MindStages.call("a1", "fight", "\"who\":\"zombie\"") : said.contains(WHY) ? "{\"type\":\"text\",\"text\":\"I wait for it.\"}" : ""; }); times = 0; } // (left without an answer, the same message goes out again with the next one)
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "get it", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); boolean over = !c.jobs.isEmpty() && c.jobs.peekLast().ended >= 0;
        ClaudeBodyTest.check(times > 0 || t[0] < 40 + 20 * 9 && !over, "he gets no blow at it, and nobody told him why: " + all); if (!over) { ClaudeBodyTest.check(t[0] < 40 + 20 * 40, "it never ended"); return true; }
        String end = c.jobs.peekLast().result; Body.test = false; MindStages.rules(); MindStages.foes.forEach(net.minecraft.world.entity.Entity::discard); MindStages.foes.clear();
        ClaudeBodyTest.check(times == 1, "told " + times + " times why: " + all); ClaudeBodyTest.check(end.contains("doesn't come nearer") && end.contains("Before that: you don't get a blow"), "the end: " + end);
        MindStages.done(stage, t, c, level, o, "told why within 8 s, once, and in the end of it"); return true;
    }
    private static void close() { Job.close(g); synchronized (words) { words.append(job.result).append(' ').append(Tools.you(g)).append('\n'); } look(); } // (as Mind.end puts it)

    /** The scene is over. */
    static void end(int stage) {
        if (g == null) return; if (job != null && Body.on()) { if (ours && job.ended < 0) { if (job.end == null) job.end = End.done(""); close(); } else if (job.ended >= 0) look(); } job = null; if (jobs == 0) return;
        ClaudeMod.LOGGER.info("[Claude told] {} {}: {} job(s){}", stage, out.isEmpty() ? "OK" : "UNTOLD", jobs, out.isEmpty() ? "" : ". " + String.join(" | ", new LinkedHashSet<>(out)));
        if (!out.isEmpty() && "red".equals(System.getProperty("claude.told"))) ClaudeBodyTest.check(false, "he wasn't told: " + String.join(" | ", new LinkedHashSet<>(out)));
    }
    private static void look() {
        Job j = job; job = null; if (!ours && g.mind == null) return; /* (the scene took his mind away in the middle of it) */ jobs++; String w; synchronized (words) { w = words.toString(); } List<String> not = new ArrayList<>(); Map<String, List<BlockPos>> gone = new TreeMap<>(), set = new TreeMap<>(); int broke = 0;
        Map<BlockPos, BlockState> was = new LinkedHashMap<>(); for (Cell x : cells) if (x.in == j) was.putIfAbsent(x.at, x.was);
        for (var e : was.entrySet()) { BlockState a = e.getValue(), b = g.level().getBlockState(e.getKey()); if (a.is(b.getBlock())) continue; if (!a.canBeReplaced()) { gone.computeIfAbsent(Knowledge.id(a.getBlock()), k -> new ArrayList<>()).add(e.getKey()); broke++; } if (!b.canBeReplaced()) set.computeIfAbsent(Knowledge.id(b.getBlock()), k -> new ArrayList<>()).add(e.getKey()); }
        for (var e : gone.entrySet()) if (!said(w, e.getKey(), e.getValue()) && !w.contains("you broke " + broke + " block")) not.add(e.getValue().size() + " " + e.getKey() + " gone");
        for (var e : set.entrySet()) if (!said(w, e.getKey(), e.getValue())) not.add(e.getValue().size() + " " + e.getKey() + " set");
        if (low > 0) { Job next = Job.on(g); Map<Item, Integer> now = next != null && next.began == j.ended ? next.pack : Job.pack(g), all = new HashMap<>(now); for (Cell x : cells) if (x.in == null && x.was.canBeReplaced()) all.merge(g.level().getBlockState(x.at).getBlock().asItem(), 1, Integer::sum); /* (a reflex set it in the tick his job ended: that is the reflex's word, not the job's) */ j.pack.forEach((i, n) -> all.merge(i, -n, Integer::sum)); all.forEach((i, n) -> { if (n != 0 && !counted(w, Job.id(i), Math.abs(n))) not.add((n > 0 ? "+" : "") + n + " " + Job.id(i) + " in his pack"); }); } // (dead: it lies where he fell, that's his pile's own line)
        int least = (int) Math.ceil(low); if (least < (int) Math.ceil(health)) { boolean heard = least <= 0 && w.contains("You died"); var m = Pattern.compile("health (\\d+)|(\\d+)(?: of 20)? health").matcher(w); while (m.find()) heard |= Integer.parseInt(m.group(1) != null ? m.group(1) : m.group(2)) <= least + 2 /* (a heart has healed since) */; if (!heard) not.add("health down to " + least + " from " + (int) Math.ceil(health)); }
        if (!not.isEmpty()) { out.add(j.what.replaceAll("-?\\d+ -?\\d+ -?\\d+", "x y z") + ": " + String.join(", ", not)); ClaudeMod.LOGGER.info("[Claude told] not told: {}; he heard: {}", String.join(", ", not), w.replace("\n", " // ")); }
    }
    /** That many of it, or each one by its place. */
    /** So many of it, or in one breath, kinds with a name of their own added up: 1 crate "Red Crate", 1 crate "Blue Crate". */
    private static boolean counted(String w, String id, int n) { return Pattern.compile("\\b" + n + " " + Pattern.quote(id) + "\\b").matcher(w).find() || Pattern.compile("[.;()\\n]").splitAsStream(w).anyMatch(s -> Pattern.compile("\\b(\\d+) " + Pattern.quote(id) + "\\b").matcher(s).results().mapToInt(m -> Integer.parseInt(m.group(1))).sum() == n); }
    private static boolean said(String w, String id, List<BlockPos> at) { return Pattern.compile("\\b" + at.size() + " " + Pattern.quote(id) + "\\b").matcher(w).find() || at.stream().allMatch(p -> w.contains(Job.xyz(p))); }
    /** Stage 3145 (the user, 12-23 23:46: "he should know the time of day at all times. he's an ai"; he had tried his bed 39 s before it takes anybody, and dug on past nightfall): with whatever reaches him comes the clock, once, and no countdown (main, 12-26, 08:06: "night in 2m03s", and he stood by his bed for 118 s, three evenings of three): a word of theirs, a look round, by day, at night, in the Nether. */
    static boolean st3145(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) Body.test = true; BlockPos o = MindStages.scene(t, 56900, c, h, level, mock); if (t[0] < 20) return true; if (t[0] > 141 && c.level() != level && !c.landed()) { t[0]--; return true; } // (the land there is still coming)
        if (t[0] == 20) { MindStages.lead(said -> said.contains("look round") ? MindStages.call("l", "look", "") : "{\"type\":\"text\",\"text\":\"Well.\"}"); level.setWeatherParameters(12000, 0, false, false); }
        if (t[0] == 30) level.setDayTime(2 * 24000 + 12400); if (t[0] == 100) level.setDayTime(2 * 24000 + 14000); if (t[0] == 140) c.teleportTo(level.getServer().getLevel(net.minecraft.world.level.Level.NETHER), 0.5, 100, 0.5, 0f, 0f);
        if (t[0] == 31) com.claudemod.llm.ChatListener.respond(mock[0], "hi", false); if (t[0] == 60) com.claudemod.llm.ChatListener.respond(mock[0], "look round", false); if (t[0] == 80) com.claudemod.llm.ChatListener.respond(mock[0], "hi there", false); if (t[0] == 101) com.claudemod.llm.ChatListener.respond(mock[0], "hi again", false);
        if (t[0] < 200) return true; Body.test = false; List<String> no = new ArrayList<>(), all = MindStages.api.heard; c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); level.setDayTime(6000);
        for (String[] w : new String[][] {{"\"hi\"", "Day 3, time 124\\d\\d of 24000: day\\."}, {"{l}", "Day 3, time 124\\d\\d of 24000: day\\."}, {"\"hi there\"", "Day 3, time 124\\d\\d of 24000: day\\."}, {"\"hi again\"", "Day 3, time 140\\d\\d of 24000: night\\."}, {"You've changed worlds", "In the overworld day 3, time 1\\d{4} of 24000: night\\."}}) {
            String in = all.stream().filter(s -> s.contains(w[0])).findFirst().orElse(""); if (!java.util.regex.Pattern.compile("\\[clock] " + w[1]).matcher(in).find()) no.add("with " + w[0] + " he read: " + in); else if (in.split("time 1\\d{4}", -1).length != 2) no.add("told twice with " + w[0] + ": " + in); if (!w[0].contains("again") && in.toLowerCase(java.util.Locale.ROOT).matches("(?s).*\\bbeds?\\b.*")) no.add("of beds, by day, with " + w[0] + ": " + in); }
        ClaudeBodyTest.check(no.isEmpty(), String.join("; ", no)); MindStages.done(stage, t, c, level, o, "the clock with all that reaches him, once, by day, at night and in the Nether"); return true;
    }
    /** Stage 3146 (main, 12-23, 23:26:03: 48 jungle logs with bare hands, 3.3 s each, 12 logs on him and no axe; he never heard what one takes): what's slow by hand he hears as he sets out for it, once; with an axe on him nothing. */
    static boolean st3146(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = true; leg = 0; since = 40; } BlockPos o = MindStages.scene(t, 57100, c, h, level, mock); if (t[0] < 20) return true; int s = t[0] - since; Job j = c.jobs.peekLast(); String slow = "oak_log takes you 3 s a block by hand";
        if (t[0] == 20) MindStages.lead(said -> said.contains("some logs") ? MindStages.call("a" + c.jobs.size(), "collect", "\"what\":\"oak_log\",\"count\":2,\"theirs\":true") : "{\"type\":\"text\",\"text\":\"Well.\"}");
        if (s == 0) { c.getInventory().clearContent(); if (leg == 0) c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE_AXE)); for (int z = 0; z < 2; z++) level.setBlock(o.offset(12, 0, z), net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState(), 2); com.claudemod.llm.ChatListener.respond(mock[0], "some logs", false); }
        ClaudeBodyTest.check(s < 20 * 30, "leg " + leg + " never ended: " + MindStages.api.all()); if (s < 10 || j == null || j.id <= leg || j.ended < 0) return true; if (j.ended > c.tickCount - 10) return true; String all = MindStages.api.all(); int told = all.split(slow, -1).length - 1; ClaudeBodyTest.check(j.end.ok(), "setup: the two logs: " + j.result);
        ClaudeBodyTest.check(told == leg, (leg == 0 ? "with an axe" : "with bare hands") + " he heard " + told + " times what a log takes by hand: " + all); if (leg++ == 0) { since = t[0] + 20; c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); return true; }
        Body.test = false; MindStages.rules(); MindStages.done(stage, t, c, level, o, "what a log takes by hand, once, and not with an axe on him"); return true;
    }
    /** Stage 3147 (main, 12-24, 00:49:04: the user shot down, on the death screen, and he "left the game" with "nobody to play with"): 200 ticks there. He stays, digs on, heard of it the same second, once, in the chat's words; and once they're back he's with them, in their new body. */
    static boolean st3147(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) Body.test = true; BlockPos o = MindStages.scene(t, 57300, c, h, level, mock), at = o.offset(3, 0, -2); if (t[0] < 20) return true; var list = level.getServer().getPlayerList(); Job j = c.jobs.peekLast();
        if (t[0] == 20) { c.setTarget(mock[0]); stone(level, c, at); MindStages.lead(said -> said.contains("dig there") ? dig(at) : said.contains("enough") ? MindStages.call("a2", "stop", "") : "{\"type\":\"text\",\"text\":\"Well.\"}"); }
        if (t[0] == 30) com.claudemod.llm.ChatListener.respond(mock[0], "dig there", false);
        if (t[0] == 80) { ClaudeBodyTest.check(j != null && j.ended < 0, "setup: he's digging: " + MindStages.api.all()); com.claudemod.entity.ClaudeSpawner.testing = false; mock[0].kill(); }
        if (t[0] == 95) { String all = MindStages.api.all(); int died = all.split("was killed", -1).length - 1; ClaudeBodyTest.check(died == 1 && all.contains("About " + mock[0].getGameProfile().getName() + ": they just died at "), "15 ticks after they died he has heard it " + died + " times: " + all); }
        if (t[0] == 100) mock[0].remove(net.minecraft.world.entity.Entity.RemovalReason.KILLED); // (a dead one's body goes after a second)
        if (t[0] < 280) { if (t[0] > 80) ClaudeBodyTest.check(list.getPlayers().contains(c), "the one he plays with is on the death screen, and he has left the game"); return true; }
        if (t[0] == 280) { com.claudemod.entity.ClaudeSpawner.testing = true; String all = MindStages.api.all(); ClaudeBodyTest.check(all.split("was killed", -1).length == 2, "told more than once that they died: " + all);
            long gone = BlockPos.betweenClosedStream(at, at.offset(4, 2, 4)).filter(p -> level.getBlockState(p).isAir()).count(); ClaudeBodyTest.check(j.ended < 0 && gone > 6, "his job didn't go on: " + gone + " blocks in 12 s, " + j.result); mock[0] = list.respawn(mock[0], false, net.minecraft.world.entity.Entity.RemovalReason.KILLED); return true; }
        if (t[0] == 285) com.claudemod.llm.ChatListener.respond(mock[0], "enough", false); if (t[0] < 300) return true; boolean with = c.owner() == mock[0] && j.ended >= 0; RequestScene.gone(mock[0]); mock[0] = RequestScene.them(h); Body.test = false;
        ClaudeBodyTest.check(with, "they're back and said \"enough\"; he's with " + c.owner() + ", and heard: " + MindStages.api.all()); MindStages.rules(); MindStages.done(stage, t, c, level, o, "he stays and works on while the one he plays with is on the death screen, heard of it at once, and is with them after"); return true;
    }
    private static final String BEDS = "[world] Beds take you from now on."; private static int flipped;
    /** Stage 3148 (main, 12-23, 23:41: "when we can sleep lmk"; he dug on past nightfall and the user lay in bed alone. 12-24, 00:34: in the rain beds take him at 12010 already): in the second the game's own day is over (what a bed asks) he hears it, once, at his digging. In the clear, in the rain, and at noon as it begins to thunder. */
    static boolean st3148(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = true; leg = 0; since = 140; flipped = 0; } BlockPos o = MindStages.scene(t, 57500, c, h, level, mock), at = o.offset(3, 0, -2); if (t[0] < 20) return true; int s = t[0] - since, day = 2 * 24000;
        if (t[0] == 20) { stone(level, c, at); level.setWeatherParameters(12000, 0, false, false); level.setDayTime(day + 6000); MindStages.lead(said -> said.contains("sleep 0") ? dig(at) : said.contains("enough") ? MindStages.call("a2", "stop", "") : "{\"type\":\"text\",\"text\":\"Well.\"}"); }
        if (leg == 3) { if (s < 15) return true; Body.test = false; MindStages.rules(); MindStages.done(stage, t, c, level, o, "beds take him in the second he was told, and he hears it then at his digging: clear, rain, thunder"); return true; }
        if (s == 0) { if (leg < 2) level.setDayTime(day + 11900); else level.setWeatherParameters(0, 12000, true, true); flipped = 0; } if (s == (leg < 2 ? 1 : 130)) com.claudemod.llm.ChatListener.respond(mock[0], "when can we sleep " + leg, false);
        if (s < 1) return true; if (flipped == 0 && !level.isDay()) flipped = t[0]; ClaudeBodyTest.check(s < 800, "leg " + leg + ": it never got dark"); if (flipped == 0 || t[0] < flipped + 5 || leg == 2 && s < 150) return true;
        int ask = leg; String all = MindStages.api.all(), in = MindStages.api.heard.stream().filter(x -> x.contains("when can we sleep " + ask)).findFirst().orElse(""); int told = all.split(java.util.regex.Pattern.quote(BEDS), -1).length - 1;
        ClaudeBodyTest.check(told == leg + 1, "leg " + leg + ": beds take him since " + (t[0] - flipped) + " ticks, and he heard so " + told + " times: " + all); ClaudeBodyTest.check(c.jobs.peekLast().ended < 0, "his digging ended: " + c.jobs.peekLast().result);
        ClaudeBodyTest.check(in.contains(" of 24000: day."), "with the question he read: " + in);
        if (leg < 2) { level.setDayTime(day + 6000); if (leg == 0) level.setWeatherParameters(0, 12000, true, false); leg++; since = t[0] + 130; return true; }
        level.setWeatherParameters(12000, 0, false, false); level.setRainLevel(0); level.setThunderLevel(0); level.setDayTime(6000);
        com.claudemod.llm.ChatListener.respond(mock[0], "enough", false); leg++; since = t[0]; return true;
    }
    private static final java.util.List<String> notSo = new java.util.ArrayList<>();
    /** Stage 3227 (main, 12-25, 01:33 and 01:43: the sun line woke him 90 s before beds take anybody, he went at once and stood at his bed; the user: "i want you to start heading to bed when you can actually sleep"): what he hears of the evening, and when, a dozen workbenches of his about him. No bed: as the sun goes down. A bed on him, none known: nothing yet. His bed 330 off, the other's 12 off: when it's time to go to his. A bed 14 off: as beds take him. */
    static boolean st3227(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = true; notSo.clear(); heard = 0; } BlockPos o = MindStages.scene(t, 57500, c, h, level, mock), far = o.offset(330, 0, 0), near = o.offset(-14, 0, 0), theirs = o.offset(12, 0, 0); if (t[0] < 20) return true; long day = 4 * 24000; int s = t[0] - 20;
        if (s == 0) { MindStages.lead(said -> "{\"type\":\"text\",\"text\":\"Well.\"}"); level.setWeatherParameters(12000, 0, false, false); c.setRespawnPosition(level.dimension(), null, 0, false, false);
            for (int i = 0; i < 12; i++) { BlockPos p = o.offset(i % 6 - 3, 0, 5 + i / 6 * 2); var b = net.minecraft.world.level.block.Blocks.CRAFTING_TABLE; level.setBlock(p, b.defaultBlockState(), 2); com.claudemod.mind.Mind.of(c).set(p, b); } }
        if (s == 0 || s == 120 || s == 340) level.setDayTime(day + 6000);
        if (s == 0) c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RED_BED)); if (s == 40) level.setDayTime(day + 10730); if (s == 80) { evening("a bed on him, 10770", null, null); c.getInventory().clearContent(); } if (s == 118) evening("no bed, 10808", "The sun is going down. On you for a fight: ", "health each time.");
        if (s == 120) { c.setRespawnPosition(level.dimension(), far, 0, true, false); bed(level, theirs); com.claudemod.entity.life.Owners.put(mock[0], level, theirs); com.claudemod.entity.life.Owners.put(mock[0], level, theirs.north()); com.claudemod.mind.Mind.of(c).saw(net.minecraft.world.level.block.Blocks.RED_BED, theirs); } if (s == 160) level.setDayTime(day + 11600); if (s == 220) evening("a bed 330 off, 11660", null, null);
        if (s == 220) level.setDayTime(day + 11700); if (s == 280) evening("a bed 330 off, 11760", "The sun is going down. On you for a fight: ", "; a bed at " + MindStages.xyz(far) + ", 330 off, about 74 s.");
        if (s == 280) level.setDayTime(day + 12520); if (s == 330) evening("a bed 330 off, 12570", "Beds take you from now on.", "from now on.");
        if (s == 340) { bed(level, near); c.setRespawnPosition(level.dimension(), near, 0, true, false); }
        if (s == 380) level.setDayTime(day + 10730); if (s == 440) evening("a bed 14 off, 10790", null, null);
        if (s == 440) level.setDayTime(day + 12500); if (s < 510) return true; evening("a bed 14 off, 12570", "Beds take you from now on. On you for a fight: ", ", 14 off, about 3 s.");
        level.setDayTime(6000); Body.test = false; ClaudeBodyTest.check(notSo.isEmpty(), "the evening as he heard it: " + String.join(" | ", notSo)); MindStages.rules(); MindStages.done(stage, t, c, level, o, "he hears of the evening when it's time to go, with his beds and the way there, and of no workbench"); return true;
    }
    /** The evening's last line since the last look: beginning and ending so (null: none). */
    private static void evening(String when, String begins, String ends) {
        var m = Pattern.compile("\\[world] (The sun is going down|Beds take you)[^\\n]*").matcher(MindStages.api.all()); java.util.List<String> all = new java.util.ArrayList<>(); while (m.find()) if (!all.contains(m.group())) all.add(m.group());
        String now = all.size() <= heard ? null : all.get(all.size() - 1).substring(8); heard = all.size(); if (begins == null ? now != null : now == null || !now.startsWith(begins) || !now.endsWith(ends) || now.contains("crafting_table")) notSo.add(when + ": " + now);
    }
    private static void bed(net.minecraft.server.level.ServerLevel level, BlockPos p) { var bed = net.minecraft.world.level.block.Blocks.RED_BED.defaultBlockState(); level.setBlock(p, bed, 2); level.setBlock(p.north(), bed.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 2); }
    private static int heard;
    /** A block of stone for a minute's digging, and a pickaxe. */
    private static void stone(net.minecraft.server.level.ServerLevel level, ClaudeEntity c, BlockPos at) { c.getInventory().clearContent(); c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WOODEN_PICKAXE)); WalkStages.fill(level, at, at.offset(4, 2, 4), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()); }
    private static String dig(BlockPos at) { return MindStages.call("a1", "dig", "\"at\":\"" + MindStages.xyz(at) + "\",\"to\":\"" + MindStages.xyz(at.offset(4, 2, 4)) + "\""); }
}
