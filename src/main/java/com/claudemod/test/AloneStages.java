package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.ClaudeSpawner;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Stages 2900-2909 (playing alone with nobody on: the rr-audit overnight side session, 12-20): their own class, ClaudeBodyTest's constant pool is full. */
final class AloneStages {
    private AloneStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2900: return st2900(stage, t, c, h, level, mock);
            default: return false;
        }
    }

    /**
     * Stage 2900: nobody on (the user asleep, -Dclaude.playAlone=true on the server). On main he was logged off ("nobody to play
     * with") and his life never ticked without a real player (ClaudeEntity.brainTick ran ClaudeLife only with an owner). Here the
     * mock leaves the player list and his world, his owner is forgotten, and the spawner's own check runs: 10 s on he is still
     * in the game, and his own rules gave him something to do.
     */
    private static String sWas, sOn; private static net.minecraft.world.phys.Vec3 sBack;
    private static boolean st2900(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        if (t[0] == 10) {
            sWas = System.getProperty("claude.playAlone"); System.setProperty("claude.playAlone", "true");
            listed(level, mock[0], false); sBack = mock[0].position(); mock[0].teleportTo(level.getServer().getLevel(net.minecraft.world.level.Level.NETHER), 0.5, 120, 0.5, 0f, 0f); // (out of his world too: his owner lookup scans it)
            forgetOwner(c);
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; c.nextPlanTick = c.tickCount;
            ClaudeSpawner.testing = false; // (the spawner's check runs, as on a server)
        }
        if (t[0] == 15) { var on = level.getServer().getPlayerList().getPlayers().stream().filter(p -> !(p instanceof ClaudeEntity) && p.isAlive()).map(p -> p.getGameProfile().getName()).toList(); sOn = on + (c.getTarget() == null ? "" : ", his owner " + c.getTarget().getName().getString()); }
        if (t[0] < 10 + 200) return true;
        boolean in = !c.isRemoved() && level.getServer().getPlayerList().getPlayer(c.getUUID()) == c;
        boolean worked = c.lastStep != null || !c.skillQueue.isEmpty() || c.currentTask != null;
        String what = "step " + (c.lastStep == null ? "none" : c.lastStep.skill() + " " + c.lastStep.target()) + ", queue " + c.skillQueue + ", task " + c.currentTask
                + " (planning " + c.planning + ", plan in " + (c.nextPlanTick - c.tickCount) + " ticks, order " + c.commandActive + ", busy " + c.busy + ", cover " + c.holdingCover() + ", goal \"" + c.goal + "\", last \"" + c.lastSkillLine + "\")";
        ClaudeSpawner.testing = true; if (sWas == null) System.clearProperty("claude.playAlone"); else System.setProperty("claude.playAlone", sWas);
        mock[0].teleportTo(level, sBack.x, sBack.y, sBack.z, 0f, 0f); listed(level, mock[0], true); c.setTarget(mock[0]);
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
        ClaudeBodyTest.check("[]".equals(sOn), "the stage's own premise: players still on as the spawner sees them " + sOn);
        ClaudeBodyTest.check(in, "logged off with nobody on (playing alone): " + what);
        ClaudeBodyTest.check(worked, "in, but his own life gave him nothing to do with nobody on: " + what);
        ClaudeBodyTest.pass(stage, t, "nobody on: still in, his own work: " + what); return true;
    }

    /** The mock in or out of the player list (out: nobody on, as far as the spawner and his owner lookup can tell). */
    @SuppressWarnings("unchecked")
    private static void listed(ServerLevel level, ServerPlayer p, boolean in) {
        try {
            var list = level.getServer().getPlayerList();
            var players = net.minecraft.server.players.PlayerList.class.getDeclaredField("players"); players.setAccessible(true);
            var byUuid = net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID"); byUuid.setAccessible(true);
            var l = (java.util.List<ServerPlayer>) players.get(list); var m = (java.util.Map<java.util.UUID, ServerPlayer>) byUuid.get(list);
            if (in) { if (!l.contains(p)) l.add(p); m.put(p.getUUID(), p); } else { l.remove(p); m.remove(p.getUUID()); }
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("the mock player list", e); }
    }

    /** His owner forgotten (owner and ownerId are his own business; main has no setter that clears the id). */
    private static void forgetOwner(ClaudeEntity c) {
        try {
            for (String f : new String[] {"owner", "ownerId"}) { var fd = ClaudeEntity.class.getDeclaredField(f); fd.setAccessible(true); fd.set(c, null); }
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("his owner fields", e); }
    }
}
