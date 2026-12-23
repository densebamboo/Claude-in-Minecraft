package com.claudemod.test;

import com.claudemod.ClaudeMod;
import com.claudemod.body.Body;
import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Watchdog;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Mind;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/**
 * Stage 3131, never in the gate: two things at once. Each long job of his crossed with each thing that can break into it, one launch, the new body, at the game's real speed. -Dclaude.cross=go,dig:stop,creeper for some of them.
 * All of it 14 up on a deck, three blocks to its edge, with a sword and a shield and no armor; his mind says the call and nothing more. Asked of each only: what did it cost him; did he do it, or hear why not, with never 2 s of standing there;
 * is he still up there on his feet. A pair never ends the run: the table is the result. Mobs go by luck: read a pair over three runs before believing it.
 */
final class Cross {
    private Cross() {}
    private static final List<String> JOBS = List.of("go", "bridge", "dig", "place", "eat", "craft"), BY = List.of("alone", "melee", "shooter", "creeper", "stop", "order", "edge", "water", "person");
    /** No sense in them: a bridge is an edge; and nobody eats or crafts under water, or is moved by it on an edge. */
    private static final Set<String> SKIP = Set.of("bridge edge", "bridge water", "eat edge", "eat water", "craft edge", "craft water");
    private static final List<Mob> foes = new ArrayList<>();
    private static List<String> pairs; private static Map<String, String> table;
    private static int at, t0, asked, broke, over, still, stood; private static float health, lost; private static boolean fell, got, early; private static Set<BlockPos> way;
    private static BlockPos o, start, back; private static String calls; private static BooleanSupplier did, ripe;

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = true; String[] want = System.getProperty("claude.cross", ":").split(":", -1); pairs = new ArrayList<>(); table = new LinkedHashMap<>(); at = 0; t0 = 1;
            for (String j : want[0].isEmpty() ? JOBS : List.of(want[0].split(","))) for (String b : want[1].isEmpty() ? BY : List.of(want[1].split(","))) if (!SKIP.contains(j + " " + b)) pairs.add(j + " " + b); }
        int in = t[0] - t0; String job = pairs.get(at).split(" ")[0], by = pairs.get(at).split(" ")[1]; boolean mobs = Set.of("melee", "shooter", "creeper", "person").contains(by), walks = job.equals("go") || job.equals("bridge");
        if (in == 0) { o = new BlockPos(66000 + 100 * at, 160, 64000); Course.guard(true); } // (on till the last pair is run: whoever fell in one lands after it, and a death makes a new him)
        if (in % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (in < 10) return true;
        for (var m : level.getEntitiesOfClass(Mob.class, new AABB(o).inflate(48))) if (!foes.contains(m)) m.discard();
        if (in == 10) {
            foes.clear(); ClaudeBodyTest.scenarioReset(c); c.removeAllEffects(); ClaudeBodyTest.basePlatform(level, o, 24); ClaudeBodyTest.hStart(c, h, level, mock, o); if (c.mind != null) c.mind.close(); c.mind = null; c.jobs.clear();
            for (var s : EquipmentSlot.values()) c.setItemSlot(s, ItemStack.EMPTY); Course.give(c, Items.IRON_SWORD, 1); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); Course.give(c, Items.IRON_PICKAXE, 1); Course.give(c, Items.COBBLESTONE, 64); Course.give(c, Items.COOKED_BEEF, 8);
            job(job, by, c, level); if (mobs) foes(by, c, level, job.equals("go") ? 10 : job.equals("bridge") ? 14 : -5); Watchdog.teleported(c); boolean[] sent = new boolean[2]; String then = MindStages.call("s", "stop", "") + (by.equals("order") ? "," + MindStages.call("b", "go", "\"to\":\"" + MindStages.xyz(back) + "\",\"within\":1") : "");
            MindStages.lead(said -> { for (int k = 0; k < 2; k++) if (!sent[k] && said.contains(k == 0 ? "\"begin\"" : "\"enough\"")) { sent[k] = true; return k == 0 ? calls : then; } return ""; });
        }
        if (in < 30) { c.teleportTo(level, start.getX() + 0.5, start.getY(), start.getZ() + 0.5, -90f, 0f); c.setDeltaMovement(0, 0, 0); c.setHealth(20); return true; }
        Course.pace(in == 30);
        if (in == 30) { asked = broke = over = -1; still = stood = 0; lost = 0; health = 20; fell = got = early = false; way = new HashSet<>(); Course.guard(true); MindStages.mortal(mock[0], c); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 60, o.getZ() + 0.5, 0f, 0f); ChatListener.respond(mock[0], "hello", false); if (!walks) foes.forEach(m -> m.setNoAi(false)); return true; }
        // a walk begins and runs into them; a job on the spot begins with them on him
        boolean on = !mobs || walks || by.equals("shooter") || foes.stream().anyMatch(m -> m.distanceTo(c) < 3);
        if (asked < 0 && (in >= 40 && on || in > 160)) { asked = in; if (job.equals("eat")) { c.getFoodData().setFoodLevel(10); c.getFoodData().setSaturation(0); } ChatListener.respond(mock[0], "begin", false); if (job.equals("go")) foes.forEach(m -> m.setNoAi(false)); }
        if (asked >= 0 && broke < 0 && ripe.getAsBoolean()) { broke = in; early = c.jobs.stream().allMatch(j -> j.ended >= 0); if (by.equals("stop") || by.equals("order")) ChatListener.respond(mock[0], "enough", false); if (job.equals("bridge")) foes.forEach(m -> m.setNoAi(false)); }
        for (Mob m : foes) if (m.isAlive() && !m.isNoAi()) { if (m.getTarget() != c) m.setTarget(c); if (m.getBrain().hasMemoryValue(MemoryModuleType.ANGRY_AT) || m.getType() == EntityType.HOGLIN) m.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, c); }
        if (by.equals("person")) { var m = foes.stream().filter(Mob::isAlive).min(java.util.Comparator.comparing(c::distanceTo)); mock[0].teleportTo(level, m.map(Mob::getX).orElse(c.getX() + 2), m.map(Mob::getY).orElse(c.getY()), m.map(Mob::getZ).orElse(c.getZ()) + 0.9, 180f, 0f); mock[0].setHealth(20); mock[0].invulnerableTime = 0; } // (right beside the one he hits)
        lost += Math.max(0, health - c.getHealth()); health = c.getHealth(); if (health < 7 && !Course.died) { if (lost >= 20) Course.died = true; c.setHealth(20); health = 20; } // (as on the course: 20 lost is a death)
        if (c.getY() < o.getY() + 12.5) fell = true;
        boolean ended = !c.jobs.isEmpty() && c.jobs.stream().allMatch(j -> j.ended >= 0) && c.mind != null && c.mind.quiet(), stop = by.equals("stop"), breaks = stop || by.equals("order");
        var k = Body.of(c).keys; boolean busy = way.add(c.blockPosition()) || k != null && (k.work != null || k.hit != null || k.use == InteractionHand.MAIN_HAND) || c.containerMenu != c.inventoryMenu || c.isInWater() && !c.isUnderWater() && c.getAirSupply() < c.getMaxAirSupply(); // (getting his breath is no standing there)
        still = busy || asked < 0 || ended || c.jobs.isEmpty() ? 0 : still + 1; stood = Math.max(stood, still); // (behind his shield on one spot is standing there)
        if (over < 0) got |= by.equals("order") ? near(c, back) : did.getAsBoolean(); // (once is enough: with nothing to do he floats up, or a blow throws him back)
        if (over < 0 && ended && (!breaks || broke >= 0 && in > broke + 3)) over = in;
        int cap = job.equals("dig") && by.equals("water") ? 100 : 25; if (!Course.died && !fell && (asked < 0 || (over < 0 ? in - asked < cap * 20 : in - over < 40 || !c.onGround() && !c.isInWater() && in - over < 100))) return true; // (2 s on, and down: a slide, a last blow)

        boolean done = stop ? over >= 0 && over - broke <= 40 : got, blast = job.equals("dig") && by.equals("creeper"), says = !c.jobs.isEmpty() && (breaks ? !Course.no(c.jobs.peekLast().result) || stop : c.jobs.stream().noneMatch(j -> Course.no(j.result)));
        List<String> bad = new ArrayList<>(); if (MindStages.struck > 0) bad.add("HE HIT THE PERSON for " + Math.round(MindStages.struck)); if (Course.died) bad.add("DEAD"); else if (lost > 8) bad.add("HURT"); if (fell) bad.add("FELL"); else if (!Course.died && !c.onGround() && !c.isInWater()) bad.add("NOT ON HIS FEET");
        if (!Course.died && !fell) { if (over < 0) bad.add("NO WORD after " + cap + " s"); else if (done != says && !(done && blast)) bad.add("TOLD WRONG"); else if (!done) bad.add("not done, told"); } // (what a blast took: "nothing to break there" is the truth)
        if (stood > 40) bad.add(String.format(Locale.ROOT, "STOOD %.1f s", stood / 20.0)); if (breaks && (broke < 0 || early)) bad.add("(over before it broke in)");
        double s = ((over < 0 ? in : over) - Math.max(asked, 0)) / 20.0; String cell = (bad.isEmpty() ? "ok" : String.join(", ", bad)) + String.format(Locale.ROOT, " %.1f s", s) + (lost >= 1 ? " -" + Math.round(lost) : ""); table.put(job + " " + by, cell);
        ClaudeMod.LOGGER.info("[cross] {}: {} // at {} from the middle, blocks {} // he was told: {}", job + " x " + by, cell, c.blockPosition().subtract(o).toShortString(), c.getInventory().countItem(Items.COBBLESTONE), c.jobs.isEmpty() ? "no job" : c.jobs.stream().map(j -> j.what + ": " + (j.ended < 0 ? "still at it" : j.result.length() > 300 ? j.result.substring(0, 300) : j.result)).distinct().limit(6).toList());
        ClaudeLife.interrupt(c, "the next pair", false); c.commandActive = false; if (c.mind != null) c.mind.close(); c.mind = null; ClaudeBodyTest.hEnd(c, level, o); foes.forEach(Mob::discard);
        t0 = t[0] + 1; if (++at < pairs.size()) return true;
        var cols = BY.stream().filter(b -> pairs.stream().anyMatch(p -> p.endsWith(" " + b))).toList(); ClaudeMod.LOGGER.info("[cross] || | {} |", String.join(" | ", cols));
        for (String j : JOBS) if (pairs.stream().anyMatch(p -> p.startsWith(j + " "))) ClaudeMod.LOGGER.info("[cross] || **{}** | {} |", j, String.join(" | ", cols.stream().map(b -> table.getOrDefault(j + " " + b, "")).toList()));
        Course.guard(false); Body.test = false; Mind.testHead = null; ClaudeBodyTest.pass(stage, t, "every pair is run"); return true;
    }
    private static boolean near(ClaudeEntity c, BlockPos to) { return Math.hypot(c.getX() - to.getX() - 0.5, c.getZ() - to.getZ() - 0.5) <= 1.5 && Math.abs(c.getY() - to.getY()) < (c.isInWater() ? 2 : 0.6); }

    /** What he's told to do, where it stands, when it's done, and when he's in the middle of it. */
    private static void job(String job, String by, ClaudeEntity c, ServerLevel level) {
        boolean edge = by.equals("edge"), water = by.equals("water"); int w = edge ? 0 : 3; start = o.offset(job.equals("go") ? -6 : -2, 14, 0); back = o.offset(-7, 14, edge ? 0 : 2);
        boolean gap = job.equals("bridge") || job.equals("place") && !water; if (job.equals("go") && edge) { Course.fill(level, o.offset(-8, 13, 0), o.offset(6, 13, 0), Blocks.STONE); Course.fill(level, o.offset(6, 13, 0), o.offset(6, 13, 4), Blocks.STONE); Course.fill(level, o.offset(6, 13, 4), o.offset(20, 13, 4), Blocks.STONE); }
        else { Course.fill(level, o.offset(-8, 13, -w), o.offset(gap ? 0 : 20, 13, w), Blocks.STONE); if (job.equals("bridge")) Course.fill(level, o.offset(11, 13, -w), o.offset(20, 13, w), Blocks.STONE); }
        if (water) { Course.fill(level, o.offset(-9, 13, -4), o.offset(21, 18, 4), Blocks.STONE); Course.fill(level, o.offset(-8, 14, -3), o.offset(20, 18, 3), Blocks.WATER); } // (five deep, he's at the bottom of it)
        List<BlockPos> spots = new ArrayList<>(); StringBuilder b = new StringBuilder(); BlockPos to = o.offset(job.equals("go") ? 18 : 14, 14, job.equals("go") && edge ? 4 : 0);
        switch (job) {
            case "go", "bridge" -> { b.append(MindStages.call("a", "go", "\"to\":\"" + MindStages.xyz(to) + "\",\"within\":1")); did = () -> near(c, to); double x = job.equals("go") ? start.getX() + 6 : o.getX() + 3.5; ripe = () -> c.getX() >= x; }
            case "dig" -> { for (int x = -4; x <= 0; x++) { spots.add(o.offset(x, 14, 1)); level.setBlock(o.offset(x, 14, 1), Blocks.DEEPSLATE.defaultBlockState(), 2 | 16); } did = () -> spots.stream().allMatch(q -> !level.getBlockState(q).is(Blocks.DEEPSLATE)); ripe = () -> spots.stream().anyMatch(q -> !level.getBlockState(q).is(Blocks.DEEPSLATE)); }
            case "place" -> { for (int x = 1; x <= 6; x++) spots.add(o.offset(x, water ? 14 : 13, 0)); did = () -> spots.stream().allMatch(q -> level.getBlockState(q).is(Blocks.COBBLESTONE)); ripe = () -> spots.stream().filter(q -> level.getBlockState(q).is(Blocks.COBBLESTONE)).count() >= 5; }
            case "eat" -> { b.append(MindStages.call("a", "use", "\"with\":\"cooked_beef\"")); did = () -> c.getInventory().countItem(Items.COOKED_BEEF) < 8; ripe = () -> c.isUsingItem() && c.getTicksUsingItem() >= 10 && c.getUsedItemHand() == InteractionHand.MAIN_HAND; }
            case "craft" -> { level.setBlock(o.offset(-2, 14, -1), Blocks.CRAFTING_TABLE.defaultBlockState(), 2); Course.give(c, Items.OAK_LOG, 32); b.append(MindStages.call("a", "craft", "\"item\":\"chest\",\"count\":4")); did = () -> c.getInventory().countItem(Items.CHEST) >= 4; ripe = () -> !c.jobs.isEmpty(); }
            default -> throw new IllegalArgumentException("no job " + job);
        }
        for (BlockPos q : spots) b.append(b.isEmpty() ? "" : ",").append(MindStages.call("p" + b.length(), job, (job.equals("place") ? "\"item\":\"cobblestone\"," : "") + "\"at\":\"" + MindStages.xyz(q) + "\"")); calls = b.toString();
    }

    /** What breaks in, `off` blocks along the deck from where he starts: a piglin and a hoglin; a skeleton on a pillar out of his reach; a creeper. person: the first two, and somebody he's with at their side. They wait till it's their turn. */
    private static void foes(String by, ClaudeEntity c, ServerLevel level, int off) {
        double x = start.getX() + 0.5 + off, y = start.getY(), z = start.getZ() + 0.5;
        switch (by) {
            case "melee", "person" -> { var p = EntityType.PIGLIN.create(level); p.setImmuneToZombification(true); p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD)); p.getBrain().setMemory(MemoryModuleType.ANGRY_AT, c.getUUID()); foe(level, p, x, y, z - 1); var g = EntityType.HOGLIN.create(level); g.setImmuneToZombification(true); foe(level, g, x, y, z + 1); }
            case "shooter" -> { BlockPos q = start.offset(4, -1, 12); level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); var s = EntityType.SKELETON.create(level); s.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); s.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.STONE_BUTTON)); s.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0); foe(level, s, q.getX() + 0.5, y, q.getZ() + 0.5); }
            default -> { Creeper k = EntityType.CREEPER.create(level); foe(level, k, x, y, z); }
        }
    }
    private static void foe(ServerLevel level, Mob m, double x, double y, double z) { m.moveTo(x, y, z, 0, 0); m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); foes.add(m); }
}
