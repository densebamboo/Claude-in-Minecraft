package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.ClaudeSpawner;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Stages 2900-2919 (playing alone with nobody on: the rr-audit overnight side session, 12-20): their own class, ClaudeBodyTest's constant pool is full. */
final class AloneStages {
    private AloneStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2900: return st2900(stage, t, c, h, level, mock);
            case 2901: return st2901(stage, t, c, h, level, mock);
            case 2902: return st2902(stage, t, c, h, level, mock);
            case 2903: case 2904: return stRide(stage, t, c, h, level, mock);
            case 2905: case 2906: case 2907: return stCamp(stage, t, c, h, level, mock);
            case 2908: return st2908(stage, t, c, h, level, mock);
            case 2909: return st2909(stage, t, c, h, level, mock);
            case 2910: return st2910(stage, t, c, h, level, mock);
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

    /**
     * Stages 2905-2907 (rr-audit 12:33-13:50 12-20): up his 4-high tower by day at 16 HP, food 8 and nothing to eat, his cover's choice
     * (WorkGoal.campHold) priced "stay up ~300 s ... till they have gone by themselves" every 10 s for 80 min: a Glacon and a zombie at
     * the tower's foot after him (no mob despawns near a player) and a creeper riding a boat 14 off. 2905: three husks (no sun burns
     * them) after him at the foot: killed from up his tower, no damage taken (they can't reach up to him; he hits them as they jump). 2906: a husk riding a boat 5 off, nothing else: it can't come; he comes out. 2907: a
     * skeleton below (its AI off, its bow held): he still holds, as before: the pricing never sends him down into a shooter's arrows.
     */
    private static BlockPos oCamp; private static int sCampT0; private static float sCampMinHp; private static net.minecraft.world.entity.Mob sCampM; private static final java.util.List<net.minecraft.world.entity.Mob> sCampMs = new java.util.ArrayList<>(); private static net.minecraft.world.entity.Entity sCampV; private static com.claudemod.entity.life.Task.Wait sCampWait;
    private static boolean stCamp(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        int st = stage[0];
        BlockPos o = new BlockPos(61000 + 100 * (st - 2905), 80, 47000), lo = o.offset(-14, -2, -14), hi = o.offset(14, 10, 14);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); oCamp = null; sCampM = null; sCampV = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(60), m -> !sCampMs.contains(m))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, q.getY() < o.getY() ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null; c.attempts.clear(); c.pillarBlocks.clear(); c.work.forgetFight();
            c.getInventory().clearContent(); c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WOODEN_SWORD)); c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT, 16));
            return true; }
        if (t[0] < 30) return true;
        if (oCamp == null) {
            oCamp = o;
            for (int y = 0; y < 4; y++) { BlockPos q = o.above(y); level.setBlock(q, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.placed(c, level, q, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()); c.pillarBlocks.addFirst(q); }
            c.teleportTo(o.getX() + 0.5, o.getY() + 4, o.getZ() + 0.5);
            java.util.List<com.claudemod.entity.life.Task> box = new java.util.ArrayList<>(), down = new java.util.ArrayList<>(); box.add(new com.claudemod.entity.life.Task.Pillar(4)); sCampWait = new com.claudemod.entity.life.Task.Wait(20 * 600, false); box.add(sCampWait);
            for (int y = 3; y >= 0; y--) down.add(new com.claudemod.entity.life.Task.Break(o.above(y))); down.add(new com.claudemod.entity.life.Task.Pickup(40)); box.addAll(down);
            if (st == 2907) { var sk = net.minecraft.world.entity.EntityType.SKELETON.create(level); sk.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOW)); sk.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER_HELMET)); sk.moveTo(o.getX() + 6.5, o.getY(), o.getZ() + 0.5, 90, 0); sk.setNoAi(true); sCampM = sk; }
            sCampMs.clear(); if (sCampM != null) sCampMs.add(sCampM);
            if (st == 2905) for (int k = 0; k < 3; k++) { var hu = net.minecraft.world.entity.EntityType.HUSK.create(level); hu.moveTo(o.getX() + 1.5, o.getY(), o.getZ() + 0.5 - 1 + k, 90, 0); sCampMs.add(hu); } // (three after him at the foot: out among them costs more than the old "~300 s" hold, as the Glacon and the zombie did live)
            if (st == 2906) { var b = new net.minecraft.world.entity.vehicle.Boat(level, o.getX() + 5.5, o.getY(), o.getZ() + 0.5); level.addFreshEntity(b); sCampV = b; sCampMs.add(net.minecraft.world.entity.EntityType.HUSK.create(level)); sCampMs.add(net.minecraft.world.entity.EntityType.CREEPER.create(level)); for (var m : sCampMs) m.moveTo(o.getX() + 5.5, o.getY(), o.getZ() + 0.5, 90, 0); } // (a husk and a creeper in one boat, as the Glacon and the creeper live)
            for (var m : sCampMs) { m.setPersistenceRequired(); level.addFreshEntity(m); if (st == 2906) m.startRiding(sCampV, true); } sCampM = sCampMs.get(0);
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true; c.setHealth(16); c.getFoodData().setFoodLevel(8); c.getFoodData().setSaturation(0);
            set(c, "digInAt", o.immutable()); set(c, "digInTick", c.tickCount); set(c, "digInRise", 4); set(c, "digInTasks", box);
            for (var x : down) com.claudemod.entity.life.Gate.shelter(c, x); c.tasks.add(sCampWait); c.tasks.addAll(down); sCampT0 = t[0]; sCampMinHp = c.getHealth(); return true; }
        for (var m : sCampMs) if (m.isAlive()) { m.setTarget(c); if (t[0] % 20 == 0) com.claudemod.entity.life.Perception.noteHeardTest(c, m); }
        boolean holding = c.currentTask == sCampWait || c.tasks.contains(sCampWait);
        double s = (t[0] - sCampT0) / 20.0;
        sCampMinHp = Math.min(sCampMinHp, c.getHealth()); boolean allDead = sCampMs.stream().noneMatch(net.minecraft.world.entity.LivingEntity::isAlive); double up = c.getY() - o.getY();
        if (st == 2905 ? !allDead && s < 120 : holding && s < 90 || !holding && s < 2) return true;
        String said = String.format("%s, %.1f s in his cover, %s, %d of %d down, %.1f up his tower, lowest health %.0f, health %.0f, %s %s",  st == 2905 ? "three husks after him at the foot" : st == 2906 ? "a husk and a creeper riding a boat 5 off" : "a skeleton below", s, holding ? "still holding" : "out of his hold", sCampMs.stream().filter(m -> !m.isAlive()).count(), sCampMs.size(), up, sCampMinHp, c.getHealth(), com.claudemod.entity.life.MindLog.lastAbout("[Claude decide] cover.leave"), com.claudemod.entity.life.MindLog.lastAbout("from up his tower"));
        if (sCampV != null) sCampV.discard(); for (var m : sCampMs) m.discard(); sCampMs.clear(); sCampM = null; sCampV = null;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.pillarBlocks.clear(); com.claudemod.entity.life.TempLedger.reset(c); set(c, "digInAt", null); set(c, "digInTasks", null); c.attempts.clear(); c.work.forgetFight(); c.setHealth(20); c.getFoodData().setFoodLevel(20);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level); oCamp = null;
        if (st == 2907) ClaudeBodyTest.check(holding, "down from his tower into a skeleton's line: " + said);
        else if (st == 2905) { ClaudeBodyTest.check(allDead, "the husks at his tower's foot not killed from up it (they can't reach up to him; he reaches them as they jump): " + said); ClaudeBodyTest.check(sCampMinHp >= 16, "hit while fighting from up his tower: " + said); ClaudeBodyTest.check(up >= 2 && s <= 100, "down off his tower, or slower than a player's fight from up there: " + said); }
        else ClaudeBodyTest.check(!holding && s <= 75, "his cover held on, waiting for them to go by themselves (" + (st == 2905 ? "it's after him and never despawns near him" : "it rides a boat: it can't come to him") + "): " + said);
        ClaudeBodyTest.pass(stage, t, said); return true;
    }
    /** His log lines, as said (both stages read what he decided). */
    private static final java.util.List<String> said = new java.util.concurrent.CopyOnWriteArrayList<>(); private static boolean tapped;
    private static void tapOn() { if (tapped) return; tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("alone", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { String m = e.getMessage().getFormattedMessage(); if (m.startsWith("[Claude") && said.size() < 50000) said.add(m); } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
    private static long count(java.util.function.Predicate<String> p) { return said.stream().filter(p).count(); }
    private static String first(java.util.function.Predicate<String> p) { for (String m0 : said) { String m = m0.split("\n", 2)[0]; if (p.test(m)) return m.length() > 200 ? m.substring(0, 200) : m; } return "-"; } // (a message's first line: an incident's own lines quote the log, and the reporter takes 1024 chars)
    /** Open grass at o.y - 1 over stone, air above, x and z from lo to hi. */
    private static void field(ServerLevel level, BlockPos o, int x0, int x1, int z0, int z1) {
        for (BlockPos q : BlockPos.betweenClosed(o.offset(x0, -3, z0), o.offset(x1, 6, z1))) level.setBlock(q, q.getY() < o.getY() - 1 ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : q.getY() == o.getY() - 1 ? net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
    }
    /** A husk with a Glacon's own numbers (DivineRPG, read off its card live: 35 HP, hits 7), at its pace or a zombie's; its AI off: about, not after him yet (heard, then seen, as live). */
    private static net.minecraft.world.entity.monster.Husk glacon(ServerLevel level, BlockPos at, double speed) {
        var hu = net.minecraft.world.entity.EntityType.HUSK.create(level); hu.setBaby(false);
        hu.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(35); hu.setHealth(35);
        hu.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).setBaseValue(7);
        hu.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(speed);
        hu.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 90, 0); hu.setNoAi(true); hu.setPersistenceRequired(); level.addFreshEntity(hu); return hu;
    }

    /**
     * Stage 2908 (rr-audit 18:07:43-51 12-20, a minute after a respawn: a stone sword and nothing else, no armor, no blocks, by day; a Glacon heard 12 off, then in sight
     * 7 off). cover.dig_in picked "cover ~63 s" three times mid-jump and never built it, and ClaudeLife.clearOnSight queued "a Glacon 7 off: after it", priced only against
     * running; 20 -> 2 in 4 s. A husk with the Glacon's numbers stands in, 10 off. Phase 1, at its own 11.9 b/s: no cover can be finished before it is on him (twice his
     * sprint), so cover is priced out and the on-sight fight is cover.dig_in's pick, never a plain "after it". Phase 2, the same husk at a zombie's pace, 16 dirt on him, at
     * 8 HP with nothing to eat (out here dear: the cover is the pick), jumping each second as a sprint-jump does: the cover cover.dig_in picks in the air is built as he lands, and no "after it" goes over it.
     */
    private static BlockPos o2908; private static int s2908T0, s2908Ph; private static net.minecraft.world.entity.monster.Husk s2908M; private static String s2908One;
    private static boolean st2908(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(61400, 80, 47000);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { tapOn(); ClaudeBodyTest.scenarioReset(c); o2908 = null; s2908M = null; s2908Ph = 0; s2908One = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(60), m -> m != s2908M)) m.discard();
        if (t[0] == 10) { field(level, o, -16, 24, -16, 16); ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null; c.attempts.clear(); c.pillarBlocks.clear(); c.work.forgetFight(); return true; }
        if (t[0] < 30) return true;
        if (o2908 == null || s2908Ph == 2 && s2908M == null) {
            if (o2908 == null) s2908Ph = 1; o2908 = o;
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(30))) e.discard();
            field(level, o, -16, 24, -16, 16); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setYRot(-90); c.setYHeadRot(-90);
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true; c.pillarBlocks.clear(); com.claudemod.entity.life.TempLedger.reset(c); set(c, "digInAt", null); set(c, "digInTasks", null); set(c, "landCover", 0); c.work.forgetFight(); c.attempts.clear();
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, net.minecraft.world.item.ItemStack.EMPTY);
            c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE_SWORD)); if (s2908Ph == 2) c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT, 16));
            s2908M = glacon(level, o.offset(s2908Ph == 1 ? 10 : 8, 0, 0), s2908Ph == 1 ? 0.52 : 0.23); c.tasks.add(new com.claudemod.entity.life.Task.GoTo(s2908Ph == 1 ? o.offset(-15, 0, 15) : o.offset(8, 0, 15), 1.0)); if (s2908Ph == 2) c.setHealth(8); said.clear(); s2908T0 = t[0]; return true; } // (on a walk, as live: "collect beef", walking south to look for cows; phase 2 at 8 HP: out here is dear and the cover is the pick, at 20 with one husk by day "carry on" priced 8 s)
        double s = (t[0] - s2908T0) / 20.0;
        if (c.tickCount % 20 == 9 && s2908M != null) { com.claudemod.entity.life.Perception.noteSeenTest(c, s2908M); com.claudemod.entity.life.Perception.lookNow(c); com.claudemod.director.ClaudeLife.clearOnSightTest(c, mock[0]); } // (in sight 10 off, as live; the live loop's look a second, off in tests)
        if (s2908Ph == 2 && c.tickCount % 20 == 0 && c.onGround() && !inCover(c)) { c.setDeltaMovement(c.getDeltaMovement().x, 0.42, c.getDeltaMovement().z); c.setOnGround(false); c.hasImpulse = true; } // (a sprint-jump's rhythm: in the air at each cover look, as live)
        long plain = count(m -> m.startsWith("[Claude fight] a Husk") && m.contains("in sight: after it ("));
        long coverPicked = count(m -> m.startsWith("[Claude decide] cover.dig_in") && m.endsWith(": cover (Decide.choose)"));
        boolean dug = inCover(c);
        if (s2908Ph == 1) {
            if (plain == 0 && s < 5) return true;
            s2908One = String.format("phase 1 (its pace 11.9 b/s): %.1f s, %d plain \"after it\" (%s), %d cover pick(s) (%s), on sight: %s, cover.dig_in: %s", s, plain, first(m -> m.contains("in sight: after it (")), coverPicked, first(m -> m.startsWith("[Claude decide] cover.dig_in") && m.endsWith(": cover (Decide.choose)")), first(m -> m.startsWith("[Claude fight] a Husk")), first(m -> m.startsWith("[Claude decide] cover.dig_in")));
            s2908M.discard(); s2908M = null; s2908Ph = 2; return true; }
        if (plain == 0 && !dug && s < 5) return true;
        String two = String.format("phase 2 (a zombie's pace, 16 dirt, jumping): %.1f s, %d plain \"after it\" (%s), in his cover %s, landing: %s, cover: %s", s, plain, first(m -> m.contains("in sight: after it (")), dug, first(m -> m.contains("after his cover was lost in the air")), first(m -> m.contains("skytower") || m.contains("two down and a lid")));
        if (s2908M != null) s2908M.discard(); s2908M = null;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.pillarBlocks.clear(); com.claudemod.entity.life.TempLedger.reset(c); set(c, "digInAt", null); set(c, "digInTasks", null); c.attempts.clear(); c.work.forgetFight(); c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(6000);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -1, -16), o.offset(24, 8, 16))) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level); o2908 = null;
        String one = s2908One; s2908One = null;
        ClaudeBodyTest.check(one != null && one.contains(", 0 plain") && one.contains(", 0 cover pick"), "a Glacon's pace (twice his sprint) 10 off with a fresh respawn kit: a plain \"after it\" over cover.dig_in, or a cover priced that can't be finished: " + one + " | " + two);
        ClaudeBodyTest.check(plain == 0 && dug, "cover.dig_in's cover picked in the air, not built as he landed (or \"after it\" over it): " + one + " | " + two);
        ClaudeBodyTest.pass(stage, t, one + " | " + two); return true;
    }

    /**
     * Stage 2909 (rr-audit 18:13:07-18:14:02 12-20: health 6, food 7, nothing to eat, by day; a berry bush of a mod's took 6 -> 1 -> under 1 as he walked through it,
     * HEALTH FALLING was filed "7 -> 2 in 10 s, no flee or eat" and nothing came of it, he walked on, then 50 s at under 1 HP to a village and died of one tick of its fire,
     * his path's node beside it). Phase A: at 7 HP, food 6 and nothing to eat, walking, hurt a point a half second while he moves with nothing he can see doing it (as a bush
     * does): when HEALTH FALLING is filed his walk stops where it is and he stands. Phase B: at 2 HP (ClaudeLife.fragile), a walk past a wall with one 3-wide gap and a fire in
     * its middle: the cells beside the fire are his life, so he goes round by the wall's end, never beside the fire, and gets there.
     */
    private static BlockPos o2909; private static int s2909T0, s2909Ph, s2909Inc, s2909TF, s2909Beside; private static net.minecraft.world.phys.Vec3 s2909Last, s2909AtF; private static String s2909A; private static double s2909Moved;
    private static boolean st2909(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(61500, 80, 47000), fire = o.offset(18, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { tapOn(); ClaudeBodyTest.scenarioReset(c); o2909 = null; s2909Ph = 0; s2909A = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
        if (t[0] == 10) { field(level, o, -8, 34, -26, 26); ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null; c.attempts.clear(); c.pillarBlocks.clear(); c.work.forgetFight(); c.setHealth(7); c.getFoodData().setFoodLevel(6); c.getFoodData().setSaturation(0); com.claudemod.entity.life.Watchdog.reset(c); /* (the stage's own 20 -> 7 is no fall of his: filed, when a 20 HP sample fell before it, its 30 s hold kept phase A's 7 -> 1 from being filed; Loops 12-20) */ return true; } // (7 HP set 11 s before the walk: the watchdog's 10 s window never reads the setting as HEALTH FALLING)
        if (t[0] < 10 + 20 * 11) return true;
        if (o2909 == null) { o2909 = o; s2909Ph = 1;
            for (int z = -22; z <= 22; z++) if (Math.abs(z) > 1) for (int y = 0; y < 3; y++) level.setBlock(o.offset(18, y, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2 | 16); // the wall, its 3-wide gap at z -1..1
            level.setBlock(fire.below(), net.minecraft.world.level.block.Blocks.NETHERRACK.defaultBlockState(), 2 | 16); level.setBlock(fire, net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState(), 2 | 16); // its fire, in the gap's middle (on netherrack: it never burns out)
            c.teleportTo(o.getX() - 7 + 0.5, o.getY(), o.getZ() + 0.5); c.setYRot(-90); c.setYHeadRot(-90);
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true; c.attempts.clear(); c.work.forgetFight();
            c.getInventory().clearContent(); c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE_SWORD));
            c.setHealth(7); c.getFoodData().setFoodLevel(6); c.getFoodData().setSaturation(0);
            c.tasks.add(new com.claudemod.entity.life.Task.GoTo(o.offset(14, 0, 0), 1.0));
            said.clear(); s2909T0 = t[0]; s2909Inc = com.claudemod.entity.life.Watchdog.incidents; s2909TF = -1; s2909Last = c.position(); return true; }
        double s = (t[0] - s2909T0) / 20.0;
        if (s2909Ph == 1) {
            if (s2909TF < 0 && com.claudemod.entity.life.Watchdog.incidents != s2909Inc) { s2909Inc = com.claudemod.entity.life.Watchdog.incidents; if (com.claudemod.entity.life.Watchdog.lastIncident.startsWith("HEALTH FALLING")) { s2909TF = t[0]; s2909AtF = c.position(); } }
            if (s2909TF < 0 && t[0] % 10 == 0) { if (c.position().distanceTo(s2909Last) >= 0.3 && c.getHealth() > 1) c.hurt(c.damageSources().sweetBerryBush(), 1.0f); s2909Last = c.position(); } // (hurt while he moves, nothing he sees doing it: a bush's own rule)
            if (s2909TF < 0 && s < 15) return true;
            if (s2909TF >= 0 && t[0] - s2909TF < 10) return true;
            if (s2909TF >= 0 && t[0] - s2909TF == 10) { s2909AtF = c.position(); return true; }
            if (s2909TF >= 0 && t[0] - s2909TF < 40) { s2909Moved = Math.max(s2909Moved, Math.hypot(c.getX() - s2909AtF.x, c.getZ() - s2909AtF.z)); return true; }
            s2909A = String.format("phase A: HEALTH FALLING %s, moved %.1f blocks in the 1.5 s after it, health %.0f, incident: %s", s2909TF < 0 ? "never filed in 15 s" : "filed at " + String.format("%.1f s", (s2909TF - s2909T0) / 20.0), s2909TF < 0 ? -1 : s2909Moved, c.getHealth(), first(m -> m.contains("incident] HEALTH FALLING")));
            // phase B: 2 HP, food 6, nothing to eat (fragile), from the near side of the wall to the far side
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true; c.attempts.clear(); c.getNavigation().stop();
            c.teleportTo(o.getX() + 6 + 0.5, o.getY(), o.getZ() + 0.5); c.setHealth(2); c.getFoodData().setFoodLevel(6); c.getFoodData().setSaturation(0);
            c.tasks.add(new com.claudemod.entity.life.Task.GoTo(o.offset(28, 0, 0), 1.0)); s2909Ph = 2; s2909T0 = t[0]; s2909Beside = 0; said.clear(); return true; }
        BlockPos at = c.blockPosition(); if (Math.abs(at.getX() - fire.getX()) <= 1 && Math.abs(at.getZ() - fire.getZ()) <= 1 && Math.abs(at.getY() - fire.getY()) <= 1) s2909Beside++;
        boolean there = c.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(o.offset(28, 0, 0))) < 2.0;
        if (!there && c.isAlive() && s < 45) return true;
        String b = String.format("phase B (2 HP, food 6, nothing to eat): %.1f s, %s, %d tick(s) beside the fire, health %.1f, walk: %s", s, there ? "there" : c.isAlive() ? "not there" : "dead", s2909Beside, c.getHealth(), first(m -> m.startsWith("[Claude route]") || m.startsWith("[Claude walk]")));
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.attempts.clear(); c.work.forgetFight(); c.setHealth(20); c.getFoodData().setFoodLevel(20);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -1, -26), o.offset(34, 6, 26))) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level); o2909 = null;
        String a = s2909A; s2909A = null;
        ClaudeBodyTest.check(a != null && !a.contains("never filed") && s2909Moved < 0.6, "HEALTH FALLING filed and he walked on through what hurt him: " + a + " | " + b);
        ClaudeBodyTest.check(there && s2909Beside == 0, "at 2 HP with nothing to eat his walk went beside the fire (or never got there): " + a + " | " + b);
        ClaudeBodyTest.pass(stage, t, a + " | " + b); return true;
    }
    /**
     * Stage 2910 (rr-audit 20:56 12-20, the new world: he spawned in a village pocket he couldn't leave, a village bed 13 off past its stairs). At dusk
     * ClaudeLife.sleepIfNight walked at "his bed at 44, 70, 232" with no way there; the sleep skill said "no bed to sleep in: none I know of"; then the skill's
     * night hold queued the shelter, whose shelterHome queued "to bed at 44, 70, 232" again, the two taking turns three times a second. Here his own bed stands
     * 10 off in a bedrock box with no way in, at night, none in his pack. Phase 1, the night rule: the bed is out of his reach, never walked at. Phase 2, the
     * sleep skill: one answer, the night where he is, never "to bed at" the boxed bed and no round of sleep and shelter. And a free bed 8 off in a shut room
     * he has never seen into is no bed he knows of: freeBedNear never picks it (main's findAll took any bed in 32, walls or not).
     */
    private static BlockPos o2910; private static int s2910T0, s2910Ph; private static BlockPos s2910Bed;
    private static boolean st2910(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(61600, 80, 47000), head = o.offset(10, 0, 0), foot = o.offset(9, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { tapOn(); ClaudeBodyTest.scenarioReset(c); o2910 = null; s2910Ph = 0; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
        if (t[0] == 10) { field(level, o, -10, 20, -10, 10); ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null; c.attempts.clear(); c.pillarBlocks.clear(); c.work.forgetFight(); return true; }
        if (t[0] < 30) return true;
        if (o2910 == null) { o2910 = o; s2910Ph = 1;
            for (BlockPos q : BlockPos.betweenClosed(foot.offset(-2, -1, -2), head.offset(2, 2, 2))) { boolean in = q.getX() >= foot.getX() - 1 && q.getX() <= head.getX() + 1 && q.getZ() >= foot.getZ() - 1 && q.getZ() <= head.getZ() + 1 && q.getY() >= o.getY() && q.getY() <= o.getY() + 1;
                level.setBlock(q, in ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState(), 2 | 16); } // (a bedrock box: walls, floor and roof he can't dig, room inside for the bed and its air over it)
            var bs = net.minecraft.world.level.block.Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.EAST);
            level.setBlock(foot, bs.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT), 2 | 16);
            level.setBlock(head, bs.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 2 | 16);
            s2910Bed = head.immutable(); c.myStations.add(s2910Bed); // his own bed, known (where he set it down), its box shut
            BlockPos hf = o.offset(0, 0, 8), hh = o.offset(1, 0, 8); // a free bed 8 off in a shut stone room he has never seen into: not his to know of
            for (BlockPos q : BlockPos.betweenClosed(hf.offset(-1, -1, -1), hh.offset(1, 2, 1))) { boolean in = q.equals(hf) || q.equals(hh) || q.equals(hf.above()) || q.equals(hh.above()); level.setBlock(q, in ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2 | 16); }
            level.setBlock(hf, bs.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT), 2 | 16); level.setBlock(hh, bs.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 2 | 16); s2910Hidden = hh.immutable();
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true; c.attempts.clear();
            c.getInventory().clearContent(); c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE_SWORD)); c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT, 16));
            c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(13000);
            com.claudemod.director.ClaudeLife.bedsSeen(c).clear(); BlockPos fb = com.claudemod.director.ClaudeLife.freeBedNear(c, level, 32); s2910Pick = fb == null ? "none" : fb.toShortString() + (s2910Hidden.equals(fb) ? " (the unseen room's)" : ""); // (a bed he never saw is no bed he knows of)
            said.clear(); s2910T0 = t[0]; return true; }
        double s = (t[0] - s2910T0) / 20.0;
        boolean walkAt = c.currentTask instanceof com.claudemod.entity.life.Task.GoTo g0 && g0.pos().distSqr(s2910Bed) <= 3 * 3 || c.tasks.stream().anyMatch(x -> x instanceof com.claudemod.entity.life.Task.GoTo g1 && g1.pos().distSqr(s2910Bed) <= 3 * 3);
        long walked = count(m -> m.startsWith("[Claude life] night: walking to his bed") || m.startsWith("[Claude life] night: back to his bed")) + (walkAt ? 1 : 0);
        if (s2910Ph == 1) {
            if (walked == 0 && s < 12) return true;
            String one = String.format("phase 1 (the night rule, %.1f s): %d walk(s) at the boxed bed, out of reach: %s", s, walked, first(m -> m.contains("is out of his reach")));
            s2910A = one; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.getNavigation().stop(); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5);
            c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("sleep", "", 1)); s2910Ph = 2; s2910T0 = t[0]; said.clear(); return true; }
        long toBed = count(m -> m.contains("to bed at " + s2910Bed.toShortString()) || m.contains("to bed at " + s2910Hidden.toShortString())), rounds = count(m -> m.startsWith("[Claude skill] sleep -> ")), hold = count(m -> m.contains("the night where he is") || m.contains("no bed I can reach before dark"));
        if (s < 10 && toBed == 0 && walked == 0) return true;
        String two = String.format("freeBedNear with no bed seen: " + s2910Pick + "; phase 2 (the sleep skill, %.1f s): %d \"to bed at\" the boxed bed, %d walk(s) at it, %d sleep result(s), the night hold said %d time(s): %s | %s", s, toBed, walked, rounds, hold, first(m -> m.startsWith("[Claude skill] sleep -> ")), first(m -> m.contains("the night where he is")));
        String one = s2910A; s2910A = null;
        c.myStations.remove(s2910Bed); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true; c.attempts.clear(); c.work.forgetFight(); level.setDayTime(6000);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -1, -10), o.offset(20, 6, 10))) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level); o2910 = null;
        ClaudeBodyTest.check(!s2910Pick.contains("unseen room"), "freeBedNear picked a bed behind walls he never saw (" + s2910Pick + "): " + one + " | " + two);
        ClaudeBodyTest.check(one != null && one.contains(": 0 walk(s)"), "the night rule walked at a bed he can't reach: " + one + " | " + two);
        ClaudeBodyTest.check(toBed == 0 && walked == 0 && rounds <= 2, "the sleep skill and shelterHome took turns over the boxed bed: " + one + " | " + two);
        ClaudeBodyTest.pass(stage, t, one + " | " + two); return true;
    }
    private static String s2910A, s2910Pick = "-"; private static BlockPos s2910Hidden;

    private static boolean inCover(ClaudeEntity c) { String st = c.work.coverChoiceStands(); return st != null && st.startsWith("in his cover"); }
    private static void set(ClaudeEntity c, String f, Object v) { try { var fl = c.work.getClass().getDeclaredField(f); fl.setAccessible(true); fl.set(c.work, v); } catch (Exception e) { ClaudeBodyTest.check(false, "setup: WorkGoal." + f + " not set (" + e + ")"); } }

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
