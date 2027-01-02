package com.claudemod.body;

import com.claudemod.Config;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import com.claudemod.mind.Mind;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** His body: one move at a time, by a player's keys. It does what it's told, exactly, and says what came of it. */
public final class Body {
    /** The tools of his hands, each from its own file. */
    static final List<Act> ACTS = java.util.stream.Stream.concat(java.util.stream.Stream.of(Walk.GO, Dig.ACT, Tunnel.ACT, Routine.ACT, Tidy.ACT, Place.ACT, Shut.ACT, Build.ACT, PickUp.ACT, Collect.ACT, Pack.THROW, Pack.HOLD, Box.STORE, Fight.FIGHT, Reflex.STANCE, Mine.ACT), Hand.ACTS.stream()).toList();

    /** A stage's: this body, whatever the config says. */
    public static boolean test; /** How often a mod's own code ran into its limit (Client.run), for the tests. */ public static int cut; /** A scene's: what any tool of his does instead of its own. */ public static java.util.function.Supplier<Move> stand;
    /** The thread his client runs on just now: in place of the server's, which stands still meanwhile (Client.turn), or that one itself (Client.run); null: it doesn't. */ public static volatile Thread lent;
    public static void off(PlayerEvent.PlayerLoggedOutEvent e) { if (e.getEntity() instanceof ClaudeEntity g) Client.off(g); }
    public static boolean on() { return (test || "new".equalsIgnoreCase(Config.BODY.get())) && Mind.leads(); }
    /** His part of what one tick of the server's has for long work: they all share it. (The bots' server, 12-28: 15 ms for a way and 25 for his mods' code to each of four, and a tick has 50.) */
    public static long share(net.minecraft.server.level.ServerPlayer p, long ns) { return ns / Math.max(1, p.server.getPlayerList().getPlayers().stream().filter(ClaudeEntity.class::isInstance).count()); }
    public static Body of(ClaudeEntity g) { if (g.body == null) g.body = new Body(g); return g.body; }

    /** What is somebody's stands till a call of his names it: one word, the same for every tool that breaks or takes. */
    static final String THEIRS = "\"theirs\":{\"type\":\"boolean\",\"description\":\"true: also what is somebody's, a building's, or a log no tree grew. Left out, that stays and you hear why\"}";
    static boolean theirs(JsonObject in) { return in.has("theirs") && in.get("theirs").getAsBoolean(); }

    private final ClaudeEntity g;
    Move move; /** The row of his own calls that one is a step of. */ Routine row; /** The table one `craft` left standing for the next. */ Station table;
    /** With each move a call of his made: how he wants it done. A `routine`'s step has its own. */ private final Map<Move, Order> orders = new java.util.WeakHashMap<>(); private Order order = Order.NONE;
    /** What holds for whoever picks something now: the word of the call whose move has its turn. */
    static Order order(ClaudeEntity g) { return of(g).order; }
    <T> T by(Order o, java.util.function.Supplier<T> does) { Order was = order; order = o; try { return does.get(); } finally { order = was; } }
    public <T> T as(Move m, java.util.function.Supplier<T> does) { return by(orders.getOrDefault(m, Order.NONE), does); }
    /** Why that block had better stay, or null: the one question before he breaks anything. */
    static String stays(ClaudeEntity g, BlockPos p) { Order o = order(g); return o.off(g.level().getBlockState(p)) ? "what you keep your hands off" : o.keeps != null && o.keeps.test(p) ? "as you drew it (dug out you couldn't set it again)" : o.theirs ? null : com.claudemod.entity.life.Owners.stays(g, p); }
    /** The last one he dug at: one that begins at its end goes on with it. */ Tunnel tunnel;
    public final Reflex reflex; Fall fall; /** What led to his last death, for the one who came back. */ public String fell() { return fall.word; } /** Fall.carried. */ public net.minecraft.world.phys.Vec3 carried() { return fall.carried; }
    /** What was pressed last. */
    public Keys keys;
    /** Keys put in by hand, and nothing of his own beside them: the twin run (client/Twin). */
    public java.util.function.Consumer<Keys> raw;
    /** What his order alone pressed in that tick: what differs was his body's own (strays). */
    Keys his = new Keys();
    final Dig.Button left = new Dig.Button();
    /** What he has seen, in the world he's in and in each. */
    /** Where he last saw each creature he was out looking for (Until): one behind a leaf as he set off was "new" half a second later, trip after trip. */
    final Map<java.util.UUID, net.minecraft.world.phys.Vec3> met = new HashMap<>();
    public Seen seen; private final Seen.Kept all;
    /** What he set only to get somewhere, and what it was, in the world he's in and in each: like what he has seen it outlasts a death and a restart (dragon run 12-24, 04:11: 40 of his stood there, and `tidy` said none did). */
    public Map<BlockPos, net.minecraft.world.level.block.Block> set;
    /** What carries him as he stands on it, a belt say, and when he felt it last; and when he found out about a new one. */
    final Map<net.minecraft.world.level.block.Block, Integer> drags = new HashMap<>(); int dragged = -1;
    /** Somebody else's code moved him by that, and no step of his own did: what his feet are on carries him. (01-02: he ran 12 s against a belt as fast as he is, a free floor beside it.) shortcut: one that only adds to his speed isn't told from a wind; then it's what slows or helps him. */
    public void carries(net.minecraft.world.level.block.state.BlockState b, net.minecraft.world.phys.Vec3 by) {
        if (by.horizontalDistance() < 0.04 || b.isAir() || g.isPassenger() || g.deck().near()) return;
        drags.values().removeIf(t -> g.tickCount - t > 12000); if (drags.put(b.getBlock(), g.tickCount) != null) return; dragged = g.tickCount; com.claudemod.ClaudeMod.LOGGER.info("[Claude body] the {} under him carries him {} a tick, at {} (Body.carries)", Way.name(b), by, g.position());
    }
    /** What a reflex of his set between him and one that was after him, and when: a job that was on by then doesn't take it out again. */
    final java.util.Map<BlockPos, Integer> cover = new java.util.HashMap<>();
    /** What he did and ran into, for himself. */ Trace trace; /** The reflexes he wrote himself. */ Mine mine;
    private ResourceKey<Level> world; /** What he sat on a tick ago. */ private net.minecraft.world.entity.Entity seat;

