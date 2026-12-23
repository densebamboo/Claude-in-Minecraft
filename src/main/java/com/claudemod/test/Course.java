package com.claudemod.test;

import com.claudemod.ClaudeMod;
import com.claudemod.body.Body;
import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Watchdog;
import com.claudemod.entity.life.Whereabouts;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Job;
import com.claudemod.mind.Mind;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * Stage 3130, never in the gate: the course against the clock, one launch, whichever body is on (BODY-REWRITE.md, "Proof"). -Dclaude.course=1,7 for some of its legs, -Dclaude.body=old for the old body.
 * Each leg is a call of his mind's own tools (a script in its place), at the game's real speed. Asked of each only: did he do it, how fast, does what he's told match the world. A leg never ends the run: the table is the result.
 * The exact player's seconds come from the game's own numbers (LivingEntity.travel, MultiPlayerGameMode, Minecraft.rightClickDelay), worked out below.
 */
final class Course {
    private Course() {}
    /** old: the old body's seconds, to beat (-1: it never got there). */
    private record Leg(String name, double old, int exact, Runnable set, String calls, BooleanSupplier did) {}
    /** The old body's seconds, the mean of 3 runs (4 from the tunnel on), a74a4305, 12-22; -1: it never did it (in 16 it went straight for the cave behind the rock). Fights go by luck (an arrow does 6 to 10), a second either way: read them over three runs. */
    private static final double[] OLD = {10.9, 7.7, 3.9, 6.3, 10.7, 34.1, 18.5, 41.3, 8.5, -1, 11.5, 3.1, 3.4, 3.3, 17.7, -1};
    private static final List<Mob> foes = new ArrayList<>();
    private static List<Integer> list; private static List<String> table; private static Leg leg; private static BlockPos o, start;
    private static int at, t0, began, there, broke, tooFast; private static float health, lost; private static long nextTick; private static boolean on, listening; static boolean died;
    /** Where he went, from the leg's middle; the same and his words of the leg before (15, for 16 to be held against). */
    private static List<BlockPos> way = List.of(), wayPlain; private static String wordsPlain;
    private static double sum, sumExact, sumOld; private static int done, wrong;

