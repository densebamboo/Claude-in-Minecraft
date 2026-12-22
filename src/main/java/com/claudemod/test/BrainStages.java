package com.claudemod.test;

import com.claudemod.ClaudeMod;
import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.llm.ClaudeApi;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;

/** Stages 2950-2979 (the brain leads, his skills are its hands: UNIVERSAL-COMPETENCE.md 0 and 0b, 12-21): their own class, ClaudeBodyTest's constant pool is full. */
final class BrainStages {
    private BrainStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        try {
            return switch (stage[0]) {
                case 2950 -> st2950(stage, t, c, h, level, mock);
                case 2957 -> st2957(stage, t);
                default -> false;
            };
        } catch (AssertionError e) { ClaudeApi.testHead = null; throw e; }
    }

    private static final java.util.List<String> turns = new java.util.ArrayList<>();
    private static com.google.gson.JsonObject plan(String goal, String why, String steps) { return com.google.gson.JsonParser.parseString("{\"goal\":\"" + goal + "\",\"why\":\"" + why + "\",\"steps\":[" + steps + "]}").getAsJsonObject(); }
    private static String step(String skill, String target) { return "{\"skill\":\"" + skill + "\",\"target\":\"" + target + "\",\"count\":1,\"where\":\"near_you\"}"; }
    private static com.google.gson.JsonArray order(String skill, String target) { return com.google.gson.JsonParser.parseString("[" + step(skill, target) + "]").getAsJsonArray(); }

    /**
     * Stage 2950 (rr-audit 18:13:24-18:14:24 12-21): told "lets go to bed" with two beds in the building beside him, the sleep
     * skill said "none I know of" four times. Haiku planned sleep again each time, as its guide told it ("fix only what the
     * failure names", by hand "ONLY when no skill above fits"); Opus, asked once, planned the bed by hand. Here: night, a white
     * bed in plain sight 10 off, and the skill refusing it off his own memory of a walk there that fell short. The head stood in
     * for answers off its turn alone: told that a skill's no is not the last word, the bed its turn lists by hand; else Haiku's
     * own 18:13:34 answer, sleep again and then shelter. He's lying in it, by his own click, within 40 s. Red on main: never.
     */
    private static int s2950T0;
    private static boolean st2950(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52950, 160, 52950), foot = o.offset(10, 0, 0), head = foot.east();
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2950T0 = -1; turns.clear(); }
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard(); // (the night's spawns are no part of it)
        if (t[0] == 10) {
            ClaudeBodyTest.basePlatform(level, o, 14); ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.Watchdog.teleported(c); level.setDayTime(14000);
            var bed = Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.EAST);
            level.setBlock(foot, bed.setValue(BedBlock.PART, BedPart.FOOT), 2 | 16); level.setBlock(head, bed.setValue(BedBlock.PART, BedPart.HEAD), 2 | 16);
        }
        if (t[0] == 20) {
            String no = ClaudeLife.testSkill(c, mock[0], "sleep", "at " + head.getX() + " " + head.getY() + " " + head.getZ(), 1);
            ClaudeBodyTest.check(no.startsWith("failed: couldn't get to the bed"), "scene: his memory of a walk that fell short wasn't made: " + no);
            ClaudeApi.testHead = turn -> {
                turns.add(turn); var bed = java.util.regex.Pattern.compile("(?<!\\d )white_bed at (-?\\d+ -?\\d+ -?\\d+)").matcher(turn);
                boolean hands = turn.contains("SAID NO") && bed.find();
                ClaudeMod.LOGGER.info("[Claude test] the head stood in for: {}", hands ? "by hand, the bed at " + bed.group(1) : "sleep again, then shelter");
                return hands ? plan("sleep in the bed right here", "the skill passed it over, i can see it", step("use_on", bed.group(1))) : plan("sleep for the night in a bed", "retry on the ones we can see", step("sleep", "") + "," + step("shelter", ""));
            };
            ClaudeLife.command(c, mock[0], order("sleep", ""), "sleep", "replace"); s2950T0 = t[0]; return true;
        }
        if (s2950T0 < 0) return true;
        String last = "last step " + (c.lastStep == null ? "none" : c.lastStep.skill() + " " + c.lastStep.target()) + " (" + c.lastSkillLine + ")";
        if (c.isSleeping()) {
            ClaudeApi.testHead = null; boolean byHand = c.lastStep != null && c.lastStep.skill().equals("use_on"); String told = turns.isEmpty() ? "" : turns.get(0); int s = (t[0] - s2950T0) / 20;
            c.stopSleepInBed(true, true); ClaudeBodyTest.hEnd(c, level, o); level.setDayTime(6000);
            ClaudeBodyTest.check(byHand, "in bed, but not by his own steps: " + last);
            ClaudeBodyTest.check(told.contains("sleep -> failed: no bed to sleep in"), "the brain wasn't given the skill's own reason: " + told);
            ClaudeBodyTest.pass(stage, t, "the sleep skill said no, the bed was in sight: his brain was told, and he clicked it and lay down " + s + " s after the ask"); return true;
        }
        ClaudeBodyTest.check(t[0] < s2950T0 + 20 * 40, "\"go to sleep\" with a bed in plain sight 10 off: not in it after 40 s, " + turns.size() + " plans, at " + c.blockPosition().toShortString() + ", " + last);
        return true;
    }

    /** Stage 2957: the strong model's think is short and uncached (18:13:34 12-21: 28.2 cents, 22 of them an hour's cache of the whole guide that nothing read). Every skill is still named, the one in trouble and his own hands in full. */
    private static boolean st2957(int[] stage, int[] t) {
        String turn = com.claudemod.llm.Persona.lifeTurn("Steve", "SIT", java.util.List.of("sleep", "explore", "find_fortress"), "", "go to bed") + com.claudemod.llm.Persona.blockedTurn("sleep: no bed to sleep in");
        String[] own = ClaudeApi.thinkParts("Steve", "create, ars_nouveau", turn); String full = com.claudemod.llm.Persona.LIFE_GUIDE;
        for (String l : full.split("\n")) { String s = l.trim(); if (!s.startsWith("- ")) continue; String head = s.split("[ :<,]", 3)[1];
            ClaudeBodyTest.check(own[1].contains("- " + head), "the short guide lost the skill " + head);
            if (java.util.Set.of("sleep", "dig_at", "bend_rule").contains(head)) ClaudeBodyTest.check(own[1].contains(s), "the short guide cut " + head + ", in trouble or his own hands: " + own[1]);
            if (head.equals("find_fortress")) ClaudeBodyTest.check(!own[1].contains(s), "a skill only listed as available came in full: " + s); }
        for (String hand : new String[] {"use_on <", "look_in <", "hold <", "find <name>", "until <"}) ClaudeBodyTest.check(full.lines().map(String::trim).filter(x -> x.startsWith(hand)).allMatch(own[1]::contains), "his own hands were cut: " + hand);
        String body = ClaudeApi.thinkBody(own[0], own[1], "SITUATION-A").toString();
        ClaudeBodyTest.check(!body.contains("cache_control") && body.contains("SITUATION-A") && own[0].contains("ars_nouveau"), "the think's request: " + body.substring(0, 300));
        ClaudeBodyTest.check(own[0].length() + own[1].length() < 24000, "the think's fixed part is " + (own[0].length() + own[1].length()) + " characters, under 24000 wanted (it was ~74000)");
        ClaudeBodyTest.pass(stage, t, "the strong model's think: " + (own[0].length() + own[1].length()) + " characters fixed, nothing cached, every skill named, the one in trouble in full"); return true;
    }
}