    private Body(ClaudeEntity g) { this(g, new Seen.Kept(new HashMap<>(), new HashMap<>())); }
    private Body(ClaudeEntity g, Seen.Kept all) { this.g = g; this.all = all; Seen.ALL.put(g.getUUID(), all); reflex = new Reflex(g); fall = new Fall(g); trace = new Trace(g); mine = new Mine(g); in(g.level().dimension()); Mods.ready(); }
    /** The same him, after a death. */
    public Body(ClaudeEntity g, Body was) { this(g, was.all); fall = new Fall(g, was.fall); trace = new Trace(g, was.trace); }
    /** What of him stays over a restart: all he has seen, in a file beside the game's own of him. (Megabytes after a long run: packed and written off the server's thread. How he stands: Reflex.word.) */
    public static void keep(PlayerEvent.SaveToFile e) {
        if (e.getEntity() instanceof ClaudeEntity g && g.body != null) keep(g.body.all, e.getPlayerFile("seen").toPath());
    }
    /** The server stops, and one of his kind isn't in: what has changed since stands nowhere else. shortcut: a crash loses it, write it along with the world once that happens. */
    public static void keep(net.neoforged.neoforge.event.server.ServerStoppingEvent e) { Seen.ALL.forEach((id, k) -> { if (e.getServer().getPlayerList().getPlayer(id) == null) keep(k, seen(e.getServer()).resolve(id + ".seen")); }); }
    private static java.nio.file.Path seen(net.minecraft.server.MinecraftServer s) { return s.getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR); }
    private static void keep(Seen.Kept k, java.nio.file.Path f) {
        long t = System.nanoTime(); CompoundTag all = new CompoundTag(); int n = 0; for (var w : k.worlds().entrySet()) { long[] a = w.getValue().save(); all.putLongArray(w.getKey().toString(), a); all.put(w.getKey() + " was", w.getValue().more()); n += a.length / 65; }
        for (var w : k.sets().entrySet()) { var by = new HashMap<net.minecraft.world.level.block.Block, List<Long>>(); w.getValue().forEach((p, b) -> by.computeIfAbsent(b, x -> new java.util.ArrayList<>()).add(p.asLong())); CompoundTag c = new CompoundTag(); by.forEach((b, at) -> c.putLongArray(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).toString(), at)); all.put(w.getKey() + " set", c); }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] what he has seen, kept: {} sections, {} KB, {} ms of the server's (Body.keep)", n, n / 2, (System.nanoTime() - t) / 100000 / 10.0);
        kept = kept.thenRunAsync(() -> { try { var next = f.resolveSibling(f.getFileName() + "_new"); NbtIo.writeCompressed(all, next); Util.safeReplaceFile(f, next, f.resolveSibling(f.getFileName() + "_old")); } catch (IOException | RuntimeException x) { com.claudemod.ClaudeMod.LOGGER.warn("[Claude body] what he has seen couldn't be written: {} (Body.keep)", x.toString()); } }, Util.ioPool());
    }
    private static CompletableFuture<Void> kept = CompletableFuture.completedFuture(null); // (one after the other)
    public static void back(PlayerEvent.LoadFromFile e) {
        if (!(e.getEntity() instanceof ClaudeEntity g)) return; Seen.Kept k = e.getPlayerUUID().equals(g.getStringUUID()) ? Seen.ALL.get(g.getUUID()) : null; if (k == null) k = read(e.getPlayerFile("seen").toPath()); if (k != null) g.body = new Body(g, k);
    }
    /** The server starts: from now on what changes counts, whether he's in or not. */
    public static void open(net.minecraft.server.MinecraftServer s) {
        kept.join(); Seen.ALL.clear(); long t = System.nanoTime(); try (var l = java.nio.file.Files.newDirectoryStream(seen(s), "*.seen")) { for (var f : l) { Seen.Kept k = read(f); if (k != null) Seen.ALL.put(java.util.UUID.fromString(f.getFileName().toString().replace(".seen", "")), k); } }
        catch (java.nio.file.NoSuchFileException x) { /* (a new world) */ } catch (IOException | RuntimeException x) { com.claudemod.ClaudeMod.LOGGER.warn("[Claude body] what he has seen couldn't be looked for: {} (Body.open)", x.toString()); }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] what he has seen, there again: {} of his kind, {} ms (Body.open)", Seen.ALL.size(), (System.nanoTime() - t) / 1_000_000);
    }
    private static Seen.Kept read(java.nio.file.Path f) {
        kept.join(); if (!java.nio.file.Files.exists(f)) return null;
        try { CompoundTag all = NbtIo.readCompressed(f, NbtAccounter.unlimitedHeap()); Map<net.minecraft.resources.ResourceLocation, Seen> worlds = new HashMap<>(); var sets = new HashMap<String, Map<BlockPos, net.minecraft.world.level.block.Block>>();
            for (String w : all.getAllKeys()) if (w.endsWith(" was")) continue; else if (all.get(w) instanceof CompoundTag c) { var set = new java.util.LinkedHashMap<BlockPos, net.minecraft.world.level.block.Block>(); for (String b : c.getAllKeys()) for (long p : c.getLongArray(b)) set.put(BlockPos.of(p), net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse(b))); sets.put(w.replace(" set", ""), set); } else { Seen s = new Seen(all.getLongArray(w)); s.more(all.getCompound(w + " was")); worlds.put(net.minecraft.resources.ResourceLocation.parse(w), s); }
            return new Seen.Kept(worlds, sets); }
        catch (IOException | RuntimeException x) { com.claudemod.ClaudeMod.LOGGER.warn("[Claude body] what he has seen couldn't be read: {} (Body.read)", x.toString()); return null; }
    }
    private void in(ResourceKey<Level> world) { ore.clear(); seen = all.worlds().computeIfAbsent(world.location(), w -> new Seen(new long[0])); set = all.sets().computeIfAbsent(world.location().toString(), w -> new java.util.LinkedHashMap<>()); }

    /** Where he last looked about him: what's next to him as he goes by he has seen, asked for or not. (The roof of his own tunnel he hadn't, 12-25 00:12:24) */
    private BlockPos around;
    /** Ore he has come to see and hasn't been told of. (Main, 12-25: it showed behind the one he took, and he went on past it) */
    final java.util.Set<BlockPos> ore = new java.util.LinkedHashSet<>();
    /** What of it still stands, for a job's end; "" for none. */
    public static String ore(ClaudeEntity g) { if (!on()) return ""; Body b = of(g); b.look(); var l = b.ore.stream().filter(p -> com.claudemod.entity.life.FarSight.there(g.level(), p) && g.level().getBlockState(p).is(net.neoforged.neoforge.common.Tags.Blocks.ORES)).toList(); b.ore.clear(); return l.isEmpty() ? "" : " Ore new to your eyes: " + Way.names(g, l) + "."; }
    private void look() { around = g.blockPosition(); Way w = new Way(g); for (BlockPos p : BlockPos.betweenClosed(around.offset(-3, -1, -3), around.offset(3, 5, 3))) w.seen(p.getX(), p.getY(), p.getZ()); if (keys != null && keys.on instanceof BlockPos p) for (var d : net.minecraft.core.Direction.values()) w.seen(p.getX() + d.getStepX(), p.getY() + d.getStepY(), p.getZ() + d.getStepZ()); }
    /** What he went out for by its name (Move.fetches): how many of each came into his pack for it, and when the last did. shortcut: a restart forgets it. */
    private final Map<net.minecraft.world.item.Item, long[]> fetched = new HashMap<>(); private Map<net.minecraft.world.item.Item, Integer> held = Map.of(); private Move fetching;
    private void fetched(Move on) {
        var now = Stacks.on(g); if (on == fetching) now.forEach((i, n) -> { int was = held.getOrDefault(i, 0); if (n > was && on.fetches(new net.minecraft.world.item.ItemStack(i))) fetched.put(i, new long[] {fetched(i, was) + n - was, g.level().getGameTime()}); });
        fetching = on; held = now;
    }
    private int fetched(net.minecraft.world.item.Item i, int has) { long[] f = fetched.get(i); return f == null || g.level().getGameTime() - f[1] > 24000 ? 0 : (int) Math.min(f[0], has); }
    /** How many of those on him he went out for within the last day of the game: his ways leave them till last. */
    int fetched(net.minecraft.world.item.Item i) { return fetched(i, g.getInventory().countItem(i)); }
    /** Each tick, after his mind and his senses. */
    public void tick() {
        Keys k = new Keys(); var was = world; world = g.level().dimension(); if (was != world) { in(world); jump = null; }
        if (g.onGround() && !drags.isEmpty()) drags.computeIfPresent(g.level().getBlockState(g.getOnPos()).getBlock(), (b, t) -> g.tickCount - t > 3 ? null : t); // (he stands on it and nothing carries him: it was the one before it, or it stands still now)
        fall.tick(keys, was != world); boolean stands = stands(g); /* (a seat is footing: taken for a leap without an end, his feet stayed with the click that got him on, and no new word of his was done) */ if (stands) jump = null;
        if (raw != null) { raw.accept(k); boolean types = types(k); if (types) k = new Keys(); keys = k; k.press(g); if (!types) left.tick(g, k); return; }
        var sits = g.getVehicle(); if (seat != null && sits == null && g.isAlive() && !g.isSleeping() && (was == null || was == world) && (keys == null || !keys.off) && !shown(seat, "")) tell(g, "You're off the " + Ride.name(seat) + ", and no key of yours did it.", true); seat = sits; // (a wild horse threw him a second after he got on, and he put it down as tamed: main, 12-26 11:58)
        Move on; boolean feet, next; do { next = false; on = jump != null ? jump : move; feet = jump != null && (jump != move || reflex.fights());
        if (on != null && (feet || was != world || !reflex.fights())) { // (what waits gets no turn: a hoglin that fell past the spot ended a `place`)
            End e; if (was != null && was != world) e = on instanceof Walk w && w.out ? End.done("you're in " + Job.the(world) + " now") : End.cant("you're in " + Job.the(world) + " now, and that was for " + Job.the(was)); else try { Move does = on; Keys with = k; long from = System.nanoTime(); e = as(on, () -> does.tick(g, with)); fetched(on); long ms = (System.nanoTime() - from) / 1_000_000; if (ms >= 50) com.claudemod.ClaudeMod.LOGGER.info("[Claude body] {}: {} ms of the server's in one tick (Body.tick)", on.now(), ms); } catch (RuntimeException x) { com.claudemod.ClaudeMod.LOGGER.error("[Claude body] {} broke (Body.tick)", on.getClass().getSimpleName() /* (what broke isn't asked its name) */, x); e = End.cant("something in your own body broke at it: " + x); k = new Keys(); }
            if (feet) { Keys all = k; k = new Keys(); k.walk = all.walk; k.sprint = all.sprint; k.look = all.look; if (jump != move) stood = g.position(); }
            else if (e != null) { Move did = move; move = null; if (row != null) e = row.next(g, was == null || was == world || !row.more() ? e : End.cant(e.says()) /* (its spots are that world's) */, did); Job j = Job.on(g); if (j != null && e != null) j.end = e.ok() ? e : because(e); if (e != null && g.mind != null && (j == null || g.mind.after())) { if (j == null && !e.ok() && g.mind.halt.isEmpty()) com.claudemod.ClaudeMod.LOGGER.info("[Claude body] {}, no job of his: not done: {} (Body.tick)", did.now(), e.says()); g.mind.halt = e.ok() ? "" : e.says(); }
                if (jump == null && was == world && g.mind != null) { if (e != null) g.mind.next(); next = move != null; if (next) k = new Keys(); } } // (what he said in one go loses no tick between: stage 3430)
        } else k.look = g.getLookControl().wanted(); /* (whoever speaks to him, a sound: Mind.gaze, Perception) */ } while (next);
        his = k.copy(); boolean waits = on != null && !feet && was == world && reflex.fights();
        if (!g.blockPosition().equals(around) || keys != null && keys.on instanceof BlockPos p && g.level().getBlockState(p).canBeReplaced()) look(); // (and what stood behind the block he has just broken)
        boolean after = move == null && g.mind != null && g.mind.after(); trace.tick((goes() || after) && !feet && k.work == null && !g.isUsingItem() && !g.isSleeping() && !reflex.fights(), after ? "along with somebody" + (g.mind.halt.isEmpty() ? "" : ", " + g.mind.halt) : now());
        mine.tick(k); reflex.tick(k); if (!reflex.saves) mine.press(k); /* (his own idea goes before his body's, but for what kills him before he can think) */ if (g.getAbilities().flying && on != null && !(on instanceof Held || on instanceof Fly)) { k.walk = net.minecraft.world.phys.Vec3.ZERO; k.jump = false; k.sneak = true; reflex.because("you come down first: what you're at goes on foot"); } // (shortcut: his other ways are all on foot; on the wing he goes by `fly` and by his keys)
        boolean types = types(k), low = k.sneak; if (types) { k = new Keys(); k.sneak = low; } else reflex.returns(k);
        if (stands && !reflex.holds()) jump = move; if ((k.slot > 8 && k.slot != Place.OTHER /* (the tick he has his pack open: no key takes him on or stops him) */ || k.walk.lengthSqr() < 1e-6 && !k.jump && !k.coast) && !k.sneak) { boolean hangs = hangs(g); if (hangs || slides()) { k.sneak = true; reflex.because(hangs ? "you hold on: with no key held you'd slide down it" : "standing, you'd slide over the edge there"); } } /* (hangs: between two orders he slid off the end of a vine, 30 down into lava) */ Window.keys(g, k); keys = k; k.press(g); own(his, k, waits); if (!types) left.tick(g, k); /* (or the pause after a block would run on with the button up) */ Client.of(g).lift(); seen.look(g);
    }

    /**
     * True: a line of his goes out now, and no key of his is down for this tick. A player's game lets go of them all as the chat opens, for a tick if nobody types faster (the twin, pass 11: his sprint gone, the block he's at and his bite to begin again).
     * So it waits for a tick that has nothing to lose by it, a shield that is up included, and he hears of a wait. Between two bites or two arrows is such a tick; on one breath under water none is (he'd come out of his swim, and under ice he turned back for air each time). (He stays crouched, as with a crouch key set to stay down.)
     */
    private boolean types(Keys k) {
        boolean ends = uses && !g.isUsingItem(); uses = g.isUsingItem() && g.getUseItem().getUseAnimation() != net.minecraft.world.item.UseAnim.BLOCK; var t = g.mind == null ? null : g.mind.typed.peek(); if (t == null) return false; int n = g.tickCount - t.at();
        String why = g.isUsingItem() ? "you're using your " + Stacks.id(g.getUseItem().getItem()) : left.digs() ? "you're at a block" : !stands(g) && !g.isFallFlying() && !g.isSleeping() ? "you're in the air" : g.isSwimming() && g.getAirSupply() < g.getMaxAirSupply() ? "you're swimming on one breath" : k.use != null && !ends || k.hit != null || k.floor != null || slides() ? "your next step or click comes first" : null;
        if (why != null) { if (n == 40) tell(g, "Your line in chat isn't out yet: to open the chat you let go of every key, and " + why + ". It goes out by itself once that's over.", true); return false; }
        g.mind.typed.poll(); if (n > 40 && g.mind.typed.isEmpty()) tell(g, "Your line in chat is out now, " + n / 20 + " s after you typed it.", false); g.mind.out(t.words()); return true;
    }

    /** A bite or a bow in use, a tick ago. */ private boolean uses;

    /** What his body does that his order hasn't asked for, each kind for as long as it goes on. */
    private final Map<String, Own> own = new java.util.TreeMap<>();
    private static final class Own { int ticks, untold, last, whyAt = -99; String why; boolean said; }
    /** What his order pressed against what was pressed in the end: the rest is his body's own doing, and he knows of it, whoever pressed it and whether or not that one says why (Reflex.does): a word after 2 s, and in his line about himself as long as it lasts (feels). (12-23: he stood crouched for 20 s and told them he didn't.) */
    private void own(Keys his, Keys k, boolean waits) {
        boolean go = goes(k), went = goes(his);
        own(k.jump ? "you jump" : "you hold back a jump", k.jump != his.jump); own("what you were doing waits", waits);
        own("you stand still", went && !go); own("you go another way", !waits && strays(his, k));
        own(k.use == null ? "you let go of what you used" : "you use " + Stacks.id(g.getItemInHand(k.use).getItem()), k.use != his.use); own(k.hit == null ? "you hold back a blow" : "you strike", k.hit != his.hit);
        own("you have another thing in your hand", k.slot >= 0 && k.slot != his.slot); own("your hands leave off their work", his.work != null && k.work == null);
        boolean low = Keys.low(g); if (low) reflex.because("there's no room to stand up here"); own("you're crouched", (low || k.sneak && k.floor == null) && !his.sneak);
        own.entrySet().removeIf(e -> { Own o = e.getValue(); if (g.tickCount - o.last <= 5) return false; if (o.ticks >= 20) com.claudemod.ClaudeMod.LOGGER.info("[Claude body] by himself: {} {} ticks, {} of them untold{} (Body.own)", e.getKey(), o.ticks, o.untold, o.why == null ? "" : ": " + o.why); return true; });
        var news = own.entrySet().stream().filter(e -> e.getValue().ticks > 40 && !e.getValue().said).toList(); if (news.isEmpty()) return; news.forEach(e -> e.getValue().said = true);
        if (!reflex.heard()) tell(g, "Your body does this by itself, for 2 s now: " + own(news) + ".", false);
    }
    /** A tool, and whether he was crouched: one blow of it took more than the block it was at (a mod's doing: the whole tree). */
    private final java.util.Set<Map.Entry<net.minecraft.world.item.Item, Boolean>> wide = new java.util.HashSet<>();
    /** It stays off while his body crouches by itself: what comes down so is his to say. (Main, 12-26 21:18: holding on to a vine he cleared a branch log, and all 118 of the tree went, the vine with them) */
    boolean wide(net.minecraft.world.item.ItemStack t) { return !wide.isEmpty() && t.isDamageableItem() /* (a tool: his bare hand is always left) */ && !his.sneak && wide.contains(Map.entry(t.getItem(), true)) && Dig.creeps(g, g.position()); }
    /** That blow took more than its block. Told the first time, and whenever it was his body that crouched. */
    public static void felled(ClaudeEntity g, String at, net.minecraft.world.item.Item by, String with) {
        Body b = of(g); boolean low = g.isShiftKeyDown(), own = low && !b.his.sneak, first = b.wide.add(Map.entry(by, low)); if (!own && !first) return;
        tell(g, "One blow at the " + at + (by == net.minecraft.world.item.Items.AIR ? "" : " with your " + Job.id(by)) + (own ? ", crouched by your body and not by you," : low ? ", crouched," : "") + " took more than that block: " + with + " went with it." + (own && first && new net.minecraft.world.item.ItemStack(by).isDamageableItem() ? " From now on, while your body crouches by itself, it digs without that one, unless you name it with `with`." : ""), own);
    }
    static boolean goes(Keys k) { return k.walk != null && k.walk.horizontalDistanceSqr() > 1e-6; }
    /** His feet were sent another way than his order's. */
    static boolean strays(Keys his, Keys k) { return goes(k) && (!goes(his) || k.walk.multiply(1, 0, 1).normalize().dot(his.walk.multiply(1, 0, 1).normalize()) < 0.7); }
    private void own(String what, boolean is) {
        if (!is) return; Own o = own.computeIfAbsent(what, w -> new Own()); o.ticks++; o.last = g.tickCount; if (reflex.does != null) { o.why = reflex.does; o.whyAt = g.tickCount; }
        if (g.tickCount - o.whyAt > 5 && ++o.untold == 21) com.claudemod.ClaudeMod.LOGGER.info("[Claude body] untold: {} for over a second, at {}{}, {} (Body.own)", what, g.position(), g.isInWater() ? " in the water" : g.onGround() ? "" : " in the air", move == null ? "with nothing to do" : now());
    }
    /** Those with one reason together, and it once. */
    private static String own(java.util.List<Map.Entry<String, Own>> l) {
        Map<String, String> by = new java.util.LinkedHashMap<>(); l.forEach(e -> by.merge(e.getValue().why == null ? "nothing in you says why" : e.getValue().why, e.getKey(), (a, b) -> a + " and " + b)); return by.entrySet().stream().map(e -> e.getValue() + ": " + e.getKey()).collect(java.util.stream.Collectors.joining("; "));
    }
    /** How he holds himself, on what, and what his body is doing on its own: what anyone feels of himself without a look. */
    public static String feels(ClaudeEntity g) {
        if (g.isSleeping()) return ""; BlockPos u = g.blockPosition(); int down = 0; while (u.getY() > g.level().getMinBuildHeight() && (g.level().getBlockState(u.below()).is(net.minecraft.tags.BlockTags.CLIMBABLE) || g.level().getBlockState(u.below()).getCollisionShape(g.level(), u.below()).isEmpty()) && g.level().getFluidState(u.below()).isEmpty()) { u = u.below(); down++; }
        String s = g.isPassenger() ? "Riding a " + g.getVehicle().getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT) : g.isVisuallySwimming() ? "Lying flat, swimming" : g.isInWater() && !g.onGround() ? "Afloat" : g.onClimbable() ? "Climbing, on " + Way.name(g.getInBlockState()) : !g.onGround() ? "In the air" : (g.isCrouching() ? "Crouched on " : "Standing on ") + Way.name(g.deck().near() && g.deck().on != null ? g.deck().on : g.getBlockStateOn());
        if (down > 3 && !g.onGround() && !g.isPassenger()) s += u.getY() <= g.level().getMinBuildHeight() ? ", nothing under you but the void" : ", " + down + " over " + Way.name(g.level().getBlockState(u.below()));
        var now = on() ? of(g).own.entrySet().stream().filter(e -> e.getValue().ticks > 20).toList() : java.util.List.<Map.Entry<String, Own>>of(); return " " + s + "." + (now.isEmpty() ? "" : " By itself your body does this: " + own(now) + ".");
    }

    /** Something holds him. */
    static boolean stands(ClaudeEntity g) { return g.onGround() || g.isInWater() || g.onClimbable() || g.isPassenger() || g.getAbilities().flying; }
    /** On a vine or a ladder, nothing under his feet: with no key held he slides down it. Not in a scaffold: there crouching is the way down, all of it, and with no key held he stands on its next floor. */
    static boolean hangs(ClaudeEntity g) { return g.onClimbable() && !g.onGround() && !g.isInWater() && !g.getInBlockState().isScaffolding(g); }
    /** With no key held he'd slide over an edge, more than a block down (done, stopped, or his way not found yet). */
    private boolean slides() {
        if (!g.onGround()) return false;
        Ghost z = new Ghost(g); for (int n = 0; n < 20 && (z.v.horizontalDistance() > 1e-3 || !z.ground); n++) z.tick(null, false, false); return z.at.y < g.getY() - 1.01;
    }

    /** He set that block only to get somewhere, and it stands. */
    public static boolean sets(ClaudeEntity g, BlockPos p) { return on() && of(g).set.containsKey(p); }
    /** A look of his named that block: he has seen it. */
    /** A cell that comes to his eyes for the first time, or for the first time as another. */
    void took(int x, int y, int z) { seen.add(x, y, z); if (move instanceof Until u) u.fresh.add(BlockPos.asLong(x, y, z)); }
    public static void saw(ClaudeEntity g, BlockPos p) { if (on() && !of(g).seen.has(p)) of(g).took(p.getX(), p.getY(), p.getZ()); }
    /** What stands there now he has seen, or sees from here. */
    public static boolean knows(ClaudeEntity g, BlockPos p) { return Way.seen(g, p) && of(g).seen.knows(p); }
    /** His own hand did that: what stood there first he can say later. */
    public static void own(ClaudeEntity g, BlockPos p, net.minecraft.world.level.block.state.BlockState before, net.minecraft.world.level.block.state.BlockState now, String says) { if (on()) of(g).seen.own(p, before, now, says); }
    /** A tool of his broke: what that means for the block he was at, if he was at one. */
    /** He reads what stands under a thing's name: the game's own words are asked for with this, and what the mods add there is run on his side (Client.under, TipsMixin). */
    public record Under(boolean hasShiftDown) implements net.minecraft.world.item.TooltipFlag { @Override public boolean isAdvanced() { return false; } @Override public boolean isCreative() { return false; } }
    /** What stands under its name with the mouse on it, but for what he's told of it already (Stacks.under). */
    public static String under(ClaudeEntity g, net.minecraft.world.item.Item i, String told) { return on() ? Stacks.under(g, i, told) : ""; }
    public static String without(ClaudeEntity g, net.minecraft.world.item.Item broke) { return on() ? Dig.without(g, broke) : ""; }

    /** By itself (going along with someone): no new word of his. */
    public void take(Move m) { take(m, asked); }
    /** at: the tick he said so; it may have waited in line. */
    public void take(Move m, int at) { move = m; row = null; asked = at; stood = g.position(); whys.clear(); }
    /** What his last blow went into: of a dragon the part. */ net.minecraft.world.entity.Entity struck;
    int asked; final java.util.Set<net.minecraft.world.entity.AreaEffectCloud> clouds = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    /** When he last gave an order, begun or still in line, or said `stop`; and up to when he had read what he was told as he said it. */
    public int word, read;
    /** Where he was when he was told, and what he had in his reach there: a fight may have taken him off before his hands got to it. */
    net.minecraft.world.phys.Vec3 stood;
    /** Whose his feet were when he last stood: in the air they stay with that one, or he comes down short of where he leapt to. Stopped, sent elsewhere or set upon, he does the next thing from there; his hands, his eyes and his shield don't wait. */
    private Move jump;
    boolean leaps() { return jump != null; }
    public void stop() { End e = move == null ? null : move.soon(g); Job j = Job.on(g); if (e != null && j != null) j.far = e.says(); move = null; row = null; }
    public boolean free() { return move == null; }
    public boolean shown(net.minecraft.world.entity.Entity e, String sign) { return move != null && move.shown(e, sign); }
    /** The tool his hands take next, as far as he has said it: the next step of his row, else the first call that waits; "": none. */
    String then() { return row != null && row.more() ? row.then() : g.mind == null ? "" : g.mind.then(); }
    /** What he's at, "" when his hands are free. */
    public String now() { return move == null ? "" : (row == null ? "" : row.now() + ": ") + move.now(); }
    public int got() { return move == null ? 0 : move.got(); }
    /** Where it takes him is what he called for: a walk, a tunnel. */
    public boolean goes() { return move instanceof Walk || move instanceof Tunnel || move instanceof Until; }
    public double left() { return move == null || row != null && row.more() ? -1 : as(move, () -> move.left(g)); }
    public End soon() { return move == null || row != null && row.more() ? null : as(move, () -> move.soon(g)); }

    /** A fact for his mind. wakes: he hears it now, else with the next thing. */
    /** The job he's on goes till one of those is in sight. */
    public static boolean after(ClaudeEntity g, Object what) { return on() && of(g).move instanceof Until u && u.after(what); }
    public static void tell(ClaudeEntity g, String text, boolean wakes) { Mind.of(g).event("[body] " + text, wakes); }

    /** What stands in his way, since he last got anywhere. The same reason with other numbers (the next block, the next step) is the same. */
    private final Map<String, Why> whys = new java.util.LinkedHashMap<>();
    private static final class Why { final int since; int last = -99, times; String text; boolean told; Why(int since) { this.since = since; } }
    /** Something of his doesn't work: into the log each time, and kept. His mind hears it once it keeps coming back and he gets nowhere (Mind.headway), or with the end of a job that failed. text: in his own words, no step or line of sight in numbers. What works needs none. */
    public static void why(ClaudeEntity g, String text, String log, Object... args) {
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] " + log, args); int t = g.tickCount;
        Why w = of(g).whys.computeIfAbsent(bare(text), k -> new Why(t)); w.text = text; if (t - w.last >= 10) { w.times++; w.last = t; } // (one that's logged each tick is one time, not ten)
    }
    /** Why he gets nowhere: what has come up three times and more, the last not five seconds ago; "": nothing his body knows of. news: only what he hasn't heard, and now he has. */
    public String why(boolean news) {
        List<Why> l = whys.values().stream().filter(w -> w.times > 2 && g.tickCount - w.last <= 100 && !(news && w.told)).toList(); if (news) l.forEach(w -> w.told = true);
        return l.stream().map(w -> w.text + ", " + w.times + " times in " + Math.max(1, (w.last - w.since) / 20) + " s").collect(java.util.stream.Collectors.joining("; "));
    }
    /** He got somewhere: what was in his way isn't any more. */
    public void gets() { whys.clear(); }
    private static String bare(String text) { return text.replaceAll("-?\\d+", ""); }
    private End because(End e) { Why w = whys.values().stream().filter(x -> g.tickCount - x.last <= 100).max(java.util.Comparator.comparingInt(x -> x.last)).orElse(null); return w == null || bare(e.says()).contains(bare(w.text)) ? e : End.cant(e.says() + ". Before that: " + w.text); }

    public static void schemas(JsonArray to) { for (Act a : ACTS) if (!a.name().equals("quest") || com.claudemod.director.Quests.book()) to.add(a.schema()); }
    /** What a call of his makes: a Move or a String. */
    public static Object make(Mind m, String tool, JsonObject in) {
        for (Act a : ACTS) if (a.name().equals(tool)) {
            Order how; try { how = new Order(m.g, a, in); } catch (IllegalArgumentException e) { return "failed: " + e.getMessage(); }
            JsonObject said = in; how.meant = m.meant; Object o = of(m.g).by(how, () -> stand != null ? stand.get() : a.make().of(m, said)); if (in.has("until") && o instanceof Move v) o = until(v, in); if (o instanceof Move v) of(m.g).orders.put(v, how); return o;
        }
        return "failed: there is no tool called " + tool + ".";
    }
    private static Object until(Move v, JsonObject in) {
            String kind = in.get("until").getAsString().strip(); try { return new Until(v, Collect.kind(kind)); } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { var id = net.minecraft.resources.ResourceLocation.tryParse(kind.toLowerCase(java.util.Locale.ROOT).replace(' ', '_')); return id != null && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(id) ? new Until(v, id.toString()) : "failed: `until` takes a block or a creature, and none is called " + kind + "."; }
    }
}
