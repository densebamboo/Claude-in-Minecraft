package com.claudemod.entity;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.claudemod.ClaudeMod;
import com.claudemod.Config;
import com.claudemod.context.PlayerProfile;
import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.body.FakeConnection;
import com.claudemod.entity.body.FakeGameListener;
import com.mojang.authlib.GameProfile;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Claude joins your world a few seconds after you do, as a real player: join message, tab list, his own save
 * (inventory, where he was, health, hunger). When he dies he respawns near you a moment later; when nobody
 * real is online he leaves. On shutdown the game saves and removes him like any player.
 */
public final class ClaudeSpawner {
    private static final int CHECK_EVERY_TICKS = 100;
    private static final long JOIN_DELAY_MS = 8_000L;
    private static final int RESPAWN_DELAY_TICKS = 20;
    private static final Map<UUID, Long> FIRST_SEEN = new ConcurrentHashMap<>();
    private static ClaudeEntity dead;
    /** Set by the automated in-game tests: don't auto-join or log him off for having nobody to play with. */
    public static boolean testing = false;
    private static int respawnAt;
    private static int nextTick = 0;

    private ClaudeSpawner() {}

    /** The same profile every time, so his player data (inventory, position) carries over between sessions. */
    public static GameProfile profile() {
        GameProfile p = new GameProfile(UUIDUtil.createOfflinePlayerUUID(ClaudeEntity.NAME), ClaudeEntity.NAME);
        p.getProperties().put("textures", new com.mojang.authlib.properties.Property("textures", SKIN_VALUE, SKIN_SIGNATURE)); // his skin for any client, the mod or not (a client with the mod draws its HD skin over it: ClaudeSkinMixin)
        return p;
    }
    /** His skin as a Mojang-signed texture (the 64x64 of his skin, MineSkin unlisted, 12-20): public data, every vanilla client checks the signature and draws it. */
    static final String SKIN_VALUE = "ewogICJ0aW1lc3RhbXAiIDogMTc5Nzc5Mzg1ODkxNywKICAicHJvZmlsZUlkIiA6ICJiODNhOGQ3NzNlMGU0MmQ2YmM1OGRlZjNiZGYxY2U1NSIsCiAgInByb2ZpbGVOYW1lIiA6ICJTYXNzc3VoZnJhc3MiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjEyM2RiNTI2NDE3NGU3MGE3NWNhNzNmNGYwNjMwOWYxZTNjMWU5ODdiMzAyZTNjMDczNTc5ODVhYTA4NWYwIgogICAgfQogIH0KfQ==";
    static final String SKIN_SIGNATURE = "jy0R1z4ghXx2BEBCswJiH6O1VsmeSxrixRX9vP+HR1G7syfx2/Emm93KZG7CBOo5MFxdM/KPmz6aG1JN8ju8lNpk6puygHJRa3Fe6zIIPYgKbeFWHLxec8vvlRHn/OQ8L1J64mv3bD0arYc1/0ws2gKKjjZ/U9rbOo7M2pbfe7wjk1t+mj7KkSqz39HcsIMHmmYWFwvnibiKrmSf1EWU9EN9TkwBOuc5wwl+HgZ8/VAolDZdQZ9Okv13qSpHGhnZtb5/n8jyNd/LKPNA/eGWZwwUdsla5TqqaR0wWrw1DBbhXL/CXDDIxNs8aFFW8CVvm+Sno6DoW+wK/r+RWc9szqbQgZ+r/jdA36S6H12XdD+epgok6QHvHqZtuE323qMA3r5f7J1WTROZ/JocQj01LCMSX2N/JJZ2jXNiXT0b3kXoTS9ymEf5rGfz/IGaIOgAPdSwrc47dzIiWoyIEmmNT5YUs0CKGbdZH8WDOcGYEGs8zXkprqDzMfAtJ5pLhs/Ovb/7G8b9PNck7j3XlEHekaOt+F02zPE/mHoOgixUISoO7YjPAZS1BD6ncDiBLazNbXsAX6cHcU2mDtYXc/H9hSo0rGyqvC8ho4mym/qa+ILJPi4joDHzQstkpA6komRSCt/UkzUQxF5dVhrofitLyFxwTl28n6ny4njEQLwHmI0=";

