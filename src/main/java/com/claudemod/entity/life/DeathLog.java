package com.claudemod.entity.life;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;

/**
 * His checklist of deaths, like a player's mental note "my stuff is at the fortress": every death with its dimension, spot,
 * what fell, and whether he got it back. Kept in the world folder so it outlives a restart. A pile is settled only by looking:
 * when its chunk is loaded and nothing is left there it's collected (he was there) or gone (it wasn't him); a pile that sat
 * loaded for its full 5 minutes is gone (despawned). Items in an unloaded chunk don't age, so a far pile stays pending.
 */
public final class DeathLog {
    private DeathLog() {}

    public static final class Death {
        public final String dim; public final BlockPos at; public final long time; public String what; // (what fell, less what was lost off it since: onLeave)
        public String took = "", lost = "", burnt = ""; // (off it: what he picked up, what left the world unpicked; the line says both, stage 2598)
        public String byMob = ""; public UUID holder; public final java.util.LinkedHashSet<UUID> holders = new java.util.LinkedHashSet<>(); public final java.util.Map<UUID, Long> leftAt = new java.util.HashMap<>(); /* (leftAt: a holder left by price, the game time: priced again after recover.holder_again_s, never written off for good: shut in when he priced it, "fight it now ~2265 s", and it stood for good; batch run of stage 2636) */ /* (every mob that took something off it: two piglins, the leggings on one and the furnace in the other's hand, and only the last on record; rehearsal s1-ae67 19:51-19:54, stage 2697) */ public BlockPos holderAt; public String holderKind; long settledT = -1000, pickT = -1000; BlockPos pickAt; /* (pickAt: where that item lay: the mob that puts it on there took it, however far the pile has spread; stage 2667) */ // (off it to a mob: what, which mob, where last; settledT: when its line was last settled, onEquip re-settles one the 5 s check settled between a mob's pickup and its putting it on; pickT: the last item picked up off it; stage 2636)
        public String how = ""; // (the line on the death screen)
        public String kinds = ""; // (which hostiles threat counts: "3 skeleton, 1 creeper"; "" in a record from before)
        public String biome = ""; // (where he died, as his F3 showed it: the piglin risk of the pile priced from anywhere; stage 2709)
        public String status; public int loadedTicks; public boolean wasNear; public int threat, creepers, dayGone = -1; public double hit; public boolean checked; String repriceKey; /* (checked: its threat columns came through knownAt, filed or seen since; repriceKey: the inputs an abandoned pile was last priced at, DeathLog.reprice) */ /* (hit: one of their hits before armor, on average; 0 unknown, a zombies then) */ // (the hostiles he knew of round it when he died, or saw there since: what the run back walks into; the creepers among them)
        Death(String dim, BlockPos at, long time, String what, String status, int loadedTicks) { this.dim = dim; this.at = at; this.time = time; this.what = what; this.status = status; this.loadedTicks = loadedTicks; }
        /** What his mind was told of it: the server tick (-1: nothing yet), with its clock running or not, how many hostiles there, on which mobs his things are; and that his body went for it by itself, once (Mind.pile). */ public int told = -1, toldThreat; public boolean toldRuns, went; boolean marked; /* (its things say themselves that they fell there) */ final java.util.Set<UUID> toldHolders = new java.util.HashSet<>();
        /** For the stages: the same, that much longer ago. */ public Death ago(long t) { Death d = new Death(dim, at, time - t, what, status, loadedTicks); d.how = how; return d; }
        public boolean pending() { return status.equals("pending"); }
        /** Something fell there. A death with nothing on him is no pile, and what lies about it is another one's. */ public boolean pile() { return !status.equals("nothing fell"); }
        /** What fell worth a run of its own from where he stands (worthS against tripS); a pile of planks and a wooden pick is picked up only on his way. */
        public boolean worth(ClaudeEntity g) { return worthS(what) > tripS(g, dim, at); }
        /** This pile's worth to him for a run, the one figure every abandon and re-adopt reads (reprice, recover_drops' run, pileNotWorth; never next or worth, which the carry's plan reading calls back into: Kit.foodAsk asks next): what fell (as his record holds it, trimmed to what lies there once he's by it: tick) as he can carry it (ClaudeLife.carryWorth), in seconds. Rehearsal r6f-1 14:16 on 6f03e3ff: ~615 s by recover_drops (what lay there, as he could carry it) against ~4074 s by the record (a diamond set long gone from it), the pile abandoned and pending again four times in 2 min; stage 2474. */
        public double runWorthS(ClaudeEntity g) { return com.claudemod.director.ClaudeLife.carryWorthStacks(g, stacksOf(what)) * Weights.w("recovery.trip_s_per_point", 3); }
        /** A frozen pile in the other world (its clock stopped while he's away): worth its run when what fell beats the walk there and back; the hits waiting at it are the run's prep (Decide.runKit), not priced through the armor he respawned in. Live 02:19:57 12-06: naked at the world spawn, his diamond pick, diamond leggings and iron kit 25 off his Nether portal read "~5923 s there and back", and the run's prep was never asked; stage 1925. */
        public boolean worthWalk(ClaudeEntity g) { return worthS(what) > tripS(g, dim, at) - pileS(g, dim, at) + spawnerBlazesS(g, dim, at); } /* (the spawner's blazes stay in: from the overworld pile 18 by the blaze spawner read "~10 s from his portal", he crossed into the fortress exit and only there priced it "~28901 s" and left it; rehearsal 12:57 12-08, stage 1961) */
        String line() { return dim + "\t" + at.getX() + "\t" + at.getY() + "\t" + at.getZ() + "\t" + time + "\t" + status + "\t" + loadedTicks + "\t" + what + "\t" + threat + "\t" + creepers + "\t" + hit + "\t" + dayGone + "\t" + (checked ? 1 : 0) + "\t" + biome + "\t" + kinds + "\t" + how + "\t" + took + "\t" + lost; }
    }

    private static Map<UUID, List<Death>> all; // (static, lazy: fields added live start null)

    private static Path file(ClaudeEntity g) { return g.getServer().getWorldPath(LevelResource.ROOT).resolve("claude").resolve("deaths-" + g.getUUID() + ".tsv"); }

