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
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Claude, and whoever else of his kind the settings name, joins your world a few seconds after you do, as a real player: join message, tab list, his own save
 * (inventory, where he was, health, hunger). When he dies he respawns near you a moment later; when nobody
 * real is online he leaves. On shutdown the game saves and removes him like any player.
 */
public final class ClaudeSpawner {
    private static final int CHECK_EVERY_TICKS = 100;
    private static final long JOIN_DELAY_MS = 8_000L;
    private static final int RESPAWN_DELAY_TICKS = 20;
    private static final Map<UUID, Long> FIRST_SEEN = new ConcurrentHashMap<>();
    /** Who of them looks at the death screen, and the tick he presses the button at. */
    private static final Map<ClaudeEntity, Integer> DEAD = new java.util.IdentityHashMap<>();
    /** Set by the automated in-game tests: don't auto-join or log him off for having nobody to play with. */
    public static boolean testing = false;
    private static int nextTick = 0;

    private ClaudeSpawner() {}

    /** Whose model this is, or whom this player is named after: the name of their skin (textures/entity). Empty: nobody's we know. */
    public static String maker(String of) {
        String s = of.toLowerCase(java.util.Locale.ROOT);
        return s.matches(".*(claude|opus|sonnet|haiku|fable|anthropic).*") ? "claude" : s.matches(".*(gpt|codex|openai).*") ? "chatgpt" : s.matches(".*(gemini|gemma|agy).*") ? "gemini" : s.contains("grok") ? "grok" : "";
    }
    /** Everyone who plays here with a mind of an AI's: Claude, and whom the setting moreBots names. Over the mod's own API it's Claude who thinks for all of them: nobody named after another maker's model then. */
    public static List<String> names() {
        return java.util.stream.Stream.concat(java.util.stream.Stream.of(ClaudeEntity.NAME), java.util.Arrays.stream(Config.MORE_BOTS.get().split(",")).map(String::trim).filter(n -> n.matches("\\w{3,16}") && !n.equalsIgnoreCase(ClaudeEntity.NAME) && (com.claudemod.mind.Mind.session() || maker(n).isEmpty() || maker(n).equals("claude")))).distinct().toList();
    }
    /** The name of the player whose companion he is (the setting companions). Null: nobody's, he plays with whoever is on. */
    @org.jetbrains.annotations.Nullable public static String person(String name) {
        for (String s : Config.COMPANIONS.get().split(",")) { String[] p = s.split("=", 2); if (p.length == 2 && p[0].trim().equalsIgnoreCase(name) && !p[1].isBlank()) return p[1].trim(); }
        return null;
    }
    public static boolean companion(ClaudeEntity c, ServerPlayer of) { return of.getGameProfile().getName().equalsIgnoreCase(person(c.getGameProfile().getName())); }
    /** Whom he plays with, of those who are on: his own person if he's somebody's companion, else the first. Null: nobody he'd be here for. */
    private static ServerPlayer with(String name, List<ServerPlayer> real) { String his = person(name); return real.stream().filter(p -> his == null || p.getGameProfile().getName().equalsIgnoreCase(his)).findFirst().orElse(null); }
    private static List<String> away = List.of();
    public static GameProfile profile() { return profile(ClaudeEntity.NAME); }
    /** The same profile every time, so his player data (inventory, position) carries over between sessions. */
    public static GameProfile profile(String name) {
        GameProfile p = new GameProfile(UUIDUtil.createOfflinePlayerUUID(name), name);
        if (name.equals(ClaudeEntity.NAME)) p.getProperties().put("textures", new com.mojang.authlib.properties.Property("textures", SKIN_VALUE, SKIN_SIGNATURE)); // his skin for any client, the mod or not (a client with the mod draws its HD skin over it: ClaudeSkinMixin)
        return p;
    }
    /** His skin as a Mojang-signed texture (the 64x64 of his skin, MineSkin unlisted, 12-20): public data, every vanilla client checks the signature and draws it. */
    static final String SKIN_VALUE = "ewogICJ0aW1lc3RhbXAiIDogMTc5Nzc5Mzg1ODkxNywKICAicHJvZmlsZUlkIiA6ICJiODNhOGQ3NzNlMGU0MmQ2YmM1OGRlZjNiZGYxY2U1NSIsCiAgInByb2ZpbGVOYW1lIiA6ICJTYXNzc3VoZnJhc3MiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjEyM2RiNTI2NDE3NGU3MGE3NWNhNzNmNGYwNjMwOWYxZTNjMWU5ODdiMzAyZTNjMDczNTc5ODVhYTA4NWYwIgogICAgfQogIH0KfQ==";
    static final String SKIN_SIGNATURE = "jy0R1z4ghXx2BEBCswJiH6O1VsmeSxrixRX9vP+HR1G7syfx2/Emm93KZG7CBOo5MFxdM/KPmz6aG1JN8ju8lNpk6puygHJRa3Fe6zIIPYgKbeFWHLxec8vvlRHn/OQ8L1J64mv3bD0arYc1/0ws2gKKjjZ/U9rbOo7M2pbfe7wjk1t+mj7KkSqz39HcsIMHmmYWFwvnibiKrmSf1EWU9EN9TkwBOuc5wwl+HgZ8/VAolDZdQZ9Okv13qSpHGhnZtb5/n8jyNd/LKPNA/eGWZwwUdsla5TqqaR0wWrw1DBbhXL/CXDDIxNs8aFFW8CVvm+Sno6DoW+wK/r+RWc9szqbQgZ+r/jdA36S6H12XdD+epgok6QHvHqZtuE323qMA3r5f7J1WTROZ/JocQj01LCMSX2N/JJZ2jXNiXT0b3kXoTS9ymEf5rGfz/IGaIOgAPdSwrc47dzIiWoyIEmmNT5YUs0CKGbdZH8WDOcGYEGs8zXkprqDzMfAtJ5pLhs/Ovb/7G8b9PNck7j3XlEHekaOt+F02zPE/mHoOgixUISoO7YjPAZS1BD6ncDiBLazNbXsAX6cHcU2mDtYXc/H9hSo0rGyqvC8ho4mym/qa+ILJPi4joDHzQstkpA6komRSCt/UkzUQxF5dVhrofitLyFxwTl28n6ny4njEQLwHmI0=";

    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer(); if (server.getTickCount() % 20 == 1) com.claudemod.director.Lore.ahead(server.overworld());
        for (var d : List.copyOf(DEAD.entrySet())) if (server.getTickCount() >= d.getValue()) respawn(server, d.getKey());
        for (ServerPlayer p : List.copyOf(server.getPlayerList().getPlayers())) if (p instanceof ClaudeEntity c) com.claudemod.entity.body.Guard.run("his connection's tick", c.connection::tick);
        if (testing || server.getTickCount() < nextTick) return;
        nextTick = server.getTickCount() + CHECK_EVERY_TICKS;

