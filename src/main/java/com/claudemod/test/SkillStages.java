package com.claudemod.test;

import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.CaveMap;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.life.Watchdog;
import com.claudemod.entity.nav.Route;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Job;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import static com.claudemod.test.ClaudeBodyTest.check;

/** Stages 3080-3089: a skill he calls goes on till it's done or told why not (the dragon run of 12-22, audit-1222b skills). A scripted head makes the calls (MindStages). */
final class SkillStages {
    private SkillStages() {}
    private static int at0, shown;

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        return switch (stage[0]) {
            case 3080 -> emptyCave(stage, t, c, h, level, mock);
            case 3081 -> goesRound(stage, t, c, h, level, mock);
            case 3082 -> nextHerd(stage, t, c, h, level, mock);
            case 3084 -> hisCave(stage, t, c, h, level, mock);
            case 3085 -> lavaMet(stage, t, c, h, level, mock);
            case 3086 -> upTop(stage, t, c, h, level, mock);
            case 3083 -> shutWay(stage, t, c, h, level, mock);
            case 3087 -> dragonIn(stage, t, c, h, level, mock);
            case 3088, 3089 -> pearlsByDay(stage, t, c, h, level, mock);
            default -> false;
        };
    }

    /** Down in solid rock, nothing of the last stage about, his mine and his cave map forgotten. The person he's with is up on top, in earshot. */
    private static void rock(int[] t, BlockPos o, int r, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2 + r / 16, o);
        if (t[0] == 1) { ClaudeBodyTest.lnReset(c); c.mind = null; c.jobs.clear(); MindStages.api = null; at0 = -1; c.blueprint = null; ClaudeLife.seenOre(c).clear(); CaveMap.reset(c); }
        for (var m : level.getEntitiesOfClass(Mob.class, new AABB(o).inflate(r + 24))) m.discard();
        if (t[0] == 8) { ClaudeBodyTest.hStart(c, h, level, mock, o); fill(level, o.offset(-r, -r / 2, -r), o.offset(r, r / 2, r), Blocks.STONE); }
        if (t[0] == 10) { level.getEntitiesOfClass(ItemEntity.class, new AABB(o).inflate(r)).forEach(ItemEntity::discard); c.prefs.put("mine_model", "blueprint"); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); Watchdog.teleported(c); Route.forgetTrail(c); c.attempts.clear(); }
    }
    private static void fill(ServerLevel level, BlockPos a, BlockPos b, Block what) { for (BlockPos q : BlockPos.betweenClosed(a, b)) level.setBlock(q, what.defaultBlockState(), 2 | 16); }
    private static void pack(ClaudeEntity c, ItemStack... what) { c.getInventory().clearContent(); for (ItemStack s : what) c.getInventory().add(s); }
    private static ItemStack of(Item i, int n) { return new ItemStack(i, n); }
    private static void done(int[] stage, int[] t, ClaudeEntity c, ServerLevel level, BlockPos o, String what) { MindStages.rules(); c.blueprint = null; c.stairStart = null; c.mineFace = null; c.mineCells.clear(); c.mineSpine.clear(); CaveMap.reset(c); ClaudeLife.seenOre(c).clear(); MindStages.done(stage, t, c, level, o, what); }

    /**
     * Stage 3080 (04:14:19-04:14:28): gear_up wants 33 iron and tries the cave it knows first, the mine and the crafts behind it. Eight seconds in the cave has no more ground, that read as a failure, and it took the mine and every craft with it:
     * gear_up over after 370 s, no iron. A cave with nothing in it, a room and a bend: he looks, and digs for it.
     */
    private static boolean emptyCave(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(56400, 20, 52000); rock(t, o, 28, c, h, level, mock);
        if (t[0] == 9) { fill(level, o.offset(-2, 0, -2), o.offset(2, 2, 2), Blocks.AIR); fill(level, o.offset(3, 0, -1), o.offset(12, 2, 1), Blocks.AIR); fill(level, o.offset(10, 0, 2), o.offset(12, 2, 9), Blocks.AIR); }
        if (t[0] == 10) pack(c, of(Items.STONE_PICKAXE, 1), of(Items.STONE_PICKAXE, 1), of(Items.STONE_SWORD, 1), of(Items.COOKED_BEEF, 24), of(Items.TORCH, 64), of(Items.COAL, 32), of(Items.OAK_LOG, 40), of(Items.COBBLESTONE, 32), of(Items.CRAFTING_TABLE, 1), of(Items.FURNACE, 1));
        if (t[0] == 20) MindStages.lead(said -> said.contains("says") ? MindStages.call("a1", "skill", "\"name\":\"gear_up\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "get yourself geared up", false);
        if (t[0] < 41) return true; Job j = Job.last(c); String l = String.valueOf(c.lastSkillLine), all = MindStages.api.all();
        if (j != null && at0 < 0 && j.said.stream().anyMatch(x -> x.contains("explored the cave"))) at0 = t[0];
        check(!all.contains("{a1}") || all.contains("{a1 running}") && !all.contains("over after"), "gear_up over with the cave: " + all);
        if (at0 > 0 && l.startsWith("strip_mine iron_ore") || at0 > 0 && l.startsWith("strip_mine ->")) { check(!l.contains("failed"), "the mine after the empty cave: " + l); check(Job.on(c) == j && c.skillQueue.stream().anyMatch(s -> s.skill().equals("craft")), "the crafts gone: " + c.skillQueue);
            done(stage, t, c, level, o, "an empty cave, then his mine " + (t[0] - at0) / 20.0 + " s on, the crafts still to come: " + l); return true; }
        check(t[0] < 40 + 20 * 60 && (at0 < 0 || t[0] < at0 + 20 * 15), "no mine; the cave " + (at0 < 0 ? "not done with" : "done with " + (t[0] - at0) / 20 + " s ago") + "; last: " + l + "; queue " + c.skillQueue + "; told: " + all); return true;
    }

    /**
     * Stage 3081 (10:13-10:20): `obtain iron_leggings 1` three times over, for 237, 37 and 122 s, and no leggings: each time one craft short of iron ended the whole of it, with iron on him and more in the walls. The mining step was over with the one ore in his sight, the smelt and the craft behind it ran on that. One iron ore at a time shows by his table and furnace: one call, seven of them, cooked in one go, and he wears them.
     */
    private static boolean goesRound(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(56600, 20, 52000), oven = o.offset(-1, 0, 2), table = o.offset(1, 0, 2); rock(t, o, 28, c, h, level, mock); if (t[0] == 1) shown = 0;
        if (t[0] == 9) { fill(level, o.offset(-2, 0, -2), o.offset(2, 2, 2), Blocks.AIR); fill(level, o.offset(3, 0, -1), o.offset(8, 2, 1), Blocks.AIR); level.setBlock(oven, Blocks.FURNACE.defaultBlockState(), 3); level.setBlock(table, Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
            level.setBlock(o.offset(0, 0, -2), Blocks.TORCH.defaultBlockState(), 3); level.setBlock(o.offset(8, 0, -1), Blocks.TORCH.defaultBlockState(), 3); }
        BlockPos[] spots = {o.offset(6, 1, 2), o.offset(6, 1, -2), o.offset(9, 1, 0), o.offset(5, 0, 2), o.offset(5, 0, -2), o.offset(9, 0, 1), o.offset(7, 1, 2), o.offset(7, 1, -2)};
        if (t[0] >= 10 && shown < spots.length && (shown == 0 || level.getBlockState(spots[shown - 1]).isAir())) level.setBlock(spots[shown++], Blocks.IRON_ORE.defaultBlockState(), 2);
        if (t[0] == 10) { pack(c, of(Items.STONE_PICKAXE, 1), of(Items.STONE_PICKAXE, 1), of(Items.STONE_SWORD, 1), of(Items.COOKED_BEEF, 24), of(Items.TORCH, 32), of(Items.COAL, 32), of(Items.OAK_LOG, 32), of(Items.COBBLESTONE, 32)); Perception.sawCell(c, level, oven); Perception.sawCell(c, level, table); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("says") ? MindStages.call("a1", "skill", "\"name\":\"obtain\",\"target\":\"iron_leggings\",\"count\":1") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "make yourself some iron leggings", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); int s = (t[0] - 40) / 20; boolean legs = c.getItemBySlot(EquipmentSlot.LEGS).is(Items.IRON_LEGGINGS) || c.getInventory().countItem(Items.IRON_LEGGINGS) > 0;
        String now = c.getInventory().countItem(Items.RAW_IRON) + " raw iron and " + c.getInventory().countItem(Items.IRON_INGOT) + " ingots on him, after " + s + " s; last: " + c.lastSkillLine;
        check(legs || !all.contains("over after"), "over without them: " + now + "; told: " + all);
        if (legs && ClaudeLife.handsFree(c)) { if (at0 < 0) at0 = t[0]; if (t[0] < at0 + 40) return true; check(all.contains(" Done."), "they're on him, and he heard: " + all); done(stage, t, c, level, o, "one call, seven iron one at a time, the leggings on him in " + (at0 - 40) / 20 + " s"); return true; }
        check(s < 150, "none in 150 s: " + now + "; " + c.currentTask + " " + c.skillQueue + "; told: " + all); return true;
    }

    /**
     * Stage 3082 (11:22:15-11:25:56): `obtain cooked_porkchop 10` was over with the three of the one herd it found in the furnace, "Not done: 0 of 10", and four calls more got two. One pig by him, and with that one dead three more come by: one call, and what he asked for is on him.
     */
    private static boolean nextHerd(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 54450, c, h, level, mock), oven = o.offset(3, 0, 0); if (t[0] == 1) { shown = 0; at0 = -1; }
        if (t[0] == 10) { level.setBlock(oven, Blocks.FURNACE.defaultBlockState(), 3); Perception.sawCell(c, level, oven); pack(c, of(Items.IRON_SWORD, 1), of(Items.COAL, 8)); }
        if (t[0] == 12 || shown == 1 && MindStages.foes.stream().noneMatch(net.minecraft.world.entity.Entity::isAlive)) for (int i = 0; i < (shown == 0 ? 1 : 3); i++) { var pig = net.minecraft.world.entity.EntityType.PIG.create(level); BlockPos p = o.offset(-6 + 2 * i, 0, shown == 0 ? 0 : 6); pig.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0); pig.setPersistenceRequired(); MindStages.foes.add(pig); level.addFreshEntity(pig); if (shown == 0 || i == 2) { shown++; break; } }
        if (t[0] == 20) MindStages.lead(said -> said.contains("says") ? MindStages.call("a1", "skill", "\"name\":\"obtain\",\"target\":\"cooked_porkchop\",\"count\":4,\"for\":\"me\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "get yourself some food for the trip", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); int s = (t[0] - 40) / 20, got = c.getInventory().countItem(Items.COOKED_PORKCHOP);
        String now = got + " of 4 on him, " + MindStages.foes.stream().filter(net.minecraft.world.entity.Entity::isAlive).count() + " pigs about, after " + s + " s; last: " + c.lastSkillLine;
        check(got >= 4 || !all.contains("over after"), "over short of it: " + now + "; told: " + all);
        if (got >= 4 && ClaudeLife.handsFree(c)) { if (at0 < 0) at0 = t[0]; if (t[0] < at0 + 40) return true; check(all.contains(" Done."), "it's on him, and he heard: " + all); at0 = -1; MindStages.rules(); MindStages.done(stage, t, c, level, o, "one call, two herds, " + got + " cooked in " + s + " s"); return true; }
        check(s < 180, "not done in 180 s: " + now + "; " + c.currentTask + " " + c.skillQueue + "; told: " + all); return true;
    }

    /**
     * Stage 3084 (04:41:56, 06:17:07): he called explore_cave, for iron, gravel and lava. By his body's sums the mine was quicker, so it walked him out, 96 blocks, and he read "failed: out of the cave" at the end of it. Hurt, in a dark cave with its iron round a bend: his call, so on he goes, and he's told the sum once.
     */
    private static boolean hisCave(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(56800, 20, 52000); rock(t, o, 28, c, h, level, mock);
        if (t[0] == 9) { fill(level, o.offset(-2, 0, -2), o.offset(2, 2, 2), Blocks.AIR); fill(level, o.offset(3, 0, -1), o.offset(20, 2, 1), Blocks.AIR); fill(level, o.offset(18, 0, 2), o.offset(20, 2, 12), Blocks.AIR);
            for (BlockPos q : new BlockPos[] {o.offset(19, 0, 13), o.offset(19, 1, 13), o.offset(20, 0, 13)}) level.setBlock(q, Blocks.IRON_ORE.defaultBlockState(), 2 | 16); }
        if (t[0] == 10) { pack(c, of(Items.STONE_PICKAXE, 1), of(Items.STONE_PICKAXE, 1), of(Items.STONE_SWORD, 1), of(Items.TORCH, 32), of(Items.COBBLESTONE, 32)); c.setHealth(6); c.getFoodData().setFoodLevel(16); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("says") ? MindStages.call("a1", "skill", "\"name\":\"explore_cave\",\"target\":\"iron_ore\",\"count\":3") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "have a look round that cave for iron", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); int s = (t[0] - 40) / 20, iron = c.getInventory().countItem(Items.RAW_IRON); String now = iron + " raw iron, at " + c.blockPosition().subtract(o).toShortString() + " after " + s + " s; last: " + c.lastSkillLine;
        check(iron >= 3 || !all.contains("over after"), "out of the cave he called for: " + now + "; told: " + all);
        if (iron >= 3) { int told = all.split("By your body's sums", -1).length - 1; check(told == 1, "the sum told " + told + " time(s): " + all); done(stage, t, c, level, o, "his call, his cave: " + now + "; told the sum once"); return true; }
        check(s < 90, "no iron in 90 s: " + now + "; " + c.currentTask + " " + c.skillQueue + "; told: " + all); return true;
    }

    private static com.claudemod.entity.life.MineBlueprint mine;
    /** His mine: a tunnel to the east of its first segment's foot, as long as `to`, all of it dug. */
    private static void dug(ServerLevel level, com.claudemod.entity.life.MineBlueprint b, BlockPos foot, int to) {
        b.segments.add(new com.claudemod.entity.life.MineBlueprint.Segment(com.claudemod.entity.life.MineBlueprint.Kind.FLAT, foot, net.minecraft.core.Direction.EAST, to - foot.getX(), null)); b.invalidate();
        for (var r : b.rows()) for (BlockPos f : r.feet()) for (int y = 0; y < r.height(); y++) level.setBlock(f.above(y), Blocks.AIR.defaultBlockState(), 2);
    }
    private static void noPortal(ClaudeEntity c) { ClaudeLife.lavaSeen(c).clear(); ClaudeLife.obsTestReset(c); ClaudeLife.hisPortal.remove(c.getUUID()); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); c.house = null; }

    /**
     * Stage 3085 (05:05:51-05:11:40, 05:31:56-05:39:40): no lava known, so he digs at his diamond level till he meets some. A round of that was "one more diamond than he has": the lava his branch opened at 05:35:32 waited till 05:39:39 for the round to be over, 247 s, and on the first round 345 s.
     * Lava 6 in on one side of his tunnel: once it's on his list, his portal's next step is there, and not the rest of the digging.
     */
    private static boolean lavaMet(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57000, -58, 52000); if (t[0] == 1) shown = -1; rock(t, o, 44, c, h, level, mock);
        if (t[0] == 9) { fill(level, o.offset(-40, -5, -40), o.offset(40, 8, 40), Blocks.DEEPSLATE); var b = new com.claudemod.entity.life.MineBlueprint(o.west(5), net.minecraft.core.Direction.EAST, 1, 3); b.segments.get(0).n = 1; b.invalidate(); dug(level, b, b.rows().get(b.rows().size() - 1).feet()[0].east(), o.getX() + 8);
            fill(level, o.offset(-2, 0, -12), o.offset(24, 1, -7), Blocks.LAVA); mine = b; }
        if (t[0] == 10) { noPortal(c); c.prefs.put("branch_length", "32"); c.blueprint = mine; ClaudeLife.bpSync(c);
            pack(c, of(Items.DIAMOND_PICKAXE, 1), of(Items.STONE_PICKAXE, 1), of(Items.IRON_SWORD, 1), of(Items.WATER_BUCKET, 1), of(Items.FLINT_AND_STEEL, 1), of(Items.COBBLED_DEEPSLATE, 64), of(Items.TORCH, 48), of(Items.COOKED_BEEF, 24), of(Items.OAK_LOG, 32), of(Items.DIAMOND, 2)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("says") ? MindStages.call("a1", "skill", "\"name\":\"build_portal\",\"for\":\"me\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "make yourself a portal", false);
        if (t[0] < 41) return true; String l = String.valueOf(c.lastSkillLine), all = MindStages.api.all(); if (at0 < 0 && l.startsWith("strip_mine")) shown = 1; if (at0 < 0 && !ClaudeLife.lavaSeen(c).isEmpty()) at0 = t[0]; int s = at0 < 0 ? 0 : (t[0] - at0) / 20;
        check(c.getHealth() >= 15, "hurt (" + c.getHealth() + "): " + l); check(!all.contains("over after"), "over: " + l + "; told: " + all);
        if (at0 > 0 && l.startsWith("build_portal") && !l.contains("branching")) { check(shown > 0, "the lava known before any digging: " + l); c.prefs.remove("branch_length"); noPortal(c); done(stage, t, c, level, o, "lava met " + (at0 - 40) / 20 + " s into the digging, on to it " + s + " s later: " + l); return true; }
        check(s < 20, "lava on his list for " + s + " s at " + ClaudeLife.lavaSeen(c) + ", and he digs on: " + l + "; " + c.currentTask + ", " + c.tasks.size() + " more"); check(t[0] < 40 + 20 * 150, "no lava met in 150 s: " + l + "; " + c.currentTask + " at " + c.blockPosition().subtract(o).toShortString()); return true;
    }

    /** Stage 3086 (05:42:38, 05:44:05): ten obsidian on him at the bottom of his mine, and build_portal said it'd clear and level a spot first, and did nothing. Twelve steps up is open ground: up his stairs, and the portal lit. */
    private static boolean upTop(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 54250, c, h, level, mock); int up = 12; if (t[0] == 1) { at0 = -1; c.prefs.put("mine_model", "blueprint"); }
        if (t[0] == 9) { fill(level, o.offset(-44, -4, -24), o.offset(24, up - 2, 24), Blocks.DEEPSLATE); fill(level, o.offset(-44, up - 1, -24), o.offset(24, up - 1, 24), Blocks.GRASS_BLOCK); fill(level, o.offset(-44, up, -24), o.offset(24, up + 8, 24), Blocks.AIR);
            var b = new com.claudemod.entity.life.MineBlueprint(o.offset(-4 - up, up, 0), net.minecraft.core.Direction.EAST, 1, 3); b.segments.get(0).n = up + 1; b.invalidate(); BlockPos foot = b.rows().get(b.rows().size() - 1).feet()[0].east(); check(foot.getY() == o.getY(), "the stairs end at " + foot + ", he's at " + o); dug(level, b, foot, o.getX() + 3); mine = b; }
        if (t[0] == 10) { noPortal(c); c.blueprint = mine; ClaudeLife.bpSync(c); pack(c, of(Items.DIAMOND_PICKAXE, 1), of(Items.OBSIDIAN, 10), of(Items.FLINT_AND_STEEL, 1), of(Items.COBBLED_DEEPSLATE, 64), of(Items.TORCH, 16), of(Items.BREAD, 8)); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 90f, 0f); Watchdog.teleported(c); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("says") ? MindStages.call("a1", "skill", "\"name\":\"build_portal\",\"for\":\"me\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "make yourself a portal", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(), l = String.valueOf(c.lastSkillLine); int s = (t[0] - 40) / 20; boolean lit = l.contains("portal's lit");
        check(lit || !all.contains("over after"), "over with no portal, at " + c.blockPosition().subtract(o).toShortString() + ": " + l + "; told: " + all);
        if (lit) { c.blueprint = null; c.prefs.put("mine_model", "legacy"); fill(level, o.offset(-44, -4, -24), o.offset(24, up + 8, 24), Blocks.AIR); noPortal(c); MindStages.rules(); MindStages.done(stage, t, c, level, o, "up his stairs with the ten and the portal lit in " + s + " s"); return true; }
        check(s < 120, "not lit in 120 s, at " + c.blockPosition().subtract(o).toShortString() + ": " + l + "; " + c.currentTask + " " + c.skillQueue); return true;
    }

    /**
     * Stage 3083 (G62, 11:39:05-11:39:12): `explore warped_forest` along a road someone built, its end past a fortress wall. The straight way was dug up to the bricks and stopped there, as it should; nothing that picks the way heard of it, and it was picked again, 41 times in 4 s from the same spot,
     * with a walk round of a few seconds more on the list. A wall 72 wide between him and the road: he goes round it.
     */
    private static boolean shutWay(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(14600, 70, 11200), end = o.offset(0, 0, 12); String nether = com.claudemod.entity.life.PortalMap.NETHER; var roads = com.claudemod.entity.life.PortalMap.net(c).segments;
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.Highway.reset(c); roads.clear(); com.claudemod.entity.life.FortressScout.reset(c); }
        ClaudeBodyTest.nsTick(nl, c, o, t); if (t[0] % 10 == 0 || t[0] < 10) for (int k = -48; k <= 48; k += 16) for (int m = -16; m <= 32; m += 16) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(k, 0, m)), 2, o.offset(k, 0, m));
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 12) {
            fill(nl, o.offset(-46, -4, -8), o.offset(46, 8, 28), Blocks.NETHERRACK); fill(nl, o.offset(-42, 0, -4), o.offset(42, 4, 24), Blocks.AIR); fill(nl, o.offset(-36, 0, 4), o.offset(36, 4, 4), Blocks.NETHER_BRICKS);
            com.claudemod.entity.life.PortalMap.addSegment(c, nether, end.below(), end.offset(0, -1, 12), net.minecraft.core.Direction.Axis.Z, 1);
            pack(c, of(Items.STONE_PICKAXE, 1), of(Items.COBBLESTONE, 64), of(Items.IRON_SWORD, 1), of(Items.BREAD, 16)); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.prefs.put("stay_close", "no"); c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); Watchdog.teleported(c);
        }
        if (t[0] == 20) c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("explore", "warped_forest", 1));
        if (t[0] < 21) return true; int s = (t[0] - 20) / 20; boolean there = c.blockPosition().distSqr(end) <= 9; if (!there && s < 45) return true;
        BlockPos at = c.blockPosition(); String l = String.valueOf(c.lastSkillLine), way = com.claudemod.entity.life.FortressScout.lastTravel;
        boolean wall = true; for (BlockPos q : BlockPos.betweenClosed(o.offset(-36, 0, 4), o.offset(36, 4, 4))) if (!nl.getBlockState(q).is(Blocks.NETHER_BRICKS)) wall = false;
        c.tasks.clear(); c.skillQueue.clear(); roads.clear(); c.prefs.remove("stay_close"); fill(nl, o.offset(-46, -4, -8), o.offset(46, 8, 28), Blocks.AIR); ClaudeBodyTest.nsHome(c, h, level);
        check(there, "still at " + at.subtract(o).toShortString() + " after " + s + " s, the road at " + end.subtract(o).toShortString() + "; the way: " + way + "; last: " + l); check(wall, "a hole in the bricks");
        ClaudeBodyTest.pass(stage, t, "round the wall to the road in " + s + " s; the way: " + way); return true;
    }

    /** Stage 3087 (skills audit 5, read in the code): at the lit End portal in the way he'd go in, with 7 meals for 8, fight_dragon said "failed: short for the dragon". His mind is told what's short, and in he goes. */
    private static boolean dragonIn(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 54650, c, h, level, mock), gate = o.offset(5, 0, -1); if (t[0] == 1) at0 = -1;
        if (t[0] == 9) fill(level, gate, gate.offset(2, 0, 2), Blocks.END_PORTAL);
        if (t[0] == 10) { com.claudemod.entity.life.DragonFight.reset(c); com.claudemod.entity.life.PortalMap.noteEnd(c, gate, null); pack(c, of(Items.DIAMOND_SWORD, 1), of(Items.STONE_PICKAXE, 1), of(Items.BOW, 1), of(Items.ARROW, 40), of(Items.COBBLESTONE, 64), of(Items.COBBLESTONE, 64), of(Items.COBBLESTONE, 64), of(Items.COOKED_BEEF, 7)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("says") ? MindStages.call("a1", "skill", "\"name\":\"fight_dragon\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "go get that dragon", false);
        if (t[0] < 41) return true; String l = String.valueOf(c.lastSkillLine), all = MindStages.api.all(); if (at0 < 0 && l.contains("into the End")) at0 = t[0];
        if (at0 > 0) { c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; } // (this far, not into the End itself)
        check(!l.startsWith("fight_dragon -> failed") && !l.contains("failed: short"), "turned away at the portal: " + l);
        if (at0 > 0 && all.contains("7 meals, 8 wanted")) { fill(level, gate, gate.offset(2, 0, 2), Blocks.AIR); com.claudemod.entity.life.DragonFight.reset(c); com.claudemod.entity.life.PortalMap.load(c, new net.minecraft.nbt.CompoundTag()); MindStages.rules(); MindStages.done(stage, t, c, level, o, "told he's a meal short, and in: " + l); return true; }
        check(t[0] < 40 + 20 * 15, (at0 > 0 ? "in, and not told what's short" : "not on his way in after 15 s") + ": " + l + "; told: " + all); return true;
    }

    /**
     * Stages 3088, 3089 (11:26:13): `ender_pearls 13` by day. With his lit portal known the body went for a kit first, 54 logs, 32 charcoal, 3 iron and 4 diamonds, 283 s and no pearl, till he stopped it (3088: it stands 6 off, and he goes to it with what's on him, told what that is short of).
     * With no portal the skill said "failed: it's day" (3089: he's told so, and he looks).
     */
    private static boolean pearlsByDay(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 54850, c, h, level, mock), gate = o.offset(5, 0, 3); boolean known = stage[0] == 3088;
        if (t[0] == 9) level.setDayTime(3000);
        if (t[0] == 10) { noPortal(c); if (known) { JobStages.portal(c, level, o, true); ClaudeLife.hisPortal.put(c.getUUID(), gate); } pack(c, of(Items.IRON_SWORD, 1), of(Items.IRON_PICKAXE, 1), of(Items.OAK_LOG, 8), of(Items.COBBLESTONE, 32), of(Items.COOKED_BEEF, 3)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("says") ? MindStages.call("a1", "skill", "\"name\":\"ender_pearls\",\"count\":13,\"for\":\"me\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "we need pearls, 13 of them", false);
        if (t[0] < 41) return true; String l = String.valueOf(c.lastSkillLine), all = MindStages.api.all(); Job j = Job.last(c); String said = j == null ? "" : String.join(" / ", j.said); int s = (t[0] - 40) / 20;
        check(!said.contains("the kit first") && !l.contains("the kit first") && !l.contains("gearing up"), "a kit nobody asked for: " + l + "; " + said); check(!l.contains("failed: it's day") && !said.contains("failed: it's day"), "no, for the clock: " + l);
        boolean told = all.contains(known ? "You set out for the Nether" : "It's day up here"), goes = known ? c.blockPosition().closerThan(gate, 3) || c.level() != level : Job.on(c) != null && s >= 5;
        if (told && goes) { if (known) JobStages.portal(c, level, o, false); noPortal(c); level.setDayTime(6000); MindStages.rules(); MindStages.done(stage, t, c, level, o, (known ? "to his portal with what's on him, told what it's short of, in " : "told it's day, and he looks, ") + s + " s: " + l); return true; }
        check(s < 20, (told ? "told" : "not told") + ", " + (goes ? "on it" : "not on it") + " after 20 s: " + l + "; " + c.currentTask + " " + c.skillQueue + "; told: " + all); return true;
    }
}
