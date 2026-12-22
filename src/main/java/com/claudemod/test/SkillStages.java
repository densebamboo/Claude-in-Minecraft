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
}
