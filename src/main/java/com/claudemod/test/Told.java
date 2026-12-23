package com.claudemod.test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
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
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * What a job of his new body changed (blocks by his hand, his pack, his health) held against the words his mind got of it: in every scene of the new body, at the shared end (ClaudeBodyTest.pass).
 * Most scenes hand him a move with no job round it; in play there is one, so here he gets one too, and hears what he'd hear there. What changed comes from the game's own events, not from what the body
 * says of itself. One line a scene, "[Claude told]"; -Dclaude.told=red: what he wasn't told of is red. shortcut: a bucket's water and lava raise no such event, they aren't in it; Broken.poured has them if it's needed.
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
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (BlockEvent.BreakEvent e) -> { if (e.getPlayer() == g) cells.add(new Cell(e.getPos().immutable(), e.getState(), Job.on(g))); });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (BlockEvent.EntityPlaceEvent e) -> { if (e.getEntity() == g) cells.add(new Cell(e.getPos().immutable(), e.getBlockSnapshot().getState(), Job.on(g))); });
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false); // (every word to his mind is a line of the log: an answer, or an event)
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("told", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { String m = e.getMessage().getFormattedMessage(); if (m.startsWith("[Claude mind] ") && (m.contains("-> ") || m.startsWith("[Claude mind] event"))) synchronized (words) { words.append(m).append('\n'); } } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers();
    }
    /** Between a scene's own tick and his body's: a move he has just got gets its job, one that's over is looked at. */
    private static void tick() {
        if (!Body.on()) { job = null; return; }
        if (job != null) { low = Math.min(low, g.getHealth()); if (ours && job.end != null && job.ended < 0) close(); else if (job.ended >= 0) look(); }
        if (job != null) return;
        Job j = Job.on(g); Body b = Body.of(g); String now = b.now(); ours = j == null; if (ours && (now.isEmpty() || g.mind != null && !Body.test)) return;
        job = ours ? Job.start(g, now, true) : j; health = low = g.getHealth(); cells.removeIf(x -> x.in != job); synchronized (words) { words.setLength(0); }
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
        if (low > 0) { Job next = Job.on(g); Map<Item, Integer> now = next != null && next.began == j.ended ? next.pack : Job.pack(g), all = new HashMap<>(now); j.pack.forEach((i, n) -> all.merge(i, -n, Integer::sum)); all.forEach((i, n) -> { if (n != 0 && !Pattern.compile("\\b" + Math.abs(n) + " " + Pattern.quote(Job.id(i)) + "\\b").matcher(w).find()) not.add((n > 0 ? "+" : "") + n + " " + Job.id(i) + " in his pack"); }); } // (dead: it lies where he fell, that's his pile's own line)
        int least = (int) Math.ceil(low); if (least < (int) Math.ceil(health)) { boolean heard = least <= 0 && w.contains("You died"); var m = Pattern.compile("health (\\d+)|(\\d+)(?: of 20)? health").matcher(w); while (m.find()) heard |= Integer.parseInt(m.group(1) != null ? m.group(1) : m.group(2)) <= least + 2 /* (a heart has healed since) */; if (!heard) not.add("health down to " + least + " from " + (int) Math.ceil(health)); }
        if (!not.isEmpty()) { out.add(j.what.replaceAll("-?\\d+ -?\\d+ -?\\d+", "x y z") + ": " + String.join(", ", not)); ClaudeMod.LOGGER.info("[Claude told] not told: {}; he heard: {}", String.join(", ", not), w.replace("\n", " // ")); }
    }
    /** That many of it, or each one by its place. */
    private static boolean said(String w, String id, List<BlockPos> at) { return Pattern.compile("\\b" + at.size() + " " + Pattern.quote(id) + "\\b").matcher(w).find() || at.stream().allMatch(p -> w.contains(Job.xyz(p))); }
}
