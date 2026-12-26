package com.claudemod.client;

import com.claudemod.ClaudeMod;
import com.claudemod.body.Body;
import com.claudemod.body.Keys;
import com.claudemod.entity.ClaudeEntity;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Dev run only (-Dclaude.twin=true, claude-mod-copies/tools-d2d/twin): the game's own LocalPlayer and him, each on their own copy of the same course, with the same keys in the same tick, tick by tick into twin.csv.
 * The recorder (PlayerTrace) sees a player from the server, a tick or more behind their keys: here each line has the number of the key's tick.
 */
@EventBusSubscriber(modid = ClaudeMod.MODID, value = Dist.CLIENT)
public final class Twin {
    private Twin() {}
    private static final boolean ON = Boolean.getBoolean("claude.twin");
    private static final int REST = 60 /* (water runs seven blocks in 35 ticks) */, APART = 48;

    /** One of the two on his copy of the course; o: where he stands at the start, his way goes east. */
    private record Lane(ServerLevel l, BlockPos o, ServerPlayer p) {
        void fill(int x, int y, int z, int x2, int y2, int z2, BlockState s) { for (BlockPos q : BlockPos.betweenClosed(o.offset(x, y, z), o.offset(x2, y2, z2))) if (l.getBlockState(q) != s) l.setBlock(q, s, 2 | 16); }
        void fill(int x, int y, int z, int x2, int y2, int z2, Block b) { fill(x, y, z, x2, y2, z2, b.defaultBlockState()); }
        void hand(Item i) { p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(i)); }
        void wear(EquipmentSlot s, Item i) { p.setItemSlot(s, new ItemStack(i)); }
        void wear(EquipmentSlot s, Item i, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> with, int n) { ItemStack it = new ItemStack(i); it.enchant(l.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(with), n); p.setItemSlot(s, it); }
        /** By so much of itself more. */ void of(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double much) { p.getAttribute(a).addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(BY, much, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE)); }
        <T extends Mob> T mount(EntityType<T> of) { T m = of.create(l); m.moveTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90, 0); m.setYBodyRot(-90); m.setYHeadRot(-90); l.addFreshEntity(m); p.startRiding(m, true); return m; }
        void stand(double x, double y) { p.teleportTo(l, o.getX() + 0.5 + x, o.getY() + y, o.getZ() + 0.5, -90, 0); }
        void has(net.minecraft.core.Holder<MobEffect> e, int n) { p.addEffect(new MobEffectInstance(e, 2000, n)); }
        Mob mob(EntityType<? extends Mob> of, double x, double z) { Mob m = of.create(l); m.setNoAi(true); m.moveTo(o.getX() + 0.5 + x, o.getY(), o.getZ() + 0.5 + z, 90, 0); l.addFreshEntity(m); return m; }
        void boat() { Boat b = new Boat(l, o.getX() + 0.5, o.getY(), o.getZ() + 0.5); b.setYRot(-90); l.addFreshEntity(b); p.startRiding(b, true); }
        /** From the east, as a mob's blow comes. */
        void hit(float much) { Mob m = mob(EntityType.HUSK, p.getX() - o.getX() + 0.7, 0); p.hurt(l.damageSources().mobAttack(m), much); m.discard(); }
        void push(double x, double y, double z) { p.push(x, y, z); p.hurtMarked = true; felt[p == one.p ? 0 : 1]++; }
    }
    /** keys: "WR*30", so many ticks of those held, W A S D, J(ump), C(rouch), R(un), U(se), H(it), T(alks), - none; "@yaw/pitch": where the eyes are from there on. at: before which tick the server does that to him, -1: never. */
    private record Leg(String is, String keys, Consumer<Lane> set, int at, Consumer<Lane> does) { Leg(String is, String keys, Consumer<Lane> set) { this(is, keys, set, -1, x -> {}); } }
    private record Step(String keys, float yaw, float pitch) { boolean has(char c) { return keys.indexOf(c) >= 0; } }
    private static List<Step> steps(String s) { List<Step> all = new ArrayList<>(); float yaw = -90, pitch = 0; for (String w : (s + " -*5").split(" ")) { if (w.startsWith("@")) { String[] x = w.substring(1).split("/"); yaw = Float.parseFloat(x[0]); pitch = Float.parseFloat(x[1]); continue; } String[] x = w.split("\\*"); for (int i = 0; i < Integer.parseInt(x[1]); i++) all.add(new Step(x[0], yaw, pitch)); } return all; }

    /** Creatures on their way, and for how many ticks yet. */ private static final java.util.Map<Mob, Integer> GOING = new java.util.HashMap<>();
    /** Its own game hears a tick later that it's stunned: not in the round that puts it there, or the word is lost. */ private static final List<Mob> ROARS = new ArrayList<>();
    private static final net.minecraft.resources.ResourceLocation BY = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ClaudeMod.MODID, "twin"); private static final List<Leg> LEGS = new ArrayList<>();
    private static void leg(String is, String keys, Consumer<Lane> set) { LEGS.add(new Leg(is, keys, set)); }
    private static void leg(String is, String keys, int at, Consumer<Lane> does) { LEGS.add(new Leg(is, keys, l -> {}, at, does)); }
    static {
        leg("walk", "W*40 -*10", l -> {}); leg("sprint", "WR*40 -*10", l -> {}); leg("sprint key let go, W held", "WR*20 W*20 -*10", l -> {}); leg("sprint, W let go a tick", "WR*20 -*1 W*20 -*10", l -> {});
        leg("sprint-jump", "WR*10 WRJ*40 -*15", l -> {}); leg("walk-jump", "WJ*40 -*10", l -> {}); leg("jump on the spot", "J*30 -*15", l -> {});
        leg("sideways and back", "WD*15 S*15 A*15 SD*10 -*10", l -> {}); leg("a run with turns", "WR*10 @-60/0 WR*10 @-120/20 WRJ*20 @-90/0 WRA*15 -*10", l -> {});
        leg("crouched over an edge", "WC*70 -*5", l -> l.fill(4, -3, -4, 44, -1, 4, Blocks.AIR)); leg("crouched at a run", "WR*15 WRC*15 WR*15 -*10", l -> {}); leg("crouch, then the sprint key", "WC*10 WCR*20 WR*10", l -> {});
        leg("slabs and stairs", "W*60 -*5", l -> { l.fill(4, 0, -4, 6, 0, 4, Blocks.OAK_SLAB); l.fill(7, 0, -4, 7, 0, 4, Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST)); l.fill(8, 0, -4, 20, 0, 4, Blocks.STONE); l.fill(10, 1, -4, 11, 1, 4, Blocks.OAK_SLAB); });
        leg("slabs and stairs at a sprint", "WR*50 -*5", l -> { l.fill(4, 0, -4, 6, 0, 4, Blocks.OAK_SLAB); l.fill(7, 0, -4, 7, 0, 4, Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST)); l.fill(8, 0, -4, 20, 0, 4, Blocks.STONE); });
        leg("against a wall", "WR*30 WRJ*20 -*5", l -> l.fill(8, 0, -4, 8, 3, 4, Blocks.STONE)); leg("up a block at a sprint", "WR*14 WRJ*20 -*10", l -> l.fill(6, 0, -4, 20, 0, 4, Blocks.STONE));
        leg("along a wall, 5 degrees into it", "@-95/0 WR*40 -*5", l -> l.fill(0, 0, -1, 40, 2, -1, Blocks.STONE)); leg("along a wall, 20 degrees into it", "@-110/0 WR*40 -*5", l -> l.fill(0, 0, -1, 40, 2, -1, Blocks.STONE));
        leg("under a low roof, jumping", "WR*8 WRJ*50 -*10", l -> l.fill(3, 2, -4, 44, 2, 4, Blocks.STONE));
        for (Block b : new Block[] {Blocks.LADDER, Blocks.VINE}) leg("up a " + b.getDescriptionId().replaceAll(".*\\.", "") + " and down", "W*55 -*8 C*10 -*30", l -> { l.fill(5, 0, 0, 5, 9, 0, Blocks.STONE); l.fill(4, 0, 0, 4, 9, 0, b == Blocks.VINE ? b.defaultBlockState().setValue(VineBlock.EAST, true) : b.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST)); });
        Consumer<Lane> pool = l -> { l.fill(4, -5, -4, 24, -5, 4, Blocks.STONE); l.fill(5, -4, -3, 23, -1, 3, Blocks.WATER); };
        leg("into water, afloat, out again", "W*20 WJ*120 -*10", pool); leg("sinking and treading", "W*18 -*25 J*25 C*20 J*20", pool); leg("swimming down and up", "@-90/40 WR*45 @-90/-40 WR*30 @-90/0 WR*30 -*15", pool); leg("a fall into water", "W*22 -*45", l -> { pool.accept(l); l.fill(0, 0, 0, 3, 9, 0, Blocks.STONE); l.stand(2, 10); });
        leg("against a current", "W*70 -*25", l -> { l.fill(-4, 0, -2, 44, 1, -1, Blocks.STONE); l.fill(-4, 0, 1, 44, 1, 2, Blocks.STONE); l.l.setBlock(l.o.offset(8, 0, 0), Blocks.WATER.defaultBlockState(), 3); });
        leg("ice", "WR*25 -*15 S*15 -*20", l -> l.fill(-4, -1, -4, 44, -1, 4, Blocks.PACKED_ICE)); leg("blue ice, jumping under a roof", "WR*8 WRJ*30 -*15", l -> { l.fill(-4, -1, -4, 44, -1, 4, Blocks.BLUE_ICE); l.fill(3, 2, -4, 44, 2, 4, Blocks.STONE); });
        leg("soul sand", "WR*30 WRJ*20 -*10", l -> l.fill(3, -1, -4, 44, -1, 4, Blocks.SOUL_SAND)); leg("honey", "WR*30 WRJ*20 -*10", l -> l.fill(3, -1, -4, 44, -1, 4, Blocks.HONEY_BLOCK)); leg("down a honey wall", "WR*30 -*10", l -> { l.fill(0, 0, 0, 3, 9, 0, Blocks.STONE); l.fill(5, 0, -4, 5, 9, 4, Blocks.HONEY_BLOCK); l.stand(2, 10); });
        leg("slime, a fall on it", "W*18 -*70", l -> { l.fill(4, -1, -4, 44, -1, 4, Blocks.SLIME_BLOCK); l.fill(0, 0, 0, 3, 5, 0, Blocks.STONE); l.stand(1, 6); }); leg("slime at a run", "WR*30 -*10", l -> l.fill(3, -1, -4, 44, -1, 4, Blocks.SLIME_BLOCK));
        leg("cobweb", "WR*60 -*5", l -> l.fill(4, 0, -4, 5, 1, 4, Blocks.COBWEB)); leg("berries", "WR*30 -*5", l -> l.fill(4, 0, -4, 6, 0, 4, Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3))); leg("powder snow", "W*40 WJ*30", l -> { l.fill(4, -5, -4, 9, -5, 4, Blocks.STONE); l.fill(5, -4, -3, 8, -1, 3, Blocks.POWDER_SNOW); });
        leg("into lava and out", "W*20 WJ*60 -*5", l -> { l.has(MobEffects.FIRE_RESISTANCE, 0); l.fill(4, -3, -4, 9, -3, 4, Blocks.STONE); l.fill(5, -2, -3, 8, -1, 3, Blocks.LAVA); });
        for (int high : new int[] {4, 10, 22}) leg("a fall of " + high, "W*12 -*45", l -> { l.fill(0, 0, 0, 2, high - 1, 0, Blocks.STONE); l.stand(1, high); });
        leg("speed and jump boost", "WR*20 WRJ*30 -*10", l -> { l.has(MobEffects.MOVEMENT_SPEED, 1); l.has(MobEffects.JUMP, 1); }); leg("slowness, slow falling", "WR*8 WRJ*50 -*10", l -> { l.has(MobEffects.MOVEMENT_SLOWDOWN, 1); l.has(MobEffects.SLOW_FALLING, 0); }); leg("levitation", "WR*40", l -> l.has(MobEffects.LEVITATION, 1));
        leg("eating at a walk", "W*5 WU*40 W*10 -*5", l -> { l.p.getFoodData().setFoodLevel(10); l.hand(Items.BREAD); }); leg("eating at a run, jumping", "WR*10 WRU*10 WRJU*25 WR*10", l -> { l.p.getFoodData().setFoodLevel(10); l.hand(Items.BREAD); });
        leg("the shield up at a run", "WR*12 WRU*20 WR*12 -*5", l -> l.wear(EquipmentSlot.OFFHAND, Items.SHIELD)); leg("a bow drawn at a run", "WR*12 WRU*25 WR*12 -*5", l -> { l.hand(Items.BOW); l.p.getInventory().add(new ItemStack(Items.ARROW, 9)); });
        leg("a glide", "W*14 -*4 J*1 -*20 @-90/-25 -*20 @-60/10 -*20", l -> { l.wear(EquipmentSlot.CHEST, Items.ELYTRA); l.fill(0, 0, 0, 1, 21, 0, Blocks.STONE); l.stand(0, 22); });
        leg("in a boat", "W*35 WD*20 S*10 -*20", l -> { l.fill(-4, -2, -4, 44, -2, 4, Blocks.STONE); l.fill(-3, -1, -3, 43, -1, 3, Blocks.WATER); Boat b = new Boat(l.l, l.o.getX() + 0.5, l.o.getY(), l.o.getZ() + 0.5); b.setYRot(-90); l.l.addFreshEntity(b); l.p.startRiding(b, true); });
        leg("a blow at a run, a cow", "WR*11 @-90/20 WR*1 WRH*1 WR*20 -*5", l -> { l.hand(Items.IRON_SWORD); l.mob(EntityType.COW, 6, 0.3); }); leg("Knockback on his sword, at a walk", "W*14 @-90/20 W*1 WH*1 W*20 -*5", l -> { l.wear(EquipmentSlot.MAINHAND, Items.IRON_SWORD, Enchantments.KNOCKBACK, 2); l.mob(EntityType.COW, 6, 0.3); });
        // what's done to him: once standing, once at a run
        leg("hit, standing", "-*40", 10, l -> l.hit(3)); leg("hit, at a run", "WR*50 -*10", 25, l -> l.hit(3)); leg("hit in a leap", "WR*10 WRJ*40 -*10", 27, l -> l.hit(3)); leg("hit in the air on the spot", "-*4 J*1 -*30", 9, l -> l.hit(3));
        LEGS.add(new Leg("hit behind his shield", "U*40", l -> l.wear(EquipmentSlot.OFFHAND, Items.SHIELD), 20, l -> l.hit(3))); leg("hit twice, the second harder", "-*45", 10, l -> { l.hit(3); l.hit(6); });
        leg("pushed, standing", "-*40", 10, l -> l.push(-0.8, 0.3, 0.4)); leg("pushed at a run", "WR*50 -*10", 25, l -> l.push(-0.8, 0.3, 0.4)); leg("pushed hard", "-*70", 10, l -> l.push(3, 1.2, 0)); leg("a dragon's wing", "-*60", 10, l -> l.push(4 * 0.9, 0.2, 4 * 0.4));
        leg("a blast beside him", "-*50", 10, l -> l.l.explode(null, l.p.getX() - 2.5, l.p.getY() + 0.2, l.p.getZ(), 2, Level.ExplosionInteraction.NONE)); leg("a blast at a run", "WR*50 -*10", 25, l -> l.l.explode(null, l.p.getX() - 2.5, l.p.getY() + 0.2, l.p.getZ(), 2, Level.ExplosionInteraction.NONE));
        leg("a wind charge under him", "-*70", 10, l -> { var w = new net.minecraft.world.entity.projectile.windcharge.WindCharge(l.l, l.p.getX(), l.p.getY() + 1.5, l.p.getZ(), Vec3.ZERO); w.setDeltaMovement(0, -1, 0); l.l.addFreshEntity(w); });
        LEGS.add(new Leg("slime on a piston throws him", "-*50", l -> { l.l.setBlock(l.o.offset(-2, 0, 0), Blocks.PISTON.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.EAST), 2); l.l.setBlock(l.o.offset(-1, 0, 0), Blocks.SLIME_BLOCK.defaultBlockState(), 2); }, 10, l -> l.l.setBlock(l.o.offset(-3, 0, 0), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3)));
        LEGS.add(new Leg("a piston at his side", "-*40", l -> l.l.setBlock(l.o.offset(-1, 0, 0), Blocks.PISTON.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.EAST), 2), 10, l -> l.l.setBlock(l.o.offset(-2, 0, 0), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3)));
        leg("burning at a run", "WR*75 -*10", 10, l -> l.p.igniteForSeconds(3)); LEGS.add(new Leg("hit in water", "W*20 WJ*70", pool, 40, l -> l.hit(3))); LEGS.add(new Leg("hit on a ladder", "W*60", l -> { l.fill(5, 0, 0, 5, 9, 0, Blocks.STONE); l.fill(4, 0, 0, 4, 9, 0, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST)); }, 35, l -> l.hit(3)));
        leg("in lava, with no potion", "W*20 WJ*22", l -> { l.fill(4, -3, -4, 9, -3, 4, Blocks.STONE); l.fill(5, -2, -3, 8, -1, 3, Blocks.LAVA); }); LEGS.add(new Leg("hit on ice", "WR*30 -*25", l -> l.fill(-4, -1, -4, 44, -1, 4, Blocks.PACKED_ICE), 20, l -> l.hit(3))); LEGS.add(new Leg("hit in a glide", "W*14 -*4 J*1 -*45", l -> { l.wear(EquipmentSlot.CHEST, Items.ELYTRA); l.fill(0, 0, 0, 1, 21, 0, Blocks.STONE); l.stand(0, 22); }, 40, l -> l.hit(3)));
        leg("a wagon runs into him", "-*50", 10, l -> { var w = new net.minecraft.world.entity.vehicle.Minecart(l.l, l.p.getX() - 1.6, l.p.getY(), l.p.getZ() + 0.2); w.setDeltaMovement(0.5, 0, 0); l.l.addFreshEntity(w); }); leg("a rocket on wings", "W*14 -*4 J*1 -*5 U*1 -*15", l -> { l.wear(EquipmentSlot.CHEST, Items.ELYTRA); l.hand(Items.FIREWORK_ROCKET); l.fill(0, 0, 0, 1, 21, 0, Blocks.STONE); l.stand(0, 22); }); leg("a trident's pull out of water", "W*20 @-90/-30 U*14 -*40", l -> { pool.accept(l); l.hand(Items.TRIDENT); l.p.getMainHandItem().enchant(l.l.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.RIPTIDE), 2); });
        leg("a mace's smash", "@-90/60 W*12 WH*1 W*20", l -> { l.fill(0, 0, 0, 0, 3, 0, Blocks.STONE); l.stand(0, 4); l.hand(Items.MACE); l.mob(EntityType.COW, 3.2, 0); }); LEGS.add(new Leg("hit as he lands", "J*1 -*40", l -> {}, 11, l -> l.hit(3))); LEGS.add(new Leg("hit a tick after", "J*1 -*40", l -> {}, 12, l -> l.hit(3))); LEGS.add(new Leg("hit against a wall", "WR*40", l -> l.fill(5, 0, -3, 5, 3, 3, Blocks.STONE), 25, l -> l.hit(3))); leg("a boat beside him", "-*40", 10, l -> l.l.addFreshEntity(new Boat(l.l, l.p.getX() + 0.7, l.p.getY(), l.p.getZ() + 0.3))); leg("on past two cows", "W*60", 5, l -> { l.mob(EntityType.COW, 4, 0.5); l.mob(EntityType.COW, 7, -0.4); });
        // a mod's: speed set by the server alone, or added on both sides, and marked for the packet
        for (var b : List.of(com.claudemod.test.OtherMod.PAD, com.claudemod.test.OtherMod.LIFT)) { String is = b == com.claudemod.test.OtherMod.PAD ? "a mod's pad" : "a mod's lift"; leg(is + ", standing", "-*60", 10, l -> l.l.setBlock(l.o.below(), b.get().defaultBlockState(), 3)); leg(is + ", at a run", "WR*50 -*15", l -> l.l.setBlock(l.o.offset(6, -1, 0), b.get().defaultBlockState(), 3)); }
        leg("a mod's fan, standing", "-*50", 10, l -> l.l.setBlock(l.o.below(), com.claudemod.test.OtherMod.FAN.get().defaultBlockState(), 3)); leg("a mod's fan, at a run", "WR*40 -*20", l -> l.l.setBlock(l.o.offset(6, -1, 0), com.claudemod.test.OtherMod.FAN.get().defaultBlockState(), 3));
        // what a player's own game does to him in the round of a creature or the land, and what only the server does there
        for (boolean both : new boolean[] {true, false}) leg("a mod's creature pulls him" + (both ? "" : " on the server alone"), "-*50", 10, l -> puller(l, both, 4, 1)); leg("a mod's creature pulls him, at a run", "WR*45 -*15", 20, l -> puller(l, true, 3, 2));
        leg("a mod's wind over the land, at a run", "WR*40 -*20", l -> l.fill(6, -1, -2, 9, -1, 2, com.claudemod.test.OtherMod.WINDY.get()));
        LEGS.add(new Leg("a ravager's roar, his shield up", "U*90", l -> l.wear(EquipmentSlot.OFFHAND, Items.SHIELD), 10, l -> { Mob m = l.mob(EntityType.RAVAGER, 3, 0); try { var f = net.minecraft.world.entity.monster.Ravager.class.getDeclaredField("stunnedTick"); f.setAccessible(true); f.setInt(m, 40); } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); } ROARS.add(m); }));
        // where the server's step of him is the one that counts
        Consumer<Lane> wings = l -> { l.wear(EquipmentSlot.CHEST, Items.ELYTRA); l.fill(0, 0, 0, 1, 8, 0, Blocks.STONE); l.stand(0, 9); }; leg("a glide onto the ground", "W*14 -*4 J*1 -*60", wings);
        leg("a glide into a wall", "W*14 -*4 J*1 -*60", l -> { l.wear(EquipmentSlot.CHEST, Items.ELYTRA); l.fill(0, 0, 0, 1, 21, 0, Blocks.STONE); l.fill(14, 0, -4, 14, 24, 4, Blocks.STONE); l.stand(0, 22); });
        LEGS.add(new Leg("hit in a bubble column", "W*20 -*45", l -> { l.fill(4, -5, -4, 24, -5, 4, Blocks.SOUL_SAND); l.fill(5, -4, -3, 23, -1, 3, Blocks.WATER); for (int x = 5; x < 24; x++) for (int z = -3; z < 4; z++) BubbleColumnBlock.updateColumn(l.l, l.o.offset(x, -4, z), Blocks.SOUL_SAND.defaultBlockState()); }, 35, l -> l.hit(3)));
        LEGS.add(new Leg("hit in a current", "W*50 -*20", l -> { l.fill(-4, 0, -2, 44, 1, -1, Blocks.STONE); l.fill(-4, 0, 1, 44, 1, 2, Blocks.STONE); l.l.setBlock(l.o.offset(8, 0, 0), Blocks.WATER.defaultBlockState(), 3); }, 25, l -> l.hit(3))); LEGS.add(new Leg("hit on soul sand, at a run", "WR*40 -*10", l -> l.fill(3, -1, -4, 44, -1, 4, Blocks.SOUL_SAND), 25, l -> l.hit(3)));
        LEGS.add(new Leg("out of a boat", "W*25 C*3 -*25", l -> { l.fill(-4, -2, -4, 44, -2, 4, Blocks.STONE); l.fill(-3, -1, -3, 43, -1, 3, Blocks.WATER); Boat b = new Boat(l.l, l.o.getX() + 0.5, l.o.getY(), l.o.getZ() + 0.5); b.setYRot(-90); l.l.addFreshEntity(b); l.p.startRiding(b, true); }, -1, l -> {}));
        // what else of the game's own moves a player: its blocks, enchantments, effects and attributes, what they ride, what throws them
        leg("a fall on a bed", "W*18 -*60", l -> { l.fill(4, -1, -4, 44, -1, 4, Blocks.RED_BED); l.fill(0, 0, 0, 3, 5, 0, Blocks.STONE); l.stand(1, 6); });
        for (Block b : new Block[] {Blocks.HAY_BLOCK, Blocks.POINTED_DRIPSTONE}) leg("a fall on " + (b == Blocks.HAY_BLOCK ? "hay" : "dripstone"), "W*22 -*40", l -> { l.fill(4, b == Blocks.HAY_BLOCK ? -1 : 0, -4, 20, b == Blocks.HAY_BLOCK ? -1 : 0, 4, b); l.fill(0, 0, 0, 3, 7, 0, Blocks.STONE); l.stand(2, 8); });
        leg("up a scaffold and down through it", "W*20 WJ*45 -*5 C*40 -*10", l -> l.fill(4, 0, 0, 4, 6, 0, Blocks.SCAFFOLDING.defaultBlockState().setValue(ScaffoldingBlock.DISTANCE, 0)));
        leg("powder snow in leather boots", "W*40 WJ*20 C*30 J*20", l -> { l.wear(EquipmentSlot.FEET, Items.LEATHER_BOOTS); l.fill(4, -5, -4, 14, -5, 4, Blocks.STONE); l.fill(5, -4, -3, 13, -1, 3, Blocks.POWDER_SNOW); });
        leg("a dripleaf gives way", "W*24 -*60", l -> { l.fill(4, -4, -4, 8, -1, 4, Blocks.AIR); l.fill(4, -1, 0, 7, -1, 0, Blocks.BIG_DRIPLEAF); });
        leg("over magma", "W*30 WC*20 W*10 -*10", l -> l.fill(3, -1, -4, 44, -1, 4, Blocks.MAGMA_BLOCK)); leg("against a cactus", "W*50 -*5", l -> { l.fill(5, -1, 0, 5, -1, 0, Blocks.SAND); l.fill(5, 0, 0, 5, 1, 0, Blocks.CACTUS); });
        leg("snow, a carpet, a wall", "WR*20 WRJ*30 -*10", l -> { l.fill(3, 0, -4, 5, 0, 4, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 4)); l.fill(6, 0, -4, 7, 0, 4, Blocks.WHITE_CARPET); l.fill(9, 0, -4, 9, 0, 4, Blocks.COBBLESTONE_WALL); });
        LEGS.add(new Leg("a shulker box opens beneath him", "-*50", l -> l.fill(0, -1, 0, 0, -1, 0, Blocks.SHULKER_BOX), 10, l -> l.l.blockEvent(l.o.below(), Blocks.SHULKER_BOX, 1, 1)));
        leg("a bubble column pulls him down", "W*24 -*50", l -> { l.fill(4, -5, -4, 24, -5, 4, Blocks.MAGMA_BLOCK); l.fill(5, -4, -3, 23, -1, 3, Blocks.WATER); for (int x = 5; x < 24; x++) for (int z = -3; z < 4; z++) BubbleColumnBlock.updateColumn(l.l, l.o.offset(x, -4, z), Blocks.MAGMA_BLOCK.defaultBlockState()); });
        leg("in a stream of lava", "W*60 -*20", l -> { l.has(MobEffects.FIRE_RESISTANCE, 0); l.fill(-4, 0, -2, 44, 1, -1, Blocks.STONE); l.fill(-4, 0, 1, 44, 1, 2, Blocks.STONE); for (int x = 4; x < 8; x++) l.fill(x, 0, 0, x, 0, 0, Blocks.LAVA.defaultBlockState().setValue(LiquidBlock.LEVEL, x == 7 ? 0 : 14 - 2 * x)); });
        leg("soul speed", "WR*30 WRJ*20 -*10", l -> { l.fill(3, -1, -4, 44, -1, 4, Blocks.SOUL_SAND); l.wear(EquipmentSlot.FEET, Items.IRON_BOOTS, Enchantments.SOUL_SPEED, 3); }); leg("depth strider", "W*20 WJ*50 @-90/30 WR*40 -*10", l -> { pool.accept(l); l.wear(EquipmentSlot.FEET, Items.IRON_BOOTS, Enchantments.DEPTH_STRIDER, 3); });
        leg("swift sneak", "WC*50 -*5", l -> l.wear(EquipmentSlot.LEGS, Items.IRON_LEGGINGS, Enchantments.SWIFT_SNEAK, 3)); leg("frost walker", "W*70 -*10", l -> { pool.accept(l); l.wear(EquipmentSlot.FEET, Items.IRON_BOOTS, Enchantments.FROST_WALKER, 2); }); leg("dolphin's grace", "@-90/20 WR*70 -*20", l -> { pool.accept(l); l.has(MobEffects.DOLPHINS_GRACE, 0); });
        leg("feather falling", "W*12 -*30", l -> { l.wear(EquipmentSlot.FEET, Items.IRON_BOOTS, Enchantments.FEATHER_FALLING, 4); l.fill(0, 0, 0, 2, 9, 0, Blocks.STONE); l.stand(1, 10); }); leg("weaving in a cobweb", "WR*50 -*5", l -> { l.has(MobEffects.WEAVING, 0); l.fill(4, 0, -4, 5, 1, 4, Blocks.COBWEB); });
        leg("frozen through", "WR*50 -*5", l -> l.p.setTicksFrozen(300)); leg("hungry, no sprint", "WR*40 -*5", l -> l.p.getFoodData().setFoodLevel(4)); leg("blind, no sprint", "WR*40 -*5", l -> l.has(MobEffects.BLINDNESS, 0));
        leg("light, bigger, of a long step", "WR*30 WRJ*30 -*20", l -> { l.of(Attributes.GRAVITY, -0.5); l.of(Attributes.SCALE, 0.4); l.of(Attributes.STEP_HEIGHT, 1); l.of(Attributes.JUMP_STRENGTH, 0.5); l.fill(5, 0, -4, 8, 0, 4, Blocks.STONE); });
        LEGS.add(new Leg("hit in netherite", "WR*40 -*10", l -> { l.wear(EquipmentSlot.HEAD, Items.NETHERITE_HELMET); l.wear(EquipmentSlot.CHEST, Items.NETHERITE_CHESTPLATE); l.wear(EquipmentSlot.LEGS, Items.NETHERITE_LEGGINGS); }, 25, l -> l.hit(6)));
        LEGS.add(new Leg("a blast on blast protection", "-*50", l -> l.wear(EquipmentSlot.CHEST, Items.IRON_CHESTPLATE, Enchantments.BLAST_PROTECTION, 4), 10, l -> l.l.explode(null, l.p.getX() - 2.5, l.p.getY() + 0.2, l.p.getZ(), 2, Level.ExplosionInteraction.NONE)));
        leg("a golem throws him", "WR*40 -*20", 20, l -> { l.has(MobEffects.DAMAGE_RESISTANCE, 4); l.mob(EntityType.IRON_GOLEM, l.p.getX() - l.o.getX() + 1.5, 0).doHurtTarget(l.p); });
        leg("a warden's cry", "WR*40 -*20", 20, l -> { Mob m = l.mob(EntityType.WARDEN, 14, 0); if (l.p.hurt(l.l.damageSources().sonicBoom(m), 10)) l.p.push(-2.5, 0.25, 0); });
        leg("an arrow with punch", "WR*40 -*20", 15, l -> { ItemStack bow = new ItemStack(Items.BOW); bow.enchant(l.l.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.PUNCH), 2); var a = new net.minecraft.world.entity.projectile.Arrow(l.l, l.p.getX() + 6, l.p.getY() + 1, l.p.getZ(), new ItemStack(Items.ARROW), bow); a.setDeltaMovement(-1.5, 0.05, 0); l.l.addFreshEntity(a); });
        leg("set down elsewhere at a run", "WR*50 -*10", 25, l -> l.p.connection.teleport(l.p.getX() + 3, l.p.getY() + 1, l.p.getZ() + 1, -90, 0));
        leg("on a horse", "W*30 WD*15 S*10 -*10", l -> { var h = l.mount(EntityType.HORSE); h.setTamed(true); h.equipSaddle(new ItemStack(Items.SADDLE), null); }); leg("a horse's leap", "W*20 WJ*15 W*25 -*10", l -> { var h = l.mount(EntityType.HORSE); h.setTamed(true); h.equipSaddle(new ItemStack(Items.SADDLE), null); });
        leg("on a camel, its dash", "W*20 WJ*15 W*30 -*10", l -> { var h = l.mount(EntityType.CAMEL); h.setTamed(true); h.equipSaddle(new ItemStack(Items.SADDLE), null); }); leg("on a pig", "-*40", l -> { l.hand(Items.CARROT_ON_A_STICK); l.mount(EntityType.PIG).equipSaddle(new ItemStack(Items.SADDLE), null); });
        leg("in a minecart", "W*40 -*20", l -> { l.fill(-3, 0, 0, 40, 0, 0, Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST)); var w = new net.minecraft.world.entity.vehicle.Minecart(l.l, l.o.getX() + 0.5, l.o.getY(), l.o.getZ() + 0.5); l.l.addFreshEntity(w); l.p.startRiding(w, true); });
        leg("flat on the bottom, W let go", "@-90/40 WR*40 -*25 WR*15", l -> l.fill(-3, 0, -4, 20, 3, 4, Blocks.WATER)); leg("in water with a swim speed", "WR*25 -*5 C*20 J*20", l -> { l.fill(-3, 0, -4, 20, 5, 4, Blocks.WATER); l.of(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED, 1); });
        leg("up and about as in creative", "-*5 J*2 -*2 J*20 W*15 WR*20 WC*15 C*10 -*10 J*1 -*2 J*1 -*30", l -> { l.p.getAbilities().mayfly = true; l.p.onUpdateAbilities(); }); leg("hungry on a camel", "WR*40 -*10", l -> { var h = l.mount(EntityType.CAMEL); h.setTamed(true); h.equipSaddle(new ItemStack(Items.SADDLE), null); l.p.getFoodData().setFoodLevel(4); });
        leg("hands: stone with a pick, the button down", "-*5 H*60 -*10", Twin::rock); leg("hands: stone, let go, on again", "-*5 H*10 -*20 H*20 -*10", Twin::rock); leg("hands: stone, a click for each", "-*5 H*8 -*1 H*8 -*1 H*8 -*1 H*8 -*10", Twin::rock);
        leg("hands: dirt with the best shovel", "-*5 H*30 -*10", l -> { l.fill(2, 1, 0, 6, 1, 0, Blocks.DIRT); l.wear(EquipmentSlot.MAINHAND, Items.NETHERITE_SHOVEL, Enchantments.EFFICIENCY, 5); }); leg("hands: a click into the air", "-*20 H*1 -*20 H*1 -*4 H*1 -*20", l -> l.hand(Items.IRON_SWORD));
        leg("hands: bread", "-*5 U*45 -*10", l -> { l.hand(Items.BREAD); l.p.getFoodData().setFoodLevel(18); }); leg("hands: a bow drawn and let go", "-*5 U*25 -*15", l -> { l.hand(Items.BOW); l.p.getInventory().setItem(9, new ItemStack(Items.ARROW, 5)); });
        leg("hands: blocks set, the button down", "@-90/45 -*5 U*30 -*10", l -> { l.p.getInventory().selected = 0; l.p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COBBLESTONE, 64)); l.fill(1, -1, 0, 6, -3, 0, Blocks.AIR); l.fill(6, -1, 0, 6, 1, 0, Blocks.STONE); });
        leg("looks behind him in a boat", "W*15 @90/20 W*15 @-90/0 W*10 -*10", l -> { l.fill(-4, -2, -4, 44, -2, 4, Blocks.STONE); l.fill(-3, -1, -3, 43, -1, 3, Blocks.WATER); l.boat(); }); leg("a boat on ice", "W*25 WD*10 -*25", l -> { l.fill(-4, -1, -4, 44, -1, 4, Blocks.BLUE_ICE); l.boat(); });
        leg("crouched on magma, let go in a jump", "WC*25 WJ*1 W*12 WC*20 WRJ*20 -*10", l -> { l.fill(2, -1, -4, 5, -1, 4, Blocks.MAGMA_BLOCK); l.fill(9, -1, -4, 12, -1, 4, Blocks.MAGMA_BLOCK); }); leg("down onto magma, crouched as he lands", "W*8 WC*30 -*5", l -> { l.fill(0, 0, 0, 0, 2, 0, Blocks.STONE); l.fill(1, -1, -4, 8, -1, 4, Blocks.MAGMA_BLOCK); l.stand(0, 3); });
        for (int n = 3; n <= 10; n += 3) { double a = n / 100.0, b = 0.15 + a / 3; leg("a hop across a fire's corner, 0.0" + n + " beside it", "@-45/0 WR*10 WRJ*12 -*20", l -> { l.fill(2, -1, 1, 2, -1, 1, Blocks.NETHERRACK); l.fill(2, 0, 1, 2, 0, 1, Blocks.FIRE); l.p.teleportTo(l.l, l.o.getX() + 1.214 - b, l.o.getY(), l.o.getZ() - 1.386 - a, -45, 0); }); } /* (2.95 to the jump: no step of theirs ends in the fire, the server's own step after the jump does) */
        /* (a line of chat: its window takes the keys for a tick, and the left button for the one after) */
        leg("talks at a run", "WR*20 WRT*1 WR*20 -*10", l -> {}); leg("talks in a leap", "WR*10 WRJ*3 WRJT*1 WRJ*16 -*10", l -> {});
        leg("hands: talks as he digs, the button down", "-*5 H*8 HT*1 H*30 -*10", Twin::rock); leg("hands: talks with his mouth full, the button down", "-*5 U*12 UT*1 U*40 -*10", l -> { l.hand(Items.BREAD); l.p.getFoodData().setFoodLevel(18); });
        leg("talks and strikes the tick after", "-*25 T*1 H*1 -*12 H*1 -*20", l -> { l.hand(Items.IRON_SWORD); l.mob(EntityType.COW, 2, 0); });
        LEGS.add(new Leg("a cow goes by", "-*60", l -> l.mob(EntityType.COW, 3, -3), 10, l -> GOING.put(l.l.getEntitiesOfClass(Mob.class, l.p.getBoundingBox().inflate(6)).getFirst(), 30)));
        leg("a boat in a current", "-*40 W*15 -*15", l -> { l.fill(-4, 0, -3, 44, 1, -3, Blocks.STONE); l.fill(-4, 0, 3, 44, 1, 3, Blocks.STONE); for (int z = -2; z < 3; z++) l.l.setBlock(l.o.offset(-3, 0, z), Blocks.WATER.defaultBlockState(), 3); l.boat(); });
        leg("a boat over a bubble column", "W*70 -*20", l -> { l.fill(-4, -5, -4, 44, -1, 4, Blocks.STONE); l.fill(-3, -4, -3, 43, -1, 3, Blocks.WATER); l.fill(3, -5, -3, 6, -5, 3, Blocks.MAGMA_BLOCK); for (int x = 3; x < 7; x++) for (int z = -3; z < 4; z++) l.fill(x, -4, z, x, -1, z, Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN, true)); l.boat(); });
        leg("a boat sunk under him", "W*90", l -> { l.fill(-4, -1, -4, 44, 4, 4, Blocks.STONE); l.fill(-3, 0, -3, 43, 4, 3, Blocks.WATER); l.boat(); }); leg("off a horse under water", "W*60", l -> { l.fill(-4, -1, -4, 44, 4, 4, Blocks.STONE); l.fill(-3, 0, -3, 43, 4, 3, Blocks.WATER); var h = l.mount(EntityType.HORSE); h.setTamed(true); h.equipSaddle(new ItemStack(Items.SADDLE), null); });
        leg("on a strider", "-*50", l -> { l.fill(-4, -2, -4, 44, -2, 4, Blocks.STONE); l.fill(-3, -1, -3, 43, -1, 3, Blocks.LAVA); l.has(MobEffects.FIRE_RESISTANCE, 0); l.hand(Items.WARPED_FUNGUS_ON_A_STICK); l.mount(EntityType.STRIDER).equipSaddle(new ItemStack(Items.SADDLE), null); });
        leg("a fall on honey", "WR*30 -*15", l -> { l.fill(-1, 0, -1, 3, 9, 1, Blocks.STONE); l.fill(4, -1, -4, 44, -1, 4, Blocks.HONEY_BLOCK); l.stand(0, 10); }); leg("a fall, some of it safe", "WR*30 -*15", l -> { l.fill(-1, 0, -1, 3, 5, 1, Blocks.STONE); l.stand(0, 6); l.p.getAttribute(Attributes.SAFE_FALL_DISTANCE).addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(BY, 1, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE)); });
        leg("Wind Burst", "@-90/60 W*12 WH*1 W*50", l -> { l.fill(0, 0, 0, 0, 3, 0, Blocks.STONE); l.stand(0, 4); l.wear(EquipmentSlot.MAINHAND, Items.MACE, Enchantments.WIND_BURST, 1); l.mob(EntityType.COW, 3.2, 0); });
        leg("a shulker beneath him opens", "-*60", 10, l -> { var s = (net.minecraft.world.entity.monster.Shulker) l.mob(EntityType.SHULKER, 0, 0); s.moveTo(l.o.getX() + 0.5, l.o.getY(), l.o.getZ() + 0.5); l.stand(0, 1); try { var f = net.minecraft.world.entity.monster.Shulker.class.getDeclaredMethod("setRawPeekAmount", int.class); f.setAccessible(true); f.invoke(s, 100); } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); } });
        LEGS.add(new Leg("a goat rams him", "WR*40 -*20", l -> {}, 20, l -> { var g = l.mob(EntityType.GOAT, l.p.getX() - l.o.getX() + 1.2, 0); l.p.hurt(l.l.damageSources().noAggroMobAttack(g), 2); l.p.knockback(2.5, 1, 0); g.discard(); })); LEGS.add(new Leg("a hoglin tosses him", "WR*40 -*20", l -> {}, 20, l -> { Mob m = l.mob(EntityType.HOGLIN, l.p.getX() - l.o.getX() + 1.2, 0); m.doHurtTarget(l.p); m.discard(); }));
        LEGS.add(new Leg("a blow on his shield", "WU*40 -*20", l -> { l.hand(Items.SHIELD); }, 20, l -> l.hit(4))); leg("two uses, the button down", "-*5 U*40 -*10", l -> { l.p.getInventory().selected = 0; l.p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SNOWBALL, 16)); });
        LEGS.add(new Leg("a pig spurred on", "-*70", l -> { l.hand(Items.CARROT_ON_A_STICK); l.mount(EntityType.PIG).equipSaddle(new ItemStack(Items.SADDLE), null); }, 10, Twin::spur));
        LEGS.add(new Leg("a strider spurred on", "-*70", l -> { l.fill(-4, -2, -4, 44, -2, 4, Blocks.STONE); l.fill(-3, -1, -3, 43, -1, 3, Blocks.LAVA); l.has(MobEffects.FIRE_RESISTANCE, 0); l.hand(Items.WARPED_FUNGUS_ON_A_STICK); l.mount(EntityType.STRIDER).equipSaddle(new ItemStack(Items.SADDLE), null); }, 10, Twin::spur));
        LEGS.add(new Leg("his wagon pushed", "-*70", l -> { l.fill(-3, 0, 0, 40, 0, 0, Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST)); var w = new net.minecraft.world.entity.vehicle.Minecart(l.l, l.o.getX() + 0.5, l.o.getY(), l.o.getZ() + 0.5); l.l.addFreshEntity(w); l.p.startRiding(w, true); }, 10, l -> l.p.getVehicle().push(0.4, 0, 0)));
        for (int i : new int[] {0, 1}) { String is = i == 0 ? "a mod's syrup, " : "a mod's tar he can't swim in, "; Consumer<Lane> vat = l -> { l.fill(4, -5, -4, 24, -5, 4, Blocks.STONE); l.fill(5, -4, -3, 23, -1, 3, com.claudemod.test.OtherMod.LIQUIDS.get(i).get()); };
            leg(is + "afloat and out again", "W*20 WJ*100 -*10", vat); leg(is + "sinking and treading", "W*18 -*25 J*25 C*20 J*20", vat); leg(is + "at a sprint, down and up", "@-90/40 WR*45 @-90/-40 WR*30 @-90/0 WR*30 -*15", vat); }
        leg("hands: stone six off, a longer arm", "-*5 H*30 -*10", l -> { l.fill(6, 1, 0, 6, 1, 0, Blocks.STONE); l.hand(Items.IRON_PICKAXE); l.of(Attributes.BLOCK_INTERACTION_RANGE, 0.5); }); leg("a blow from afar, a longer arm", "@-90/12 -*10 H*1 -*30", l -> { l.hand(Items.IRON_SWORD); l.of(Attributes.ENTITY_INTERACTION_RANGE, 0.5); l.mob(EntityType.COW, 4.0, 0); });
        for (String s : List.of("clock: as it is", "clock: a stall of 1 s", "clock: a stall of 5 s", "clock: 10 ticks a second")) leg(s, "WR*170", l -> l.fill(-4, -1, -4, 62, -1, 4, Blocks.STONE)); /* (by the wall: tools-d2d/twin/clock.py) */
        leg("crowded by three cows", "-*60", 10, l -> { for (double[] q : new double[][] {{0.4, 0.2}, {-0.3, 0.4}, {0.1, -0.5}}) l.mob(EntityType.COW, q[0], q[1]); });
    }

    /** As a click with the rod does; the game rolls how long it lasts, here the same for both. */
    private static void spur(Lane l) { Entity m = l.p.getVehicle(); m.getRandom().setSeed(7); ((net.minecraft.world.entity.ItemSteerable) m).boost(); }
    private static void rock(Lane l) { l.fill(2, 1, 0, 6, 1, 0, Blocks.STONE); l.hand(Items.IRON_PICKAXE); }
    private static void puller(Lane l, boolean both, double x, double z) { var e = (both ? com.claudemod.test.OtherMod.PULLER : com.claudemod.test.OtherMod.SNARE).get().create(l.l); e.moveTo(l.p.getX() + x, l.p.getY(), l.p.getZ() + z); e.setNoGravity(true); l.l.addFreshEntity(e); }
    @EventBusSubscriber(modid = ClaudeMod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Looks { @SubscribeEvent static void unseen(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) { if (ON) for (var t : List.of(com.claudemod.test.OtherMod.PULLER, com.claudemod.test.OtherMod.SNARE)) e.registerEntityRenderer(t.get(), net.minecraft.client.renderer.entity.NoopRenderer::new); }
        @SubscribeEvent static void wet(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent e) { if (ON) for (var b : com.claudemod.test.OtherMod.LIQUIDS) e.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
            @Override public net.minecraft.resources.ResourceLocation getStillTexture() { return net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/water_still"); } @Override public net.minecraft.resources.ResourceLocation getFlowingTexture() { return net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/water_flow"); }
        }, b.get().fluid.getFluidType()); } }

    // ------------------------------------------------------------------ both sides of it

    private static volatile List<Step> script = List.of(); /** The tick of the script each is at. */ private static volatile int his, theirs; private static volatile boolean end;
    private static List<Step> mine; private static int leg = -1, wait = 100, fresh = -1; private static boolean didHis, didTheirs; private static Lane one, two; private static final StringBuffer OUT = new StringBuffer("leg,who,n,x,y,z,ground,pose,sprint,hp,food,fall,using,dug,charge,ms,yaw,held,due,did,felt,gave,seen\n");

    private static void line(String who, int n, Player p, BlockPos o) { OUT.append(String.format(Locale.ROOT, "%s,%s,%d,%.6f,%.6f,%.6f,%d,%s,%d,%.2f,%d,%.4f,%d,%d,%.2f,%d,%.2f,%d,%d,%d,%d,%d,%.3f%n", LEGS.get(leg).is.replace(',', ';'), who, n, p.getX() - o.getX() - 0.5, p.getY() - o.getY(), p.getZ() - o.getZ() - 0.5, p.onGround() ? 1 : 0, p.getPose(), p.isSprinting() ? 1 : 0, p.getHealth(), p.getFoodData().getFoodLevel(), p.fallDistance, p.isUsingItem() ? 1 : 0, dug(p, o), (p instanceof LocalPlayer ? Minecraft.getInstance().getSingleplayerServer().getPlayerList().getPlayer(p.getUUID()) : p).getAttackStrengthScale(0), System.currentTimeMillis() % 100000000, net.minecraft.util.Mth.wrapDegrees(p.getYRot()), p.getMainHandItem().getCount(), LEGS.get(leg).at >= 0 ? 1 : 0, (p instanceof ClaudeEntity ? didHis : didTheirs) ? 1 : 0, felt[p instanceof ClaudeEntity ? 1 : 0], gave[p instanceof ClaudeEntity ? 1 : 0], p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(6)).stream().findFirst().map(m -> m.getZ() - o.getZ()).orElse(0.0))); /* (what a blow counts for is the server's word, and there a dig's swings let it down) */ }
    /** How much is open before him, as his own game has it: what his hands took and set. */
    private static long dug(Player p, BlockPos o) { return hands() ? BlockPos.betweenClosedStream(o.offset(1, -1, 0), o.offset(6, 2, 0)).filter(q -> p.level().getBlockState(q).isAir()).count() : 0; }
    /** A leg of the hands: he does it by the `key` of his own, not by the keys underneath. */
    private static boolean hands() { return leg >= 0 && leg < LEGS.size() && LEGS.get(leg).is.startsWith("hands"); }

    @SubscribeEvent static void keys(ClientTickEvent.Pre e) {
        Minecraft mc = Minecraft.getInstance(); LocalPlayer p = mc.player; if (!ON || p == null || script.isEmpty()) return; if (mine != script) { mine = script; theirs = 0; try { var pause = net.minecraft.client.multiplayer.MultiPlayerGameMode.class.getDeclaredField("destroyDelay"); pause.setAccessible(true); pause.setInt(mc.gameMode, 0); } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); } } /* (what the leg before left of it) */
        try { var f = net.minecraft.client.MouseHandler.class.getDeclaredField("mouseGrabbed"); f.setAccessible(true); f.setBoolean(mc.mouseHandler, true); } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); } // (held down, the left button only digs with the mouse caught: said so, the window never catches it)
        Step s = theirs < script.size() ? script.get(theirs) : new Step("-", p.getYRot(), p.getXRot()), was = theirs > 0 && theirs <= script.size() ? script.get(theirs - 1) : new Step("-", 0, 0); var o = mc.options; p.setYRot(s.yaw); p.setXRot(s.pitch);
        o.keyUp.setDown(s.has('W')); o.keyDown.setDown(s.has('S')); o.keyLeft.setDown(s.has('A')); o.keyRight.setDown(s.has('D')); o.keyJump.setDown(s.has('J')); o.keyShift.setDown(s.has('C')); o.keySprint.setDown(s.has('R')); o.keyUse.setDown(s.has('U')); o.keyAttack.setDown(s.has('H'));
        if (s.has('U') && !was.has('U')) net.minecraft.client.KeyMapping.click(o.keyUse.getKey()); if (s.has('H') && !was.has('H')) net.minecraft.client.KeyMapping.click(o.keyAttack.getKey()); if (s.has('T') && !was.has('T')) net.minecraft.client.KeyMapping.click(o.keyChat.getKey());
    }
    @SubscribeEvent static void after(ClientTickEvent.Post e) { LocalPlayer p = Minecraft.getInstance().player; if (!ON || end || p == null || script.isEmpty() || mine != script || theirs >= script.size()) return; line("player", theirs, p, one.o); theirs++;
        if (Minecraft.getInstance().screen instanceof net.minecraft.client.gui.screens.ChatScreen) { Minecraft.getInstance().setScreen(null); try { var f = Minecraft.class.getDeclaredField("missTime"); f.setAccessible(true); f.setInt(Minecraft.getInstance(), 10000); } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); } } } // (typed and sent between two ticks, the fastest there is; with the window in front the mouse, caught again, does that last: MouseHandler.grabMouse)

    /** What came at each of the two (the player, him) in this leg, and what came of their own blows: a leg that should have one and has none compares nothing. */
    private static final int[] felt = new int[2], gave = new int[2];
    @SubscribeEvent static void blow(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) { if (!ON || one == null) return; for (int i = 0; i < 2; i++) { ServerPlayer p = (i == 0 ? one : two).p; if (e.getEntity() == p) felt[i]++; else if (e.getSource().getEntity() == p) gave[i]++; } }

    /** His keys: what a tick of that script is on his keyboard. */
    private static void his(Keys k) {
        if (his >= script.size()) return; Step s = script.get(his); ClaudeEntity c = (ClaudeEntity) two.p; double yaw = Math.toRadians(s.yaw), pitch = Math.toRadians(s.pitch); k.look = c.getEyePosition().add(new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch)).scale(64)); k.exact = true; /* (not by the game's own table of sines, 0.003 degrees off: 0.002 blocks in a glide) */
        int ahead = (s.has('W') ? 1 : 0) - (s.has('S') ? 1 : 0), side = (s.has('D') ? 1 : 0) - (s.has('A') ? 1 : 0); if (ahead != 0 || side != 0) k.walk = Vec3.directionFromRotation(0, s.yaw + (float) Math.toDegrees(Math.atan2(side, ahead)));
        k.jump = s.has('J'); /* (on a mount too: Keys.press) */ k.sneak = k.off = s.has('C'); k.sprint = s.has('R') || c.isSprinting(); if (s.has('U')) k.use = c.getOffhandItem().isEmpty() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND; if (s.has('H')) k.hit = c.level().getEntitiesOfClass(Mob.class, c.getBoundingBox().inflate(4)).stream().findFirst().orElse(null);
        if (k.jump && !c.onGround() && !c.onClimbable() && (his == 0 || !script.get(his - 1).has('J'))) c.tryToStartFallFlying(); fresh = his++; // (LocalPlayer.aiStep; Held does it the same)
    }
    private static void key(String what, int ticks) { try { var k = Class.forName("com.claudemod.body.Held").getDeclaredConstructor(String.class, BlockPos.class, Vec3.class, Entity.class, int.class); k.setAccessible(true); Body.of((ClaudeEntity) two.p).take((com.claudemod.body.Move) k.newInstance(what, null, null, null, ticks)); } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); } }
    @SubscribeEvent static void before(ServerTickEvent.Pre e) {
        if (!ON || leg < 0 || script.isEmpty()) return; Leg l = LEGS.get(leg);
        if (l.is.startsWith("clock")) { e.getServer().setSingleplayerProfile(null); /* (who owns the world may go as fast as they like: on a server a player gets 10 blocks in a tick, the rest is taken back) */ long ms = l.is.contains("10 ticks") ? 95 : his == 40 ? l.is.contains("5 s") ? 5000 : l.is.contains("1 s") ? 1000 : 0 : 0; if (ms > 0) try { Thread.sleep(ms); } catch (InterruptedException x) { throw new IllegalStateException(x); } }
        if (his < script.size() && script.get(his).has('T')) com.claudemod.mind.Mind.of((ClaudeEntity) two.p).speak("twin"); GOING.replaceAll((m, n) -> { if (n > 0) m.setPos(m.getX(), m.getY(), m.getZ() + 0.2); return n - 1; });
        if (hands() && his < script.size()) { for (char b : new char[] {'H', 'U'}) if (his + 1 < script.size() && script.get(his + 1).has(b) && !script.get(his).has(b)) { int n = 1; while (his + 1 + n < script.size() && script.get(his + 1 + n).has(b)) n++; key(b == 'H' ? "attack" : "use", n); } fresh = his++; } /* (his eyes are there a tick before the button goes down) */ GOING.values().removeIf(n -> n < -30); ROARS.removeIf(m -> { if (m.tickCount == 0) return false; m.level().broadcastEntityEvent(m, (byte) 39); return true; }); if (l.at < 0) return; if (!didHis && his >= l.at) { didHis = true; l.does.accept(two); } if (!didTheirs && theirs >= l.at) { didTheirs = true; l.does.accept(one); }
    }
    @SubscribeEvent static void server(ServerTickEvent.Post e) {
        if (!ON || end) return; var server = e.getServer(); ServerLevel l = server.overworld(); ClaudeEntity c = ClaudeEntity.any(server).orElse(null); ServerPlayer p = server.getPlayerList().getPlayers().stream().filter(x -> !(x instanceof ClaudeEntity)).findFirst().orElse(null); if (c == null || p == null) return;
        if (leg >= 0 && LEGS.get(leg).is.startsWith("an arrow")) for (var a : l.getEntitiesOfClass(net.minecraft.world.entity.projectile.Arrow.class, new AABB(two.o).inflate(60))) ClaudeMod.LOGGER.info("[Claude twin] his {} the arrow {} at {} going {}, owner {}; he's at {}, hurt {} {}", his, a.getId(), a.position().subtract(Vec3.atLowerCornerOf(two.o)), a.getDeltaMovement(), a.getOwner(), c.position().subtract(Vec3.atLowerCornerOf(two.o)), c.invulnerableTime, c.isPickable());
        if (fresh >= 0) { line("claude", fresh, c, two.o); fresh = -1; }
        if (!script.isEmpty()) { if (his < script.size() || theirs < script.size()) return; script = List.of(); }
        if (wait-- > 0) return;
        if (one == null) { l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server); l.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server); l.setDayTime(6000); l.setWeatherParameters(100000, 0, false, false); BlockPos o = new BlockPos(l.getSharedSpawnPos().getX() & ~15, 160, l.getSharedSpawnPos().getZ() & ~15).offset(8, 0, 8); one = new Lane(l, o, p); two = new Lane(l, o.offset(0, 0, APART), c); }
        one = new Lane(l, one.o, p); two = new Lane(l, two.o, c); Body.of(c).raw = Twin::his; String only = System.getProperty("claude.leg", "");
        if (built > 0) { if (built++ == 1) { for (Lane x : List.of(one, two)) set(x, LEGS.get(leg)); wait = REST; return; } built = 0; his = 0; didHis = didTheirs = false; java.util.Arrays.fill(felt, 0); java.util.Arrays.fill(gave, 0); fresh = -1; theirs = 0; wait = 5; Body.of(c).raw = hands() ? null : Twin::his; script = steps(LEGS.get(leg).keys); return; }
        try { Files.writeString(Path.of("twin.csv"), OUT); } catch (IOException x) { throw new java.io.UncheckedIOException(x); } // (after each leg: a pass broken off at its 111th had written nothing)
        do leg++; while (leg < LEGS.size() && !LEGS.get(leg).is.matches(".*(" + only + ").*"));
        if (leg >= LEGS.size()) { end = true; ClaudeMod.LOGGER.info("[Claude twin] done"); Minecraft.getInstance().execute(Minecraft.getInstance()::stop); return; }
        ClaudeMod.LOGGER.info("[Claude twin] {}", LEGS.get(leg).is); for (Lane x : List.of(one, two)) set(x, LEGS.get(leg)); built = 1; wait = 10;
    }
    /** Laid once, and once more when his game has got it: set down on land it hadn't seen yet, the player began a third of a block off. */
    private static int built;
    private static void set(Lane x, Leg leg) {
        ServerPlayer p = x.p; p.stopRiding(); x.l.getEntities((Entity) null, new AABB(x.o).inflate(60, 40, 12), q -> !(q instanceof Player)).forEach(Entity::discard); x.fill(-4, 0, -4, 44, 24, 4, Blocks.AIR); x.fill(-4, -5, -4, 44, -2, 4, Blocks.STONE); x.fill(-4, -1, -4, 44, -1, 4, Blocks.GRASS_BLOCK);
        p.stopUsingItem(); p.stopFallFlying(); p.removeAllEffects(); p.clearFire(); p.getInventory().clearContent(); p.setHealth(20); var fed = new net.minecraft.nbt.CompoundTag(); fed.putInt("foodLevel", 20); fed.putFloat("foodSaturationLevel", 5); p.getFoodData().readAdditionalSaveData(fed); p.resetFallDistance(); p.setSprinting(false); p.setDeltaMovement(Vec3.ZERO); p.invulnerableTime = 0; p.setTicksFrozen(0); p.getAbilities().mayfly = p.getAbilities().flying = false; p.onUpdateAbilities(); for (var a : List.of(Attributes.GRAVITY, Attributes.SCALE, Attributes.STEP_HEIGHT, Attributes.JUMP_STRENGTH, Attributes.SAFE_FALL_DISTANCE, Attributes.BLOCK_INTERACTION_RANGE, Attributes.ENTITY_INTERACTION_RANGE, net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED)) p.getAttribute(a).removeModifier(BY);
        x.stand(0, 0); leg.set.accept(x);
    }
}
