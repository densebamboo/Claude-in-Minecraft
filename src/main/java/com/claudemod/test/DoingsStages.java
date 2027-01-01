package com.claudemod.test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.claudemod.body.Body;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Stages 3384-3386 (the user, 12-25, 03:15: "i looked at it, i punched it, i crouched up and down, and he just blank stared at me until i gave him a text queue", "he should be able to actually observe player behavior"): what somebody does before his eyes reaches his mind. */
final class DoingsStages {
    private DoingsStages() {}
    private static final List<String> no = new ArrayList<>(); private static ServerPlayer watcher; private static int mark, woken, dug; private static boolean crouched, swung;

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { com.claudemod.entity.life.Whereabouts.reset(c); Body.test = true; no.clear(); mark = woken = dug = 0; crouched = false; }
        try { return stage[0] == 3991 ? ways(stage, t, c, h, level, mock) : stage[0] == 3978 ? ridesOn(stage, t, c, h, level, mock) : stage[0] == 3612 ? along(stage, t, c, h, level, mock) : stage[0] == 3508 ? signs(stage, t, c, h, level, mock) : stage[0] == 3384 ? points(stage, t, c, h, level, mock) : stage[0] == 3385 ? digs(stage, t, c, h, level, mock) : stage[0] == 3495 ? rebuilds(stage, t, c, h, level, mock) : stage[0] == 3387 ? eyes(stage, t, c, h, level, mock) : stage[0] == 3388 ? walled(stage, t, c, h, level, mock) : stage[0] == 3389 ? work(stage, t, c, h, level, mock) : his(stage, t, c, h, level, mock); } catch (AssertionError e) { Body.test = false; mock[0].setShiftKeyDown(false); throw e; }
    }
    private static void put(ServerLevel level, BlockPos p, Block b) { level.setBlock(p, b.defaultBlockState(), 2); }
    /** There, and looking at that: a player's own game sends where he stands and looks each tick. */
    private static void stand(ServerPlayer p, ServerLevel level, BlockPos at, Vec3 to) {
        Vec3 d = to.subtract(Vec3.atBottomCenterOf(at).add(0, p.getEyeHeight(), 0)); float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)); p.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)))); p.setYHeadRot(yaw); p.setOnGround(true);
    }
    private static void click(ServerPlayer p, Action a, BlockPos at) { p.swing(InteractionHand.MAIN_HAND); p.gameMode.handleBlockBreakAction(at, a, Direction.UP, p.level().getMaxBuildHeight(), 0); }
    /** What he was woken with since the last of these, but for his free hands (3505): all of that in one waking. */
    private static void hears(String what, String... in) { var l = since(); if (l.stream().noneMatch(s -> Arrays.stream(in).allMatch(s::contains))) no.add(what + ": he was woken with " + l); }
    private static List<String> since() { var all = MindStages.api.heard; var l = new ArrayList<String>(); for (int i = Math.min(mark, all.size()); i < all.size(); i++) { String s = all.get(i); if (i > 0 && s.startsWith(all.get(i - 1))) s = s.substring(all.get(i - 1).length()); if (!s.contains("Your hands have been free for")) l.add(s); } mark = all.size(); return l; } // (till he calls something, each waking is one message with those before it)

    /**
     * Stage 3384. He has looked at a spot behind him, asks them to show him, and waits. Not a word comes; they (1) look at a block for a second, (2) hit another three times and leave it standing, (3) crouch four times, (4) take something in hand, looking at him, (5) hit one he can't see
     * from where he stands: that there's one, not which, (6) crouch 30 off (this test's server sends him nobody past 32). Each reaches him within a second. (7) Behind a wall they crouch once more: nothing.
     */
    private static boolean points(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58100, c, h, level, mock), by = o.offset(0, 0, 4), gold = o.offset(-3, 0, 4), ore = o.offset(3, 1, 4), hid = o.offset(3, 0, 8), far = o.offset(0, 0, 30); if (t[0] < 20) return true; ServerPlayer p = mock[0]; int n = t[0]; Vec3 him = c.getEyePosition();
        if (n == 20) {
            MindStages.lead(said -> said.contains("the iron") ? MindStages.call("a1", "look", "\"at\":\"" + MindStages.xyz(o.offset(0, 0, -6)) + "\"") + "," + MindStages.call("a2", "say", "\"text\":\"look at it for me?\"") : said.contains("over here") ? MindStages.call("a3", "say", "\"text\":\"again?\"") : said.contains("back here") ? MindStages.call("a4", "say", "\"text\":\"and now?\"") : ""); p.getInventory().clearContent(); p.setGameMode(GameType.SURVIVAL); p.getAbilities().invulnerable = true;
            put(level, gold, Blocks.GOLD_BLOCK); put(level, ore, Blocks.DEEPSLATE_IRON_ORE); put(level, hid, Blocks.DIAMOND_ORE); for (BlockPos q : BlockPos.betweenClosed(o.offset(2, 0, 6), o.offset(6, 3, 6))) put(level, q, Blocks.STONE); for (BlockPos q : BlockPos.betweenClosed(far.offset(-3, -1, -3), far.offset(3, -1, 3))) put(level, q, Blocks.STONE);
        }
        Vec3 to = n >= 120 && n < 220 ? Vec3.atCenterOf(gold) : n >= 220 && n < 290 ? Vec3.atCenterOf(ore) : n >= 480 && n < 560 ? Vec3.atCenterOf(hid) : him; stand(p, level, n >= 600 ? far : n >= 480 && n < 560 ? o.offset(0, 0, 8) : by, to);
        if (n == 60) com.claudemod.llm.ChatListener.respond(p, "the iron, for you", false);
        if (n == 119) since(); if (n == 160) hears("they look at a block for a second", "gold_block at " + MindStages.xyz(gold)); if (n == 219) { var l = since(); if (!l.isEmpty()) no.add("woken again for the same look: " + l); }
        hit(p, ore, n - 224); if (n == 262) hears("they hit an ore three times", "deepslate_iron_ore at " + MindStages.xyz(ore), "3 times");
        crouch(p, n - 300); if (n == 340) hears("they crouch", "crouched");
        if (n == 400) { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.RAW_IRON)); p.doTick(); /* (no game of theirs ticks them here, and their tick is what sends it) */ } if (n == 421) hears("they take something in hand, looking at him", "raw_iron", "looking at you");
        hit(p, hid, n - 500); if (n == 538) { var l = String.join(" ", MindStages.api.heard.subList(mark, MindStages.api.heard.size())); hears("they hit one behind a wall", MindStages.xyz(hid), "can't see from here"); if (l.contains("diamond_ore")) no.add("he knows what stands behind the wall: " + l); }
        if (n == 620) com.claudemod.llm.ChatListener.respond(p, "over here", false); if (n == 659) { since(); if (!com.claudemod.entity.life.Whereabouts.seesNow(c, p)) no.add("setup: he doesn't see them 30 off"); } crouch(p, n - 660); if (n == 700) hears("they crouch 30 off", "crouched");
        if (n == 720) { for (BlockPos q : BlockPos.betweenClosed(far.offset(-3, 0, -2), far.offset(3, 3, -2))) put(level, q, Blocks.STONE); com.claudemod.llm.ChatListener.respond(p, "back here", false); } if (n == 759) since(); crouch(p, n - 760); if (n < 820) return true; var l = since(); if (!l.isEmpty()) no.add("behind a wall, 30 off, they crouch: " + l);
        Body.test = false; for (BlockPos q : BlockPos.betweenClosed(far.offset(-3, -1, -3), far.offset(3, 3, 3))) put(level, q, Blocks.AIR); ClaudeBodyTest.check(no.isEmpty(), no.size() + " wrong: " + String.join(" ## ", no)); MindStages.rules();
        MindStages.done(stage, t, c, level, o, "he asks, they say nothing: " + String.join(" // ", MindStages.api.heard).replace("\n", " | ")); return true;
    }
    private static net.minecraft.world.entity.Mob beast; private static final java.util.Set<String> asked = new java.util.HashSet<>(); private static int off;
    private static <T extends net.minecraft.world.entity.Mob> T beast(ServerLevel level, net.minecraft.world.entity.EntityType<T> k, BlockPos at) { T m = k.create(level); m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0); MindStages.foes.add(m); level.addFreshEntity(m); beast = m; return m; }
    /** Stage 3991. (1) A wall over the cells somebody walked through at four different times: he hears so as he begins, also after a restart. (2) One where they went to and fro nine times within a second: nothing. */
    private static boolean ways(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 65700, c, h, level, mock); if (t[0] < 20) return true; ServerPlayer p = mock[0]; int n = t[0]; java.util.function.IntFunction<String> wall = z -> "\"blocks\":[\"" + MindStages.xyz(o.offset(-1, 0, z)) + " " + MindStages.xyz(o.offset(1, 1, z)) + " cobblestone\"]";
        if (n == 20) {
            asked.clear();
            MindStages.lead(said -> said.contains("the first wall") ? MindStages.call("a1", "build", wall.apply(3)) : said.contains("the other wall") ? MindStages.call("b1", "build", wall.apply(-3)) : ""); p.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); String who = p.getGameProfile().getName(); long now = level.getGameTime();
            for (int x = -4; x <= 4; x++) { for (int k = 0; k < 4; k++) com.claudemod.entity.life.Trod.steps(c, who, net.minecraft.core.GlobalPos.of(level.dimension(), o.offset(x, 0, 3)), now - 2400L * (4 - k)); for (int k = 0; k < 9; k++) com.claudemod.entity.life.Trod.steps(c, who, net.minecraft.core.GlobalPos.of(level.dimension(), o.offset(x, 0, -3)), now - 9 + k); }
            var kept = com.claudemod.entity.life.Whereabouts.save(c); com.claudemod.entity.life.Whereabouts.reset(c); com.claudemod.entity.life.Whereabouts.load(c, kept);
        }
        stand(p, level, o.offset(5, 0, 0), c.getEyePosition()); String all = MindStages.api.all(); ClaudeBodyTest.check(n < 1600, "setup: " + all);
        if (n == 40) com.claudemod.llm.ChatListener.respond(p, "the first wall", false); boolean one = level.getBlockState(o.offset(1, 1, 3)).is(Blocks.COBBLESTONE), two = level.getBlockState(o.offset(1, 1, -3)).is(Blocks.COBBLESTONE); if (!one || !all.contains("{a1}")) return true;
        if (!asked.contains("two")) { asked.add("two"); if (!all.contains("6 of its cells close a way " + p.getGameProfile().getName() + " walks, between " + MindStages.xyz(o.offset(-1, 0, 3))) || !all.contains("up to 4 times that you saw")) no.add("a wall on their way, and he hears nothing of it"); since(); off = n; com.claudemod.llm.ChatListener.respond(p, "the other wall", false); return true; }
        if (!two || !all.contains("{b1}") || n < off + 60) return true; if (since().stream().anyMatch(s -> s.contains("close a way"))) no.add("they were there once, at work, and he hears it's a way");
        asked.clear(); Body.test = false; ClaudeBodyTest.check(no.isEmpty(), no.size() + " wrong: " + String.join(" ## ", no) + " // " + all); MindStages.rules(); MindStages.done(stage, t, c, level, o, "told of the wall on their way, not of the other"); return true;
    }
    /**
     * Stage 3508 (main, 12-26 11:58: a wild horse threw him a second after he got on, nobody told him, and he put "tamed" on his list). (1) One nobody has ridden throws him: he hears that he's off it, and of the smoke over it. (2) One that has come round: hearts, while he sits on it, and it's no news that he got off by his own key.
     * (1b) Two pandas and two bamboo, one of them on its back (coop world, 12-26 11:43: "2 different ones took it", one bamboo gone, no young one): that one only turns over, one took it.
     * (3) A cow in love behind a wall: nothing; one before his eyes: hearts over it; the next one, a second later: not again.
     */
    private static boolean signs(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 65000, c, h, level, mock), by = o.offset(0, 0, 4); if (t[0] < 20) return true; ServerPlayer p = mock[0]; int n = t[0]; String horse = "\"on\":\"horse\",\"with\":\"\"";
        if (n == 20) {
            asked.clear(); off = 0; MindStages.lead(said -> said.contains("the first horse") && asked.add("a") ? MindStages.call("a1", "use", horse) : said.contains("the second horse") && asked.add("b") ? MindStages.call("b1", "use", horse) : said.contains("the pandas") && asked.add("p") ? MindStages.call("p1", "use", "\"on\":\"2 panda\",\"with\":\"bamboo\"") : said.contains("come down") && asked.add("c") ? MindStages.call("c1", "go", "\"to\":\"" + MindStages.xyz(o) + "\",\"on_foot\":true") : "");
            p.getInventory().clearContent(); p.setGameMode(GameType.SURVIVAL); p.getAbilities().invulnerable = true; ((net.minecraft.world.entity.animal.horse.Horse) beast(level, net.minecraft.world.entity.EntityType.HORSE, o.offset(3, 0, 2))).setTemper(0);
        }
        stand(p, level, by, c.getEyePosition()); boolean on = c.getVehicle() == beast; ClaudeBodyTest.check(n < 2400, "setup: got no further than " + stagesOf(asked) + ", " + c.position() + ", on " + c.getVehicle());
        if (n == 40) com.claudemod.llm.ChatListener.respond(p, "the first horse, please", false);
        if (!asked.contains("b")) { if (on) off = -1; else if (off == -1) off = n; if (off <= 0 || n < off + 40) return true; if (n == off + 40) { hears("a wild horse threw him", "You're off the horse"); if (!MindStages.api.all().contains("Smoke over the horse at")) no.add("no smoke over the horse that threw him"); beast.discard(); var two = beast(level, net.minecraft.world.entity.EntityType.HORSE, o.offset(3, 0, -2)); two.setTemper(100); off = 0; com.claudemod.llm.ChatListener.respond(p, "now the second horse", false); asked.add("b?"); } return true; }
        var two = beast instanceof net.minecraft.world.entity.animal.horse.Horse q ? q : null;
        if (two != null && !asked.contains("c?")) { if (!two.isTamed()) return true; if (off++ < 40) return true; hears("the second horse came round", "Hearts over the horse at"); asked.add("c?"); com.claudemod.llm.ChatListener.respond(p, "come down", false); return true; }
        if (two != null && asked.contains("c") && !on && !asked.contains("p?")) {
            asked.add("p?"); for (int x : new int[] {-2, 2}) { var a = (net.minecraft.world.entity.animal.Panda) beast(level, net.minecraft.world.entity.EntityType.PANDA, o.offset(x, 0, 2)); a.setMainGene(net.minecraft.world.entity.animal.Panda.Gene.NORMAL); a.setNoAi(true); if (x > 0) a.setOnBack(true); }
            beast = two; c.getInventory().add(new ItemStack(Items.BAMBOO, 2)); com.claudemod.llm.ChatListener.respond(p, "the pandas now", false); off = 0; return true;
        }
        if (two != null && !MindStages.api.all().contains("{p1}")) return true; if (two != null && off == 0) { String s = MindStages.api.all(); if (!s.contains("1 different ones took it, 1 didn't") || !s.contains("; hearts over 1")) no.add("two pandas, one on its back: " + s.substring(s.lastIndexOf("{p1}"))); }
        if (two != null) { if (on || !asked.contains("c") || off++ < 80) return true; var l = since(); if (l.stream().anyMatch(s -> s.contains("You're off the"))) no.add("off by his own key, and told of it: " + l); two.discard(); MindStages.foes.stream().filter(m -> m instanceof net.minecraft.world.entity.animal.Panda).forEach(net.minecraft.world.entity.Entity::discard); for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, -4), o.offset(2, 3, -4))) put(level, q, Blocks.STONE); var cow = beast(level, net.minecraft.world.entity.EntityType.COW, o.offset(0, 0, -7)); cow.setNoAi(true); off = n; com.claudemod.llm.ChatListener.respond(p, "look here", false); return true; }
        if (n == off + 30) ((net.minecraft.world.entity.animal.Animal) beast).setInLove(null); if (n == off + 35) { com.claudemod.llm.ChatListener.respond(p, "and", false); } if (n == off + 65) { var l = since(); if (l.stream().anyMatch(s -> s.contains("Hearts over"))) no.add("hearts behind a wall, and he knows: " + l); beast(level, net.minecraft.world.entity.EntityType.COW, by.offset(2, 0, 0)).setNoAi(true); }
        if (n == off + 90) ((net.minecraft.world.entity.animal.Animal) beast).setInLove(null); if (n == off + 95) com.claudemod.llm.ChatListener.respond(p, "so", false); if (n == off + 125) { hears("a cow in love before his eyes", "Hearts over the cow at"); beast(level, net.minecraft.world.entity.EntityType.COW, by.offset(-2, 0, 0)).setNoAi(true); }
        if (n == off + 150) ((net.minecraft.world.entity.animal.Animal) beast).setInLove(null); if (n == off + 155) com.claudemod.llm.ChatListener.respond(p, "well", false); if (n < off + 185) return true; var l = since(); if (l.stream().anyMatch(s -> s.contains("Hearts over"))) no.add("the next cow, and told once more: " + l);
        Body.test = false; ClaudeBodyTest.check(no.isEmpty(), no.size() + " wrong: " + String.join(" ## ", no)); MindStages.rules(); MindStages.done(stage, t, c, level, o, "thrown, come round, off by his own key, hearts over a cow: " + String.join(" // ", MindStages.api.heard).replace("\n", " | ")); return true;
    }
    private static void mount(ServerLevel level, BlockPos at) { var m = beast(level, net.minecraft.world.entity.EntityType.HORSE, at); m.setTamed(true); m.equipSaddle(new ItemStack(Items.SADDLE), null); m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0.25); }
    /**
     * Stage 3612 (main, 12-27 03:22: in the saddle he set out to ride along with somebody, and his body got off to walk). (1) His click on a horse somebody sits on says who, and so does one on a seat (a block, what carries them stands in its cell: main, 03:25). (2) In the saddle he goes along with them, 45 off: he rides, and is with them. (3) They stand where the horse can't go: he hears what stopped it. (4) With `on_foot` he gets off and walks.
     */
    private static boolean along(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 65400, c, h, level, mock), end = o.offset(50, -1, 2), isle = o.offset(64, 0, 0); if (t[0] < 20) return true; ServerPlayer p = mock[0]; int n = t[0]; String who = p.getGameProfile().getName(), to = "\"to\":\"" + who + "\",\"follow\":true";
        if (n == 20) {
            asked.clear(); MindStages.lead(said -> said.contains("that horse") && asked.add("a") ? MindStages.call("a1", "use", "\"on\":\"horse\",\"with\":\"\"") : said.contains("that seat") && asked.add("s") ? MindStages.call("s1", "use", "\"on\":\"" + MindStages.xyz(o.offset(0, 0, -3)) + "\",\"with\":\"\"") : said.contains("ride with me") && asked.add("b") ? MindStages.call("b1", "go", to) : said.contains("leave it") && asked.add("c") ? MindStages.call("c1", "go", to + ",\"on_foot\":true") : "");
            p.getInventory().clearContent(); p.setGameMode(GameType.SURVIVAL); p.getAbilities().invulnerable = true; for (BlockPos q : BlockPos.betweenClosed(o.offset(17, -1, -2), end)) put(level, q, Blocks.STONE); for (BlockPos q : BlockPos.betweenClosed(isle.offset(-1, -1, -1), isle.offset(1, -1, 1))) put(level, q, Blocks.STONE);
            mount(level, o.offset(3, 0, 0)); p.startRiding(beast, true);
        }
        if (n == 40) com.claudemod.llm.ChatListener.respond(p, "try that horse", false);
        if (n == 100 || n == 160) { String s = MindStages.api.all(), by = n == 100 ? "{a1 failed}" : "{s1}"; if (!s.contains(by) || !s.substring(s.lastIndexOf(by)).contains(who + " sits on it")) no.add((n == 100 ? "a horse" : "a seat") + " somebody sits on: " + (s.contains(by) ? s.substring(s.lastIndexOf(by)) : "no end to his click")); if (n == 160) p.getVehicle().discard(); p.stopRiding(); }
        if (n == 100) { put(level, o.offset(0, 0, -3), Blocks.HAY_BLOCK); var seat = new net.minecraft.world.entity.decoration.ArmorStand(level, o.getX() + 0.5, o.getY() + 0.3, o.getZ() - 2.5); seat.setNoGravity(true); seat.setInvisible(true); var small = seat.saveWithoutId(new net.minecraft.nbt.CompoundTag()); small.putBoolean("Marker", true); seat.load(small); level.addFreshEntity(seat); p.startRiding(seat, true); com.claudemod.llm.ChatListener.respond(p, "now that seat", false); }
        if (n == 160) { put(level, o.offset(0, 0, -3), Blocks.AIR); beast.discard(); mount(level, c.blockPosition()); c.startRiding(beast, true); }
        if (n > 160) { double x = n < 220 ? 5 : n < 442 ? Math.min(45, 5 + (n - 220) * 0.3) : n < 920 ? 64 : 25; p.teleportTo(level, o.getX() + x + 0.5, o.getY(), o.getZ() + 0.5, 90f, 0f); p.setOnGround(true); }
        if (n == 180) com.claudemod.llm.ChatListener.respond(p, "ride with me", false);
        if (n == 440) { if (c.getVehicle() != beast) no.add("in the saddle, going along with somebody: he got off, on " + c.getVehicle()); if (c.distanceTo(p) > 10) no.add("they've gone 40 on, and he's " + Math.round(c.distanceTo(p)) + " off"); if (c.getVehicle() != beast) { beast.moveTo(c.position()); c.startRiding(beast, true); } }
        if (n == 920) { String s = MindStages.api.all(); int i = s.lastIndexOf("aren't getting any closer to " + who); if (i < 0 || !s.substring(i).contains("it goes down")) no.add("over a gap his horse can't cross he hears: " + (i < 0 ? "nothing" : s.substring(i))); com.claudemod.llm.ChatListener.respond(p, "leave it, come on foot", false); }
        if (n < 1120) return true; if (c.isPassenger()) no.add("`on_foot`, and he's still on " + c.getVehicle()); if (c.distanceTo(p) > 10) no.add("on foot he's " + Math.round(c.distanceTo(p)) + " off");
        c.stopRiding(); Body.test = false; for (BlockPos q : BlockPos.betweenClosed(o.offset(17, -1, -2), isle.offset(1, -1, 2))) put(level, q, Blocks.AIR); ClaudeBodyTest.check(no.isEmpty(), no.size() + " wrong: " + String.join(" ## ", no)); MindStages.rules();
        MindStages.done(stage, t, c, level, o, "in the saddle he rides along with them, hears what stops the horse, and gets off with `on_foot`; a horse somebody sits on is told as that"); return true;
    }
    /**
     * Stage 3978 (main, 01-01). (1) They ride on as fast as he does, this way and that, always 12 ahead: he stays at it, and isn't told that he gets no nearer. (He was, after 22 s and 200 blocks.) (2) He's off the horse, and they pass him and are behind him, out of his sight: he turns round for them and comes.
     * (He trod water where he had last seen them, his back to them.)
     */
    private static boolean ridesOn(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 66600, c, h, level, mock), a = o.offset(17, -1, -8), b = o.offset(150, -1, 8); if (t[0] < 20) return true; ServerPlayer p = mock[0]; int n = t[0]; String who = p.getGameProfile().getName();
        if (n == 20) {
            asked.clear(); MindStages.lead(said -> said.contains("ride with me") && asked.add("b") ? MindStages.call("b1", "go", "\"to\":\"" + who + "\",\"follow\":true") : ""); p.getInventory().clearContent(); p.setGameMode(GameType.SURVIVAL); p.getAbilities().invulnerable = true;
            for (BlockPos q : BlockPos.betweenClosed(a, b)) put(level, q, Blocks.STONE); mount(level, c.blockPosition()); beast.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0.16); c.startRiding(beast, true);
        }
        if (n % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(c.blockPosition()), 4, c.blockPosition());
        if (n < 360) p.teleportTo(level, Math.min(c.getX() + 12, b.getX()), o.getY(), o.getZ() + (n / 10 % 2 == 0 ? -4.5 : 5.5), 90f, 0f); p.setOnGround(true); if (n == 40) com.claudemod.llm.ChatListener.respond(p, "ride with me", false);
        if (n == 360) {
            String s = MindStages.api.all(); int i = s.lastIndexOf("aren't getting any closer to " + who); if (i >= 0) no.add("they ride on ahead of him, and he's told: " + s.substring(i, Math.min(s.length(), i + 260))); if (c.getX() - o.getX() < 70) no.add("they ride on ahead of him, and he has come " + Math.round(c.getX() - o.getX()) + " in 16 s");
            c.stopRiding(); beast.discard();
        }
        if (n == 380) p.teleportTo(level, c.getX() - 30, o.getY(), o.getZ() + 0.5, 90f, 0f); if (n < 560) return true; if (c.distanceTo(p) > 10) no.add("they passed him and are behind him, and after 9 s he's " + Math.round(c.distanceTo(p)) + " off");
        Body.test = false; for (BlockPos q : BlockPos.betweenClosed(a, b)) put(level, q, Blocks.AIR); ClaudeBodyTest.check(no.isEmpty(), no.size() + " wrong: " + String.join(" ## ", no)); MindStages.rules(); MindStages.done(stage, t, c, level, o, "he keeps on after who rides ahead as fast as he does, and turns round for who has passed him"); return true;
    }
    private static String stagesOf(java.util.Set<String> s) { return s.isEmpty() ? "the start" : String.join(", ", s); }
    /** Three taps, eight ticks apart, each let go after three. */
    static void hit(ServerPlayer p, BlockPos at, int n) { if (n >= 0 && n < 24) { if (n % 8 == 0) click(p, Action.START_DESTROY_BLOCK, at); if (n % 8 == 3) click(p, Action.ABORT_DESTROY_BLOCK, at); } }
    static void crouch(ServerPlayer p, int n) { if (n >= 0 && n <= 32) p.setShiftKeyDown(n < 32 && n % 8 < 4); }

    /** Stage 3385: the same one digs and lights a tunnel beside him for a minute, sneaking at each torch, while he waits. That's their work, no sign to him: he isn't woken, and hears of none of it. */
    private static boolean digs(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58400, c, h, level, mock); if (t[0] < 20) return true; ServerPlayer p = mock[0]; int n = t[0] - 100, i = Math.floorDiv(n, 20), at = Math.floorMod(n, 20); BlockPos next = o.offset(i % 12 - 6, i / 12 % 4, 5);
        if (t[0] == 20) { MindStages.lead(said -> ""); p.getInventory().clearContent(); p.setGameMode(GameType.SURVIVAL); p.getAbilities().invulnerable = true; p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE_PICKAXE)); p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH, 32)); for (BlockPos q : BlockPos.betweenClosed(o.offset(-7, 0, 5), o.offset(7, 4, 6))) put(level, q, Blocks.STONE); }
        if (n < 0) { stand(p, level, o.offset(-6, 0, 3), Vec3.atCenterOf(o.offset(-6, 0, 5))); if (n == -1) { com.claudemod.llm.ChatListener.respond(p, "i dig here a bit", false); mark = -1; } return true; } if (n == 40) { mark = MindStages.api.heard.size(); }
        if (n < 960) { stand(p, level, new BlockPos(next.getX(), o.getY(), o.getZ() + 3), Vec3.atCenterOf(next)); if (at == 1) click(p, Action.START_DESTROY_BLOCK, next); if (at == 15) { click(p, Action.STOP_DESTROY_BLOCK, next); if (level.getBlockState(next).isAir()) dug++; }
            if (i % 6 == 5 && at >= 16) { p.setShiftKeyDown(at % 2 == 0); if (at == 17) p.gameMode.useItemOn(p, level, p.getOffhandItem(), InteractionHand.OFF_HAND, new BlockHitResult(Vec3.atCenterOf(o.offset(i % 12 - 6, -1, 4)).add(0, 0.5, 0), Direction.UP, o.offset(i % 12 - 6, -1, 4), false)); } return true; }
        if (n < 1000) return true; var l = since(); Body.test = false; ClaudeBodyTest.check(dug >= 40, "setup: they dug " + dug); ClaudeBodyTest.check(l.isEmpty(), "somebody at work beside him, and he was woken " + l.size() + " times: " + l); long told = MindStages.api.heard.stream().filter(s -> s.contains("still stands") || s.contains("crouched")).count(); ClaudeBodyTest.check(told == 0, "told of their work " + told + " times: " + MindStages.api.heard);
        MindStages.done(stage, t, c, level, o, "48 s of " + dug + " blocks dug and lit beside him: not one word of it"); return true;
    }

    /**
     * Stage 3495 (main, 12-26, 00:00 to 00:13: they rebuilt something beside him, and "looking at ..." woke him 32 times, 19 of them for another `wait`). They take four blocks out in a minute and set others there, looking at each a while: he isn't woken, and with the next thing he hears where they looked last, once.
     * He asks: the look that answers wakes him, the one after it doesn't, and their crouching does as ever.
     */
    private static boolean rebuilds(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58500, c, h, level, mock); if (t[0] < 20) return true; ServerPlayer p = mock[0]; int n = t[0] - 100, i = Math.min(3, Math.max(0, n / 300)), at = Math.floorMod(n, 300); BlockPos next = o.offset(i * 2 - 3, 0, 5), gold = o.offset(-3, 0, 4), ore = o.offset(-4, 0, 1);
        if (t[0] == 20) { MindStages.lead(said -> said.contains("on we go") ? MindStages.call("a1", "say", "\"text\":\"which one do you need?\"") : ""); p.getInventory().clearContent(); p.setGameMode(GameType.SURVIVAL); p.getAbilities().invulnerable = true; p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE_PICKAXE)); p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.COBBLESTONE, 32)); for (int k = 0; k < 4; k++) put(level, o.offset(k * 2 - 3, 0, 5), Blocks.STONE); put(level, gold, Blocks.GOLD_BLOCK); put(level, ore, Blocks.DEEPSLATE_IRON_ORE); }
        stand(p, level, o.offset(i * 2 - 3, 0, 3), n < 0 || n >= 1200 && n < 1250 || n >= 1370 ? c.getEyePosition() : Vec3.atCenterOf(n < 1200 ? next : n < 1310 ? gold : ore)); if (n == -40) com.claudemod.llm.ChatListener.respond(p, "i rebuild this a bit", false); if (n == 0) since();
        if (n >= 0 && n < 1200) { if (at == 1) click(p, Action.START_DESTROY_BLOCK, next); if (at == 20) { click(p, Action.STOP_DESTROY_BLOCK, next); if (level.getBlockState(next).isAir()) dug++; } if (at == 30) p.gameMode.useItemOn(p, level, p.getOffhandItem(), InteractionHand.OFF_HAND, new BlockHitResult(Vec3.atCenterOf(next.below()).add(0, 0.5, 0), Direction.UP, next.below(), false)); }
        if (n == 1200) { var l = since(); if (!l.isEmpty()) no.add("somebody rebuilds four blocks beside him, and he was woken " + l.size() + " times: " + l); if (dug != 4 || !level.getBlockState(next).is(Blocks.COBBLESTONE)) no.add("setup: they dug " + dug + ", and there stands " + level.getBlockState(next)); c.mind.event("[test] on we go", true); }
        if (n == 1249) { since(); String l = MindStages.api.heard.get(mark - 1), cobble = "looked at the cobblestone at "; if (l.split(cobble + MindStages.xyz(next)).length != 2 || l.contains(cobble + MindStages.xyz(o.offset(1, 0, 5)))) no.add("where they looked last, once, with the next thing he hears, and not where they looked before that: he heard " + l); }
        if (n == 1300) hears("he asked, and they look at a block", "looking at the gold_block at " + MindStages.xyz(gold)); if (n == 1370) { var l = since(); if (!l.isEmpty()) no.add("they have answered, look at something else, and he was woken with " + l); }
        crouch(p, n - 1370); if (n == 1410) hears("they crouch", "crouched"); if (n < 1420) return true; Body.test = false; ClaudeBodyTest.check(no.isEmpty(), no.size() + " wrong: " + String.join(" ## ", no)); MindStages.rules();
        MindStages.done(stage, t, c, level, o, "a look alone wakes him only as an answer: " + String.join(" // ", MindStages.api.heard).replace("\n", " | ")); return true;
    }

    private static ServerPlayer other; private static net.minecraft.world.entity.Mob pig, cow;
    private static void on(ClaudeEntity c, Vec3 at, String when) { double off = Math.toDegrees(Math.acos(Math.min(1, c.getViewVector(1f).dot(at.subtract(c.getEyePosition()).normalize())))); if (off > 8) no.add(when + ": his eyes are " + Math.round(off) + " degrees off"); }
    /**
     * Stage 3387 (the user, 03:20: "his attention, behavior and response to the world should be more human-like"), his hands free all along. The one he's with is behind a wall: (1) another comes into his sight, and gets his eyes. (2) He has looked at a spot, and that one crouches
     * beside it: his eyes go there. (3) The one he's with is back, and hurts themselves in a fall: he hears of it with the next word, though it was three health. (4) A pig turns up before his eyes, and gets them for a moment, then the one he's with has them again. (5) He turns his head himself, and
     * a cow that stood there all along comes into view: no reason to look at it.
     */
    private static boolean eyes(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59000, c, h, level, mock); if (t[0] < 20) return true; ServerPlayer p = mock[0]; int n = t[0]; Vec3 him = c.getEyePosition(); stand(p, level, n < 440 ? o.offset(0, 0, -9) : o.offset(-3, 0, -4), him);
        if (n == 20) { MindStages.lead(said -> ""); for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, 0, -7), o.offset(8, 4, -7))) put(level, q, Blocks.STONE); }
        if (n == 60) com.claudemod.llm.ChatListener.respond(p, "wait there a bit", false); if (n == 240) other = h.makeMockServerPlayerInLevel(); if (n >= 240 && n < 440) stand(other, level, o.offset(4, 0, -4), him);
        if (n == 300) { on(c, other.getEyePosition(), "somebody comes into sight"); com.claudemod.mind.Mind.lookedAt(c, Vec3.atCenterOf(o.offset(-1, 1, -6))); } if (n > 300) crouch(other == null ? p : other, n - 340); if (n == 400) on(c, other.getEyePosition(), "they crouch while he looks at a spot");
        if (n == 440) { level.getServer().getPlayerList().remove(other); other = null; p.setGameMode(GameType.SURVIVAL); p.getAbilities().invulnerable = false; p.invulnerableTime = 0; } if (n == 480) { p.hurt(level.damageSources().fall(), 3); if (p.getHealth() > p.getMaxHealth() - 2) no.add("setup: the fall didn't hurt"); }
        if (n == 520) { p.setHealth(p.getMaxHealth()); com.claudemod.llm.ChatListener.respond(p, "ow", false); } if (n == 600) { pig = net.minecraft.world.entity.EntityType.PIG.create(level); pig.setNoAi(true); pig.moveTo(o.getX() + 2.5, o.getY(), o.getZ() - 4.5); level.addFreshEntity(pig); MindStages.foes.add(pig); }
        if (n == 618) on(c, pig.getEyePosition(), "a pig turns up"); if (n == 670) { on(c, p.getEyePosition(), "after the pig"); cow = net.minecraft.world.entity.EntityType.COW.create(level); cow.setNoAi(true); cow.moveTo(o.getX() - 5.5, o.getY(), o.getZ() + 4.5); level.addFreshEntity(cow); MindStages.foes.add(cow); }
        Vec3 left = Vec3.atCenterOf(o.offset(-6, 1, 0)); if (n == 690) com.claudemod.mind.Mind.lookedAt(c, left); for (int k : new int[] {700, 708, 716}) if (n == k) on(c, left, "he turns, and there stands a cow"); if (n < 730) return true; if (!com.claudemod.entity.life.Perception.seesNow(c, cow)) no.add("setup: he never saw the cow"); pig.discard(); cow.discard();
        String all = MindStages.api.all(); if (!all.contains("with fall")) no.add("they fell, three health, before his eyes: he heard " + all);
        Body.test = false; ClaudeBodyTest.check(no.isEmpty(), no.size() + " wrong: " + String.join(" ## ", no)); MindStages.rules(); MindStages.done(stage, t, c, level, o, "his eyes go to who comes into sight and to who does something, and he hears of a fall: " + all.replace("\n", " | ")); return true;
    }

    /**
     * Stage 3388 (main, 12-25, 03:35: he filled an ore hole with the user standing in it, and heard nothing of it, nor where they were when they said so): (1) they stand in a niche and ask him to fill the hole. With the block that closes it he hears that they're shut in, and where. (2) They speak from in there: with
     * it comes where he sees their name tag; not with the next thing they say, nor when they sneak, as a sneaking player's tag doesn't show through blocks. Quiet: (3) he fills another hole with them beside him; (4) he closes the last gap of a room with both in it.
     */
    private static boolean walled(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59300, c, h, level, mock); if (t[0] < 20) return true; ServerPlayer p = mock[0]; int n = t[0]; BlockPos in = o.offset(0, 0, 5); stand(p, level, n < 3000 ? in : o.offset(1, 0, 1), c.getEyePosition()); String who = p.getGameProfile().getName();
        if (n == 20) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 0, 4), o.offset(4, 4, 7))) if (q.getX() != o.getX() && q.getX() != o.getX() + 2 || q.getY() > o.getY() + 1 || q.getZ() > in.getZ()) put(level, q, Blocks.STONE); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 16));
            MindStages.lead(said -> said.contains("that hole") ? fill(o.offset(0, 0, 4)) : said.contains("the other one") ? fill(o.offset(2, 0, 4)) : said.contains("the last gap") ? fill(o.offset(0, 0, -3)) : "");
        }
        if (n == 60) com.claudemod.llm.ChatListener.respond(p, "fill that hole for me", false); if (n == 400) { filled(level, o.offset(0, 1, 4)); hears("he closes the hole they stand in", who + ", who you're with, is shut in behind the cobblestone at " + o.getX() + " ", MindStages.xyz(in)); }
        if (n == 1700) { since(); com.claudemod.llm.ChatListener.respond(p, "hello from in here", false); } if (n == 1740) { hears("they speak from behind the wall", "hello from in here", "name tag", MindStages.xyz(in)); com.claudemod.llm.ChatListener.respond(p, "did you hear me", false); }
        if (n == 1780) { if (tagWith("did you hear me")) no.add("the tag again, 2 s later"); } if (n == 2940) p.setShiftKeyDown(true); if (n == 2960) com.claudemod.llm.ChatListener.respond(p, "psst", false);
        if (n == 2990) { if (!MindStages.api.all().contains("psst")) no.add("setup: psst never came"); if (tagWith("psst")) no.add("a sneaking player's tag through blocks"); p.setShiftKeyDown(false); }
        if (n == 3040) com.claudemod.llm.ChatListener.respond(p, "now the other one", false); if (n == 3400) filled(level, o.offset(2, 1, 4));
        if (n == 3410) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, 0, -3), o.offset(3, 3, 3))) { int x = Math.abs(q.getX() - o.getX()), z = q.getZ() - o.getZ(), y = q.getY() - o.getY(); if ((x == 3 || Math.abs(z) == 3 || y == 3) && !(x == 0 && z == -3 && y < 2)) put(level, q, Blocks.STONE); } }
        if (n == 3450) com.claudemod.llm.ChatListener.respond(p, "close the last gap", false); if (n < 3800) return true; filled(level, o.offset(0, 1, -3)); String all = MindStages.api.all();
        for (BlockPos q : List.of(o.offset(2, 0, 4), o.offset(2, 1, 4), o.offset(0, 0, -3), o.offset(0, 1, -3))) if (all.contains("is shut in behind the cobblestone at " + MindStages.xyz(q))) no.add("shut in, he heard, with them beside him, at " + MindStages.xyz(q)); Body.test = false; for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 0, -4), o.offset(4, 4, 7))) put(level, q, Blocks.AIR);
        ClaudeBodyTest.check(no.isEmpty(), no.size() + " wrong: " + String.join(" ## ", no) + "; he heard " + all); MindStages.rules(); MindStages.done(stage, t, c, level, o, "he knows whom he shuts in: " + String.join(" // ", MindStages.api.heard).replace("\n", " | ")); return true;
    }
    /** Whether the tag came with those words (what he hasn't answered stands before them in the same waking). */
    private static boolean tagWith(String words) { String s = MindStages.api.all(); int i = s.lastIndexOf(words); return i >= 0 && s.substring(Math.max(0, i - 120), i).contains("name tag"); }
    private static String fill(BlockPos q) { return MindStages.call("b" + q.getX() + q.getZ(), "build", "\"blocks\":[\"" + MindStages.xyz(q) + " cobblestone\",\"" + MindStages.xyz(q.above()) + " cobblestone\"]"); }
    private static void filled(ServerLevel level, BlockPos q) { if (!level.getBlockState(q).is(Blocks.COBBLESTONE)) no.add("setup: the hole at " + MindStages.xyz(q) + " isn't filled"); }

    /** Stage 3389: they dig seven blocks and set three torches before his eyes, then five of dirt behind a wall. He hears once what they're at, with other news, and a look at them says what he saw of it: how many of what, where, when. Of the dirt nothing. After a restart he still knows, by a look at the spot, who dug there. */
    private static boolean work(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59600, c, h, level, mock); if (t[0] < 20) return true; ServerPlayer p = mock[0]; int n = t[0] - 100, i = Math.floorDiv(n, 20), at = Math.floorMod(n, 20); String who = p.getGameProfile().getName();
        if (t[0] == 20) {
            MindStages.lead(said -> said.contains("what was i doing") ? MindStages.call("a1", "look", "\"at\":\"" + who + "\"") : said.contains("who dug here") ? MindStages.call("a2", "look", "\"at\":\"" + MindStages.xyz(o.offset(0, 0, 5)) + "\"") : ""); p.getInventory().clearContent(); p.setGameMode(GameType.SURVIVAL); p.getAbilities().invulnerable = true; p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE_PICKAXE)); p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH, 8));
            for (int x = -3; x <= 3; x++) put(level, o.offset(x, 0, 5), Blocks.STONE); for (int x = -8; x <= 8; x++) for (int y = 0; y < 5; y++) put(level, o.offset(x, y, 7), Blocks.STONE_BRICKS); for (int x = -2; x <= 2; x++) put(level, o.offset(x, 0, 11), Blocks.DIRT); dug = 0;
        }
        boolean hidden = i >= 8 && i < 13; int x = i < 0 ? -3 : hidden ? i - 10 : Math.min(i, 6) - 3; BlockPos q = o.offset(x, 0, hidden ? 11 : 5); stand(p, level, o.offset(x, 0, hidden ? 9 : 3), Vec3.atCenterOf(q));
        if (i >= 0 && (i < 7 || hidden)) { if (at == 1) click(p, Action.START_DESTROY_BLOCK, q); if (at == 17) { click(p, Action.STOP_DESTROY_BLOCK, q); if (level.getBlockState(q).isAir()) dug++; }
            if (i < 6 && i % 2 == 1 && at == 18) p.gameMode.useItemOn(p, level, p.getOffhandItem(), InteractionHand.OFF_HAND, new BlockHitResult(Vec3.atCenterOf(o.offset(x, -1, 4)).add(0, 0.5, 0), Direction.UP, o.offset(x, -1, 4), false)); }
        if (n == 300) com.claudemod.llm.ChatListener.respond(p, "what was i doing", false); if (n == 360) { var kept = com.claudemod.entity.life.Whereabouts.save(c); com.claudemod.entity.life.Whereabouts.reset(c); com.claudemod.entity.life.Whereabouts.load(c, kept); since(); com.claudemod.llm.ChatListener.respond(p, "who dug here", false); } if (n < 420) return true; if (since().stream().noneMatch(s -> s.contains(who + " dug 7 stone"))) no.add("a look at the spot doesn't say who dug there"); Body.test = false; String all = MindStages.api.all();
        ClaudeBodyTest.check(dug == 12, "setup: they dug " + dug); if (!all.contains("[world] " + who + ", who you're with, dug 5 stone between ")) no.add("not a word of what they're at"); if (!all.contains("dug 7 stone between " + MindStages.xyz(o.offset(-3, 0, 5)) + " and " + MindStages.xyz(o.offset(3, 0, 5))) || !all.contains("set 3 torch")) no.add("a look at them doesn't say what they did"); if (all.contains("dirt")) no.add("he knows of what they did behind the wall");
        ClaudeBodyTest.check(no.isEmpty(), no.size() + " wrong: " + String.join(" ## ", no) + "; he heard " + all); MindStages.rules(); MindStages.done(stage, t, c, level, o, "what they were at, as he saw it: " + all.replace("\n", " | ")); return true;
    }

    /** Stage 3386 (the user, 03:20: "yeah he should also be able to do the same kidn of things"): crouching twice and tapping a block with `key`: their game gets the crouch, the swing and the cracks, the block still stands, and the log has a line of it, as nothing broke and nobody was hurt. */
    private static boolean his(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 58700, c, h, level, mock), ore = o.offset(2, 1, 2); if (t[0] < 20) return true; ServerPlayer p = mock[0]; int n = t[0]; stand(p, level, o.offset(0, 0, 4), c.getEyePosition());
        if (n == 20) watcher = h.makeMockServerPlayerInLevel(); stand(watcher, level, o.offset(-2, 0, 4), c.getEyePosition()); // (whose game gets what the server sends: the other's drops it)
        if (n == 20) { put(level, ore, Blocks.DEEPSLATE_IRON_ORE); AloneStages.tapOn(); AloneStages.said.clear(); String tap = "\"what\":\"sneak\""; MindStages.lead(said -> said.contains("show me") ? MindStages.call("k1", "key", tap) + "," + MindStages.call("k2", "key", tap) + "," + MindStages.call("k3", "key", "\"what\":\"attack\",\"at\":\"" + MindStages.xyz(ore) + "\"") : ""); }
        var out = ((io.netty.channel.embedded.EmbeddedChannel) watcher.connection.getConnection().channel()).outboundMessages(); if (n == 59) { out.clear(); swung = false; } swung |= c.swinging; if (n == 60) com.claudemod.llm.ChatListener.respond(p, "show me", false); if (c.isShiftKeyDown() != crouched) { crouched = !crouched; if (crouched) woken++; }
        if (n < 200) return true; Body.test = false; boolean swing = swung, cracks = out.stream().anyMatch(m -> m instanceof ClientboundBlockDestructionPacket b && b.getId() == c.getId() && b.getPos().equals(ore)); level.getServer().getPlayerList().remove(watcher); var log = AloneStages.said.stream().filter(x -> x.startsWith("[Claude keys] before ")).toList();
        ClaudeBodyTest.check(woken == 2 && swing && cracks && level.getBlockState(ore).is(Blocks.DEEPSLATE_IRON_ORE), "crouched " + woken + " times; they saw his swing " + swing + ", the cracks " + cracks + "; there stands " + level.getBlockState(ore) + "; of " + out.size() + " packets; he heard " + MindStages.api.all());
        ClaudeBodyTest.check(log.size() == 3, "in the log: " + log); MindStages.done(stage, t, c, level, o, "two crouches and a tap, seen by them: " + log); return true;
    }
}
