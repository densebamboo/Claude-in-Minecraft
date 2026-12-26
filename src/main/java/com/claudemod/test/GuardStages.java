package com.claudemod.test;

import com.claudemod.context.PlayerProfile;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.ClaudeSpawner;
import com.claudemod.entity.body.Guard;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Another mod that keeps a record of each player and throws for one it doesn't know (rr-audit 12-21, 18:10 on: a kill of his threw
 * in a mod's death listener; on an arrow's kill or his own death the same throw comes up in another entity's tick and stops the
 * server). OtherMod plays that mod. A stage here that fails for the real reason ends the server ("Ticking entity").
 */
final class GuardStages {
    private GuardStages() {}

    static boolean run(int stage0, int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        return switch (stage0) { case 2863 -> st2863(stage, t, c, h, level, mock); case 2864 -> st2864(stage, t, c, h, level); case 2865 -> st2865(stage, t, c, h, level, mock); case 2866 -> st2866(stage, t, c, h, level); default -> st2867(stage, t, c, level, mock); };
    }

    private static void shoot(ServerLevel level, Entity from, Entity at) {
        var a = new Arrow(level, at.getX(), at.getY() + 0.6, at.getZ() + 2.5, new ItemStack(Items.ARROW), null); a.setOwner(from); a.setDeltaMovement(0, 0, -1.2); level.addFreshEntity(a);
    }
    private static net.minecraft.world.entity.animal.Pig pig(ServerLevel level, double x, double y, double z) {
        var p = EntityType.PIG.create(level); p.setNoAi(true); p.addTag("plain"); p.moveTo(x, y, z, 0, 0); p.setHealth(0.5f); level.addFreshEntity(p); return p;
    }
    /** He's in the list and the world, once, in a new body: the one that respawned; null if not. */
    private static ServerPlayer back(ServerLevel level, ClaudeEntity old) {
        var list = level.getServer().getPlayerList(); ServerPlayer b = list.getPlayer(old.getUUID());
        return b != null && b != old && b.isAlive() && b.serverLevel().getEntity(b.getUUID()) == b && list.getPlayers().stream().filter(p -> p.getUUID().equals(old.getUUID())).count() == 1 ? b : null;
    }
    /** The stages' own body back in the place of whichever one is in. */
    @SuppressWarnings("unchecked")
    static void putBack(ClaudeEntity c, ServerLevel level) {
        try { var list = level.getServer().getPlayerList(); ServerPlayer b = list.getPlayer(c.getUUID()); if (b == c) return;
            var players = PlayerList.class.getDeclaredField("players"); players.setAccessible(true); var by = PlayerList.class.getDeclaredField("playersByUUID"); by.setAccessible(true);
            if (b != null) { b.serverLevel().removePlayerImmediately(b, Entity.RemovalReason.DISCARDED); ((java.util.List<ServerPlayer>) players.get(list)).remove(b); }
            ((java.util.List<ServerPlayer>) players.get(list)).remove(c); ((java.util.List<ServerPlayer>) players.get(list)).add(c); ((java.util.Map<java.util.UUID, ServerPlayer>) by.get(list)).put(c.getUUID(), c); c.connection.player = c; c.revive(); c.setHealth(20); c.deathTime = 0; level.addNewPlayer(c);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
    private static int gems(ServerLevel level, BlockPos at) { return level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(at).inflate(12)).stream().filter(i -> i.getItem().is(Items.DIAMOND)).mapToInt(i -> i.getItem().getCount()).sum(); }
    private static BlockPos died;

    /** Stage 2863: a mob's arrow kills him, and the mod that doesn't know him throws on his death, in the arrow's tick. His things fall where he died, he respawns, and the log has whose code threw. */
    private static boolean st2863(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] < 20) { c.nextPlanTick = c.tickCount + 12000; return true; }
        if (t[0] == 20) { c.setTarget(mock[0]); level.getEntitiesOfClass(ItemEntity.class, c.getBoundingBox().inflate(12)).forEach(Entity::discard); c.getInventory().clearContent(); c.getInventory().setItem(0, new ItemStack(Items.DIAMOND, 3)); c.setHealth(0.5f); c.invulnerableTime = 0; died = c.blockPosition(); Guard.last = "";
            OtherMod.KILLS.remove(c.getUUID()); OtherMod.asks = true; shoot(level, null, c); }
        if (t[0] != 70) return true;
        OtherMod.asks = false; ServerPlayer b = back(level, c); int fell = gems(level, died), has = b == null ? 0 : b.getInventory().countItem(Items.DIAMOND); float hp = c.getHealth(); boolean spot = b != null && b.getLastDeathLocation().isPresent(); String at = b == null ? "" : b.blockPosition().toShortString();
        level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(died).inflate(12)).forEach(Entity::discard); putBack(c, level); OtherMod.KILLS.put(c.getUUID(), 0);
        ClaudeBodyTest.check(hp <= 0, "the arrow didn't kill him: " + hp + " HP");
        ClaudeBodyTest.check(b != null, "he didn't come back after a death another mod threw on");
        ClaudeBodyTest.check(fell + has == 3, "3 diamonds on him as he died: " + fell + " on the ground, " + has + " on him after");
        ClaudeBodyTest.check(spot, "his last death's place isn't on him");
        ClaudeBodyTest.check(Guard.last.contains("OtherMod"), "the log doesn't say whose code threw: " + Guard.last);
        ClaudeBodyTest.pass(stage, t, "back at " + at + ", 3 diamonds where he fell; threw: " + Guard.last); return true;
    }

    private static net.minecraft.world.entity.animal.Pig[] pigs;
    /** Stage 2864: three kills of his under the mod that doesn't know him: by his hand, by his arrow (in the arrow's tick), and one he had hit that burns to death (in its own tick). The server and he go on, and they stay dead. */
    private static boolean st2864(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level) {
        c.nextPlanTick = c.tickCount + 12000; if (t[0] == 15) c.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        if (t[0] == 16) { var warm = EntityType.PIG.create(level); warm.moveTo(c.getX(), c.getY(), c.getZ() + 1.5, 0, 0); c.attack(warm); } // (a thing just come into his hand: the swing waits a tick)
        if (t[0] == 40) { OtherMod.KILLS.remove(c.getUUID()); Guard.last = ""; pigs = new net.minecraft.world.entity.animal.Pig[] {pig(level, c.getX(), c.getY(), c.getZ() + 1.5), pig(level, c.getX() + 3, c.getY(), c.getZ()), pig(level, c.getX() - 3, c.getY(), c.getZ())};
            c.attack(pigs[0]); shoot(level, c, pigs[1]); pigs[2].setLastHurtByPlayer(c); pigs[2].setRemainingFireTicks(60); }
        if (t[0] != 90) return true;
        String left = ""; for (int i = 0; i < 3; i++) if (!pigs[i].isRemoved()) left += new String[] {"the one he hit", "the one he shot", "the one that burned"}[i] + " (" + pigs[i].getHealth() + " HP) "; int arrows = level.getEntitiesOfClass(Arrow.class, c.getBoundingBox().inflate(12)).size();
        for (var p : pigs) p.discard(); OtherMod.KILLS.put(c.getUUID(), 0);
        ClaudeBodyTest.check(left.isEmpty(), "still there 50 ticks on: " + left);
        ClaudeBodyTest.check(c.isAlive() && level.getServer().getPlayerList().getPlayer(c.getUUID()) == c, "he's gone after his kills");
        ClaudeBodyTest.check(Guard.last.contains("OtherMod"), "the log doesn't say whose code threw: " + Guard.last);
        ClaudeBodyTest.pass(stage, t, "a hit, a shot and a burn, each thrown on: all three dead, " + arrows + " arrows left; threw: " + Guard.last); return true;
    }

    private static ServerPlayer second;
    /** Stage 2865, the live order: he's in alone, a real player joins, then he's shot dead. The mod has his record from his own join (it opens its data and registers in the game's own login), so nothing throws and nothing has to be caught. */
    private static boolean st2865(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var server = level.getServer(); var list = server.getPlayerList(); if (t[0] < 20) { c.nextPlanTick = c.tickCount + 12000; return true; }
        if (t[0] == 20) { BlockPos at = c.blockPosition(); list.remove(c); OtherMod.KILLS.clear(); OtherMod.open = false; Guard.last = "";
            var b = ClaudeSpawner.joinAt(server, level, at); b.nextPlanTick = b.tickCount + 12000; }
        if (t[0] == 30) second = h.makeMockServerPlayerInLevel();
        if (t[0] == 100) { /* (past the 3 s nothing hurts a player just in) */ var b = (ClaudeEntity) list.getPlayer(c.getUUID()); known = OtherMod.KILLS.containsKey(c.getUUID()); one = b; b.setTarget(mock[0]); b.setHealth(0.5f); b.invulnerableTime = 0; OtherMod.asks = true; shoot(level, null, b); }
        if (t[0] != 150) return true;
        OtherMod.asks = false; ServerPlayer b = back(level, one); boolean on = OtherMod.KILLS.containsKey(c.getUUID()), them = OtherMod.KILLS.containsKey(second.getUUID()); list.remove(second); putBack(c, level); OtherMod.KILLS.put(c.getUUID(), 0); OtherMod.KILLS.put(mock[0].getUUID(), 0);
        ClaudeBodyTest.check(them, "the stand-in mod didn't register the real player: the stage is broken");
        ClaudeBodyTest.check(known, "in first and alone, he isn't in the mod's records when the real player's in");
        ClaudeBodyTest.check(b != null, "he didn't come back after his death");
        ClaudeBodyTest.check(on, "his record went with his death");
        ClaudeBodyTest.check(Guard.last.isEmpty(), "something threw all the same: " + Guard.last);
        ClaudeBodyTest.pass(stage, t, "registered at his own join, shot dead and back, nothing thrown"); return true;
    }
    private static boolean known; private static ClaudeEntity one;

    /** Stage 2866: a mod throws in his own tick (its player tick listener). A real player's is caught by their connection; his is an entity's tick. */
    private static boolean st2866(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level) {
        c.nextPlanTick = c.tickCount + 12000; if (t[0] == 20) { Guard.last = ""; c.addTag("othermod_ticks"); }
        if (t[0] != 40) return true;
        boolean asked = !c.getTags().contains("othermod_ticks"); c.removeTag("othermod_ticks");
        ClaudeBodyTest.check(asked, "the mod's listener never ran for him: the stage is broken");
        ClaudeBodyTest.check(c.isAlive() && level.getServer().getPlayerList().getPlayer(c.getUUID()) == c && level.getEntity(c.getUUID()) == c, "he's gone after a throw in his tick");
        ClaudeBodyTest.check(Guard.last.contains("OtherMod"), "the log doesn't say whose code threw: " + Guard.last);
        ClaudeBodyTest.pass(stage, t, "a throw in his tick cost him that tick; threw: " + Guard.last); return true;
    }

    /**
     * Stage 2867 (audit 12-21): his mine, base and all he knows of the world were kept in the file of whichever player he was with. In first and alone he read his own old file, and a session with
     * them went into theirs. Three old files, theirs the newest: he starts from that one; from then on it's one memory, whoever is on, and a restart has it. The time they've spent with him stays theirs.
     */
    private static boolean st2867(int[] stage, int[] t, ClaudeEntity c, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] != 20) return true;
        var dir = level.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("claude"); var stranger = java.util.UUID.fromString("00000000-0000-4000-8000-000000002867"); var kept = new java.util.HashMap<java.nio.file.Path, byte[]>();
        String first, alone, again; int long_, new_; BlockPos a = new BlockPos(1, 64, 1), b = new BlockPos(2, 64, 2), d = new BlockPos(3, 64, 3);
        try {
            PlayerProfile.setInventory(mock[0], null); PlayerProfile.setInventory(c, null); // (what the lane's own stages have, on file first)
            for (var f : files(dir)) { kept.put(f, java.nio.file.Files.readAllBytes(f)); java.nio.file.Files.delete(f); }
            old(dir, c.getUUID(), new BlockPos(9, 64, 9), 3000, 0); old(dir, stranger, a, 2000, 0); old(dir, mock[0].getUUID(), b, 1000, 3 * 3600); PlayerProfile.clear();
            first = "" + PlayerProfile.baseOrigin(c); long_ = PlayerProfile.stage(mock[0]); new_ = PlayerProfile.stage(c); // (he's in alone: himself as "them")
            var mine = new net.minecraft.nbt.CompoundTag(); mine.putInt("stage2867", 1); PlayerProfile.setMine(c, mine); PlayerProfile.setBaseOrigin(c, d); // a base set up and a mine begun with nobody on
            alone = PlayerProfile.baseOrigin(mock[0]) + ", mine " + PlayerProfile.mine(mock[0]); // they join
            PlayerProfile.setInventory(mock[0], null); PlayerProfile.clear(); again = PlayerProfile.baseOrigin(c) + ", mine " + PlayerProfile.mine(c); // the server restarts, and he's in alone again
            for (var f : files(dir)) java.nio.file.Files.delete(f); for (var e : kept.entrySet()) java.nio.file.Files.write(e.getKey(), e.getValue()); PlayerProfile.clear();
        } catch (java.io.IOException e) { throw new IllegalStateException(e); }
        String want = d + ", mine {stage2867:1}";
        ClaudeBodyTest.check(first.equals("" + b), "his start took the base at " + first + ", not the newest file's " + b);
        ClaudeBodyTest.check(alone.equals(want), "what he did alone isn't his with them on: " + alone);
        ClaudeBodyTest.check(again.equals(want), "after a restart he has " + again);
        ClaudeBodyTest.check(long_ == 4 && new_ == 1, "three hours with them on their old file: story stage " + long_ + ", for one he never met " + new_);
        ClaudeBodyTest.pass(stage, t, "one memory: the newest old file first, then his own, alone or with them, over a restart"); return true;
    }
    private static java.util.List<java.nio.file.Path> files(java.nio.file.Path dir) throws java.io.IOException { try (var s = java.nio.file.Files.list(dir)) { return s.filter(f -> f.getFileName().toString().matches(".*-(claude\\.dat|seconds\\.txt)")).toList(); } }
    private static void old(java.nio.file.Path dir, java.util.UUID of, BlockPos base, int secondsAgo, long together) throws java.io.IOException {
        var tag = new net.minecraft.nbt.CompoundTag(); tag.putLong("base", base.asLong()); tag.putLong("seconds", together); var f = dir.resolve(of + "-claude.dat");
        net.minecraft.nbt.NbtIo.writeCompressed(tag, f); java.nio.file.Files.setLastModifiedTime(f, java.nio.file.attribute.FileTime.fromMillis(System.currentTimeMillis() - secondsAgo * 1000L));
    }
}
