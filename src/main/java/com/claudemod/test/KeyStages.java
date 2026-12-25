package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Stages 3434-3439, every input a player has: the game's keys by hand, a right click in a window, a line with a slash, and a click with no hand free. */
final class KeyStages {
    private KeyStages() {}
    /** The call he makes, what stands there before it, and what's wrong once it's answered (null: nothing). */
    private record Try(String is, String tool, String in, Runnable before, Function<String, String> after) {}
    private static List<Try> all = List.of(); private static long began; private static int at, since; private static final List<String> wrong = new ArrayList<>(), out = new ArrayList<>();
    /** Seen of him since that one began. */ private static double top; private static int leaps, gone; private static boolean ground, crouched, low; private static BlockPos watch; private static Runnable amid; private static Mob pig, beside;

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { began = System.nanoTime(); com.claudemod.body.Body.test = true; at = -1; since = 0; wrong.clear(); out.clear(); } BlockPos o = MindStages.scene(t, 56050, c, h, level, mock);
        if (t[0] == 20) { c.mind = null; c.getInventory().clearContent(); c.setHealth(20); c.getFoodData().setFoodLevel(20); all = switch (stage[0]) { case 3434 -> keys(c, level, mock, o); case 3435 -> window(c, level, o); case 3436 -> command(c, level); case 3439 -> aimed(c, level, mock, o); case 3449 -> caged(c, level, o); default -> bed(c, level, o); };
            MindStages.lead(said -> { for (int i = 0; i < all.size(); i++) if (said.contains("number " + i + "!") && result("k" + i) == null /* (once: in bed he's asked again, and the same click had him out) */) return MindStages.call("k" + i, all.get(i).tool, all.get(i).in); return ""; }); }
        if (t[0] == 29 && System.nanoTime() - began < 60_000_000_000L && (com.claudemod.body.Mods.of("com/claudemod/test/OtherModClient") == null | com.claudemod.director.ClientEcho.barred(new OtherModSends.Deal("", 0), false) == null)) { t[0]--; return true; } // (what the mod's game does with a key and what its server does with what it sends is still being read: by the clock, and a second of that is 100 and more of the scene's)
        if (t[0] < 30) return true;
        if (at >= 0) { int n = t[0] - since; if (n == 10) com.claudemod.llm.ChatListener.respond(mock[0], "number " + at + "!", false); if (n == 40 && amid != null) amid.run();
            top = Math.max(top, c.getY()); if (ground && !c.onGround() && c.getDeltaMovement().y > 0) leaps++; ground = c.onGround(); if (watch != null && gone == 0 && level.getBlockState(watch).isAir()) { gone = n; low = crouched; } crouched = c.isShiftKeyDown(); }
        String got = at < 0 ? "" : result("k" + at); if (at >= 0 && got == null && t[0] - since < 2400) return true; /* (a mod's code is read by the clock, and here a second is 300 ticks) */
        if (at >= 0) { Try a = all.get(at); String no = got == null ? "no answer in 2400 ticks" : a.after.apply(got); if (no != null) wrong.add(a.is + ": " + no + " (he heard: " + got + ")"); out.add(a.is + (no == null ? " ok: " : " RED: ") + got); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {} {}", stage[0], out.get(out.size() - 1)); }
        if (++at < all.size()) { amid = null; watch = null; all.get(at).before.run(); since = t[0]; top = c.getY(); leaps = gone = 0; ground = c.onGround(); crouched = low = false; return true; }
        com.claudemod.body.Body.test = false; MindStages.rules(); ClaudeBodyTest.check(wrong.isEmpty(), wrong.size() + " of " + all.size() + " red: " + String.join(" ## ", wrong)); MindStages.done(stage, t, c, level, o, all.size() + " green: " + String.join(" ## ", out)); return true;
    }
    /** What came back for that call in the end; null: nothing yet. */
    private static String result(String id) { for (String s : MindStages.api.heard) { int i = s.indexOf("{" + id + "} "); if (i >= 0) return s.substring(i + id.length() + 3).split("\n")[0]; } return null; }
    private static Mob still(EntityType<? extends Mob> of, ServerLevel level, BlockPos p) { Mob m = of.create(level); m.setNoAi(true); m.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0); level.addFreshEntity(m); MindStages.foes.add(m); return m; }
    private static String xyz(BlockPos p) { return "\"" + MindStages.xyz(p) + "\""; }

    /** Stage 3449 (death 8, the dragon run of 12-24): the last crystal through the gap in its cage. His crosshair was on it, the spot of it nearest his eyes lay behind the bar below: his blow never went out, and he heard twice "you struck the end crystal". */
    private static List<Try> caged(ClaudeEntity c, ServerLevel level, BlockPos o) {
        Runnable stand = () -> { for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.boss.enderdragon.EndCrystal.class, new net.minecraft.world.phys.AABB(o).inflate(9))) e.discard(); for (BlockPos p : BlockPos.betweenClosed(o.offset(1, 0, -2), o.offset(1, 4, 2))) level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
            for (int z = -1; z < 2; z++) level.setBlockAndUpdate(o.offset(1, 1, z), Blocks.IRON_BARS.defaultBlockState()); c.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200); c.setHealth(200); c.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE_PICKAXE)); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.62, -90, 0);
            var e = new net.minecraft.world.entity.boss.enderdragon.EndCrystal(level, o.getX() + 3.5, o.getY() + 2, o.getZ() + 0.5); e.setShowBottom(false); level.addFreshEntity(e); };
        java.util.function.BooleanSupplier gone = () -> level.getEntitiesOfClass(net.minecraft.world.entity.boss.enderdragon.EndCrystal.class, new net.minecraft.world.phys.AABB(o).inflate(9)).isEmpty();
        return List.of(new Try("a crystal whole behind bars", "key", "\"what\":\"attack\",\"at\":" + xyz(o.offset(3, 3, 0)), () -> { stand.run(); for (int z = -1; z < 2; z++) for (int y = 2; y < 4; y++) level.setBlockAndUpdate(o.offset(1, y, z), Blocks.STONE.defaultBlockState()); }, s -> gone.getAsBoolean() ? "he struck it through stone" : s.contains("you struck") ? "he hears of a blow that never was" : null),
            new Try("a crystal through the gap over the bars", "key", "\"what\":\"attack\",\"at\":" + xyz(o.offset(3, 3, 0)), stand, s -> { boolean ok = gone.getAsBoolean(); c.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(20); c.setHealth(20); return ok ? s.contains("you struck") ? null : "it's gone and he doesn't hear it" : "the crystal stands"; }));
    }

    private static List<Try> keys(ClaudeEntity c, ServerLevel level, ServerPlayer[] mock, BlockPos o) {
        BlockPos by = o.east(2), far = o.east(32); Runnable stand = () -> { level.removeBlock(by, false); level.removeBlock(by.east(), false); mock[0].teleportTo(level, o.getX() - 8, o.getY(), o.getZ() - 8, 0, 0); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90, 0); };
        String who = "\"" + mock[0].getName().getString() + "\"";
        return List.of(
            new Try("one punch", "key", "\"what\":\"attack\",\"at\":" + xyz(by), () -> { stand.run(); level.setBlock(by, Blocks.REDSTONE_ORE.defaultBlockState(), 2); }, s -> { BlockState b = level.getBlockState(by); return b.is(Blocks.REDSTONE_ORE) && b.getValue(RedStoneOreBlock.LIT) ? null : "the ore is " + b; }),
            new Try("crouched, the left button held", "key", "\"what\":\"sneak, attack\",\"theirs\":true,\"at\":" + xyz(by) + ",\"seconds\":8", () -> { stand.run(); level.setBlock(by, Blocks.OAK_LOG.defaultBlockState(), 2); watch = by; }, s -> gone == 0 ? "the log stands" : !low ? "he wasn't crouched as it broke" : gone > 90 ? "gone after " + gone + " ticks" : null),
            new Try("one jump", "key", "\"what\":\"jump\"", stand, s -> leaps != 1 || top - o.getY() < 1.2 || top - o.getY() > 1.3 || !c.onGround() ? leaps + " jump(s), " + (top - o.getY()) + " high, on the ground " + c.onGround() : null),
            new Try("a step aside, his eyes ahead", "key", "\"what\":\"right\",\"at\":" + xyz(o.offset(14, 1, 0)) + ",\"seconds\":1", stand, s -> { double x = c.getX() - o.getX() - 0.5, z = c.getZ() - o.getZ() - 0.5; return z > 3.4 && z < 5 && x > 0.2 && x < 1.5 ? null : String.format("%.2f on, %.2f aside", x, z); } /* (his eyes stay on that spot, so it's an arc) */),
            new Try("backwards and to the left", "key", "\"what\":\"back, left\",\"at\":" + xyz(o.offset(14, 1, 0)) + ",\"seconds\":0.5", stand, s -> c.getX() < o.getX() - 0.3 && c.getZ() < o.getZ() - 0.3 ? null : "he's at " + c.position().subtract(o.getBottomCenter())),
            new Try("at a run", "key", "\"what\":\"forward + sprint\",\"at\":" + xyz(o.offset(14, 1, 0)) + ",\"seconds\":1", stand, s -> c.getX() - o.getX() - 0.5 > 4.8 ? null : String.format("%.2f far", c.getX() - o.getX() - 0.5)),
            new Try("on to where it drops away", "key", "\"what\":\"forward\",\"at\":" + xyz(o.offset(40, 1, 0)) + ",\"seconds\":6", () -> { stand.run(); c.teleportTo(level, o.getX() + 9.5, o.getY(), o.getZ() + 0.5, -90, 0); }, s -> c.getY() < o.getY() - 0.1 ? "he fell to " + c.position() : c.getX() < o.getX() + 15 ? "he stopped at " + c.position() : !s.contains("down") && !s.contains("void") ? "not a word on the drop" : null),
            new Try("a pearl over to the far side", "key", "\"what\":\"use\",\"at\":" + xyz(far.below()), () -> { stand.run(); for (BlockPos p : BlockPos.betweenClosed(far.offset(-6, -1, -5), far.offset(8, -1, 5))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 2); c.teleportTo(level, o.getX() + 12.5, o.getY(), o.getZ() + 0.5, 90, 0); c.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.ENDER_PEARL, 4)); }, s -> { c.setHealth(20); return c.position().distanceTo(far.getBottomCenter()) < 4.5 ? null : "he's at " + c.position().subtract(far.getBottomCenter()) + " from it"; }),
            new Try("one out of his third slot", "key", "\"what\":\"hotbar.3, drop\"", () -> { stand.run(); c.getInventory().clearContent(); c.getInventory().setItem(2, new ItemStack(Items.STICK, 4)); }, s -> c.getInventory().selected == 2 && c.getMainHandItem().getCount() == 3 ? null : "in his hand " + c.getMainHandItem() + ", slot " + c.getInventory().selected),
            new Try("over to his other hand", "key", "\"what\":\"swap offhand\"", () -> {}, s -> c.getOffhandItem().is(Items.STICK) && c.getMainHandItem().isEmpty() ? null : "his hands hold " + c.getMainHandItem() + " and " + c.getOffhandItem()),
            new Try("one blow with a sword, a villager beside it", "key", "\"what\":\"attack\",\"at\":" + xyz(by), () -> { stand.run(); c.getInventory().clearContent(); c.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD)); pig = still(EntityType.PIG, level, by); beside = still(EntityType.VILLAGER, level, by.south()); },
                s -> { String no = beside.getHealth() < beside.getMaxHealth() ? "the villager is hurt" : pig.getHealth() >= pig.getMaxHealth() ? "the pig isn't" : pig.getHealth() < 1 ? "more than one blow: " + pig.getHealth() : null; pig.discard(); beside.discard(); return no; }),
            new Try("the left button on who he's with", "key", "\"what\":\"attack\",\"at\":" + who + ",\"seconds\":1", () -> { stand.run(); c.getInventory().clearContent(); mock[0].teleportTo(level, by.getX() + 0.5, by.getY(), by.getZ() + 0.5, 90, 0); MindStages.mortal(mock[0], c); MindStages.struck = 0; }, s -> MindStages.struck > 0 ? "he hurt them: " + MindStages.struck : !s.contains(mock[0].getName().getString()) ? "not a word on why" : null),
            new Try("who he's with walks in between", "key", "\"what\":\"attack\",\"theirs\":true,\"at\":" + xyz(by.east()) + ",\"seconds\":5", () -> { stand.run(); level.setBlock(by.east(), Blocks.OAK_LOG.defaultBlockState(), 2); level.setBlock(by.east().above(), Blocks.OAK_LOG.defaultBlockState(), 2); amid = () -> mock[0].teleportTo(level, by.getX() + 0.3, by.getY(), by.getZ() + 0.5, 90, 0); }, s -> { level.removeBlock(by.east().above(), false); return MindStages.struck > 0 ? "he hurt them: " + MindStages.struck : !level.getBlockState(by.east()).is(Blocks.OAK_LOG) ? "he dug through them" : null; }),
            new Try("a mod that asks for the game's own jump key", "key", "\"what\":\"jump\",\"seconds\":1", () -> { stand.run(); radio(c); SessionStages.listen(); }, s -> quiet(1, hovered("hover", 18, 24))),
            new Try("one that asks how he moves", "key", "\"what\":\"forward\",\"seconds\":0.5", () -> { stand.run(); radio(c); }, s -> { SessionStages.ear.stop(); return quiet(0, hovered("hover", 8, 14)); }),
            new Try("one that is told by the tick of its player", "key", "\"what\":\"jump\",\"seconds\":1", () -> { stand.run(); radio(c); c.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FEATHER)); SessionStages.listen(); }, s -> { SessionStages.ear.stop(); long lines = SessionStages.log.toString().lines().filter(l -> l.startsWith("[Claude client] sends") && l.contains("rising")).count(); int n = OtherModSends.RAN.size(); OtherModSends.RAN.removeIf("rising 1"::equals); n -= OtherModSends.RAN.size(); return n < 15 || lines != 1 ? n + " messages of one kind, and " + lines + " lines of them in the log" : hovered("hover", 18, 24); }),
            new Try("his body jumps on its way, and he pressed nothing", "go", "\"to\":" + xyz(by.above()), () -> { stand.run(); radio(c); level.setBlock(by, Blocks.OAK_LOG.defaultBlockState(), 2); }, s -> { level.removeBlock(by, false); return !OtherModSends.RAN.isEmpty() ? "the mod's server heard " + OtherModSends.RAN : c.getY() < o.getY() + 0.9 ? "he isn't up there: " + c.position() : null; }),
            new Try("a mod's key, crouched and held", "key", "\"what\":\"sneak, hover\",\"seconds\":1", () -> { stand.run(); OtherModSends.RAN.clear(); }, s -> hovered("hover low", 18, 24)),
            new Try("a mod's key, once", "key", "\"what\":\"hover\"", () -> { stand.run(); OtherModSends.RAN.clear(); }, s -> hovered("hover", 1, 3)),
            new Try("a notch of the wheel, a mod's thing in his hand", "key", "\"what\":\"sneak, scroll up\"", () -> { stand.run(); wand(c); }, s -> OtherModSends.RAN.equals(List.of("turn")) && turned(c) == 1 && c.getInventory().selected == 8 ? null : wheel(c)),
            new Try("three notches down of it", "key", "\"what\":\"sneak, scroll down\",\"seconds\":0.5", () -> { stand.run(); wand(c); }, s -> OtherModSends.RAN.equals(List.of("turn", "turn", "turn")) && turned(c) == -3 && c.getInventory().selected == 8 ? null : wheel(c)),
            new Try("a notch down that no mod takes", "key", "\"what\":\"scroll down\"", () -> { stand.run(); wand(c); }, s -> !OtherModSends.RAN.isEmpty() || c.getInventory().selected != 0 ? wheel(c) : s.contains("stopped short") ? "something tripped" : s.contains("in your hand now: ") && s.contains("torch") ? null : "he isn't told what he holds now"),
            new Try("a notch crouched, for a mod whose own key lies on shift", "key", "\"what\":\"sneak, scroll up\"", () -> { stand.run(); wand(c); c.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(OtherModSends.CHART.get())); }, s -> OtherModSends.RAN.equals(List.of("turn")) && c.getInventory().selected == 8 ? null : wheel(c)),
            new Try("a notch with that key, by its name", "key", "\"what\":\"turn, scroll up\"", () -> { stand.run(); wand(c); c.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(OtherModSends.CHART.get())); }, s -> !OtherModSends.RAN.equals(List.of("turn")) || c.getInventory().selected != 8 ? wheel(c) : s.contains("nothing in that mod") ? "he's told nothing took it" : null),
            new Try("a mod's key till a pig comes in sight", "key", "\"what\":\"hover\",\"until\":\"pig\",\"at\":" + xyz(o.offset(14, 1, 0)), () -> { stand.run(); OtherModSends.RAN.clear(); amid = () -> pig = still(EntityType.PIG, level, by.east()); }, s -> { pig.discard(); return !s.contains("in sight") ? "it didn't stop for the pig" : hovered("hover", 15, 60); }));
    }
    private static void wand(ClaudeEntity c) { OtherModSends.RAN.clear(); c.getInventory().clearContent(); c.getInventory().selected = 8; c.getInventory().setItem(0, new ItemStack(Items.TORCH, 3)); c.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(OtherModSends.WAND.get())); }
    private static void radio(ClaudeEntity c) { OtherModSends.RAN.clear(); c.getInventory().clearContent(); c.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(OtherModSends.RADIO.get())); }
    private static int turned(ClaudeEntity c) { var d = c.getInventory().getItem(8).get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA); return d == null ? 0 : d.value(); }
    private static String wheel(ClaudeEntity c) { return "the mod's server heard " + OtherModSends.RAN + ", the wand is turned by " + turned(c) + ", slot " + c.getInventory().selected; }
    /** The mod asks each tick what no server can answer: the loader says so once at most, and what it asks is answered. */
    private static String quiet(int most, String how) { long n = SessionStages.log.toString().lines().filter(l -> l.startsWith("Attempted to load class")).count(); SessionStages.log.setLength(0); return n <= most ? how : n + " tries to load what no server has" + (how == null ? "" : ", and " + how); }
    private static String hovered(String how, int least, int most) { var l = OtherModSends.RAN; if (l.size() != 2 || !l.get(0).matches(how + " \\d+") || !l.get(1).matches("land \\d+")) return "the mod's server heard " + l; int n = Integer.parseInt(l.get(1).replaceAll("\\D", "")) - Integer.parseInt(l.get(0).replaceAll("\\D", "")); return n < least || n > most ? "down for " + n + " ticks" : null; }

    /** Every key in the game's own list of controls and every kind of click on a slot: he can do it, or it's written down why not. Read off the game's class file, so a new one in a later version goes red here. */
    static boolean st3438(int[] stage, int[] t) {
        var keys = new java.util.TreeSet<String>(); try (var in = net.minecraft.server.MinecraftServer.class.getResourceAsStream("/net/minecraft/client/Options.class")) {
            new org.objectweb.asm.ClassReader(in).accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9) { @Override public org.objectweb.asm.MethodVisitor visitMethod(int a, String n, String d, String s, String[] x) { return new org.objectweb.asm.MethodVisitor(org.objectweb.asm.Opcodes.ASM9) { @Override public void visitLdcInsn(Object o) { if (o instanceof String k && k.matches("key\\.(?!categories)[\\w.]+")) keys.add(k.substring(4)); } }; } }, 0);
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
        var clicks = java.util.Map.of(net.minecraft.world.inventory.ClickType.PICKUP, "`press`, either button", net.minecraft.world.inventory.ClickType.QUICK_MOVE, "`press` with shift", net.minecraft.world.inventory.ClickType.SWAP, "`hold`, and `take` out of a window", net.minecraft.world.inventory.ClickType.THROW, "`throw`", net.minecraft.world.inventory.ClickType.QUICK_CRAFT, "`put` over a row of slots", net.minecraft.world.inventory.ClickType.PICKUP_ALL, "`take` and `put` go by the item, all of it", net.minecraft.world.inventory.ClickType.CLONE, "creative mode's");
        var lost = keys.stream().filter(k -> !com.claudemod.body.Held.KEYS.contains(k) && !com.claudemod.body.Held.ELSE.containsKey(k)).toList(); var none = java.util.Arrays.stream(net.minecraft.world.inventory.ClickType.values()).filter(k -> !clicks.containsKey(k)).toList();
        ClaudeBodyTest.check(keys.size() > 30 && keys.contains("jump") && lost.isEmpty() && none.isEmpty(), "of " + keys.size() + " keys these he can't press, and nobody says why: " + lost + "; clicks: " + none); ClaudeBodyTest.pass(stage, t, keys.size() + " keys, " + clicks.size() + " kinds of click: " + keys); return true;
    }

    /** What he shoots or pours by the raw key never gets to who he's with, and he hears why (D2D, 12-24, 05:32). And a pearl comes down where he said, the ground named or the empty spot over it: aimed at the middle of the ground it fell two short, and the game's own scatter on top. */
    private static List<Try> aimed(ClaudeEntity c, ServerLevel level, ServerPlayer[] mock, BlockPos o) {
        String who = mock[0].getName().getString(); BlockPos far = o.east(32); List<Try> l = new ArrayList<>(); double[] down = new double[2];
        java.util.function.BiConsumer<Integer, ItemStack> by = (off, held) -> { c.getInventory().clearContent(); c.setItemInHand(InteractionHand.MAIN_HAND, held); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90, 0); mock[0].teleportTo(level, o.getX() + off + 0.5, o.getY(), o.getZ() + 0.5, 90, 0); MindStages.mortal(mock[0], c); MindStages.struck = 0; };
        java.util.function.BiFunction<String, String, String> whole = (said, no) -> MindStages.struck > 0 || mock[0].isOnFire() ? "they're hurt: " + mock[0].getHealth() : BlockPos.betweenClosedStream(o.offset(-2, -1, -4), o.offset(8, 2, 4)).anyMatch(p -> level.getBlockState(p).is(Blocks.LAVA)) ? "there's lava" : no != null ? no : said.contains("would hurt " + who) ? null : "he isn't told why";
        for (int off : new int[] {9, 2}) l.add(new Try("a bow drawn on who he's with, " + off + " off", "key", "\"what\":\"use\",\"at\":\"" + who + "\",\"seconds\":1.2", () -> { by.accept(off, new ItemStack(Items.BOW)); c.getInventory().setItem(9, new ItemStack(Items.ARROW, 8)); }, s -> whole.apply(s, c.isUsingItem() ? "the bow is still drawn" : c.getInventory().countItem(Items.ARROW) != 8 ? "an arrow is gone" : null)));
        l.add(new Try("lava by their feet", "key", "\"what\":\"use\",\"at\":" + xyz(o.offset(2, -1, 0)) + ",\"seconds\":1", () -> by.accept(3, new ItemStack(Items.LAVA_BUCKET)), s -> whole.apply(s, c.getMainHandItem().is(Items.LAVA_BUCKET) ? null : "the bucket is empty")));
        for (int i = 0; i < 10; i++) { int nr = i; l.add(new Try("a pearl " + (i % 2 == 0 ? "at that ground" : "to the spot on it"), "key", "\"what\":\"use\",\"at\":" + xyz(i % 2 == 0 ? far.below() : far), () -> { mock[0].teleportTo(level, o.getX() - 8, o.getY(), o.getZ() - 8, 0, 0); for (BlockPos p : BlockPos.betweenClosed(far.offset(-6, -1, -5), far.offset(8, -1, 5))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 2); c.getInventory().clearContent(); c.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.ENDER_PEARL)); c.teleportTo(level, o.getX() + 12.5, o.getY(), o.getZ() + 0.5, 90, 0); },
            s -> { c.setHealth(20); double d = c.position().distanceTo(far.getBottomCenter()); down[nr % 2] += (c.getX() - far.getX() - 0.5) / 5; return d >= 3.2 ? String.format("%.1f from it", d) : nr == 9 && Math.abs(down[0] - down[1]) > 2 ? String.format("thrown at the ground they come down %.1f from it in the middle, at the spot on it %.1f", down[0], down[1]) : null; })); } // (1.4 of scatter, and she takes him to where she was a tick before, up to 1.5 short)
        return l;
    }

    /** His own pack as a window: half a stack on the cursor by the right button, laid down elsewhere; in a chest too. */
    private static List<Try> window(ClaudeEntity c, ServerLevel level, BlockPos o) {
        BlockPos chest = o.east(2); var pack = c.inventoryMenu; java.util.function.IntSupplier has = () -> c.getInventory().countItem(Items.COBBLESTONE);
        return List.of(
            new Try("his pack open", "key", "\"what\":\"inventory\"", () -> { c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90, 0); c.getInventory().setItem(0, new ItemStack(Items.COBBLESTONE, 64)); level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2); ((net.minecraft.world.Container) level.getBlockEntity(chest)).setItem(0, new ItemStack(Items.COBBLESTONE, 64)); }, s -> s.contains("OPEN") && s.contains("36: 64 cobblestone") ? null : "his pack isn't shown"),
            new Try("half of it", "press", "\"what\":\"cobblestone\",\"button\":\"right\"", () -> {}, s -> pack.getCarried().getCount() == 32 && pack.getSlot(36).getItem().getCount() == 32 ? null : pack.getCarried() + " on the cursor, " + pack.getSlot(36).getItem() + " left"),
            new Try("one of it down", "press", "\"what\":\"slot 20\",\"button\":\"right\"", () -> {}, s -> pack.getCarried().getCount() == 31 && pack.getSlot(20).getItem().getCount() == 1 ? null : pack.getCarried() + " on the cursor, " + pack.getSlot(20).getItem() + " there"),
            new Try("closed", "press", "\"what\":\"close\"", () -> {}, s -> pack.getCarried().isEmpty() && has.getAsInt() == 64 ? null : has.getAsInt() + " in his pack, " + pack.getCarried() + " on the cursor"),
            new Try("a chest", "use", "\"on\":" + xyz(chest), () -> {}, s -> c.containerMenu != pack ? null : "it isn't open"),
            new Try("half of what's in there", "press", "\"what\":\"slot 0\",\"button\":\"right\"", () -> {}, s -> c.containerMenu.getCarried().getCount() == 32 ? null : c.containerMenu.getCarried() + " on the cursor"));
    }
    /** What a player without op may type; more he can't, whatever he is on that server. */
    private static List<Try> command(ClaudeEntity c, ServerLevel level) {
        var players = level.getServer().getPlayerList(); return List.of(
            new Try("who's on", "say", "\"text\":\"/list\"", () -> {}, s -> s.contains("players online") ? null : "no answer to it"),
            new Try("an op's", "say", "\"text\":\"/give @s diamond 3\"", () -> players.op(c.getGameProfile()), s -> { players.deop(c.getGameProfile()); return c.getInventory().countItem(Items.DIAMOND) > 0 ? "he gave himself diamonds" : s.equals("Said.") ? "it went out as words" : null; }));
    }
    /** No hand and no room free (main, 12-24, 00:56:21: "both your hands and your pack are full: no empty hand", at a bed that takes a click with anything in it). */
    private static List<Try> bed(ClaudeEntity c, ServerLevel level, BlockPos o) {
        BlockPos bed = o.east(3); Runnable stand = () -> { if (c.isSleeping()) c.stopSleepInBed(true, true); level.setDayTime(13000); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90, 0); };
        Runnable full = () -> { stand.run(); var w = Blocks.WHITE_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.WEST); level.setBlock(bed, w.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 2); level.setBlock(bed.east(), w, 2); for (int i = 0; i < 36; i++) c.getInventory().setItem(i, new ItemStack(i == 5 ? Items.STONE_PICKAXE : Items.DIRT, i == 5 ? 1 : 64)); c.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH, 9)); };
        java.util.function.IntSupplier dirt = () -> c.getInventory().countItem(Items.DIRT);
        return List.of(
            new Try("to bed with no hand free", "use", "\"on\":" + xyz(bed) + ",\"with\":\"\"", full, s -> !c.isSleeping() ? "he isn't in it" : dirt.getAsInt() != 35 * 64 ? "he set some dirt" : !s.contains("stone_pickaxe") ? "he isn't told what was in his hand" : null),
            new Try("crouched it does take an empty one", "use", "\"on\":" + xyz(bed) + ",\"with\":\"\",\"crouch\":true", stand, s -> s.contains("no empty hand") && dirt.getAsInt() == 35 * 64 ? null : "he clicked all the same"));
    }
}
