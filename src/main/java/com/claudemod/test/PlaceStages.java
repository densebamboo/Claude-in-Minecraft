package com.claudemod.test;

import com.claudemod.director.Hands;
import com.claudemod.director.PlaceCard;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.life.Skills;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

/** Stages 2877-2879 (the user, 12-21: "he should know what biomes/structures he's in. he should know what various biomes and structures look like"): the cards of structures and biomes, read off the game's data, vanilla's and a mod's, and what the place he sees looks like by them. */
final class PlaceStages {
    private PlaceStages() {}
    private static long since;
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52000 + stage[0] * 200 % 4000, 160, 56000);
        if (t[0] == 1) { since = System.nanoTime(); ClaudeBodyTest.scenarioReset(c); Perception.reset(c); FarSight.reset(c); FarSight.forgetSurfaces(c); PlaceCard.ready(level.getServer()); }
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 5, o);
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] < 10) return true;
        if (t[0] == 10) { ClaudeBodyTest.basePlatform(level, o, 26); ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.Watchdog.teleported(c); c.staying = true;
            switch (stage[0]) {
                case 2877 -> { put(level, "minecraft:village/plains/town_centers/plains_meeting_point_1", o.offset(-4, 0, 6)); put(level, "minecraft:village/plains/houses/plains_small_house_1", o.offset(8, 0, -3)); put(level, "minecraft:village/plains/houses/plains_small_house_3", o.offset(-14, 0, -3)); put(level, "minecraft:village/plains/houses/plains_medium_house_1", o.offset(-4, 0, -18)); }
                case 2878 -> { put(level, "othermod:mud_village/square", o.offset(-3, -1, 4)); put(level, "othermod:mud_village/hut_bed", o.offset(7, -1, 0)); put(level, "othermod:mud_village/hut_store", o.offset(-11, -1, 0)); }
                default -> put(level, "othermod:watchtower/tower", o.offset(6, 0, -2)); } }
        if (t[0] < 20) return true;
        if (!PlaceCard.ready(level.getServer())) { ClaudeBodyTest.check(System.nanoTime() - since < 60_000_000_000L, "the structures' cards aren't read after a minute"); t[0]--; return true; } // (by the clock on the wall: they're read off the server's thread, and the test world's ticks run fast)
        String here = ask(c, "this place"), what, biome = null, second = null, walled, bare; boolean ok;
        if (stage[0] == 2877) { what = ask(c, "village"); biome = ask(c, "dark forest"); second = ask(c, "stronghold"); } else if (stage[0] == 2878) { what = ask(c, "mud village"); second = ask(c, "village"); } else what = ask(c, "watchtower");
        BlockPos.betweenClosed(o.offset(-2, -1, -2), o.offset(2, 3, 2)).forEach(q -> { if (Math.abs(q.getX() - o.getX()) == 2 || Math.abs(q.getZ() - o.getZ()) == 2 || q.getY() == o.getY() + 3) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); }); // (rock all round him, and what he saw forgotten: the place stands there all the same)
        c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); Perception.reset(c); FarSight.reset(c); FarSight.forgetSurfaces(c); walled = ask(c, "this place");
        ClaudeBodyTest.basePlatform(level, o, 26); for (int x = 5; x <= 9; x++) for (int z = -2; z <= 2; z++) for (int y = 0; y <= 3; y++) if (x == 5 || x == 9 || z == -2 || z == 2 || y == 3) level.setBlock(o.offset(x, y, z), Blocks.QUARTZ_BRICKS.defaultBlockState(), 2); // (a hut a player put up)
        FarSight.forgetSurfaces(c); bare = ask(c, "this place"); ClaudeBodyTest.basePlatform(level, o, 26); // and a player's cabin of a village's own blocks: oak and cobblestone, a door, panes, his things in it
        for (int x = 4; x <= 10; x++) for (int z = -3; z <= 3; z++) for (int y = -1; y <= 4; y++) { boolean edge = x == 4 || x == 10 || z == -3 || z == 3; if (y == -1 || y == 0 && edge) level.setBlock(o.offset(x, y, z), Blocks.COBBLESTONE.defaultBlockState(), 2); else if (y == 4 || edge) level.setBlock(o.offset(x, y, z), (y == 2 && (x + z) % 3 == 0 ? Blocks.GLASS_PANE : Blocks.OAK_PLANKS).defaultBlockState(), 2); }
        for (int y = 0; y <= 1; y++) level.setBlock(o.offset(4, y, 0), Blocks.OAK_DOOR.defaultBlockState().setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.EAST).setValue(net.minecraft.world.level.block.DoorBlock.OPEN, true).setValue(net.minecraft.world.level.block.DoorBlock.HALF, y == 0 ? net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER : net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2);
        level.setBlock(o.offset(6, 0, 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 2); level.setBlock(o.offset(7, 0, 2), Blocks.FURNACE.defaultBlockState(), 2); level.setBlock(o.offset(8, 0, 2), Blocks.CHEST.defaultBlockState(), 2); ClaudeBodyTest.vilBed(level, o.offset(8, 0, -2));
        FarSight.forgetSurfaces(c); String cabin = ask(c, "this place"); c.teleportTo(o.getX() + 7.5, o.getY(), o.getZ() + 0.5); cabin += " | from inside: " + ask(c, "this place"); ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.basePlatform(level, o, 26);
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {}: here: {} | what: {} | biome: {} | second: {} | walled: {} | a player's hut: {} | a player's cabin: {}", stage[0], here, what, biome, second, walled, bare, cabin);
        String name = stage[0] == 2877 ? "village_plains" : stage[0] == 2878 ? "othermod:mud_village" : "othermod:watchtower";
        ClaudeBodyTest.check(here.contains("looks like ") && here.contains(name) && !here.contains("a guess"), "stood in it, \"what is this place\": " + here);
        ClaudeBodyTest.check(walled.contains("Nothing built in sight"), "shut in rock beside it, none of it seen, and he says: " + walled);
        ClaudeBodyTest.check(bare.contains("somebody's own") && !bare.contains("likely") && !bare.contains("nearly certain"), "a player's quartz hut: " + bare);
        ClaudeBodyTest.check(cabin.contains("somebody's own") && !cabin.contains("nearly certain") && !cabin.contains("likely"), "a player's oak cabin: " + cabin);
        if (stage[0] == 2877) {
            ClaudeBodyTest.check(what.contains("beds in") && what.contains("villager") && what.contains("chests with loot in") && what.contains("dirt_path") && !what.contains("armor_stand"), "\"look_up village\": " + what);
            ClaudeBodyTest.check(biome.contains("a biome") && biome.contains("mansion"), "\"look_up dark forest\": " + biome);
            ClaudeBodyTest.check(second.contains("a structure") && second.contains("end_portal_frame"), "\"look_up stronghold\", put up by code: " + second);
        } else if (stage[0] == 2878) {
            ClaudeBodyTest.check(what.contains("beds in") && what.contains("villager") && what.contains("mud_bricks"), "\"look_up mud village\": " + what);
            ClaudeBodyTest.check(second.contains("mud_village") && second.contains("village_plains"), "\"look_up village\" with a mod's in the game: " + second);
        } else ClaudeBodyTest.check(what.contains("ruby_crawler") && what.contains("othermod:ruby") && what.contains("cut_copper"), "\"look_up watchtower\": " + what);
        ClaudeBodyTest.pass(stage, t, here); return true;
    }
    /** Stage 3037 (G42, the dragon run of 12-22, 08:04:15 and 08:13:24): on the bridge of a Nether fortress, a crimson forest round it, 17 off its spawner with a blaze about, "what is this place" said "somebody's own house or build ... Nothing in sight that only a structure has": the forest's own stems, shroomlight and glowstone passed for a player's walls. Then a hut a player put up of the same bricks, in the same forest: that's never a fortress for certain. */
    static boolean st3037(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(54800, 160, 56000); var biomes = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME);
        if (t[0] == 1) { since = System.nanoTime(); ClaudeBodyTest.scenarioReset(c); Perception.reset(c); FarSight.reset(c); FarSight.forgetSurfaces(c); PlaceCard.ready(level.getServer()); }
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 5, o);
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10) return true;
        if (t[0] == 10) { ground3037(level, o); biome(level, o, biomes.getHolderOrThrow(net.minecraft.world.level.biome.Biomes.CRIMSON_FOREST)); ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.Watchdog.teleported(c); c.staying = true;
            for (int x = -10; x <= 14; x++) for (int z = -2; z <= 2; z++) { level.setBlock(o.offset(x, -1, z), Blocks.NETHER_BRICKS.defaultBlockState(), 2); if (Math.abs(z) == 2) level.setBlock(o.offset(x, 0, z), (x % 4 == 0 ? Blocks.NETHER_BRICKS : Blocks.NETHER_BRICK_FENCE).defaultBlockState(), 2); }
            for (int z = -1; z <= 1; z++) level.setBlock(o.offset(12, 0, z), Blocks.NETHER_BRICK_STAIRS.defaultBlockState(), 2); level.setBlock(o.offset(14, 0, 0), Blocks.SPAWNER.defaultBlockState(), 2);
            var b = net.minecraft.world.entity.EntityType.BLAZE.create(level); b.moveTo(o.getX() + 10.5, o.getY() + 1, o.getZ() + 0.5, 90, 0); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); level.addFreshEntity(b); }
        if (t[0] < 20) return true;
        if (!PlaceCard.ready(level.getServer())) { ClaudeBodyTest.check(System.nanoTime() - since < 60_000_000_000L, "the structures' cards aren't read after a minute"); t[0]--; return true; }
        String here = ask(c, "this place"); level.getEntitiesOfClass(net.minecraft.world.entity.monster.Blaze.class, new net.minecraft.world.phys.AABB(o).inflate(40)).forEach(net.minecraft.world.entity.Entity::discard);
        ground3037(level, o); Perception.reset(c); FarSight.reset(c); FarSight.forgetSurfaces(c); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); String land = ask(c, "this place");
        for (int x = 5; x <= 11; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y <= 4; y++) { boolean edge = x == 5 || x == 11 || z == -3 || z == 3; if (y == 4) level.setBlock(o.offset(x, y, z), (edge ? Blocks.NETHER_BRICK_STAIRS : Blocks.NETHER_BRICKS).defaultBlockState(), 2); else if (edge && !(x == 5 && z == 0 && y < 2)) level.setBlock(o.offset(x, y, z), (y == 2 && (x + z) % 3 == 0 ? Blocks.NETHER_BRICK_FENCE : Blocks.NETHER_BRICKS).defaultBlockState(), 2); }
        FarSight.forgetSurfaces(c); String hut = ask(c, "this place");
        ClaudeBodyTest.basePlatform(level, o, 26); biome(level, o, biomes.getHolderOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS)); ClaudeBodyTest.hEnd(c, level, o); FarSight.reset(c); FarSight.forgetSurfaces(c);
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 3037: here: {} | the forest alone: {} | a player's hut: {}", here, land, hut);
        ClaudeBodyTest.check(here.contains("looks like fortress") && !here.contains("a guess"), "on a fortress's bridge, \"what is this place\": " + here);
        ClaudeBodyTest.check(land.contains("Nothing built in sight"), "nothing but the forest round him: " + land);
        ClaudeBodyTest.check(hut.contains("somebody's own") && !hut.contains("nearly certain"), "a player's hut of the same bricks: " + hut);
        ClaudeBodyTest.pass(stage, t, here); return true;
    }
    private static final String[] BUILT = {"village_plains", "fortress", "desert_pyramid", "pillager_outpost", "trial_chambers", "bastion_remnant", "ancient_city", "stronghold", "monument", "village_desert"};
    private static final java.util.List<String> made = new java.util.ArrayList<>(); private static net.minecraft.world.level.levelgen.structure.BoundingBox box; private static int from, row;
    private static java.util.List<String> looksLike() { return SessionStages.told("[world] What you've seen").stream().skip(from).toList(); }
    /** Stage 3363 (the audit of 12-23: he saw a fortress, a village, a monument, and only its blocks were told; the user, 12-21: "he should know what biomes/structures he's in"): the game's own structures, put up by its own code one after the other, seen from outside and then stood in: he hears the name of each once, by what he has seen of it, and his line about himself has the place he's in. A player's cabin and his own hut have none. */
    static boolean st3363(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { com.claudemod.body.Body.test = true; since = System.nanoTime(); made.clear(); PlaceCard.ready(level.getServer()); } BlockPos o = MindStages.scene(t, 57800, c, h, level, mock); if (t[0] < 20) return true;
        if (!PlaceCard.ready(level.getServer())) { ClaudeBodyTest.check(System.nanoTime() - since < 60_000_000_000L, "the structures' cards aren't read after a minute"); t[0]--; return true; } if (t[0] == 20) { MindStages.lead(said -> ""); c.setInvulnerable(true); row = 62000 + (int) (System.currentTimeMillis() / 60_000 % 1000) * 640; } // (new ground each time: the test world keeps what stood there)
        int n = (t[0] - 20) / 500, k = (t[0] - 20) % 500; BlockPos at = new BlockPos(56000 + n * 640, 0, row);
        if (n <= BUILT.length) {
            if (k == 0) for (int i = 0; i < 3; i++) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(at), 12, at.above(i));
            if (k == 20) { Perception.reset(c); FarSight.reset(c); from = 0; from = looksLike().size(); box = n < BUILT.length ? built(level, BUILT[n], at) : cabin(level, c, new BlockPos(at.getX(), -60, at.getZ())); if (box == null) made.addAll(java.util.List.of(BUILT[n] + ": the game won't put one up here", "")); else stand(level, c, new BlockPos(box.getCenter().getX(), Math.min(box.maxY(), box.minY() + 14), box.maxZ() + 24)); }
            if (k % 200 == 1) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(at), 12, at.above(k)); if (box == null || k <= 20) return true;
            level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, net.minecraft.world.phys.AABB.of(box).inflate(40), m -> !m.isNoAi()).forEach(m -> m.setNoAi(true)); if (k < 300) c.getLookControl().setLookAt(net.minecraft.world.phys.Vec3.atCenterOf(box.getCenter()));
            if (k == 299) made.add((n < BUILT.length ? BUILT[n] : "a cabin and his own hut") + ": from outside " + looksLike()); if (k == 300) { BlockPos in = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, box.getCenter()); /* (on a monument's roof, not on the water over it) */ if (in.getY() <= box.minY()) in = box.getCenter(); stand(level, c, in); }
            if (k == 499) { made.add("   in it: " + com.claudemod.mind.Tools.you(c).replaceFirst(", health.*", "") + "; heard in all " + looksLike().size() + "; further off: " + FarSight.standing(c, level).replace('\n', ' ')); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 3363: {} | {}", made.get(made.size() - 2), made.get(made.size() - 1)); } return true;
        }
        com.claudemod.body.Body.test = false; c.setInvulnerable(false); String all = String.join("\n", made); java.util.List<String> no = new java.util.ArrayList<>();
        for (int i = 0; i < made.size() - 1; i += 2) { String what = made.get(i).replaceFirst(":.*", ""), kind = what.startsWith("village") ? "village" : what, all1 = made.get(i) + made.get(i + 1); boolean none = what.startsWith("a cabin");
            if (all1.replace("looks like " + kind, "").contains("looks like ") || all1.contains("looks like ") == none || !none && !made.get(i + 1).contains("in what looks like " + kind)) no.add(what); }
        String shaft = PlaceCard.about(level, "mineshaft"); ClaudeBodyTest.check(shaft.contains("You'd know it by ") && shaft.contains("rail"), "\"look_up mineshaft\", put up by code: " + shaft); // (it needs rock round it to stand)
        ClaudeBodyTest.check(no.isEmpty(), "not known, or taken for something else: " + no + "\n" + all); MindStages.done(stage, t, c, level, o, all); return true;
    }
    /** One of the game's structures put up there as `/place structure` does; null: it won't. */
    private static net.minecraft.world.level.levelgen.structure.BoundingBox built(ServerLevel level, String id, BlockPos at) {
        var gen = level.getChunkSource().getGenerator(); var kind = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).get(ResourceLocation.parse(id)); var here = new net.minecraft.world.level.ChunkPos(at);
        var st = id.equals("monument") ? new net.minecraft.world.level.levelgen.structure.StructureStart(kind, here, 0, new net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer(java.util.List.of(new net.minecraft.world.level.levelgen.structure.structures.OceanMonumentPieces.MonumentBuilding(level.getRandom(), at.getX(), at.getZ(), net.minecraft.core.Direction.NORTH)))) // (its own rule asks for an ocean round it, and this world has none)
                : kind.generate(level.registryAccess(), gen, gen.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(), 7, here, 0, level, b -> true); if (!st.isValid()) return null;
        var bb = st.getBoundingBox(); var land = st.getStructure().biomes().get(0); // (in its own land, as the game would have it)
        net.minecraft.world.level.ChunkPos.rangeClosed(new net.minecraft.world.level.ChunkPos((bb.minX() >> 4) - 3, (bb.minZ() >> 4) - 3), new net.minecraft.world.level.ChunkPos((bb.maxX() >> 4) + 3, (bb.maxZ() >> 4) + 3)).forEach(p -> level.getChunk(p.x, p.z).fillBiomesFromNoise((x, y, z, s) -> land, level.getChunkSource().randomState().sampler()));
        net.minecraft.world.level.ChunkPos.rangeClosed(new net.minecraft.world.level.ChunkPos(bb.minX() >> 4, bb.minZ() >> 4), new net.minecraft.world.level.ChunkPos(bb.maxX() >> 4, bb.maxZ() >> 4)).forEach(p -> { level.getChunk(p.x, p.z); st.placeInChunk(level, level.structureManager(), gen, level.getRandom(), new net.minecraft.world.level.levelgen.structure.BoundingBox(p.getMinBlockX(), level.getMinBuildHeight(), p.getMinBlockZ(), p.getMaxBlockX(), level.getMaxBuildHeight(), p.getMaxBlockZ()), p); }); bb = net.minecraft.world.level.levelgen.structure.BoundingBox.encapsulatingBoxes(st.getPieces().stream().map(net.minecraft.world.level.levelgen.structure.StructurePiece::getBoundingBox).toList()).orElseThrow(); // (some let themselves down to the ground first)
        var tower = st.getPieces().get(0).getBoundingBox(); if (id.equals("pillager_outpost")) for (int i = -2; i <= 2; i += 2) { var m = net.minecraft.world.entity.EntityType.PILLAGER.create(level); m.moveTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, new BlockPos(tower.getCenter().getX() + i, 0, tower.maxZ() + 3)))); m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); } // (who lives there spawns with time)
        return bb;
    }
    /** A player's oak cabin on the ground there, and a hut of nether brick he put up himself beside it. */
    private static net.minecraft.world.level.levelgen.structure.BoundingBox cabin(ServerLevel level, ClaudeEntity c, BlockPos o) {
        for (int x = 0; x <= 6; x++) for (int z = 0; z <= 6; z++) for (int y = 0; y <= 4; y++) { boolean edge = x == 0 || x == 6 || z == 0 || z == 6; if (y == 0 && edge) level.setBlock(o.offset(x, y, z), Blocks.COBBLESTONE.defaultBlockState(), 2); else if (y == 4 || edge) level.setBlock(o.offset(x, y, z), (y == 2 && (x + z) % 3 == 0 ? Blocks.GLASS_PANE : Blocks.OAK_PLANKS).defaultBlockState(), 2);
            if (y == 4 || edge) { BlockPos q = o.offset(x + 12, y, z); level.setBlock(q, Blocks.NETHER_BRICKS.defaultBlockState(), 2); com.claudemod.context.PlayerProfile.notePlaced(c, q); } }
        return new net.minecraft.world.level.levelgen.structure.BoundingBox(o.getX(), o.getY(), o.getZ(), o.getX() + 18, o.getY() + 4, o.getZ() + 6);
    }
    private static void stand(ServerLevel level, ClaudeEntity c, BlockPos at) { if (level.getBlockState(at.below()).getCollisionShape(level, at.below()).isEmpty()) level.setBlock(at.below(), Blocks.DIRT.defaultBlockState(), 2); c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); }
    /** Stage 3364 (the same audit): what he only hears. A shrieker, a bell and a blaze behind a wall: each told once round its spot, with the kinds of structure that have it, and it wakes him; a zombie's groan and a door are no such thing; a chest someone opens rides along. */
    static boolean st3364(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { com.claudemod.body.Body.test = true; since = System.nanoTime(); PlaceCard.ready(level.getServer()); } BlockPos o = MindStages.scene(t, 58100, c, h, level, mock), far = o.offset(0, 0, -12); if (t[0] < 20) return true;
        if (!PlaceCard.ready(level.getServer())) { ClaudeBodyTest.check(System.nanoTime() - since < 60_000_000_000L, "the structures' cards aren't read after a minute"); t[0]--; return true; }
        if (t[0] == 20) { MindStages.lead(said -> ""); BlockPos.betweenClosed(o.offset(-12, 0, -6), o.offset(12, 6, -6)).forEach(q -> level.setBlock(q, Blocks.STONE.defaultBlockState(), 2));
            for (var type : java.util.List.of(net.minecraft.world.entity.EntityType.BLAZE, net.minecraft.world.entity.EntityType.ZOMBIE)) { var m = (net.minecraft.world.entity.Mob) type.create(level); m.moveTo(far.getX() + (type == net.minecraft.world.entity.EntityType.BLAZE ? 4.5 : -3.5), far.getY(), far.getZ() + 0.5, 0, 0); m.setNoAi(true); m.setSilent(false); m.setPersistenceRequired(); level.addFreshEntity(m); MindStages.foes.add(m); }
            c.mind = null; com.claudemod.mind.Mind.of(c); ((net.minecraft.world.entity.Mob) MindStages.foes.get(0)).playAmbientSound(); c.mind = null; } // (heard before he has seen a single block)
        if (t[0] == 60 || t[0] == 160) { for (var s : java.util.List.of(net.minecraft.sounds.SoundEvents.SCULK_SHRIEKER_SHRIEK, net.minecraft.sounds.SoundEvents.BELL_BLOCK, net.minecraft.sounds.SoundEvents.WOODEN_DOOR_OPEN, net.minecraft.sounds.SoundEvents.STONE_BREAK, net.minecraft.sounds.SoundEvents.CHEST_OPEN)) level.playSound(null, far, s, net.minecraft.sounds.SoundSource.BLOCKS, 1, 1); for (var m : MindStages.foes) ((net.minecraft.world.entity.Mob) m).playAmbientSound(); }
        if (t[0] < 260) return true; com.claudemod.body.Body.test = false; java.util.List<String> ear = SessionStages.told("By ear, out of your sight"); String all = String.join("\n", ear);
        ClaudeBodyTest.check(ear.size() == 4 && all.matches("(?s).*sculk_shrieker, about 1\\d north.*bell, about 1\\d north; found in: village\\..*chest, about 1\\d north.*blaze, about 1\\d north(-east)?; this land brings none forth, they live in: fortress.*"), "what he heard of: " + ear + "; all: " + MindStages.api.all());
        ClaudeBodyTest.check(com.claudemod.mind.Tools.you(c).contains(" in the overworld, " + PlaceCard.biomeAt(level, c.blockPosition()) + ", health "), "the biome: " + com.claudemod.mind.Tools.you(c)); MindStages.done(stage, t, c, level, o, all); return true;
    }
    /** A crimson forest's floor with what grows on it: three of its trees, glowstone, magma. */
    private static void ground3037(ServerLevel level, BlockPos o) {
        ClaudeBodyTest.basePlatform(level, o, 26); BlockPos.betweenClosed(o.offset(-24, -1, -24), o.offset(24, -1, 24)).forEach(q -> level.setBlock(q, Blocks.CRIMSON_NYLIUM.defaultBlockState(), 2));
        for (int[] a : new int[][] {{-6, 8}, {4, 10}, {9, -9}}) for (int y = 0; y < 7; y++) { level.setBlock(o.offset(a[0], y, a[1]), Blocks.CRIMSON_STEM.defaultBlockState(), 2); if (y > 4) { level.setBlock(o.offset(a[0] + 1, y, a[1]), Blocks.SHROOMLIGHT.defaultBlockState(), 2); level.setBlock(o.offset(a[0], y, a[1] + (a[1] > 0 ? -1 : 1)), Blocks.NETHER_WART_BLOCK.defaultBlockState(), 2); } }
        for (int i = 0; i < 6; i++) { level.setBlock(o.offset(-9 + i % 3, 5 - i / 3, -7), Blocks.GLOWSTONE.defaultBlockState(), 2); level.setBlock(o.offset(-4 + i % 3, -1, 6 + i / 3), Blocks.MAGMA_BLOCK.defaultBlockState(), 2); }
    }
    private static void biome(ServerLevel level, BlockPos o, net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> b) { net.minecraft.server.commands.FillBiomeCommand.fill(level, o.offset(-24, -4, -24), o.offset(24, 6, 24), b).ifRight(e -> ClaudeBodyTest.check(false, "setup: the biome isn't set: " + e.getMessage())); }
    private static String ask(ClaudeEntity c, String of) { return Hands.lookUp(c, new Skills.Step("look_up", of, 1)); }
    private static void put(ServerLevel level, String id, BlockPos at) {
        level.getStructureManager().getOrCreate(ResourceLocation.parse(id)).placeInWorld(level, at, at, new StructurePlaceSettings().addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK).addProcessor(JigsawReplacementProcessor.INSTANCE), level.getRandom(), 2);
        level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(16)).forEach(m -> m.setNoAi(true));
    }
}
