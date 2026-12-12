package com.claudemod.test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.claudemod.director.Knowledge;
import com.claudemod.entity.ClaudeEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.StringReader;

import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * A request-benchmark scenario read from a file (stage 1965, -Dclaude.reqFile=path, -Dclaude.req=its id): what is laid out, the
 * words, the scripted plan and what "done" means are all data, in the game's own command syntax (/setblock's block, /give's item).
 * So a modpack's machines, mobs and items are named in the pack's scenario file and never in code: the stage, like his hands,
 * knows none of them (the user 12-11: "test some complex prompts for mods ... without building mod-specific infrastructure").
 * Fields: id, prompt, limit (s), time (the day's tick), blocks [{at:[x,y,z], to:[x,y,z]?, block}], his ["item count"], theirs ["item count"], levels,
 * entities [{at, type, nbt?, count?}], plan [[skill, target, count]], done {..} or [{..}] (all must hold), each one of:
 * {them|him: item, count}, {block: id, count}, {holds: item, at, count}, {fluid: id, at, mb}, {entity: type, count} (count 0: none left).
 */
final class RequestScene {
    final JsonObject o; final String prompt; final int limit;
    private RequestScene(JsonObject o) { this.o = o; prompt = o.get("prompt").getAsString(); limit = o.has("limit") ? o.get("limit").getAsInt() : 120; }

    static RequestScene load(int id) {
        listen();
        String file = System.getProperty("claude.reqFile"); if (file == null) return null;
        try (var r = Files.newBufferedReader(Path.of(file))) {
            for (JsonElement e : JsonParser.parseReader(r).getAsJsonArray()) if (e.getAsJsonObject().get("id").getAsInt() == id) return new RequestScene(e.getAsJsonObject());
        } catch (java.io.IOException | RuntimeException e) { com.claudemod.ClaudeMod.LOGGER.info("[Claude bench] scenario file {} unreadable: {}", file, e.toString()); }
        return null;
    }

    private static BlockPos at(GameTestHelper h, JsonElement a) { JsonArray v = a.getAsJsonArray(); return h.absolutePos(new BlockPos(v.get(0).getAsInt(), v.get(1).getAsInt(), v.get(2).getAsInt())); }
    private static List<JsonObject> list(JsonObject o, String key) { List<JsonObject> out = new ArrayList<>(); if (o.has(key)) { if (o.get(key).isJsonArray()) for (JsonElement e : o.getAsJsonArray(key)) out.add(e.getAsJsonObject()); else out.add(o.getAsJsonObject(key)); } return out; }
    /** "minecraft:potion[potion_contents={potion:'minecraft:water'}] 3": /give's item, then how many. */
    private static ItemStack stack(ServerLevel level, String spec) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        String s = spec.trim(); int n = 1; int sp = s.lastIndexOf(' ');
        if (sp > 0 && s.substring(sp + 1).matches("\\d+")) { n = Integer.parseInt(s.substring(sp + 1)); s = s.substring(0, sp).trim(); }
        var r = new ItemParser(level.registryAccess()).parse(new StringReader(s));
        return new ItemInput(r.item(), r.components()).createItemStack(n, false);
    }

    /** Lays the scene out. Null when it all went down; else what in the file this game doesn't have (the request is then not run). */
    String setup(ServerLevel level, GameTestHelper h, ClaudeEntity c, ServerPlayer them) {
        try {
            for (JsonObject b : list(o, "blocks")) {
                var r = BlockStateParser.parseForBlock(level.holderLookup(Registries.BLOCK), b.get("block").getAsString(), true);
                BlockPos p0 = at(h, b.get("at")), p1 = b.has("to") ? at(h, b.get("to")) : p0;
                for (BlockPos p : BlockPos.betweenClosed(p0, p1)) { new BlockInput(r.blockState(), r.properties().keySet(), r.nbt()).place(level, p, 2); level.blockUpdated(p, r.blockState().getBlock()); }
            }
            if (o.has("his")) for (JsonElement e : o.getAsJsonArray("his")) c.getInventory().add(stack(level, e.getAsString()));
            if (o.has("theirs")) for (JsonElement e : o.getAsJsonArray("theirs")) them.getInventory().add(stack(level, e.getAsString()));
            if (o.has("levels")) c.giveExperienceLevels(o.get("levels").getAsInt());
            if (o.has("time")) level.setDayTime(o.get("time").getAsLong()); // (the hour, where a mod's thing only works at one)
            for (JsonObject en : list(o, "entities")) {
                EntityType<?> type = EntityType.byString(en.get("type").getAsString()).orElse(null);
                if (type == null) return "no mob called " + en.get("type").getAsString();
                for (int k = 0, n = en.has("count") ? en.get("count").getAsInt() : 1; k < n; k++) {
                    Entity e = type.spawn(level, at(h, en.get("at")), MobSpawnType.TRIGGERED);
                    if (e != null && en.has("nbt")) { CompoundTag t = e.saveWithoutId(new CompoundTag()); t.merge(TagParser.parseTag(en.get("nbt").getAsString())); e.load(t); }
                }
            }
            return null;
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException | RuntimeException e) { return e.getMessage() == null ? e.toString() : e.getMessage(); }
    }

    /** The scripted plan, as his planner would hand it on (null: none, chat only). {x y z} in a target is that spot of the arena, in the world's own numbers. */
    JsonArray plan(GameTestHelper h) {
        if (!o.has("plan")) return null;
        JsonArray a = new JsonArray();
        for (JsonElement e : o.getAsJsonArray("plan")) { JsonArray s = e.getAsJsonArray(); JsonObject st = new JsonObject();
            String tg = s.get(1).getAsString(); var m = java.util.regex.Pattern.compile("\\{(-?\\d+) (-?\\d+) (-?\\d+)\\}").matcher(tg); StringBuilder sb = new StringBuilder();
            while (m.find()) { BlockPos p = h.absolutePos(new BlockPos(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)))); m.appendReplacement(sb, p.getX() + " " + p.getY() + " " + p.getZ()); } m.appendTail(sb);
            st.addProperty("skill", s.get(0).getAsString()); st.addProperty("target", sb.toString()); st.addProperty("count", s.size() > 2 ? s.get(2).getAsInt() : 1); st.addProperty("where", "near_you"); a.add(st); }
        return a;
    }

    /** What the scene's own blocks hold now, by the game's item and fluid handlers: said with a request that fell short (whether the thing took it, made it, or never had it). */
    String holds(ServerLevel level, GameTestHelper h) {
        StringBuilder sb = new StringBuilder();
        for (JsonObject b : list(o, "blocks")) { if (b.has("to")) continue; BlockPos p = at(h, b.get("at"));
            var inv = level.getCapability(Capabilities.ItemHandler.BLOCK, p, null); var tank = level.getCapability(Capabilities.FluidHandler.BLOCK, p, null); if (inv == null && tank == null) continue;
            List<String> in = new ArrayList<>();
            if (inv != null) for (int i = 0; i < inv.getSlots(); i++) if (!inv.getStackInSlot(i).isEmpty()) in.add(inv.getStackInSlot(i).getCount() + " " + Knowledge.id(inv.getStackInSlot(i).getItem()));
            if (tank != null) for (int i = 0; i < tank.getTanks(); i++) if (!tank.getFluidInTank(i).isEmpty()) in.add(tank.getFluidInTank(i).getAmount() + " mB " + net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(tank.getFluidInTank(i).getFluid()));
            sb.append(sb.length() == 0 ? "" : "; ").append(b.get("block").getAsString().replaceAll("[\\[{].*", "")).append(": ").append(in.isEmpty() ? "nothing" : String.join(", ", in));
        }
        return sb.length() == 0 ? "" : "; the scene's blocks hold: " + sb;
    }
    private static boolean listening;
    /** Test rig only: his clicks that another mod's handler took before the block saw them, and what a fluid container in his hand would give the block, at the click (a click "used" with nothing to show is one of the two). */
    static void listen() {
        if (listening) return; listening = true;
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, true, net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock.class, e -> {
            if (!(e.getEntity() instanceof ClaudeEntity) || e.getLevel().isClientSide) return;
            var fi = e.getItemStack().getCapability(Capabilities.FluidHandler.ITEM);
            if (!e.isCanceled() && fi == null) return;
            var tank = e.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, e.getPos(), null);
            var fs = fi == null ? net.neoforged.neoforge.fluids.FluidStack.EMPTY : fi.drain(Integer.MAX_VALUE, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE);
            com.claudemod.ClaudeMod.LOGGER.info("[Claude bench] his click on {} ({} face) with {}: {} before the block gets it (use block {}, use item {}); the item would give {} mB of {}, the block's fluid handler {} (RequestScene.listen)",
                    Knowledge.id(e.getLevel().getBlockState(e.getPos()).getBlock().asItem()), e.getFace(), Knowledge.id(e.getItemStack().getItem()), e.isCanceled() ? "CANCELLED by another mod's handler with " + e.getCancellationResult() : "not cancelled", e.getUseBlock(), e.getUseItem(),
                    fs.getAmount(), net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(fs.getFluid()), tank == null ? "is not there" : fs.isEmpty() ? "has " + tank.getTanks() + " tank(s)" : "would take " + tank.fill(fs, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE) + " mB of it");
        });
    }

    /** What the world still lacked the last time done() said not yet. */
    String missing = "";
    /** What the world shows once the request is done (null: not yet). */
    String done(ServerLevel level, GameTestHelper h, ClaudeEntity c, ServerPlayer them) {
        List<String> said = new ArrayList<>();
        for (JsonObject d : list(o, "done")) {
            int want = d.has("count") ? d.get("count").getAsInt() : 1; int n; String what;
            if (d.has("them") || d.has("him")) { boolean t = d.has("them"); Item item = Knowledge.item(d.get(t ? "them" : "him").getAsString()); if (item == null) return null;
                if (t) n = ClaudeBodyTest.rqGot(level, them, x -> x.is(item));
                else { n = c.getInventory().countItem(item); for (ItemStack a : c.getArmorSlots()) if (a.is(item)) n += a.getCount(); }
                what = n + " " + d.get(t ? "them" : "him").getAsString() + (t ? " with them" : " on him"); }
            else if (d.has("block")) { var b = Knowledge.block(d.get("block").getAsString()); if (b == null) return null; n = 0;
                for (BlockPos p : BlockPos.betweenClosed(h.absolutePos(new BlockPos(0, 0, 0)), h.absolutePos(new BlockPos(15, 13, 15)))) if (level.getBlockState(p).is(b)) n++;
                what = n + " " + d.get("block").getAsString() + " standing"; }
            else if (d.has("holds")) { Item item = Knowledge.item(d.get("holds").getAsString()); var inv = level.getCapability(Capabilities.ItemHandler.BLOCK, at(h, d.get("at")), null); if (item == null || inv == null) return null; n = 0;
                for (int i = 0; i < inv.getSlots(); i++) if (inv.getStackInSlot(i).is(item)) n += inv.getStackInSlot(i).getCount();
                what = n + " " + d.get("holds").getAsString() + " in the block there"; }
            else if (d.has("fluid")) { var tank = level.getCapability(Capabilities.FluidHandler.BLOCK, at(h, d.get("at")), null); if (tank == null) return null; n = 0; want = d.has("mb") ? d.get("mb").getAsInt() : 1000;
                var f = net.minecraft.core.registries.BuiltInRegistries.FLUID.get(net.minecraft.resources.ResourceLocation.parse(d.get("fluid").getAsString()));
                for (int i = 0; i < tank.getTanks(); i++) if (tank.getFluidInTank(i).getFluid().isSame(f)) n += tank.getFluidInTank(i).getAmount();
                what = n + " mB of " + d.get("fluid").getAsString() + " in the block there";
                if (n < want) { StringBuilder tk = new StringBuilder(); for (int i = 0; i < tank.getTanks(); i++) tk.append(i == 0 ? "" : ", ").append(tank.getFluidInTank(i).getAmount()).append("/").append(tank.getTankCapacity(i)); // (what its handler holds and would take: says whether the block refused the fluid or the click never offered it)
                    what += " (its " + tank.getTanks() + " tank(s): " + tk + "; its handler would take " + tank.fill(new net.neoforged.neoforge.fluids.FluidStack(f, want - n), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE) + " mB of it now)"; } }
            else if (d.has("left")) { n = 0; for (String id : d.get("left").getAsString().split(" ")) { Item item = Knowledge.item(id); if (item == null) return null; n += c.getInventory().countItem(item); } what = n + " of " + d.get("left").getAsString() + " left on him"; // (several: whichever of them the deal took) // (he spent some: at most this many left, where what he gets for it is the game's draw)
                if (n > want) { missing = what + " (at most " + want + " wanted)"; return null; } said.add(what); continue; }
            else if (d.has("entity")) { EntityType<?> type = EntityType.byString(d.get("entity").getAsString()).orElse(null); if (type == null) return null;
                n = level.getEntities(type, new AABB(h.absolutePos(new BlockPos(8, 4, 8))).inflate(24), Entity::isAlive).size();
                what = n + " " + d.get("entity").getAsString() + " about"; if (want == 0) { if (n > 0) return null; said.add(what); continue; } }
            else return null;
            if (n < want) { missing = what + " (" + want + " wanted)" + holds(level, h); return null; }
            said.add(what);
        }
        return said.isEmpty() ? null : String.join(", ", said);
    }
    /**
     * The stand-in player ("them"). With other mods loaded the game's own mock dies as it joins: a mod syncs its data to every
     * player who logs in, and the game refuses a mod payload for a client that never registered for it. So in a pack the mock
     * gets the connection he has (what is sent goes nowhere) and is put in the player list as he is; with no other mod loaded
     * it is the game's own mock, as before.
     */
    @SuppressWarnings("unchecked")
    private static boolean synced;
    static ServerPlayer them(GameTestHelper h) {
        boolean pack = net.neoforged.fml.ModList.get().getMods().stream().anyMatch(m -> !java.util.Set.of("minecraft", "neoforge", com.claudemod.ClaudeMod.MODID).contains(m.getModId()));
        if (!pack) return h.makeMockServerPlayerInLevel();
        return named(h, "test-mock-player");
    }
    /** Another player online, by name (the tab list has them; "give half the diamonds to Alex"): a mock of our own making, as the pack's. */
    @SuppressWarnings("unchecked")
    static ServerPlayer named(GameTestHelper h, String name) {
        var server = h.getLevel().getServer();
        var profile = new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), name);
        ServerPlayer p = new ServerPlayer(server, h.getLevel(), profile, net.minecraft.server.level.ClientInformation.createDefault()) {
            @Override public boolean isSpectator() { return false; }
            @Override public boolean isCreative() { return true; }
        };
        new com.claudemod.entity.body.FakeGameListener(server, new com.claudemod.entity.body.FakeConnection(), p, net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false));
        try {
            var list = server.getPlayerList();
            var players = net.minecraft.server.players.PlayerList.class.getDeclaredField("players"); players.setAccessible(true);
            ((List<ServerPlayer>) players.get(list)).add(p);
            var byUuid = net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID"); byUuid.setAccessible(true);
            ((java.util.Map<java.util.UUID, ServerPlayer>) byUuid.get(list)).put(p.getUUID(), p);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("the mock player couldn't join the player list", e); }
        h.getLevel().addNewPlayer(p);
        if (!synced) { synced = true; long t0 = System.currentTimeMillis(); // a join's datapack sync, which this join by hand skips (PlayerList.placeNewPlayer posts it): mods that work out their data on it (a pack's EMC values) never had, and its machines took nothing
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.OnDatapackSyncEvent(server.getPlayerList(), p));
            com.claudemod.ClaudeMod.LOGGER.info("[Claude bench] the mock player's join synced the data packs, as a real join does ({} ms) (RequestScene.them)", System.currentTimeMillis() - t0); }
        return p;
    }
    /** That player logs off (the scenario over). */
    static void gone(ServerPlayer p) { p.server.getPlayerList().remove(p); }
}
