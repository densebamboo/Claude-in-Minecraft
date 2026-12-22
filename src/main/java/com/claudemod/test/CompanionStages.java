package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;

/**
 * Stages 2800-2810: the first companion test, rr-audit 12-20 02:24-02:49 (a copy of the user's Realms & Reactors modpack world,
 * a snowy plains village at night, the user a spectator): a village read as a stronghold, an ancient city and their base; a house's
 * roof read as rock over him; the sleep that knew 2 of ~12 beds; snow and hay that counted as no blocks; the mod's guild message
 * he never got; "ok, moving now" from his cover; the kit's food line said every 2 s. Their own class: ClaudeBodyTest's constant pool is full.
 */
final class CompanionStages {
    private CompanionStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (mock[0] == null) mock[0] = RequestScene.them(h);
        tapOn();
        switch (stage[0]) {
            case 2800: return st2800(stage, t, c, h, level, mock);
            case 2801: return st2801(stage, t, c, h, level, mock);
            case 2802: return st2802(stage, t, c, h, level, mock);
            case 2803: return st2803(stage, t, c, h, level, mock);
            case 2804: return st2804(stage, t, c, h, level, mock);
            case 2805: return st2805(stage, t, c, h, level, mock);
            case 2806: return st2806(stage, t, c, h, level, mock);
            case 2807: return st2807(stage, t, c, h, level, mock);
            case 2808: return st2808(stage, t, c, h, level, mock);
            case 2809: return st2809(stage, t, c, h, level, mock);
            case 2810: return st2810(stage, t, c, h, level, mock);
            case 2811: return st2811(stage, t, c, h, level, mock);
            case 2812: return st2812(stage, t, c, h, level, mock);
            case 2813: return st2813(stage, t, c, h, level, mock);
            case 2814: return st2814(stage, t, c, h, level, mock);
            case 2815: return st2815(stage, t, c, h, level, mock);
            case 2816: return st2816(stage, t, c, h, level, mock);
            case 2817: return st2817(stage, t, c, h, level, mock);
            case 2818: return st2818(stage, t, c, h, level, mock);
            case 2819: return st2819(stage, t, c, h, level, mock);
            case 2820: return st2820(stage, t, c, h, level, mock);
            case 2821: return st2821(stage, t, c, h, level, mock);
            case 2885: return st2885(stage, t, c, h, level, mock);
            case 2886: return st2886(stage, t, c, h, level, mock);
            default: return false;
        }
    }
    static void check(boolean ok, String what) { ClaudeBodyTest.check(ok, what); }
    static void pass(int[] stage, int[] t, String what) { ClaudeBodyTest.pass(stage, t, what); }

    // ---- his log as the stage reads it ----
    private static final java.util.List<String> said = new java.util.concurrent.CopyOnWriteArrayList<>(); private static boolean tapped;
    private static void tapOn() { if (tapped) return; tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("companion", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { String m = e.getMessage().getFormattedMessage(); if (m.startsWith("[Claude") && said.size() < 50000) said.add(m); } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
    private static long count(String part) { return said.stream().filter(m -> m.contains(part)).count(); }
    private static String first(String part) { for (String m : said) if (m.contains(part)) return m; return null; }

    // ---- places of their own, high over the test world's land (the village was at y 63-95) ----
    /** Open grass at o.y - 1 over stone, air to o.y + top, r round. */
    static void pad(ServerLevel l, BlockPos o, int r, int top) {
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            for (int y = -4; y <= -2; y++) l.setBlock(o.offset(x, y, z), Blocks.STONE.defaultBlockState(), 2 | 16);
            l.setBlock(o.offset(x, -1, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16);
            for (int y = 0; y <= top; y++) l.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16);
        }
    }
    static void hold(ServerLevel l, BlockPos o) { KitPlugStages.caveTickets(l, o, o.offset(24, 0, 0), o.offset(-24, 0, 0), o.offset(0, 0, 24), o.offset(0, 0, -24)); }
    static void bed(ServerLevel l, BlockPos foot, Direction d, Block b) {
        l.setBlock(foot, b.defaultBlockState().setValue(BedBlock.FACING, d).setValue(BedBlock.PART, BedPart.FOOT), 3);
        l.setBlock(foot.relative(d), b.defaultBlockState().setValue(BedBlock.FACING, d).setValue(BedBlock.PART, BedPart.HEAD), 3);
    }
    /** A tall village house of deepslate bricks (the rr-audit village's: deepslate bricks at y 73-94 over his 66): x0..x0+6 east of o, z -3..3, walls 10 high, a roof, a door gap in its west wall at z 0; a brown bed (head returned) and a chest inside. */
    static BlockPos house(ServerLevel l, BlockPos o, int x0) {
        for (int x = 0; x <= 6; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y <= 10; y++) {
            boolean wall = x == 0 || x == 6 || Math.abs(z) == 3, roof = y == 10;
            if (roof || wall && !(x == 0 && z == 0 && y <= 1)) l.setBlock(o.offset(x0 + x, y, z), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2 | 16);
        }
        BlockPos foot = o.offset(x0 + 4, 0, -2); bed(l, foot, Direction.EAST, Blocks.BROWN_BED);
        l.setBlock(o.offset(x0 + 5, 0, 2), Blocks.CHEST.defaultBlockState(), 3);
        for (BlockPos q : new BlockPos[] {o.offset(x0 + 1, 2, 1), o.offset(x0 + 5, 2, -1)}) l.setBlock(q, Blocks.TORCH.defaultBlockState(), 3);
        return foot.east();
    }
    static net.minecraft.world.entity.npc.Villager villager(ServerLevel l, BlockPos at, java.util.List<net.minecraft.world.entity.Entity> into) {
        var v = EntityType.VILLAGER.create(l); v.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0); v.setNoAi(true); v.setPersistenceRequired(); l.addFreshEntity(v); into.add(v); return v;
    }
    static void noMonsters(ServerLevel l, BlockPos o) { for (var m : l.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> !m.isNoAi())) m.discard(); }
    static void clean(ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock, java.util.List<net.minecraft.world.entity.Entity> mobs) {
        for (var e : mobs) e.discard(); mobs.clear();
        if (c.isSleeping()) c.stopSleepInBed(true, true);
        if (mock[0].isSleeping()) mock[0].stopSleepInBed(true, true);
        mock[0].setRespawnPosition(level.dimension(), null, 0f, false, false);
        level.setDayTime(6000); TripStages.home(c, h, level); c.playerGoal = ""; c.goal = ""; c.commandActive = false;
        for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
    }
    static com.google.gson.JsonArray steps(String skill, String target, int count, String where) {
        var a = new com.google.gson.JsonArray(); var o = new com.google.gson.JsonObject();
        o.addProperty("skill", skill); o.addProperty("target", target); o.addProperty("count", count); o.addProperty("where", where); a.add(o); return a;
    }
    static void start(ClaudeEntity c, ServerLevel level, BlockPos at, float yaw) {
        c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0f); c.setYHeadRot(yaw); com.claudemod.entity.life.Watchdog.teleported(c);
        c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
    }
    private static final java.util.List<net.minecraft.world.entity.Entity> mobs = new java.util.ArrayList<>();

    /**
     * Stage 2885 (rr-audit 21:43:11, 21:51:10 12-21: the card said "divinerpg:cyclops: hostile ... notices you within 20", and he "protected"
     * the user from one that starts nothing). A mod's Monsters that only strike back, one by the game's word for it (NeutralMob) and one
     * without, walk past the player and him: left alone, no monsters about, and the card says so. The player hits one: now it is after
     * them, and he helps. A mod's biter that goes on sight is still fought.
     */
    private static boolean st2885(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50800, 140, 40000); int s = t[0];
        if (s == 1 || s % 20 == 0) hold(level, o);
        if (s == 1) { tapOn(); ClaudeBodyTest.scenarioReset(c); mobs.clear(); s85Fought = null; s85Counted = null; s85Card = null; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (s < 5) return true;
        if (s == 5) { pad(level, o, 12, 8); start(c, level, o.offset(-2, 0, 0), -90f); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); level.setDayTime(6000); said.clear(); return true; }
        mock[0].setHealth(20); c.setHealth(20);
        if (s == 30) noMonsters(level, o);
        for (int i = 0; i < 2; i++) { // (each walks past, 3 off them, about 9 s)
            int at = 40 + i * 240; if (s == at) { var m = (i == 0 ? OtherMod.STONE_GIANT : OtherMod.MOSS_HULK).get().create(level); m.moveTo(o.getX() - 9.5, o.getY(), o.getZ() + 3.5, -90f, 0f); m.setPersistenceRequired(); level.addFreshEntity(m); mobs.add(m); }
            if (s > at && s < at + 230 && mobs.get(i) instanceof net.minecraft.world.entity.Mob m) {
                if (s % 10 == 0) m.getNavigation().moveTo(o.getX() + 9.5, o.getY(), o.getZ() + 3.5, 0.8);
                if (m.getHealth() < m.getMaxHealth() || c.currentTask instanceof Task.Attack a && a.target().equals(m.getUUID()) || m.getUUID().equals(c.urgentAttacker)) s85Fought = s85Fought == null ? "he goes for the " + m.getType().getDescriptionId() + " " + (s - at) + " ticks into its walk past" : s85Fought;
                if (m.distanceTo(c) < 6 && com.claudemod.entity.life.Perception.known(c, net.minecraft.world.entity.monster.Monster.class, c.getBoundingBox().inflate(16)).contains(m)) s85Counted = "the " + m.getType().getDescriptionId() + " counts as a monster about him"; }
            if (s == at + 230 && i == 0) mobs.get(0).moveTo(o.getX() + 11.5, o.getY(), o.getZ() - 11.5, 0f, 0f);
        }
        if (s < 510) return true;
        var giant = (net.minecraft.world.entity.Mob) mobs.get(0);
        if (s == 510) { s85Card = com.claudemod.director.Hands.lookUp(c, new com.claudemod.entity.life.Skills.Step("look_up", "othermod:stone_giant", 1)) + " | " + com.claudemod.director.Hands.lookUp(c, new com.claudemod.entity.life.Skills.Step("look_up", "othermod:moss_hulk", 1)) + " | " + com.claudemod.director.Hands.lookUp(c, new com.claudemod.entity.life.Skills.Step("look_up", "othermod:ice_brute", 1));
            mobs.get(1).discard(); giant.moveTo(o.getX() + 3.5, o.getY(), o.getZ() + 0.5, 90f, 0f); giant.hurt(level.damageSources().playerAttack(mock[0]), 1f); s85Helped = 0; return true; }
        if (s85Helped == 0) { if (giant.getHealth() < 33 || giant.getUUID().equals(c.urgentAttacker)) s85Helped = s; else if (s < 510 + 20 * 10) return true; else s85Helped = -1; }
        if (mobs.size() == 2) { giant.discard(); c.urgentAttacker = null; c.dropCurrent = true; var b = OtherMod.ICE_BRUTE.get().create(level); b.moveTo(o.getX() + 7.5, o.getY(), o.getZ() + 0.5, 90f, 0f); level.addFreshEntity(b); mobs.add(b); s85At = s; s85Bit = false; return true; }
        var brute = (net.minecraft.world.entity.Mob) mobs.get(2); if (brute.getHealth() < 35 || !brute.isAlive() || brute.getUUID().equals(c.urgentAttacker)) s85Bit = true; if (!s85Bit && s < s85At + 20 * 10) return true;
        clean(c, h, level, mock, mobs);
        String how = "card: " + s85Card + " | " + first("protecting them from");
        check(s85Fought == null, s85Fought + ": " + how);
        check(s85Counted == null, s85Counted + ": " + how);
        check(s85Card.split(" \\| ").length == 3 && s85Card.split(" \\| ")[0].contains("leaves players alone") && s85Card.split(" \\| ")[1].contains("leaves players alone") && s85Card.split(" \\| ")[2].contains("goes for players on sight"), "the cards don't say who starts it: " + how);
        String mod = com.claudemod.director.Hands.lookUp(c, new com.claudemod.entity.life.Skills.Step("look_up", "othermod", 1)); String sight = mod.replaceAll("(?s).*go for players on sight: ([^.]*)\\..*", "$1"), let = mod.replaceAll("(?s).*till one hits them: ([^.]*)\\..*", "$1");
        check(sight.contains("ice_brute") && !sight.contains("moss_hulk") && let.contains("moss_hulk") && let.contains("stone_giant") && !mod.contains("Hostile"), "the mod's own card on its monsters: " + mod);
        check(s85Helped > 0, "the player hit the giant, it is after them, and he stood by for 10 s: " + how);
        check(s85Bit, "a biter that goes on sight is left alone too: " + how);
        pass(stage, t, "both walk past, he helps " + (s85Helped - 510) + " ticks after the player's own hit, the biter fought; " + how); return true;
    }
    private static String s85Fought, s85Counted, s85Card; private static int s85Helped, s85At; private static boolean s85Bit;

    /**
     * Stage 2886 (the same gap, for a mob whose data can't settle it: "if he can't tell from the data, the card says so, and what he sees
     * then teaches him: one that walks past people isn't after them"). One that goes for players on a condition of its own stands about
     * by the player: the card says it can't tell; not charged at; after a while by them his record says it leaves people alone, and it
     * is no monster about any more. Then one of them does start on the player: he fights it, and the record says that.
     */
    private static boolean st2886(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(51200, 140, 40000); int s = t[0];
        if (s == 1 || s % 20 == 0) hold(level, o);
        if (s == 1) { tapOn(); ClaudeBodyTest.scenarioReset(c); mobs.clear(); com.claudemod.entity.life.Bestiary.forgetForTest(); s85Fought = null; s85Card = null; s85Helped = 0; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (s < 5) return true;
        if (s == 5) { pad(level, o, 12, 8); start(c, level, o.offset(-6, 0, 0), -90f); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); level.setDayTime(6000); said.clear(); return true; }
        mock[0].setHealth(20); c.setHealth(20);
        if (s == 30) { noMonsters(level, o); s85Card = com.claudemod.director.Hands.lookUp(c, new com.claudemod.entity.life.Skills.Step("look_up", "othermod:ash_watcher", 1)); var m = OtherMod.ASH_WATCHER.get().create(level); m.moveTo(o.getX() + 4.5, o.getY(), o.getZ() + 1.5, 90f, 0f); m.setPersistenceRequired(); level.addFreshEntity(m); mobs.add(m); }
        if (s < 40) return true; var m = (OtherMod.AshWatcher) mobs.get(0);
        if (s < 40 + 20 * 14) { if (s85Fought == null && (m.getHealth() < 35 || m.getUUID().equals(c.urgentAttacker) || c.currentTask instanceof Task.Attack a && a.target().equals(m.getUUID()))) s85Fought = "he goes for one that stands about, " + (s - 40) + " ticks in"; return true; }
        if (s == 40 + 20 * 14) { s85Counted = com.claudemod.director.Hands.lookUp(c, new com.claudemod.entity.life.Skills.Step("look_up", "othermod:ash_watcher", 1)) + (com.claudemod.entity.life.Perception.known(c, net.minecraft.world.entity.monster.Monster.class, c.getBoundingBox().inflate(16)).contains(m) ? " STILL COUNTED" : ""); m.hungry = true; return true; }
        if (s85Helped == 0) { if (m.getHealth() < 35 || m.getUUID().equals(c.urgentAttacker)) s85Helped = s; else if (s < 40 + 20 * 26) return true; else s85Helped = -1; }
        if (s < s85Helped + 60) return true; String last = com.claudemod.director.Hands.lookUp(c, new com.claudemod.entity.life.Skills.Step("look_up", "othermod:ash_watcher", 1));
        clean(c, h, level, mock, mobs);
        String how = "first: " + s85Card + " | after 14 s by them: " + s85Counted + " | after it started: " + last;
        check(s85Fought == null, s85Fought + ": " + how);
        check(s85Card.contains("can't be told"), "the card doesn't say it can't tell: " + how);
        check(s85Counted.contains("left people alone") && !s85Counted.contains("STILL COUNTED"), "what he saw taught him nothing: " + how);
        check(s85Helped > 0, "one starts on the player and he stands by: " + how);
        check(last.contains("started on"), "his record doesn't say one started on them: " + how);
        pass(stage, t, how); return true;
    }

    /**
     * Stage 2800 (rr-audit 02:24:53-02:25:14 at 49, 66, 163, a snowy plains village): surface stone bricks read as "a stronghold"
     * (Perception.scanSigns), deepslate bricks at y 73-94 as "an ancient city" (FarSight.addSeen), a warden lesson and "the deep dark:
     * out of here" over and over; their spawn bed in a village house made the house's chest theirs ("by their bed", BaseChoice).
     * The place by what's there: a bell, villagers, stone bricks on the ground, a tall house of deepslate bricks, all 140 up in the
     * open. None of it a stronghold or an ancient city; a village; the chest by their spawn bed in it the village's, not theirs.
     */
    private static BlockPos s00Chest;
    private static boolean st2800(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(40000, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FarSight.reset(c); com.claudemod.entity.life.BaseChoice.reset(c); mobs.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) {
            pad(level, o, 24, 30);
            for (int x = 5; x <= 9; x++) for (int z = -2; z <= -1; z++) level.setBlock(o.offset(x, -1, z), Blocks.STONE_BRICKS.defaultBlockState(), 3); // a path (live: stone bricks at 52-55, 64, 170 by his feet at 66)
            for (int x = 6; x <= 8; x++) level.setBlock(o.offset(x, 0, 3), Blocks.STONE_BRICKS.defaultBlockState(), 3); // a low wall (live: 56, 65, 161-163)
            BlockPos head = house(level, o, 10); s00Chest = o.offset(15, 0, 2);
            level.setBlock(o.offset(-4, 0, 0), Blocks.BELL.defaultBlockState(), 3);
            level.setBlock(o.offset(2, 0, -4), Blocks.RAIL.defaultBlockState(), 3); level.setBlock(o.offset(13, 11, 2), Blocks.DARK_PRISMARINE.defaultBlockState(), 3); level.setBlock(o.offset(3, 3, 4), Blocks.COBWEB.defaultBlockState(), 3); // (live: rails in the village at 109, 65, 95 "a mineshaft", dark prismarine at y 94 "an ocean monument", cobwebs up at 83-132)
            villager(level, o.offset(-3, 0, 2), mobs); villager(level, o.offset(-5, 0, -2), mobs);
            start(c, level, o, -90f);
            mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 6.5, 0f, 0f); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            mock[0].setRespawnPosition(level.dimension(), head, 0f, true, false); // their spawn: a bed in the village house (live: "their bed at 96, 68, 171")
            level.setDayTime(6000); said.clear();
            return true;
        }
        if (t[0] == 10) com.claudemod.entity.life.Perception.lookNow(c);
        if (t[0] == 12) { // what his far sight met (live: "saw deepslate bricks at 64, 75, 154 from 49, 66, 163, 18 blocks off (far sight)")
            com.claudemod.entity.life.FarSight.testSaw(c, level, o.offset(13, 10, 0)); com.claudemod.entity.life.FarSight.testSaw(c, level, o.offset(10, 6, 2)); com.claudemod.entity.life.FarSight.testSaw(c, level, o.offset(2, 0, -4)); com.claudemod.entity.life.FarSight.testSaw(c, level, o.offset(13, 11, 2)); com.claudemod.entity.life.FarSight.testSaw(c, level, o.offset(3, 3, 4)); com.claudemod.entity.life.FarSight.testSaw(c, level, o.offset(-4, 0, 0)); }
        if (t[0] < 60) return true;
        com.claudemod.entity.life.Perception.scanSigns(c, level);
        com.claudemod.entity.life.BaseChoice.read(c, level, mock[0]);
        java.util.List<String> bad = new java.util.ArrayList<>();
        for (int x = 5; x <= 9; x++) for (int z = -3; z <= 3; z++) for (int y = -1; y <= 0; y++) { BlockPos q = o.offset(x, y, z); String s = com.claudemod.entity.life.Perception.signAt(c, q); if (s != null) bad.add(q.toShortString() + " " + s); }
        StringBuilder ids = new StringBuilder(); boolean city = false, village = false;
        for (var s : com.claudemod.entity.life.Perception.sightings(c)) { ids.append(s.id()).append(' '); if (s.id().contains("ancient_city") || s.id().contains("stronghold") || s.id().contains("mineshaft") || s.id().contains("monument") || s.id().contains("trial")) city = true; if (s.id().contains("village")) village = true; }
        var own = com.claudemod.entity.life.BaseChoice.ownerOf(c, s00Chest);
        String lesson = first("[Claude lesson] an ancient city"), dark = first("the deep dark at");
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); clean(c, h, level, mock, mobs);
        check(bad.isEmpty(), "stone bricks on the ground by a village, 140 up in the open, read as a hazard: " + bad);
        check(!city, "a village's tall house of deepslate bricks or its stone bricks read as a structure it isn't, 140 up in the open: sightings " + ids);
        check(lesson == null && dark == null, "a lesson or a flee off a village's bricks: " + (lesson != null ? lesson : dark));
        check(village, "the bell and the villagers made no village: sightings " + ids);
        check(own == null, "the chest in the village house by their spawn bed read as theirs: " + (own == null ? "-" : own.name()));
        pass(stage, t, "a village, its bricks no stronghold or ancient city, its chest no one's: sightings " + ids);
        return true;
    }

    /**
     * Stage 2801 (rr-audit 02:25:11-02:29:05 in the village's houses: "walk.out (1 off, 9 under the surface ...)", "11 under", "12
     * under"; the deep dark's flee walked to the roof top over him, "no way" each time): under a roof 10 up in a house, open ground
     * round it. The house's bed is no mine's (FarSight.underground), and a walk out of the door to a spot 33 off is no "N under the surface".
     */
    private static boolean s01Under; private static BlockPos s01Bed;
    private static boolean st2801(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(40400, 140, 40000), to = o.offset(-20, 0, 0);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FarSight.reset(c); mobs.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) { pad(level, o, 24, 30); s01Bed = house(level, o, 10); start(c, level, o.offset(12, 0, 0), 90f); mock[0].teleportTo(level, to.getX() + 0.5, to.getY(), to.getZ() + 6.5, 0f, 0f); level.setDayTime(6000); return true; }
        if (t[0] == 10) { s01Under = com.claudemod.entity.life.FarSight.underground(level, s01Bed); said.clear(); c.tasks.add(new Task.GoTo(to, 1.0)); return true; }
        if (t[0] < 12) return true;
        boolean there = Math.abs(c.getX() - (to.getX() + 0.5)) <= 1.5 && Math.abs(c.getZ() - (to.getZ() + 0.5)) <= 1.5;
        if (!there && t[0] - 10 < 400) return true;
        String under = first(" under the surface"); BlockPos at = c.blockPosition();
        clean(c, h, level, mock, mobs);
        check(!s01Under, "the bed in a house under a roof 10 up, open ground round it, read as under the ground (a mine's, no village's)");
        check(under == null, "in a house with a roof 10 up, read as under the surface: " + under);
        check(there, "not out of the house to the spot 33 off in 20 s: at " + at.toShortString());
        pass(stage, t, "out of the house in " + (t[0] - 10) + " ticks, never under the surface");
        return true;
    }

    /**
     * Stage 2802 (rr-audit 02:29:34-02:30:13: "go to sleep claude" at night in the village; "the free bed at 98, 68, 171: someone's
     * in it" (a villager), the bed he stood by their spawn, the rest unseen in the houses, "and none in my pack": failed, and the user:
     * "there were other beds in the village, one of which was 2 blocks away from me"; "he should kick the villager out of the bed").
     * Night: a bed 2 off with a villager asleep in it, a villager's bed in a shut hut 9 off. He's in a bed (the villager woken, not lain beside) in
     * 30 s, and nothing he says is a raw failure.
     */
    private static int s02T;
    private static boolean st2802(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(40800, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FarSight.reset(c); com.claudemod.director.ClaudeLife.bedsSeen(c).clear(); mobs.clear(); }
        if (t[0] < 5) return true;
        noMonsters(level, o);
        if (t[0] == 5) {
            pad(level, o, 24, 30);
            bed(level, o.offset(0, 0, 2), Direction.SOUTH, Blocks.BROWN_BED); // A, 2 off: a villager asleep in it
            for (int x = 7; x <= 11; x++) for (int z = -2; z <= 2; z++) for (int y = 0; y <= 3; y++) { boolean shell = x == 7 || x == 11 || Math.abs(z) == 2 || y == 3; if (shell && !(x == 7 && z == 0 && y <= 1)) level.setBlock(o.offset(x, y, z), Blocks.COBBLESTONE.defaultBlockState(), 3); }
            bed(level, o.offset(9, 0, -1), Direction.EAST, Blocks.WHITE_BED); // B, in a shut hut 9 off (its door gap west): a villager's claim on it
            level.setBlock(o.offset(9, 2, 1), Blocks.TORCH.defaultBlockState(), 3);
            BlockPos headB = o.offset(10, 0, -1); level.getPoiManager().take(p -> p.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME), (p, q) -> q.equals(headB), headB, 2);
            level.setBlock(o.offset(-6, 0, -4), Blocks.BELL.defaultBlockState(), 3);
            for (BlockPos q : new BlockPos[] {o.offset(3, 0, -3), o.offset(-3, 0, 4), o.offset(5, 0, 4), o.offset(-6, 0, 2)}) level.setBlock(q, Blocks.TORCH.defaultBlockState(), 3);
            villager(level, o.offset(-5, 0, -5), mobs);
            var sleeper = villager(level, o.offset(0, 0, 3), mobs); sleeper.startSleeping(o.offset(0, 0, 3));
            start(c, level, o, 180f);
            mock[0].teleportTo(level, o.getX() - 2.5, o.getY(), o.getZ() + 2.5, 0f, 0f); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            s02T = -1; level.setDayTime(6000); // (night falls with their ask, t 10: the ask is what's tried first, as live; their own spawn bed by him live was out for him too)
            return true;
        }
        if (t[0] >= 10 && s02T < 0) { if (t[0] < 200 && com.claudemod.director.ClaudeLife.sleepingVillager(level, o.offset(0, 0, 3)) == null) return true; // (the far pad's chunks are new: the level's own entity look-up didn't have the sleeper yet for ~1 s in a list run, so his bed read "someone's in it", not a villager to wake)
            boolean occ = level.getBlockState(o.offset(0, 0, 3)).getValue(BedBlock.OCCUPIED), asleep = mobs.stream().anyMatch(e -> e instanceof net.minecraft.world.entity.LivingEntity le && le.isSleeping());
            if (!occ || !asleep) { clean(c, h, level, mock, mobs); check(false, "setup: bed A not taken by the sleeping villager (occupied " + occ + ", asleep " + asleep + ")"); }
            level.setDayTime(18000); said.clear(); c.setTarget(mock[0]); com.claudemod.director.ClaudeLife.command(c, mock[0], steps("sleep", "", 1, "near_you"), "go to sleep claude", "replace"); s02T = t[0]; return true; }
        if (t[0] < 12) return true;
        if (!c.isSleeping() && t[0] - s02T < 600) return true;
        boolean asleep = c.isSleeping(); BlockPos in = c.getSleepingPos().orElse(null); String raw = null;
        boolean shared = in != null && mobs.stream().anyMatch(e -> e instanceof net.minecraft.world.entity.LivingEntity le && le.isSleeping() && le.getSleepingPos().map(in::equals).orElse(false)); // (in a bed a villager still sleeps in: no player's click lies him down there)
        for (String m : said) if (m.startsWith("[Claude -> ") && (m.contains("failed") || m.contains("keeps failing") || m.contains("no bed to sleep in"))) raw = m;
        String why = first("[Claude skill] sleep");
        clean(c, h, level, mock, mobs);
        check(asleep, "night, their order to sleep, a bed 2 off with a villager in it and a villager's bed 9 off: not in a bed 30 s on (" + why + ")");
        check(!shared, "lying in the bed at " + in + " with the villager still asleep in it: the game lets no player in an occupied bed (a click wakes the villager first)");
        check(raw == null, "a raw failure said to them: " + raw);
        pass(stage, t, "in the bed at " + (in == null ? "?" : in.toShortString()) + " " + (t[0] - s02T) + " ticks after their ask");
        return true;
    }

    /**
     * Stage 2803 (the user 12-20 on the rr-audit test: "etiquette is if it says someone's sleeping, you at least try to sleep"):
     * night, geared and fed (his own night rule lets him stay up), the player asleep in their bed 3 off, a free bed 5 off. Unasked,
     * he lies down in it within 15 s.
     */
    private static boolean st2803(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(41200, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.director.ClaudeLife.bedsSeen(c).clear(); mobs.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] < 5) return true;
        noMonsters(level, o);
        if (t[0] == 5) {
            pad(level, o, 24, 30);
            bed(level, o.offset(-3, 0, 0), Direction.SOUTH, Blocks.RED_BED); bed(level, o.offset(4, 0, 0), Direction.SOUTH, Blocks.WHITE_BED);
            for (BlockPos q : new BlockPos[] {o.offset(2, 0, -3), o.offset(-2, 0, 4), o.offset(6, 0, 3), o.offset(-5, 0, -3)}) level.setBlock(q, Blocks.TORCH.defaultBlockState(), 3);
            start(c, level, o, 180f);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
            c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 24));
            mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); mock[0].teleportTo(level, o.getX() - 2.5, o.getY(), o.getZ() + 0.5, 0f, 0f);
            level.setDayTime(14000);
            return true;
        }
        if (t[0] == 8) { c.setTarget(mock[0]); mock[0].startSleeping(o.offset(-3, 0, 1)); said.clear(); return true; }
        if (t[0] < 10) return true;
        if (!c.isSleeping() && t[0] - 10 < 300) return true;
        boolean asleep = c.isSleeping(); BlockPos in = c.getSleepingPos().orElse(null); BlockPos at = c.blockPosition(); String doing = c.currentTask + " " + c.tasks + " " + c.skillQueue;
        clean(c, h, level, mock, mobs);
        check(asleep, "night, the player asleep 3 off, a free bed 5 off: he didn't lie down in 15 s (at " + at.toShortString() + ", " + doing + ")");
        pass(stage, t, "the player asleep: he lay down in " + (in == null ? "?" : in.toShortString()) + ", " + (t[0] - 10) + " ticks on");
        return true;
    }

    /**
     * Stage 2804 (rr-audit 02:39:23-02:40:10 at 118, 63, 89: "on it, but im boxed in at 118 64 89 and cant climb out. wait up or drop a
     * block?", 50 s, "tower: out (0 blocks to put down, 10 wanted)" with 10 snow blocks and 10 hay bales on him): a 1x1 pit 3 deep,
     * 10 snow blocks and 10 hay bales his only blocks, a walk to a spot 5 off up top. Out in 20 s.
     */
    private static boolean st2804(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(41600, 140, 40000), to = o.offset(5, 0, 0);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) {
            pad(level, o, 16, 20);
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = -4; y <= -1; y++) level.setBlock(o.offset(x, y, z), Blocks.OBSIDIAN.defaultBlockState(), 3); // walls he can't dig by hand (live: a cell boxed in by a structure, "no way ... even digging")
            for (int y = -3; y <= -1; y++) level.setBlock(o.offset(0, y, 0), Blocks.AIR.defaultBlockState(), 3);
            start(c, level, o.offset(0, -3, 0), -90f); c.getInventory().add(new ItemStack(Items.SNOW_BLOCK, 10)); c.getInventory().add(new ItemStack(Items.HAY_BLOCK, 10));
            mock[0].teleportTo(level, to.getX() + 1.5, to.getY(), to.getZ() + 0.5, 0f, 0f); level.setDayTime(6000);
            return true;
        }
        if (t[0] == 10) { said.clear(); c.tasks.add(new Task.GoTo(to, 1.0)); return true; }
        if (t[0] < 12) return true;
        boolean out = c.getY() >= o.getY() - 0.1 && c.onGround();
        if (!out && t[0] - 10 < 400) { if (c.tasks.isEmpty() && c.currentTask == null && t[0] % 40 == 0) c.tasks.add(new Task.GoTo(to, 1.0)); return true; }
        String no = first("no way to " + to.toShortString()); BlockPos at = c.blockPosition();
        clean(c, h, level, mock, mobs);
        check(out, "boxed in a pit 3 deep with 10 snow blocks and 10 hay bales: not out in 20 s (at " + at.toShortString() + "; " + no + ")");
        pass(stage, t, "out of the pit in " + (t[0] - 10) + " ticks on his snow and hay");
        return true;
    }

    /**
     * Stage 2805 (rr-audit 02:40:44: "the guild message was in chat earlier with the coords" -> "i dont see the guild coords in my chat
     * log"; Tale of Kingdoms sends each player "The Guild lies at X: .., Z: .., .. blocks from you" as a system message): a system
     * message to him lands in what he remembers of the talk with them.
     */
    private static boolean st2805(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.setTarget(mock[0]); return true; }
        if (t[0] == 5) { c.sendSystemMessage(net.minecraft.network.chat.Component.literal("The Guild lies at X: -240, Z: -496, 680 blocks from you. Seek it out, and sign the contract with the Guild Master!")); return true; }
        if (t[0] < 10) return true;
        String mem = com.claudemod.context.PlayerProfile.loadText(mock[0], "memory");
        check(mem.contains("Z: -496"), "the mod's message to him (the guild's spot) isn't in what he remembers of the talk: " + (mem.length() > 300 ? mem.substring(mem.length() - 300) : mem));
        pass(stage, t, "the guild message on his record of the talk");
        return true;
    }

    /**
     * Stage 2806 (rr-audit 02:29:45: "used an empty hand on the brown bed at 96, 68, 172: it took the click and nothing changed that I can
     * see ... on any spot of it I tried": the game's refusal goes to a player's action bar, his fake client dropped it): night, a bed 2
     * off, a zombie 6 off behind a wall (the game: "You may not rest now; there are monsters nearby"). His click on the bed says what the game said.
     */
    private static boolean s06Started; private static int s06Click = -1;
    private static boolean st2806(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(42000, 140, 40000), head = o.offset(0, 0, 3);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); s06Started = false; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) {
            pad(level, o, 16, 20); bed(level, o.offset(0, 0, 2), Direction.SOUTH, Blocks.BROWN_BED);
            for (int z = -1; z <= 5; z++) for (int y = 0; y <= 2; y++) level.setBlock(o.offset(4, y, z), Blocks.STONE.defaultBlockState(), 3);
            start(c, level, o, 0f); level.setDayTime(6000);
            return true;
        }
        if (t[0] == 8) { var zb = EntityType.ZOMBIE.create(level); zb.moveTo(o.getX() + 6.5, o.getY(), o.getZ() + 2.5, 0, 0); zb.setNoAi(true); zb.setSilent(true); zb.setPersistenceRequired(); level.addFreshEntity(zb); mobs.add(zb); s06Click = -1; return true; }
        if (t[0] < 10) return true;
        if (s06Click < 0) { boolean near = !level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(head).inflate(8, 5, 8)).isEmpty(); // (its chunk's entities load a few ticks behind its blocks)
            if (near && !c.isSleeping()) { level.setDayTime(18000); said.clear(); c.tasks.add(new Task.Use(head, null, null, 1)); s06Click = t[0]; return true; } // (night falls with the click: his own night rule's walk to bed is not what's asked)
            if (t[0] < 200) return true;
            clean(c, h, level, mock, mobs); check(false, "setup: the zombie by the bed " + (near ? "there" : "not found") + ", him " + (c.isSleeping() ? "asleep already" : "up")); }
        if (t[0] < s06Click + 2) return true;
        if (c.currentTask instanceof Task.Use || c.tasks.stream().anyMatch(x -> x instanceof Task.Use)) { s06Started = true; if (t[0] - s06Click < 300) return true; }
        String line = null; for (String m : said) if (m.startsWith("[Claude hands]") && m.contains("bed") && (m.contains("used ") || m.contains("failed"))) line = m;
        clean(c, h, level, mock, mobs);
        if (line == null) { StringBuilder hl = new StringBuilder(); for (String m : said) if (m.startsWith("[Claude hands]") || m.startsWith("[Claude life]") || m.startsWith("[Claude walk]")) hl.append(m.length() > 160 ? m.substring(0, 160) : m).append(" | "); check(false, "setup: no result of the click on the bed (" + s06Started + "): " + (hl.length() > 1500 ? hl.substring(0, 1500) : hl)); }
        check(line.contains("monsters") || line.contains("rest"), "the click on the bed the game turned down for a monster near: the game's word not in what he made of it: " + line);
        pass(stage, t, line);
        return true;
    }

    /**
     * Stage 2807 (rr-audit 02:30:2x, after the Opus think "about 12 beds unchecked, find one": "obtain bed" -> "failed: no such item
     * 'bed'", beds are only by colour): 3 white wool, 3 planks and a table on him, "obtain bed". A white bed in his pack in 20 s.
     */
    private static boolean st2807(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(4, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); return true; }
        if (t[0] == 5) { ClaudeBodyTest.hStart(c, h, level, mock, o); c.getInventory().add(new ItemStack(Items.WHITE_WOOL, 3)); c.getInventory().add(new ItemStack(Items.OAK_PLANKS, 3)); c.getInventory().add(new ItemStack(Items.CRAFTING_TABLE)); return true; }
        if (t[0] == 10) { said.clear(); c.setTarget(mock[0]); com.claudemod.director.ClaudeLife.command(c, mock[0], steps("obtain", "bed", 1, "near_you"), "make a bed", "replace"); return true; }
        if (t[0] < 12) return true;
        int beds = c.getInventory().countItem(Items.WHITE_BED); String no = first("no such item 'bed'");
        if (beds == 0 && no == null && t[0] - 10 < 400) return true;
        String res = first("[Claude skill] obtain");
        ClaudeBodyTest.hEnd(c, level, o); c.setTarget(mock[0]);
        check(no == null, "\"obtain bed\" read as no item: " + no);
        check(beds > 0, "\"obtain bed\" with 3 white wool, 3 planks and a table: no bed in 20 s (" + res + ")");
        pass(stage, t, "a white bed made for \"obtain bed\"");
        return true;
    }

    /**
     * Stage 2808 (rr-audit 02:47:19-02:47:24: "hurry up" -> "ok, moving now, zombies out here but going", the same second "their order in
     * the night ... held for first light in his cover, ~236 s", the hold's own line skipped as said before; 40 s on still in his cover):
     * in his covered hole at night, their order held once already and said, their "now" since cleared it (live 02:45:17), then "hurry up"
     * held again. What he says isn't "moving now" while he holds.
     */
    private static int s08In = -1; private static String s08A, s08B;
    private static com.google.gson.JsonObject goReply(BlockPos to) {
        var r = new com.google.gson.JsonObject(); r.addProperty("action", "none"); r.addProperty("plan_change", "replace"); r.addProperty("new_goal", "");
        r.add("steps", steps("go_to", to.getX() + " " + to.getY() + " " + to.getZ(), 0, "exact")); r.add("standing", new com.google.gson.JsonArray()); return r;
    }
    private static boolean st2808(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos at = h.absolutePos(new BlockPos(8, 2, 8)), far = h.absolutePos(new BlockPos(8, 2, 200));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(48))) m.discard(); s08In = -1; s08A = s08B = null; return true; }
        if (t[0] == 10) {
            for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) { for (int yy = -4; yy <= -2; yy++) h.setBlock(new BlockPos(x, yy, z), Blocks.STONE); for (int yy = -1; yy <= 1; yy++) h.setBlock(new BlockPos(x, yy, z), Blocks.DIRT); for (int yy = 2; yy <= 13; yy++) h.setBlock(new BlockPos(x, yy, z), Blocks.AIR); }
            level.setDayTime(18000); c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.BREAD, 6)); c.setHealth(20);
            c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); mock[0].teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 6.5); c.setTarget(mock[0]);
            com.claudemod.director.ClaudeLife.command(c, mock[0], steps("shelter", "", 1, "near_you"), "it's night, get under cover", "replace");
            return true;
        }
        if (t[0] < 12) return true;
        BlockPos f = c.blockPosition(); boolean lid = !level.getBlockState(f.above(2)).getCollisionShape(level, f.above(2)).isEmpty(), in = f.getY() <= at.getY() - 2 && lid;
        if (s08In < 0) { if (in && c.holdingNight()) s08In = t[0]; else check(t[0] - 12 < 400, "setup: not holding in a covered hole 20 s on (" + c.currentTask + " " + c.tasks + ")"); return true; }
        if (t[0] == s08In + 20) { s08A = com.claudemod.llm.ChatListener.handle(mock[0], goReply(far), "on it, heading to the guild coords now", "get to those coords"); return true; }
        if (t[0] == s08In + 40) { c.attempts.counters.remove("nightOrder"); s08B = com.claudemod.llm.ChatListener.handle(mock[0], goReply(far), "ok, moving now, zombies out here but going", "hurry up"); return true; } // (their "now" between, live 02:45:17, cleared the first ask's mark)
        if (t[0] < s08In + 80) return true;
        boolean still = c.holdingNight() && c.blockPosition().getY() <= at.getY() - 2;
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; level.setDayTime(6000); c.commandActive = false; c.playerGoal = ""; c.goal = "";
        check(still, "setup: their asks took him out of his cover (" + c.blockPosition().toShortString() + ")");
        check(s08B == null || !s08B.toLowerCase().matches("(?s).*\\b(moving|going|heading|on my way|climbing out)\\b.*"), "held in his cover till first light, he told them he's moving: \"" + s08B + "\" (first ask: \"" + s08A + "\")");
        pass(stage, t, "held: \"" + s08A + "\", then \"" + s08B + "\"");
        return true;
    }

    /**
     * Stage 2809 (rr-audit 02:29:37-02:29:53: "[Claude decide] kit.food (263 food points short of the trip ...)" every 2 s, "[Claude
     * conflict] 3 times in 3 s", the pick the same each time and only its prices moving as he moved): short of food, a cow 20 off, the
     * kit's food asked, him 3 nearer, asked again 2.5 s on. One kit.food line: the choice didn't change.
     */
    private static int s09Ask = -1;
    private static boolean st2809(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(42400, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) { pad(level, o, 24, 10); start(c, level, o, -90f); var cow = EntityType.COW.create(level); cow.moveTo(o.getX() + 20.5, o.getY(), o.getZ() + 0.5, 0, 0); cow.setNoAi(true); cow.setPersistenceRequired(); level.addFreshEntity(cow); mobs.add(cow); level.setDayTime(6000); return true; }
        if (t[0] < 10) return true;
        if (s09Ask < 0) { boolean cow = !level.getEntitiesOfClass(net.minecraft.world.entity.animal.Cow.class, new net.minecraft.world.phys.AABB(o).inflate(30)).isEmpty(); // (its chunk's entities load a few ticks behind its blocks)
            if (cow) { com.claudemod.director.Kit.forgetFoodAsk(c); said.clear(); com.claudemod.director.Kit.foodAsk(c); s09Ask = t[0]; } else if (t[0] > 200) { clean(c, h, level, mock, mobs); check(false, "setup: the cow never loaded"); }
            return true; }
        if (t[0] == s09Ask + 2) { c.teleportTo(level, o.getX() + 3.5, o.getY(), o.getZ() + 0.5, -90f, 0f); return true; }
        if (t[0] == s09Ask + 50) { com.claudemod.director.Kit.foodAsk(c); return true; }
        if (t[0] < s09Ask + 52) return true;
        s09Ask = -1;
        long n = count("[Claude decide] kit.food"); String a = first("[Claude decide] kit.food");
        clean(c, h, level, mock, mobs);
        check(a != null, "setup: no kit.food line (not short of food?)");
        check(n == 1, "the kit's food said " + n + " times in 2.5 s with the same pick, only its prices moved: " + a);
        pass(stage, t, "one kit.food line: " + a);
        return true;
    }

    /**
     * Stage 2810 (rr-audit 02:30:13: "sleep keeps failing: no bed to sleep in: the free bed at 98, 68, 171: someone's in it; the free bed at
     * 52, 67, 132: a stronghold within 5 (seen or heard), and none in my pack (a bed is 3 wool + 3 planks) (2 times in 14 s, ...", the
     * skill's raw result in chat): the same failure over and over. What he tells them is the gist in a player's words, not the list.
     */
    private static boolean st2810(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.Watchdog.reset(c); c.setTarget(mock[0]); return true; }
        if (t[0] == 5) { said.clear(); var st = new com.claudemod.entity.life.Skills.Step("sleep", "", 1);
            for (int i = 0; i < 9; i++) com.claudemod.entity.life.Watchdog.skillRan(c, st, "failed: no bed to sleep in: the free bed at 98, 68, 171: someone's in it; the free bed at 52, 67, 132: a stronghold within 5 (seen or heard), and none in my pack (a bed is 3 wool + 3 planks)");
            return true; }
        if (t[0] < 8) return true;
        String line = null; for (String m : said) if (m.startsWith("[Claude watchdog] telling them") && m.contains("keeps failing")) line = m;
        com.claudemod.entity.life.Watchdog.reset(c); c.skillQueue.clear(); c.failCount.clear();
        check(line != null, "setup: nothing told them after 9 failures of the same sleep");
        check(!line.contains("98, 68, 171") && !line.contains("stronghold"), "the skill's raw result told them: " + line);
        check(line.contains(" times in "), "the line lost its count: " + line);
        pass(stage, t, line);
        return true;
    }

    /**
     * Stage 2811 (rr-audit 02:29:37: "go to sleep claude" -> "ok, turning in. bed's right here by me", the same second "sleep -> failed:
     * no bed to sleep in: the free bed at 98, 68, 171: someone's in it; ..."; REVIEW "the chat claim does not match what the log shows"):
     * night, the only bed by him a player asleep in it. His answer to "go to sleep" claims no bed by him.
     */
    private static boolean st2811(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(42800, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] < 5) return true;
        noMonsters(level, o);
        if (t[0] == 5) { pad(level, o, 16, 20); bed(level, o.offset(0, 0, 2), Direction.SOUTH, Blocks.BROWN_BED); start(c, level, o, 0f); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 3.5, 0f, 0f); level.setDayTime(6000); return true; }
        if (t[0] == 8) { level.setDayTime(18000); mock[0].startSleeping(o.offset(0, 0, 3)); c.setTarget(mock[0]); return true; }
        if (t[0] == 10) { var r = new com.google.gson.JsonObject(); r.addProperty("action", "none"); r.addProperty("plan_change", "replace"); r.addProperty("new_goal", ""); r.add("steps", steps("sleep", "", 1, "near_you")); r.add("standing", new com.google.gson.JsonArray());
            String line = com.claudemod.llm.ChatListener.handle(mock[0], r, "ok, turning in. bed's right here by me", "go to sleep claude");
            clean(c, h, level, mock, mobs);
            check(line == null || !line.toLowerCase().contains("bed's right here"), "the only bed by him has a player in it, and he said: \"" + line + "\"");
            pass(stage, t, "said: \"" + line + "\""); return true; }
        return true;
    }

    /**
     * Stage 2812 (Day to Day 12-20 on plainBlock: his standing rules hold, rock weighed far above wood, logs never scaffold, a block by
     * what it's worth to him): a box 4 deep with 2 cobblestone, 10 oak logs, 10 hay bales and 10 snow blocks on him. Out on his cobble,
     * then snow (the cheapest plain block); no log, plank or hay under him, his logs and hay all still on him.
     */
    private static BlockPos s12Col;
    private static boolean st2812(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(43200, 140, 40000), to = o.offset(5, 0, 0);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) {
            pad(level, o, 16, 20);
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = -5; y <= -1; y++) level.setBlock(o.offset(x, y, z), Blocks.OBSIDIAN.defaultBlockState(), 3);
            for (int y = -4; y <= -1; y++) level.setBlock(o.offset(0, y, 0), Blocks.AIR.defaultBlockState(), 3);
            start(c, level, o.offset(0, -4, 0), -90f); s12Col = o;
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.COBBLESTONE, 2), new ItemStack(Items.OAK_LOG, 10), new ItemStack(Items.HAY_BLOCK, 10), new ItemStack(Items.SNOW_BLOCK, 10)}) c.getInventory().add(x);
            mock[0].teleportTo(level, to.getX() + 1.5, to.getY(), to.getZ() + 0.5, 0f, 0f); level.setDayTime(6000);
            return true;
        }
        if (t[0] == 10) { said.clear(); c.tasks.add(new Task.GoTo(to, 1.0)); return true; }
        if (t[0] < 12) return true;
        boolean out = c.getY() >= o.getY() - 0.1 && c.onGround();
        if (!out && t[0] - 10 < 400) { if (c.tasks.isEmpty() && c.currentTask == null && t[0] % 40 == 0) c.tasks.add(new Task.GoTo(to, 1.0)); return true; }
        java.util.List<String> under = new java.util.ArrayList<>(); for (int y = -4; y <= -1; y++) under.add(level.getBlockState(o.offset(0, y, 0)).getBlock().getName().getString());
        int logs = c.getInventory().countItem(Items.OAK_LOG), hay = c.getInventory().countItem(Items.HAY_BLOCK), planks = c.getInventory().countItem(Items.OAK_PLANKS);
        boolean wood = under.stream().anyMatch(n -> n.contains("Log") || n.contains("Planks")), hayUnder = under.stream().anyMatch(n -> n.contains("Hay"));
        clean(c, h, level, mock, mobs);
        check(out, "boxed in with 2 cobblestone, 10 logs, 10 hay and 10 snow: not out in 20 s (the pit: " + under + ")");
        check(!wood && logs == 10 && planks == 0, "wood under him on the way out (the pit " + under + ", logs on him " + logs + ", planks " + planks + ")");
        check(!hayUnder && hay == 10, "hay put down while he had snow (the pit " + under + ", hay on him " + hay + ")");
        check(under.get(0).contains("Cobblestone") && under.get(1).contains("Cobblestone") && under.get(2).contains("Snow"), "not his cobble first, then snow: the pit bottom up " + under);
        pass(stage, t, "out on " + under + ", logs and hay kept");
        return true;
    }

    // ---- another mod's mobs, known by their cards and what he sees them do (MobCard, Bestiary) ----
    /** A mod mob of the stand-in mod at x + 16 from o, after him (its own spawn; it keeps its target as a real one would). */
    private static net.minecraft.world.entity.Mob modMob(ServerLevel level, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type, BlockPos o, int dz, ClaudeEntity c) {
        var m = type.create(level); m.moveTo(o.getX() + 16.5, o.getY(), o.getZ() + dz + 0.5, 90f, 0f); m.setPersistenceRequired(); m.setTarget(c); level.addFreshEntity(m); mobs.add(m); return m;
    }
    private static void stoneArena(ServerLevel level, BlockPos o) {
        pad(level, o, 24, 12); for (int x = -24; x <= 24; x++) for (int z = -24; z <= 24; z++) level.setBlock(o.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2 | 16);
        noMonsters(level, o); level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(false, level.getServer()); // (its fireballs set no fires on the ground: the hits are the test)
    }

    /**
     * Stage 2813 (rr-audit 05:00:44-05:10 12-20, 13 deaths "fireballed by Frost": he stood on the snow over a house roof, the Frost 4-5
     * below and 17 off; "the Frost is 5 below with no way down on foot: leaving it", his runs priced "~0 HP getting away" from it,
     * then "hit by a Frost that isn't on him (16 blocks off): healing up, not running". WorkGoal.shoots knew skeletons, crossbows and
     * tridents; a mod mob's own fireball was no shot). A stand-in mod's caster, no bow in hand, its card's ranged goal its only tell,
     * fires from below at him 5 up on a platform with no stairs, in a stone kit. A shooter to him: never "healing up" in its fire;
     * at most 2 of its shots land and his health never goes to 10 (he answers the first: cover, its sight broken, or the walk to it);
     * alive at 30 s, and it dead or him out of its sight.
     */
    private static java.util.UUID s13Mob; private static int s13T; private static float s13Min;
    private static boolean st2813(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(43800, 140, 40000), top = o.offset(3, 5, 0); // (near its edge on the caster's side: from 13 off its shots clear the edge, as the Frost's reached him)
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); com.claudemod.entity.life.Bestiary.forgetForTest(); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) {
            stoneArena(level, o); for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) level.setBlock(o.offset(x, 4, z), Blocks.STONE.defaultBlockState(), 2 | 16); // (the roof he stood on: 5 up, no way down but a drop)
            start(c, level, top, -90f);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.STONE_SWORD), new ItemStack(Items.COBBLESTONE, 16), new ItemStack(Items.BREAD, 8)}) c.getInventory().add(x);
            mock[0].teleportTo(level, o.getX() - 30.5, o.getY(), o.getZ() + 0.5, 0f, 0f); level.setDayTime(6000);
            return true;
        }
        if (t[0] == 10) { said.clear(); s13Mob = modMob(level, OtherMod.FROST_CASTER.get(), o, 0, c).getUUID(); s13T = t[0]; s13Min = 20; return true; }
        if (t[0] < 12) return true;
        s13Min = Math.min(s13Min, c.getHealth());
        var m = level.getEntity(s13Mob) instanceof net.minecraft.world.entity.Mob mm ? mm : null; boolean dead = m == null || !m.isAlive();
        if (c.isAlive() && !dead && t[0] - s13T < 600) return true;
        if (c.isAlive() && dead && t[0] - s13T < 100) return true; // (a few seconds past its death: any late line comes in)
        String heal = first("healing up, not running"), priced = first("[Claude decide] fight.flee"), card = first("[Claude card] read othermod:frost_caster"), shot = first("[Claude bestiary]");
        boolean alive = c.isAlive(), seen = m != null && m.isAlive() && m.hasLineOfSight(c); float hp = c.getHealth(); long shots = count("damage from fireball (entity.othermod.frost_caster"), idle = count("not fighting it: doing nothing");
        String where = m == null ? "gone" : String.format("%.1f off, health %.0f, sees him %b; him at %s", m.distanceTo(c), m.getHealth(), seen, c.blockPosition().toShortString());
        level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(true, level.getServer()); clean(c, h, level, mock, mobs);
        check(heal == null, "healed in the caster's fire as if it weren't on him: " + heal);
        check(alive, "died to the caster's shots in " + (t[0] - s13T) / 20 + " s (its card: " + card + "; " + priced + ")");
        check(shots <= 2 && s13Min > 10, "stood in the caster's fire: " + shots + " of its shots on him, his health down to " + (int) s13Min + ", " + idle + " \"not fighting it: doing nothing\" (live: \"5 below with no way down on foot: leaving it\", hit after hit; " + priced + ")");
        check(dead || !seen, "the caster alive and still shooting at him at 30 s (" + where + "; " + priced + ")");
        pass(stage, t, "a shooter by its card: " + (dead ? "killed it" : "out of its sight") + ", " + shots + " of its shots on him, lowest health " + (int) s13Min + ", health " + (int) hp + " at " + (t[0] - s13T) / 20 + " s; " + (priced == null ? "no fight.flee line" : priced.substring(priced.indexOf("health"))) + "; " + shot);
        return true;
    }

    /**
     * Stage 2814 (rr-audit 04:30:57-04:31:01 12-20: a Glacon 16 off at 11.8 b/s, hits for 7; armor 0, a stone sword; "fight ~918 s (7
     * swings, ~17 HP of hits); run ~1430 s": fight, a second Glacon in, dead in 4 s: the armed hit rate a vanilla walker's, 0.28 a
     * second, where it landed ~0.6). The user 12-20: "a player would avoid divinerpg mobs early game and only engage when theyre
     * geared up because they're really tanky and do a lot of damage" - by their stats, never by the mod's name. Two of a stand-in
     * mod's biters with the Glacon's numbers (35 health, hits for 7, 11.7 b/s), twice:
     * 1. stone sword, no armor, the two after him 8 off and held still (the price alone): his fight price on them breaks off;
     * 2. a diamond sword, a shield and diamond armor, the same two coming at him from 16 off: priced as a fight, and he wins it alive.
     * The price's terms (time to kill, its damage a second through his armor, its pace to his) are on its line.
     */
    private static int s14T, s14Phase; private static String s14Stone;
    private static void s14Kit(ClaudeEntity c, ServerLevel level, BlockPos o, boolean geared) {
        stoneArena(level, o); start(c, level, o, -90f); c.clearFire(); c.setTicksFrozen(0);
        if (!geared) { for (ItemStack x : new ItemStack[] {new ItemStack(Items.STONE_SWORD), new ItemStack(Items.BREAD, 5)}) c.getInventory().add(x); return; }
        c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.BREAD, 5));
        c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
        c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
    }
    private static boolean st2814(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(44400, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); com.claudemod.entity.life.Bestiary.forgetForTest(); s14Phase = 0; s14Stone = null; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) { s14Kit(c, level, o, false); mock[0].teleportTo(level, o.getX() - 30.5, o.getY(), o.getZ() + 0.5, 0f, 0f); level.setDayTime(6000); return true; }
        if (t[0] == 10) { said.clear(); for (int dz : new int[] {-1, 1}) { var b = OtherMod.ICE_BRUTE.get().create(level); b.moveTo(o.getX() + 8.5, o.getY(), o.getZ() + dz + 0.5, 90f, 0f); b.setNoAi(true); b.setPersistenceRequired(); level.addFreshEntity(b); b.setTarget(c); mobs.add(b); } return true; } // (after him, frozen: the live charge held still for the price)
        if (s14Phase == 0) {
            if (t[0] < 30) return true; // (in his sight a second: known to him, as a player looks before he decides)
            var b = mobs.get(0); String off = c.work == null ? "no work goal" : c.work.breaksOff(b); String odds = c.work == null ? "" : c.work.lastFightOdds(), card = first("[Claude card] read othermod:ice_brute");
            s14Stone = (off == null ? "fight: " : "keeps off: ") + odds;
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2814 stone kit, two biters 8 off: {}", s14Stone);
            if (off == null) { level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(true, level.getServer()); clean(c, h, level, mock, mobs); }
            check(off != null, "stone sword, no armor: two 35-health 7-a-hit biters priced as a fight (" + odds + "; its card: " + card + ")");
            for (var e : mobs) e.discard(); mobs.clear(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.urgentAttacker = null;
            s14Kit(c, level, o, true); s14Phase = 1; s14T = t[0] + 20; return true;
        }
        if (t[0] == s14T) { said.clear(); modMob(level, OtherMod.ICE_BRUTE.get(), o, -1, c); modMob(level, OtherMod.ICE_BRUTE.get(), o, 1, c); return true; }
        if (t[0] < s14T + 2) return true;
        boolean bothDead = mobs.stream().noneMatch(e -> e.isAlive());
        if (c.isAlive() && !bothDead && t[0] - s14T < 600) return true;
        String pick = first("[Claude decide] fight.flee"); boolean alive = c.isAlive(); float hp = c.getHealth();
        String them = String.join(", ", mobs.stream().map(e -> e instanceof net.minecraft.world.entity.LivingEntity l ? String.format("%.0f HP %.1f off", l.getHealth(), l.distanceTo(c)) : "?").toList());
        level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(true, level.getServer()); clean(c, h, level, mock, mobs);
        check(pick != null && pick.endsWith(": fight (Decide.choose)"), "geared (diamond sword, shield, diamond armor): the same two biters not priced as a fight: " + pick);
        check(alive, "geared: died to the two biters in " + (t[0] - s14T) / 20 + " s: " + pick);
        check(bothDead, "geared: the two biters not killed in 30 s (them " + them + ", health " + (int) hp + ")");
        pass(stage, t, "stone kit " + s14Stone + " | geared: fought and won in " + (t[0] - s14T) / 20 + " s, health " + (int) hp + "; " + pick.substring(pick.indexOf("fight ~")));
        return true;
    }

    /**
     * Stage 2815 (the user 12-20: "he should know what mods are in the game"; a pack's locks "learned from the game's refusals ... never
     * from one pack's scripts"): the mod roster and a lock, read off the game. The stand-in mod is in look_up's mod list with what it
     * adds and in his planner's (cached) system prompt; look_up othermod names its mobs; its era_core, used on a stone before its time,
     * gets the game's "You haven't reached the age of cores yet" on his action bar, and look_up othermod:era_core says so after.
     */
    private static boolean st2815(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(45000, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) { pad(level, o, 6, 6); level.setBlock(o.offset(2, 0, 0), Blocks.STONE.defaultBlockState(), 3); start(c, level, o, -90f); c.getInventory().add(new ItemStack(OtherMod.ERA_CORE.get())); mock[0].teleportTo(level, o.getX() - 10.5, o.getY(), o.getZ() + 0.5, 0f, 0f); level.setDayTime(6000); return true; }
        if (t[0] == 10) { said.clear(); c.hold(s -> s.is(OtherMod.ERA_CORE.get())); return true; }
        if (t[0] == 12) { c.useOn(o.offset(2, 0, 0), Direction.UP, false); return true; }
        if (t[0] < 16) return true;
        String mods = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "look_up", "mods", 1), mod = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "look_up", "othermod", 1),
            core = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "look_up", "othermod:era_core", 1), sys = com.claudemod.llm.Persona.systemPrompt("Steve");
        int at = sys.indexOf("MODS IN THIS GAME"); String inSys = at < 0 ? "none" : sys.substring(at, Math.min(sys.length(), at + 400));
        clean(c, h, level, mock, mobs);
        check(mods != null && mods.contains("othermod") && mods.contains(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.keySet().stream().filter(k -> k.getNamespace().equals("othermod")).count() + " mobs"), "look_up mods: the stand-in mod and its mobs, counted, not in it: " + mods);
        check(mod != null && mod.contains("frost_caster") && mod.contains("ice_brute"), "look_up othermod: its mobs not named: " + mod);
        check(at >= 0 && inSys.contains("othermod"), "the planner's system prompt has no mod roster with the stand-in mod: " + inSys);
        check(core != null && core.contains("haven't reached the age of cores"), "look_up othermod:era_core: the game's refusal of its use not on its card: " + core + " (heard: " + first("[Claude refusal]") + ")");
        pass(stage, t, "roster in look_up and the system prompt (" + mods.length() + " chars), the mod's card: " + mod.substring(0, Math.min(160, mod.length())) + "; the lock on its card: " + core.substring(core.indexOf("The game's answer")));
        return true;
    }

    /**
     * Stage 2816 (rr-audit 12-20 17:26:58-17:27:14 and 17:31:04-24, mod-knowledge 9cc34912, his kit an iron sword, no armor, planks
     * and dirt): the Glacon squared up to 2 up and 12 off ("the Glacon is 2 up, 12 off"), the fight priced with no tower (its height
     * then: towerSafe), the fight on foot queued; from there doAttack priced every tick and its "tower ~10-15 s" over "fight ~219 s"
     * only answered "don't run": 9 and 14 flips a fight, no tower put up, 20 -> 5 and 20 -> 3 on foot. A biter of another mod comes
     * down a 2-high rise at him: the tower its price picks is the tower he puts up.
     */
    private static boolean st2816(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(45600, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); com.claudemod.entity.life.Bestiary.forgetForTest(); s16Low = 20; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) {
            stoneArena(level, o); start(c, level, o, -90f); c.clearFire(); c.setTicksFrozen(0);
            for (int x = 9; x <= 20; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y <= (x == 9 ? 0 : 1); y++) level.setBlock(o.offset(x, y, z), Blocks.STONE.defaultBlockState(), 2 | 16); // (a rise 2 up from x 10, a step at x 9)
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.SPRUCE_PLANKS, 11), new ItemStack(Items.DIRT, 11), new ItemStack(Items.BREAD, 6)}) c.getInventory().add(x);
            mock[0].teleportTo(level, o.getX() - 30.5, o.getY(), o.getZ() + 0.5, 0f, 0f); level.setDayTime(6000); return true;
        }
        if (t[0] == 30) { said.clear(); var b = OtherMod.ICE_IMP.get().create(level); b.moveTo(o.getX() + 16.5, o.getY() + 2, o.getZ() + 0.5, 90f, 0f); b.setPersistenceRequired(); level.addFreshEntity(b); b.setTarget(c); mobs.add(b); return true; }
        if (t[0] < 32) return true;
        s16Low = Math.min(s16Low, c.getHealth());
        boolean dead = mobs.stream().noneMatch(e -> e.isAlive());
        if (c.isAlive() && !dead && t[0] < 30 + 20 * 40) return true;
        String pick = first("[Claude decide] fight.flee"), up = first("up a tower"), fight = first("[Claude combat] fight #"); boolean alive = c.isAlive(); int secs = (t[0] - 30) / 20; float low = s16Low;
        String them = String.join(", ", mobs.stream().map(e -> e instanceof net.minecraft.world.entity.LivingEntity l ? String.format("%.0f HP %.1f off", l.getHealth(), l.distanceTo(c)) : "?").toList());
        level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(true, level.getServer()); clean(c, h, level, mock, mobs);
        check(up != null, "a biter down a rise at an iron sword and no armor: its tower priced cheapest, never put up (first pick " + pick + "; fight " + fight + "; lowest health " + (int) low + ")");
        check(alive, "died to the biter in " + secs + " s: " + up + " | " + pick);
        check(dead, "the biter not killed in 40 s (it " + them + ", health " + (int) c.getHealth() + "): " + up);
        pass(stage, t, "the tower it priced put up, the biter dead in " + secs + " s, lowest health " + (int) low + "; " + up + " | first pick " + pick);
        return true;
    }
    private static float s16Low;

    /**
     * Stage 2817 (rr-audit 17:34:28 12-20, mod-knowledge 9cc34912): a Frost's shot hurt him 6.0 ("fireball") and its blast 1.43 in the
     * same tick ("explosion.player", not taken: hurt cooldown); the bestiary kept them as two shots (shotHits 2, shotDmg 7.43) and the
     * next fight.flee priced "its 2.9 a shot" on Easy against the 4.0 the shot took. The same two hurts from one shot of the stand-in
     * caster, through his own hurt: one shot of 6 on his record.
     */
    private static boolean st2817(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(46200, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); com.claudemod.entity.life.Bestiary.forgetForTest(); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) {
            stoneArena(level, o); start(c, level, o, -90f); mock[0].teleportTo(level, o.getX() - 30.5, o.getY(), o.getZ() + 0.5, 0f, 0f); level.setDayTime(6000);
            var f = OtherMod.FROST_CASTER.get().create(level); f.moveTo(o.getX() + 12.5, o.getY(), o.getZ() + 0.5, 90f, 0f); f.setNoAi(true); f.setPersistenceRequired(); level.addFreshEntity(f); mobs.add(f); return true;
        }
        if (t[0] == 30) { var f = (net.minecraft.world.entity.Mob) mobs.get(0); var fb = new net.minecraft.world.entity.projectile.SmallFireball(level, f, new net.minecraft.world.phys.Vec3(-1, 0, 0));
            s17Hp = c.getHealth(); c.hurt(level.damageSources().fireball(fb, f), 6f); s17Hit = s17Hp - c.getHealth(); c.hurt(level.damageSources().explosion(fb, f), 1.43f); return true; } // (as the live log had them: the shot, then its blast inside his hurt cooldown)
        if (t[0] < 32) return true;
        double shot = com.claudemod.entity.life.Bestiary.shotHp(c, OtherMod.FROST_CASTER.get(), -1); String line = com.claudemod.entity.life.Bestiary.line(c, OtherMod.FROST_CASTER.get()); float hit = s17Hit;
        clean(c, h, level, mock, mobs);
        check(hit > 5.9f, "the stand-in's shot did not hurt him 6 (took " + hit + " of " + s17Hp + ")");
        check(Math.abs(shot - 6) < 0.01, "one shot (its hit 6, its blast 1.43 not taken) on his record as a mean shot of " + String.format(java.util.Locale.ROOT, "%.2f", shot) + ": " + line);
        pass(stage, t, "one shot and its blast on his record as one shot of " + String.format(java.util.Locale.ROOT, "%.1f", shot) + ": " + line);
        return true;
    }
    private static float s17Hp, s17Hit;

    /**
     * Stage 2818 (D2D 12-20, from rr-audit 17:27: a Glacon fight priced ~10 HP of hits on his record's mean took 18, 20 -> 5; "a player
     * prices the bad case when it can kill him"): his fights with a kind spread as his record has them (CombatLog.spreadK), not as a
     * steady rate. The same zombie, iron sword, no armor, two records of the same mean (40 fights, 1 hit on him each 8 of his): one
     * steady (1 in every fight), one wide (none in 30, 4 in 10). At 20 HP both fight; going down in health, the wide one turns to
     * the run at least 2 HP sooner (his bare fights in Worlds 16-21 spread 2-3.7x a steady rate's).
     */
    private static boolean st2818(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(46800, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) { stoneArena(level, o); start(c, level, o, -90f); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.BREAD, 5)); mock[0].teleportTo(level, o.getX() - 30.5, o.getY(), o.getZ() + 0.5, 0f, 0f); level.setDayTime(6000); return true; }
        if (t[0] == 10) { var z = EntityType.ZOMBIE.create(level); z.moveTo(o.getX() + 6.5, o.getY(), o.getZ() + 0.5, 90f, 0f); z.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET)); z.setNoAi(true); z.setPersistenceRequired(); level.addFreshEntity(z); z.setTarget(c); mobs.add(z); return true; } // (a helmet: no burning in the sun to price)
        if (t[0] < 30) return true; // (in his sight a second: known to him)
        var z = mobs.get(0); int[][] steady = new int[40][], wide = new int[40][]; for (int i = 0; i < 40; i++) { steady[i] = new int[] {1, 8}; wide[i] = new int[] {i < 30 ? 0 : 4, 8}; }
        int[] turn = new int[2]; String[] at20 = new String[2], atTurn = new String[2], at10 = new String[2];
        for (int r = 0; r < 2; r++) { com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); com.claudemod.entity.life.CombatLog.fightsForTest(c, "zombie|bare", r == 0 ? steady : wide);
            for (int hp = 20; hp >= 2; hp--) { c.setHealth(hp); z.moveTo(c.getX() + 6, c.getY(), c.getZ(), 90f, 0f); String odds = c.work.fleeOddsForTest(z); /* (6 off every time: he walks meanwhile) */ if (hp == 20) at20[r] = odds; if (hp == 10) at10[r] = odds; if (odds.startsWith("run") && turn[r] == 0) { turn[r] = hp; atTurn[r] = odds; } } }
        c.setHealth(20); com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); z.discard(); mobs.clear();
        c.getInventory().clearContent(); var b = OtherMod.ICE_BRUTE.get().create(level); b.moveTo(o.getX() + 8.5, o.getY(), o.getZ() + 0.5, 90f, 0f); b.setNoAi(true); b.setPersistenceRequired(); level.addFreshEntity(b); b.setTarget(c); mobs.add(b); // (D2D 12-20, rr-audit 18:06 and 18:14: a fresh respawn, nothing on him, at 20 HP, one Glacon)
        String bare = c.work.breaksOff(b), bareOdds = c.work.lastFightOdds();
        clean(c, h, level, mock, mobs);
        String said = "steady: runs from " + turn[0] + " HP (" + atTurn[0] + ") | wide: runs from " + turn[1] + " HP (" + atTurn[1] + ")";
        check(bare != null, "a fresh respawn (empty pack, 20 HP) against one 35-health 7-a-hit biter at 11.7 b/s: priced as a fight to go after: " + bareOdds);
        double f0 = s18Fight(at10[0]), f1 = s18Fight(at10[1]);
        check(at20[1] != null && at20[1].startsWith("fight"), "the wide record at 20 HP: not a fight: " + at20[1]);
        check(at10[1] != null && at10[1].startsWith("run"), "the wide record at 10 HP: still a fight: " + at10[1]);
        check(f1 >= f0 * 1.15, "the wide record's bad case not priced: its fight at 10 HP ~" + Math.round(f1) + " s against the steady record's ~" + Math.round(f0) + " (" + said + ")");
        pass(stage, t, "at 10 HP the fight ~" + Math.round(f0) + " s steady, ~" + Math.round(f1) + " s wide; " + said + " | wide at 20 HP: " + at20[1] + " | respawn kit keeps off the biter: " + bare);
        return true;
    }

    /**
     * Stage 2819 (rr-audit 17:55:10-12 12-20, mod-knowledge 9cc34912): a Frost's two fireballs in 2 s from ~17 off took him 15 -> 7;
     * its shots were priced "x 0.19/s", a skeleton's 0.33 a second x 0.59 landing, its card's RangedAttackGoal interval unread and
     * his sight of its shots at him kept nowhere. The stand-in caster (RangedAttackGoal, 40 ticks): its card reads a shot every 2 s
     * and the price takes 0.5 a second; three of its shots seen at him 10 ticks apart and the price takes his record's 2 a second.
     */
    private static boolean st2819(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(47400, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); com.claudemod.entity.life.Bestiary.forgetForTest(); s19Line = null; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) { stoneArena(level, o); start(c, level, o, -90f); c.getInventory().add(new ItemStack(Items.STONE_SWORD)); c.getInventory().add(new ItemStack(Items.BREAD, 5)); mock[0].teleportTo(level, o.getX() - 30.5, o.getY(), o.getZ() + 0.5, 0f, 0f); level.setDayTime(6000);
            var f = OtherMod.FROST_CASTER.get().create(level); f.moveTo(o.getX() + 12.5, o.getY(), o.getZ() + 0.5, 90f, 0f); f.setNoAi(true); f.setPersistenceRequired(); level.addFreshEntity(f); f.setTarget(c); mobs.add(f); return true; }
        var f = (net.minecraft.world.entity.Mob) mobs.get(0);
        if (t[0] == 30) { said.clear(); c.work.fleeOddsForTest(f); s19Line = first("[Claude decide] fight.flee"); return true; }
        if (t[0] >= 30 && t[0] <= 52) c.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, f.getEyePosition()); // (eyes on it: its shots are the ones he sees)
        if (t[0] == 31 || t[0] == 41 || t[0] == 51) { var fb = new net.minecraft.world.entity.projectile.SmallFireball(level, f, new net.minecraft.world.phys.Vec3(0, 0, 1)); fb.moveTo(f.getX(), f.getEyeY(), f.getZ() + 1); level.addFreshEntity(fb); s19Shots.add(fb); return true; } // (loosed by it with him its target, flying off sideways: seen, none landing)
        if (t[0] < 60) return true;
        said.clear(); c.work.fleeOddsForTest(f); String after = first("[Claude decide] fight.flee"); var card = com.claudemod.director.MobCard.of(f); String before = s19Line;
        for (var e : s19Shots) e.discard(); s19Shots.clear(); clean(c, h, level, mock, mobs);
        double r1 = s19Rate(before), r2 = s19Rate(after);
        check(card != null && Math.abs(card.shotEvery() - 2.0) < 0.01, "the caster's card: its RangedAttackGoal's 40 ticks not read as a shot every 2 s: " + (card == null ? "no card" : card.shotEvery() + " (" + card.line(level) + ")"));
        check(Math.abs(r1 - 0.5 * 0.59) < 0.011, "before any shot seen: its shots not priced at its card's 0.5 a second x 0.59: x " + r1 + "/s in " + before);
        check(Math.abs(r2 - 2.0 * 0.59) < 0.03, "three of its shots seen at him 10 ticks apart: not priced at 2 a second x 0.59: x " + r2 + "/s in " + after + " (" + com.claudemod.entity.life.Bestiary.line(c, OtherMod.FROST_CASTER.get()) + ")");
        pass(stage, t, String.format(java.util.Locale.ROOT, "its card a shot every %.1f s, priced x %.2f/s; after three seen 0.5 s apart x %.2f/s", card.shotEvery(), r1, r2));
        return true;
    }
    private static double s18Fight(String odds) { if (odds == null) return Double.NaN; var mt = java.util.regex.Pattern.compile("\\| fight ([0-9.]+) run").matcher(odds); return mt.find() ? Double.parseDouble(mt.group(1)) : Double.NaN; }
    private static String s19Line; private static final java.util.List<net.minecraft.world.entity.Entity> s19Shots = new java.util.ArrayList<>();
    private static double s19Rate(String line) { if (line == null) return Double.NaN; var mt = java.util.regex.Pattern.compile("a shot through his armor x ([0-9.]+)/s").matcher(line); return mt.find() ? Double.parseDouble(mt.group(1)) : Double.NaN; }

    /**
     * Stage 2820 (rr-audit 18:06:41-50 12-20, mod-knowledge 9cc34912): Glacons 6 and 12 off on open snow, "its pathfinder says it
     * reaches him, but its way ends at 35, 68, -193, 5 off him: no way to him"; left out of the fight's count ("1 more after him with
     * no way to him, left out") and "the Glacon 6 off has no way to him: no fight, nothing to run from", on him the next second, 20 -> 0.
     * The stand-in biter with a mod's own pathfinder whose way stops 5 nodes short: on his level with a clear walk to him, a way.
     */
    private static boolean st2820(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48000, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); com.claudemod.entity.life.Bestiary.forgetForTest(); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) { stoneArena(level, o); start(c, level, o, -90f); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.BREAD, 5)); mock[0].teleportTo(level, o.getX() - 30.5, o.getY(), o.getZ() + 0.5, 0f, 0f); level.setDayTime(6000); return true; }
        if (t[0] == 10) { OtherMod.IceBrute.shortPaths = true; var b = OtherMod.ICE_BRUTE.get().create(level); b.moveTo(o.getX() + 12.5, o.getY(), o.getZ() + 0.5, 90f, 0f); b.setNoAi(true); b.setPersistenceRequired(); level.addFreshEntity(b); b.setOnGround(true); b.setTarget(c); mobs.add(b); return true; } // (on its feet: a frozen mob never lands, and the game makes no path for one off the ground)
        if (t[0] < 30) return true;
        var b = (net.minecraft.world.entity.Mob) mobs.get(0); var p = b.getNavigation().createPath(c, 1); int endOff = p == null || p.getEndNode() == null ? -1 : p.getEndNode().asBlockPos().distManhattan(c.blockPosition());
        String off = c.work.breaksOff(b), odds = c.work.lastFightOdds();
        OtherMod.IceBrute.shortPaths = false; clean(c, h, level, mock, mobs);
        check(p != null && p.canReach() && endOff >= 3, "the stand-in's way not cut short (reaches " + (p != null && p.canReach()) + ", ends " + endOff + " off him)");
        check(odds != null && !odds.contains("no way to him"), "a biter 12 off on his level, its way ending " + endOff + " off him with a clear walk on: read as no way to him: " + odds);
        pass(stage, t, "its way ends " + endOff + " off him, read as a way: " + (off == null ? "fight: " : "keeps off: ") + odds);
        return true;
    }

    /**
     * Stage 2821 (rr-audit 19:11:56-19:13:18 12-20, D2D: a DivineRPG frostaya pod at 11 HP; freezing 9 s later and every 2 s after;
     * four more pods eaten while freezing, "hungry: eating now", each ~2 HP the freeze took back, frozen to death): a stand-in food
     * that freezes whoever eats it, nothing on its label. Hungry with only those on him, he eats one, his record pins the freeze on
     * it, and he eats no more of them while frozen.
     */
    private static boolean st2821(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48600, 140, 40000);
        if (t[0] == 1 || t[0] % 20 == 0) hold(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mobs.clear(); com.claudemod.entity.life.FoodLog.forgetForTest(); s21Ate = -1; s21While = 0; s21Pods = 0; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 5) return true;
        if (t[0] == 5) { stoneArena(level, o); start(c, level, o, -90f); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(OtherMod.FROST_POD.get(), 5)); c.setHealth(14); c.getFoodData().setFoodLevel(12); c.setTicksFrozen(0); mock[0].teleportTo(level, o.getX() - 30.5, o.getY(), o.getZ() + 0.5, 0f, 0f); level.setDayTime(6000); return true; }
        int pods = c.getInventory().countItem(OtherMod.FROST_POD.get());
        if (t[0] == 6) s21Pods = pods;
        if (pods < s21Pods) { if (s21Ate < 0) s21Ate = t[0]; else if (c.getTicksFrozen() > 0) s21While++; s21Pods = pods; } // (each pod eaten; the ones after the first while he is frozen)
        if (s21Ate > 0 && c.getFoodData().getFoodLevel() > 12) c.getFoodData().setFoodLevel(12); // (kept hungry: the meal is always due)
        if (c.isAlive() && t[0] < 20 * 30 && !(s21Ate > 0 && t[0] > s21Ate + 20 * 14)) return true;
        String learned = first("[Claude food]"), card = com.claudemod.entity.life.FoodLog.line(c, OtherMod.FROST_POD.get()); boolean harms = com.claudemod.entity.life.FoodLog.harms(c, OtherMod.FROST_POD.get()); int ate = s21Ate, more = s21While;
        c.setTicksFrozen(0); clean(c, h, level, mock, mobs);
        check(ate > 0, "hungry with only the stand-in pods on him: none eaten in 30 s");
        check(more == 0, more + " more pod(s) eaten while the first one's freeze was on him: " + learned + " | " + card);
        check(harms, "the freeze after the pod not on his record of it: " + learned + " | " + card);
        pass(stage, t, "one pod eaten, the freeze pinned on it, none more while frozen: " + learned + " | " + card);
        return true;
    }
    private static int s21Ate, s21While, s21Pods;
}
