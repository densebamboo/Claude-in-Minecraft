package com.claudemod.test;

import com.claudemod.director.ClaudeLife;
import com.claudemod.director.Structures;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.life.Senses;
import com.claudemod.entity.life.Skills;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;

/** Stages 2841-2848 (the user playing with him on rr-audit, 18:01-18:16 12-21): one answer to "which beds" and "is this a village", what he says against where they are, another mod's listener. Their own class, ClaudeBodyTest's constant pool is full. */
final class ChatStages {
    private ChatStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2841: return st2841(stage, t, c, h, level, mock);
            case 2842: case 2843: return stBedIndoors(stage, t, c, h, level, mock);
            case 2844: return st2844(stage, t, c, h, level, mock);
            case 2845: return st2845(stage, t, c, h, level, mock);
            case 2846: return st2846(stage, t, c, h, level, mock);
            case 2847: return st2847(stage, t, c, h, level, mock);
            case 2848: return st2848(stage, t, c, h, level, mock);
            case 2849: return st2849(stage, t, c, h, level, mock);
            default: return false;
        }
    }
    private static void clean(int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); Perception.reset(c); FarSight.reset(c); ClaudeBodyTest.sVilT0 = -1; }
        if (t[0] % 100 == 5) ClaudeBodyTest.vilTickets(h, level);
        c.nextPlanTick = c.tickCount + 20 * 600;
    }
    private static String sees(ClaudeEntity c) { String d = Senses.describe(c); int i = d.indexOf("you can see: "); return d.substring(i, d.indexOf('\n', i)); }
    private static void end(ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (c.isSleeping()) c.stopSleeping();
        level.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, c.getBoundingBox().inflate(64)).forEach(net.minecraft.world.entity.Entity::discard);
        ClaudeBodyTest.vilEnd(c, h, level); c.myStations.clear(); c.commandActive = false; Perception.reset(c); FarSight.reset(c); level.setDayTime(1000); mock[0].setRespawnPosition(level.dimension(), null, 0, false, false);
    }
    /** The village by its walls alone (planks: "a building"), no bell, and his own furnace put down in it: as rr-audit 18:07-18:13, two houses closed, he stands among them. */
    private static void byWalls(ClaudeEntity c, GameTestHelper h, ServerLevel level, boolean furnace) {
        Perception.reset(c); FarSight.reset(c); level.setBlock(h.absolutePos(new BlockPos(3, 2, 5)), Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos in : ClaudeBodyTest.sVilIn) for (int dz = -1; dz <= 1; dz++) if (!level.getBlockState(in.offset(-2, 1, dz)).isAir()) FarSight.testSaw(c, level, in.offset(-2, 1, dz));
        if (furnace) { BlockPos f = h.absolutePos(new BlockPos(5, 2, 12)); level.setBlock(f, Blocks.FURNACE.defaultBlockState(), 2); c.myStations.add(f); }
    }
    /** Two villagers shut in the first house (unseen, 8 off: a villager carries 16), each heard once, as rr-audit 17:57:01 "entity villager ambient about 11 north-east ... 13 north-west". */
    private static void villagers(ClaudeEntity c, ServerLevel level) {
        for (int dx = 0; dx <= 1; dx++) { var v = EntityType.VILLAGER.create(level); v.setNoAi(true); v.moveTo(ClaudeBodyTest.sVilIn[0].getX() + 0.5 + dx, ClaudeBodyTest.sVilIn[0].getY(), ClaudeBodyTest.sVilIn[0].getZ() + 0.5, 0, 0); level.addFreshEntity(v); }
    }
    /** The village off his record and its bell gone: nothing to look in. */
    private static void noVillage(ClaudeEntity c, GameTestHelper h, ServerLevel level) { level.setBlock(h.absolutePos(new BlockPos(3, 2, 5)), Blocks.AIR.defaultBlockState(), 2); Structures.testPieces().clear(); Perception.reset(c); FarSight.reset(c); }
    private static void speak(ClaudeEntity c, ServerLevel level) { for (var v : level.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, c.getBoundingBox().inflate(48))) v.playAmbientSound(); }

    /** Stage 2841 (rr-audit 18:13-18:16: "i can see 2 beds within 20 blocks" in his planner's words, his own sleep skill "none I know of"): the planner's "you can see" list counted every block of a kind within 20, walls or not, and both halves of a bed. A bed and a chest shut in a closed house 8 off: neither is in it. A bed in the open: one bed. */
    private static boolean st2841(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        clean(t, c, h, level);
        if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 2, 90f); ClaudeBodyTest.vilBed(level, ClaudeBodyTest.sVilIn[0].offset(-1, 0, 0)); ClaudeBodyTest.vilChest(level, ClaudeBodyTest.sVilIn[0].offset(1, 0, 1)); }
        if (t[0] != 20) return true;
        String closed = sees(c); BlockPos open = h.absolutePos(new BlockPos(2, 2, 12)); ClaudeBodyTest.vilBed(level, open); BlockPos box = h.absolutePos(new BlockPos(4, 2, 12)); level.setBlock(box, Blocks.CHEST.defaultBlockState(), 2); String one = sees(c); level.setBlock(box, Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(open, Blocks.AIR.defaultBlockState(), 18); level.setBlock(open.south(), Blocks.AIR.defaultBlockState(), 18); end(c, h, level, mock);
        ClaudeBodyTest.check(!closed.contains("bed") && !closed.contains("chest"), "a bed and a chest shut in a house 8 off, no line to either, told to his planner as seen: " + closed);
        ClaudeBodyTest.check(one.contains("bed x1,") && one.contains("chest x1,"), "one bed and one chest in the open, told as: " + one);
        ClaudeBodyTest.pass(stage, t, "closed house: \"" + closed + "\"; one bed and one chest in the open: \"" + one + "\""); return true;
    }

    /**
     * Stage 2842 (rr-audit 18:13:24, their order "find a bed"): in a village he knows by its walls and its villagers' voices, his own furnace put down in it. "sleep -> failed: no bed to
     * sleep in: none I know of" four times in 3 min: his furnace within 16 made the village "your own place or theirs", so it had no houses to look in. He looks in the houses and lies down
     * in the bed in one. Stage 2843 (17:57:02-17:57:06, his own sleep, a bell seen): the night's pick priced "the village's beds ~21 s" against a hole ~295 s and set off; the sleep skill
     * priced the same look by another rule ("go now ~583 s, wait for first light ~70 s"), said nothing and dug in. One price: he looks, and sleeps in the bed.
     */
    private static boolean sSlept;
    private static boolean stBedIndoors(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        clean(t, c, h, level); boolean order = stage[0] == 2842;
        if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 3, -90f); ClaudeBodyTest.vilBed(level, ClaudeBodyTest.sVilIn[1].offset(-1, 0, 0)); sSlept = false; level.setDayTime(17743); if (order) { byWalls(c, h, level, true); villagers(c, level); } }
        if (order && (t[0] == 14 || t[0] == 18)) speak(c, level);
        if (t[0] == 20) { ClaudeBodyTest.vilQueue(c, t, "sleep", ""); c.commandActive = order; }
        if (ClaudeBodyTest.sVilT0 < 0 || t[0] <= ClaudeBodyTest.sVilT0) return true;
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, c.getBoundingBox().inflate(40))) m.discard();
        ClaudeBodyTest.vilSaid(c); if (c.isSleeping()) sSlept = true;
        int s = (t[0] - ClaudeBodyTest.sVilT0) / 20;
        if (!sSlept && ClaudeBodyTest.sVilSaid.indexOf("-> failed") < 0 && s < 60) return true;
        boolean in = sSlept; String said = ClaudeBodyTest.sVilSaid.toString(), at = c.blockPosition().toShortString(), saw = FarSight.seenLine(c); end(c, h, level, mock);
        ClaudeBodyTest.check(in, "a village's houses round him, a bed in one of them, and he never lay down in it (" + s + " s, at " + at + "); on his record: " + saw + "; said: " + said);
        ClaudeBodyTest.check(s <= 45, "into the bed only after " + s + " s; said: " + said);
        ClaudeBodyTest.pass(stage, t, (order ? "their order" : "his own sleep") + ": asleep in the house's bed after " + s + " s; said: " + said); return true;
    }

    /** Stage 2844 (rr-audit 18:13:44 "find bed -> failed: nothing called that in this game"; 18:14:24 "the two beds nearby are fat_herobrine's"): a general word is the game's own tag of it (bed, wool, log, any mod's in it), found by sight; a word the game has nowhere is still refused. And one bed of theirs is one bed of theirs: the sleep skill says whose it is, not "none I know of". */
    private static boolean st2844(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        clean(t, c, h, level);
        if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 1, 0f); BlockPos bed = h.absolutePos(new BlockPos(2, 2, 12)); ClaudeBodyTest.vilBed(level, bed);
            level.setBlock(h.absolutePos(new BlockPos(4, 2, 12)), Blocks.LIME_WOOL.defaultBlockState(), 2); level.setBlock(h.absolutePos(new BlockPos(0, 2, 12)), Blocks.CHERRY_LOG.defaultBlockState(), 2); level.setDayTime(17743); }
        if (t[0] != 20) return true;
        java.util.Map<String, String> got = new java.util.LinkedHashMap<>();
        for (String w : new String[] {"bed", "beds", "wool", "log", "flibbert"}) got.put(w, com.claudemod.director.Hands.find(c, mock[0], new Skills.Step("find", w, 1)));
        BlockPos bed = h.absolutePos(new BlockPos(2, 2, 12)); mock[0].setRespawnPosition(level.dimension(), bed, 0, true, false); c.commandActive = true;
        noVillage(c, h, level); c.setTarget(mock[0]); String sleep = ClaudeLife.testSkill(c, mock[0], "sleep", "", 1), name = mock[0].getName().getString();
        for (int x = 0; x <= 4; x += 2) for (int z = 12; z <= 13; z++) level.setBlock(h.absolutePos(new BlockPos(x, 2, z)), Blocks.AIR.defaultBlockState(), 18); end(c, h, level, mock);
        ClaudeBodyTest.check(got.get("bed").contains("red_bed") && got.get("beds").contains("red_bed"), "\"find bed\" with a red bed in front of him: " + got.get("bed") + " / beds: " + got.get("beds"));
        ClaudeBodyTest.check(got.get("wool").contains("lime_wool") && got.get("log").contains("cherry_log"), "general words with their thing in front of him: " + got);
        ClaudeBodyTest.check(got.get("flibbert").contains("nothing called that"), "a word the game has nowhere: " + got.get("flibbert"));
        ClaudeBodyTest.check(sleep.contains(name), "the one bed in sight is " + name + "'s and his sleep doesn't say so: " + sleep);
        ClaudeBodyTest.pass(stage, t, got + "; sleep: " + sleep); return true;
    }

    /** What each reader makes of the village: go_to, the night's pick, the houses, the planner's and the chat's line. */
    private static String answers(ClaudeEntity c, ServerLevel level) {
        java.util.List<String> night = new java.util.ArrayList<>(); com.claudemod.entity.life.Decide.nightSpot(c, level, 17743, night, true);
        return "go_to village " + (FarSight.goTarget(c, "village") != null) + ", known " + (ClaudeLife.knownVillage(c, 400, s -> true) != null) + ", its houses " + !ClaudeLife.villageHouses(c, level, 64).isEmpty() + ", the night's pick " + night.toString().contains("the village's beds") + ", told as one " + (FarSight.seenLine(c).contains("(a village)") && !FarSight.seenLine(c).contains("no village known"));
    }
    private static final String ALL = "go_to village true, known true, its houses true, the night's pick true, told as one true";
    /** Stage 2845 (rr-audit 17:56-18:13): his night rule walked to "the village's beds", village_food took its hay, its villagers were heard all along, and FarSight had "a building only: no bell, villager or village path seen, so no village known there", go_to "i haven't seen a village myself". One judgement for every reader. Walls by his own furnace alone are no village (stage 1845's rule); with its villagers heard, never seen, it is one, and every reader says so. */
    private static String sNo;
    private static boolean st2845(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        clean(t, c, h, level);
        if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 3, -90f); byWalls(c, h, level, true); sNo = answers(c, level); villagers(c, level); }
        if (t[0] == 14 || t[0] == 18) speak(c, level);
        if (t[0] != 22) return true;
        String yes = answers(c, level), line = FarSight.seenLine(c); end(c, h, level, mock);
        ClaudeBodyTest.check(!sNo.contains("true"), "walls by his own furnace and nothing else read as a village: " + sNo);
        ClaudeBodyTest.check(yes.equals(ALL), "its villagers heard, and his rules disagree on whether it's a village: " + yes + "; his line: " + line);
        ClaudeBodyTest.pass(stage, t, "walls by his furnace: " + sNo + "; villagers heard: " + yes + "; his line: " + line); return true;
    }

    /** Stage 2846 (rr-audit 18:13, "you're in a village. find a bed" -> "no village here that i can see"): their word is knowledge. A village no structure data covers (another mod's, one players built), its walls and a door seen, his furnace in it: asked about it or told he's not in one, nothing changes; told he is, every reader has it, and his sleep looks behind the door and finds the bed. */
    private static boolean st2846(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        clean(t, c, h, level);
        if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 1, -90f); byWalls(c, h, level, true); Structures.testPieces().clear(); ClaudeBodyTest.vilBed(level, ClaudeBodyTest.sVilIn[0].offset(-1, 0, 0)); FarSight.testSaw(c, level, ClaudeBodyTest.sVilIn[0].relative(Direction.EAST, 2)); level.setDayTime(17743); sSlept = false;
            for (String q : new String[] {"is there a village here?", "you're not in a village", "go find a village", "are we in a village", "if you're in a village get a bed"}) FarSight.heard(c, mock[0], q);
            sNo = answers(c, level); FarSight.heard(c, mock[0], "You're in a village. find a bed"); }
        if (t[0] == 12) { sYes = answers(c, level); sLine = FarSight.seenLine(c); ClaudeBodyTest.vilQueue(c, t, "sleep", ""); c.commandActive = true; }
        if (ClaudeBodyTest.sVilT0 < 0 || t[0] <= ClaudeBodyTest.sVilT0) return true;
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, c.getBoundingBox().inflate(40))) m.discard();
        ClaudeBodyTest.vilSaid(c); if (c.isSleeping()) sSlept = true; int s = (t[0] - ClaudeBodyTest.sVilT0) / 20;
        if (!sSlept && ClaudeBodyTest.sVilSaid.indexOf("-> failed") < 0 && s < 60) return true;
        boolean in = sSlept; String said = ClaudeBodyTest.sVilSaid.toString(); end(c, h, level, mock);
        ClaudeBodyTest.check(!sNo.contains("true"), "asked about a village, or told he's in none, and he took it for one: " + sNo);
        ClaudeBodyTest.check(sYes.equals(ALL), "told \"you're in a village\" and his rules don't have it: " + sYes + "; his line: " + sLine);
        ClaudeBodyTest.check(in, "told he's in a village, a bed behind the door he sees, and he never lay down in it (" + s + " s); said: " + said);
        ClaudeBodyTest.pass(stage, t, "told: " + sYes + " (" + sLine + "); asleep behind the door after " + s + " s; said: " + said); return true;
    }
    private static String sYes, sLine;

    /**
     * Stage 2847 (rr-audit 18:09-18:14, what he said against where they were): (1) them in plain sight 5 off, his furnace 20 off: "i'm in the swamp by my furnace" names no
     * furnace; (2) "wya" from out of sight: his place said by a landmark they know, the spawn; (3) his order "sleep" fails the second he said he was on it: they hear so at
     * once, not 46 s of nothing; (4) the watchdog's line to them says what he can't do and what's missing, no counts and no "thought it through".
     */
    private static BlockPos sSpawn; private static String sBad;
    private static boolean st2847(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        clean(t, c, h, level); var none = new com.google.gson.JsonObject(); BlockPos me = h.absolutePos(new BlockPos(2, 2, 8));
        if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 1, 0f); com.claudemod.entity.life.Watchdog.reset(c); c.setTarget(mock[0]); sSpawn = level.getSharedSpawnPos(); level.setDefaultSpawnPos(me.offset(-60, 0, 0), 0f);
            mock[0].teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 5.5, 180f, 0f); c.playerGoal = ""; c.furnaceReadyAt.clear(); }
        if (t[0] == 18) c.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, mock[0].getEyePosition());
        if (t[0] == 20) {
            check47(com.claudemod.entity.life.Whereabouts.seesNow(c, mock[0]), "setup: he doesn't see them 5 off", c, h, level, mock);
            String near = com.claudemod.director.ClaudeChat.replyTruth(c, mock[0], "hey! yeah, i'm in the swamp by my furnace finishing some bread. come on over", none, "hey! there you are!");
            sNo = near; sBad = !near.contains("furnace") && near.contains("hey") ? "" : "them 5 off looking at him, no furnace about: \"" + near + "\"; ";
            BlockPos f = me.offset(1, 0, 0); level.setBlock(f, Blocks.FURNACE.defaultBlockState(), 2); c.myStations.add(f); mock[0].teleportTo(level, ClaudeBodyTest.sVilIn[0].getX() + 0.5, ClaudeBodyTest.sVilIn[0].getY(), ClaudeBodyTest.sVilIn[0].getZ() + 0.5, 0f, 0f);
        }
        if (t[0] == 60) {
            check47(!com.claudemod.entity.life.Whereabouts.seesNow(c, mock[0]), "setup: he sees them through the house's walls", c, h, level, mock);
            String far = com.claudemod.director.ClaudeChat.replyTruth(c, mock[0], "hey, at the furnace back at my spot, cooking some potatoes and beef. you still near the water?", none, "hey claude wya");
            if (!far.contains("60 blocks east of spawn") || far.contains("cooking") || !far.contains("water?")) sBad += "\"wya\", out of their sight and nothing cooking: \"" + far + "\"; "; sNo += "\" / \"" + far;
            noVillage(c, h, level); level.setDayTime(17743); com.claudemod.director.ClaudeChat.allSaid = ""; }
        if (t[0] == 62) { var st = new com.google.gson.JsonArray(); var o = new com.google.gson.JsonObject(); o.addProperty("skill", "sleep"); o.addProperty("target", ""); o.addProperty("count", 1); o.addProperty("where", "near_you"); st.add(o); ClaudeLife.command(c, mock[0], st, "lets go to bed", "replace"); }
        if (t[0] < 62 + 100) return true;
        String said = com.claudemod.director.ClaudeChat.allSaid.trim(); com.claudemod.entity.life.Watchdog.reset(c); com.claudemod.director.ClaudeChat.allSaid = "";
        for (int i = 0; i < 9; i++) com.claudemod.entity.life.Watchdog.skillRan(c, new Skills.Step("sleep", "", 1), "failed: no bed to sleep in: the free bed at 98, 68, 171: someone's in it, and none in my pack (a bed is 3 wool + 3 planks)");
        com.claudemod.entity.life.Watchdog.flush(c, mock[0]); String wd = com.claudemod.director.ClaudeChat.allSaid.trim();
        if (!said.contains("no bed")) sBad += "\"lets go to bed\", the step failed at once, and 5 s on all they've heard is: \"" + said + "\"; ";
        if (!wd.contains("no bed to sleep in") || wd.contains("times in") || wd.contains("thought it through") || wd.contains("keeps failing")) sBad += "asking them for help he says: \"" + wd + "\"";
        check47(sBad.isEmpty(), sBad, c, h, level, mock);
        end47(c, h, level, mock); ClaudeBodyTest.pass(stage, t, "\"" + sNo + "\" / \"" + said + "\" / \"" + wd + "\""); return true;
    }
    private static void end47(ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) { level.setDefaultSpawnPos(sSpawn, 0f); com.claudemod.entity.life.Watchdog.reset(c); c.playerGoal = ""; end(c, h, level, mock); }
    private static void check47(boolean ok, String what, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) { if (!ok) end47(c, h, level, mock); ClaudeBodyTest.check(ok, what); }

    /**
     * Stage 2848 (rr-audit 18:10:43, a mod's death listener threw on his kill: its record of each player is made as the game places them, and he was put in the player list by hand):
     * the stand-in mod makes its record of a player on a step only the game's own join runs, and reads it when they kill. He has one and his kill is counted (after a death too: 2849). A listener that throws on a kill doesn't cost him the swing either.
     */
    private static boolean st2848(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        clean(t, c, h, level); if (t[0] == 15) c.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        if (t[0] == 16) { var warm = EntityType.PIG.create(level); warm.moveTo(c.getX(), c.getY(), c.getZ() + 1.5, 0, 0); c.attack(warm); } // (a thing just come into his hand: the swing waits a tick)
        if (t[0] != 40) return true;
        Integer had = OtherMod.KILLS.get(c.getUUID()); String threw = null;
        for (String tag : new String[] {"plain", "othermod_throws"}) { var pig = EntityType.PIG.create(level); pig.setNoAi(true); pig.addTag(tag); pig.moveTo(c.getX(), c.getY(), c.getZ() + 1.5, 0, 0); level.addFreshEntity(pig); pig.setHealth(0.5f);
            try { c.attack(pig); } catch (RuntimeException e) { threw = tag + ": " + e; } finally { pig.discard(); } }
        Integer now = OtherMod.KILLS.get(c.getUUID());
        ClaudeBodyTest.check(had != null, "the other mod has no record of him: his join skipped the step it makes one on; on his kill: " + threw);
        ClaudeBodyTest.check(threw == null, "another mod's listener threw through his swing: " + threw);
        ClaudeBodyTest.check(now != null && now == had + 1, "his kill wasn't counted by the other mod: " + had + " -> " + now);
        ClaudeBodyTest.pass(stage, t, "the other mod knows him, kills " + had + " -> " + now + ", its throw on the second kill cost him nothing"); return true;
    }

    /**
     * Stage 2849 (found on the way to 2848): his respawn took the old body out as a log-off and put a blank one in by hand. A mod's record of him went with the "log-off", and so did his ender
     * chest and his bed. He dies and respawns: the other mod still has its record, the pearl in his ender chest is there, his bed is still his, and he's in the list and the world.
     */
    private static String stance(ClaudeEntity g, String in) { return (String) com.claudemod.body.Body.make(com.claudemod.mind.Mind.of(g), "stance", com.google.gson.JsonParser.parseString(in).getAsJsonObject()); }
    @SuppressWarnings("unchecked")
    private static boolean st2849(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] < 24) clean(t, c, h, level);
        BlockPos bed = h.absolutePos(new BlockPos(2, 2, 12)); var server = level.getServer(); var list = server.getPlayerList();
        try {
            if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 1, 0f); ClaudeBodyTest.vilBed(level, bed); }
            if (t[0] == 20) { c.setTarget(mock[0]); OtherMod.KILLS.put(c.getUUID(), 3); c.getEnderChestInventory().setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ENDER_PEARL, 5)); c.setRespawnPosition(level.dimension(), bed, 0f, true, false);
                var dead = com.claudemod.entity.ClaudeSpawner.class.getDeclaredField("dead"); dead.setAccessible(true); c.setHealth(0); dead.set(null, c); var at = com.claudemod.entity.ClaudeSpawner.class.getDeclaredField("respawnAt"); at.setAccessible(true); at.setInt(null, 0);
                MindStages.lead(said -> ""); com.claudemod.body.Body.of(c).seen.add(bed.below(60));
                var data = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR).toFile(); net.neoforged.neoforge.event.EventHooks.firePlayerSavingEvent(c, data, c.getStringUUID()); c.body = null; net.neoforged.neoforge.event.EventHooks.firePlayerLoadingEvent(c, data, c.getStringUUID()); stance(c, "{\"hit_back\":false,\"back_off_below\":6}"); } // (a restart first, then the death)
            if (t[0] != 24) return true;
            ServerPlayer b = list.getPlayer(c.getUUID()); boolean in = b != null && b != c && b.serverLevel().getEntity(b.getUUID()) == b && list.getPlayers().stream().filter(p -> p.getUUID().equals(c.getUUID())).count() == 1;
            Integer kills = OtherMod.KILLS.get(c.getUUID()); int pearls = b == null ? -1 : b.getEnderChestInventory().getItem(0).getCount(); BlockPos his = b == null ? null : b.getRespawnPosition(); String at = b == null ? "nowhere" : b.blockPosition().toShortString();
            var players = net.minecraft.server.players.PlayerList.class.getDeclaredField("players"); players.setAccessible(true); var by = net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID"); by.setAccessible(true); // (the stages' own body back in his place)
            if (b != null && b != c) { b.serverLevel().removePlayerImmediately(b, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED); ((java.util.List<ServerPlayer>) players.get(list)).remove(b); ((java.util.List<ServerPlayer>) players.get(list)).add(c); ((java.util.Map<java.util.UUID, ServerPlayer>) by.get(list)).put(c.getUUID(), c); c.connection.player = c; c.revive(); c.setHealth(20); level.addNewPlayer(c); }
            boolean knows = b != null && com.claudemod.body.Body.of(b instanceof ClaudeEntity x ? x : c).seen.has(bed.below(60)); String stands = b instanceof ClaudeEntity x ? stance(x, "{}") : ""; c.body = null; if (c.mind != null) c.mind.close(); c.mind = null; com.claudemod.mind.Mind.testHead = null;
            c.getEnderChestInventory().clearContent(); c.setRespawnPosition(level.dimension(), null, 0f, false, false); level.setBlock(bed, Blocks.AIR.defaultBlockState(), 18); level.setBlock(bed.south(), Blocks.AIR.defaultBlockState(), 18); end(c, h, level, mock);
            ClaudeBodyTest.check(in, "after his respawn he isn't in the list and the world once (at " + at + ")");
            ClaudeBodyTest.check(kills != null && kills == 3, "the other mod's record of him went with his death: " + kills);
            ClaudeBodyTest.check(pearls == 5, "5 pearls in his ender chest, " + pearls + " after his respawn");
            ClaudeBodyTest.check(bed.equals(his), "his bed at " + bed.toShortString() + " isn't his respawn point any more: " + his);
            ClaudeBodyTest.check(knows, "what he had seen before he died is ground he doesn't know now");
            ClaudeBodyTest.check(stands.startsWith("You hit back: no") && stands.contains("under 6 health"), "his stance went with his death: " + stands);
            ClaudeBodyTest.pass(stage, t, "respawned at " + at + ": the other mod's record, his ender chest and his bed kept"); return true;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
}
