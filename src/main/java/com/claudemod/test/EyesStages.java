package com.claudemod.test;

import static com.claudemod.test.MindStages.call;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Perception;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Job;
import com.claudemod.mind.Mind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

/** Stages 2036 on: where his eyes are, and what of what's round him his mind is told. A scripted head stands in for the model (MindStages). */
final class EyesStages {
    private EyesStages() {}
    private static final List<String> bad = new ArrayList<>();

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        try { return switch (stage[0]) { case 2034 -> st2034(stage, t, c, h, level, mock); case 2037 -> st2037(stage, t, c, h, level, mock); case 2038 -> st2038(stage, t, c, h, level, mock); case 2040 -> st2040(stage, t, c, h, level, mock); case 3374 -> st3374(stage, t, c, h, level, mock); default -> st2036(stage, t, c, h, level, mock); }; }
        catch (AssertionError e) { Mind.testHead = null; c.mind = null; throw e; }
    }
    /** Stage 3374 (main, 12-23 13:16:01 to 13:18:45: invisible in full iron and with a sword, 4 to 6 blocks before him, "i can hear you but can't see you"; the user: "he should still be able to see my armor"): invisible in armor he sees them and hears what they are; with nothing on and no swirls he doesn't; with the potion's swirls he does. */
    private static final boolean[] sawThem = new boolean[3]; private static String look;
    private static boolean st3374(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 61100, c, h, level, mock); ServerPlayer p = mock[0]; if (t[0] < 20) return true; int k = (t[0] - 20) / 60, at = (t[0] - 20) % 60;
        if (t[0] == 20) MindStages.lead(said -> said.contains("see me") ? call("a1", "look", "\"at\":\"" + p.getGameProfile().getName() + "\"") : "");
        if (k < 3 && at == 0) { p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, k == 0 ? new ItemStack(Items.IRON_CHESTPLATE) : ItemStack.EMPTY); p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, k == 0 ? new ItemStack(Items.DIAMOND_SWORD) : ItemStack.EMPTY); p.removeAllEffects(); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY, 1200, 0, false, k == 2)); p.setInvisible(true); p.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 4.5, 180f, 0f); Perception.forget(c, p); if (k == 0) ChatListener.respond(p, "can you see me", false); }
        if (k == 0 && at == 58 && !MindStages.api.all().contains("{a1}")) { t[0]--; java.util.concurrent.locks.LockSupport.parkNanos(10_000_000); } // (the armor stays on till he has looked: the ticks here run faster than his answer comes)
        if (k < 3) { c.getLookControl().setLookAt(p.getEyePosition()); if (at == 59) sawThem[k] = com.claudemod.entity.life.Whereabouts.seesNow(c, p); return true; }
        p.removeAllEffects(); p.setInvisible(false); look = MindStages.api.all().replaceFirst("(?s).*\\{a1\\}", ""); String how = "in armor " + sawThem[0] + ", bare " + sawThem[1] + ", bare with swirls " + sawThem[2] + "; his look: " + look;
        ClaudeBodyTest.check(sawThem[0] && !sawThem[1] && sawThem[2] && look.contains("Wearing: iron_chestplate") && look.contains("They're invisible"), "an invisible one 4 blocks before him: " + how); MindStages.done(stage, t, c, level, o, how); return true;
    }
    private static String xyz(BlockPos p) { return p.getX() + " " + p.getY() + " " + p.getZ(); }
    /** How far off his line of view a spot is, in degrees. */
    private static int off(ClaudeEntity c, Vec3 at) { return (int) Math.toDegrees(Math.acos(Math.min(1, c.getViewVector(1f).dot(at.subtract(c.getEyePosition()).normalize())))); }
    private static void on(ClaudeEntity c, Vec3 at, String when) { int d = off(c, at); if (d > 12) bad.add(when + ": his eyes are " + d + " degrees off"); }

    /**
     * Stage 2036 (rr-audit 03:00:07-03:01:11 12-22, G20): "watch and learn", "ur not even looking lmao", "you're staring at a wall". A `look` gave him the facts and never turned
     * his head. Who speaks has his eyes, and keeps them walking round him; a look at a block turns him to it; a facing he's told to take stays, till they speak again.
     */
    private static boolean st2036(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57550, c, h, level, mock), gold = o.offset(-6, 0, -3); Vec3 away = Vec3.atCenterOf(o.offset(0, 1, -6));
        if (t[0] == 10) { bad.clear(); level.setBlock(gold, Blocks.GOLD_BLOCK.defaultBlockState(), 2); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("the gold block") ? call("a1", "look", "\"at\":\"gold_block\"") : said.contains("face north") ? call("b1", "skill", "\"name\":\"move\",\"target\":\"face north\"") : "");
        if (t[0] == 30) c.getLookControl().faceNow(away);
        if (t[0] == 31) ChatListener.respond(mock[0], "watch and learn", false);
        if (t[0] == 70) { on(c, mock[0].getEyePosition(), "they said \"watch and learn\" behind him"); mock[0].teleportTo(level, o.getX() + 5.5, o.getY(), o.getZ() + 3.5, 90f, 0f); }
        if (t[0] == 100) { on(c, mock[0].getEyePosition(), "they walked on round him"); ChatListener.respond(mock[0], "look at the gold block", false); }
        if (t[0] == 150) { ClaudeBodyTest.check(MindStages.api.all().contains("{a1}"), "scene: he never looked: " + MindStages.api.all()); on(c, Vec3.atCenterOf(gold), "he looked at the gold block"); ChatListener.respond(mock[0], "now face north", false); }
        if (t[0] == 260) { ClaudeBodyTest.check(Job.last(c) != null && Job.last(c).ended >= 0, "scene: he never turned north: " + MindStages.api.all()); on(c, c.getEyePosition().add(0, 0, -6), "told to face north"); ChatListener.respond(mock[0], "nice", false); }
        if (t[0] < 300) return true;
        on(c, mock[0].getEyePosition(), "they spoke again"); MindStages.rules(); ClaudeBodyTest.check(bad.isEmpty(), String.join(" | ", bad));
        MindStages.done(stage, t, c, level, o, "his eyes on who speaks, on the block he looked at, north as told, and back on them"); return true;
    }

    /** Stage 2037 (rr-audit 03:05:12-03:05:47 12-22, G21): they threw him a water bucket and their pick. "they tossed him 1 water_bucket" went in the log and not to his mind, which made a second bucket and asked for theirs. One line, all of it in, and it wakes him. */
    private static boolean st2037(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57650, c, h, level, mock); String who = mock[0].getGameProfile().getName();
        if (t[0] == 20) MindStages.lead(said -> "");
        for (int i = 0; i < 3; i++) if (t[0] == 30 + i * 8) { var e = mock[0].drop(i == 0 ? new ItemStack(Items.WATER_BUCKET) : i == 1 ? new ItemStack(Items.DIAMOND_PICKAXE) : new ItemStack(Items.TORCH, 16), false, true); e.setNoPickUpDelay(); e.setDeltaMovement(Vec3.ZERO); e.setPos(c.position()); }
        if (t[0] == 60) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, c.getX(), c.getY(), c.getZ(), new ItemStack(Items.DIRT, 5))); // (nobody's: no line)
        if (t[0] < 140) return true; String all = MindStages.api.all();
        ClaudeBodyTest.check(c.getInventory().countItem(Items.WATER_BUCKET) == 1 && c.getInventory().countItem(Items.DIAMOND_PICKAXE) == 1 && c.getInventory().countItem(Items.TORCH) == 16 && c.getInventory().countItem(Items.DIRT) == 5, "scene: not all of it picked up: " + c.getInventory().items.stream().filter(s -> !s.isEmpty()).toList());
        ClaudeBodyTest.check(all.contains("what " + who + " threw: 1 water_bucket, 1 diamond_pickaxe, 16 torch"), "handed him a bucket, a pick and torches, and he was told: " + (all.isEmpty() ? "nothing" : all));
        ClaudeBodyTest.check(MindStages.api.heard.getLast().split(who + " threw", -1).length == 2 /* (each request has all of it once more) */ && !all.contains("dirt"), "more than the one line: " + all); MindStages.rules();
        MindStages.done(stage, t, c, level, o, "what they threw him, in one line to his mind"); return true;
    }

    /**
     * Stage 2038 (rr-audit 03:16:32-03:20:12 12-22, G26): "call diamonds out if you see em", with one in sight as they said it. While he waited his body saw another, 22 blocks off and above him, and his mind never
     * heard. He says himself what he watches for; shut in rock it isn't told, in his sight it is, once for the three that lie together; a mob the same; and nothing more once he has ended it.
     */
    private static boolean st2038(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57750, c, h, level, mock), one = o.offset(-5, 1, 3), vein = o.offset(13, 10, -13), next = o.offset(-4, 1, 10); String all = MindStages.api == null ? "" : MindStages.api.all(), news = "watching for: deepslate_diamond_ore at "; int told = MindStages.api == null || MindStages.api.prev == null ? 0 : MindStages.api.prev.toString().split(news, -1).length - 1; // (the conversation as it stands: a message that waits for an answer is in every request till then)
        if (t[0] == 10) { bad.clear(); level.setBlock(one, Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState(), 2); for (BlockPos q : BlockPos.betweenClosed(vein.offset(-2, -1, -1), vein.offset(2, 1, 1))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); for (int i = -1; i <= 1; i++) level.setBlock(vein.offset(i, 0, 0), Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState(), 2); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("call diamonds out") ? call("a1", "look", "\"at\":\"diamond_ore\",\"watch\":true") : said.contains("sheep too") ? call("b1", "look", "\"at\":\"sheep\",\"watch\":true") : said.contains("that's enough") ? call("c1", "look", "\"at\":\"diamond_ore\",\"watch\":false") : "");
        if (t[0] == 30) ChatListener.respond(mock[0], "call diamonds out if you see em", false);
        if (t[0] == 120) { ClaudeBodyTest.check(all.contains("{a1}"), "scene: he never looked: " + all); if (!all.contains("in sight already: deepslate_diamond_ore at " + xyz(one) + " ")) bad.add("one stood in his sight as he looked, and he wasn't told: " + all); if (told > 0) bad.add("told of ore shut in rock: " + all); for (BlockPos q : BlockPos.betweenClosed(vein.offset(-2, -1, 1), vein.offset(2, 1, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); }
        if (t[0] == 170) { ClaudeBodyTest.check(com.claudemod.director.ClaudeLife.canSee(c, level, vein), "scene: the ore isn't in his sight"); if (told != 1 || !all.contains(news + (vein.getX() - 1)) && !all.contains(news + xyz(vein))) bad.add("diamond ore in his sight for 2.5 s, and he was told " + told + " times: " + all); ChatListener.respond(mock[0], "sheep too", false); }
        if (t[0] == 210) { var s = net.minecraft.world.entity.EntityType.SHEEP.create(level); s.setNoAi(true); s.setPersistenceRequired(); s.moveTo(o.getX() + 0.5, o.getY(), o.getZ() + 9.5, 0, 0); level.addFreshEntity(s); MindStages.foes.add(s); }
        if (t[0] == 260) { if (!all.contains("watching for: sheep at ")) bad.add("a sheep in his view, and he wasn't told: " + all); ChatListener.respond(mock[0], "that's enough of the diamonds", false); }
        if (t[0] == 300) { ClaudeBodyTest.check(all.contains("{c1}"), "scene: he never ended it: " + all); level.setBlock(next, Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState(), 2); }
        if (t[0] < 360) return true; if (told > 1) bad.add("told " + told + " times of one find, or after he'd ended it: " + all);
        MindStages.rules(); ClaudeBodyTest.check(bad.isEmpty(), String.join(" | ", bad));
        MindStages.done(stage, t, c, level, o, "told of the ore he watches for once it's in his sight, once, of a sheep too, and of no more when he'd ended it"); return true;
    }

    /**
     * Stage 2040 (the dragon run of 12-22): 18:15:28, 1 s after he died in the Nether, back at 384 67 -288 in the overworld: "you see: hoglin 518 south-west, below (last seen 1 s ago), piglin 522 ..."; 17:14:02, after a death
     * in the same world: the mobs round the spot where he died, 108 to 128 off. What he saw and heard is gone with the world or the body he had then.
     */
    private static boolean st2040(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57850, c, h, level, mock); var nether = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        if (t[0] == 10) { bad.clear(); var p = net.minecraft.world.entity.EntityType.PIG.create(level); p.setNoAi(true); p.setPersistenceRequired(); p.moveTo(o.getX() + 5.5, o.getY(), o.getZ() + 0.5, 0, 0); level.addFreshEntity(p); MindStages.foes.add(p); }
        if (t[0] == 20 || t[0] == 40) {
            level.playSound(null, o.offset(-4, 0, 0), net.minecraft.sounds.SoundEvents.LAVA_POP, net.minecraft.sounds.SoundSource.BLOCKS, 1, 1); Perception.lookAll(c); String s = Perception.describe(c);
            ClaudeBodyTest.check(s.contains("pig") && s.contains("you heard lava"), "scene: he doesn't know of the pig and the lava beside him: " + s);
        }
        if (t[0] == 20) c.teleportTo(nether, o.getX() + 0.5, 160, o.getZ() + 0.5, -90, 0);
        if (t[0] == 22) { ClaudeBodyTest.check(c.level() == nether, "scene: he isn't in the Nether"); nothing(c, "through a portal"); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90, 0); }
        if (t[0] < 40) return true;
        var next = new ClaudeEntity(level.getServer(), level, c.getGameProfile()); next.tickCount = c.tickCount; next.setPos(o.getX(), o.getY(), o.getZ() + 500); // (as ClaudeSpawner.join makes him after a death)
        nothing(next, "after a death, 500 blocks away");
        ClaudeBodyTest.check(bad.isEmpty(), String.join(" | ", bad)); MindStages.done(stage, t, c, level, o, "nothing he saw or heard goes with him through a portal or a death"); return true;
    }
    private static void nothing(ClaudeEntity c, String when) { String s = Perception.describe(c); if (s.contains("pig") || s.contains("you heard lava")) bad.add(when + " he's told: " + s.replace('\n', ';')); }

    /**
     * Stage 2034: three sights a player hasn't got. He saw through a closed door, a rabbit 75 off that the game no longer draws, and a zombie 40 off in a pitch-dark tunnel as well as by day.
     * And what has to stay: glass, bars, ice, an open door; the same rabbit nearer; whatever stands in light, or shines by itself.
     */
    private static boolean st2034(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57750, c, h, level, mock), a = o.offset(-35, 0, 0), dark = a.offset(0, 0, 20), lit = a.offset(0, 0, 30);
        if (t[0] == 10) {
            bad.clear(); waited = 0; level.setDayTime(6000);
            for (BlockPos n : List.of(dark, lit)) { Course.fill(level, n.offset(-2, -1, -2), n.offset(46, 3, 2), Blocks.STONE); Course.fill(level, n.offset(-1, 0, -1), n.offset(45, 2, 1), Blocks.AIR); }
            level.setBlock(lit.offset(41, 1, 0), Blocks.GLOWSTONE.defaultBlockState(), 3);
        }
        if (t[0] < 40) return true;
        if (t[0] == 40) { // (the ticks run faster than chunks, creatures and light come in)
            boolean in = level.getBrightness(LightLayer.SKY, dark.offset(40, 1, 0)) == 0 && level.getBrightness(LightLayer.SKY, lit.offset(40, 1, 0)) == 0 && level.getBrightness(LightLayer.BLOCK, lit.offset(40, 1, 0)) >= 12;
            for (int x = 0; x <= 80; x += 8) for (int z = 0; z <= 30; z += 10) in &= level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(a.offset(x, 0, z)));
            if (!in) { ClaudeBodyTest.check(++waited < 600, "setup: chunks or light never settled"); java.util.concurrent.locks.LockSupport.parkNanos(10_000_000); t[0]--; return true; }
        }
        if (t[0] == 40) {
            var door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST); BlockPos hole = a.offset(3, 0, 0); Course.fill(level, a.offset(3, 0, -2), a.offset(3, 3, 2), Blocks.STONE);
            for (var k : List.of(door, Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, Direction.EAST).setValue(TrapDoorBlock.OPEN, true), Blocks.SHULKER_BOX.defaultBlockState(), Blocks.CAULDRON.defaultBlockState(), door.setValue(DoorBlock.OPEN, true), Blocks.GLASS.defaultBlockState(), Blocks.IRON_BARS.defaultBlockState(), Blocks.ICE.defaultBlockState(), Blocks.LADDER.defaultBlockState(), Blocks.OAK_LEAVES.defaultBlockState())) {
                boolean open = k.is(Blocks.OAK_DOOR) ? k.getValue(DoorBlock.OPEN) : k.is(Blocks.GLASS) || k.is(Blocks.IRON_BARS) || k.is(Blocks.ICE) || k.is(Blocks.LADDER) || k.is(Blocks.OAK_LEAVES);
                level.setBlock(hole, k, 2 | 16); level.setBlock(hole.above(), k.hasProperty(DoorBlock.HALF) ? k.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER) : k, 2 | 16);
                see(c, level, a, EntityType.ZOMBIE, 6, open, "behind " + k);
                if (k.is(Blocks.OAK_DOOR)) { level.setBlock(hole.offset(1, 1, 0), Blocks.CHEST.defaultBlockState(), 2 | 16); if (Perception.seesBlock(c, level, hole.offset(1, 1, 0)) != open) bad.add("a chest right behind " + k + (open ? ": not seen" : ": seen")); level.setBlock(hole.offset(1, 1, 0), Blocks.AIR.defaultBlockState(), 2 | 16); }
            }
            Course.fill(level, a.offset(3, 0, -2), a.offset(3, 3, 2), Blocks.AIR);
            see(c, level, a, EntityType.RABBIT, 60, true, "by day"); see(c, level, a, EntityType.RABBIT, 75, false, "by day"); see(c, level, a, EntityType.ZOMBIE, 75, true, "by day");
            see(c, level, a, EntityType.ITEM, 35, true, "by day"); see(c, level, a, EntityType.ITEM, 45, false, "by day");
            see(c, level, dark, EntityType.ZOMBIE, 12, true, "in the dark"); see(c, level, dark, EntityType.ZOMBIE, 40, false, "in the dark"); see(c, level, dark, EntityType.BLAZE, 40, true, "in the dark"); see(c, level, dark, EntityType.ITEM, 35, true, "in the dark"); see(c, level, lit, EntityType.ZOMBIE, 40, true, "by a lamp, he in the dark");
            level.setDayTime(18000);
        }
        if (t[0] < 45) return true;
        see(c, level, a, EntityType.ZOMBIE, 40, true, "on a clear night"); see(c, level, a, EntityType.ZOMBIE, 75, false, "on a clear night"); see(c, level, a, EntityType.ITEM, 35, true, "on a clear night"); see(c, level, a, EntityType.ITEM, 45, false, "on a clear night");
        level.setDayTime(6000); for (BlockPos n : List.of(dark, lit)) Course.fill(level, n.offset(-2, -1, -2), n.offset(46, 3, 2), Blocks.AIR);
        ClaudeBodyTest.check(bad.isEmpty(), String.join(" | ", bad)); MindStages.done(stage, t, c, level, o, "doors hide, small ones end where the game stops drawing them, the dark hides what's far; glass, light and what shines as before"); return true;
    }
    private static int waited;
    /** One of a kind so far before him, level with him, and he looks that way: does he see it? */
    private static void see(ClaudeEntity c, ServerLevel level, BlockPos from, EntityType<?> kind, int far, boolean should, String how) {
        c.teleportTo(level, from.getX() + 0.5, from.getY(), from.getZ() + 0.5, -90f, 0f); c.setYHeadRot(-90f); var e = kind.create(level); if (e instanceof net.minecraft.world.entity.item.ItemEntity i) i.setItem(new ItemStack(Items.DIAMOND)); e.setNoGravity(true); if (e instanceof net.minecraft.world.entity.Mob m) m.setNoAi(true);
        e.moveTo(from.getX() + 0.5 + far, from.getY(), from.getZ() + 0.5, 90f, 0f); ClaudeBodyTest.check(level.addFreshEntity(e) && level.getEntity(e.getId()) == e, "setup: no " + kind + " " + far + " off"); Perception.lookNow(c); boolean did = Perception.seesNow(c, e); e.discard();
        if (did != should) bad.add(EntityType.getKey(kind).getPath() + " " + far + " off " + how + (did ? ": seen" : ": not seen"));
    }
}
