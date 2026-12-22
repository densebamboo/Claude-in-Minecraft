package com.claudemod.mind;

import com.claudemod.ClaudeMod;
import com.claudemod.director.ClaudeLife;
import com.claudemod.director.Kit;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Clocks;
import com.claudemod.entity.life.Consent;
import com.claudemod.entity.life.Stuck;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.nav.ActionPath;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a job of his mind's comes upon that the call didn't name goes back to his mind before his body does it (audit 12-22, 2: he called for a walk to a bed, his
 * body added a dig through somebody's roof). Asked in one place, where work enters his queue (Gate.admits). The first case: breaking what is somebody's, or part of
 * a building. The job stops with nothing of it broken, and its end says what is in the way, whose it is and what each way costs. The same call again is his yes, to
 * the blocks he was told of and for that call alone; a person's blocks take their own word. A reflex never asks (Broken tells him of it after).
 */
public final class Question {
    private Question() {}

    /** A dig his body is about to queue. True: not this one, the job stops to ask. */
    public static boolean holds(ClaudeEntity g, Task t) {
        Job j = t instanceof Task.Break && Mind.on(g) ? Job.on(g) : null; if (j == null || !j.cut.isEmpty() || t.equals(g.currentTask) || reflex(g, j)) return false; // (in his hands already: put back in the queue for a step nearer)
        ServerLevel level = (ServerLevel) g.level(); BlockPos p = ((Task.Break) t).pos(); if (!level.isLoaded(p)) return false;
        BlockState s = level.getBlockState(p); GlobalPos at = GlobalPos.of(level.dimension(), p.immutable()); String whose = s.canBeReplaced() ? null : Broken.theirs(g, j, level, at, s); if (whose == null) return false;
        if (!ActionPath.structureDigOk(level, p) && (!whose.isEmpty() || ActionPath.structureBlock(level, p))) return false; // (no way of his was let through there: his body turns that dig down by itself, WorkGoal.doBreak)
        if (whose.isEmpty() ? j.yes.contains(at) : word(g, j, whose)) { if (!whose.isEmpty()) Consent.given(g, p, words(j)); return false; }
        if (j.open.put(at, whose) == null) ClaudeMod.LOGGER.info("[Claude job] {} {}: {} at {} is in the way, {}: not broken, his mind is asked; queued by {} (Question.holds)", j.id, j.what, Job.id(s.getBlock().asItem()), Job.xyz(p), whose.isEmpty() ? "a building's" : whose + "'s", ClaudeEntity.originOf(t));
        return true;
    }
    /** Air, fire, lava, rock he's stuck in, a mob on him: his body's to act on, now. The cover he called for himself is a reflex only with something after him. */
    private static boolean reflex(ClaudeEntity g, Job j) {
        boolean asked = j.step != null && j.step.skill().equals("shelter");
        return g.isOnFire() || g.isInLava() || g.isInWall() || g.getAirSupply() < g.getMaxAirSupply() || g.currentTask instanceof Task.Flee || (g.buildingCover() || g.holdingCover()) && (!asked || !Tools.after(g).isEmpty());
    }
    private static String words(Job j) { return j.call == null || !j.call.has("permission") ? "" : j.call.get("permission").getAsString(); }
    private static boolean word(ClaudeEntity g, Job j, String owner) { return !words(j).isEmpty() && Mind.of(g).said(owner, words(j)); }

    /** A new call: the same one again, whose last job stopped to ask within ten minutes, is a yes to what he was told of (other calls between them change nothing: he may have asked for two things at once). */
    static void again(ClaudeEntity g, Job j) { Job was = null; for (Job o : g.jobs) if (o != j && same(o, j)) was = o; if (was != null && !was.open.isEmpty() && g.tickCount - was.ended < 20 * 600) { j.yes.addAll(was.yes); j.yes.addAll(was.open.keySet()); } }
    private static boolean same(Job a, Job b) { return a.call != null && b.call != null && a.what.split(" ")[0].equals(b.what.split(" ")[0]) && asked(a.call).equals(asked(b.call)); }
    private static JsonObject asked(JsonObject in) { JsonObject o = in.deepCopy(); o.remove("why"); o.remove("permission"); return o; }

    /** Before his hands are judged free (ClaudeLife.mindTick): what the queue held back stops the job, and the question is its end. The whole way was queued by now, so it is asked about once, all of it. */
    public static void tick(ClaudeEntity g) { Job j = Job.on(g); if (j == null || j.open.isEmpty() || !j.cut.isEmpty()) return; j.cut = text(g, j); ClaudeLife.interrupt(g, "his mind is asked", false); }

    /**
     * A trip his mind called for starts with what's on him: what his body would have fetched first is told as it starts, once a job, and not again for the same shortfall within
     * two minutes (he went on knowing it). BUGS G5, 02:27:26 12-22: "wanna continue that", strip_mine, and 101 s at a tree for 29 coal. Asked where the errand is thought up,
     * not at the queue: there it looks like any of a job's own steps (the pickaxe an ore takes is one).
     */
    public static void asIs(ClaudeEntity g, String skill, String fact) { asIs(g, skill, "the kit", fact); }
    /** ... and what else his body would do first (heal, arm himself, eat, go home for armor), each told once a job: {@code about} says which. */
    public static void asIs(ClaudeEntity g, String skill, String about, String fact) {
        Job j = Job.on(g); if (j == null || !j.asIs.add(about) || Mind.of(g).warned("as is " + (fact = Job.words(fact)))) return;
        if (j.asIs.size() > 1) { Mind.of(g).event("[body] On " + skill + " still: " + fact + " That isn't done first unless you call for it.", true); return; }
        int torches = g.inventory.count(x -> x.is(Items.TORCH)), coal = g.inventory.count(x -> x.is(Items.COAL) || x.is(Items.CHARCOAL)), logs = g.inventory.count(x -> x.is(ItemTags.LOGS));
        Mind.of(g).event("[body] You start on " + skill + " with what's on you: " + torches + " torches, " + coal + " coal or charcoal, " + logs + " logs, " + Kit.food(g) + " meals. " + fact + " That isn't done first unless you call for it: go on, or `stop` and see to it.", true);
    }

    static String text(ClaudeEntity g, Job j) {
        ServerLevel level = (ServerLevel) g.level(); Map<String, List<String>> by = new LinkedHashMap<>(); List<String> stays = new ArrayList<>(); double dig = 0; boolean way = true;
        for (var e : j.open.entrySet()) { BlockPos p = e.getKey().pos(); BlockState s = level.getBlockState(p); ItemStack one = new ItemStack(s.getBlock()); String block = Job.id(one.getItem()) + " at " + Job.xyz(p); boolean back = ActionPath.structureDigOk(level, p);
            by.computeIfAbsent(e.getValue(), k -> new ArrayList<>()).add(block); dig += Stuck.digS(g, level, p); way &= back;
            String no = !back ? "your body wouldn't see to it" : g.inventory.count(x -> x.is(one.getItem())) > 0 ? null : !g.inventory.hasRoomFor(one) ? "no room in your pack for the piece" : Block.getDrops(s, level, p, null, g, ItemStack.EMPTY).stream().noneMatch(x -> x.is(one.getItem())) ? "it breaks to nothing you could put back" : null;
            if (no != null) stays.add(block + " (" + no + ")"); }
        List<String> people = by.keySet().stream().filter(w -> !w.isEmpty()).toList();
        return "something is in the way that isn't yours and that this call didn't name: " + String.join("; ", by.entrySet().stream().map(e -> Broken.some(e.getValue(), ", ", 12) + (e.getKey().isEmpty() ? " (part of a building)" : " (" + e.getKey() + "'s)")).toList()) + ". Nothing of it is broken. Through it: " + Job.secs((int) Math.ceil(dig * 20)) + " of digging"
                + (j.to == null ? "" : ", then about " + Math.round(Clocks.eta(g.blockPosition(), j.to)) + " s on") + "; " + (stays.isEmpty() ? "each goes back in behind you" : "staying open behind you: " + Broken.some(stays, ", ", 6)) + "." + (way ? " Round it: you didn't find another way, which doesn't mean there is none." : "")
                + (people.isEmpty() ? "" : " Through what is " + String.join(" and ", people) + "'s only on their word: the same call with that whole line of theirs from chat in `permission`, or ask them.") + (by.containsKey("") ? " The same call again goes through the building's blocks named here, and only those" : "");
    }
}
