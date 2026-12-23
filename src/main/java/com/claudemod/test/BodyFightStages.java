package com.claudemod.test;

import com.claudemod.ClaudeMod;
import com.claudemod.body.Fight;
import com.claudemod.body.Keys;
import com.claudemod.body.Move;
import com.claudemod.body.Body;
import com.claudemod.body.End;
import com.claudemod.entity.ClaudeEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The new body's fight and reflexes (BODY-REWRITE.md, B2), without a mind: each scene ends dead, there or out, by the clock and by what it cost him. What an exact player could do by the game's numbers is the measure. */
final class BodyFightStages {
    private static int from, count; private static float lost, was; private static Fight fight; private static End end; private static ServerPlayer person; private static boolean broke, clicked;
    private static void check(boolean ok, String what) { ClaudeBodyTest.check(ok, what); }

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel home, ServerPlayer[] mock) {
        int s = stage[0]; ServerLevel level = s < 3237 || s > 3239 ? home : home.getServer().getLevel(net.minecraft.world.level.Level.NETHER); if (level != c.level() && t[0] < 10) c.teleportTo(level, 53154.5, 160, 62450.5 + at(s) * 100, -90, 0); // (3237-3239: in the Nether, over its roof)
        BlockPos o = MindStages.scene(t, 62450 + at(s) * 100, c, h, level, mock); person = mock[0];
        if (t[0] == 1) { Body.test = true; MindStages.lead(said -> ""); if (c.mind != null) c.mind.close(); c.mind = null; c.body = null; from = -1; lost = 0; end = null; fight = null; broke = clicked = false; }
        if (t[0] == 12) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -1, -30), o.offset(40, -1, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); }
        if (t[0] < 20) return true;
        if (from < 0) { for (int x = -14; x <= 40; x += 9) for (int z = -28; z <= 28; z += 7) if (!level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(o.offset(x, 0, z)))) { check(t[0] < 600, "setup: its chunks don't load"); java.util.concurrent.locks.LockSupport.parkNanos(10_000_000); /* (the ticks run as fast as they can, the chunks don't) */ return true; } from = t[0]; c.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200); c.setHealth(200); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(0); c.clearFire(); setup(s, c, o, level); was = c.getHealth(); if (s == 3156 || s == 3157) MindStages.mortal(person, c); else MindStages.struck = 0; return true; }
        int n = t[0] - from; log(c); if (c.getHealth() < was) lost += was - c.getHealth(); was = c.getHealth(); for (var e : MindStages.foes) if (e instanceof Mob m && m.isAlive() && m.getTarget() != c && m.distanceTo(c) < m.getAttributeValue(Attributes.FOLLOW_RANGE)) m.setTarget(c); // (further off the game's own mobs give up)
        boolean over = each(s, n, c, o, level), dead = lost >= 20 || c.getY() < o.getY() - 8; /* (200 on him, or one death ends every scene after it) */ double limit = LIMIT[at(s)]; if (!over && !dead && n < limit * 20) return true;
        String how = String.format("%s after %.1f s (%.0f allowed), %.1f health lost (%.0f allowed)%s%s", dead ? "dead" : over ? "done" : "not done", n / 20.0, limit, lost, COST[at(s)], end == null ? "" : ": " + end.says(), broke ? "; it blew up" : "");
        Body.test = false; if (c.mind != null) c.mind.close(); c.body = null; c.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20); for (var e : MindStages.foes) e.discard(); MindStages.foes.clear(); for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -9, -30), o.offset(40, 24, 30))) if (!level.getBlockState(q).isAir() && (q.getY() >= o.getY() || q.getY() < o.getY() - 1)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); c.moveTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setDeltaMovement(Vec3.ZERO); c.resetFallDistance(); c.setHealth(20); c.clearFire(); c.getInventory().clearContent();
        boolean ok = over && !dead && !broke && lost <= COST[at(s)] && (end == null || end.ok() || s == 3238 && end.says().contains("doesn't come nearer")) /* (one that stays out over the drop: he has a sword, no bow) */ && MindStages.struck == 0; if (MindStages.struck > 0) how += "; the person beside him hurt"; ClaudeMod.LOGGER.info("[Claude body] RESULT {} {} {}: {}", s, ok ? "OK" : "RED", NAME[at(s)], how);
        if (!Boolean.getBoolean("claude.collect")) check(ok, NAME[at(s)] + ": " + how); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); if (level != home) c.teleportTo(home, c.getX(), c.getY(), c.getZ(), -90, 0); MindStages.done(stage, t, c, level, o, how); return true;
    }
    private static int at(int s) { return s < 3190 ? s - 3150 : s < 3230 ? s - 3170 : s - 3190; } // (3150-3169, 3190-3209, 3230-3259)
    private static final String[] NAME = {"a zombie, bare", "three zombies, bare", "a skeleton 14 off, shield", "a creeper, no shield", "a blaze, shield", "a spider, bare", "a skeleton up on a pillar, bow", "a zombie beside a person", "a walk between two bows", "his hands' work with a zombie on him", "out of lava", "up for air", "a fall of 20 with a bucket", "a creeper lit beside him, no shield", "hungry with bread on him", "a ghast's shot sent back", "an enderman, shield", "a hoglin, shield", "three zombies and a skeleton, shield", "a baby zombie", "a wither skeleton", "a pillager", "a vindicator", "a witch", "a drowned with a trident", "a piglin brute", "a big slime", "a ravager", "a phantom", "an evoker", "a breeze", "three blazes", "a ghast, bow", "backing off under the health he said", "beside a fire", "a fight his mind calls", "his way home, a piglin on his heels", "a creeper, his shield off as he said", "a click with a zombie on him", "a creeper, shield", "on magma, standing", "over magma and off its far edge", "a mod's hot floor", "up a flooded shaft off its magma, his `go`", "a `go` over a field of magma", "a kill with no job on", "a creeper lit beside him, on magma", "Nether: a hoglin, lava beside them, in iron", "Nether: two blazes over a fortress bridge, in iron", "Nether: a fire three wide between him and a cow", "straight down nine under water", "a long swim with little air", "nothing to do in deep water", "three salmon by sword", "the long swim, too hungry to sprint", "three salmon from the bank", "his dig with a creeper beside the log", "the same, a hillside behind him and leaves about", "to back off, but down his own hole, a stray at its rim", "to back off, but down his own hole, a zombie at its rim", "a dead end behind him, a creeper lights before him", "to back off, a dead end behind him, a zombie", "a groan behind a wall behind him, an axe in his hand", "coal in a small cave, two skeletons, no shield", "coal, a skeleton up on a pillar, no shield", "onto a ledge, a piglin and two hoglins on it, shield", "backing off from a piglin, shield", "a piglin while he sets blocks, shield", "down a ledge at a piglin, shield", "a hoglin on him for 12 s, shield", "a way of 30 over rough ground between two bows, no shield", "backing off from a bow 10 off, open ground, no shield", "backing off from two bows, rough ground, no shield", "arrows on his shield for 12 s, he stays where he stands"};
    private static final double[] LIMIT = {7, 20, 14, 10, 25, 10, 20, 10, 11, 25, 3, 9, 5, 10, 6, 8, 25, 20, 30, 10, 12, 15, 12, 15, 15, 20, 30, 40, 45, 20, 30, 30, 25, 12, 3, 10, 12, 10, 1, 5, 9, 8, 9, 40, 14, 10, 10, 20, 60, 8, 6, 11, 21, 40, 17, 40, 20, 20, 11, 11, 12, 12, 5, 45, 21, 25, 9, 9, 7, 13, 12, 13, 13, 13}, COST = {0, 3, 4, 0, 8, 4, 8, 3, 4, 4, 18, 2, 0, 2, 0, 0, 10, 8, 8, 3, 4, 4, 5, 10, 6, 8, 6, 12, 6, 12, 8, 12, 4, 3, 1, 0, 8, 2, 4, 0, 0, 1, 1, 0, 0, 2, 5, 7, 7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 10, 4, 8, 4, 0, 14, 8, 8, 0, 0, 0, 0, 4, 4, 8, 0};

    private static void foe(ServerLevel level, ClaudeEntity c, Mob m, double x, double y, double z) { m.moveTo(x, y, z, -90, 0); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); MindStages.foes.add(m); com.claudemod.entity.life.Perception.noteSeenTest(c, m); }
    private static void give(ClaudeEntity c, Item... all) { for (Item i : all) c.getInventory().add(new ItemStack(i, i == Items.ARROW || i == Items.BREAD ? 16 : 1)); }
    private static <T extends Mob> T helmed(T m) { m.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET)); return m; } // (or the sun does his work)
    private static Mob skeleton(ServerLevel l) { var s = helmed(EntityType.SKELETON.create(l)); s.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); return s; }
    private static Mob bare(ServerLevel l) { Mob s = skeleton(l); s.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY); s.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, 9999)); return s; } // (as it is in a cave: four hits of a stone sword, not five)
    private static void fights(ClaudeEntity c, String what, EntityType<?> type, int n, Boolean bow) {
        fight = new Fight(c, what, m -> type == null ? m instanceof net.minecraft.world.entity.monster.Enemy : m.getType() == type, n, bow); drive(c, k -> end = fight.tick(c, k)); }
    private static void one(ClaudeEntity c, ServerLevel level, Mob m, double off, double up) { foe(level, c, m, c.getX() + off, c.getY() + up, c.getZ()); fights(c, m.getType().getDescription().getString().toLowerCase(), m.getType(), 1, null); }
    private static void drive(ClaudeEntity c, java.util.function.Consumer<Keys> move) { Body.of(c).take(new Move() { @Override public End tick(ClaudeEntity g, Keys k) { move.accept(k); return end; } @Override public String now() { return "a scene"; } }); }
    private static void log(ClaudeEntity c) { Keys k = Body.of(c).keys; if (k == null) return; Mob m = MindStages.foes.isEmpty() || !(MindStages.foes.get(0) instanceof Mob x) ? null : x; var reflex = Body.of(c).reflex;
        ClaudeMod.LOGGER.info("[Claude body] t{} at {} hp {} food {} air {} fire {} | foe {} hp {} swing {} | walk {} jump {} hit {} use {} slot {} | charge {} ground {} vy {} blocking {} | {} (BodyFightStages)", c.tickCount, f(c.position()), c.getHealth(), c.getFoodData().getFoodLevel(), c.getAirSupply(), c.getRemainingFireTicks(), m == null ? "-" : String.format("%.2f off, eye to box %.2f", m.position().distanceTo(c.position()), c.getEyePosition().distanceTo(Keys.aim(c, m))), m == null ? 0 : m.getHealth(), m == null ? "-" : m.swinging + "/" + m.swingTime, k.walk == null ? "0 0 0" : f(k.walk), k.jump, k.hit == null ? "-" : k.hit.getType().toShortString(), k.use, k.slot, String.format("%.2f", c.getAttackStrengthScale(0.5f)), c.onGround(), String.format("%.2f", c.getDeltaMovement().y), c.isBlocking(), (reflex.does == null ? "-" : reflex.does) + c.level().getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class, c.getBoundingBox().inflate(24)).stream().limit(2).map(q -> " <" + q.getType().toShortString() + " " + f(q.position()) + " v " + String.format("%.2f %.2f %.2f", q.getDeltaMovement().x, q.getDeltaMovement().y, q.getDeltaMovement().z) + (q.getOwner() == c ? " his" : "") + ">").collect(java.util.stream.Collectors.joining()));
    }
    private static String f(Vec3 v) { return String.format("%.1f %.1f %.1f", v.x, v.y, v.z); }
    private static final BlockPos.MutableBlockPos WALL = new BlockPos.MutableBlockPos();

    private static void setup(int s, ClaudeEntity c, BlockPos o, ServerLevel level) {
        double x = o.getX() + 0.5, y = o.getY(), z = o.getZ() + 0.5; c.moveTo(x, y, z, -90, 0); c.setDeltaMovement(Vec3.ZERO); if (s != 3160 && s != 3161 && s != 3162 && s != 3164) give(c, s == 3253 || s == 3254 ? Items.STONE_SWORD : Items.IRON_SWORD); if (java.util.Set.of(3152, 3154, 3158, 3166, 3167, 3168).contains(s) || s >= 3169 && s != 3236) c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        switch (s) {
            case 3150 -> { foe(level, c, helmed(EntityType.ZOMBIE.create(level)), x + 8, y, z); fights(c, "zombie", EntityType.ZOMBIE, 1, null); }
            case 3151 -> { for (int k = 0; k < 3; k++) foe(level, c, helmed(EntityType.ZOMBIE.create(level)), x + 7 * Math.cos(k * 2.1), y, z + 7 * Math.sin(k * 2.1)); fights(c, "zombie", EntityType.ZOMBIE, 3, null); }
            case 3152 -> { foe(level, c, skeleton(level), x + 14, y, z); fights(c, "skeleton", EntityType.SKELETON, 1, null); }
            case 3153, 3209 -> { foe(level, c, EntityType.CREEPER.create(level), x + 8, y, z); fights(c, "creeper", EntityType.CREEPER, 1, null); }
            case 3154 -> { foe(level, c, EntityType.BLAZE.create(level), x + 9, y, z); fights(c, "blaze", EntityType.BLAZE, 1, null); }
            case 3155 -> { foe(level, c, EntityType.SPIDER.create(level), x + 8, y, z); fights(c, "spider", EntityType.SPIDER, 1, null); }
            case 3156 -> { give(c, Items.BOW, Items.ARROW); for (int k = 0; k < 6; k++) level.setBlock(o.offset(14, k, 0), Blocks.STONE.defaultBlockState(), 2); Mob m = skeleton(level); m.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0); foe(level, c, m, x + 14, y + 6, z); person.teleportTo(level, x + 5, y + 1.4, z, 180f, 0f); fights(c, "skeleton", EntityType.SKELETON, 1, null); }
            case 3157 -> { foe(level, c, helmed(EntityType.ZOMBIE.create(level)), x + 6, y, z); fights(c, "zombie", EntityType.ZOMBIE, 1, null); }
            case 3158 -> { for (int k = -1; k <= 1; k += 2) { Mob m = skeleton(level); m.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0); m.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(48); foe(level, c, m, x + 18, y, z + k * 7); } drive(c, k -> { k.walk = new Vec3(1, 0, 0); k.sprint = true; }); }
            case 3159 -> { for (int k = -2; k <= 3; k++) for (int j = 0; j < 2; j++) level.setBlock(o.offset(k, j, 2), Blocks.TUFF.defaultBlockState(), 2); give(c, Items.STONE_PICKAXE); foe(level, c, helmed(EntityType.ZOMBIE.create(level)), x, y, z - 6); drive(c, k -> { WALL.set(0, 0, 0); for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, 2), o.offset(3, 1, 2))) if (!level.getBlockState(q).isAir()) { WALL.set(q); break; } if (WALL.getY() == 0) return; BlockPos at = WALL.immutable(); for (int i = 0; i < 9; i++) if (c.getInventory().getItem(i).is(Items.STONE_PICKAXE)) k.slot = i; k.look = Vec3.atCenterOf(at); k.exact = true; k.on = at; k.work = () -> c.mineTick(at); }); }
            case 3160 -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, -3, -2), o.offset(2, -1, 2))) level.setBlock(q, (Math.abs(q.getX() - o.getX()) == 2 || Math.abs(q.getZ() - o.getZ()) == 2 || q.getY() < o.getY() - 1 ? Blocks.STONE : Blocks.LAVA).defaultBlockState(), 2); c.moveTo(x, y - 1, z, 0, 0); drive(c, k -> {}); }
            case 3161 -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, 0, -3), o.offset(3, 9, 3))) level.setBlock(q, (Math.abs(q.getX() - o.getX()) == 3 || Math.abs(q.getZ() - o.getZ()) == 3 ? Blocks.GLASS : Blocks.WATER).defaultBlockState(), 2); level.setBlock(o.offset(0, 6, 0), Blocks.STONE.defaultBlockState(), 2); for (BlockPos q : BlockPos.betweenClosed(o.offset(1, 0, -2), o.offset(2, 3, 1))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); level.setBlock(o.offset(2, 1, 1), Blocks.OAK_SIGN.defaultBlockState(), 2); /* (air nearer than the top, round a corner: he has never seen it) */ c.setAirSupply(120); drive(c, k -> k.sneak = true); }
            case 3162 -> { give(c, Items.WATER_BUCKET); c.moveTo(x, y + 20, z, 0, 0); drive(c, k -> {}); }
            case 3163, 3236 -> { if (s == 3236) floor(level, o.below(), Blocks.MAGMA_BLOCK, -6, 0); var m = EntityType.CREEPER.create(level); foe(level, c, m, x + 2, y, z); drive(c, k -> {}); }
            case 3207 -> { var m = EntityType.CREEPER.create(level); foe(level, c, m, x + 2, y, z); ask(c, "stance", "\"shield\":\"off\",\"hit_back\":false"); drive(c, k -> {}); }
            case 3208 -> { foe(level, c, helmed(EntityType.ZOMBIE.create(level)), x + 2, y, z); drive(c, k -> k.work = () -> clicked = true); }
            case 3164 -> { give(c, Items.GOLDEN_APPLE, Items.BREAD); c.getFoodData().setFoodLevel(10); drive(c, k -> {}); }
            case 3165 -> { Mob m = EntityType.GHAST.create(level); m.setNoAi(true); foe(level, c, m, x + 16, y + 2, z); drive(c, k -> { k.look = m.position().add(0, 2, 0); }); var ball = new net.minecraft.world.entity.projectile.LargeFireball(level, m, new Vec3(-1, -0.05, 0), 1); ball.setPos(x + 12, y + 2, z); level.addFreshEntity(ball); }
            case 3166 -> { foe(level, c, EntityType.ENDERMAN.create(level), x + 8, y, z); fights(c, "enderman", EntityType.ENDERMAN, 1, null); }
            case 3167 -> { var m = EntityType.HOGLIN.create(level); m.setImmuneToZombification(true); c.moveTo(x - 9, y, z, -90, 0); /* (five from an edge) */ foe(level, c, m, x, y, z); m.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET, c); fights(c, "hoglin", EntityType.HOGLIN, 1, null); }
            case 3168 -> { for (int k = 0; k < 3; k++) foe(level, c, helmed(EntityType.ZOMBIE.create(level)), x + 7 * Math.cos(k * 2.1), y, z + 7 * Math.sin(k * 2.1)); foe(level, c, skeleton(level), x + 14, y, z + 3); fights(c, "monster", null, 4, null); }
            case 3169 -> { var m = helmed(EntityType.ZOMBIE.create(level)); m.setBaby(true); one(c, level, m, 9, 0); }
            case 3190 -> { var m = EntityType.WITHER_SKELETON.create(level); m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD)); one(c, level, m, 9, 0); }
            case 3191 -> { var m = EntityType.PILLAGER.create(level); m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW)); one(c, level, m, 12, 0); }
            case 3192 -> { var m = EntityType.VINDICATOR.create(level); m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE)); one(c, level, m, 9, 0); }
            case 3193 -> one(c, level, EntityType.WITCH.create(level), 9, 0);
            case 3194 -> { var m = helmed(EntityType.DROWNED.create(level)); m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT)); one(c, level, m, 10, 0); }
            case 3195 -> { var m = EntityType.PIGLIN_BRUTE.create(level); m.setImmuneToZombification(true); m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_AXE)); one(c, level, m, 9, 0); m.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET, c); }
            case 3196 -> { var m = EntityType.SLIME.create(level); m.setSize(4, true); one(c, level, m, 9, 0); }
            case 3197 -> one(c, level, EntityType.RAVAGER.create(level), 10, 0);
            case 3198 -> { var m = EntityType.PHANTOM.create(level); m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, 9999)); one(c, level, m, 9, 8); }
            case 3199 -> one(c, level, EntityType.EVOKER.create(level), 9, 0);
            case 3200 -> one(c, level, EntityType.BREEZE.create(level), 9, 0);
            case 3201 -> { for (int k = -1; k <= 1; k++) foe(level, c, EntityType.BLAZE.create(level), x + 9, y, z + k * 4); fights(c, "blaze", EntityType.BLAZE, 3, null); }
            case 3202 -> { give(c, Items.BOW, Items.ARROW); one(c, level, EntityType.GHAST.create(level), 20, 8); }
            case 3203 -> { foe(level, c, helmed(EntityType.ZOMBIE.create(level)), x + 3, y, z); ask(c, "stance", "\"back_off_below\":250"); drive(c, k -> {}); }
            case 3204 -> { level.setBlock(o.offset(1, -1, 0), Blocks.NETHERRACK.defaultBlockState(), 2); level.setBlock(o.offset(1, 0, 0), Blocks.FIRE.defaultBlockState(), 2); c.moveTo(x + 0.3, y, z, 0, 0); drive(c, k -> {}); }
            case 3205 -> { foe(level, c, helmed(EntityType.ZOMBIE.create(level)), x + 8, y, z); ask(c, "fight", "\"who\":\"zombies\",\"count\":1"); }
            case 3206 -> { var m = EntityType.PIGLIN.create(level); m.setImmuneToZombification(true); m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD)); foe(level, c, m, x + 10, y, z + 3); m.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ANGRY_AT, c.getUUID()); m.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET, c); ask(c, "go", "\"to\":\"" + MindStages.xyz(o.offset(38, 0, 0)) + "\""); }
            case 3230 -> { floor(level, o.below(), Blocks.MAGMA_BLOCK, -2, 2); drive(c, k -> {}); }
            case 3231 -> { floor(level, o, Blocks.MAGMA_BLOCK, 0, 7); c.moveTo(x, y + 1, z, -90, 0); drive(c, k -> { k.walk = new Vec3(1, 0, 0); k.sprint = true; }); }
            case 3232 -> { floor(level, o.below(), Blocks.MUD_BRICKS, 0, 7); drive(c, k -> { k.walk = new Vec3(1, 0, 0); k.sprint = true; }); }
            case 3234 -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(3, -1, -30), o.offset(12, -1, 30))) level.setBlock(q, Blocks.MAGMA_BLOCK.defaultBlockState(), 2); ask(c, "go", "\"to\":\"" + MindStages.xyz(o.offset(16, 0, 0)) + "\""); }
            case 3233 -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, 0, -3), o.offset(5, 12, 3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); level.setBlock(o, Blocks.MAGMA_BLOCK.defaultBlockState(), 2); for (int k = 1; k <= 12; k++) level.setBlock(o.above(k), Blocks.BUBBLE_COLUMN.defaultBlockState(), 2); c.moveTo(x, y + 1, z, -90, 0); ask(c, "go", "\"to\":\"" + MindStages.xyz(o.offset(4, 13, 0)) + "\""); }
            case 3235 -> { Mob m = helmed(EntityType.ZOMBIE.create(level)); m.setHealth(1); foe(level, c, m, x + 3, y, z); drive(c, k -> {}); }
            case 3237 -> { iron(c); for (int k = -12; k <= 30; k++) for (int j = -9; j <= 9; j++) { BlockPos q = o.offset(k, 0, j); level.setBlock(q.below(), (j >= 5 && j <= 7 ? Blocks.LAVA : Blocks.NETHERRACK).defaultBlockState(), 2); if (j >= 5 && j <= 7) level.setBlock(q.below(2), Blocks.NETHERRACK.defaultBlockState(), 2); else if ((k * 7 + j * 13) % 11 == 5 && k * k + j * j > 4) level.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2); }
                var m = EntityType.HOGLIN.create(level); foe(level, c, m, x + 9, y + 1, z); m.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET, c); ask(c, "fight", "\"who\":\"hoglin\",\"count\":1"); }
            case 3240 -> { pool(level, o); c.moveTo(x, y + 8.4, z, -90, 0); ask(c, "go", "\"to\":\"" + MindStages.xyz(o) + "\",\"within\":1"); }
            case 3241, 3244 -> { if (s == 3244) c.getFoodData().setFoodLevel(6); pool(level, o); for (BlockPos q : BlockPos.betweenClosed(o.offset(23, 0, -5), o.offset(26, 8, 5))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); c.moveTo(x, y + 4, z, -90, 0); c.setAirSupply(60); ask(c, "go", "\"to\":\"" + MindStages.xyz(o.offset(24, 9, 0)) + "\""); }
            case 3242 -> { pool(level, o); c.moveTo(x, y + 8.4, z, -90, 0); drive(c, k -> {}); }
            case 3243, 3245 -> { pool(level, o); if (s == 3245) for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, -4), o.offset(1, 8, 4))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); c.moveTo(x, y + (s == 3245 ? 9 : 8.4), z, -90, 0); for (int k = 0; k < 4; k++) foe(level, c, EntityType.SALMON.create(level), x + 8 + 4 * k, y + 2 + k, z - 3 + 2 * k); ask(c, "fight", "\"who\":\"salmon\",\"count\":3"); }
            case 3246, 3247 -> { give(c, Items.IRON_PICKAXE); c.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY); c.getFoodData().setFoodLevel(6); for (int k = 0; k < 5; k++) level.setBlock(o.offset(5, k, -4), Blocks.SPRUCE_LOG.defaultBlockState(), 2);
                if (s == 3247) for (BlockPos q : BlockPos.betweenClosed(o.offset(1, 0, 2), o.offset(9, 1, 8))) level.setBlock(q, Blocks.DIRT.defaultBlockState(), 2); // (17:58 on 12-22: 487 65 -313, a hillside behind him, two spruces with their leaves at his head's height)
                if (s == 3247) for (int[] at : new int[][] {{-2, -3}, {-5, 4}}) for (BlockPos q : BlockPos.betweenClosed(o.offset(at[0] - 2, 1, at[1] - 2), o.offset(at[0] + 2, 1, at[1] + 2))) if (Math.abs(q.getX() - o.getX() - at[0]) + Math.abs(q.getZ() - o.getZ() - at[1]) < 4) level.setBlock(q, Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true), 2);
                foe(level, c, EntityType.CREEPER.create(level), s == 3247 ? x + 0.6 + level.random.nextDouble() * 0.8 : x + 1, y, s == 3247 ? z - 2.1 - level.random.nextDouble() * 0.8 : z - 3); if (s == 3247) c.moveTo(x - level.random.nextDouble() * 0.9, y, z, -90, 0); ask(c, "dig", "\"at\":\"" + MindStages.xyz(o.offset(5, 1, -4)) + "\""); }
            case 3248, 3249 -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-5, 0, -5), o.offset(9, 1, 5))) if (q.getX() != o.getX() || q.getZ() != o.getZ()) level.setBlock(q, Blocks.DIRT.defaultBlockState(), 2); // (18:21 on 12-22: two deep, 8 health, 'back off under 9')
                c.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY); Mob m = helmed(s == 3248 ? EntityType.STRAY.create(level) : EntityType.ZOMBIE.create(level)); if (s == 3248) m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); foe(level, c, m, x + 2, y + 2, z); ask(c, "stance", "\"back_off_below\":250"); drive(c, k -> {}); }
            case 3250, 3251 -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, 0, -4), o.offset(0, 3, 4))) if (q.getZ() != o.getZ() || q.getY() > o.getY() + 1 || q.getX() < o.getX() - 6) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
                c.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY); c.moveTo(x - 3, y, z, -90, 0); foe(level, c, s == 3250 ? EntityType.CREEPER.create(level) : helmed(EntityType.ZOMBIE.create(level)), x - 0.6, y, z); if (s == 3251) ask(c, "stance", "\"back_off_below\":250"); drive(c, k -> {}); }
            case 3252 -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, 0, -1), o.offset(-2, 2, 1))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); level.setBlock(o.offset(-4, 0, 0), Blocks.AIR.defaultBlockState(), 2); level.setBlock(o.offset(-4, 1, 0), Blocks.AIR.defaultBlockState(), 2);
                give(c, Items.IRON_AXE); c.getInventory().selected = 1; foe(level, c, helmed(EntityType.ZOMBIE.create(level)), x - 4, y, z); drive(c, k -> {}); }
            case 3253 -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 0, -4), o.offset(14, 4, 8))) if (q.getX() == o.getX() - 4 || q.getX() == o.getX() + 14 || q.getZ() == o.getZ() - 4 || q.getZ() > o.getZ() + 3 || q.getY() > o.getY() + 3) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
                for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, 4), o.offset(-2, 1, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); // (a side passage; 18:41 to 18:44 on 12-22: 561 22 -341, eight arrows)
                for (BlockPos q : BlockPos.betweenClosed(o.offset(0, 0, -4), o.offset(3, 1, -4))) level.setBlock(q, Blocks.COAL_ORE.defaultBlockState(), 2);
                give(c, Items.STONE_PICKAXE); c.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY); c.moveTo(x, y, z - 2, -90, 0); foe(level, c, bare(level), x + 5, y, z - 1); foe(level, c, bare(level), x + 12, y, z + 1); ask(c, "collect", "\"what\":\"coal_ore\",\"count\":8"); }
            case 3260, 3261, 3262 -> { if (s != 3261) rough(level, o); c.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY); c.moveTo(x, y + (s == 3261 ? 0 : height(0, 0)), z, -90, 0); // (20:11 to 20:13 on 12-22, 438 68 -287: eight arrows in 65 s, two deaths)
                if (s == 3261) foe(level, c, bare(level), x + 10, y, z); else { foe(level, c, bare(level), x + 12, y + height(12, 8), z + 8); foe(level, c, bare(level), x + 17, y + height(17, -7), z - 7); }
                if (s == 3260) ask(c, "go", "\"to\":\"" + MindStages.xyz(o.offset(30, height(30, 0), 0)) + "\",\"within\":1"); else { ask(c, "stance", "\"back_off_below\":250"); drive(c, k -> { }); } }
            case 3263 -> { Mob m = skeleton(level); m.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0); foe(level, c, m, x + 10, y, z); drive(c, k -> { }); }
            case 3254 -> { for (int i = 0; i < 4; i++) { level.setBlock(o.offset(7, i, 0), Blocks.STONE.defaultBlockState(), 2); level.setBlock(o.offset(i, 0, -2), Blocks.COAL_ORE.defaultBlockState(), 2); level.setBlock(o.offset(i, 1, -2), Blocks.COAL_ORE.defaultBlockState(), 2); } // (it's out of his sword's reach up there, and stays there)
                give(c, Items.STONE_PICKAXE); c.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY); Mob up = bare(level); up.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0); foe(level, c, up, x + 7, y + 4, z); ask(c, "collect", "\"what\":\"coal_ore\",\"count\":8"); }
            case 3256, 3257, 3258, 3259 -> { Mob m = s == 3259 ? EntityType.HOGLIN.create(level) : EntityType.PIGLIN.create(level); if (m instanceof net.minecraft.world.entity.monster.hoglin.Hoglin h) h.setImmuneToZombification(true); else { ((net.minecraft.world.entity.monster.piglin.Piglin) m).setImmuneToZombification(true); m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD)); } // (18:12 to 18:15 on 12-22, each of its three hits)
                if (s == 3258) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, 0, -1), o.offset(1, 2, 1))) level.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2); c.moveTo(x, y + 3, z, -90, 0); }
                foe(level, c, m, x + 8, y, z); if (s == 3256) ask(c, "stance", "\"back_off_below\":250"); int[] n = {0};
                drive(c, k -> { if (s == 3257 && ++n[0] % 4 == 0) k.work = () -> {}; if (s == 3258 && m.getX() < x + 4 && c.getX() < x + 2.5) k.walk = new Vec3(1, 0, 0); }); }
            case 3255 -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(5, 0, -6), o.offset(18, 2, 6))) level.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2); // (18:15 on 12-22: -52 60 8, 8 of 20 health a hit, no armor)
                give(c, Items.IRON_PICKAXE); c.getInventory().add(new ItemStack(Items.NETHERRACK, 32)); var pig = EntityType.PIGLIN.create(level); pig.setImmuneToZombification(true); pig.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD)); foe(level, c, pig, x + 9, y + 3, z); for (int k = -1; k <= 1; k += 2) { var hog = EntityType.HOGLIN.create(level); hog.setImmuneToZombification(true); foe(level, c, hog, x + 11, y + 3, z + 3 * k); }
                for (var e : MindStages.foes) if (e instanceof Mob m) m.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET, c); ask(c, "go", "\"to\":\"" + MindStages.xyz(o.offset(8, 3, 0)) + "\",\"within\":0"); }
            case 3239 -> { floor(level, o.below(), Blocks.NETHERRACK, 2, 2); floor(level, o, Blocks.FIRE, 2, 2); Mob m = EntityType.COW.create(level); m.setNoAi(true); foe(level, c, m, x + 4.5, y, z); ask(c, "fight", "\"who\":\"cow\",\"count\":1"); }
            case 3238 -> { iron(c); for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -1, -30), o.offset(40, -1, 30))) level.setBlock(q, (Math.abs(q.getZ() - o.getZ()) <= 3 ? Blocks.NETHER_BRICKS : Blocks.AIR).defaultBlockState(), 2); for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -3, -16), o.offset(16, -2, 16))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); for (int k = -1; k <= 1; k += 2) foe(level, c, EntityType.BLAZE.create(level), x + 9, y + 2, z + k * 2); ask(c, "fight", "\"who\":\"blazes\",\"count\":2"); }
            default -> check(false, "no scene " + s);
        }
    }
    private static int height(int x, int z) { return Math.max(0, (int) Math.round(1 + Math.sin(x * 0.55) + Math.cos(z * 0.6 + x * 0.2))); }
    /** Grass up and down by a block or two, a tree here and there. */
    private static void rough(ServerLevel level, BlockPos o) { for (int x = -13; x <= 39; x++) for (int z = -20; z <= 20; z++) { int h = height(x, z); boolean tree = x % 7 == 3 && z % 6 == 2; for (int i = 0; i < h + (tree ? 5 : 0); i++) level.setBlock(o.offset(x, i, z), (i < h ? Blocks.DIRT : Blocks.OAK_LOG).defaultBlockState(), 2); } }
    private static void floor(ServerLevel level, BlockPos o, Block b, int from, int to) { for (BlockPos q : BlockPos.betweenClosed(o.offset(from, 0, -1), o.offset(to, 0, 1))) level.setBlock(q, b.defaultBlockState(), 2); }
    /** Water nine deep, 27 by 9, glass round it; its top is at his feet's height plus 9. */
    private static void pool(ServerLevel level, BlockPos o) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, 0, -5), o.offset(27, 8, 5))) level.setBlock(q, (q.getX() == o.getX() - 3 || q.getX() == o.getX() + 27 || Math.abs(q.getZ() - o.getZ()) == 5 ? Blocks.GLASS : Blocks.WATER).defaultBlockState(), 2); }
    private static void iron(ClaudeEntity c) { c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); } // (what the dragon run had on; 7 health lost at most: he goes in with 8)
    /** One call of his mind's, by the way every call goes. */
    private static void ask(ClaudeEntity c, String tool, String in) { boolean[] sent = {false}; MindStages.lead(said -> { if (sent[0] || !said.contains("says")) return ""; sent[0] = true; return MindStages.call("a1", tool, in); }); com.claudemod.llm.ChatListener.respond(person, "now", false); }

    /** True: the scene is over. */
    private static boolean each(int s, int n, ClaudeEntity c, BlockPos o, ServerLevel level) {
        switch (s) {
            case 3153, 3163, 3209, 3236: if (!broke) for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(12, -1, 8))) if (level.getBlockState(q).isAir()) broke = s != 3163 && s != 3236; Mob m = (Mob) MindStages.foes.get(0); return s != 3163 && s != 3236 ? end != null : !m.isAlive() && n > 10;
            case 3156: if (n == 100) person.teleportTo(level, o.getX() + 5.5, o.getY(), o.getZ() + 8.5, 180f, 0f); else if (n < 100) person.teleportTo(level, o.getX() + 5.5, o.getY() + 1.4, o.getZ() + 0.5, 180f, 0f); return end != null;
            case 3157: if (end == null && MindStages.foes.get(0).isAlive()) { Vec3 at = MindStages.foes.get(0).position(); person.teleportTo(level, at.x, at.y, at.z + 0.9, 180f, 0f); } return end != null;
            case 3158: return c.getX() >= o.getX() + 36;
            case 3159: for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, 2), o.offset(3, 1, 2))) if (!level.getBlockState(q).isAir()) return false; return !MindStages.foes.get(0).isAlive();
            case 3160: return !c.isInLava() && c.onGround();
            case 3161: return c.getAirSupply() >= 290 && n > 20 && c.getY() > o.getY() + 6;
            case 3162: return n > 20 && c.onGround() && c.getInventory().contains(new ItemStack(Items.WATER_BUCKET));
            case 3207: return n > 80 && MindStages.foes.get(0).isAlive();
            case 3208: return clicked;
            case 3164: return c.getFoodData().getFoodLevel() >= 15 && c.getInventory().contains(new ItemStack(Items.GOLDEN_APPLE));
            case 3165: return !MindStages.foes.get(0).isAlive();
            case 3203: return MindStages.foes.get(0).distanceTo(c) > 15;
            case 3204: return n > 40 && !c.isOnFire() && Math.abs(c.getX() - o.getX() - 0.5) < 0.21;
            case 3230: return n >= 160;
            case 3248, 3249, 3250, 3251: return !MindStages.foes.get(0).isAlive();
            case 3261, 3262: return n >= 240;
            case 3263: if (c.position().distanceTo(o.getBottomCenter()) > 0.3) end = End.cant("pushed to " + f(c.position())); return end != null || n >= 240;
            case 3256, 3257: return n >= 160;
            case 3258: return n >= 120;
            case 3259: return n >= 240;
            case 3253, 3254, 3255, 3260: if (n > 20 && !c.jobs.isEmpty() && c.jobs.peekLast().ended >= 0) end = c.jobs.peekLast().result.startsWith("done") && (s != 3253 || MindStages.foes.stream().noneMatch(f -> f.isAlive())) ? End.done(c.jobs.peekLast().result) : End.cant(c.jobs.peekLast().result); return end != null;
            case 3252: if (n % 20 == 10) level.playSound(null, MindStages.foes.get(0), net.minecraft.sounds.SoundEvents.ZOMBIE_AMBIENT, net.minecraft.sounds.SoundSource.HOSTILE, 1, 1); if (!c.getMainHandItem().is(Items.IRON_AXE) || Math.abs(net.minecraft.util.Mth.wrapDegrees(c.getYRot() + 90)) > 1) end = End.cant("in his hand " + c.getMainHandItem() + ", he faces " + Math.round(c.getYRot())); return end != null || n >= 80; // (what his move doesn't touch stays as it is)
            case 3242: if (c.getAirSupply() < 200) end = End.cant("short of air after " + n / 20 + " s"); return end != null || n >= 400;
            case 3231: return c.getX() >= o.getX() + 10;
            case 3232: if (c.onGround() && !c.isShiftKeyDown() && level.getBlockState(c.getOnPosLegacy()).is(Blocks.MUD_BRICKS)) c.hurt(level.damageSources().hotFloor(), 1); return c.getX() >= o.getX() + 9; // (as MagmaBlock.stepOn, on a block the game knows nothing about)
            case 3235: if (!MindStages.foes.get(0).isAlive() && !clicked) { clicked = true; MindStages.lead(said -> { if (said.contains("You killed the zombie")) end = End.done("told"); return ""; }); com.claudemod.llm.ChatListener.respond(person, "now", false); } return end != null;
            case 3205, 3206, 3233, 3234, 3237, 3238, 3239, 3240, 3241, 3243, 3244, 3245, 3246, 3247: if (n > 20 && !c.jobs.isEmpty() && c.jobs.peekLast().ended >= 0) end = c.jobs.peekLast().result.startsWith("done") ? End.done(c.jobs.peekLast().result) : End.cant(c.jobs.peekLast().result); return end != null;
            default: return end != null;
        }
    }
}
