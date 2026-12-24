package com.claudemod.test;

import com.claudemod.body.Body;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Stage 3186, clouds that lie there and hurt, on the End's own island (a patch of it levelled): the dragon's breath, by her own shot and from her perch, and what's left of a lingering bottle. Out of it when it's on him, round it on his way, and a good one is none of his worry. */
final class CloudStages {
    /** hits: how often it may get him. most: in ticks, from when the cloud lies there. call null: nothing ordered. */
    private record Scene(String name, int hits, int most, Runnable set, java.util.function.Supplier<String> call, BooleanSupplier ok) { }
    private static List<Scene> scenes; private static List<String> table; private static int at, from, lies, hits, sent, up; private static double low; private static float had; private static double aside; private static String next = "", heard = ""; private static EnderDragon her; private static AreaEffectCloud cloud;

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos home = MindStages.scene(t, 55950, c, h, level, mock), o = new BlockPos(14, 70, 0); ServerLevel end = level.getServer().getLevel(net.minecraft.world.level.Level.END);
        if (t[0] == 1) { Body.test = true; at = 0; from = -1; table = new ArrayList<>(); scenes = scenes(c, end, o).stream().filter(s -> s.name.contains(System.getProperty("claude.leg", ""))).toList(); }
        if (t[0] % 10 == 0 || t[0] == 1) end.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 5, o);
        if (t[0] == 20) MindStages.lead(said -> { heard += said; String r = next; next = ""; return r; });
        if (t[0] < 40) return true;
        java.util.concurrent.locks.LockSupport.parkNanos(45_000_000); // (his eyes go by the clock, the ticks here don't)
        for (var d : end.getDragons()) if (d != her) d.discard(); // (the island's own fight makes one)
        Scene s = scenes.get(at); if (from < 0) {
            clear(end); WalkStages.fill(end, o.offset(-8, -4, -12), o.offset(24, -1, 12), Blocks.END_STONE.defaultBlockState()); WalkStages.fill(end, o.offset(-8, 0, -12), o.offset(24, 12, 12), Blocks.AIR.defaultBlockState());
            c.getInventory().clearContent(); c.removeAllEffects(); for (var e : EquipmentSlot.values()) c.setItemSlot(e, ItemStack.EMPTY); c.body = null; c.jobs.clear(); c.teleportTo(end, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90, 0); com.claudemod.entity.life.Watchdog.teleported(c); c.setDeltaMovement(Vec3.ZERO); c.getFoodData().setFoodLevel(20); c.setHealth(20);
            hits = sent = up = 0; low = 99; aside = 0; had = 20; lies = -1; heard = ""; from = t[0]; return true; }
        int n = t[0] - from; if (n == 20) s.set.run(); if (n < 21) return true;
        if (c.getHealth() < had && c.getLastDamageSource() != null && c.getLastDamageSource().getDirectEntity() instanceof AreaEffectCloud) hits++; if (c.removeEffect(net.minecraft.world.effect.MobEffects.POISON)) hits++; c.setHealth(20); had = 20; // (the scene goes on)
        if (c.isUsingItem()) up++; low = Math.min(low, c.getY() - o.getY());
        if (her != null && !end.getEntitiesOfClass(DragonFireball.class, new AABB(o).inflate(60)).isEmpty()) { her.setNoAi(true); her.moveTo(o.getX(), 200, o.getZ()); } // (she has aimed and shot it; flying on she'd run into it herself, two blocks on. Gone she mustn't be: a shot with nobody behind it is another one to him)
        if (cloud == null) { var all = end.getEntitiesOfClass(AreaEffectCloud.class, new AABB(o).inflate(40)); if (!all.isEmpty()) { cloud = all.get(0); lies = t[0]; if (her != null) { her.discard(); her = null; } com.claudemod.ClaudeMod.LOGGER.info("[cloud] {}: it lies at {}, {} wide, he's at {}", s.name, cloud.position(), cloud.getRadius(), c.position()); } if (n < 200) return true; }
        int in = lies < 0 ? 0 : t[0] - lies; if (in % 5 == 0 && in < 400) com.claudemod.ClaudeMod.LOGGER.info("[cloud] {} t{}: he {} {} {}, {} off its middle, it's {} wide{}, {} hits; {}", s.name, in, f(c.getX() - o.getX()), f(c.getY() - o.getY()), f(c.getZ() - o.getZ()), f(off(c)), f(cloud.getRadius()), cloud.isAlive() ? cloud.isWaiting() ? ", yet to come" : "" : ", gone", hits, Body.of(c).now());
        if (s.call != null && sent == 0 && in >= 25) { sent = t[0]; next = s.call.get(); com.claudemod.llm.ChatListener.respond(mock[0], "now", false); }
        if (sent > 0) aside = Math.max(aside, Math.abs(c.getZ() - o.getZ() - 0.5));
        boolean done = sent > 0 && !c.jobs.isEmpty() && c.jobs.peekLast().ended >= 0; if (lies >= 0 && !done && in < s.most) return true;
        boolean ok = lies >= 0 && hits <= s.hits && (s.call == null || done && c.jobs.peekLast().result.startsWith("done")) && s.ok.getAsBoolean();
        String line = "| " + (ok ? "ok " : "BAD") + " " + s.name + ": " + hits + " hits (at most " + s.hits + "), " + in + " ticks, " + (sent > 0 ? t[0] - sent + " of them from his order on, " : "") + f(aside) + " aside, his shield up for " + up + " ticks, " + f(low) + " at his lowest, " + (cloud == null ? "no cloud" : f(off(c)) + " off its middle") + "; " + c.jobs.stream().map(j -> j.what + ": " + (j.result == null ? "still at it" : j.result)).toList();
        com.claudemod.ClaudeMod.LOGGER.info("[cloud] {}", line); table.add(line); int i = heard.lastIndexOf("dragon's breath"); com.claudemod.ClaudeMod.LOGGER.info("[cloud] what he heard of it: {}", i < 0 ? "nothing" : heard.substring(Math.max(0, i - 160), Math.min(heard.length(), i + 200)).replace('\n', ' ')); from = -1; if (++at < scenes.size()) return true;
        clear(end); Body.test = false; next = ""; c.body = null; c.setHealth(20); com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0, 0);
        ClaudeBodyTest.check(table.stream().noneMatch(r -> r.startsWith("| BAD")), String.join("\n", table)); MindStages.done(stage, t, c, level, home, table.size() + " scenes"); return true;
    }
    private static String f(double d) { return String.format(Locale.ROOT, "%.1f", d); }
    private static double off(ClaudeEntity c) { return cloud == null ? 99 : Math.hypot(c.getX() - cloud.getX(), c.getZ() - cloud.getZ()); }
    private static void clear(ServerLevel end) { if (her != null) her.discard(); her = null; cloud = null; for (var e : end.getEntitiesOfClass(AreaEffectCloud.class, new AABB(0, 40, 0, 1, 90, 1).inflate(80))) e.discard(); }
    /** The dragon there, her head toward him. */
    private static EnderDragon dragon(ServerLevel end, BlockPos p, float yaw) { her = EntityType.ENDER_DRAGON.create(end); her.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, yaw, 0); her.yBodyRot = her.yHeadRot = yaw; end.addFreshEntity(her); return her; }
    /** A shot of hers, straight down there. */
    private static void drops(ServerLevel end, BlockPos p) { EnderDragon d = EntityType.ENDER_DRAGON.create(end); d.moveTo(p.getX(), p.getY() + 30, p.getZ()); var ball = new DragonFireball(end, d, new Vec3(0, -1, 0)); ball.moveTo(p.getX() + 0.5, p.getY() + 5, p.getZ() + 0.5, 0, 0); end.addFreshEntity(ball); }
    private static void bottle(ServerLevel end, BlockPos p, net.minecraft.core.Holder<Potion> of) { var b = new ThrownPotion(end, p.getX() + 0.5, p.getY() + 3, p.getZ() + 0.5); b.setItem(PotionContents.createItemStack(Items.LINGERING_POTION, of)); end.addFreshEntity(b); }

    private static List<Scene> scenes(ClaudeEntity c, ServerLevel end, BlockPos o) {
        BlockPos half = o.offset(8, 0, 0), far = o.offset(16, 0, 0); java.util.function.Supplier<String> over = () -> MindStages.call("a1", "go", "\"to\":\"" + Job.xyz(far) + "\",\"within\":1"); BooleanSupplier out = () -> off(c) > cloud.getRadius();
        Runnable shot = () -> { var d = dragon(end, o.offset(-24, 18, 0), 90); d.getPhaseManager().setPhase(EnderDragonPhase.STRAFE_PLAYER); d.getPhaseManager().getPhase(EnderDragonPhase.STRAFE_PLAYER).setTarget(c); };
        return List.of(
            new Scene("her own shot at him, nothing to do", 0, 200, shot, null, out),
            new Scene("her own shot at him, a shield in his other hand", 0, 200, () -> { c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); shot.run(); }, null, () -> out.getAsBoolean() && up == 0),
            new Scene("it comes down behind his back, its middle four off", 0, 200, () -> { var b = new AreaEffectCloud(end, o.getX() - 3.5, o.getY(), o.getZ() + 0.5); b.setRadius(5); b.setDuration(200); b.setParticle(net.minecraft.core.particles.ParticleTypes.DRAGON_BREATH); b.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.HARM)); end.addFreshEntity(b); }, null, out), // (as she leaves it from her perch)
            new Scene("out on the rim, a tongue three wide, her shot at his feet", 0, 200, () -> { for (int z : new int[] {-12, 2}) WalkStages.fill(end, o.offset(-8, -4, z), o.offset(24, -1, z + 10), Blocks.AIR.defaultBlockState()); WalkStages.fill(end, o.offset(-8, -4, -12), o.offset(-3, -1, 12), Blocks.AIR.defaultBlockState()); drops(end, o.offset(1, 0, 0)); }, null, () -> out.getAsBoolean() && low > -0.1),
            new Scene("her breath between him and where he's going", 0, 140, () -> drops(end, half), over, () -> c.position().distanceTo(Vec3.atBottomCenterOf(far)) < 2),
            new Scene("her breath from the perch, on the very spot he's to go to", 0, 380, () -> { var d = dragon(end, o.offset(20, 0, 0), -90); d.getPhaseManager().setPhase(EnderDragonPhase.SITTING_FLAMING); }, () -> MindStages.call("a1", "go", "\"to\":\"" + Job.xyz(BlockPos.containing(cloud.position().add(0, 0.1, 0))) + "\",\"within\":1"), () -> off(c) < 2 && heard.contains("you wait till it's gone") && !c.jobs.peekLast().result.contains("the way led")),
            new Scene("a row to dig, her shot right on it", 1, 800, () -> { c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); drops(end, o.offset(2, 0, 0)); }, () -> MindStages.call("a1", "dig", "\"at\":\"" + Job.xyz(o.offset(1, -1, -1)) + "\",\"to\":\"" + Job.xyz(o.offset(3, -1, 1)) + "\""), () -> true),
            new Scene("a harming bottle at his feet", 0, 200, () -> bottle(end, o.offset(1, 0, 0) /* (on his head it leaves its cloud hanging over him, and that does nothing) */, Potions.HARMING), null, out),
            new Scene("a poison bottle on his way", 0, 140, () -> bottle(end, half, Potions.POISON), over, () -> c.position().distanceTo(Vec3.atBottomCenterOf(far)) < 2),
            new Scene("a healing bottle on his way: straight through", 0, 140, () -> bottle(end, half, Potions.REGENERATION), over, () -> aside < 1));
    }
}
