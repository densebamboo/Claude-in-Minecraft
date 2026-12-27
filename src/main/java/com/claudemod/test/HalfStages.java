package com.claudemod.test;

import com.claudemod.ClaudeMod;
import com.claudemod.body.Body;
import com.claudemod.body.End;
import com.claudemod.body.Keys;
import com.claudemod.body.Move;
import com.claudemod.entity.ClaudeEntity;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Stage 3450, his body beside a player's: what a player's own game does for them and the server doesn't, a leg for each row of CLIENT-HALF-2026-12-24.md. The keys go in by hand, for so many ticks; what comes of them is the game's own code, read there. */
final class HalfStages {
    private HalfStages() {}
    /** What he presses in each tick, and what's wrong at the end (null: nothing). */
    private record Leg(String is, int ticks, Runnable set, ObjIntConsumer<Keys> press, Supplier<String> wrong) {}
    private static final Vec3 EAST = new Vec3(1, 0, 0);
    private static List<Leg> legs = List.of(); private static final List<String> red = new ArrayList<>(); private static int at, began, n; private static double off, x0; private static float seen; private static boolean flag, was; private static Object paper; private static String how; private static Entity foe; private static ClaudeEntity c;

    static boolean run(int[] stage, int[] t, ClaudeEntity g, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        c = g; if (t[0] == 1) { Body.test = true; at = -1; began = 0; red.clear(); MindStages.lead(said -> { told += said; return ""; }); } BlockPos o = MindStages.scene(t, 59050, c, h, level, mock); if (t[0] < 60) return true; // (his old head comes to in the first ticks, and stops whatever he's at)
        if (t[0] == 60) { legs = legs(level, o).stream().filter(l -> l.is.matches(".*(" + System.getProperty("claude.leg", "") + ").*")).toList(); }
        if (at >= 0 && t[0] - began < legs.get(at).ticks + 6) return true;
        if (at >= 0) { Leg l = legs.get(at); String no = l.wrong.get(); if (no != null) red.add(l.is + ": " + no); ClaudeMod.LOGGER.info("[Claude test] 3450 {}: {}", l.is, no == null ? "ok" + (l.is.startsWith("sand") ? how : "") : "RED, " + no); }
        c.stopRiding(); for (Entity e : MindStages.foes) e.discard(); MindStages.foes.clear(); if (foe != null) foe.discard(); foe = null; level.getEntitiesOfClass(Boat.class, new net.minecraft.world.phys.AABB(o).inflate(16)).forEach(Entity::discard); ClaudeBodyTest.basePlatform(level, o, 16); c.stopUsingItem(); c.removeAllEffects(); c.clearFire(); c.getInventory().clearContent(); for (var s : EquipmentSlot.values()) c.setItemSlot(s, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.resetFallDistance(); c.setSprinting(false); c.body = null;
        mock[0].teleportTo(level, o.getX() - 14, o.getY(), o.getZ() + 14, 0, 0);
        if (++at == legs.size()) { Body.test = false; ClaudeBodyTest.check(red.isEmpty(), red.size() + " of " + legs.size() + " red: " + String.join(" ## ", red)); MindStages.done(stage, t, c, level, o, legs.size() + " green"); return true; }
        put(o.getX() - 11.5, o.getY(), o.getZ() + 0.5); how = ""; n = 0; off = x0 = 0; seen = 0; flag = was = false; paper = null; Leg l = legs.get(at); l.set.run(); began = t[0];
        Body.of(c).take(new Move() { @Override public End tick(ClaudeEntity g, Keys k) { if (l.is.matches("sand.*|a slime.*") && n < 24) how += String.format(" | %.2f %.2f v %.2f %.2f%s", c.getX() - o.getX(), c.getY() - o.getY(), c.getDeltaMovement().x, c.getDeltaMovement().y, c.onGround() ? "" : " air"); if (n < l.ticks) l.press.accept(k, n++); return null; } @Override public String now() { return l.is; } }, c.tickCount); return true;
    }
    private static String told = ""; private static int out; private static float fed;
    /** A line of his in tick 14 of those keys: `out` is the tick it stands in the chat from. */
    private static Leg talks(String is, int ticks, Runnable set, ObjIntConsumer<Keys> press, Supplier<String> wrong) {
        return new Leg("talks " + is, ticks, () -> { com.claudemod.director.ClaudeChat.lastSaid = null; told = ""; out = -1; set.run(); }, (k, n) -> { if (out < 0 && com.claudemod.director.ClaudeChat.lastSaid != null) { out = n; how = c.isUsingItem() ? "with his " + c.getUseItem().getItem() + " in use" : c.onGround() ? "" : "in the air"; } press.accept(k, n); if (n == 14) com.claudemod.mind.Mind.of(c).speak("hm"); }, () -> out < 0 ? "it never came out" : wrong.get());
    }
    private static void put(double x, double y, double z) { c.teleportTo(c.serverLevel(), x, y, z, -90, 0); c.setDeltaMovement(Vec3.ZERO); }
    private static void other(Item i) { c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(i)); }
    private static void main(Item i) { c.getInventory().selected = 0; c.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(i, new ItemStack(i).getMaxStackSize() > 1 ? 8 : 1)); }
    private static Mob still(ServerLevel l, EntityType<? extends Mob> of, double x, double z) { Mob m = of.create(l); m.setNoAi(true); m.moveTo(c.getX() + x, c.getY(), c.getZ() + z, 90, 0); l.addFreshEntity(m); MindStages.foes.add(m); return m; }
    private static String hurt(Entity e, boolean should) { boolean is = e instanceof LivingEntity m && m.getHealth() < m.getMaxHealth(); return is == should ? null : "the " + e.getType().toShortString() + (is ? " is hurt" : " isn't hurt"); }

    /** Him on paper from that tick on, with the same keys: what a way is reckoned with has to be what his body does (Ghost). */
    private static void paper(Keys k, int from, int slow) {
        try {
            Class<?> of = Class.forName("com.claudemod.body.Ghost"); if (n - 1 < from) return;
            if (paper == null) { Constructor<?> make = of.getDeclaredConstructor(net.minecraft.world.entity.LivingEntity.class); make.setAccessible(true); paper = make.newInstance(c); }
            Field p = of.getDeclaredField("at"), s = of.getDeclaredField("slow"); p.setAccessible(true); s.setAccessible(true); off = Math.max(off, ((Vec3) p.get(paper)).distanceTo(c.position())); if (slow == n - 1) s.setInt(paper, 99); if (k.sneak && !was) { Method low = of.getDeclaredMethod("sneak"); low.setAccessible(true); low.invoke(paper); } was = k.sneak;
            Method tick = of.getDeclaredMethod("tick", Vec3.class, boolean.class, boolean.class); tick.setAccessible(true); tick.invoke(paper, k.walk.lengthSqr() < 1e-6 ? null : k.walk.normalize(), k.jump, k.sprint);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
    private static String both(String no) { return off < 0.03 ? no : (no == null ? "" : no + "; ") + String.format("on paper he's %.2f off", off); }
    /** At a run from the start, and those keys with it. */
    private static void runs(Keys k) { k.walk = EAST; k.sprint = true; }
    private static String sprints(boolean should) { return flag == should ? null : flag ? "he sprints" : "his sprint is over"; }
    private static String charge() { return seen < 0.4 ? null : String.format("his next blow was charged to %.2f a tick later", seen); }

    private static List<Leg> legs(ServerLevel l, BlockPos o) {
        List<Leg> all = new ArrayList<>();
        // rows 20-25: what starts a sprint, what ends one, and his pace
        // the chat takes every key off him, as it does a player
        all.add(talks("at a run", 30, () -> {}, (k, n) -> { runs(k); if (n > 11 && !c.isSprinting()) seen++; }, () -> seen == 1 ? null : "his sprint was off for " + (int) seen + " ticks, a player's is for 1"));
        all.add(talks("in a leap", 34, () -> {}, (k, n) -> { runs(k); k.jump = n == 12; if (n > 11 && !c.onGround() && !c.isSprinting()) seen++; }, () -> !how.isEmpty() ? "it went out " + how : seen > 0 ? "his sprint is gone in the air" : null));
        all.add(talks("with his mouth full", 60, () -> { main(Items.BREAD); c.getFoodData().setFoodLevel(10); }, (k, n) -> { if (n > 8 && c.getFoodData().getFoodLevel() == 10) k.use = InteractionHand.MAIN_HAND; if (n == 45) fed = c.getFoodData().getFoodLevel(); }, () -> !how.isEmpty() ? "it went out " + how : fed <= 10 ? "the bread isn't eaten" : out > 45 ? "only after his second loaf, at " + out : null));
        all.add(talks("behind his shield", 110, () -> other(Items.SHIELD), (k, n) -> { if (n > 4 && n < 90) { k.use = InteractionHand.OFF_HAND; if (n > 11 && !c.isUsingItem()) seen++; } }, () -> !how.isEmpty() ? "it went out " + how : seen > 0 ? "the shield came down for it" : !told.contains("isn't out yet") ? "he isn't told that it waits: " + told : out > 95 ? "out only at " + out : null));
        all.add(talks("as he digs", 70, () -> { main(Items.IRON_PICKAXE); BlockPos p = o.offset(-9, 1, 0); l.setBlock(p, Blocks.STONE_BRICKS.defaultBlockState(), 2); paper = make("Dig", 1, p); }, (k, n) -> { if (n < 11) return; if (seen == 0 && ((Move) paper).tick(c, k) instanceof End) seen = n; }, () -> seen == 0 ? "the block stands" : out < seen - 1 ? "it went out in the middle of the block, at " + out + " of " + (int) seen : null));
        all.add(new Leg("a shield up at a run", 26, () -> other(Items.SHIELD), (k, n) -> { runs(k); if (n >= 12) k.use = InteractionHand.OFF_HAND; paper(k, 10, 12); if (n == 22) { flag = c.isSprinting() && c.isUsingItem(); how = "sprints " + c.isSprinting() + ", shield " + c.isUsingItem() + ", " + c.position() + " " + c.getDeltaMovement(); } }, () -> both(sprints(true) == null ? null : how)));
        all.add(new Leg("a shield up at a run, with jumps", 40, () -> other(Items.SHIELD), (k, n) -> { runs(k); if (n >= 12) k.use = InteractionHand.OFF_HAND; k.jump = n > 14 && c.onGround(); paper(k, 10, 12); if (n == 36) flag = c.isSprinting() && c.isUsingItem(); }, () -> both(sprints(true))));
        all.add(new Leg("the shield up first, then the sprint key", 24, () -> other(Items.SHIELD), (k, n) -> { k.use = InteractionHand.OFF_HAND; if (n > 6) runs(k); if (n == 20) flag = c.isSprinting(); }, () -> sprints(false)));
        all.add(new Leg("crouched at a run", 26, () -> {}, (k, n) -> { runs(k); k.sneak = n >= 12; paper(k, 13, -1); if (n == 22) flag = c.isSprinting(); }, () -> both(sprints(true))));
        all.add(new Leg("crouched first, then the sprint key", 24, () -> {}, (k, n) -> { k.sneak = true; if (n > 6) runs(k); /* (both in one tick: a player's game still starts to run) */ if (n == 20) flag = c.isSprinting(); }, () -> sprints(false)));
        all.add(new Leg("blind at a run", 26, () -> {}, (k, n) -> { runs(k); if (n == 12) c.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200)); if (n == 22) flag = c.isSprinting(); }, () -> sprints(true)));
        all.add(new Leg("the sprint key let go of, W held", 24, () -> {}, (k, n) -> { runs(k); k.sprint = n < 12; if (was && !c.isSprinting() && c.zza > 0) flag = true; paper(k, 10, -1); was = c.isSprinting(); }, () -> both(!flag ? null : "the sprint was over with W down: a player lets go of W for it")));
        for (int turn : new int[] {5, 20}) { Vec3 way = Vec3.directionFromRotation(0, -90 - turn); all.add(new Leg("along a wall, " + turn + " degrees into it", 34, () -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-13, 0, -1), o.offset(14, 2, -1))) l.setBlock(q, Blocks.STONE.defaultBlockState(), 2); put(o.getX() - 11.5, o.getY(), o.getZ() + 0.302); }, (k, n) -> { k.walk = way; k.sprint = true; paper(k, 12, -1); if (n == 30) flag = c.isSprinting(); }, () -> both(sprints(turn < 8)))); }
        all.add(new Leg("flat in a gap one high", 36, () -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-13, 0, -1), o.offset(14, 1, 1))) if (q.getZ() != o.getZ() || q.getY() > o.getY()) l.setBlock(q, Blocks.STONE.defaultBlockState(), 2); c.setPose(Pose.SWIMMING); c.refreshDimensions(); }, (k, n) -> { if (n < 10) return; if (n == 10) x0 = c.getX(); runs(k); if (n == 30) off = c.getX() - x0; },
            () -> c.getPose() != Pose.SWIMMING ? "setup: he doesn't lie flat, " + c.getPose() : off > 1.5 || off < 0.8 ? String.format("%.2f blocks in a second, a player makes 1.3", off) : null));
        // rows 38-41: what his crosshair is on
        all.add(new Leg("a pig behind tall grass", 40, () -> { main(Items.IRON_SWORD); l.setBlock(o.offset(-11, 0, 0), Blocks.TALL_GRASS.defaultBlockState(), 2 | 16); l.setBlock(o.offset(-11, 1, 0), Blocks.TALL_GRASS.defaultBlockState().setValue(DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2 | 16); foe = still(l, EntityType.PIG, 2, 0); }, (k, n) -> { if (n < 30) return; if (n == 30 && !l.getBlockState(o.offset(-11, 1, 0)).is(Blocks.TALL_GRASS)) flag = true; if (n == 30) strike(k, foe); }, () -> flag ? "setup: the grass is gone" : hurt(foe, false)));
        all.add(new Leg("a pig behind tall grass, two clicks", 45, () -> { main(Items.IRON_SWORD); l.setBlock(o.offset(-11, 0, 0), Blocks.TALL_GRASS.defaultBlockState(), 2 | 16); l.setBlock(o.offset(-11, 1, 0), Blocks.TALL_GRASS.defaultBlockState().setValue(DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2 | 16); foe = still(l, EntityType.PIG, 2, 0); }, (k, n) -> { if (n == 30 || n == 33) strike(k, foe); }, () -> hurt(foe, true)));
        all.add(new Leg("a pig past a cow's flank", 40, () -> { main(Items.IRON_AXE); foe = still(l, EntityType.PIG, 2.1, 0); still(l, EntityType.COW, 1.1, -0.55); }, (k, n) -> { if (n == 30) strike(k, foe); }, () -> hurt(foe, true)));
        all.add(new Leg("a pig behind short grass", 40, () -> { main(Items.IRON_SWORD); l.setBlock(o.offset(-11, 0, 0), Blocks.SHORT_GRASS.defaultBlockState(), 2); foe = still(l, EntityType.PIG, 2, 0); }, (k, n) -> { if (n == 30) strike(k, foe); }, () -> hurt(foe, true)));
        all.add(new Leg("a pig behind a cow", 40, () -> { main(Items.IRON_AXE); foe = still(l, EntityType.PIG, 2.1, 0); still(l, EntityType.COW, 1.1, 0); }, (k, n) -> { if (n == 30) strike(k, foe); }, () -> hurt(foe, false)));
        all.add(new Leg("a zombie with only its head in sight", 40, () -> { main(Items.IRON_SWORD); l.setBlock(o.offset(-11, 0, 0), Blocks.STONE.defaultBlockState(), 2); foe = still(l, EntityType.HUSK, 2, 0); }, (k, n) -> { if (n == 30) strike(k, foe); }, () -> hurt(foe, true)));
        all.add(new Leg("a fireball three and a half off", 34, () -> { main(Items.IRON_SWORD); }, (k, n) -> { if (n == 25) { var f = new LargeFireball(l, still(l, EntityType.HUSK, 14, 9), Vec3.ZERO, 1); f.moveTo(c.getX() + 4, c.getEyeY() - 0.5, c.getZ()); f.setDeltaMovement(Vec3.ZERO); f.accelerationPower = 0; l.addFreshEntity(f); foe = f; } if (n == 30) strike(k, foe); }, () -> ((LargeFireball) foe).getOwner() == c ? null : "he can't reach it"));
        // rows 68 and 71: what the server does after each move of a player's
        all.add(new Leg("thrown up in the middle of a fall", 40, () -> put(o.getX() - 11.5, o.getY() + 9, o.getZ() + 0.5), (k, n) -> { if (n == 10) { x0 = c.fallDistance; c.setDeltaMovement(0, 0.6, 0); } if (n == 13) seen = c.fallDistance; }, () -> x0 < 1 ? "setup: fell only " + x0 : seen > 0 ? String.format("on the way up he still had %.1f blocks of fall in him", seen) : null));
        all.add(new Leg("a wind charge's grace, on the ground", 60, () -> { c.currentImpulseImpactPos = c.position(); c.setIgnoreFallDamageFromCurrentImpulse(true); }, (k, n) -> {}, () -> c.isIgnoringFallDamageFromCurrentImpulse() ? "it still holds, 3 s later" : null));
        // rows 27, 32, 45, 46, 48, 50: his hands, and his feet in a block
        all.add(new Leg("a blow while he rows", 45, () -> boat(l), (k, n) -> { if (n < 8) return; k.walk = EAST; if (n == 30) { strike(k, foe); k.exact = false; } }, () -> c.getVehicle() == null ? "setup: not in the boat" : hurt(foe, false)));
        all.add(new Leg("a blow from a boat at rest", 45, () -> boat(l), (k, n) -> { if (n == 30) strike(k, foe); }, () -> c.getVehicle() == null ? "setup: not in the boat" : hurt(foe, true)));
        all.add(new Leg("a snowball costs the blow's charge", 36, () -> main(Items.SNOWBALL), (k, n) -> { if (n == 30) { k.use = InteractionHand.MAIN_HAND; k.look = c.getEyePosition().add(5, 3, 0); } if (n == 31) seen = c.getAttackStrengthScale(0.5f); }, HalfStages::charge));
        all.add(new Leg("a block set costs the blow's charge", 36, () -> main(Items.STONE), (k, n) -> { if (n == 30) set(k, new BlockHitResult(Vec3.atCenterOf(o.offset(-10, -1, 0)).add(0, 0.5, 0), Direction.UP, o.offset(-10, -1, 0), false)); if (n == 31) { seen = c.getAttackStrengthScale(0.5f); flag = l.getBlockState(o.offset(-10, 0, 0)).is(Blocks.STONE); } }, () -> flag ? charge() : "setup: no block there"));
        all.add(new Leg("a sprint's blow on a pig", 30, () -> { main(Items.IRON_SWORD); foe = still(l, EntityType.PIG, 5.5, 1.3); }, (k, n) -> { runs(k); if (n > 12 && !flag && c.getEyePosition().distanceTo(foe.position()) < 3) { flag = true; x0 = c.getDeltaMovement().x; strike(k, foe); k.exact = false; } else if (flag && seen == 0) seen = (float) (c.getDeltaMovement().x / x0); }, () -> hurt(foe, true) != null ? hurt(foe, true) : seen < 0.8 ? String.format("%.2f of his speed left, a player keeps it", seen) : null));
        all.add(new Leg("the shield with bread in his hand", 24, () -> { main(Items.BREAD); other(Items.SHIELD); c.getFoodData().setFoodLevel(10); }, (k, n) -> { if (n >= 10) k.use = InteractionHand.OFF_HAND; if (n == 14) flag = c.isBlocking() || c.isUsingItem() && c.getUsedItemHand() == InteractionHand.OFF_HAND; }, () -> flag ? "the shield is up: that key eats the bread" : null));
        all.add(new Leg("a snowball thrown on the run", 30, () -> main(Items.SNOWBALL), (k, n) -> { k.walk = EAST; k.look = c.getEyePosition().add(0, 3, -20); k.exact = true; if (n == 20) { x0 = c.getX() - c.xOld; k.use = InteractionHand.MAIN_HAND; } if (n == 20) off = c.getX(); if (n == 21) off = c.getX() - off; if (n == 21) for (var s : l.getEntitiesOfClass(net.minecraft.world.entity.projectile.Snowball.class, c.getBoundingBox().inflate(6))) { flag = true; seen = (float) s.getDeltaMovement().x; } }, () -> !flag ? "setup: no snowball" : off < 0.15 ? "setup: he stands" : seen > off * 0.7 ? null : String.format("he goes %.2f a tick, and it takes %.2f of that along", off, seen)));
        all.add(new Leg("a pearl at a spot, in the middle of a fall", 70, () -> { main(Items.ENDER_PEARL); put(o.getX() - 11.5, o.getY() + 8, o.getZ() + 0.5); foe = null; try { Constructor<?> make = Class.forName("com.claudemod.body.Held").getDeclaredConstructors()[0]; make.setAccessible(true); paper = make.newInstance("use", o.offset(3, -1, 0), null, null, 1); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } }, (k, n) -> { if (n >= 8 && !flag) flag = ((Move) paper).tick(c, k) != null; if (c.getX() > o.getX() - 8 && off == 0) off = c.position().distanceTo(o.offset(3, 0, 0).getBottomCenter()); }, () -> off == 0 ? "setup: no pearl got him anywhere" : off < 2.5 ? null : String.format("it took him %.1f past the spot", off)));
        all.add(new Leg("blind, a husk ten off", 30, () -> c.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 400)), (k, n) -> { if (n == 5) foe = still(l, EntityType.HUSK, 10, 0); if (n > 8) flag |= sees(foe); }, () -> flag ? "he sees it" : null));
        all.add(new Leg("blind, a husk three off", 30, () -> c.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 400)), (k, n) -> { if (n == 5) foe = still(l, EntityType.HUSK, 3, 0); if (n > 8) flag |= sees(foe); }, () -> flag ? null : "he doesn't see it"));
        all.add(new Leg("the darkness, a husk eighteen off", 60, () -> c.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 400)), (k, n) -> { if (n == 35) foe = still(l, EntityType.HUSK, 18, 0); if (n > 38) flag |= sees(foe); }, () -> flag ? "he sees it" : null));
        all.add(new Leg("blind, a block set ten off", 30, () -> { l.setBlock(o.offset(-2, 1, 0), Blocks.AIR.defaultBlockState(), 2); c.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 400)); }, (k, n) -> { if (n == 5) l.setBlock(o.offset(-2, 1, 0), Blocks.GOLD_BLOCK.defaultBlockState(), 2); if (n > 8) flag |= com.claudemod.entity.life.Perception.seesBlock(c, l, o.offset(-2, 1, 0)); }, () -> flag ? "he sees it" : null));
        BlockPos b = o.offset(-8, 0, 0); // (three and a half off him, a cow before it, over its top nothing of it to be seen)
        all.add(new Leg("digs a stone, a cow before it", 160, () -> { main(Items.IRON_PICKAXE); l.setBlock(b, Blocks.STONE.defaultBlockState(), 2); foe = still(l, EntityType.COW, 1.7, 0); paper = make("Dig", 1, b); }, (k, n) -> past(k, l.getBlockState(b).isAir()), () -> !was ? "it still stands" : flag ? "he dug it through the cow" : null));
        all.add(new Leg("sets a stone, a cow before it", 160, () -> { main(Items.STONE); foe = still(l, EntityType.COW, 1.7, 0); paper = make("Place", 4, b, Items.STONE, (java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState>) s -> true, "a stone"); }, (k, n) -> past(k, l.getBlockState(b).is(Blocks.STONE)), () -> !was ? "it isn't there" + how : flag ? "he set it through the cow" : null));
        all.add(new Leg("opens a chest, a cow before it", 160, () -> { l.setBlock(b, Blocks.CHEST.defaultBlockState(), 2); foe = still(l, EntityType.COW, 1.7, 0); paper = make("Use", 6, b, null, null, false, 1, 0); }, (k, n) -> past(k, c.containerMenu != c.inventoryMenu), () -> !was ? "it's still shut" : flag ? "he opened it through the cow" : null));
        all.add(new Leg("a slime block on a piston under him", 50, () -> { l.setBlock(o.offset(-12, -2, 0), Blocks.PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.piston.PistonBaseBlock.FACING, Direction.UP), 3); l.setBlock(o.offset(-12, -1, 0), Blocks.SLIME_BLOCK.defaultBlockState(), 3); }, (k, n) -> { if (n == 12) l.setBlock(o.offset(-13, -2, 0), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3); off = Math.max(off, c.getY() - o.getY()); }, () -> off > 3 ? null : String.format("he went up %.1f, a player flies", off) + how));
        all.add(new Leg("a window open in a portal", 40, () -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-13, -1, 0), o.offset(-11, 2, 0))) l.setBlock(q, (q.getX() == o.getX() - 12 && q.getY() >= o.getY() && q.getY() < o.getY() + 2 ? Blocks.NETHER_PORTAL : Blocks.OBSIDIAN).defaultBlockState(), 2 | 16); l.setBlock(o.offset(-12, 0, 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 2); }, (k, n) -> {
            if (n == 5) flag = c.portalProcess != null; if (n == 10) { c.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, p) -> new net.minecraft.world.inventory.CraftingMenu(id, inv, net.minecraft.world.inventory.ContainerLevelAccess.create(l, o.offset(-12, 0, 2))), net.minecraft.network.chat.Component.literal("a table"))); if (c.containerMenu == c.inventoryMenu) x0 = 1; } if (n == 14 && c.containerMenu != c.inventoryMenu) seen = 1; }, () -> !flag ? "setup: he isn't in the portal" : x0 > 0 ? "setup: no window" : seen > 0 ? "it stays open" : null));
        all.add(new Leg("sand down in his side", 30, () -> { l.setBlock(o.offset(-11, 0, 0), Blocks.SAND.defaultBlockState(), 2); l.setBlock(o.offset(-11, 1, 0), Blocks.SAND.defaultBlockState(), 2); put(o.getX() - 11.1, o.getY(), o.getZ() + 0.5); x0 = c.getX(); }, (k, n) -> { if (n == 4) off = x0 - c.getX(); }, () -> off > 0.05 ? null : String.format("four ticks on he's %.2f out of it, a player 0.1 a tick", off) + how));
        var bar = new net.minecraft.server.level.ServerBossEvent(net.minecraft.network.chat.Component.literal("a bar with a fog"), net.minecraft.world.BossEvent.BossBarColor.PINK, net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS); bar.setCreateWorldFog(true);
        Runnable pool = () -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, 0, -2), o.offset(0, 3, 2))) l.setBlock(q, Blocks.STONE.defaultBlockState(), 2); for (BlockPos q : BlockPos.betweenClosed(o.offset(-13, 0, -1), o.offset(-1, 3, 1))) l.setBlock(q, Blocks.WATER.defaultBlockState(), 2); };
        all.add(talks("on one breath", 70, () -> { pool.run(); put(o.getX() - 11.5, o.getY() + 1, o.getZ() + 0.5); }, (k, n) -> { if (n < 45) runs(k); if (n > 12 && n < 45 && !c.isSwimming()) seen++; }, () -> seen > 0 ? "he came out of his swim for it, " + (int) seen + " ticks" : null));
        int[] dive = {-1, -1}; all.add(new Leg("down into the water at a sprint", 60, () -> { pool.run(); put(o.getX() - 11.5, o.getY() + 2.6, o.getZ() + 0.5); }, (k, n) -> { /* (the tick that begins with his eyes under is the one he sprints in: LocalPlayer.aiStep comes after Entity.updateFluidOnEyes) */
            BlockPos q = BlockPos.containing(c.getEyePosition()); if (dive[0] < 0 && q.getY() + l.getFluidState(q).getHeight(l, q) > c.getEyeY()) dive[0] = n; if (dive[1] < 0 && dive[0] >= 0 && c.isInWater() && c.isSprinting()) dive[1] = n - 1; k.walk = EAST; k.sprint = true; k.look = c.getEyePosition().add(5, -4, 0); }, () -> dive[0] < 0 ? "his eyes never went under" : dive[1] == dive[0] ? null : "his eyes are under from tick " + dive[0] + " on, he sprints from tick " + dive[1]));
        all.add(new Leg("the dragon's fog, he hears how far he sees", 20, () -> bar.addPlayer(c), (k, n) -> { if (n == 10) { how = com.claudemod.mind.Tools.you(c); bar.removePlayer(c); } }, () -> !how.contains(" Fog: you see 96 blocks far.") ? how : com.claudemod.mind.Tools.you(c).contains("Fog:") ? "the bar's gone, and he still hears of it" : null));
        return all;
    }
    private static Object make(String of, int takes, Object... with) { try { for (Constructor<?> m : Class.forName("com.claudemod.body." + of).getDeclaredConstructors()) if (m.getParameterCount() == takes) { m.setAccessible(true); return m.newInstance(with); } } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } throw new IllegalStateException(of); }
    /** A tick of the job; it's done since the last one: was that click's line through the creature before it? */
    private static void past(Keys k, boolean done) { Vec3 eye = c.getEyePosition(); if (done && !was) { was = true; flag = foe.getBoundingBox().clip(eye, eye.add(c.getLookAngle().scale(4.5))).isPresent(); } if (seen == 0 && ((Move) paper).tick(c, k) instanceof End e) { seen = 1; how += " | " + e.says(); } if (n % 10 == 0) how += String.format(" | %d: %.1f %.1f %.1f", n, c.getX() - foe.getX(), c.getY() - foe.getY(), c.getZ() - foe.getZ()); }
    private static boolean sees(Entity e) { com.claudemod.entity.life.Perception.lookAll(c); return com.claudemod.entity.life.Perception.seesNow(c, e); }
    private static void strike(Keys k, Entity e) { k.hit = e; k.look = Keys.aim(c, e); k.exact = true; }
    private static void boat(ServerLevel l) { main(Items.IRON_SWORD); Boat b = new Boat(l, c.getX(), c.getY(), c.getZ()); b.setYRot(-90); l.addFreshEntity(b); foe = still(l, EntityType.PIG, 0.4, 1.7); c.startRiding(b, true); }
    private static void set(Keys k, BlockHitResult h) { try { Method m = Class.forName("com.claudemod.body.Place").getDeclaredMethod("set", ClaudeEntity.class, Keys.class, BlockHitResult.class, int.class, IntConsumer.class); m.setAccessible(true); m.invoke(null, c, k, h, 0, (IntConsumer) r -> { }); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } }
}
