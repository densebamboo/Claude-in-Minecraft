package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.ClaudeSpawner;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;

/** He and a real player side by side, where the server and other mods deal with a player: each leg is what the game does for anyone. */
final class PlayerStages {
    private PlayerStages() {}

    static boolean run(int stage0, int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        return stage0 == 3471 ? st3471(stage, t, c, h, level, mock) : stage0 == 3530 ? st3530(stage, t, c, h, level, mock) : st3531(stage, t, c, h, level, mock);
    }

    private static final java.util.List<String> bad = new java.util.ArrayList<>(); private static String said = ""; private static ClaudeEntity out;

    /** Stage 3471: he comes back as the game brings anyone back. Dead with a point set by /spawnpoint: there, bed or not. By a charged respawn anchor in the Nether: beside it, and it's a charge down. Out of the End by its exit: home with all he had. Each time with the same number and the same connection, as a player who never left. Banned, he stays out. */
    private static boolean st3471(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 64600, c, h, level, mock), point = o.offset(9, 0, 3), anchor = new BlockPos(232, 100, 232); var server = level.getServer(); var list = server.getPlayerList(); ServerLevel nether = server.getLevel(Level.NETHER); int k = t[0] - 20; if (k < 0) return true;
        java.util.function.Function<String, ClaudeEntity> back = how -> { ClaudeSpawner.testing = true; var b = list.getPlayer(c.getUUID()) instanceof ClaudeEntity x && x != c && x.isAlive() && x.serverLevel().getEntity(x.getUUID()) == x ? x : null;
            if (b == null) { bad.add(how + ": he isn't back"); return null; } said += how + ": at " + b.blockPosition().toShortString() + " in " + b.level().dimension().location().getPath() + "; "; if (b.getId() != c.getId() || b.connection != c.connection) bad.add(how + ": with another number or connection, as if he had left and joined"); return b; };
        switch (k) {
            case 0 -> { bad.clear(); said = ""; c.setRespawnPosition(Level.OVERWORLD, point, 0, true, false); ClaudeSpawner.testing = false; c.kill(); }
            case 22 -> { var b = back.apply("a set point"); if (b != null && !b.blockPosition().closerThan(point, 1.5)) bad.add("a set point at " + point.toShortString() + ": he's at " + b.blockPosition().toShortString()); GuardStages.putBack(c, level); }
            case 40 -> { for (BlockPos p : BlockPos.betweenClosed(anchor.offset(-3, -1, -3), anchor.offset(3, 3, 3))) nether.setBlock(p, (p.getY() < anchor.getY() ? Blocks.OBSIDIAN : Blocks.AIR).defaultBlockState(), 2); nether.setBlock(anchor, Blocks.RESPAWN_ANCHOR.defaultBlockState().setValue(RespawnAnchorBlock.CHARGE, 2), 2);
                c.setRespawnPosition(Level.NETHER, anchor, 0, false, false); ClaudeSpawner.testing = false; c.kill(); }
            case 62 -> { var b = back.apply("an anchor"); var is = nether.getBlockState(anchor); if (b != null && (b.level() != nether || !b.blockPosition().closerThan(anchor, 3))) bad.add("a charged anchor in the Nether: he isn't by it"); if (!is.is(Blocks.RESPAWN_ANCHOR) || is.getValue(RespawnAnchorBlock.CHARGE) != 1) bad.add("the anchor had 2 charges, now " + is); GuardStages.putBack(c, level); c.setRespawnPosition(Level.OVERWORLD, null, 0, false, false); }
            case 80 -> { c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND, 7)); c.setHealth(13); ClaudeSpawner.testing = false; c.showEndCredits(); }
            case 102 -> { var b = back.apply("the End's exit"); if (b != null) { int has = b.getInventory().countItem(Items.DIAMOND); if (b.level() != server.overworld() || has != 7 || b.getHealth() < 13) bad.add("out of the End: " + b.level().dimension().location() + ", " + has + " of 7 diamonds, health " + b.getHealth()); } c.wonGame = false; GuardStages.putBack(c, level); }
            case 120 -> { list.remove(c); out = ClaudeSpawner.joinAt(server, level, o); list.getBans().add(new UserBanListEntry(c.getGameProfile())); ClaudeSpawner.testing = false; out.connection.disconnect(Component.literal("banned")); }
            case 360 -> { ClaudeSpawner.testing = true; if (list.getPlayer(c.getUUID()) != null) bad.add("banned, he came back in all the same"); list.getBans().remove(c.getGameProfile()); GuardStages.putBack(c, level); ClaudeBodyTest.check(bad.isEmpty(), String.join("; ", bad) + " (" + said + ")"); ClaudeBodyTest.pass(stage, t, said + "banned: out"); }
            default -> {}
        }
        return true;
    }

    private static boolean listens; private static ClaudeEntity him; private static net.minecraft.world.entity.animal.Cow cow; private static final java.util.List<String> seen = new java.util.ArrayList<>();
    /**
     * Stage 3530: what the server and other mods learn of a player as he plays. His settings (his whole skin, his name in the server's entry, NeoForge on his side), his line in chat with who says it, his idle clock, his own pack
     * as it shuts, how he got out of bed, and a click where the server lets nobody build: past the world's border nothing of his stands either.
     */
    private static boolean st3530(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 64700, c, h, level, mock), bed = o.offset(-3, 0, 2), past = o.offset(3, 0, 0), near = o.offset(1, 0, 2); int k = t[0] - 20; if (k < 0) return true; var edge = level.getWorldBorder();
        java.util.function.Consumer<String> says = w -> com.claudemod.llm.ChatListener.respond(mock[0], w, false);
        switch (k) {
            case 0 -> { com.claudemod.body.Body.test = true; bad.clear(); seen.clear(); said = ""; him = c; if (!listens) { listens = true; var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
                    bus.addListener((net.neoforged.neoforge.event.ServerChatEvent e) -> { if (e.getPlayer() == him) seen.add("chat " + e.getRawText()); });
                    bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Close e) -> { if (e.getEntity() == him) seen.add("shut " + (e.getContainer() == him.inventoryMenu)); });
                    bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent e) -> { if (e.getEntity() == him) seen.add("up " + e.wakeImmediately() + " " + e.updateLevel()); });
                    bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific e) -> { if (e.getEntity() == him) seen.add("spot of the cow"); }); }
                for (var part : net.minecraft.world.entity.player.PlayerModelPart.values()) if (!c.isModelPartShown(part)) bad.add("no " + part.getId() + " of his skin shows"); if (!c.allowsListing()) bad.add("the server's entry names him \"Anonymous Player\""); if (!c.connection.getConnectionType().isNeoForge()) bad.add("his side has no NeoForge, says the server");
                MindStages.lead(w -> { said += w; return w.contains("your pack, please") && !seen.contains("p") && seen.add("p") ? MindStages.call("p1", "key", "\"what\":\"inventory\"") + "," + MindStages.call("p2", "key", "\"what\":\"inventory\"") : w.contains("up you get") && !seen.contains("u") && seen.add("u") ? MindStages.call("u1", "go", "\"to\":\"" + MindStages.xyz(o) + "\"") : w.contains("feed that cow") && !seen.contains("f") && seen.add("f") ? MindStages.call("f1", "use", "\"on\":\"cow\",\"with\":\"wheat\"") : w.contains("out there, please") && !seen.contains("s") && seen.add("s") ? MindStages.call("s1", "place", "\"item\":\"cobblestone\",\"at\":\"" + MindStages.xyz(near) + "\"") + "," + MindStages.call("s2", "place", "\"item\":\"cobblestone\",\"at\":\"" + MindStages.xyz(past) + "\"") : ""; }); }
            case 5 -> { long was = c.getLastActionTime(); java.util.concurrent.locks.LockSupport.parkNanos(3_000_000); com.claudemod.mind.Mind.of(c).speak("good morning"); if (c.getLastActionTime() <= was) bad.add("he speaks, and his idle clock runs on"); }
            case 15 -> { if (!seen.contains("chat good morning")) bad.add("other mods don't hear who speaks"); if (said.contains("good morning")) bad.add("he hears his own words: " + said); says.accept("a look into your pack, please"); }
            case 60 -> { if (!seen.contains("shut true")) bad.add("his own pack shuts and no mod learns of it"); level.setDayTime(18000); level.setBlock(bed, Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 18); c.startSleeping(bed); }
            case 65 -> { if (!c.isSleeping()) bad.add("setup: he isn't in bed"); says.accept("up you get"); }
            case 100 -> { var up = seen.stream().filter(x -> x.startsWith("up")).toList(); if (!up.equals(java.util.List.of("up false true"))) bad.add("out of bed not as by its button (up, at once, tells the others): " + up); level.setDayTime(6000); level.setBlock(bed, Blocks.AIR.defaultBlockState(), 18); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 4)); edge.setCenter(o.getX() + 2 - 50, o.getZ()); edge.setSize(100); says.accept("a stone out there, please"); }
            case 230 -> { c.getInventory().add(new ItemStack(Items.WHEAT, 2)); cow = net.minecraft.world.entity.EntityType.COW.create(level); cow.moveTo(o.getX() + 1.5, o.getY(), o.getZ() - 1.5); cow.setNoAi(true); MindStages.foes.add(cow); level.addFreshEntity(cow); }
            case 270 -> says.accept("feed that cow, please");
            case 330 -> { if (!seen.contains("spot of the cow")) bad.add("other mods don't hear what of a creature he clicks on"); if (!cow.isInLove()) bad.add("the cow isn't fed: " + said.replaceAll("(?s).*feed that cow", "")); cow.discard();
                boolean stands = !level.getBlockState(past).isAir(); edge.setCenter(0, 0); edge.setSize(5.9999968E7); if (stands) bad.add("a block of his stands past the world's border"); if (level.getBlockState(near).isAir()) bad.add("this side of the border his block doesn't stand"); level.setBlock(near, Blocks.AIR.defaultBlockState(), 2); level.setBlock(past, Blocks.AIR.defaultBlockState(), 2);
                ClaudeBodyTest.check(bad.isEmpty(), String.join("; ", bad)); MindStages.done(stage, t, c, level, o, "as a player: " + seen + "; past the border: " + said.replaceAll("(?s).*out there, please|feed that cow.*", "")); }
            default -> {}
        }
        return true;
    }

    private static int here, not, had, ticks; private static BlockPos far;
    private static int luck(ClaudeEntity c) { var e = c.getEffect(net.minecraft.world.effect.MobEffects.LUCK); return e == null ? 0 : e.getDuration(); }
    /**
     * Stage 3531: what the server does for a player from his connection, wherever he stands. Set down on land nobody has been on: while it comes, what he drank wears off tick by tick, as for anyone (only till the very spot is there does no tick
     * pass him: there the server waits for a player). And in the Nether his own land goes with him and is gone with him: nothing keeps it ticking once he has left.
     */
    private static boolean st3531(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 64800, c, h, level, mock); int k = t[0] - 20; if (k < 0) return true; ServerLevel nether = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos hot = new BlockPos(3208, 100, 3208);
        if (k == 1) { com.claudemod.body.Body.test = true; bad.clear(); MindStages.lead(w -> ""); c.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.LUCK, 100_000)); }
        if (k == 5) { far = new BlockPos(100_000 + (int) (System.nanoTime() / 1000 % 5000) * 320, -60, o.getZ()); here = not = 0; c.teleportTo(level, far.getX() + 0.5, far.getY(), far.getZ() + 0.5, 0, 0); had = luck(c); }
        if (k > 5 && far != null) {
            if (com.claudemod.entity.life.FarSight.there(level, far.offset(-1, 0, -1), far.offset(1, 0, 1))) here++; if (!c.landed()) not++; if (!c.landed() && k < 400 || here < 5) { t[0] = Math.min(t[0], 500); return true; }
            int wore = had - luck(c); if (not < 4) bad.add("setup: that land was there at once, " + not + " ticks"); if (Math.abs(here - wore) > 2) bad.add("on the way in " + here + " ticks went by and what he drank wore off by " + wore + " (" + not + " of them on the loading screen)");
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 3531: {} ticks of loading, {} with the spot there, worn off {}", not, here, wore); far = null; t[0] = 620;
            for (BlockPos p : BlockPos.betweenClosed(hot.offset(-3, -1, -3), hot.offset(3, 3, 3))) nether.setBlock(p, (p.getY() < hot.getY() ? Blocks.OBSIDIAN : Blocks.AIR).defaultBlockState(), 2);
            c.teleportTo(nether, hot.getX() + 0.5, hot.getY(), hot.getZ() + 0.5, 0, 0); return true;
        }
        if (t[0] == 640) { if (!(c.level() == nether && c.landed()) && not++ < 1200) { t[0]--; return true; } ticks = c.tickCount; }
        if (t[0] == 700) { if (c.tickCount - ticks < 58) bad.add("in the Nether he had " + (c.tickCount - ticks) + " ticks of 60"); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0, 0); }
        if (t[0] == 690 && !nether.isPositionEntityTicking(hot)) bad.add("setup: the Nether's land doesn't tick with him on it");
        if (t[0] == 740) { if (nether.isPositionEntityTicking(hot)) bad.add("two seconds after he left the Nether his land there still ticks"); c.removeAllEffects(); com.claudemod.body.Body.test = false; ClaudeBodyTest.check(bad.isEmpty(), String.join("; ", bad)); MindStages.done(stage, t, c, level, o, "his body goes on while land loads, his land goes with him"); }
        return true;
    }

}