    /** From now on he can't die, it's only written down. */
    static void guard(boolean now) {
        if (!listening) { listening = true; net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Pre e) -> { if (on && e.getEntity() instanceof ClaudeEntity x && e.getNewDamage() >= x.getHealth()) { e.setNewDamage(0); x.setHealth(20); died = true; } }); /* (the blow, not the death: his own die() brings a new him whatever becomes of that event) */
            // (a player's client: a tick to begin a block, its ticks to break, five more before the next: MultiPlayerGameMode.continueDestroyBlock; one that breaks at a touch has no wait)
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e) -> { if (!on || !(e.getPlayer() instanceof ClaudeEntity x)) return; float p = e.getState().getDestroyProgress(x, x.level(), e.getPos()); int now1 = x.getServer().getTickCount(); if (p < 1 && now1 - broke < Math.ceil(1 / p) + 6) tooFast++; broke = p < 1 ? now1 : now1 - 6; }); }
        on = now; died = false;
    }

    /** One tick at the game's real speed: the test server ticks as fast as it can, and his searches take real milliseconds. */
    static void pace(boolean first) {
        long now = System.nanoTime(); if (first || now - nextTick > 2_000_000_000L) nextTick = now; nextTick += 50_000_000L;
        try { while (System.nanoTime() < nextTick) Thread.sleep(1); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = !"old".equals(System.getProperty("claude.body")); list = new ArrayList<>(); for (String s : System.getProperty("claude.course", "1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16").split(",")) list.add(Integer.parseInt(s.trim())); table = new ArrayList<>(); at = done = wrong = 0; sum = sumExact = sumOld = 0; t0 = 1; }
        int in = t[0] - t0, n = list.get(at);
        if (in == 0) { o = new BlockPos(64000, 160, 64000 + 200 * n); guard(false); }
        if (in % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 5, o);
        if (in < 10) return true;
        for (var m : level.getEntitiesOfClass(Mob.class, new AABB(o).inflate(70))) if (!foes.contains(m)) m.discard();
        if (in == 10) {
            foes.clear(); ClaudeBodyTest.scenarioReset(c); c.removeAllEffects(); ClaudeBodyTest.basePlatform(level, o, 34); ClaudeBodyTest.hStart(c, h, level, mock, o); if (c.mind != null) c.mind.close(); c.mind = null; c.jobs.clear();
            leg = leg(n, c, level); leg.set.run(); Watchdog.teleported(c); boolean[] sent = {false}; MindStages.lead(said -> { if (sent[0] || !said.contains("says")) return ""; sent[0] = true; return leg.calls; }); // (from here to the next leg: with nobody in his mind's place the old head began a kit of its own)
        }
        if (in < 30) { c.teleportTo(level, start.getX() + 0.5, start.getY(), start.getZ() + 0.5, -90f, 0f); c.setDeltaMovement(0, 0, 0); c.setHealth(20); mock[0].teleportTo(level, start.getX() - 1.5, start.getY(), start.getZ() + 0.5, -90f, 0f); Whereabouts.toldQuiet(c, mock[0], mock[0].position()); return true; }
        pace(in == 30);
        if (in == 30) { way = new ArrayList<>(); tooFast = 0; broke = -1000; began = there = -1; lost = 0; health = 20; guard(true); foes.forEach(m -> m.setNoAi(false)); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 60, o.getZ() + 0.5, 0f, 0f); ChatListener.respond(mock[0], "now", false); return true; }
        if (began < 0 && !c.jobs.isEmpty()) began = in; // (the clock starts as the first call reaches his hands)
        BlockPos cell = c.blockPosition().subtract(o); if (way.isEmpty() || !way.get(way.size() - 1).equals(cell)) way.add(cell);
        lost += Math.max(0, health - c.getHealth()); health = c.getHealth(); if (health < 7 && !died) { if (lost >= 20) died = true; c.setHealth(20); health = 20; } // (never dead here: what he lost is counted, 20 of it is a death)
        if (began >= 0 && there < 0 && !died && leg.did.getAsBoolean()) there = in;
        boolean over = !c.jobs.isEmpty() && c.jobs.stream().allMatch(j -> j.ended >= 0) && c.mind != null && c.mind.quiet(), gone = !foes.isEmpty() && foes.stream().allMatch(m -> m.isRemoved() || m.getHealth() <= 0) && !leg.did.getAsBoolean();
        int cap = Math.max(20 * 20, Math.min(20 * 90, 4 * leg.exact)); if (began < 0 ? in < 30 + 20 * 8 : !over && !gone && !died && in - began < cap && (there < 0 || in - there < 20 * 6)) return true;
        String said = MindStages.api.all(); int ended = c.jobs.isEmpty() ? -1 : c.jobs.stream().mapToInt(j -> j.ended).max().orElse(-1); boolean did = there >= 0 && !died, told = over || began < 0, says = told && began >= 0 && c.jobs.stream().noneMatch(j -> no(j.result)), lie = told && says != did;
        double s = did ? (there - began) / 20.0 : (in - began) / 20.0, x = leg.exact / 20.0; if (did) { done++; sum += s; sumExact += x; } if (lie) wrong++; if (did && leg.old > 0) sumOld += leg.old;
        table.add(String.format(Locale.ROOT, "%-26s %-9s %6.1f s  exact %5.1f  %4.1fx  old %s  -%d hp  %s", leg.name, did ? "done" : died ? "DEAD" : "NOT DONE", s, x, s / x, leg.old < 0 ? "    -" : String.format(Locale.ROOT, "%5.1f%s", leg.old, did && s > leg.old * 1.05 ? " SLOWER" : ""), Math.round(lost), !told ? "not told anything yet" : lie ? "TOLD WRONG" : "told right") + (tooFast > 0 ? ", " + tooFast + " block(s) dug QUICKER THAN A PLAYER CAN" : "") + (did ? "" : ", why: " + (gone ? "it was gone before he had killed it (a creeper: it blew up)" : why(said, c))));
        if (n == 15) { wayPlain = way; wordsPlain = words(c); } else if (n == 16 && wayPlain != null) table.set(table.size() - 1, table.get(table.size() - 1) + unseen(c));
        ClaudeMod.LOGGER.info("[course] {} // he was told: {}", table.get(table.size() - 1), c.jobs.isEmpty() ? said.substring(Math.max(0, said.length() - 400)).replace("\n", " // ") : c.jobs.stream().map(j -> j.result.length() > 400 ? j.result.substring(0, 400) : j.result).distinct().limit(4).toList());
        guard(false); ClaudeLife.interrupt(c, "the course's next leg", false); c.commandActive = false; if (c.mind != null) c.mind.close(); c.mind = null; ClaudeBodyTest.hEnd(c, level, o); foes.forEach(Mob::discard);
        t0 = t[0] + 1; if (++at < list.size()) return true;
        for (String r : table) ClaudeMod.LOGGER.info("[course] | {}", r);
        ClaudeMod.LOGGER.info("[course] | {} of {} done, {} s for them against {} s exact ({}x), {} s the old body's for those it did too; told wrong {} time(s)", done, table.size(), Math.round(sum), Math.round(sumExact), String.format(Locale.ROOT, "%.1f", sum / Math.max(1, sumExact)), Math.round(sumOld), wrong);
        Body.test = false; Mind.testHead = null; ClaudeBodyTest.pass(stage, t, "the course is run"); return true;
    }

    /** The first reason he was given, else the end of what he was told. */
    private static String why(String said, ClaudeEntity c) { var m = Pattern.compile("failed: ([^.]{0,200})").matcher(said); return m.find() ? m.group(1) : c.jobs.isEmpty() ? "no job of his ever began" : c.jobs.peekLast().ended < 0 ? "still at it" : c.jobs.peekLast().result; }
    /** What the hidden cave and lava changed, though he never saw them: nothing, for one who knows only what he has seen. */
    private static String unseen(ClaudeEntity c) {
        BlockPos off = null; for (int k = 0; k < 2 && off == null; k++) { List<BlockPos> a = k == 0 ? way : wayPlain, b = k == 0 ? wayPlain : way; off = a.stream().filter(q -> b.stream().noneMatch(w -> Math.max(Math.abs(w.getX() - q.getX()), Math.max(Math.abs(w.getY() - q.getY()), Math.abs(w.getZ() - q.getZ()))) <= 1)).findFirst().orElse(null); }
        String w = words(c); return (off == null ? ", the SAME WAY" : ", ANOTHER WAY (the first spot of it that isn't in both: " + off.toShortString() + " from the middle)") + (w.equals(wordsPlain) ? " and words" : ", OTHER WORDS: " + w + " // without them: " + wordsPlain);
    }
    /** What he was told of his jobs, without the numbers (seconds and what fell where differ from run to run). */
    private static String words(ClaudeEntity c) { StringBuilder b = new StringBuilder(); for (Job j : c.jobs) b.append(j.result.replaceAll("-?[0-9.]+", "#")).append(' '); return b.toString().trim(); }
    /** Does that say it wasn't done? */
    static boolean no(String r) {
        var far = Pattern.compile("You're ([0-9.]+) blocks from it").matcher(r);
        return r.contains("failed") || r.contains("ot done") || r.contains("before its end") || r.contains("did not do") || far.find() && Double.parseDouble(far.group(1)) > 2.5;
    }

    // ---- the legs, each on a floor of its own, east from `start`
    private static Leg leg(int n, ClaudeEntity c, ServerLevel level) {
        double old = OLD[n - 1]; start = o; BlockPos g;
        switch (n) {
            case 1: start = o.offset(-30, 0, 0); return go("60 of open ground", old, run(58.5, true), o.offset(30, 0, 0), c, () -> {});
            case 2: start = o.offset(-21, 0, 0); return go("42 through a forest", old, run(41.5, true), o.offset(21, 0, 0), c, () -> { for (int x = -18; x <= 18; x += 4) for (int z = -26; z <= 26; z += 4) ClaudeBodyTest.baseTree(level, o.offset(x, 0, z + (x + 18) / 4 % 2 * 2)); });
            case 3: /* (counted as flat ground: up steps he lands sooner and jumps oftener, so a little under it can be) */ start = o.offset(-6, 0, 0); return go("14 up on stairs", old, run(22.5, true), o.offset(18, 14, 0), c, () -> { for (int x = 0; x <= 24; x++) { int y = Math.min(x, 13); if (y > 0) fill(level, o.offset(x, 0, -2), o.offset(x, y - 1, 2), Blocks.STONE); for (int z = -2; z <= 2; z++) level.setBlock(o.offset(x, y, z), x <= 13 ? Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST) : Blocks.STONE.defaultBlockState(), 2 | 16); } });
            case 4: start = o.offset(-8, 14, 0); return go("two gaps of 3", old, run(22.5, true), o.offset(16, 14, 0), c, () -> { deck(level, -12, -1); deck(level, 3, 8); deck(level, 12, 20); });
            case 5: start = o.offset(-18, 0, 0); return go("24 of water", old, run(5.5, true) + swim(24) + run(5, true), o.offset(18, 0, 0), c, () -> { fill(level, o.offset(-13, -4, -31), o.offset(12, -4, 31), Blocks.STONE); fill(level, o.offset(-12, -3, -30), o.offset(11, -1, 30), Blocks.WATER); });
            case 6: { int[][] p = {{-18, 4, 8}, {-6, 4, 8}, {-6, 2, -8}, {10, 2, -8}, {10, 4, 6}, {22, 4, 6}}; start = o.offset(-18, 4, 8); // (70 along its middle, 66 with its corners cut)
                return go("66 of winding cave", old, run(64.5, true), o.offset(22, 4, 6), c, () -> { fill(level, o.offset(-24, 0, -14), o.offset(28, 12, 14), Blocks.STONE); for (int k = 0; k + 1 < p.length; k++) { int len = Math.abs(p[k + 1][0] - p[k][0]) + Math.abs(p[k + 1][2] - p[k][2]); for (int i = 0; i <= len; i++) { double f = (double) i / len; BlockPos q = o.offset((int) Math.round(p[k][0] + f * (p[k + 1][0] - p[k][0])), (int) Math.round(p[k][1] + f * (p[k + 1][1] - p[k][1])), (int) Math.round(p[k][2] + f * (p[k + 1][2] - p[k][2]))); fill(level, q.offset(-1, 0, -1), q.offset(1, 3, 1), Blocks.AIR); } }
                    for (int k = 0; k < p.length; k++) fill(level, o.offset(p[k][0] - 1, p[k][1] - 1, p[k][2] - 1), o.offset(p[k][0] + 1, p[k][1] - 1, p[k][2] + 1), Blocks.STONE); }); }
            case 7: start = o.offset(-4, 14, 0); return go("a bridge of 20", old, run(3, true) + (int) Math.ceil(20 / (0.098 / 0.454)) + run(2.5, true), o.offset(24, 14, 0), c, () -> { deck(level, -8, -1); deck(level, 20, 28); }); // (walking backwards, a block under the edge each time: the fastest with no jump; no sprint backwards)
            case 8: { g = o.offset(8, 0, 0); start = o.offset(-13, 0, 0); return go("a tunnel of 20", old, dig(level, Blocks.STONE, 40) - 6, g, c, () -> { fill(level, o.offset(-28, 0, -15), o.offset(23, 14, 15), Blocks.STONE); fill(level, start, start.above(), Blocks.AIR); fill(level, o.offset(8, 0, 0), o.offset(8, 1, 0), Blocks.AIR); }); }
            case 9: return go("10 up a cliff", old, run(2.5, false) + pillar(10) + run(2.5, false), o.offset(7, 10, 0), c, () -> fill(level, o.offset(4, 0, -8), o.offset(16, 9, 8), Blocks.STONE));
            case 10: { start = o.offset(0, 14, 0); StringBuilder b = new StringBuilder(); List<BlockPos> spots = new ArrayList<>(); for (int x = 3; x <= 7; x++) for (int z : new int[] {0, 1, 2, -1, -2}) { BlockPos q = o.offset(x, 13, z); spots.add(q); b.append(b.isEmpty() ? "" : ",").append(MindStages.call("p" + spots.size(), "place", "\"item\":\"cobblestone\",\"at\":\"" + MindStages.xyz(q) + "\"")); }
                return new Leg("a 5x5 floor", old, 25 * 4, () -> { deck(level, -4, 11); for (BlockPos q : spots) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); give(c, Items.COBBLESTONE, 64); }, b.toString(), () -> spots.stream().allMatch(q -> level.getBlockState(q).is(Blocks.COBBLESTONE))); } // (a button held clicks every 4 ticks)
            case 11: return fight("three zombies", old, EntityType.ZOMBIE, 12, 3, c, level);
            case 12: return fight("a skeleton", old, EntityType.SKELETON, 16, 1, c, level);
            case 13: return fight("a blaze", old, EntityType.BLAZE, 12, 1, c, level);
            case 14: return fight("a creeper", old, EntityType.CREEPER, 12, 1, c, level);
            case 15: case 16: start = o.offset(-7, 0, 0); return go(n == 15 ? "12 through solid rock" : "a cave, lava unseen by it", old, dig(level, Blocks.STONE, 26) - 6, o.offset(7, 0, 0), c, () -> { fill(level, o.offset(-20, 0, -12), o.offset(20, 9, 12), Blocks.STONE); for (int x = -7; x <= 7; x += 14) fill(level, o.offset(x, 0, 0), o.offset(x, 1, 0), Blocks.AIR);
                if (n == 16) { fill(level, o.offset(-6, 0, 3), o.offset(6, 2, 5), Blocks.AIR); fill(level, o.offset(-4, 0, -4), o.offset(4, 1, -3), Blocks.LAVA); } }); // (two blocks of rock between his line and each: no player knows of them)
            default: throw new IllegalArgumentException("no leg " + n);
        }
    }
    private static Leg go(String name, double old, int exact, BlockPos to, ClaudeEntity c, Runnable set) {
        boolean bare = name.startsWith("two gaps"); // (nothing to bridge with: a jump)
        return new Leg(name, old, exact, () -> { set.run(); if (!bare) { give(c, Items.IRON_PICKAXE, 1); give(c, Items.COBBLESTONE, 64); } }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(to) + "\",\"within\":1"), () -> Math.hypot(c.getX() - to.getX() - 0.5, c.getZ() - to.getZ() - 0.5) <= 1.5 && Math.abs(c.getY() - to.getY()) < 0.6 && c.onGround());
    }
    /** Full iron, a sword, a shield and a bow; them `off` blocks away in the open, by day with a button on their heads (no fire, no armor). */
    private static Leg fight(String name, double old, EntityType<? extends Mob> kind, int off, int many, ClaudeEntity c, ServerLevel level) {
        Mob one = kind.create(level); int hits = (int) Math.ceil(one.getHealth() / CombatRules.getDamageAfterAbsorb(one, 6 * 1.5f, level.damageSources().playerAttack(c), one.getArmorValue(), (float) one.getAttributeValue(Attributes.ARMOR_TOUGHNESS)));
        int exact = kind == EntityType.BLAZE ? 3 * 21 + off / 3 : run(off - 3, true) + 12 * (hits * many - 1); // (a falling hit with the iron sword, full again after 12 ticks; a bow drawn full in 20, its arrow 3 a tick and 6 to 10 of the blaze's 20)
        StringBuilder b = new StringBuilder(); String id = EntityType.getKey(kind).getPath(); if (Body.test) b.append(MindStages.call("f", "fight", "\"who\":\"" + id + "\",\"count\":" + many)); else for (int i = 0; i < many; i++) b.append(i == 0 ? "" : ",").append(MindStages.call("f" + i, "attack", "\"target\":\"" + id + "\""));
        return new Leg(name, old, exact, () -> { MindTrials.kit(c); give(c, Items.BOW, 1); give(c, Items.ARROW, 32);
            for (int i = 0; i < many; i++) { Mob m = kind.create(level); m.setNoAi(true); m.moveTo(o.getX() + off + 0.5, o.getY() + (kind == EntityType.BLAZE ? 1 : 0), o.getZ() + 0.5 + 4 * (i - many / 2), 90, 0); if (kind == EntityType.SKELETON) m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); m.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.STONE_BUTTON)); m.setPersistenceRequired(); level.addFreshEntity(m); foes.add(m); }
        }, b.toString(), () -> foes.stream().allMatch(m -> m.getHealth() <= 0));
    }
    private static void deck(ServerLevel level, int x0, int x1) { fill(level, o.offset(x0, 13, -3), o.offset(x1, 13, 3), Blocks.STONE); }
    static void fill(ServerLevel level, BlockPos a, BlockPos b, Block k) { for (BlockPos q : BlockPos.betweenClosed(a, b)) level.setBlock(q, k.defaultBlockState(), 2 | 16); }
    static void give(ClaudeEntity c, Item i, int n) { c.getInventory().add(new ItemStack(i, n)); }

    // ---- the exact player, in ticks
    /** Straight on from standing: sprinting, or a sprint-jump again the tick he lands (LivingEntity.travel: 0.13 on the ground and 0.026 in the air times 0.98, kept 0.546 and 0.91 of it; a sprint-jump adds 0.2). */
    static int run(double blocks, boolean jumping) {
        double x = 0, v = 0, y = 0, vy = 0; int t = 0;
        while (x < blocks) { t++; boolean ground = y <= 0; if (ground && jumping) { vy = 0.42; v += 0.2; } x += v += (ground ? 0.13 : 0.026) * 0.98; y = Math.max(0, y + vy); v *= ground ? 0.546 : 0.91; vy = y > 0 ? (vy - 0.08) * 0.98 : 0; }
        return t;
    }
    /** Sprint-swimming (0.02 times 0.98 a tick, 0.9 of it kept). */
    static int swim(double blocks) { double x = 0, v = 0; int t = 0; while (x < blocks) { t++; x += v += 0.02 * 0.98; v *= 0.9; } return t; }
    /** Up a tower of his own: a jump, a block under him, on it, the next jump. */
    static int pillar(int blocks) { double y = 0, vy = 0.42; int t = 0; while (vy > 0 || y > 1) { t++; y += vy; vy = (vy - 0.08) * 0.98; } return t * blocks; }
    /** That many of a block with the best he has in hand, 6 ticks between two of them (destroyDelay). */
    static int dig(ServerLevel level, Block k, int many) { double hard = k.defaultBlockState().getDestroySpeed(level, o); return many * ((int) Math.ceil(hard * 30 / new ItemStack(Items.IRON_PICKAXE).getDestroySpeed(k.defaultBlockState())) + 6); }
}