    private static int frozenSaid = -100000;
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer(); if (server.getTickCount() % 20 == 1) com.claudemod.director.Lore.ahead(server.overworld());
        if (dead != null && server.getTickCount() >= respawnAt) com.claudemod.entity.body.Guard.run("his respawn", () -> respawn(server)); // (a throw here ends the server too; not in after one, he joins at the next check)
        if (server.getTickCount() % 10 == 5) for (ServerPlayer p0 : server.getPlayerList().getPlayers()) { // his chunk tickets move in his own tick (ClaudeEntity.tick): teleported past them (a /tp, a test's drop), his chunk isn't entity-ticking, he never ticks again and they never move; from here they follow him (stage 537 World 15: frozen 240 s at 188, 68, -53 after the drop, 157 ticks)
            if (!(p0 instanceof ClaudeEntity c0) || !c0.isAlive() || c0.serverLevel().isPositionEntityTicking(c0.blockPosition())) continue;
            c0.serverLevel().getChunkSource().move(c0);
            if (server.getTickCount() - frozenSaid > 200) { frozenSaid = server.getTickCount(); ClaudeMod.LOGGER.info("[Claude] his chunk at {} in {} isn't ticking (moved there past his chunk tickets): the tickets moved to him (ClaudeSpawner.onServerTick)", c0.blockPosition().toShortString(), c0.level().dimension().location().getPath()); }
        }
        for (ServerPlayer pw : List.copyOf(server.getPlayerList().getPlayers())) { // the End's exit portal: vanilla takes him out of the End and waits for his client to finish the credits (ServerPlayer.showEndCredits, wonGame); only its PERFORM_RESPAWN puts him in the overworld, and he has no client (live 04:15 World 15: removed, silent, "where are you" unanswered). Do its step here: bed or world spawn, everything kept
            if (!(pw instanceof ClaudeEntity cw) || !cw.wonGame) continue;
            ServerPlayer owner = null;
            for (ServerPlayer po : server.getPlayerList().getPlayers()) if (!(po instanceof ClaudeEntity)) { owner = po; break; }
            if (owner == null && !alone()) break; // (nobody to play with: the check below logs him off, saved where he was; playing alone, he logs back in on his own)
            cw.wonGame = false;
            ServerLevel ow = server.overworld();
            BlockPos bed = cw.getRespawnPosition();
            net.minecraft.world.phys.Vec3 to = null;
            if (bed != null && cw.getRespawnDimension() == net.minecraft.world.level.Level.OVERWORLD && ow.getBlockState(bed).getBlock() instanceof net.minecraft.world.level.block.BedBlock)
                to = net.minecraft.world.level.block.BedBlock.findStandUpPosition(net.minecraft.world.entity.EntityType.PLAYER, ow, bed, ow.getBlockState(bed).getValue(net.minecraft.world.level.block.BedBlock.FACING), cw.getYRot()).orElse(null);
            if (to == null) to = net.minecraft.world.phys.Vec3.atBottomCenterOf(ow.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ow.getSharedSpawnPos()));
            ClaudeMod.LOGGER.info("[Claude] through the End's exit portal: home to {} in the overworld (his bed {}), everything kept, like a player after the credits (ClaudeSpawner.onServerTick)", BlockPos.containing(to).toShortString(), bed == null ? "none" : bed.toShortString());
            cw.setServerLevel(ow);
            cw.moveTo(to.x, to.y, to.z, cw.getYRot(), 0);
            if (cw.playerGoal != null && cw.playerGoal.toLowerCase().matches("(?s).*\\b(portal|home|end|dragon)\\b.*")) { ClaudeMod.LOGGER.info("[Claude] their goal \"{}\" is done: he's home through the exit portal (ClaudeSpawner.onServerTick)", cw.playerGoal); cw.playerGoal = "done: beat the dragon and came home through the End's exit portal"; cw.goal = ""; } // (arriving home is that step finishing: live 04:20 he logged back in "still on it: go home through the end portal")
            server.getPlayerList().remove(cw); // saves him there with his things
            join(server, owner, null); // logs back in from that save
        }
        if (testing || server.getTickCount() < nextTick) return;
        nextTick = server.getTickCount() + CHECK_EVERY_TICKS;

        Optional<ClaudeEntity> claude = ClaudeEntity.any(server);
        List<ServerPlayer> real = server.getPlayerList().getPlayers().stream()
                .filter(p -> !(p instanceof ClaudeEntity)).toList(); // who is on the death screen counts, and a spectator: the user watching him play is still someone to play with (he used to log off the moment they switched to spectator)
        if (Boolean.getBoolean("claude.hostSpectator")) for (ServerPlayer p : real) if (p.addTag("claude_spectator_set")) { // once per player (the tag sticks with them) // dev run only (build.gradle live): the user watches, cheats on
            server.getPlayerList().op(p.getGameProfile());
            p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            ClaudeMod.LOGGER.info("[Claude] {} made op and set to spectator (claude.hostSpectator)", p.getGameProfile().getName());
        }
        if (real.isEmpty() && !alone()) {
            // nobody to play with: he logs off too (saved like any player) and comes back with them
            claude.ifPresent(c -> logOff(c, Component.literal("nobody to play with")));
            return;
        }
        if (claude.isPresent() || dead != null || !Config.ENABLE_SPAWN.get()) return;
        if (real.isEmpty()) { join(server, null, null); return; } // playing alone: in with nobody on, at his saved spot (else the world spawn)
        long now = System.currentTimeMillis();
        ServerPlayer first = real.get(0);
        if (now - FIRST_SEEN.computeIfAbsent(first.getUUID(), k -> now) < JOIN_DELAY_MS) return;
        join(server, first, null);
    }

    /** -Dclaude.playAlone=true (a server's JVM arg, off by default): he plays on his own with nobody on: not logged off, joins and respawns with no one, his own "them" (ClaudeEntity.brainTick). */
    public static boolean alone() { return Boolean.getBoolean("claude.playAlone"); }

    /** The server stops: he logs off first. (Vanilla's own round of the list steps over whoever comes after him, his connection closing at once.) */
    public static void onStopping(net.neoforged.neoforge.event.server.ServerStoppingEvent e) {
        ClaudeEntity.any(e.getServer()).ifPresent(c -> logOff(c, Component.translatable("multiplayer.disconnect.server_shutdown")));
    }

    /** Off the way any player goes: his data, memory and what he rides saved, the others told, other mods' log-off handlers run. One of those throwing must not end the server or leave him half in. */
    private static void logOff(ClaudeEntity c, Component why) {
        if (dead == c) dead = null; // (he logs back in to it: join)
        PlayerList list = c.server.getPlayerList();
        com.claudemod.entity.body.Guard.run("his log-off", () -> c.connection.disconnect(why));
        if (!list.getPlayers().contains(c)) return;
        ClaudeMod.LOGGER.warn("[Claude] his log-off stopped half way (another mod's part of it?): saved and out by hand (ClaudeSpawner.logOff)");
        list.saveAll();
        listed(list).remove(c);
        c.serverLevel().removePlayerImmediately(c, net.minecraft.world.entity.Entity.RemovalReason.UNLOADED_WITH_PLAYER);
    }

    /** He died: respawn in a moment (his things stay where he fell, like any player's). */
    public static boolean pendingRespawn(ClaudeEntity c) { return dead == c; }
    static void respawnSoon(ClaudeEntity c) {
        dead = c;
        respawnAt = c.getServer() == null ? 0 : c.getServer().getTickCount() + RESPAWN_DELAY_TICKS;
    }

    private static void respawn(MinecraftServer server) {
        ClaudeEntity old = dead;
        dead = null;
        ServerPlayer owner = old.getTarget() instanceof ServerPlayer sp && !sp.isRemoved() ? sp
                : server.getPlayerList().getPlayers().stream().filter(p -> !(p instanceof ClaudeEntity)).findFirst().orElse(null);
        if (owner == null && !alone()) { logOff(old, Component.literal("nobody to play with")); return; } // (they left before he was back: saved dead, like any player who quits on the death screen; his last save had him alive with the pack that lies on the ground)
        listed(server.getPlayerList()).remove(old); old.serverLevel().removePlayerImmediately(old, net.minecraft.world.entity.Entity.RemovalReason.KILLED); // the old body out as a respawn takes it (PlayerList.respawn), not a log-off: other mods drop or save a player's own things when he leaves, and a dead player never left
        join(server, owner, old);
    }

    /** Brings Claude into the game near them (or back where he logged off, if that's near them). */
    public static ClaudeEntity join(MinecraftServer server, ServerPlayer owner, ClaudeEntity respawnOf) { // (owner null: playing alone, nobody on)
        ServerLevel level = owner != null ? owner.serverLevel() : server.overworld();
        GameProfile profile = profile();
        ClaudeEntity c = new ClaudeEntity(server, level, profile);
        c.tickCount = Math.max(c.tickCount, clock); // (his clock goes on in any new body: the static stamps of the last one read a fresh 0 as "just now" for as long as that session ran)
        FakeConnection connection = new FakeConnection();
        PlayerList list = server.getPlayerList();

        boolean saved = respawnOf == null && java.nio.file.Files.exists(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR).resolve(profile.getId() + ".dat")); // his own player data: read by the game as it lets him in (enter), the world he logged off in too
        new FakeGameListener(server, connection, c, CommonListenerCookie.createInitial(profile, false)); // sets c.connection

        if (respawnOf != null && !testing) { // a respawn is in his bed's world, else the overworld, like any player: never the world they're in (16:59 he died in the Nether and came back at y 0 in Nether bedrock, then fell out of the world)
            ServerLevel home = respawnOf.getRespawnPosition() != null ? server.getLevel(respawnOf.getRespawnDimension()) : null;
            if (home == null) home = server.overworld();
            if (home != level) { c.setServerLevel(home); level = home; ClaudeMod.LOGGER.info("[Claude] respawning in {}, not where they are", home.dimension().location()); }
        }
        boolean nearThem = saved; // his save says where he is: he logs in there, like any player (the summon command exists for the rest)
        ClaudeMod.LOGGER.info("[Claude] join: his player data {}, {} (ClaudeSpawner.join)", saved ? "found" : "not found", respawnOf != null ? "a respawn" : nearThem ? "logging in there" : "placing him");
        if (!nearThem && respawnOf == null && !testing) { // no player data to log in at: where he last stood, from his own record (every 10 s), if that spot's still a safe stand (live World 15: three restarts put him beside them, once out of his mine at y 20)
            var last = lastSpot(server, owner != null ? owner : c); // (alone: his own record, kept under his own name)
            if (last != null) { ServerLevel ll = (ServerLevel) last[0]; BlockPos lp = (BlockPos) last[1]; if (ll != level) { c.setServerLevel(ll); level = ll; } c.moveTo(lp.getX() + 0.5, lp.getY(), lp.getZ() + 0.5, owner != null ? owner.getYRot() : 0, 0); nearThem = true; ClaudeMod.LOGGER.info("[Claude] join: back where he last stood, {} in {} (his own record) (ClaudeSpawner.join)", lp.toShortString(), ll.dimension().location()); }
        }
        if (!nearThem) {
            BlockPos spot = null;
            BlockPos bed = respawnOf != null ? respawnOf.getRespawnPosition() : null; // slept in a bed: he comes back there, like any player (not into the patrol camped on an AFK player at spawn: six deaths that way)
            if (bed != null && respawnOf.getRespawnDimension() == level.dimension() && level.getBlockState(bed).is(net.minecraft.tags.BlockTags.BEDS)) {
                spot = bed.above();
                for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos q = bed.relative(d); if (level.getBlockState(q).getCollisionShape(level, q).isEmpty() && level.getBlockState(q.above()).getCollisionShape(level, q.above()).isEmpty() && !level.getBlockState(q.below()).getCollisionShape(level, q.below()).isEmpty()) { spot = q; break; } }
                com.claudemod.ClaudeMod.LOGGER.info("[Claude] respawning at his bed at {}", bed.toShortString());
            } else if (respawnOf != null && !testing) { // no bed set: the world spawn, like any player (the user's rule; "near them" put him in their mine's pool 90 blocks from spawn with nothing on him)
                if (bed != null) ClaudeMod.LOGGER.info("[Claude] his respawn point {} in {} has no bed there now ({}): the overworld's spawn (ClaudeSpawner.join)", bed.toShortString(), respawnOf.getRespawnDimension().location(), level.isLoaded(bed) ? level.getBlockState(bed).getBlock().getName().getString() : "not loaded");
                if (level != server.overworld()) { level = server.overworld(); c.setServerLevel(level); } // (the world spawn is the overworld's, always: World 15 22:50 he came back in the Nether at 0, 83, 0)
                BlockPos ws = level.getSharedSpawnPos();
                spot = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ws);
                com.claudemod.ClaudeMod.LOGGER.info("[Claude] no bed: respawning at the world spawn {}", spot.toShortString());
            } else if (respawnOf != null && owner != null) { // (the test box: back beside the mock player, or every stage after a death runs with him at the world spawn)
                spot = ClaudeLife.spotNear(level, owner, 4, 9);
            }
            if (spot == null && owner != null) spot = ClaudeLife.spotNear(level, owner, 4, 9);
            if (spot == null) spot = owner != null ? owner.blockPosition() : level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, level.getSharedSpawnPos()); // (alone with no record: the world spawn, like any new player)
            c.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, owner != null ? owner.getYRot() + 180 : 0, 0);
        }
        if (respawnOf != null) {
            com.claudemod.entity.body.Guard.run("his things carried over his death", () -> c.restoreFrom(respawnOf, false)); // what the game carries over a death: his ender chest, recipe book, the things other mods keep on a player (their clone event), his pack where the world keeps inventories
            if (respawnOf.getRespawnPosition() != null && c.level().dimension() == respawnOf.getRespawnDimension() && level.getBlockState(respawnOf.getRespawnPosition()).is(net.minecraft.tags.BlockTags.BEDS)) c.copyRespawnPosition(respawnOf); // (his bed is his for the next death too)
            for (String tag : respawnOf.getTags()) c.addTag(tag);
            c.copyBrainFrom(respawnOf);
            c.justRespawned = true;
            c.setHealth(c.getMaxHealth());
            c.deathTime = 0;
            c.getFoodData().setFoodLevel(20);
            c.getFoodData().setSaturation(5.0f);
        } else if (!saved && owner != null) {
            migrateOldInventory(c, owner);
        }
        if (!c.getGameProfile().getProperties().containsKey("textures")) ClaudeMod.LOGGER.warn("[Claude] join: his profile has no skin property: clients without the mod see Steve/Alex (ClaudeSpawner.join)"); else ClaudeMod.LOGGER.info("[Claude] join: his profile carries his signed skin ({} chars, signed {}): the player info packet to every client has it (ClaudeSpawner.join)", c.getGameProfile().getProperties().get("textures").iterator().next().value().length(), c.getGameProfile().getProperties().get("textures").iterator().next().hasSignature());
        c.setTarget(owner);
        com.claudemod.entity.life.Bestiary.load(c); // (his record of each kind of mob, kept outside the world: known from his first tick)
        if (respawnOf == null) { enter(server, c);
            if (saved) ClaudeMod.LOGGER.info("[Claude] join: back where he logged off, {} in {} (ClaudeSpawner.join)", c.blockPosition().toShortString(), c.level().dimension().location());
            else if (c.serverLevel() != level) c.teleportTo(level, c.getX(), c.getY(), c.getZ(), c.getYRot(), c.getXRot()); // (a player with no data starts in the overworld)
            if (c.isDeadOrDying()) respawnSoon(c); // logged off dead: the death screen, then his bed or the spawn, like any player
        } else { // the rest of a respawn, as PlayerList.respawn ends it
            byHand(list, c, level::addRespawnedPlayer);
            c.initInventoryMenu();
            try { net.neoforged.neoforge.attachment.AttachmentSync.syncInitialPlayerAttachments(c); net.neoforged.neoforge.event.EventHooks.firePlayerRespawnEvent(c, false); } catch (RuntimeException e) { ClaudeMod.LOGGER.warn("[Claude] a mod's respawn handler failed on him (ClaudeSpawner.join)", e); }
        }
        if (respawnOf == null && owner != null) c.greetAt = 60; // a few seconds after joining: hi, what do you want to do? (alone: nobody to greet)
        if (owner != null) PlayerProfile.setClaude(owner, c.getUUID());
        ClaudeMod.LOGGER.info("[Claude] {} near {} at {}", respawnOf == null ? "joined" : "respawned",
                owner != null ? owner.getGameProfile().getName() : "nobody (playing alone)", c.blockPosition().toShortString());
        return c;
    }

    /** Where he last stood (his own record, saved every 10 s with his mine): {level, cell}, or null if there's none or it isn't a safe stand now (open for feet and head, no fluid, a floor). */
    public static Object[] lastSpot(MinecraftServer server, ServerPlayer owner) {
        var mine = com.claudemod.context.PlayerProfile.mine(owner);
        if (mine == null || !mine.contains("lastPos") || !mine.contains("lastDim")) return null;
        BlockPos lp = BlockPos.of(mine.getLong("lastPos"));
        ServerLevel ll = server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(mine.getString("lastDim"))));
        if (ll == null) return null;
        boolean safe = ll.getBlockState(lp).getCollisionShape(ll, lp).isEmpty() && ll.getBlockState(lp.above()).getCollisionShape(ll, lp.above()).isEmpty() && ll.getFluidState(lp).isEmpty() && ll.getFluidState(lp.above()).isEmpty() && ll.getBlockState(lp.below()).isFaceSturdy(ll, lp.below(), net.minecraft.core.Direction.UP);
        if (!safe) { ClaudeMod.LOGGER.info("[Claude] join: where he last stood, {} in {}, isn't a safe stand now (ClaudeSpawner.lastSpot)", lp.toShortString(), ll.dimension().location()); return null; }
        return new Object[] {ll, lp};
    }

    /** The world a saved player tag puts him in (its Dimension, as the game reads it for any player), or null. */
    public static ServerLevel savedLevel(MinecraftServer server, CompoundTag tag) {
        if (tag == null || !tag.contains("Dimension")) return null;
        return net.minecraft.world.level.dimension.DimensionType.parseLegacy(new com.mojang.serialization.Dynamic<>(net.minecraft.nbt.NbtOps.INSTANCE, tag.get("Dimension"))).result().map(server::getLevel).orElse(null);
    }

    /**
     * Into the game the way the game lets every player in (PlayerList.placeNewPlayer): his data read, the data packs synced to him, the login
     * told, and whatever another mod hangs on any step of it done for him too. Put in the list by hand he skipped all that but the login event:
     * a mod that makes each player's record as they are placed had none for him, and threw on every kill of his (rr-audit 18:10:43 12-21, stage 2848).
     */
    private static void enter(MinecraftServer server, ClaudeEntity c) {
        PlayerList list = server.getPlayerList();
        com.claudemod.director.PlaceCard.ready(list.getServer()); // (the structures' cards read in the background while he settles in)
        server.doRunTask(new net.minecraft.server.TickTask(server.getTickCount(), () -> { // (a real player comes in by a task of the server's, and what a mod hands to the server meanwhile waits till he's in; from the middle of a tick it ran at once, before he had a connection: the guild's greeting, 12-23)
            try { list.placeNewPlayer(new FakeConnection(), c, CommonListenerCookie.createInitial(c.getGameProfile(), false)); }
            catch (RuntimeException e) { ClaudeMod.LOGGER.warn("[Claude] a mod's part of his login failed: in by hand from there (ClaudeSpawner.enter)", e); } }));
        if (!list.getPlayers().contains(c) || c.serverLevel().getEntity(c.getUUID()) != c) byHand(list, c, c.serverLevel()::addNewPlayer);
    }
    /** Into the player list and the world, no more. */
    private static void byHand(PlayerList list, ClaudeEntity c, java.util.function.Consumer<ServerPlayer> place) {
        if (!list.getPlayers().contains(c)) addToPlayerList(list, c);
        list.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(c)));
        place.accept(c);
    }

    /** For the automated tests: Claude in the game at a spot, with nobody to play with (he just runs the tasks he's given). */
    public static ClaudeEntity joinAt(MinecraftServer server, ServerLevel level, BlockPos at) {
        GameProfile profile = profile();
        ClaudeEntity c = new ClaudeEntity(server, level, profile);
        new FakeGameListener(server, new FakeConnection(), c, CommonListenerCookie.createInitial(profile, false));
        enter(server, c);
        c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        c.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        return c;
    }

    /** The player list keeps its players private (they normally only arrive over the network). */
    @SuppressWarnings("unchecked")
    private static List<ServerPlayer> listed(PlayerList list) {
        try { Field players = PlayerList.class.getDeclaredField("players"); players.setAccessible(true); return (List<ServerPlayer>) players.get(list); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Claude: couldn't read the player list", e); }
    }
    @SuppressWarnings("unchecked")
    private static void addToPlayerList(PlayerList list, ServerPlayer c) {
        try {
            listed(list).add(c);
            Field byUuid = PlayerList.class.getDeclaredField("playersByUUID");
            byUuid.setAccessible(true);
            ((Map<UUID, ServerPlayer>) byUuid.get(list)).put(c.getUUID(), c);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Claude: couldn't add him to the player list", e);
        }
    }

    /** What the old (mob) Claude was carrying moves into his player inventory, once. */
    private static void migrateOldInventory(ClaudeEntity c, ServerPlayer owner) {
        var old = PlayerProfile.inventory(owner);
        if (old == null || old.isEmpty()) return;
        SimpleContainer box = new SimpleContainer(36);
        box.fromTag(old, c.registryAccess());
        int moved = 0;
        for (int i = 0; i < box.getContainerSize(); i++) {
            ItemStack s = box.getItem(i);
            if (s.isEmpty()) continue;
            moved += s.getCount();
            ItemStack rest = c.inventory.add(s);
            if (!rest.isEmpty()) c.drop(rest, false);
        }
        PlayerProfile.setInventory(owner, null);
        ClaudeMod.LOGGER.info("[Claude] moved {} items from his old inventory into his player inventory", moved);
    }

    /** New session: he joins again. */
    static int clock; // the highest tick count a body of his has had since the game was launched
    public static void clear() {
        FIRST_SEEN.clear();
        dead = null;
        nextTick = 0; // a reopened world's tick count starts over: don't wait out the last session's countdown
        respawnAt = 0;
    }
}
