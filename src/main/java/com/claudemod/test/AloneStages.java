package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.ClaudeSpawner;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Stages 2900-2909 (playing alone with nobody on: the rr-audit overnight side session, 12-20): their own class, ClaudeBodyTest's constant pool is full. */
final class AloneStages {
    private AloneStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2900: return st2900(stage, t, c, h, level, mock);
            case 2901: return st2901(stage, t, c, h, level, mock);
            case 2902: return st2902(stage, t, c, h, level, mock);
            case 2903: case 2904: return stRide(stage, t, c, h, level, mock);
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
        { var tx = ClaudeSpawner.profile().getProperties().get("textures"); ClaudeBodyTest.check(!tx.isEmpty() && tx.iterator().next().hasSignature(), "his profile carries no signed skin (clients without the mod see Steve/Alex on a server): " + tx); }
        ClaudeBodyTest.check("[]".equals(sOn), "the stage's own premise: players still on as the spawner sees them " + sOn);
        ClaudeBodyTest.check(in, "logged off with nobody on (playing alone): " + what);
        ClaudeBodyTest.check(worked, "in, but his own life gave him nothing to do with nobody on: " + what);
        ClaudeBodyTest.pass(stage, t, "nobody on: still in, his own work: " + what); return true;
    }

    /**
     * Stage 2901 (rr-audit 04:31-05:00+ 12-20, playing alone): killed by a Glacon, no bed, he respawned at the world spawn up in a snowy
     * spruce's canopy, inside the server's spawn protection (16; he is no op). Every dig there is turned away by the game, and his
     * routes kept planning the same leaf digs ("the game won't give up the block at 42, 76, 168 after 30 ticks of digging", 50 TRIP
     * incidents in 25 min). The game-test server has no spawn protection (its isUnderSpawnProtection is always false): here the game's
     * refusal is a cancelled break of any block in the box, and his knowledge of it ClaudeEntity.protectedForTest. On a 7x7 leaf canopy
     * 4 up, told to the ground under its middle: a player walks off its edge and drops (1 HP) and walks back under; digging down is what
     * the game won't allow.
     */
    private static BlockPos o2901; private static int s2901T0; private static boolean s2901Hook, s2901Listen; private static java.util.function.Predicate<BlockPos> s2901Prot;
    private static boolean st2901(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 12000; o2901 = null; }
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 12000;
        if (t[0] > 10 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(40))) e.discard();
        if (t[0] == 10) {
            BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)); o2901 = o;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(8, 8, 8))) level.setBlock(q, q.getY() == o.getY() - 1 ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            var leaf = net.minecraft.world.level.block.Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, false).setValue(net.minecraft.world.level.block.LeavesBlock.DISTANCE, 1); // (a tree's own leaves, as the spruce he was in: even a no-dig way digs those; distance 1, no decay while the stage runs)
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, 3, -3), o.offset(3, 3, 3))) level.setBlock(q, leaf, 2); // the canopy, its top at o+4
            final BlockPos box = o; s2901Prot = q -> Math.abs(q.getX() - box.getX()) <= 10 && Math.abs(q.getZ() - box.getZ()) <= 10; // spawn protection over the whole box
            if (!s2901Listen) { s2901Listen = true; net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e) -> { if (s2901Prot != null && s2901Prot.test(e.getPos())) e.setCanceled(true); }); } // (the game turning his dig away: the block stays)
            try { ClaudeEntity.class.getField("protectedForTest").set(null, s2901Prot); s2901Hook = true; } catch (ReflectiveOperationException e) { s2901Hook = false; } // (his knowledge of it; main has none)
            c.getInventory().clearContent(); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.teleportTo(o.getX() + 0.5, o.getY() + 4, o.getZ() + 0.5); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            c.tasks.add(new com.claudemod.entity.life.Task.GoTo(o.immutable(), 1.0)); s2901T0 = t[0];
        }
        if (o2901 == null || t[0] < 12) return true;
        boolean down = c.onGround() && c.getY() < o2901.getY() + 1 && c.blockPosition().distManhattan(o2901) <= 3;
        if (down || !c.isAlive() || t[0] - s2901T0 >= 20 * 30) {
            double s = (t[0] - s2901T0) / 20.0; String at = c.blockPosition().subtract(o2901).toShortString(); float hp = c.getHealth(); String q = c.currentTask + " " + c.tasks.stream().limit(4).toList();
            int leaves = 0; for (BlockPos q0 : BlockPos.betweenClosed(o2901.offset(-3, 3, -3), o2901.offset(3, 3, 3))) if (level.getBlockState(q0).is(net.minecraft.tags.BlockTags.LEAVES)) leaves++;
            s2901Prot = null; try { ClaudeEntity.class.getField("protectedForTest").set(null, null); } catch (ReflectiveOperationException e) { /* main */ }
            for (BlockPos q0 : BlockPos.betweenClosed(o2901.offset(-8, 0, -8), o2901.offset(8, 8, 8))) level.setBlock(q0, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); o2901 = null;
            String said = "at " + at + " after " + s + " s, health " + (int) hp + ", " + leaves + " of 49 leaves standing, hook " + s2901Hook + ", " + q;
            ClaudeBodyTest.check(down, "still up on the canopy inside spawn protection (the game turns every dig away): " + said);
            ClaudeBodyTest.check(s <= 15, "down, but slower than a walk off the edge, a 4-block drop and the walk back under (~5 s): " + said);
            ClaudeBodyTest.pass(stage, t, "off the protected canopy without a dig: " + said); return true;
        }
        return true;
    }

    /**
     * Stage 2902 (rr-audit 05:11 12-20): his first card lookup read every villager listing's offer (Knowledge.trades), and a villager
     * pack's explorer map trade (villagerapi's ExplorationMapFunction) searched for an ocean monument 100 chunks round: the server thread
     * hung 18 min. A probe listing at the cartographer's first rank calls findNearestMapStructure where nothing was checked yet; the
     * game's structure checks are counted round it. Red on main: the search runs. Green: no search, the card still lists the trade (a
     * map for 13 emeralds), and the search is back on after the read, a read that throws out included.
     */
    private static boolean st2902(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        if (t[0] != 10) return true;
        var lvls = net.minecraft.world.entity.npc.VillagerTrades.TRADES.get(net.minecraft.world.entity.npc.VillagerProfession.CARTOGRAPHER);
        var old = lvls.get(1);
        int[] calls = {0}; long[] checked = {-1}; int kept0 = kept();
        net.minecraft.world.entity.npc.VillagerTrades.ItemListing probe = (trader, rnd) -> {
            calls[0]++; long before = structureChecks(level);
            level.findNearestMapStructure(net.minecraft.tags.StructureTags.ON_OCEAN_EXPLORER_MAPS, new BlockPos(21_000_000 + 512 * calls[0], 64, 21_000_000), 1, true);
            checked[0] = structureChecks(level) - before;
            return new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(net.minecraft.world.item.Items.EMERALD, 13), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MAP), 12, 5, 0.2f);
        };
        String sells; boolean offAfter, threw = false, offAfterThrow;
        try {
            lvls.put(1, with(old, probe)); resetTrades();
            sells = com.claudemod.director.Knowledge.tradesOf(level, net.minecraft.world.item.Items.MAP);
            offAfter = !reading();
            lvls.put(1, with(old, (tr, r) -> { throw new AssertionError("a listing that throws out of the read (stage 2902)"); })); resetTrades();
            try { com.claudemod.director.Knowledge.tradesOf(level, net.minecraft.world.item.Items.MAP); } catch (AssertionError e) { threw = true; }
            offAfterThrow = !reading();
        } finally { lvls.put(1, old); resetTrades(); }
        int keptNow = kept() - kept0;
        String said = "probe drawn " + calls[0] + "x, its map search kept off " + keptNow + "x (structure checks during it " + checked[0] + "; the game-test world makes no structures, so the search itself is null at once either way: the live search is rr-audit's 05:11 stack), the search off after the read " + offAfter + ", after a read that threw (" + threw + ") " + offAfterThrow + "; the card: " + sells;
        ClaudeBodyTest.check(calls[0] >= 1, "the probe listing was never drawn: " + said);
        ClaudeBodyTest.check(keptNow >= calls[0] && kept0 >= 0, "reading the trade tables let a map's structure search through to the world: " + said);
        ClaudeBodyTest.check(sells.contains("1 map for 13 emerald"), "the card doesn't list the map trade (true knowledge: a cartographer sells maps): " + said);
        ClaudeBodyTest.check(offAfter && threw && offAfterThrow, "the map search not back on after reading the tables: " + said);
        ClaudeBodyTest.pass(stage, t, "the trade tables read with no map search: " + said); return true;
    }
    private static net.minecraft.world.entity.npc.VillagerTrades.ItemListing[] with(net.minecraft.world.entity.npc.VillagerTrades.ItemListing[] a, net.minecraft.world.entity.npc.VillagerTrades.ItemListing l) { var b = java.util.Arrays.copyOf(a, a.length + 1); b[a.length] = l; return b; }
    private static int kept() { try { return com.claudemod.director.Knowledge.class.getField("mapSearchesKept").getInt(null); } catch (ReflectiveOperationException e) { return -1000; } } // (main keeps nothing off)
    private static void resetTrades() { try { var f = com.claudemod.director.Knowledge.class.getDeclaredField("trades"); f.setAccessible(true); f.set(null, null); } catch (ReflectiveOperationException e) { throw new IllegalStateException("Knowledge.trades", e); } }
    private static boolean reading() { try { return (Boolean) com.claudemod.director.Knowledge.class.getMethod("readingTrades").invoke(null); } catch (ReflectiveOperationException e) { return false; } } // (main has none: never on)
    /** The game's structure checks so far (StructureCheck's per-structure chunk answers): a search adds the chunks it looks at. */
    private static long structureChecks(ServerLevel level) {
        try {
            var sm = level.structureManager(); java.lang.reflect.Field cf = null;
            for (var f : sm.getClass().getDeclaredFields()) if (f.getType() == net.minecraft.world.level.levelgen.structure.StructureCheck.class) cf = f;
            cf.setAccessible(true); Object check = cf.get(sm); long n = 0;
            for (var f : check.getClass().getDeclaredFields()) { if (!java.util.Map.class.isAssignableFrom(f.getType())) continue; f.setAccessible(true);
                for (Object v : ((java.util.Map<?, ?>) f.get(check)).values()) if (v instanceof it.unimi.dsi.fastutil.longs.Long2BooleanMap m) n += m.size(); }
            return n;
        } catch (ReflectiveOperationException | RuntimeException e) { throw new IllegalStateException("the structure checks", e); }
    }

    /**
     * Stages 2903 (boat) and 2904 (saddled horse), rr-audit 10:29 12-20: he ate while steering a boat and the server crashed. He read as
     * "the local player" while he steered (ClaudeEntity.isLocalPlayer, so vanilla's boat would move on the server), and Create
     * Aeronautics' simulated, asked on his right click, ran its client code for him and loaded a client sound class. A stand-in
     * listener counts each right click of his that a mod would take for the client's own. He rides 27 blocks (2903 eating on the way),
     * and the ride's pace is held to what it was: the vehicle still moves for him.
     */
    private static BlockPos oRide; private static int sRideT0, sRideClient, sRideAte; private static boolean sRideListen, sRideOn; private static net.minecraft.world.entity.Entity sRideV;
    private static boolean stRide(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean boat = stage[0] == 2903;
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 12000; oRide = null; }
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 12000;
        if (t[0] > 10 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, c.getBoundingBox().inflate(40))) e.discard();
        if (t[0] == 10) {
            BlockPos o = h.absolutePos(new BlockPos(4, 2, 8)); oRide = o;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, -1, -3), o.offset(32, 4, 3))) level.setBlock(q, q.getY() == o.getY() - 1 ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            if (boat) for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, 0, -1), o.offset(31, 0, 1))) level.setBlock(q, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 2);
            if (!sRideListen) { sRideListen = true; net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e) -> { if (sRideOn && e.getEntity() instanceof ClaudeEntity ce && ce.isVehicle() == false && ce.getVehicle() != null) { sRideAte++; if (ce.isLocalPlayer()) sRideClient++; } }); } // (a mod's client path: it would load a client class here; loading one takes the test server down with it, so it's counted)
            c.getInventory().clearContent(); c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BREAD, 8)); c.setHealth(20); c.getFoodData().setFoodLevel(boat ? 10 : 20); /* (the horse at full: his eat rule never pauses the reins mid-ride, so its pace is one answer every run; the boat eats on purpose) */
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.teleportTo(o.getX() + 0.5, o.getY() + 0.6, o.getZ() + 0.5);
            net.minecraft.world.entity.Entity v;
            if (boat) { var b = new net.minecraft.world.entity.vehicle.Boat(level, o.getX() + 0.5, o.getY() + 0.95, o.getZ() + 0.5); /* (on the water's top: a boat sunk below it ejects its rider in 3 s) */ b.setYRot(-90f); v = b; }
            else { var hr = net.minecraft.world.entity.EntityType.HORSE.create(level); hr.moveTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); hr.setTamed(true); hr.equipSaddle(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SADDLE), null); hr.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0.25); v = hr; }
            level.addFreshEntity(v); c.startRiding(v, true); sRideV = v; sRideOn = true; sRideClient = 0; sRideAte = 0;
            c.tasks.add(new com.claudemod.entity.life.Task.Ride(o.offset(28, 0, 0))); sRideT0 = t[0];
        }
        if (oRide == null || t[0] < 12) return true;
        if (boat && t[0] == sRideT0 + 30 && c.getVehicle() != null) { c.hold(x -> x.is(net.minecraft.world.item.Items.BREAD)); c.useHeld(); } // (eating in the boat, mid-ride: the right click the crash came from)
        double gone = sRideV.getX() - (oRide.getX() + 0.5);
        if (gone >= 25 || t[0] - sRideT0 >= 20 * 20) {
            double s = (t[0] - sRideT0) / 20.0, pace = gone / s; boolean steer = sRideV.getControllingPassenger() == c;
            sRideOn = false; c.stopRiding(); sRideV.discard(); sRideV = null;
            for (BlockPos q : BlockPos.betweenClosed(oRide.offset(-2, -1, -3), oRide.offset(32, 4, 3))) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; oRide = null;
            String said = String.format("%s: %.1f blocks in %.1f s, %.2f b/s, steering %s, right clicks on it %d, taken for the client's own %d", boat ? "boat" : "horse", gone, s, pace, steer, sRideAte, sRideClient);
            ClaudeBodyTest.check(sRideClient == 0, "a mod would run its client code for him (he reads as the local player while he steers): " + said);
            ClaudeBodyTest.check(!boat || sRideAte >= 1, "never ate on the way (the right click under test): " + said);
            ClaudeBodyTest.check(gone >= 25, "the " + (boat ? "boat" : "horse") + " didn't carry him the 27 blocks: " + said);
            ClaudeBodyTest.check(pace >= (boat ? 3.5 : 4.0), "slower than his ride was (main's pace: boat 3.87 b/s): " + said);
            ClaudeBodyTest.pass(stage, t, said); return true;
        }
        return true;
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