        List<ServerPlayer> real = server.getPlayerList().getPlayers().stream()
                .filter(p -> !(p instanceof ClaudeEntity)).toList(); // who is on the death screen counts, and a spectator: the user watching him play is still someone to play with (he used to log off the moment they switched to spectator)
        if (Boolean.getBoolean("claude.hostSpectator")) for (ServerPlayer p : real) if (p.addTag("claude_spectator_set")) { // once per player (the tag sticks with them) // dev run only (build.gradle live): the user watches, cheats on
            server.getPlayerList().op(p.getGameProfile());
            p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            ClaudeMod.LOGGER.info("[Claude] {} made op and set to spectator (claude.hostSpectator)", p.getGameProfile().getName());
        }
        // nobody to play with, or his own person gone: he logs off too (saved like any player) and comes back with them
        if (!alone()) for (ClaudeEntity c : all(server)) if (with(c.getGameProfile().getName(), real) == null) logOff(c, Component.literal(real.isEmpty() ? "nobody to play with" : person(c.getGameProfile().getName()) + " isn't on"));
        if (real.isEmpty() && !alone()) return;
        if (Config.ENABLE_LLM.get() && !com.claudemod.mind.Mind.session() && Config.ANTHROPIC_API_KEY.get().isBlank()) return; // (nobody to think for him: he stays out. Whoever has the mod for the skins alone finds no dummy in their own worlds; the log says why at the start)
        List<String> names = names(); all(server).stream().filter(c -> !names.contains(c.getGameProfile().getName())).forEach(c -> logOff(c, Component.literal("not asked to play any more"))); // (taken out of moreBots while the server runs; till 12-28 he stayed till its next start)
        List<String> out = alone() ? List.of() : names.stream().filter(n -> with(n, real) == null).toList(); if (!out.equals(away)) { away = out; ClaudeMod.LOGGER.info("[Claude] not in the game while their own person isn't on: {} (ClaudeSpawner.onServerTick)", out.stream().map(n -> n + " (" + person(n) + ")").toList()); }
        String next = !Config.ENABLE_SPAWN.get() ? null : names.stream().filter(n -> !out.contains(n) && server.getPlayerList().getPlayer(profile(n).getId()) == null && DEAD.keySet().stream().noneMatch(c -> c.getGameProfile().getName().equals(n)) && !server.getPlayerList().getBans().isBanned(profile(n))).findFirst().orElse(null);
        if (next == null) return; // (one at a time; the whitelist isn't asked: it knows accounts, and his is none)
        long now = System.currentTimeMillis();
        ServerPlayer first = with(next, real); if (first == null) { join(server, null, next); return; } // playing alone: in with nobody on, at his saved spot (else the world spawn)
        if (now - FIRST_SEEN.computeIfAbsent(first.getUUID(), k -> now) < JOIN_DELAY_MS) return;
        join(server, first, next);
    }
    public static List<ClaudeEntity> all(MinecraftServer server) { return server.getPlayerList().getPlayers().stream().filter(ClaudeEntity.class::isInstance).map(ClaudeEntity.class::cast).toList(); }

    /** -Dclaude.playAlone=true (a server's JVM arg, off by default): he plays on his own with nobody on: not logged off, joins and respawns with no one, his own "them" (ClaudeEntity.brainTick). */
    public static boolean alone() { return Boolean.getBoolean("claude.playAlone"); }

    /** The server stops: he logs off first. (Vanilla's own round of the list steps over whoever comes after him, his connection closing at once.) */
    public static void onStopping(net.neoforged.neoforge.event.server.ServerStoppingEvent e) {
        all(e.getServer()).forEach(c -> logOff(c, Component.translatable("multiplayer.disconnect.server_shutdown")));
    }

    /** Off the way any player goes: his data, memory and what he rides saved, the others told, other mods' log-off handlers run. One of those throwing must not end the server or leave him half in. */
    private static void logOff(ClaudeEntity c, Component why) {
        DEAD.remove(c); // (he logs back in to it: join)
        PlayerList list = c.server.getPlayerList();
        com.claudemod.entity.body.Guard.run("his log-off", () -> c.connection.disconnect(why));
        if (!list.getPlayers().contains(c)) return;
        ClaudeMod.LOGGER.warn("[Claude] his log-off stopped half way (another mod's part of it?): saved and out by hand (ClaudeSpawner.logOff)");
        list.saveAll();
        listed(list).remove(c);
        c.serverLevel().removePlayerImmediately(c, net.minecraft.world.entity.Entity.RemovalReason.UNLOADED_WITH_PLAYER);
    }

    /** He looks at the death screen, or at the credits past the End: a second on he's out of it, as a player presses the button there. */
    public static boolean pendingRespawn(ClaudeEntity c) { return DEAD.containsKey(c); }
    static void respawnSoon(ClaudeEntity c) {
        DEAD.put(c, c.getServer() == null ? 0 : c.getServer().getTickCount() + RESPAWN_DELAY_TICKS);
    }

    /** The button, and the game does the rest as for anyone: where he comes back, an anchor's charge, hardcore, what other mods hang on it (PlayerList.respawn; his new body: HisNewBodyMixin, ClaudeEntity.restoreFrom). */
    private static void respawn(MinecraftServer server, ClaudeEntity old) {
        DEAD.remove(old);
        PlayerList list = server.getPlayerList();
        ServerPlayer owner = old.getTarget() instanceof ServerPlayer sp && !sp.isRemoved() ? sp
                : with(old.getGameProfile().getName(), list.getPlayers().stream().filter(p -> !(p instanceof ClaudeEntity)).toList());
        if (owner == null && !alone()) { logOff(old, Component.literal("nobody to play with")); return; } // (they left before he was back: saved dead, like any player who quits on the death screen; his last save had him alive with the pack that lies on the ground)
        boolean died = !old.wonGame;
        com.claudemod.entity.body.Guard.run("his respawn", () -> old.connection.handleClientCommand(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN)));
        if (!(list.getPlayer(old.getUUID()) instanceof ClaudeEntity c) || c == old) return;
        c.connection.player = c; // (another mod's part of it that threw came before this)
        c.setTarget(owner);
        if (testing && died && owner != null) { BlockPos by = ClaudeLife.spotNear(owner.serverLevel(), owner, 4, 9); if (by == null) by = owner.blockPosition(); c.teleportTo(owner.serverLevel(), by.getX() + 0.5, by.getY(), by.getZ() + 0.5, owner.getYRot() + 180, 0); } // (the test box: back beside the mock player, or every stage after a death runs with him at the world spawn)
        ClaudeMod.LOGGER.info("[Claude] {} at {} in {} (ClaudeSpawner.respawn)", died ? "respawned" : "home from the End", c.blockPosition().toShortString(), c.level().dimension().location());
    }

    /** Brings Claude into the game near them (or back where he logged off, if that's near them). */
    public static ClaudeEntity join(MinecraftServer server, ServerPlayer owner) { return join(server, owner, ClaudeEntity.NAME); }
    public static ClaudeEntity join(MinecraftServer server, ServerPlayer owner, String name) { // (owner null: playing alone, nobody on)
        ServerLevel level = owner != null ? owner.serverLevel() : server.overworld();
        GameProfile profile = profile(name);
        ClaudeEntity c = new ClaudeEntity(server, level, profile);
        c.tickCount = Math.max(c.tickCount, clock); // (his clock goes on in any new body: the static stamps of the last one read a fresh 0 as "just now" for as long as that session ran)

        boolean saved = java.nio.file.Files.exists(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR).resolve(profile.getId() + ".dat")); // his own player data: read by the game as it lets him in (enter), the world he logged off in too
        new FakeGameListener(server, new FakeConnection(), c, cookie(c)); // sets c.connection
        boolean nearThem = saved; // his save says where he is: he logs in there, like any player (the summon command exists for the rest)
        ClaudeMod.LOGGER.info("[Claude] join: his player data {}, {} (ClaudeSpawner.join)", saved ? "found" : "not found", nearThem ? "logging in there" : "placing him");
        if (!nearThem && !testing) { // no player data to log in at: where he last stood, from his own record (every 10 s), if that spot's still a safe stand (live World 15: three restarts put him beside them, once out of his mine at y 20)
            var last = lastSpot(server, c);
            if (last != null) { ServerLevel ll = (ServerLevel) last[0]; BlockPos lp = (BlockPos) last[1]; if (ll != level) { c.setServerLevel(ll); level = ll; } c.moveTo(lp.getX() + 0.5, lp.getY(), lp.getZ() + 0.5, owner != null ? owner.getYRot() : 0, 0); nearThem = true; ClaudeMod.LOGGER.info("[Claude] join: back where he last stood, {} in {} (his own record) (ClaudeSpawner.join)", lp.toShortString(), ll.dimension().location()); }
        }
        if (!nearThem) {
            BlockPos spot = owner != null ? ClaudeLife.spotNear(level, owner, 4, 9) : null;
            if (spot == null) spot = owner != null ? owner.blockPosition() : level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, level.getSharedSpawnPos()); // (alone with no record: the world spawn, like any new player)
            c.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, owner != null ? owner.getYRot() + 180 : 0, 0);
        }
        if (!saved && owner != null && name.equals(ClaudeEntity.NAME)) {
            migrateOldInventory(c, owner);
        }
        if (!c.getGameProfile().getProperties().containsKey("textures")) ClaudeMod.LOGGER.warn("[Claude] join: his profile has no skin property: clients without the mod see Steve/Alex (ClaudeSpawner.join)"); else ClaudeMod.LOGGER.info("[Claude] join: his profile carries his signed skin ({} chars, signed {}): the player info packet to every client has it (ClaudeSpawner.join)", c.getGameProfile().getProperties().get("textures").iterator().next().value().length(), c.getGameProfile().getProperties().get("textures").iterator().next().hasSignature());
        c.setTarget(owner);
        com.claudemod.entity.life.Bestiary.load(c); // (his record of each kind of mob, kept outside the world: known from his first tick)
        enter(server, c);
        if (saved) ClaudeMod.LOGGER.info("[Claude] join: back where he logged off, {} in {} (ClaudeSpawner.join)", c.blockPosition().toShortString(), c.level().dimension().location());
        else if (c.serverLevel() != level) c.teleportTo(level, c.getX(), c.getY(), c.getZ(), c.getYRot(), c.getXRot()); // (a player with no data starts in the overworld)
        if (c.isDeadOrDying()) respawnSoon(c); // logged off dead: the death screen, then his bed or the spawn, like any player
        if (owner != null) c.greetAt = 60; // a few seconds after joining: hi, what do you want to do? (alone: nobody to greet)
        if (owner != null) PlayerProfile.setClaude(owner, c.getUUID());
        ClaudeMod.LOGGER.info("[Claude] {} joined near {} at {}", name, owner != null ? owner.getGameProfile().getName() : "nobody (playing alone)", c.blockPosition().toShortString());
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
            try { list.placeNewPlayer(new FakeConnection(), c, cookie(c)); }
            catch (RuntimeException e) { ClaudeMod.LOGGER.warn("[Claude] a mod's part of his login failed: in by hand from there (ClaudeSpawner.enter)", e); } }));
        if (!list.getPlayers().contains(c) || c.serverLevel().getEntity(c.getUUID()) != c) byHand(list, c, c.serverLevel()::addNewPlayer);
    }
    /** What the server knows of his game from before it lets him in: NeoForge on it, and its settings. */
    public static CommonListenerCookie cookie(ServerPlayer p) { return new CommonListenerCookie(p.getGameProfile(), 0, p.clientInformation(), false, net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE); }
    /** Into the player list and the world, no more. */
    private static void byHand(PlayerList list, ClaudeEntity c, java.util.function.Consumer<ServerPlayer> place) {
        if (!list.getPlayers().contains(c)) addToPlayerList(list, c);
        list.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(c)));
        place.accept(c);
    }

    /** For the automated tests: Claude in the game at a spot, with nobody to play with (he just runs the tasks he's given). */
    public static ClaudeEntity joinAt(MinecraftServer server, ServerLevel level, BlockPos at) { return joinAt(server, level, at, ClaudeEntity.NAME); }
    public static ClaudeEntity joinAt(MinecraftServer server, ServerLevel level, BlockPos at, String name) {
        GameProfile profile = profile(name);
        ClaudeEntity c = new ClaudeEntity(server, level, profile);
        new FakeGameListener(server, new FakeConnection(), c, cookie(c));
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
        DEAD.clear();
        nextTick = 0; // a reopened world's tick count starts over: don't wait out the last session's countdown
    }
}
