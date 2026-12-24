package com.claudemod.test;

import com.claudemod.body.Body;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Job;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Stage 3178, `shut_in`: deaths 27, 28, 30, 31 and 33 (12-23), he tried it by hand in three to nine calls and was dead before the lid. One call, closed in time, alive ten seconds later and still in there; or a word on why not. */
final class ShutStages {
    /** cant: what he hears where it can't be done, or, with "no way out", what it may cost him: at it he is all the same; null: it can. most: in seconds; cost: in health. */
    /** From then on his hands are five times as slow, as some mod would have it. */
    private static int slow = Integer.MAX_VALUE;
    static { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed e) -> { if (e.getEntity().tickCount > slow) e.setNewSpeed(e.getNewSpeed() * 0.2f); }); }
    private record Scene(String name, double most, float cost, String cant, Runnable set) { }
    private static List<Scene> scenes; private static List<String> table; private static int at, from, calls; private static float was, lost, full; private static int hits; private static boolean bad; private static String next = "";

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 55750, c, h, level, mock);
        if (t[0] == 1) { Body.test = true; at = 0; from = -1; bad = false; table = new ArrayList<>(); scenes = scenes(c, level, o).stream().filter(s -> s.name.contains(System.getProperty("claude.leg", ""))).toList(); }
        if (t[0] == 20) MindStages.lead(said -> { String r = next; next = ""; return r; });
        if (t[0] < 40) return true;
        Scene s = scenes.get(at); if (from < 0) {
            MindStages.foes.forEach(net.minecraft.world.entity.Entity::discard); MindStages.foes.clear(); level.getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class, new net.minecraft.world.phys.AABB(o).inflate(64)).forEach(net.minecraft.world.entity.Entity::discard); ground(level, o, Blocks.DIRT); c.getInventory().clearContent(); c.removeAllEffects(); for (var e : EquipmentSlot.values()) c.setItemSlot(e, ItemStack.EMPTY); level.setDayTime(1000); c.body = null; c.jobs.clear(); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0, 0); c.setDeltaMovement(Vec3.ZERO); c.getFoodData().setFoodLevel(16); c.getFoodData().setSaturation(0); c.setHealth(7);
            mock[0].teleportTo(level, o.getX() - 12.5, o.getY(), o.getZ() - 12.5, 0, 0); slow = Integer.MAX_VALUE; s.set.run(); full = c.getHealth(); from = t[0]; lost = hits = 0; was = c.getHealth() + c.getAbsorptionAmount(); MindStages.foes.forEach(e -> ((Mob) e).setTarget(c)); return true; }
        boolean bows = s.name.contains("bows"); int n = t[0] - from; float has = c.getHealth() + c.getAbsorptionAmount(); if (has < was) { lost += was - has; hits++; if (bows && has > 0) c.setHealth(has = full); /* (he reckons with what he has, and goes on: the sum is what counts) */ } was = has; for (var e : MindStages.foes) if (e instanceof Mob m && m.isAlive()) { if (!bows && m.getTarget() != c) m.setTarget(c); if (bows && m.getTarget() == c && m.distanceTo(c) > 16) m.setTarget(null); } // (TargetGoal: beyond 16 they give up, but only on whom they picked themselves)
        if (n == 14 && s.name.contains("comes")) mob(level, EntityType.SKELETON, o.offset(14, 0, 0));
        if (n == 10 && s.name.contains("walk")) say(mock[0], MindStages.call("w" + calls++, "go", "\"to\":\"" + MindStages.xyz(o.offset(14, 0, 0)) + "\""));
        if (n == 10 && s.name.contains("collect")) say(mock[0], MindStages.call("w" + calls++, "collect", "\"what\":\"coal_ore\",\"count\":6"));
        if (n == (s.name.contains("walk") || s.name.contains("collect") ? 25 : 10)) say(mock[0], MindStages.call("s" + calls++, "shut_in", ""));
        Job j = c.jobs.stream().filter(x -> x.what.startsWith("shut_in") && x.ended >= 0).findFirst().orElse(null); if (j != null && c.tickCount - j.ended == 100 && s.name.contains("20 blocks")) say(mock[0], MindStages.call("me", "look", "\"at\":\"me\""));
        boolean dead = c.getHealth() <= 1 || lost > 12; if (!dead && n < (s.most + 10) * 20 && (j == null || s.cant == null && c.tickCount - j.ended < 200)) return true;
        BlockPos f = c.blockPosition(); boolean shut = Direction.Plane.HORIZONTAL.stream().allMatch(d -> solid(level, f.relative(d)) && solid(level, f.above().relative(d))) && solid(level, f.above(2)) && solid(level, f.below());
        boolean ok = (!dead || s.name.contains("no way out")) && (!s.name.contains("20 blocks") || MindStages.api.all().contains(" cobblestone; the nearest ")) /* (in his look at himself how much, not every cell) */ && (!s.name.startsWith("by hand") || MindStages.api.all().contains("stone by hand takes 8 s a block")) && (s.name.contains("no way out") ? MindStages.api.all().contains(s.cant) && (j == null || j.result.startsWith("done")) : j != null && lost <= s.cost && (s.cant != null ? j.result.contains(s.cant) && j.ended - j.began <= s.most * 20 : j.result.startsWith("done") && shut && j.ended - j.began <= s.most * 20)) && (!s.name.contains("4 health") || hits <= 2 && f.closerThan(o, 3)) && (!s.name.contains("walk") && !s.name.contains("collect") || c.jobs.stream().anyMatch(x -> (x.what.startsWith("go") || x.what.startsWith("collect")) && x.result != null && x.result.contains("you shut yourself in instead")));
        bad |= !ok; String line = "| " + (ok ? "ok " : "BAD") + " " + s.name + ": " + (j == null ? "no end" : String.format("%.1f s", (j.ended - j.began) / 20.0)) + " (at most " + s.most + "), " + String.format("%.1f", lost) + " lost in " + hits + " (at most " + s.cost + ")" + (dead ? ", dead" : "") + (shut ? ", shut" : ", open") + ": " + (j == null ? c.jobs.stream().map(x -> x.what + " " + x.result).toList() : j.result); com.claudemod.ClaudeMod.LOGGER.info("[walk] {}", line); table.add(line);
        from = -1; if (++at < scenes.size()) return true;
        Body.test = false; next = ""; c.body = null; c.setHealth(20); if (!Boolean.getBoolean("claude.collect")) ClaudeBodyTest.check(!bad, String.join("\n", table)); com.claudemod.ClaudeMod.LOGGER.info("[Claude body] RESULT 3178 {}", bad ? "RED" : "OK");
        MindStages.foes.forEach(net.minecraft.world.entity.Entity::discard); MindStages.foes.clear(); MindStages.done(stage, t, c, level, o, "shut in"); return true;
    }
    private static void say(ServerPlayer who, String call) { next = call; ChatListener.respond(who, "now", false); }
    private static boolean solid(ServerLevel l, BlockPos p) { return !l.getBlockState(p).getCollisionShape(l, p).isEmpty(); }
    private static void ground(ServerLevel l, BlockPos o, Block b) { WalkStages.fill(l, o.offset(-64, 0, -64), o.offset(64, 8, 64), Blocks.AIR.defaultBlockState()); WalkStages.fill(l, o.offset(-64, -7, -64), o.offset(64, -7, 64), Blocks.STONE.defaultBlockState()); WalkStages.fill(l, o.offset(-64, -6, -64), o.offset(64, -1, 64), b.defaultBlockState()); } // (as far as he runs from three bows; and sand needs a floor)
    private static void mob(ServerLevel l, EntityType<? extends Mob> k, BlockPos p) { Mob m = k.create(l); m.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0); m.setPersistenceRequired(); m.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET)); if (k == EntityType.SKELETON) m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); l.addFreshEntity(m); MindStages.foes.add(m); }

    private static List<Scene> scenes(ClaudeEntity c, ServerLevel l, BlockPos o) {
        java.util.function.BiConsumer<Item, Integer> has = (i, n) -> c.getInventory().add(new ItemStack(i, n)); Runnable two = () -> { mob(l, EntityType.ZOMBIE, o.offset(4, 0, 0)); mob(l, EntityType.ZOMBIE, o.offset(3, 0, 3)); };
        Runnable hall = () -> { WalkStages.fill(l, o.offset(-16, 0, -3), o.offset(16, 5, 3), Blocks.STONE.defaultBlockState()); WalkStages.fill(l, o.offset(-16, 0, 0), o.offset(16, 1, 0), Blocks.AIR.defaultBlockState()); };
        // (absorption takes the arrows, or the first would end the scene: his health stays at 4)
        Runnable low = () -> { has.accept(Items.COBBLESTONE, 8); has.accept(Items.STONE_PICKAXE, 1); c.setHealth(4); c.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.ABSORPTION, 1200, 4)); com.claudemod.body.Reflex.word(c, "{\"back_off_below\":8}"); mob(l, EntityType.SKELETON, o.offset(14, 0, 0)); };
        Runnable rock = () -> { has.accept(Items.COBBLESTONE, 2); c.setHealth(8); mob(l, EntityType.SKELETON, o.offset(7, 0, 0)); mob(l, EntityType.SKELETON, o.offset(7, 0, 4)); mob(l, EntityType.SKELETON, o.offset(8, 0, -4)); };
        Runnable ledge = () -> { WalkStages.fill(l, o.offset(-20, -6, -20), o.offset(20, -1, 20), Blocks.AIR.defaultBlockState()); WalkStages.fill(l, o.offset(-20, -1, 0), o.offset(0, -1, 0), Blocks.STONE.defaultBlockState()); };
        return List.of(
            new Scene("nobody there, a block and a pickaxe", 5, 0, null, () -> { has.accept(Items.DIRT, 1); has.accept(Items.STONE_PICKAXE, 1); }),
            new Scene("two zombies 4 off, a block and a pickaxe", 14, 3, null, () -> { has.accept(Items.DIRT, 1); has.accept(Items.STONE_PICKAXE, 1); two.run(); }),
            new Scene("two zombies 4 off, 20 blocks", 14, 3, null, () -> { has.accept(Items.COBBLESTONE, 20); two.run(); }),
            new Scene("a walk on, a zombie 8 off", 14, 3, null, () -> { has.accept(Items.DIRT, 2); mob(l, EntityType.ZOMBIE, o.offset(-8, 0, 0)); }),
            new Scene("a tunnel, a zombie 6 off", 5, 3, null, () -> { hall.run(); has.accept(Items.COBBLESTONE, 6); mob(l, EntityType.ZOMBIE, o.offset(6, 0, 0)); }),
            new Scene("a tunnel, a bow 10 off", 5, 5, null, () -> { hall.run(); has.accept(Items.COBBLESTONE, 6); mob(l, EntityType.SKELETON, o.offset(10, 0, 0)); }),
            new Scene("4 health, backing off under 8, a bow 14 off", 5, 10, null, () -> low.run()),
            new Scene("4 health, backing off under 8, a bow comes 14 off", 5, 10, null, () -> { low.run(); MindStages.foes.forEach(net.minecraft.world.entity.Entity::discard); MindStages.foes.clear(); }),
            new Scene("a collect on, 5 health, zombies 6 and 9 off", 14, 3, null, () -> { ground(l, o, Blocks.STONE); WalkStages.fill(l, o.offset(2, 0, -3), o.offset(2, 1, 3), Blocks.COAL_ORE.defaultBlockState()); has.accept(Items.STONE_PICKAXE, 1); c.setHealth(5); mob(l, EntityType.ZOMBIE, o.offset(-6, 0, 0)); mob(l, EntityType.ZOMBIE, o.offset(0, 0, 9)); }),
            // (death 48, 12-23 07:41: three `place` calls to wall himself in, no cobblestone on him, dead 13 s later)
            new Scene("5 health, no block, a dark cave, zombies 5, 7 and 14 off", 14, 3, null, () -> { ground(l, o, Blocks.STONE); WalkStages.fill(l, o.offset(-32, 4, -32), o.offset(32, 4, 32), Blocks.STONE.defaultBlockState()); l.setDayTime(18000); has.accept(Items.STONE_PICKAXE, 1); has.accept(Items.STONE_SWORD, 1); c.setHealth(5); mob(l, EntityType.ZOMBIE, o.offset(5, 0, 0)); mob(l, EntityType.ZOMBIE, o.offset(-5, 0, 5)); mob(l, EntityType.ZOMBIE, o.offset(14, 0, 0)); }),
            // (death 52, 12-23 08:58: 24 s of digging in plain sight of three)
            // (one of them comes after him now and then: another spot then, and one arrow more)
            new Scene("by hand, 2 blocks, three bows 7 to 9 off, a rock", 80, 10,  null, () -> { ground(l, o, Blocks.STONE); rock.run(); WalkStages.fill(l, o.offset(-6, 0, -2), o.offset(-6, 2, 2), Blocks.STONE.defaultBlockState()); }),
            new Scene("by hand, 2 blocks, three bows 7 to 9 off, dirt over stone", 80, 10, null, () -> { WalkStages.fill(l, o.offset(-48, -6, -48), o.offset(48, -2, 48), Blocks.STONE.defaultBlockState()); rock.run(); }),
            new Scene("by hand, 3 blocks, a tunnel, two bows, no way out", 3, 6, "You're shutting yourself in all the same", () -> { ground(l, o, Blocks.STONE); hall.run(); l.setBlock(o.offset(9, 0, 0), Blocks.STONE.defaultBlockState(), 3); l.setBlock(o.offset(-9, 0, 0), Blocks.STONE.defaultBlockState(), 3); has.accept(Items.COBBLESTONE, 3); mob(l, EntityType.SKELETON, o.offset(8, 0, 0)); mob(l, EntityType.SKELETON, o.offset(-8, 0, 0)); }),
            // (death 55, 12-23 09:32: 83 ticks, 7 health, reckoned at 1.4 arrows; two landed, 60 apart)
            new Scene("a wooden pickaxe, a tunnel, one of the bows 2 off, 8 health, no way out", 3, 5.1f, "You're shutting yourself in all the same", () -> { ground(l, o, Blocks.COBBLESTONE); hall.run(); l.setBlock(o.offset(3, 0, 0), Blocks.STONE.defaultBlockState(), 3); l.setBlock(o.offset(3, 1, 0), Blocks.STONE.defaultBlockState(), 3); l.setBlock(o.offset(-1, 0, 0), Blocks.STONE.defaultBlockState(), 3); l.setBlock(o.offset(-1, 1, 0), Blocks.STONE.defaultBlockState(), 3); has.accept(Items.WOODEN_PICKAXE, 1); c.setHealth(8); mob(l, EntityType.SKELETON, o.offset(2, 0, 0)); }),
            new Scene("a wooden pickaxe, one of the bows, 5 off, 8 health", 30, 5, null, () -> { ground(l, o, Blocks.COBBLESTONE); has.accept(Items.WOODEN_PICKAXE, 1); c.setHealth(8); mob(l, EntityType.SKELETON, o.offset(5, 0, 0)); }),
            new Scene("by hand, 2 blocks, nobody there", 18, 0, null, () -> { ground(l, o, Blocks.STONE); has.accept(Items.COBBLESTONE, 2); }),
            // (12-23 09:06, twice, 55 s and no word: he never had ground under him)
            new Scene("afloat in a shaft, a wooden pickaxe, a bow 12 below", 2, 6, "there's no ground you know of", () -> { WalkStages.fill(l, o.offset(-3, -17, -3), o.offset(3, 4, 3), Blocks.STONE.defaultBlockState()); WalkStages.fill(l, o.offset(0, -14, 0), o.offset(0, -2, 0), Blocks.WATER.defaultBlockState()); WalkStages.fill(l, o.offset(0, -1, 0), o.offset(0, 1, 0), Blocks.AIR.defaultBlockState()); has.accept(Items.WOODEN_PICKAXE, 1); c.teleportTo(l, o.getX() + 0.5, o.getY() - 2, o.getZ() + 0.5, 0, 0); mob(l, EntityType.SKELETON, o.offset(0, -14, 0)); }),
            new Scene("afloat in a pond, a shore 5 off", 8, 0, null, () -> { WalkStages.fill(l, o.offset(-5, -4, -5), o.offset(5, -1, 5), Blocks.WATER.defaultBlockState()); has.accept(Items.DIRT, 2); }),
            new Scene("afloat, no shore", 5 /* (the search takes half a second by the clock, and here the ticks run faster than that) */, 0, "there's no ground you know of", () -> { WalkStages.fill(l, o.offset(-20, -6, -20), o.offset(20, -1, 20), Blocks.WATER.defaultBlockState()); has.accept(Items.DIRT, 2); }),
            // (death 72, 12-23 15:10: 20 health and 111 cobblestone on him, two calls, "it takes more blocks than you have", shot dead 16 s later. A block of ground one thick, a drop on three sides, nothing over him)
            new Scene("a ledge, 64 blocks, nobody there", 12, 0, null, () -> { ledge.run(); has.accept(Items.COBBLESTONE, 64); }),
            new Scene("a ledge, at its very rim, 64 blocks", 12, 0, null, () -> { ledge.run(); has.accept(Items.COBBLESTONE, 64); c.teleportTo(l, o.getX() + 1.2, o.getY(), o.getZ() + 0.5, 0, 0); }),
            new Scene("a ledge, dark, a zombie 7 off, two bows across the drop", 12, 12, null, () -> { ledge.run(); has.accept(Items.COBBLESTONE, 64); c.setHealth(20); l.setDayTime(18000); for (int z : new int[] {-3, 3}) { WalkStages.fill(l, o.offset(10, -6, z), o.offset(10, -1, z), Blocks.STONE.defaultBlockState()); mob(l, EntityType.SKELETON, o.offset(10, 0, z)); } mob(l, EntityType.ZOMBIE, o.offset(-7, 0, 0)); }),
            new Scene("a ledge, 5 blocks", 2, 0, "it takes 13 blocks here and you have 5, and the ground under you is one block thick", () -> { ledge.run(); has.accept(Items.COBBLESTONE, 5); }),
            new Scene("open stone, 12 blocks, by hand", 6, 0, null, () -> { ground(l, o, Blocks.STONE); has.accept(Items.COBBLESTONE, 12); }),
            new Scene("stone, a pickaxe, nothing else", 5, 0, null, () -> { ground(l, o, Blocks.STONE); has.accept(Items.STONE_PICKAXE, 1); }),
            new Scene("by hand, something slows him half way", 70 /* (two stones, 7.5 s each, five times that from the third second on) */, 0, null, () -> { ground(l, o, Blocks.STONE); has.accept(Items.COBBLESTONE, 2); slow = c.tickCount + 60; }),
            new Scene("stone, bare hands", 2, 0, "it takes 1 block here and you have none", () -> ground(l, o, Blocks.STONE)),
            new Scene("sand, nothing else", 5, 0, "you're not shut in", () -> ground(l, o, Blocks.SAND)));
    }
}