    /** The biome where he died: on his record; a death filed before it was kept, read off the land there when loaded, else the world's own biome map at that spot (he saw it as he fell); kept on the record. "" unread. */
    public static String biomeOf(ClaudeEntity g, Death d) {
        if (!d.biome.isEmpty() || g.getServer() == null) return d.biome;
        var lv = g.getServer().getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.withDefaultNamespace(d.dim))); if (lv == null) return "";
        var b = lv.isLoaded(d.at) ? lv.getBiome(d.at) : lv.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(net.minecraft.core.QuartPos.fromBlock(d.at.getX()), net.minecraft.core.QuartPos.fromBlock(d.at.getY()), net.minecraft.core.QuartPos.fromBlock(d.at.getZ()), lv.getChunkSource().randomState().sampler());
        d.biome = b.unwrapKey().map(k -> k.location().getPath()).orElse(""); if (!d.biome.isEmpty()) save(g); return d.biome;
    }
    public static List<Death> of(ClaudeEntity g) {
        if (all == null) all = new HashMap<>();
        return all.computeIfAbsent(g.getUUID(), k -> {
            List<Death> l = new ArrayList<>();
            try { Path f = file(g); if (Files.exists(f)) for (String s : Files.readAllLines(f, StandardCharsets.UTF_8)) { String[] p = s.split("\t", -1); if (p.length >= 8) try { Death d0 =
                new Death(p[0], new BlockPos(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3])), Long.parseLong(p[4]), p[7], p[5], Integer.parseInt(p[6])); if (p.length >= 9) d0.threat = Integer.parseInt(p[8].trim()); if (p.length >= 10) d0.creepers = Integer.parseInt(p[9].trim()); if (p.length >= 11) d0.hit = Double.parseDouble(p[10].trim()); if (p.length >= 12) d0.dayGone = Integer.parseInt(p[11].trim()); if (p.length >= 13) d0.checked = p[12].trim().equals("1"); if (p.length >= 14) d0.biome = p[13].trim(); if (p.length >= 15) d0.kinds = p[14].trim(); if (p.length >= 16) d0.how = p[15].trim(); if (p.length >= 18) { d0.took = p[16]; d0.lost = p[17]; } l.add(d0); } catch (RuntimeException e) { ClaudeMod.LOGGER.warn("[Claude deaths] a line of his death list unread ({}), the rest kept: {}", e.toString(), s.length() > 200 ? s.substring(0, 200) : s); } } } /* (every column: fix153 wrote a 12th, the 11-way split glued it to the 11th and the whole list was lost at each load, live 03:08 12-08; stage 1951) */
            catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude deaths] couldn't read his death list: {}", e.toString()); }
            if (l.isEmpty()) for (String[] s : com.claudemod.director.ClaudeLife.deathKitsOf(g.getUUID())) { // (first run, live: the deaths he remembers already; newest first in, so oldest first out)
                var m = java.util.regex.Pattern.compile(" in (\\w+) at (-?\\d+), (-?\\d+), (-?\\d+)[^;]*; (.*)").matcher(s[1]);
                if (m.find()) l.add(0, new Death(m.group(1), new BlockPos(Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)), Integer.parseInt(m.group(4))), Long.parseLong(s[0]), m.group(5), "pending", 0)); }
            if (!l.isEmpty()) ClaudeMod.LOGGER.info("[Claude deaths] his death checklist: {}", l.stream().map(d -> d.dim + " " + d.at.toShortString() + " " + d.status).toList());
            return l; });
    }

    private static void save(ClaudeEntity g) {
        try { Path f = file(g); Files.createDirectories(f.getParent()); List<String> out = new ArrayList<>(); for (Death d : of(g)) out.add(d.line()); Path tmp = f.resolveSibling(f.getFileName() + ".tmp"); Files.write(tmp, out, StandardCharsets.UTF_8); Files.move(tmp, f, java.nio.file.StandardCopyOption.REPLACE_EXISTING); } // (in place, a crash mid-write lost his pending piles)
        catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude deaths] couldn't save his death list: {}", e.toString()); }
    }

    /** He died by one of those spots, longer ago than he'd still have it before him: how often, and of the last time how far off, when, and the death screen's line. "": nowhere there. */
    public static String by(ClaudeEntity g, List<BlockPos> way) {
        String dim = g.level().dimension().location().getPath(); long now = g.level().getGameTime(); Death last = null; int n = 0, off = 0;
        for (Death d : of(g)) { if (!d.dim.equals(dim) || now - d.time < 6000) continue; int o = (int) Math.sqrt(way.stream().mapToDouble(d.at::distSqr).min().orElse(1e9)); if (o <= 24) { n++; last = d; off = o; } }
        return last == null ? "" : " You died " + (n > 1 ? n + " times by it, the last time " : "") + off + " off it, " + (now - last.time) / 1200 + " min ago" + (last.how.isEmpty() ? "." : ": \"" + last.how + "\".");
    }
    /** He just died and these items fell: a new pending entry. */
    public static void died(ClaudeEntity g, ServerLevel level, BlockPos at, List<ItemEntity> fell) {
        com.claudemod.director.ClaudeLife.ownAgain(g, fell); // (what a death is filed with is his: live markOwnDrops has it already, a stage files one directly; onLeave tells only his own)
        StringBuilder sb = new StringBuilder(whatOf(fell));
        List<Death> l = of(g);
        boolean burnt = level.getFluidState(at).is(net.minecraft.tags.FluidTags.LAVA) || level.getFluidState(at.above()).is(net.minecraft.tags.FluidTags.LAVA); // items in lava burn at once (Day to Day 11-05: after his 13:28 death in a lava sea he planned a trip back for a pile that was ash)
        long time = level.getGameTime(); for (Death d : l) if (d.time == time) time++; // (its things say by it which death they fell at)
        Death nd = new Death(level.dimension().location().getPath(), at.immutable(), time, sb.toString(), fell.isEmpty() ? "nothing fell" : burnt ? "gone (burnt: he died in lava)" : "pending", 0); if (g.mind != null) nd.how = g.mind.diedOf;
        nd.biome = level.getBiome(at).unwrapKey().map(k -> k.location().getPath()).orElse(""); // (his F3 where he fell)
        int[] th = threatsAt(g, at, true); nd.threat = th[0]; nd.creepers = th[1]; nd.dayGone = th[2]; nd.kinds = kindsAt(g, at, true); nd.hit = hitAt(g, at, true); nd.checked = true; l.add(nd); nd.marked = true; for (ItemEntity i : fell) i.getPersistentData().putLong(FELL, nd.time);
        while (l.size() > 20) l.remove(0); // ponytail: the last 20 deaths
        save(g);
        ClaudeMod.LOGGER.info("[Claude deaths] died in {} at {}: {} on his list as {} ({})", level.dimension().location().getPath(), at.toShortString(), fell.size() + " stack(s)", nd.status, sb);
    }

    /** Every 5 s: settle what can be seen. Pending piles in this dimension whose chunk is loaded are checked for what's left. */
    private static int backForTick = -100000;
    public static void tick(ClaudeEntity g, ServerLevel level) {
        String dim = level.dimension().location().getPath(); boolean changed = false;
        for (Death d : new ArrayList<>(of(g))) if (d.dim.equals(dim) && reopenable(d)) reprice(g, level, d);
        for (Death d : of(g)) {
            if (d.toldRuns && !(d.dim.equals(dim) && level.isPositionEntityTicking(d.at))) d.toldRuns = false; // (it stands still: when it runs again he hears so again. The dragon run of 12-24: told of it at 01:42, dead beside it at 01:45, and back at 01:52 not a word of its last 140 s)
            if (!(d.pending() || reopenable(d)) || !d.dim.equals(dim) || !level.isPositionEntityTicking(d.at)) continue; // (an abandoned pile's clock runs on while it's loaded: abandoned is not gone)
            String st0 = d.status;
            d.loadedTicks += 100;
            var lost = itemsOf(g, level, d); // (his things off it wherever they lie, by his marks or by the kinds his record has: stages 2653, 2665) // (what the death on file says fell there)
            int again = com.claudemod.director.ClaudeLife.ownAgain(g, lost);
            if (again > 0) { Clocks.Pile p = Clocks.read(g, level, lost); ClaudeMod.LOGGER.info("[Claude deaths] {} stack(s) lying where he died at {} are what he lost there: his own again, {} left on their clock, his to read (which things were his wasn't kept over a restart; DeathLog.tick)", again, d.at.toShortString(), Clocks.fmt(p.left())); }
            boolean near = g.blockPosition().distSqr(d.at) <= 10 * 10;
            boolean body = com.claudemod.body.Body.on(), seen = g.blockPosition().distSqr(d.at) <= 24 * 24 && (!body || Perception.sees(level, g.getEyePosition(), d.at));
            if (!lost.isEmpty() && seen) { String there = whatOf(lost); if (!there.equals(d.what) && worthS(there) < worthS(d.what)) { ClaudeMod.LOGGER.info("[Claude deaths] his pile at {}: what lies there now is {}, his record had {}: the record is what lies there (DeathLog.tick)", d.at.toShortString(), there, d.what); d.what = there; save(g); } } // (by it, he sees what's left: a record that still lists what's gone priced the pile ~4074 s against ~615 s of what lay there, rehearsal r6f-1 14:16, stage 2474)
            int left = body ? lost.size() /* (what's lying about there and never was his kept it on his list) */ : level.getEntitiesOfClass(ItemEntity.class, new AABB(d.at).inflate(8), i -> i.isAlive() && !g.isGift(i)).size() + (int) itemsOf(g, level, d).stream().filter(i -> !new AABB(d.at).inflate(8).contains(i.position())).count(); // (a pile is its items wherever they lie: one fallen 16 under the spot left the line "collected" with his diamond chestplate still down there, rehearsal s1-1ede pile C; stage 2653)
            if (body && left == 0 && d.loadedTicks < 6000 && !d.wasNear && !seen) continue; // (its clock hasn't run out and he doesn't see the spot: he can't know)
            if (left == 0 && mobTook(d)) d.status = takenSaid(d); else if (d.loadedTicks >= 6000 + 200 && mobTook(d)) d.status = takenSaid(d); else
            if (left > 0 && Arrays.stream(d.took.split(", ")).anyMatch(s -> !s.isEmpty() && worthTrip(s.split(" ")[0])) && lost.stream().noneMatch(i -> worthTrip(BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).getPath()))) d.status = mobTook(d) ? takenSaid(d) : "collected"; else // (every valuable of it taken, only its junk lying off its spot: collected, not "abandoned: looked: worth ~0" re-priced every 5 s, rehearsal s1-2a37 pile C 06:55; stage 2656)
            if (left == 0) d.status = !d.took.isEmpty() ? "collected" /* (he took off it what he came for, the rest gone after: every valuable of pile B picked up, then its junk despawned and it read "gone (none of it picked up)", rehearsal s1-5c1c 13:46:20; stage 2598) */ : d.what.equals("nothing left") ? "gone (none of it picked up)" /* (every stack on its list left the world unpicked, onLeave: 36 despawned 12-17 off him, then "collected (300 s loaded)" as he stood on the spot 2 s on, counted run 1 12-16 21:37:19; stage 2538) */ : near || d.wasNear ? "collected" : d.loadedTicks >= 6000 ? "gone (despawned)" : "gone (nothing left there)";
            else if (d.loadedTicks >= 6000 + 200) d.status = !d.took.isEmpty() && worthS(d.took) >= worthS(whatOf(lost)) ? "collected" : "gone (despawned)"; // (what he came for taken, the junk left lying when its clock ran out: collected, not gone; pile B's diamond set taken and its line "gone (despawned)", rehearsal s1-2812 15:47:48; stage 2607)
            d.wasNear = near;
            if (com.claudemod.mind.Mind.on(g)) { if (d.pending() && left > 0) com.claudemod.mind.Mind.of(g).pile(d, body || next(g, dim) == d); } // (told, his call: the job his mind gave him was dropped for the run; stage 2013)
            else if (d.pending() && left > 0 && Math.sqrt(g.blockPosition().distSqr(d.at)) / 4.0 < (6000 - d.loadedTicks) / 20.0 && g.tickCount - backForTick > 20 * 30 && !(g.skillQueue.peek() != null && g.skillQueue.peek().skill().equals("recover_drops")) && !(g.lastStep != null && g.lastStep.skill().equals("recover_drops") && !(g.tasks.isEmpty() && g.currentTask == null && g.skillQueue.isEmpty() && String.valueOf(g.lastSkillLine).startsWith("recover_drops -> going"))) /* (the run set off and all its walks and pickups gone, the pile still there, is no run: a walk written off for the skeleton in the way, it killed at his corner, and he stood by with 3 min on the clock; stage 2317) */ /* (queued behind other steps counts as not going: the food a frozen pile's run had put first kept him on a beef hunt 2m18s with the clock running, rehearsal 22:16 12-09, stage 1990) */ && next(g, dim) == d && !(g.currentTask instanceof Task.Attack || g.currentTask instanceof Task.Flee || g.currentTask instanceof Task.Eat || g.tasks.stream().anyMatch(t -> t instanceof Task.Flee) || g.holdingCover() || g.buildingCover())) { // (deaths 25 and 26, live 21:05 and 22:05 11-10: an iron kit despawned 9 and 40 off him while he strip-mined round it; only the idle pickup read the clock)
                backForTick = g.tickCount; com.claudemod.mind.Job.cut(g, "his things lie where he died with " + (6000 - d.loadedTicks) / 20 + " s left on them, and he's near: back for them first"); g.tasks.clear(); com.claudemod.director.ClaudeLife.dropCurrent(g); g.skillQueue.removeIf(s0 -> s0.skill().equals("recover_drops")); g.skillQueue.addFirst(new Skills.Step("recover_drops", "", 1)); // (the work round it waits: a strip-mine's 168 queued tasks ran past the clock live)
                ClaudeMod.LOGGER.info("[Claude deaths] his pile at {} is loaded, its clock running ({} s counted of 300), he's {} off: back for it now, before {} (DeathLog.tick)", d.at.toShortString(), d.loadedTicks / 20, (int) Math.sqrt(g.blockPosition().distSqr(d.at)), g.lastStep == null ? "anything else" : g.lastStep.skill()); }
            if (g.blockPosition().distSqr(d.at) <= 24 * 24) { int[] th = threatsAt(g, d.at, false); double hit = hitAt(g, d.at, false); if (th[0] != d.threat || th[1] != d.creepers || th[2] != d.dayGone || Math.abs(hit - d.hit) > 0.5) { d.threat = th[0]; d.creepers = th[1]; d.dayGone = th[2]; d.kinds = kindsAt(g, d.at, false); d.hit = hit; changed = true; } if (!d.checked) { d.checked = true; changed = true; } } // (seen there now: what's there now, not what was)
            if (!d.status.equals(st0)) { changed = true; String gone = d.lost, late = d.loadedTicks >= 6000 ? "gone, their time was up: " : "not there any more: "; if (left == 0) for (var e : counts(d.what).entrySet()) gone = plus(gone, e.getKey(), e.getValue()); if (left == 0 && gone.isEmpty() && d.took.isEmpty()) gone = "all of it"; // (a line from before 12-24: what left it wasn't on file)
                if (d.status.equals("collected") && !gone.isEmpty()) d.status = (d.took.isEmpty() ? "" : "collected: " + d.took + "; ") + late + gone; // (the dragon run of 12-24, 01:54:45: "collected", with the diamond boots, 20 gold and the blaze powder despawned)
                d.settledT = level.getGameTime(); ClaudeMod.LOGGER.info("[Claude deaths] his pile at {} in {}: {} ({} s loaded{}{})", d.at.toShortString(), dim, d.status, d.loadedTicks / 20, d.took.isEmpty() ? "" : "; he took " + d.took, d.lost.isEmpty() ? "" : "; left the world unpicked: " + d.lost);
                if (body && com.claudemod.mind.Mind.on(g)) { com.claudemod.mind.Mind.of(g).event("[body] Your things from where you died, at " + com.claudemod.mind.Job.xyz(d.at) + ": " + (d.status.startsWith("taken") ? com.claudemod.mind.Job.words(d.status) : (d.took.isEmpty() ? "" : "you took " + d.took + (gone.isEmpty() && left == 0 ? ", that's all of them" : "; ")) + (gone.isEmpty() ? "" : late + gone + (left > 0 ? "; " : "")) + (left > 0 ? "there still: " + whatOf(lost) : "")) + ".", d.took.isEmpty()); } }
        }
        if (changed) save(g);
        for (Death d : of(g)) { // a mob wearing his things off a settled pile: the pile stays open for its recovery, priced each time (ClaudeLife.recoverFromHolder), till they're back or left by price. C read "taken by a mob" and nothing came back for the piglin in his diamond leggings, rehearsal s1-9f30 17:51:42; stage 2689
            if (!d.status.startsWith("taken by a mob") || !d.dim.equals(dim)) continue; var ms = holdersOf(level, d); ms.removeIf(x -> { Long t0 = d.leftAt.get(x.getUUID()); return t0 != null && level.getGameTime() - t0 < 20 * Weights.w("recover.holder_again_s", 300); }); if (ms.isEmpty()) continue; var m = ms.get(0);
            if (com.claudemod.mind.Mind.on(g)) { if (g.hasLineOfSight(m) && d.toldHolders.add(m.getUUID())) com.claudemod.mind.Mind.of(g).event("[body] " + d.byMob + " of yours, from where you died, is on the " + d.holderKind + " at " + com.claudemod.mind.Job.xyz(m.blockPosition()) + ", " + (int) m.distanceTo(g) + " blocks off. Getting it back is your call: " + (com.claudemod.body.Body.on() ? "" : "`skill` recover_drops, or ") + "`fight`.", true); continue; }
            if (g.tickCount - backForTick <= 20 * 30 || g.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("recover_drops")) || g.lastStep != null && g.lastStep.skill().equals("recover_drops") && !(g.tasks.isEmpty() && g.currentTask == null)) continue;
            backForTick = g.tickCount; g.skillQueue.addFirst(new Skills.Step("recover_drops", "", 1));
            ClaudeMod.LOGGER.info("[Claude deaths] his {} on a {} at {}, {} off (off his pile at {}): back for it, priced against leaving it (DeathLog.tick)", d.byMob, d.holderKind, m.blockPosition().toShortString(), (int) m.distanceTo(g), d.at.toShortString());
            break; }
    }

    /** The same by where it lay, off the nearest within 8 (the stages'). */
    public static void tookOff(ClaudeEntity g, BlockPos p, String id, int n) { String dim = g.level().dimension().location().getPath(); of(g).stream().filter(d -> d.pending() && d.dim.equals(dim) && d.at.distSqr(p) <= 8 * 8).min(java.util.Comparator.comparingDouble(d -> d.at.distSqr(p))).ifPresent(d -> took(g, d, id, n)); }
    /** What he picked up off a pending pile of his (OwnEvents.onPickup), for its line: what he took, not "none of it picked up". Off the one it fell in, no other. (12-23: two piles 7.8 apart, and what he took off the one was on both lines.) */
    static void tookOff(ClaudeEntity g, ItemEntity i, String id, int n) { String dim = g.level().dimension().location().getPath(); Death d = fell(of(g), dim, i); if (d != null && d.pending() && d.at.distSqr(i.blockPosition()) <= (com.claudemod.director.ClaudeLife.ownDrop(g, i) || d.marked ? 48 * 48 : 8 * 8)) took(g, d, id, n); }
    private static void took(ClaudeEntity g, Death d, String id, int n) { d.took = plus(d.took, id, n); d.what = less(d.what, id, n); d.wasNear = true; save(g); }
    static String plus(String list, String id, int n) { var m = counts(list); m.merge(id, n, Integer::sum); return list(m); }
    /** The list less n of id ("cooked_cod 16, bow" less cooked_cod 16 = "bow"); "nothing left" when empty. */
    static String less(String what, String id, int n) { var m = counts(what); m.computeIfPresent(id, (k, v) -> v > n ? v - n : null); return m.isEmpty() ? "nothing left" : list(m); }
    private static Map<String, Integer> counts(String list) {
        Map<String, Integer> m = new java.util.LinkedHashMap<>(); if (list.isEmpty() || list.equals("nothing left")) return m;
        for (String s : list.split(", ")) { int i = s.lastIndexOf(' '); boolean n = i > 0 && s.substring(i + 1).chars().allMatch(Character::isDigit); m.merge(n ? s.substring(0, i) : s, n ? Integer.parseInt(s.substring(i + 1)) : 1, Integer::sum); } return m;
    }
    private static String list(Map<String, Integer> m) { return m.entrySet().stream().map(e -> e.getKey() + (e.getValue() > 1 ? " " + e.getValue() : "")).collect(java.util.stream.Collectors.joining(", ")); }
    /** On each thing that falls as he dies: when that was, so it's that death's wherever it drifts. */
    private static final String FELL = "claudeFell";
    /** The death it fell at. One that doesn't say so (from before 12-24) counts to the nearest of those whose things don't. (The dragon run of 12-24, 01:54: two piles 7 above each other in a river, and what drifted counted to the wrong one) */
    private static Death fell(List<Death> l, String dim, ItemEntity i) {
        long t = i.getPersistentData().getLong(FELL); if (t != 0) for (Death d : l) if (d.time == t && d.dim.equals(dim)) { d.marked = true; return d; }
        return l.stream().filter(d -> !d.marked && d.pile() && d.dim.equals(dim)).min(java.util.Comparator.comparingDouble(d -> d.at.distSqr(i.blockPosition()))).orElse(null);
    }
    /** How long most of it still lies there, in ticks. */
    public static int left(ClaudeEntity g, ServerLevel level, Death d) {
        int[] l = d.dim.equals(level.dimension().location().getPath()) && level.isPositionEntityTicking(d.at) ? itemsOf(g, level, d).stream().mapToInt(Clocks::left).sorted().toArray() : new int[0]; return Math.max(0, l.length == 0 ? 6000 - d.loadedTicks : l[l.length / 2]);
    }
    /** His other piles near that one, that he knows to lie there still. */
    public static List<Death> beside(ClaudeEntity g, String dim, BlockPos at) { return of(g).stream().filter(d -> d.pending() && d.dim.equals(dim) && !d.what.equals("nothing left") && d.at.distSqr(at) <= 48 * 48).toList(); }
    /** Logging only (11-10: his 7 rods' pile was "gone (nothing left there)" at 290 s counted, cause unproven): why an item off a pending pile left the world. */
    public static void onLeave(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e) {
        if (!(e.getEntity() instanceof ItemEntity it) || !(e.getLevel() instanceof ServerLevel level)) return;
        var r = it.getRemovalReason();
        if (r == null || r == net.minecraft.world.entity.Entity.RemovalReason.UNLOADED_TO_CHUNK || r == net.minecraft.world.entity.Entity.RemovalReason.UNLOADED_WITH_PLAYER || r == net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION) return;
        if (it.getItem().isEmpty() && all != null) for (var en0 : all.values()) for (Death d0 : en0) if (d0.pending() && d0.dim.equals(level.dimension().location().getPath()) && d0.at.distSqr(it.blockPosition()) <= 8 * 8) d0.pickT = level.getGameTime(); // (picked up off it just now: a mob's gear change after it is what it took, onEquip)
        if (!com.claudemod.director.ClaudeLife.ownDropId(it)) return; // (only what fell there is off his pile: what he digs and picks up within 8 of it was told as the pile's, three at one block a CONFLICT; stage 1881)
        String dim = level.dimension().location().getPath(); BlockPos p = it.blockPosition();
        java.util.Map.Entry<UUID, List<Death>> near = null; Death nd = null; // (his own drop, off the nearest pile of his within 48: a pile spreads down a slope, and one 16 under its spot went into the lava with no line, rehearsal s1-1ede pile C's diamond chestplate; stage 2652)
        if (all != null) for (var en0 : all.entrySet()) { Death d0 = fell(en0.getValue(), dim, it); if (d0 != null && d0.at.distSqr(p) <= 48 * 48 && (nd == null || d0.at.distSqr(p) < nd.at.distSqr(p))) { near = en0; nd = d0; } }
        if (nd != null) { var en = near; Death d = nd;
            if (it.getItem().isEmpty()) { d.pickT = level.getGameTime(); d.pickAt = p; } // (picked up off it here: a mob's gear change by this spot is what it took, onEquip; pile C's leggings went to a piglin 15 off its spot and nothing said so, rehearsal s1-ffd4 10:57:46; stage 2667)
            String why = it.getItem().isEmpty() ? "picked up (or merged)" : r == net.minecraft.world.entity.Entity.RemovalReason.KILLED ? "destroyed (fire, lava, cactus, explosion)" : it.getAge() >= it.lifespan ? "despawned" : "discarded (" + r + ")"; /* (lifespan: NeoForge's, 6000 unless a mod set it) */
            var pl = level.getNearestPlayer(it, -1);
            ClaudeMod.LOGGER.info("[Claude deaths] an item off his pile at {} left the world: {} ({}), age {} ticks ({} s counted on the pile), at {} in {} on {}, nearest player {}", d.at.toShortString() + (d.pending() ? "" : " (" + d.status + ")") /* (the nearest pile of his, settled or not: pile B's leftover crimson stem, B collected, was told as pile C's 36 off, rehearsal s1-ffd4 10:56:57) */, BuiltInRegistries.ITEM.getKey(it.getItem().getItem()).getPath(), why, it.getAge(), d.loadedTicks / 20, p.toShortString(), level.getBlockState(p).getBlock().getName().getString() + (level.getFluidState(p).isEmpty() ? "" : " / " + level.getFluidState(p).getType()), level.getBlockState(p.below()).getBlock().getName().getString(), pl == null ? "none" : pl.getName().getString() + " " + (int) pl.distanceTo(it) + " off");
            boolean lava = level.getFluidState(p).is(net.minecraft.tags.FluidTags.LAVA), fire = level.getBlockState(p).is(net.minecraft.tags.BlockTags.FIRE);
            if (!it.getItem().isEmpty() && (it.isOnFire() || lava || fire)) d.burnt = plus(d.burnt, BuiltInRegistries.ITEM.getKey(it.getItem().getItem()).getPath(), it.getItem().getCount()); // (told him with his pile: 06:10 12-22 dead in lava, he set out for things that had burned, Question.pile)
            if (!it.getItem().isEmpty() && !why.startsWith("picked")) d.lost = plus(d.lost, BuiltInRegistries.ITEM.getKey(it.getItem().getItem()).getPath(), it.getItem().getCount());
            if (!it.getItem().isEmpty() && !why.startsWith("picked")) { d.what = less(d.what, BuiltInRegistries.ITEM.getKey(it.getItem().getItem()).getPath(), it.getItem().getCount()); for (ServerLevel lv0 : level.getServer().getAllLevels()) if (lv0.getEntity(en.getKey()) instanceof ClaudeEntity g0) save(g0); } // (off the list: the run's worth and his words read what is still there; live 07:46:01 12-06 the cod, bow and arrows burnt and the pile still listed them, stage 1937)
            if (!it.getItem().isEmpty() && !why.startsWith("picked") && worthTrip(BuiltInRegistries.ITEM.getKey(it.getItem().getItem()).getPath())) for (ServerLevel lv : level.getServer().getAllLevels()) if (lv.getEntity(en.getKey()) instanceof ClaudeEntity g && !jobItem(g, BuiltInRegistries.ITEM.getKey(it.getItem().getItem()).getPath())) { // a valuable of his lost off his pile: never silent (stage 2652)
                Watchdog.incident(g, "PILE_VALUABLE_LOST", it.getItem().getCount() + " " + BuiltInRegistries.ITEM.getKey(it.getItem().getItem()).getPath() + " off his pile at " + d.at.toShortString() + " " + why + " at " + p.toShortString() + " in " + level.getBlockState(p).getBlock().getName().getString() + (level.getFluidState(p).isEmpty() ? "" : " / " + level.getFluidState(p).getType()) + " (" + d.loadedTicks / 20 + " s counted on the pile), him " + (g.level() == level ? (int) Math.sqrt(g.blockPosition().distSqr(p)) + " off" : "in another world")); break; }
            if (!it.getItem().isEmpty() && !why.startsWith("picked")) { // a job item lost off his pile: an incident of its own (D2D pass 143457, live 14:21:24 11-12: 2 blaze rods despawned 11 off him on the rods job, logged here only, no review named them; stage 1673)
                String id = BuiltInRegistries.ITEM.getKey(it.getItem().getItem()).getPath();
                for (ServerLevel lv : level.getServer().getAllLevels()) if (lv.getEntity(en.getKey()) instanceof ClaudeEntity g && jobItem(g, id)) {
                    Watchdog.incident(g, "JOB_ITEM_LOST", it.getItem().getCount() + " " + id + " off his pile at " + d.at.toShortString() + " " + why + " (" + d.loadedTicks / 20 + " s counted on the pile), him " + (g.level() == level ? (int) Math.sqrt(g.blockPosition().distSqr(p)) + " off" : "in " + g.level().dimension().location().getPath()) + ", step " + (g.lastStep == null ? "-" : g.lastStep.skill() + " " + g.lastStep.target()));
                    break; }
            }
            if (d.pending() && !it.getItem().isEmpty() && (lava || fire || r == net.minecraft.world.entity.Entity.RemovalReason.KILLED)) { // burned: once nothing worth a trip is left of the pile, it's gone, not waiting (live 01:57:13 11-12, review 015814-24: his diamond tools and iron set burned in the lava by his death spot, recover_drops still listed them "picked up if I pass them"; stage 1590)
                boolean left = false; for (ItemEntity o : level.getEntitiesOfClass(ItemEntity.class, new AABB(d.at).inflate(48), x -> x != it && x.isAlive() && com.claudemod.director.ClaudeLife.ownDropId(x))) if (worthTrip(BuiltInRegistries.ITEM.getKey(o.getItem().getItem()).getPath())) left = true;
                if (!left) { d.status = "gone: burned in the " + (lava ? "lava" : "fire") + " at " + p.toShortString(); ClaudeMod.LOGGER.info("[Claude deaths] his pile at {} in {}: {}", d.at.toShortString(), d.dim, d.status);
                    for (ServerLevel lv : level.getServer().getAllLevels()) if (lv.getEntity(en.getKey()) instanceof ClaudeEntity g) save(g); }
            }
            return;
        }
        if (it.getItem().isEmpty()) return; // (picked up or merged)
        String id = BuiltInRegistries.ITEM.getKey(it.getItem().getItem()).getPath(); // a job item off no pile of his, by him: what his own kills dropped (live 19:32:48 and 19:33:12 11-12: one rod into the lava, one left on a fence, no incident either time; stage 1692)
        for (ClaudeEntity g : level.getEntitiesOfClass(ClaudeEntity.class, new AABB(p).inflate(32), x -> x.isAlive())) if (jobItem(g, id)) {
            String why = r == net.minecraft.world.entity.Entity.RemovalReason.KILLED ? "destroyed (fire, lava, cactus, explosion)" : it.getAge() >= it.lifespan ? "despawned" : "discarded (" + r + ")";
            Watchdog.incident(g, "JOB_ITEM_LOST", it.getItem().getCount() + " " + id + " on the ground by him (no pile of his) " + why + " at " + p.toShortString() + " in " + level.getBlockState(p).getBlock().getName().getString() + (level.getFluidState(p).isEmpty() ? "" : " / " + level.getFluidState(p).getType()) + " on " + level.getBlockState(p.below()).getBlock().getName().getString() + ", age " + it.getAge() + " ticks, him " + (int) Math.sqrt(g.blockPosition().distSqr(p)) + " off, step " + (g.lastStep == null ? "-" : g.lastStep.skill() + " " + g.lastStep.target()));
            return; }
    }

    /** A mob put on or took in hand what was just picked up off his pile (vanilla: piglins take gold and any armor better than theirs, zombies that can pick up loot take gear): who has it, for the pile's line and the run's target. Rehearsal s1-34fe 23:02:30-46: a piglin by pile B took its diamond chestplate, leggings, helmet and shield and the line read "collected"; stage 2636. */
    public static void onEquip(net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent e) {
        if (!(e.getEntity() instanceof net.minecraft.world.entity.Mob m) || !(m.level() instanceof ServerLevel level) || e.getTo().isEmpty() || net.minecraft.world.item.ItemStack.isSameItem(e.getFrom(), e.getTo()) || all == null) return;
        String id = BuiltInRegistries.ITEM.getKey(e.getTo().getItem()).getPath(), dim = level.dimension().location().getPath(); long now = level.getGameTime();
        for (var en : all.entrySet()) for (Death d : en.getValue()) if (d.dim.equals(dim) && (d.pending() || now - d.settledT <= 40) && (m.tickCount > 5 || now - d.pickT <= 40) /* (not its spawn gear, told on its first tick, unless something was just picked up off his pile) */ && (m.blockPosition().distSqr(d.at) <= 12 * 12 || d.pickAt != null && now - d.pickT <= 40 && m.blockPosition().distSqr(d.pickAt) <= 4 * 4) && java.util.Arrays.stream(d.what.split(", ")).anyMatch(s -> s.equals(id) || s.startsWith(id + " "))) {
            d.byMob = plus(d.byMob, id, e.getTo().getCount()); d.what = less(d.what, id, e.getTo().getCount()); d.holder = m.getUUID(); d.holders.add(m.getUUID()); d.holderAt = m.blockPosition().immutable(); d.holderKind = m.getType().getDescription().getString();
            ClaudeMod.LOGGER.info("[Claude deaths] off his pile at {}: {} picked up by a {} at {}, now {} it (DeathLog.onEquip)", d.at.toShortString(), id, d.holderKind, d.holderAt.toShortString(), e.getSlot().isArmor() ? "wearing" : "holding");
            if (!d.pending() && !d.status.startsWith("taken by a mob") && mobTook(d)) { d.status = takenSaid(d); ClaudeMod.LOGGER.info("[Claude deaths] his pile at {} in {}: {} ({} s loaded{}) (settled the tick before the mob put it on)", d.at.toShortString(), dim, d.status, d.loadedTicks / 20, d.took.isEmpty() ? "" : "; he took " + d.took); } /* (the 5 s check can land between the pickup and the equip: it read "collected", batch run of stage 2636) */
            for (ServerLevel lv : level.getServer().getAllLevels()) if (lv.getEntity(en.getKey()) instanceof ClaudeEntity g) save(g);
            return; }
    }
    /** The mobs that took something off his pile and still wear or hold a kind of it, loaded and alive, in the order they took it. */
    public static List<net.minecraft.world.entity.Mob> holdersOf(ServerLevel level, Death d) {
        java.util.Set<String> took = new java.util.HashSet<>(); for (String s : d.byMob.split(", ")) if (!s.isEmpty()) took.add(s.split(" ")[0]);
        java.util.LinkedHashSet<UUID> ids = new java.util.LinkedHashSet<>(d.holders); if (d.holder != null) ids.add(d.holder); List<net.minecraft.world.entity.Mob> out = new ArrayList<>();
        for (UUID id : ids) if (level.getEntity(id) instanceof net.minecraft.world.entity.Mob m && m.isAlive()) for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) { var st = m.getItemBySlot(sl); if (!st.isEmpty() && took.contains(BuiltInRegistries.ITEM.getKey(st.getItem()).getPath())) { out.add(m); break; } }
        return out;
    }
    /** Something worth a run of its own went off his pile to a mob. */
    static boolean mobTook(Death d) { return java.util.Arrays.stream(d.byMob.split(", ")).anyMatch(s -> !s.isEmpty() && worthTrip(s.split(" ")[0])); }
    static String takenSaid(Death d) { return "taken by a mob: " + d.byMob + " on a " + d.holderKind + " last at " + d.holderAt.toShortString(); }
    /** The mob wearing or holding what it took off his pile, if it's loaded and alive: the target for getting it back (picked-up gear drops for sure when the mob dies). */
    public static net.minecraft.world.entity.Mob holderOf(ClaudeEntity g, ServerLevel level) { String dim = level.dimension().location().getPath();
        for (Death d : of(g)) if (d.holder != null && d.dim.equals(dim) && level.getEntity(d.holder) instanceof net.minecraft.world.entity.Mob m && m.isAlive()) return m; return null; }

    /** His pile's things wherever they lie: his own drops within 48 of its spot that fell there (fell; a pile spreads down a slope, slides, floats; pile C's diamond chestplate came to rest 16 under its spot, rehearsal s1-1ede; stage 2653). */
    public static List<ItemEntity> itemsOf(ClaudeEntity g, ServerLevel level, Death d) {
        List<ItemEntity> out = new ArrayList<>(); String dim = level.dimension().location().getPath(); if (!d.dim.equals(dim)) return out;
        java.util.Set<String> kinds = new java.util.HashSet<>(); for (String s : (d.what + ", " + d.took).split(", ")) if (!s.isEmpty()) kinds.add(s.split(" ")[0]);
        for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, new AABB(d.at).inflate(48), i -> i.isAlive() && !g.isGift(i) && (com.claudemod.director.ClaudeLife.ownDrop(g, i) || i.getPersistentData().getLong(FELL) == d.time || kinds.contains(BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).getPath())))) { // (his, or the kind his record has: after a restart which things were his isn't kept, and pile C's things 16 under its spot were never his again, rehearsal s1-d195 10:00:16; stage 2665)
            if (fell(of(g), dim, i) == d) out.add(i); } // (whatever that one's status: pile B collected, its leftover junk was told as pile C's; pile C given up, its things read as B's, rehearsal s1-595a 09:06:13; stages 2662, 2665)
        return out;
    }
    /** The valuable stacks his pending piles still hold (what fell, less what he's taken off them since): the room his pack keeps for them. */
    public static int valuablesDue(ClaudeEntity g) { int n = 0;
        for (Death d : of(g)) if (d.pending()) { for (String s : d.what.split(", ")) if (!s.isEmpty() && worthTrip(s.split(" ")[0])) n++; }
        return Math.max(0, n); }

    /** The stages' reset. */
    public static void reset(ClaudeEntity g) { of(g).clear(); save(g); }
    /** Tests: his list as a restart of the game reads it. */
    public static void reloadForTest(ClaudeEntity g) { save(g); all.remove(g.getUUID()); }

    /** He gives a pile up on purpose (they said so, or it isn't worth the risk). */
    /** An item his job needs: a dragon-path item (rods, powder, pearls, eyes), or what his step now or next is after. */
    static boolean jobItem(ClaudeEntity g, String id) {
        if (id.equals("blaze_rod") || id.equals("blaze_powder") || id.equals("ender_pearl") || id.equals("ender_eye")) return true;
        java.util.List<Skills.Step> steps = new java.util.ArrayList<>(); if (g.lastStep != null) steps.add(g.lastStep); var q = g.skillQueue.peekFirst(); if (q != null) steps.add(q);
        for (Skills.Step st : steps) { String tg = st.target() == null ? "" : st.target().toLowerCase(); int at = tg.indexOf('@'); if (at >= 0) tg = tg.substring(0, at); if (!tg.isEmpty() && (tg.equals(id) || tg.replace(' ', '_').equals(id))) return true; }
        return false;
    }
    public static void abandon(ClaudeEntity g, Death d, String why) { d.status = "abandoned: " + why; d.repriceKey = priceKey(g, d); save(g); ClaudeMod.LOGGER.info("[Claude deaths] his pile at {} in {}: {}", d.at.toShortString(), d.dim, d.status); }
    /** An abandoned pile that may still lie there: left on a priced look (recovery.trip, not their word, not "nothing left there", not the Nether way's own price), its clock not run out (loaded under 6000 ticks; seen gone settles it in tick). */
    /** What an abandoned pile was priced on: day or night where he is, his armor, a proper weapon, his health by 4s, the threats on record, him within 24 of it. */
    static String priceKey(ClaudeEntity g, Death d) { return com.claudemod.director.ClaudeLife.dayHere(g.level()) + "|" + g.getArmorValue() + "|" + com.claudemod.entity.goals.WorkGoal.properWeapon(g) + "|" + (int) g.getHealth() / 4 + "|" + d.threat + "/" + d.creepers + "/" + d.hit + "/" + d.dayGone + "|" + (g.blockPosition().distSqr(d.at) <= 24 * 24); }
    static boolean reopenable(Death d) { return d.status.startsWith("abandoned: looked: worth") && d.loadedTicks < 6000; }
    /**
     * An abandoned pile priced again, on load and whenever what priced it changes (day or night, his armor, weapon and health, the threats
     * on record, him within 24 of it): back to pending when it now pays its run. A record filed before knownAt (checked false) has its threat
     * columns re-derived through knownAt first. Live World 21 00:58:02 12-14: his iron kit abandoned at ~960 s against ~2376 s on a spent
     * creeper and a neutral enderman on record, and "abandoned" was for good with minutes left on its clock; stage 2361.
     * shortcut: an old record's re-derivation keeps only what he knows round the pile now (an unseen killer on it is lost with it); gone once no abandoned pile predates knownAt.
     */
    static void reprice(ClaudeEntity g, ServerLevel level, Death d) {
        if (!d.checked) { String was = d.threat + " hostile(s), " + d.creepers + " creeper(s), hit " + d.hit; int[] th = threatsAt(g, d.at, false); d.threat = th[0]; d.creepers = th[1]; d.dayGone = th[2]; d.kinds = kindsAt(g, d.at, false); d.hit = hitAt(g, d.at, false); d.checked = true; save(g);
            ClaudeMod.LOGGER.info("[Claude deaths] his pile at {} in {}: its threats on record re-derived through knownAt: {} -> {} hostile(s), {} creeper(s), hit {} (a record filed before it; DeathLog.reprice)", d.at.toShortString(), d.dim, was, d.threat, d.creepers, d.hit); }
        String key = priceKey(g, d);
        if (key.equals(d.repriceKey)) return; // (the same inputs it was left at: no flip back and forth)
        d.repriceKey = key;
        double worth = d.runWorthS(g), trip = tripS(g, d.dim, d.at);
        var m = java.util.regex.Pattern.compile("worth ~(\\d+) s, the run ~(\\d+) s").matcher(d.status); String was = m.find() ? "~" + m.group(1) + " s vs ~" + m.group(2) + " s" : d.status;
        if (worth <= trip) { ClaudeMod.LOGGER.info("[Claude deaths] his pile at {} in {}: re-priced, still left: worth ~{} s, the run ~{} s ({}) (DeathLog.reprice)", d.at.toShortString(), d.dim, (int) worth, (int) trip, lastTripSaid); return; }
        d.status = "pending"; save(g);
        ClaudeMod.LOGGER.info("[Claude deaths] his pile at {} in {}: re-priced: was abandoned at {}, now ~{} s vs ~{} s ({}): pending again (DeathLog.reprice)", d.at.toShortString(), d.dim, was, (int) worth, (int) trip, lastTripSaid);
    }

    /** The valuables he grabs first at his pile (Decide.grabAndRun): iron or better, or the gear the dragon path needs. The run itself is priced (worthS, tripS). */
    public static boolean worthTrip(String id) {
        return id.startsWith("iron_") || id.equals("raw_iron") || id.contains("diamond") || id.contains("netherite") || id.equals("emerald") || id.equals("shield") || id.equals("bow") || id.endsWith("_bed") || id.equals("ender_pearl") || id.equals("blaze_rod");
    }

    /** What fell ("id n, id n"), as the seconds to get it again: ClaudeLife.dropsWorth's points at recovery.trip_s_per_point. */
    /** A record's list of what lies there: each item and its count, as died() files it. */
    public static String whatOf(List<ItemEntity> items) { Map<String, Integer> what = new TreeMap<>(); for (ItemEntity i : items) what.merge(BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).getPath(), i.getItem().getCount(), Integer::sum);
        StringBuilder sb = new StringBuilder(); what.forEach((k, v) -> sb.append(sb.length() == 0 ? "" : ", ").append(k).append(v > 1 ? " " + v : "")); return sb.toString(); }
    /** A record's list as stacks (a count past a stack split into full ones). */
    static List<net.minecraft.world.item.ItemStack> stacksOf(String what) { List<net.minecraft.world.item.ItemStack> out = new ArrayList<>();
        for (String part : what.split(", ")) { String[] p = part.split(" "); if (p[0].isBlank()) continue; var item = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(p[0])); int n = 1; try { if (p.length > 1) n = Integer.parseInt(p[1]); } catch (NumberFormatException e) { }
            int max = Math.max(1, item.getDefaultMaxStackSize()); while (n > 0) { int k = Math.min(n, max); out.add(new net.minecraft.world.item.ItemStack(item, k)); n -= k; } }
        return out; }
    public static double worthS(String what) {
        double pts = 0;
        for (String part : what.split(", ")) { String[] p = part.split(" "); if (p[0].isBlank()) continue;
            var item = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(p[0]));
            int n = 1; try { if (p.length > 1) n = Integer.parseInt(p[1]); } catch (NumberFormatException e) { }
            pts += com.claudemod.director.ClaudeLife.worthEach(new net.minecraft.world.item.ItemStack(item)) * n; }
        return pts * Weights.w("recovery.trip_s_per_point", 3);
    }
    /** The run to a pile at `at` and back, priced (Decide.walkS: the walk and the hits on it); in another dimension a flat recovery.other_dim_trip_s. */
    /** The hostiles he knows of within 16 of a pile. */
    static int threatAt(ClaudeEntity g, BlockPos at) { return threatsAt(g, at, false)[0]; }
    /** {hostiles, creepers among them} he knows of within 16 of a pile; at his death the one that killed him too, seen or not (live 04:12 11-10: shot dead in a cave by a skeleton he never saw, the pile priced as if nothing was there, and he ran straight back into it unarmored). */
    static int[] threatsAt(ClaudeEntity g, BlockPos at, boolean dying) {
        var ms = knownAt(g, at, dying);
        int c = 0, gone = 0; for (var m : ms) if (m instanceof net.minecraft.world.entity.monster.Creeper) c++; else if (dayGone(m)) gone++;
        return new int[] {ms.size(), c, gone};
    }
    /** The hostiles he knows of within 16 of a pile, at his death the one that killed him too, seen or not. Not the creeper spent on him (vanilla discards a creeper in its own blast, the same tick, after his death is filed: ClaudeLife.noteDeath tags it) nor a neutral one not on him (an enderman: he never meets its eyes outside the hunt, ClaudeEntity.tick; a zombified piglin left be). Live World 21 00:20:59 12-14: the creeper that blew him up and an enderman 16 off filed as the pile's 2 threats (hit 7.0), "at the pile 2214 s" for his iron kit 40 s off down his own tunnel, passed over and abandoned; stage 2360. */
    public static java.util.List<net.minecraft.world.entity.monster.Monster> knownAt(ClaudeEntity g, BlockPos at, boolean dying) {
        var ms = new java.util.ArrayList<>(Perception.known(g, net.minecraft.world.entity.monster.Monster.class, new AABB(at).inflate(16), m -> m.isAlive()));
        if (dying && g.getLastHurtByMob() instanceof net.minecraft.world.entity.monster.Monster k && k.isAlive() && k.blockPosition().distSqr(at) <= 24 * 24 && !ms.contains(k)) ms.add(k);
        ms.removeIf(m -> m.getPersistentData().getBoolean(SPENT) || m instanceof net.minecraft.world.entity.NeutralMob && m.getTarget() != g);
        return ms;
    }
    /** Which those are, by kind. */
    private static String kindsAt(ClaudeEntity g, BlockPos at, boolean dying) { return knownAt(g, at, dying).stream().collect(java.util.stream.Collectors.groupingBy(m -> com.claudemod.director.Knowledge.id(m.getType()), java.util.TreeMap::new, java.util.stream.Collectors.counting())).entrySet().stream().map(e -> e.getValue() + " " + e.getKey()).collect(java.util.stream.Collectors.joining(", ")); }
    /** The tag on the creeper whose blast killed him (ClaudeLife.noteDeath): gone with its blast, never a threat at his pile. */
    public static final String SPENT = "claudeSpent";
    /** A kind that leaves a pile be by day under the open sky: the undead that burn (not a husk, a zombified piglin or a wither skeleton), a phantom, spiders and endermen gone neutral. shortcut: a helmet keeps one from burning; not read. */
    static boolean dayGone(net.minecraft.world.entity.Entity m) { return m instanceof net.minecraft.world.entity.monster.Zombie && !(m instanceof net.minecraft.world.entity.monster.Husk) && !(m instanceof net.minecraft.world.entity.monster.ZombifiedPiglin) || m instanceof net.minecraft.world.entity.monster.AbstractSkeleton && !(m instanceof net.minecraft.world.entity.monster.WitherSkeleton) || m instanceof net.minecraft.world.entity.monster.Phantom || m instanceof net.minecraft.world.entity.monster.Spider || m instanceof net.minecraft.world.entity.monster.EnderMan; }
    /** One hit of theirs before armor, the average over the hostiles he knows of round the pile (0: none known). */
    static double hitAt(ClaudeEntity g, BlockPos at, boolean dying) {
        var ms = knownAt(g, at, dying);
        double sum = 0; int n = 0; for (var m : ms) if (!(m instanceof net.minecraft.world.entity.monster.Creeper)) { sum += Decide.rawHit(m); n++; }
        return n == 0 ? 0 : sum / n;
    }
    /** What he knows waits at the pile, said for the trip's price line. */
    public static String threatNote(ClaudeEntity g, String dim, BlockPos at) {
        double sp = spawnerBlazesS(g, dim, at); String spNote = sp <= 0 ? "" : ", a blaze spawner by it keeps blazes coming (their fight ~" + (int) sp + " s at your gear now)"; // (the planner read only "a 14 s sprint" and sent him back to it, live 04:57 12-08; stage 1954)
        for (Death d : of(g)) if (d.at.equals(at) && d.dim.equals(dim)) return (d.threat == 0 ? "nothing known there" : !d.kinds.isEmpty() ? d.kinds + " known there" : d.threat + " hostile(s) known there" + (d.creepers > 0 ? ", " + d.creepers + " creeper(s)" : "")) + spNote;
        return "no death of his there";
    }
    /** The time on the pile picking it up with the hostiles he knows were round it (what killed him there, until he's seen it since), as his time: through his armor and health now, so better gear makes the run worth it again. */
    static double pileS(ClaudeEntity g, String dim, BlockPos at) { return pileS(g, dim, at, -1); }
    /** The same priced at day time tod0 (-1: runTod's). */
    static double pileS(ClaudeEntity g, String dim, BlockPos at, long tod0) { return Math.max(pileS0(g, dim, at, tod0), spawnerBlazesS(g, dim, at)); }
    /** Blazes from a spawner he knows of by the pile: the spawner keeps them coming while he's there, so they're priced as fight.flee prices blazes (FortressFight.fightS: their fireballs, his kills, the risk to what he carries), not as a few plain hits. Rehearsals 04:21 and 04:35 12-08 of the run to pile 14 at -58, 68, 34, the blaze spawner at -57, 70, 40 6 off: dead there both times in an iron set with a shield, priced "go for them ~3170 s" against "leave them ~4128 s" while fight.flee read the same 5-7 blazes at ~8000-14000 s; stage 1954. */
    static double spawnerBlazesS(ClaudeEntity g, String dim, BlockPos at) {
        ServerLevel pl = null; for (ServerLevel l0 : g.getServer().getAllLevels()) if (l0.dimension().location().getPath().equals(dim)) pl = l0;
        if (pl == null) return 0;
        boolean near = false; for (BlockPos q : Atlas.spots(g, pl, "blaze_spawner")) if (q.distSqr(at) <= 16 * 16) near = true;
        if (!near) return 0;
        int th = 0; for (Death d : of(g)) if (d.at.equals(at) && d.dim.equals(dim)) th = d.threat - Math.min(d.creepers, d.threat);
        boolean shield = g.getOffhandItem().is(net.minecraft.world.item.Items.SHIELD) || g.inventory.count(s -> s.is(net.minecraft.world.item.Items.SHIELD)) > 0;
        return FortressFight.fightS(g, g.getHealth(), g.getArmorValue(), g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS), shield, com.claudemod.director.Kit.food(g) > 0, 0, Math.max(th, Weights.w("recovery.spawner_blazes", 4)));
    }
    static double pileS0(ClaudeEntity g, String dim, BlockPos at, long tod0) {
        int th = 0, cr = 0, dg = 0; double hit = 0; for (Death d : of(g)) if (d.at.equals(at) && d.dim.equals(dim)) { th = d.threat; cr = Math.min(d.creepers, d.threat); hit = d.hit; dg = Math.min(d.dayGone >= 0 ? d.dayGone : d.hit <= 5 ? th - cr : 0, th - cr); } if (th == 0) return 0; /* (a record from before kinds were kept: a mean hit of 5 or under rules out wither skeletons, read as undead and spiders. shortcut: a guess for old records only; gone once every pending pile's record is newer) */
        ServerLevel level = (ServerLevel) g.level();
        if (level.dimension().location().getPath().equals(dim) && level.isPositionEntityTicking(at) && level.getNearestPlayer(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 128, net.minecraft.world.entity.EntitySelector.NO_SPECTATORS) == null) { for (Death d : of(g)) if (d.at.equals(at) && d.dim.equals(dim) && d.threat > 0) { com.claudemod.ClaudeMod.LOGGER.info("[Claude deaths] the {} hostile(s) he knew by his pile at {} despawned (its chunk ran with no player within 128: vanilla's despawn): struck off its record (DeathLog.pileS0)", d.threat, at.toShortString()); d.threat = 0; d.creepers = 0; d.dayGone = 0; d.hit = 0; } return 0; } /* (gone for good once seen gone, not back in the price the moment he comes within 128: live 09:34:42 12-08, death 17's iron 130 off, "at the pile 1173 s" for the 2 creepers on record once he was in range, the pile passed over for the frozen Nether one 47 s, and lost 35 off; stage 1960) */ /* (vanilla Mob.checkDespawn: a hostile with no player within 128 is gone at its next tick, so the ones he saw round the pile are gone while its chunk runs that far from any player; rehearsal 20:20 12-06: respawned naked, the iron set's pile 168 off with 4m25s on its clock and "at the pile 2858 s" for the strays that killed him there, the run left for the frozen Nether pile and the iron set despawned; stage 1944) */
        long tod = tod0 >= 0 ? tod0 : runTod(level, at, 2 * Math.sqrt(g.blockPosition().distSqr(at)) / Decide.sprint()); double on = Weights.w("recovery.on_pile_s", 15);
        if (dim.equals("overworld") && level.dimension() == net.minecraft.world.level.Level.OVERWORLD && tod >= burnTod() && tod < 12000 /* (once the sun burns them: at 23460-24000 the sky is still too dark for it, a skeleton shot him 16 -> 9 at 23600, rehearsal 19:47 12-07, stage 1948) */ && level.canSeeSky(at)) { th -= dg; if (th <= 0) return 0; } /* (by day under the open sky the undead on record burn and spiders and endermen leave him be. Rehearsal 18:47 12-07: two strays on record priced the pile ~2512 s at night 35 s before dawn; stage 1947) */
        // a creeper is its blast, not a 3 HP hit: the chance one gets to him in his time on the pile (D2D 04:12 11-10: 3-4 creepers at the pile priced as hitters, armor 0, a run back into them)
        double lamC = cr * (1 - Math.exp(-Weights.w("recovery.creeper_blast_per_s", 0.05) * on));
        double per = Decide.throughArmor(g, hit > 0 ? hit : Decide.hitHp()), hp = (Decide.danger(g, level, tod, on, th - cr) - Decide.danger(g, level, tod, on, 0)) / Decide.throughArmor(g, Decide.hitHp()) * per; /* (their own hits: a wither skeleton's 8, a blaze's fireball, through his armor as vanilla takes it; a fortress pile priced as zombies sent him back into 7 of them, D2D death 22:46:06 11-12, stage 1700) */
        return Decide.hpS(g, 0, hp, per) + Decide.blastS(g, lamC);
    }
    /** The time of day his run to a pile is priced at: now, while its chunk is loaded (its 5-min clock runs); by day when it's frozen unloaded in the overworld, since waiting for morning costs nothing (death 25, live 20:39 11-10: a pile with no threat priced ~2299 s at dusk against ~264 s of iron, ~139 s by day: never the run's target, then lost; stage 1398). */
    static long runTod(ServerLevel level, BlockPos at, double runS) {
        long tod = level.getDayTime() % 24000;
        return level.dimension() == net.minecraft.world.level.Level.OVERWORLD && !level.isPositionEntityTicking(at) && (tod < 1000 || tod + (long) (runS * 20) > 12000) ? 6000 : tod; // (a far pile keeps: he goes by day, and that holds for a run that would end in the dark too: begun at dusk, 11317, it was priced as a night run, 3485 s against 284 by day, and his full diamond kit left as "not worth the run", death 44 live 14:58 11-18, stage 1772)
    }
    /** Seconds to wait for first light before a run to a pile whose clock runs (its chunk loaded) in the overworld at night, when its clock spares the wait and the run after it (Clocks.spare); 0 otherwise. Rehearsal 18:47 12-07: 35 s to dawn, 190 s on the clock, the pile 58 off priced as a night run (~2746 s against ~1248 s of worth), and the run went for the frozen Nether pile instead; stage 1947. */
    public static double dawnWaitS(ClaudeEntity g, ServerLevel level, BlockPos at, double runS) {
        long tod = level.getDayTime() % 24000, b = burnTod();
        if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD || !level.isPositionEntityTicking(at) || tod >= b && tod < 12542 || level.isThundering()) return 0;
        double toDawn = (tod >= 12542 ? 24000 - tod + b : b - tod) / 20.0;
        return toDawn + runS <= Clocks.spare(g, level, at) ? toDawn : 0;
    }
    /** The day time the sun has the undead burning in the open: the sky bright enough at 0 (vanilla's sky darkening 0; 2-4 at 23460-23800, too dark for it), and recovery.undead_burn_tod after it for their fire to take them. Rehearsal 19:47 12-07: out at 23460, a skeleton still standing shot him 16 -> 9. */
    static long burnTod() { return (long) Weights.w("recovery.undead_burn_tod", 400); }
    /** What the last tripS was made of, for the line that uses it. */
    public static String lastTripSaid = "";
    /** The last tripS priced the run at first light (its clock spares the wait, and that run is the cheaper). */
    static boolean lastTripDawn;
    /** The run to this pile is the one at first light: he holds in cover till dawn, then goes (recover_drops, the hole's break-out). Rehearsal 19:25 12-07: the run priced at first light (fix153) went out at once, naked, 35 s before dawn, and died to the night 36 s in; stage 1948. */
    public static boolean waitsForLight(ClaudeEntity g, Death d) { tripS(g, d.dim, d.at); return lastTripDawn; }
    public static double tripS(ClaudeEntity g, String dim, BlockPos at) { lastTripDawn = false;
        if (!dim.equals(g.level().dimension().location().getPath())) { // through a portal of his: there and back, each way as TripPlan times it (his trail where he walked it, the ground he hasn't as it's priced, the crossing), chained through the quickest lit portal of his (the user 12-15: accurate estimates, a to b to c; it was the walk to it as a straight line, World 21's "~21 s" for 111 s and more; stage 2393)
            var lg = TripPlan.leg(g, g.level().dimension().location().getPath(), g.blockPosition(), dim, at);
            lastTripSaid = lg.how().startsWith("no portal") ? "no portal of his leads there: a flat price" : "through his portal: " + lg.how(); return 2 * lg.s() + pileS(g, dim, at); }
        ServerLevel level = (ServerLevel) g.level();
        double s = 2 * TripPlan.leg(g, dim, g.blockPosition(), dim, at).s(); // there and back as TripPlan times the way: his trail where he walked it, the ground he hasn't as it's priced (it was a straight line, "shortcut: not the walker's route")
        long tod = runTod(level, at, s); int n = Decide.hostilesAlong(g, g.blockPosition(), at); String fortOn = "";
        { BlockPos me = g.blockPosition(); double ax = at.getX() - me.getX(), az = at.getZ() - me.getZ(), l2 = Math.max(1, ax * ax + az * az), r = Weights.w("netherroute.fortress_r", 16);
          for (BlockPos q : FortressScout.knownPlaces(g, level, me, 192)) { double u = Math.max(0, Math.min(1, ((q.getX() - me.getX()) * ax + (q.getZ() - me.getZ()) * az) / l2)), ex = me.getX() + u * ax - q.getX(), ez = me.getZ() + u * az - q.getZ(), ey = me.getY() + u * (at.getY() - me.getY()) - q.getY();
            if (ex * ex + ez * ez <= r * r && Math.abs(ey) <= Weights.w("netherroute.fortress_dy", 10)) { n += (int) Weights.w("recovery.fortress_way_hostiles", 2); fortOn = ", a fortress he knows on it at " + q.toShortString(); break; } } } /* (its blazes and wither skeletons on the way, known by its bricks, his atlas or one heard: s1-c12f 09:04:44 read "0 hostiles known along it" with a wither skeleton heard on that way 26 s before; stage 2735) */ double pass = Math.min(s, Weights.w("recovery.hostile_pass_s", 10)); // (a mob he knows of is passed or shaken off, not at his heels the whole 300 blocks: one zombie by him priced a run for his iron at certain death)
        double cave = darkCave(level, at) ? Decide.caveS(g, at, s, s / 2, true) : 0; /* (true: the run to a pile under the ground makes a pick first (recover_drops), and a pick in the rock is a wall on demand: a fight he can end. Priced as he stood, unarmed with no blocks, it read "dark cave 3488 s" against ~918 s of his iron 130 off, and the frozen Nether pile was taken while this one's clock ran out; rehearsals 08:55 and 09:02 12-08, stage 1959) */ // a pile in a dark cave: Decide.caveS (D2D 2250death)
        double hp = Decide.hpS(g, Decide.danger(g, level, tod, s, 0) + Decide.danger(g, level, tod, pass, n) - Decide.danger(g, level, tod, pass, 0)), pile = pileS(g, dim, at);
        lastTripSaid = String.format("walk %.0f s, hits on the way %.0f s (%d hostiles known along it%s, at day time %d), at the pile %.0f s, dark cave %.0f s", s, hp, n, fortOn, tod, pile, cave);
        double dawn = dawnWaitS(g, level, at, s); /* (or the run at first light, when its clock spares the wait: the cheaper of the two) */
        if (dawn > 0) { double hpD = Decide.hpS(g, Decide.danger(g, level, burnTod(), s, 0) + Decide.danger(g, level, burnTod(), pass, n) - Decide.danger(g, level, burnTod(), pass, 0)), pileD = pileS(g, dim, at, burnTod()), later = dawn + s + hpD + pileD + cave;
            if (later < s + hp + pile + cave) { lastTripDawn = true; lastTripSaid = String.format("first light waited %.0f s (its clock spares it), then walk %.0f s, hits on the way %.0f s (%d hostiles known along it, by day), at the pile %.0f s, dark cave %.0f s", dawn, s, hpD, n, pileD, cave); return later; } }
        return s + hp + pile + cave;
    }

    /** A pile in a dark cave: no sky over it, the light by it under 8, so mobs spawn round it by day as by night. */
    public static boolean darkCave(ServerLevel level, BlockPos at) {
        if (!level.isLoaded(at) || level.canSeeSky(at)) return false;
        int light = 0; for (var d : net.minecraft.core.Direction.values()) { var q = at.relative(d); if (level.getBlockState(q).isAir()) light = Math.max(light, level.getMaxLocalRawBrightness(q)); }
        return light < 8;
    }
    /** A step in his plan that takes him to the pile's place anyway (the rods job to a blaze spawner he knows within 32 of it, in its dimension): the pile goes with that trip. Null: none. shortcut: blaze_rods only, the one job with its site on record; others once theirs are. */
    public static com.claudemod.entity.life.Skills.Step withJob(ClaudeEntity g, Death d) {
        if (g.getServer() == null) return null; ServerLevel dl = null; for (ServerLevel l : g.getServer().getAllLevels()) if (l.dimension().location().getPath().equals(d.dim)) dl = l; if (dl == null) return null;
        List<com.claudemod.entity.life.Skills.Step> steps = new ArrayList<>(g.skillQueue); if (g.lastStep != null) steps.add(g.lastStep); steps.addAll(com.claudemod.director.ClaudeLife.dragonOpenSteps(g));
        for (var s0 : steps) if (s0.skill().equals("blaze_rods")) for (BlockPos q : Atlas.spots(g, dl, "blaze_spawner")) if (q.distSqr(d.at) <= 32 * 32) return s0;
        return null;
    }
    /** The blaze spawner by the pile that its job goes to (withJob's), or null. */
    public static BlockPos jobSite(ClaudeEntity g, Death d) {
        if (g.getServer() == null) return null; for (ServerLevel l : g.getServer().getAllLevels()) if (l.dimension().location().getPath().equals(d.dim)) for (BlockPos q : Atlas.spots(g, l, "blaze_spawner")) if (q.distSqr(d.at) <= 32 * 32) return q;
        return null;
    }
    /** The pending pile to go for: the one worth most over its run in this dimension, else the newest worth its run elsewhere; null when none. A pile with nothing worth it (worthTrip, by what fell) is never the run's target, here or elsewhere: it's picked up only if it lies on his way (Day to Day 11-05: a wooden pick and planks in the Nether, newest, chosen over the iron set). */
    private static int nextPassLog = -100000;
    /** His pending pile here whose despawn clock runs now (its spot entity-ticking, time left on it), or null. */
    public static Death ticking(ClaudeEntity g, net.minecraft.server.level.ServerLevel level) { String dim = level.dimension().location().getPath(); Death d = next(g, dim); return d != null && d.pending() && d.dim.equals(dim) && d.loadedTicks < 6000 && level.isPositionEntityTicking(d.at) ? d : null; }
    /** recover_drops' last word with nothing on the ground. At his latest pile here, picked up: his things are back. Said as "it despawned or someone took it, none of it came back to my pack" 4 s after he collected all 35 stacks of it (live 06:24:09 12-12, World 19, and both rehearsals; the planner reads the line): stage 2127. */
    public static String nothingLeft(ClaudeEntity g, String dim, boolean died) {
        Death got = null; for (Death d : of(g)) if (d.pile() && d.dim.equals(dim) && d.at.distSqr(g.blockPosition()) <= 16 * 16) got = d; // (the latest death here)
        if (got != null && got.status.equals("collected")) { boolean letGo = !g.level().getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(got.at).inflate(16), i -> i.isAlive() && com.claudemod.director.ClaudeLife.ownDropId(i) && g.isGift(i)).isEmpty(); return "done: my things at " + got.at.toShortString() + " are back in my pack" + (letGo ? ", what's left there is junk I let go" : ", nothing of them left on the ground"); } // (junk let go isn't "nothing left", stage 2828)
        if (got != null && got.status.startsWith("taken by a mob")) return "done on the ground: " + got.byMob + " of mine went to a " + got.holderKind + " (last at " + got.holderAt.toShortString() + ", it wears or holds them now)" + (got.took.isEmpty() ? "" : "; the rest is back in my pack");
        return "done: nothing of yours left on the ground" + (died ? " where you died" : "") + ": it despawned or someone took it, none of it came back to my pack";
    }
    /** The last pending pile there is, here before elsewhere, whatever it's worth; null: none. */
    public static Death newest(ClaudeEntity g, String dim) { Death best = null; for (Death d : of(g)) if (d.pending() && (best == null || d.dim.equals(dim) || !best.dim.equals(dim))) best = d; return best; }
    public static Death next(ClaudeEntity g, String dim) {
        if (g.level() instanceof net.minecraft.server.level.ServerLevel sl && dim.equals(PortalMap.dim(sl)) && of(g).stream().filter(Death::pending).collect(java.util.stream.Collectors.groupingBy(d -> d.dim, java.util.stream.Collectors.counting())).values().stream().anyMatch(n -> n >= 2)) return TripPlan.firstPile(g, sl); // (2+ piles in one world, their clocks running together once he's there; one a world: as ever below, first light, the hits and dark caves priced) // (two piles or more: the order that brings the most home before their clocks, every order tried, not the newest; World 21 12-14/15, two diamond sets in the Nether at 2 and 5 min and an overworld pile with 15 s left; stage 2393)
        Death best = null; double most = 0;
        for (Death d : of(g)) if (d.pending() && d.dim.equals(dim)) { double w0 = worthS(d.what), t0 = tripS(g, d.dim, d.at), net = w0 - t0; if (net > most) { most = net; best = d; } else if (g.tickCount - nextPassLog > 200 || g.tickCount < nextPassLog) { nextPassLog = g.tickCount; com.claudemod.ClaudeMod.LOGGER.info("[Claude deaths] next: his pile at {} in {} passed over: worth ~{} s, the run ~{} s ({}), him at {} (DeathLog.next)", d.at.toShortString(), dim, (int) w0, (int) t0, lastTripSaid, g.blockPosition().toShortString()); } }
        if (best != null) return best;
        for (Death d : of(g)) if (d.pending() && !d.dim.equals(dim) && d.worthWalk(g)) best = d; // (newest: last on the list)
        return best;
    }

    /** The checklist for his prompts (planner and chat). */
    public static String describe(ClaudeEntity g, ServerLevel level) {
        List<Death> l = of(g); if (l.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("  YOUR DEATHS CHECKLIST (exact; pending = your things still lie there; items in an unloaded chunk don't age; answer where your stuff is from this list only):\n");
        int from = Math.max(0, l.size() - 6);
        for (int i = l.size() - 1; i >= from; i--) { Death d = l.get(i);
            sb.append("   - ").append(d.dim).append(" at ").append(d.at.toShortString()).append(d.time > 0 ? ", " + (level.getGameTime() - d.time) / 1200 + " min ago" : "")
              .append(": ").append(d.status.toUpperCase().startsWith("PENDING") ? (d.worth(g) ? "PENDING" : "PENDING, not worth a run from here (~" + (int) worthS(d.what) + " s to get again, the run ~" + (int) tripS(g, d.dim, d.at) + " s): picked up only on your way") : d.status).append(d.dim.equals(level.dimension().location().getPath()) ? "" : " (other dimension: through your portal)")
              .append("; fell: ").append(d.what.length() > 160 ? d.what.substring(0, 160) + "..." : d.what).append("\n"); }
        return sb.toString();
    }
}
