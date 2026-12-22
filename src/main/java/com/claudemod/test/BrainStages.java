package com.claudemod.test;

import java.util.List;
import com.claudemod.ClaudeMod;
import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.llm.ClaudeApi;
import com.claudemod.mind.Job;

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
                case 2954 -> st2954(stage, t, c, h, level, mock);
                case 2955, 2956 -> st2955(stage, t, c, h, level, mock);
                case 2974 -> st2974(stage, t, c, h, level, mock);
                case 2975 -> st2975(stage, t, c, h, level, mock);
                case 2976 -> st2976(stage, t, c, h, level, mock);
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

    /** A thing they throw him: a real drop with their name on it, lying at p. */
    private static net.minecraft.world.entity.item.ItemEntity thrown(ServerLevel level, ServerPlayer from, net.minecraft.world.phys.Vec3 p, net.minecraft.world.item.ItemStack st) {
        var it = new net.minecraft.world.entity.item.ItemEntity(level, p.x, p.y, p.z, st); it.setDeltaMovement(0, 0, 0); it.setThrower(from); it.setNoPickUpDelay(); level.addFreshEntity(it); return it;
    }
    private static com.google.gson.JsonObject reply(String text, String change, String goal, String steps) { return com.google.gson.JsonParser.parseString("{\"text\":\"" + text + "\",\"action\":\"none\",\"new_goal\":\"" + goal + "\",\"plan_change\":\"" + change + "\",\"standing\":[],\"steps\":[" + steps + "]}").getAsJsonObject(); }

    /**
     * Stage 2954 (rr-audit 18:33-18:41 12-21, BUGS row E): junk they threw onto a ledge 7 up. "they tossed him Rotten Flesh:
     * grabbing it" each second, 74 times, his pickup leaving it each time ("the climb is worth more than it"); "lets go fuck up
     * that witch" at 18:36:19 dropped the 169 tasks and the rule put the walks back 4 s later. They died twice. Here: the same
     * three drops on a shelf, then the order to fight a zombie 14 off. From the order on, no walk of his goes to the junk, and the
     * zombie is dead within 20 s. His brain was told of the junk, once, and left it. Red on main: the walk is back within a second.
     */
    private static int s2954T0, s2954Asked; private static java.util.UUID s2954Mob;
    private static boolean st2954(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52954, 160, 53100), shelf = o.offset(5, 6, 0);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2954T0 = -1; s2954Asked = 0; turns.clear(); ClaudeBodyTest.basePlatform(level, o, 16); }
        if (t[0] <= 12) { mock[0].teleportTo(level, o.getX() - 3.5, o.getY(), o.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Whereabouts.toldQuiet(c, mock[0], mock[0].position()); } // (there from the first tick: he set off after them to the world's template, 15 million blocks away)
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) if (!m.getUUID().equals(s2954Mob)) m.discard();
        if (t[0] == 10) {
            ClaudeBodyTest.basePlatform(level, o, 16); ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.Watchdog.teleported(c);
            for (BlockPos q : BlockPos.betweenClosed(shelf.offset(0, 0, -1), shelf.offset(2, 0, 1))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
            c.prefs.put("stay_close", "yes"); // (with them, as he is by default: hanging about, no job of his own)
            c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE_SWORD));
            ClaudeApi.testHead = turn -> { turns.add(turn); if (turn.contains("they threw you")) s2954Asked++; return turn.contains("Nobody said anything") ? reply("nah you keep that", "none", "", "") : plan("", "nothing to do", step("wait", "")); };
        }
        if (t[0] == 20) { int k = 0; for (var it : new net.minecraft.world.item.Item[] {net.minecraft.world.item.Items.ROTTEN_FLESH, net.minecraft.world.item.Items.BLUE_ORCHID, net.minecraft.world.item.Items.STICK}) com.claudemod.entity.life.Perception.noteSeenTest(c, thrown(level, mock[0], new net.minecraft.world.phys.Vec3(shelf.getX() + 0.5, shelf.getY() + 3, shelf.getZ() - 0.5 + k++), new net.minecraft.world.item.ItemStack(it))); }
        if (t[0] == 20 + 20 * 8) {
            var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(o.getX() - 13.5, o.getY(), o.getZ() + 0.5, 0, 0); z.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER_HELMET)); s2954Mob = z.getUUID(); level.addFreshEntity(z);
            ClaudeLife.command(c, mock[0], com.google.gson.JsonParser.parseString("[{\"skill\":\"fight\",\"target\":\"zombie\",\"count\":1,\"where\":\"near_them\"}]").getAsJsonArray(), "zombie", "replace"); s2954T0 = t[0]; return true;
        }
        if (s2954T0 < 0) return true;
        var all = new java.util.ArrayList<com.claudemod.entity.life.Task>(c.tasks); if (c.currentTask != null) all.add(c.currentTask);
        for (var q : all) if (q instanceof com.claudemod.entity.life.Task.GoTo go && go.pos().getY() >= o.getY() + 3) {
            ClaudeApi.testHead = null; ClaudeBodyTest.check(false, "told to fight the zombie, and " + (t[0] - s2954T0) + " ticks later a walk to the junk on the shelf is on his list: " + go + "; doing " + c.currentTask); }
        var mob = level.getEntity(s2954Mob);
        if (mob == null || !mob.isAlive()) {
            int asked = s2954Asked; ClaudeApi.testHead = null; ClaudeBodyTest.hEnd(c, level, o); s2954Mob = null;
            ClaudeBodyTest.check(asked == 1, "his brain was asked " + asked + " times about what they threw, once wanted");
            ClaudeBodyTest.pass(stage, t, "junk on a ledge: his brain asked once and it stayed there; their fight done " + (t[0] - s2954T0) / 20 + " s after the word, no walk to the junk in it"); return true;
        }
        ClaudeBodyTest.check(t[0] < s2954T0 + 20 * 20, "told to fight the zombie: it's still alive after 20 s, he is at " + c.blockPosition().toShortString() + " doing " + c.currentTask);
        return true;
    }

    /**
     * Stages 2955 and 2956 (rr-audit 18:36:59 and 18:38:40 12-21, BUGS row H): they died beside him twice; he heard it both times
     * and nothing was said or done. 2955: they die 6 off in his sight with a sword and bread on them. 2956: two hard blows on them in
     * 2 s, still alive. His brain is asked within 3 s, knows what happened, and for the death where their things lie, what they
     * are and how long they last; the word and the step it answers with are his (return_drops here, never a rule's). Red on main: nothing asks it.
     */
    private static int s2955T0;
    private static boolean st2955(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean death = stage[0] == 2955; BlockPos o = new BlockPos(52954, 160, death ? 53250 : 53400), them = o.offset(6, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2955T0 = -1; turns.clear(); ClaudeBodyTest.basePlatform(level, o, 14); }
        if (t[0] <= 12) { mock[0].teleportTo(level, them.getX() + 0.5, them.getY(), them.getZ() + 0.5, 90f, 0f); com.claudemod.entity.life.Whereabouts.toldQuiet(c, mock[0], mock[0].position()); }
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
        if (t[0] == 10) {
            ClaudeBodyTest.basePlatform(level, o, 14); ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.Watchdog.teleported(c);
            c.prefs.put("stay_close", "yes"); mock[0].getInventory().clearContent(); mock[0].setHealth(20); mock[0].teleportTo(level, them.getX() + 0.5, them.getY(), them.getZ() + 0.5, 90f, 0f);
            ClaudeApi.testHead = turn -> { turns.add(turn); return turn.contains("Nobody said anything") ? reply("oh no, i got your stuff", "do_first", "", death ? step("return_drops", "") : "") : plan("", "nothing to do", step("wait", "")); };
        }
        if (t[0] == 100) { // (their first 3 s in the world take no harm)
            turns.clear(); s2955T0 = t[0]; mock[0].getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD)); mock[0].getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BREAD, 5));
            if (death) mock[0].die(level.damageSources().magic()); else { mock[0].getAbilities().invulnerable = false; mock[0].invulnerableTime = 0; mock[0].hurt(level.damageSources().magic(), 6); }
        }
        if (death && t[0] >= 100 && t[0] < 118) c.getLookControl().faceNow(net.minecraft.world.phys.Vec3.atCenterOf(o.offset(-10, 1, 0))); // (his back to them as they fall: he heard it, and turns to look)
        if (!death && t[0] >= 60 && t[0] <= 140) { c.getLookControl().faceNow(net.minecraft.world.phys.Vec3.atCenterOf(o.offset(-10, 1, 0))); if (t[0] < 100) com.claudemod.entity.life.Perception.forget(c, mock[0]); } // (his back to them, not looked at them lately: the first blow is one he only hears. Red before: it went uncounted, and he was never asked)
        if (!death && t[0] == 140) { mock[0].invulnerableTime = 0; mock[0].hurt(level.damageSources().magic(), 6); mock[0].getAbilities().invulnerable = true; s2955T0 = t[0]; ClaudeBodyTest.check(mock[0].getHealth() <= 8.5f, "scene: the blows did nothing to them, health " + mock[0].getHealth()); }
        if (s2955T0 < 0 || t[0] < s2955T0 + 5) return true;
        String told = turns.stream().filter(x -> x.contains("Nobody said anything")).findFirst().orElse(null);
        if (told == null) { if (t[0] >= s2955T0 + 60) { ClaudeApi.testHead = null; mock[0].setHealth(20); ClaudeBodyTest.check(false, "they " + (death ? "died" : "were hurt badly") + " 6 blocks from him, and 3 s on his brain hasn't been asked a thing"); } return true; }
        if (!death) {
            ClaudeApi.testHead = null; mock[0].setHealth(20); mock[0].getInventory().clearContent(); ClaudeBodyTest.hEnd(c, level, o);
            ClaudeBodyTest.check(told.contains("being hurt badly") && told.contains("2 hit(s)"), "asked, but not of the blows on them: " + told.substring(Math.max(0, told.length() - 900)));
            ClaudeBodyTest.pass(stage, t, "two hard blows on them in his sight: his brain asked within 3 s, with what it saw"); return true;
        }
        if (c.lastStep == null || !c.lastStep.skill().equals("return_drops")) { if (t[0] >= s2955T0 + 100) { ClaudeApi.testHead = null; ClaudeBodyTest.check(false, "his brain said to get their things and he isn't at it: " + c.lastSkillLine + ", queue " + c.skillQueue); } return true; }
        ClaudeApi.testHead = null; ClaudeBodyTest.hEnd(c, level, o); mock[0].setLastDeathLocation(java.util.Optional.empty());
        String line = told.lines().filter(x -> x.startsWith("THEIR THINGS")).findFirst().orElse("(no THEIR THINGS line)");
        ClaudeBodyTest.check(line.contains(them.toShortString()) && (line.contains("Iron Sword") || line.contains("5 Bread")) && line.contains("gone about 29"), "their things as his brain was told them: " + line);
        ClaudeBodyTest.pass(stage, t, "they died in his sight: his brain asked at once, told where their things lay and how long they last, and he went for them by its word"); return true;
    }

    /**
     * Stage 2974 (the 12-21 audit, finding 3): three rules read their raw words after his brain had answered them and acted on their own. "dont forget your
     * stuff" gave up every pile he'd dropped, "don't break the other chests" queued breaking every chest within 32, "loot the chest at 120 64 -30" made that
     * spot his storage. His brain answers each with words alone here: nothing of his or theirs changes. Then its own word that he leave his things: they're
     * given up. Red on main: all three set off.
     */
    private static boolean st2974(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52954, 160, 54050), chest = o.offset(5, 0, 0), pile = o.offset(-9, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); ClaudeBodyTest.basePlatform(level, o, 14); }
        if (t[0] == 10) {
            ClaudeBodyTest.basePlatform(level, o, 14); ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.Watchdog.teleported(c); c.prefs.put("stay_close", "yes"); c.prefs.remove("storage_at"); c.nextPlanTick = c.tickCount + 20 * 600;
            level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2);
            var e = new net.minecraft.world.entity.item.ItemEntity(level, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_CHESTPLATE)); e.setDeltaMovement(0, 0, 0); level.addFreshEntity(e);
            ClaudeLife.ownAgain(c, java.util.List.of(e)); com.claudemod.entity.life.DeathLog.died(c, level, pile, java.util.List.of(e));
        }
        if (t[0] < 20) return true;
        var piles = com.claudemod.entity.life.DeathLog.of(c); var mine = piles.get(piles.size() - 1); String was = mine.status; java.util.List<String> wrong = new java.util.ArrayList<>();
        com.claudemod.llm.ChatListener.respond(mock[0], "dont forget your stuff", false);
        if (!mine.pending()) { wrong.add("\"dont forget your stuff\" and his pile is " + mine.status); mine.status = "pending"; }
        com.claudemod.llm.ChatListener.handle(mock[0], reply("ok, leaving them alone", "none", "", ""), "ok, leaving them alone", "don't break the other chests");
        if (c.tasks.stream().anyMatch(q -> q instanceof com.claudemod.entity.life.Task.Break b && b.pos().equals(chest))) { wrong.add("\"don't break the other chests\" and breaking the one at " + chest.toShortString() + " is on his list"); c.tasks.clear(); }
        com.claudemod.llm.ChatListener.handle(mock[0], reply("sure, later", "none", "", ""), "sure, later", "loot the chest at 120 64 -30");
        if (!c.pref("storage_at", "").isEmpty()) wrong.add("\"loot the chest at 120 64 -30\" and his storage goes at " + c.pref("storage_at", ""));
        var leave = reply("ok, leaving it", "none", "", ""); leave.add("standing", com.google.gson.JsonParser.parseString("[{\"key\":\"dropped_things\",\"value\":\"leave\"}]"));
        com.claudemod.llm.ChatListener.handle(mock[0], leave, "ok, leaving it", "nah leave your stuff, i'll make you new armor"); boolean gone = !mine.pending() && !c.prefs.containsKey("dropped_things");
        c.prefs.remove("storage_at"); level.setBlock(chest, Blocks.AIR.defaultBlockState(), 2); String end = mine.status; mine.status = "abandoned: stage over"; ClaudeBodyTest.hEnd(c, level, o);
        ClaudeBodyTest.check(was.equals("pending"), "scene: no pile of his to forget: " + was); ClaudeBodyTest.check(wrong.isEmpty(), "his brain only spoke, and a rule acted on their words: " + String.join("; ", wrong));
        ClaudeBodyTest.check(gone, "his brain said to leave his things and the pile is " + end);
        ClaudeBodyTest.pass(stage, t, "their words set off nothing his brain didn't say; its word to leave his things gave the pile up"); return true;
    }

    /**
     * Stage 2975 (the 12-21 audit, finding 6; live 11-03 00:31:28): what a stopped or replaced job leaves behind. Their "go mine at -58" was taken, and
     * 15 ms later the dig_at it had replaced was judged "still there" and the new order's steps went with it. Four in a row here: (1) a dig_at replaced
     * by an order on his way to it; (2) the same dig_at with an order to do first; (3) an exact walk replaced; (4) "stop" in a rowed boat. The new order
     * is done at once each time, the old job says nothing more, the dig set aside is still dug after, the boat stops. Red on main: all four.
     */
    private static int s2975Phase, s2975At; private static String s2975Old; private static net.minecraft.world.entity.vehicle.Boat s2975Boat; private static final java.util.List<String> s2975Wrong = new java.util.ArrayList<>();
    private static boolean st2975(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52954, 160, 54350), rock = o.offset(11, 0, 0), far = o.offset(-11, 0, 0), wet = o.offset(0, -1, 9); var sticks = net.minecraft.world.item.Items.STICK;
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); ClaudeBodyTest.basePlatform(level, o, 14); s2975Phase = 0; s2975At = 30; s2975Wrong.clear(); }
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] < s2975At) return true;
        int ph = s2975Phase / 3, in = t[0] - s2975At; String[] what = {"a dig_at replaced", "a dig_at with an order to do first", "an exact walk replaced", "stop in a rowed boat"};
        if (ph < 3) {
            String xyz = (ph == 2 ? far : rock).getX() + " " + rock.getY() + " " + rock.getZ();
            if (s2975Phase % 3 == 0) { // their first order, begun
                ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.director.Primitives.reset(c); com.claudemod.entity.life.ExactSpot.reset(c); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 6.5, 180f, 0f);
                level.setBlock(rock, Blocks.STONE.defaultBlockState(), 2); com.claudemod.entity.life.Perception.sawCell(c, level, rock);
                c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_PLANKS, 8)); c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE_PICKAXE));
                var first = order(ph == 2 ? "go_to" : "dig_at", xyz); if (ph == 2) first.get(0).getAsJsonObject().addProperty("where", "exact");
                ClaudeLife.command(c, mock[0], first, ph == 2 ? "stand on that block" : "dig that stone out"); s2975Phase++; s2975At = t[0]; return true;
            }
            if (s2975Phase % 3 == 1) { // on his way: the second
                if (c.currentTask == null || c.blockPosition().closerThan(o, 2)) { if (in > 100) { s2975Wrong.add("scene: he never set off for " + what[ph] + ": " + c.lastSkillLine); s2975Phase += 2; s2975At = t[0] + 1; } return true; }
                ClaudeLife.command(c, mock[0], com.google.gson.JsonParser.parseString("[{\"skill\":\"craft\",\"target\":\"stick\",\"count\":4,\"where\":\"near_you\"}]").getAsJsonArray(), "make me sticks", ph == 1 ? "do_first" : "replace");
                s2975Old = ""; s2975Phase++; s2975At = t[0]; return true;
            }
            boolean made = c.getInventory().countItem(sticks) > 0, done = made && (ph != 1 || level.getBlockState(rock).isAir());
            if (c.lastSkillLine.startsWith(ph == 2 ? "go_to" : "dig_at") && c.lastSkillLine.contains("failed")) s2975Old = c.lastSkillLine;
            if (ph == 2 && !made && c.blockPosition().equals(far)) s2975Old = "he walked on to " + xyz + " first";
            if (!done && in < 20 * (ph == 1 ? 15 : 5) && s2975Old.isEmpty()) return true;
            if (!done || !s2975Old.isEmpty()) s2975Wrong.add("(" + (ph + 1) + ") " + what[ph] + ": sticks " + (made ? "made" : "not made") + " after " + in / 20.0 + " s" + (ph == 1 ? ", the stone " + (level.getBlockState(rock).isAir() ? "dug" : "still there") : "") + (s2975Old.isEmpty() ? "" : ", the old job came back: " + s2975Old));
            s2975Phase++; s2975At = t[0] + 5; return true;
        }
        if (s2975Phase == 9) {
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 3.5, 0f, 0f);
            for (BlockPos q : BlockPos.betweenClosed(wet.offset(-12, 0, -3), wet.offset(12, 0, 3))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2 | 16);
            s2975Boat = new net.minecraft.world.entity.vehicle.Boat(level, wet.getX() - 9.5, wet.getY() + 0.95, wet.getZ() + 0.5); s2975Boat.setYRot(-90); level.addFreshEntity(s2975Boat); c.startRiding(s2975Boat, true); s2975Phase++; s2975At = t[0]; return true;
        }
        if (in < 10) return true;
        if (in <= 25) { s2975Boat.setInput(false, false, true, false); if (in == 25) { s2975Old = String.valueOf(s2975Boat.getX()); ClaudeLife.stopAll(c); } return true; }
        double from = Double.parseDouble(s2975Old), went = s2975Boat.getX() - from; if (in < 65) return true;
        if (from - (wet.getX() - 9.5) < 0.5) s2975Wrong.add("scene: the boat never got under way, " + from); else if (went > 5) s2975Wrong.add(String.format("(4) %s: the boat went on %.1f blocks in the 2 s after", what[3], went)); // (vanilla glides on about 3 from there)
        String wrong = String.join("; ", s2975Wrong); c.stopRiding(); ClaudeBodyTest.hEnd(c, level, o); com.claudemod.director.Primitives.reset(c); com.claudemod.entity.life.ExactSpot.reset(c);
        ClaudeBodyTest.check(wrong.isEmpty(), "what the stopped job left behind: " + wrong);
        ClaudeBodyTest.pass(stage, t, "a dig, an exact walk and a boat cut off by their next word: the new order done at once, nothing of the old one came back, the dig set aside dug after"); return true;
    }

    // ---------------------------------------------------------------- 2976: how a job really ended
    private static int s2976At, s2976Phase; private static final List<String> s2976Turns = new java.util.ArrayList<>(), s2976Wrong = new java.util.ArrayList<>();
    /** (1) His work on their order is wiped on the way: he isn't told he just finished it. (2) A walk that can't be made: the job's end names it, with why. (3) Two stones dug: over, two in his pack, no trouble. */
    private static boolean st2976(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(53054, 160, 54350), far = o.offset(-11, 0, 0), top = o.offset(8, 9, 0), rock = o.offset(3, 0, 3);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); ClaudeBodyTest.basePlatform(level, o, 14); s2976Phase = 0; s2976At = 30; s2976Wrong.clear(); s2976Turns.clear(); }
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] < s2976At) return true;
        int in = t[0] - s2976At;
        switch (s2976Phase) {
            case 0 -> {
                ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.Watchdog.teleported(c); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 6.5, 180f, 0f);
                ClaudeApi.testHead = turn -> { s2976Turns.add(turn); var r = new com.google.gson.JsonObject(); r.addProperty("text", "k"); r.addProperty("finished", true); r.addProperty("left", ""); return r; };
                ClaudeLife.command(c, mock[0], order("go_to", far.getX() + " " + far.getY() + " " + far.getZ()), "go over there and wait for me"); s2976Phase++; s2976At = t[0];
            }
            case 1 -> {
                if (c.currentTask == null || c.blockPosition().closerThan(o, 3)) { if (in > 100) { s2976Wrong.add("scene: he never set off: " + c.lastSkillLine); s2976Phase = 3; s2976At = t[0] + 1; } return true; }
                ClaudeLife.clearTasks(c); ClaudeLife.dropCurrent(c); c.skillQueue.clear(); s2976Turns.clear(); s2976Phase++; s2976At = t[0]; // (as the low-health walk to bed, the 90 s stuck clock and 30 other places in him do)
            }
            case 2 -> {
                if (s2976Turns.isEmpty() && in < 100) return true;
                String told = s2976Turns.isEmpty() ? "nothing" : s2976Turns.get(0); int k = told.indexOf("how it really ended");
                if (told.contains("you just finished") || k < 0 || !told.contains("stopped before its end")) s2976Wrong.add("(1) his work wiped " + (int) Math.sqrt(c.blockPosition().distSqr(far)) + " short of there, and he's told: " + (told.contains("you just finished") ? "\"you just finished the thing they asked you to do\"" : told.substring(Math.max(0, told.length() - 200))));
                ClaudeApi.testHead = null; ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.Watchdog.teleported(c);
                for (int y = 0; y < 9; y++) level.setBlock(o.offset(8, y, 0), Blocks.BEDROCK.defaultBlockState(), 2);
                Job.start(c, "up onto the pillar", true); c.tasks.add(new com.claudemod.entity.life.Task.GoTo(top, 0.5)); Job.said(c, "walking up there"); s2976Phase++; s2976At = t[0];
            }
            case 3 -> {
                if (Job.on(c) != null && in < 20 * 50) return true;
                Job j = Job.last(c); if (j == null || j.ended < 0 || !j.result.contains("the walk to " + top.getX() + " " + top.getY() + " " + top.getZ() + ": ") || j.result.contains("no reason given") || !j.trouble()) s2976Wrong.add("(2) a walk onto a bare pillar 9 up: " + (j == null ? "no job" : j.ended < 0 ? "still open" : j.result));
                ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.Watchdog.teleported(c); level.setBlock(rock, Blocks.STONE.defaultBlockState(), 2); level.setBlock(rock.east(), Blocks.STONE.defaultBlockState(), 2);
                c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE_PICKAXE));
                Job.start(c, "two stones", false); for (BlockPos q : List.of(rock, rock.east())) { com.claudemod.entity.life.Perception.sawCell(c, level, q); c.tasks.add(new com.claudemod.entity.life.Task.Break(q)); } c.tasks.add(new com.claudemod.entity.life.Task.Pickup(100)); Job.said(c, "digging two"); s2976Phase++; s2976At = t[0];
            }
            default -> {
                if (Job.on(c) != null && in < 20 * 20) return true;
                Job j = Job.last(c); if (j == null || j.ended < 0 || !j.result.startsWith("over after") || !j.result.contains("Got 2 cobblestone") || j.trouble()) s2976Wrong.add("(3) two stones dug: " + (j == null ? "no job" : j.ended < 0 ? "still open" : j.result));
                String wrong = String.join("; ", s2976Wrong); ClaudeBodyTest.hEnd(c, level, o);
                ClaudeBodyTest.check(wrong.isEmpty(), "how a job ended: " + wrong);
                ClaudeBodyTest.pass(stage, t, "a wiped order isn't called finished; a walk that can't be made is in the job's end with why; two stones dug: " + j.result);
            }
        }
        return true;
    }
}
