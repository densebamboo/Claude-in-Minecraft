package com.claudemod.test;

import com.claudemod.director.Hands;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Skills;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** What a block or a mod's book says to a player who looks or asks (the pack map's moves 3 and 10, 12-21). */
public final class ShownStages {
    private ShownStages() {}

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        return switch (stage[0]) { case 3983 -> st3983(stage, t, c, h, level, mock); case 3985 -> st3985(stage, t, c, h, level, mock); case 3574 -> st3574(stage, t, level); case 3997 -> st3997(stage, t, c, h, level, mock); case 2887 -> st2887(stage, t, c, h, level, mock); case 2888 -> st2888(stage, t, c, h, level, mock); case 2936 -> st2936(stage, t, c, h, level, mock); case 3224 -> st3224(stage, t, c, h, level, mock); case 3225 -> st3225(stage, t, c, h, level, mock); case 3226 -> st3226(stage, t, c, h, level, mock); default -> throw new IllegalStateException("no stage " + stage[0]); };
    }

    /** Stage 3574 (main, 12-26 07:27: 6.4 s in one tick, the server fetching the land a structure begins in, for a corner of it that he saw): one that begins in land that isn't in isn't asked for, nothing is ordered for it, and once that land is in it's there. */
    private static boolean st3574(int[] stage, int[] t, ServerLevel level) {
        BlockPos here = new BlockPos(77_007, 70, 77_007); var at = new net.minecraft.world.level.ChunkPos(here); var far = new net.minecraft.world.level.ChunkPos(at.x + 40, at.z); var land = level.getChunkSource();
        var what = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getOrThrow(net.minecraft.world.level.levelgen.structure.BuiltinStructures.BURIED_TREASURE);
        level.getChunk(at.x, at.z).addReferenceForStructure(what, far.toLong()); String was = land.getChunkDebugData(far);
        int before = com.claudemod.director.Structures.piecesNear(level, here, 0).size(); String is = land.getChunkDebugData(far);
        level.getChunk(far.x, far.z).setStartForStructure(what, new net.minecraft.world.level.levelgen.structure.StructureStart(what, far, 0, new net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer(java.util.List.of(new net.minecraft.world.level.levelgen.structure.structures.BuriedTreasurePieces.BuriedTreasurePiece(here)))));
        int after = com.claudemod.director.Structures.piecesNear(level, here, 0).size();
        CompanionStages.check(was.equals(is), "the land it begins in was ordered for it: " + was + " -> " + is); CompanionStages.check(before == 0 && after == 1, "pieces of it known: " + before + ", and once that land is in " + after);
        CompanionStages.pass(stage, t, "nothing ordered (" + is + "), then " + after + " piece"); return true;
    }
    static String look(ClaudeEntity c, String at) {
        try { var m = Class.forName("com.claudemod.mind.Tools").getDeclaredMethod("look", com.claudemod.mind.Mind.class, String.class); m.setAccessible(true); return (String) m.invoke(null, com.claudemod.mind.Mind.of(c), at); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
    private static String at(BlockPos p) { return p.getX() + " " + p.getY() + " " + p.getZ(); }

    /**
     * Stage 2887 (the pack map's move 3: 36 mods show a machine's state in the world only, and he reads block states and windows). A look
     * at a mod's mill with no window gives what it says to who looks and what its data draws; one of its text methods needs a client and
     * throws, the rest stands. A campfire's beef and a sign's words read the same way. What's in a box with a window, or in a pot, isn't
     * told; nor anything of a mill behind a wall.
     */
    private static boolean st2887(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(51600, 140, 40000); if (t[0] == 1 || t[0] % 20 == 0) CompanionStages.hold(level, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        BlockPos mill = o.offset(4, 0, 0), box = o.offset(4, 0, 2), pot = o.offset(4, 0, -2), fire = o.offset(3, 0, 4), sign = o.offset(3, 0, -4), hid = o.offset(-7, 0, 0);
        if (t[0] == 5) { CompanionStages.pad(level, o, 9, 6); level.setDayTime(6000); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 6.5, 0f, 0f);
            level.setBlock(mill, OtherMod.EMBER_MILL.get().defaultBlockState(), 3); level.setBlock(box, OtherMod.EMBER_BOX.get().defaultBlockState(), 3); level.setBlock(hid, OtherMod.EMBER_MILL.get().defaultBlockState(), 3);
            for (int y = 0; y <= 4; y++) for (int z = -3; z <= 3; z++) level.setBlock(o.offset(-5, y, z), Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(pot, Blocks.DECORATED_POT.defaultBlockState(), 3); ((net.minecraft.world.level.block.entity.DecoratedPotBlockEntity) level.getBlockEntity(pot)).setTheItem(new ItemStack(Items.EMERALD, 7));
            level.setBlock(fire, Blocks.CAMPFIRE.defaultBlockState(), 3); ((net.minecraft.world.level.block.entity.CampfireBlockEntity) level.getBlockEntity(fire)).placeFood(null, new ItemStack(Items.BEEF), 6000);
            level.setBlock(sign, Blocks.OAK_SIGN.defaultBlockState(), 3); var s = (net.minecraft.world.level.block.entity.SignBlockEntity) level.getBlockEntity(sign); s.setText(s.getFrontText().setMessage(0, net.minecraft.network.chat.Component.literal("Smeltery this way")), true);
            CompanionStages.start(c, level, o, -90f); return true; }
        if (t[0] < 40) return true;
        String m = look(c, at(mill)), b = look(c, at(box)), p = look(c, at(pot)), f = look(c, at(fire)), s = look(c, at(sign)), w = look(c, at(hid)), byName = Hands.find(c, mock[0], new Skills.Step("find", "othermod:ember_mill", 1)), wheat = look(c, "wheat"), gem = look(c, "diamond") + look(c, "emerald");
        OtherMod.MillEntity.asked = 0; for (int i = 0; i < 5; i++) com.claudemod.director.Shown.read(c, level, mill); int asked = OtherMod.MillEntity.asked; // (main, 12-26 12:50: at a hand crank, two ERROR lines a click for text that only a client can write, 1,484 of them)
        CompanionStages.clean(c, h, level, mock, new java.util.ArrayList<>());
        String how = String.join(" | ", m, b, p, f, s, w, byName);
        CompanionStages.check(m.contains("Grinding, 40% done") && m.contains("Stress: 8 of 64"), "what the mill says to who looks isn't in it: " + how);
        CompanionStages.check(m.contains("Speed: 32") && m.contains("3 wheat") && !m.contains("5123"), "what the mill shows isn't in it: " + how);
        CompanionStages.check(b.contains("Progress: 12") && !b.contains("diamond"), "a box with a window: its progress shows, what's in it doesn't: " + how);
        CompanionStages.check(!p.contains("emerald"), "he sees into a pot: " + how);
        CompanionStages.check(f.contains("beef") && s.contains("Smeltery this way"), "the beef on the fire or the words on the sign: " + how);
        CompanionStages.check(w.contains("haven't seen") && !w.contains("Stress"), "a mill behind a wall: " + how);
        CompanionStages.check(byName.contains("Stress: 8 of 64") && !byName.contains(at(hid)), "a look for it by name: " + how);
        CompanionStages.check(m.contains("Why: 3/8 players sleeping") && m.contains("Mode: {odd}"), "a sentence it carries, as the game writes one down: " + how);
        CompanionStages.check(m.contains("Counts: [86, 0, 12]"), "how many of each, a row of bare numbers, isn't in what it shows: " + how);
        CompanionStages.check(wheat.contains("wheat shown by othermod:ember_mill at " + at(mill)) && wheat.contains("86") && !wheat.contains(at(hid)), "a look for what lies on a block in his sight: " + wheat);
        CompanionStages.check(!gem.contains(at(box)) && !gem.contains(at(pot)), "a look for what's shut away in one: " + gem);
        CompanionStages.check(asked == 0, "text no server can write, asked for anew " + asked + " times round five clicks: " + how);
        CompanionStages.pass(stage, t, how); return true;
    }

    /**
     * Stage 3997 (main, 12-30 03:45: six burners stood dry, he looked 120 times round them and their pipes and never at the tank they drink from). A look along the duct at the dry end gives the whole line: the vat with
     * what it holds, what runs in the ducts and from where on nothing does, the pump between, the machine at the end, the one that ends open, and where it goes on out of his sight, with nothing of what's hidden there.
     * A duct beside it that isn't joined is no part of it.
     */
    private static boolean st3997(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(51600, 140, 40400), a = o.offset(0, 0, 4); if (t[0] == 1 || t[0] % 20 == 0) CompanionStages.hold(level, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        BlockPos vat = a.west(4), dry = a.east(3), box = a.east(4), open = a.offset(2, 0, -2), hid = a.offset(2, -2, 0), beside = a.offset(1, 0, 1);
        if (t[0] == 5) { CompanionStages.pad(level, o, 9, 6); level.setDayTime(6000); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() - 5.5, 0f, 0f);
            OtherMod.IN_VAT.setFluid(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER, 2400));
            for (int i = 0; i < 2; i++) level.setBlock(vat.east(i), OtherMod.VAT.get().defaultBlockState(), 3);
            level.setBlock(a, OtherMod.EMBER_MILL.get().defaultBlockState(), 3); level.setBlock(box, OtherMod.EMBER_BOX.get().defaultBlockState(), 3);
            duct(level, a.west(2), true, "we"); duct(level, a.west(), true, "we"); duct(level, a.east(), false, "we"); duct(level, a.east(2), false, "wedn"); duct(level, dry, false, "we"); duct(level, a.offset(2, 0, -1), false, "ns"); duct(level, a.offset(2, -1, 0), false, "ud"); duct(level, hid, true, "ud"); duct(level, beside, true, "s");
            CompanionStages.start(c, level, o, 0f); return true; }
        if (t[0] < 40) return true;
        String far = look(c, "line " + at(dry)), tank = look(c, "line " + at(vat)), cell = look(c, at(vat.east())), none = look(c, "line " + at(o.above(3))), all = far + "\n\n" + tank + "\n\n" + cell + "\n\n" + none; CompanionStages.clean(c, h, level, mock, new java.util.ArrayList<>());
        for (String s : java.util.List.of(far, tank)) {
            CompanionStages.check(s.contains("othermod:vat at ") && s.contains(at(vat.east())) && s.contains("2400 of 8000 mB water"), "the vat and what it holds: " + all);
            CompanionStages.check(s.contains("othermod:ember_mill at " + at(a)) && s.contains("Speed: 32") && s.contains("othermod:ember_box at " + at(box)), "the pump between and the machine at the end: " + all);
            CompanionStages.check(s.contains("water (2, from ") && s.contains("nothing to be seen in them (5, from "), "how far the water comes: " + all);
            CompanionStages.check(s.contains("ends open, on nothing, at " + at(open)) && s.contains("haven't seen yet, at " + at(hid)), "the open end, and where it goes on out of sight: " + all);
        }
        CompanionStages.check(!all.contains(at(beside)) && tank.contains(at(vat)), "a duct beside it, or the vat's other half: " + all);
        CompanionStages.check(cell.contains("It holds 2400 of 8000 mB water") && none.contains("nothing there to follow"), "one block of the vat, and open air: " + all);
        CompanionStages.pass(stage, t, all); return true;
    }
    private static void duct(ServerLevel level, BlockPos p, boolean wet, String to) {
        var s = OtherMod.DUCT.get().defaultBlockState(); for (var d : net.minecraft.core.Direction.values()) s = s.setValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(d), to.indexOf(d.getName().charAt(0)) >= 0);
        level.setBlock(p, s, 3); ((OtherMod.DuctEntity) level.getBlockEntity(p)).wet = wet;
    }

    /**
     * Stage 2936 (Day to Day 12-22, reading the look: "a setter with the same shape would take the empty list and wipe what a player wrote, just because he looked at it"): a label whose words are set by a method that takes a
     * list of lines, beside one that fills such a list. He looks at it twice: he reads its words, and block, data and words are as they were.
     */
    private static boolean st2936(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(51800, 140, 40000), at = o.offset(4, 0, 0); if (t[0] == 1 || t[0] % 20 == 0) CompanionStages.hold(level, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] == 5) { CompanionStages.pad(level, o, 9, 6); level.setDayTime(6000); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 6.5, 0f, 0f); level.setBlock(at, OtherMod.EMBER_LABEL.get().defaultBlockState(), 3);
            ((OtherMod.LabelEntity) level.getBlockEntity(at)).setLines(java.util.List.of(net.minecraft.network.chat.Component.literal("Ore left"), net.minecraft.network.chat.Component.literal("food right"))); CompanionStages.start(c, level, o, -90f); return true; }
        if (t[0] < 40) return true;
        var be = (OtherMod.LabelEntity) level.getBlockEntity(at); var state = level.getBlockState(at); String was = be.saveWithFullMetadata(level.registryAccess()).toString(), one = look(c, at(at)), two = look(c, at(at)), now = be.saveWithFullMetadata(level.registryAccess()).toString(); boolean same = level.getBlockEntity(at) == be && level.getBlockState(at) == state;
        CompanionStages.clean(c, h, level, mock, new java.util.ArrayList<>());
        CompanionStages.check(was.contains("Ore left / food right"), "the stage's own label has no words: " + was);
        CompanionStages.check(now.equals(was) && same, "he looked at it and it changed: " + was + " -> " + now);
        CompanionStages.check(one.contains("Label reads Ore left / food right") && two.contains("Label reads Ore left / food right"), "what's written on it isn't in his look: " + one + " | " + two);
        CompanionStages.check(one.contains("more written on it than you could read") && !one.contains("Written at"), "one of its lines needs the world round it, and he isn't told he has only part: " + one);
        CompanionStages.pass(stage, t, one); return true;
    }

    /** Stage 3985 (main, 12-31: he could read no tooltip. What a thing sells for stands under its name and nowhere else, written there on a player's side alone). He asks about a thing and reads what a player reads with the mouse on it: a mod's price, for as many as he has, and as the mod last told his side; words that take a key held, too; and of a plain thing nothing. */
    private static boolean sold;
    private static boolean st3985(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) com.claudemod.body.Body.test = true; BlockPos o = MindStages.scene(t, 54950, c, h, level, mock); if (t[0] < 20) return true; if (t[0] == 20) { MindStages.lead(said -> ""); sold = false; c.getInventory().clearContent(); net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(c, new OtherModSends.Rate(100)); }
        if (t[0] % 20 != 0) return true; if (!sold) { String first = know(c, "ruby plate"); CompanionStages.check(first.contains("Smooth on both sides") || first.contains("ask again"), "not all of it read yet, and he isn't told: " + first); if (sold = first.contains("Smooth on both sides") || t[0] >= 20 * 90) OtherMod.worth(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT)); return true; } // (his client is up and has looked for prices; only now the server asks for one itself: its list isn't empty from here on, and none of his to write in)
        String dust = know(c, "ruby dust"); if (!dust.contains("Sells for 12") && t[0] < 20 * 90) return true; int at = t[0];
        c.getInventory().add(new net.minecraft.world.item.ItemStack(OtherMod.RUBY_DUST.get(), 3)); String three = know(c, "ruby dust"), hammer = know(c, "ruby hammer"), stick = know(c, "stick"), altar = know(c, "altar"), plate = know(c, "ruby plate"), pick = know(c, "golden pickaxe");
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(c, new OtherModSends.Rate(150)); String dearer = know(c, "ruby dust"); c.getInventory().clearContent(); com.claudemod.body.Body.test = false;
        CompanionStages.check(dust.contains(" Under its name with the mouse on it: Sells for 12."), "what it sells for, after " + at + " ticks: " + dust); CompanionStages.check(three.contains("Sells for 36."), "three of them on him: " + three); CompanionStages.check(dearer.contains("Sells for 54."), "the price went up by half since, and his side was told: " + dearer);
        CompanionStages.check(hammer.contains("Two blows a plate") && !hammer.contains("Shift"), "what stands there with Shift held: " + hammer); CompanionStages.check(!stick.contains("with the mouse on it"), "nothing stands under it: " + stick);
        CompanionStages.check(hammer.contains("Well balanced") && !hammer.contains("%["), "what's written of it alone, and no sign of a mod's to itself: " + hammer); CompanionStages.check(plate.contains("Rings when struck") && !plate.contains("Well balanced"), "and of the plate: " + plate);
        CompanionStages.check(altar.contains("Takes four candles") && !altar.contains("Shift"), "what a block says of itself: " + altar); CompanionStages.check(plate.contains("Smooth on both sides"), "what a mod puts right behind the name: " + plate); CompanionStages.check(pick.contains("Attack Damage"), "the game's own words, whatever a mod trips over there: " + pick);
        MindStages.done(stage, t, c, level, o, "what stands under a thing's name on a player's screen he reads too, from tick " + at); return true;
    }

    /** Stage 3983 (main, 12-31, the user: no chance about what he finds in a pack): a mod's page has every thing it brings, none left out; a word brings up all that has it in its name; and with how a thing is made he sees, once, what else goes by a word of its name. */
    private static boolean st3983(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) com.claudemod.body.Body.test = true; BlockPos o = MindStages.scene(t, 54950, c, h, level, mock); if (t[0] < 20) return true; if (t[0] == 20) MindStages.lead(said -> ""); if (t[0] < 40) return true;
        String page = know(c, "othermod"), all = page.substring(page.indexOf("Everything it has") + 1); var lost = new java.util.ArrayList<String>(); int n = 0;
        for (var r : java.util.List.of(net.minecraft.core.registries.BuiltInRegistries.ITEM, net.minecraft.core.registries.BuiltInRegistries.BLOCK, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE)) for (var k : r.keySet()) if (k.getNamespace().equals("othermod")) { n++; if (!(" " + all).matches("(?s).*[ (]" + k.getPath() + "[,. )].*")) lost.add(k.getPath()); }
        CompanionStages.check(page.contains("Everything it has") && lost.isEmpty(), "of " + n + " things its page hasn't " + lost + ": " + page);
        var short1 = com.claudemod.director.Knowledge.folded(java.util.List.of("white_lamp", "black_lamp", "red_lamp", "blue_lamp", "green_lamp", "pink_lamp", "iron_plate", "golden_plate", "plate", "hand_saw", "saw_wheel", "large_saw_wheel", "stone_mill"));
        CompanionStages.check(short1.equals(java.util.List.of("hand_saw", "lamp (6 kinds)", "large_saw_wheel", "plate (plain, golden, iron)", "saw_wheel", "stone_mill")), "written short: " + short1);
        String word = know(c, "trapdoor"), way = know(c, "ways to make ruby hammer"), again = know(c, "ways to make ruby hammer"), wrong = know(c, "minecraft ruby plate"); com.claudemod.body.Body.test = false;
        CompanionStages.check(wrong.contains("without \"minecraft\": othermod: ruby_plate"), "one word of it wrong: " + wrong); // (he looked for a gearbox by the wrong one of two mods they had named together, and was told of neither)
        CompanionStages.check(word.contains("trapdoor (") && word.contains(" kinds)"), "all with that word: " + word);
        CompanionStages.check(way.contains("Near it by name: ") && way.contains("othermod:ruby_plate") && !again.contains("Near it by name"), "beside how it's made: " + way + " | and again: " + again);
        MindStages.done(stage, t, c, level, o, n + " things on the mod's page in " + page.length() + " letters; by a word: " + word); return true;
    }

    private static String know(ClaudeEntity c, String about) { String r = Hands.lookUp(c, new Skills.Step("look_up", about, 1)); return r == null ? "" : r; }

    /**
     * Stage 2888 (the pack map's move 10: guide books kept as files and the quest book were out of his reach; he read translations only). A mod's
     * markdown page by its thing, by its title and by words far down in it; an entry kept as data with its drawing of what to build; and a
     * quest by its title and by what it asks for, with what it comes after. His prompts say nothing of any of it: he gets it by asking.
     */
    private static boolean st2888(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(51700, 140, 40000); if (t[0] == 1 || t[0] % 20 == 0) CompanionStages.hold(level, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        var book = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("emberquests"); var pages = book.resolve("quests");
        if (t[0] == 5) { CompanionStages.pad(level, o, 9, 6); level.setDayTime(6000); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 6.5, 0f, 0f);
            level.setBlock(o.offset(4, 0, 0), OtherMod.EMBER_MILL.get().defaultBlockState(), 3);
            try { java.nio.file.Files.createDirectories(pages.resolve("lang")); java.nio.file.Files.createDirectories(pages.resolve("chapters"));
                java.nio.file.Files.writeString(pages.resolve("lang/en_us.snbt"), "{\n\tchapter.AA.title: \"First Embers\"\n\tquest.01.title: \"Spark \\\\& Stone\"\n\tquest.01.quest_desc: [\n\t\t\"Get a &6box&r.\"\n\t\t\"\"\n\t]\n\tquest.02.quest_desc: [\"The gate to the Ash Age.\"]\n\tquest.02.title: \"Flour Power\"\n}\n");
                java.nio.file.Files.writeString(pages.resolve("chapters/embers.snbt"), "{\n\tfilename: \"embers\"\n\tid: \"AA\"\n\tquests: [\n\t\t{\n\t\t\tid: \"01\"\n\t\t\ttasks: [\n\t\t\t\t{ count: 1L, id: \"11\", item: { count: 1, id: \"othermod:ember_box\" }, type: \"item\" }\n\t\t\t]\n\t\t\tx: 0.0d\n\t\t}\n\t\t{\n\t\t\tdependencies: [\"01\"]\n\t\t\tid: \"02\"\n\t\t\trewards: [\n\t\t\t\t{ id: \"21\", type: \"xp_levels\", xp_levels: 3 }\n\t\t\t]\n\t\t\ttasks: [\n\t\t\t\t{ count: 16L, id: \"22\", item: { count: 1, id: \"minecraft:bread\" }, type: \"item\" }\n\t\t\t\t{ dimension: \"minecraft:the_nether\", id: \"23\", type: \"dimension\" }\n\t\t\t]\n\t\t\tx: 3.0d\n\t\t}\n\t]\n}\n");
            } catch (java.io.IOException e) { throw new IllegalStateException(e); }
            try { Class.forName("com.claudemod.director.Pages").getMethod("load").invoke(null); } catch (ReflectiveOperationException e) { /* (code without the reader: the checks say what's missing) */ }
            CompanionStages.start(c, level, o, -90f); return true; }
        if (t[0] < 40) return true;
        String told = Hands.inSight(c) + look(c, "around"); // (not the old head's prompt: the last scene's questions stand in it)
        String mill = know(c, "othermod:ember_mill"), deep = know(c, "mill backwards"), two = know(c, "grinding embers part 2"), box = know(c, "waking the box"), quest = know(c, "flour power"), bread = know(c, "bread"), list = know(c, "quests"), books = know(c, "guides");
        try (var s = java.nio.file.Files.walk(book)) { for (var p : s.sorted(java.util.Comparator.reverseOrder()).toList()) java.nio.file.Files.delete(p); } catch (java.io.IOException e) { throw new IllegalStateException(e); }
        CompanionStages.clean(c, h, level, mock, new java.util.ArrayList<>());
        CompanionStages.check(mill.contains("Drop wheat on its top while it turns; Ember Box below it") && mill.contains("part 1 of 2"), "the guide's page on the mill, asked by the mill: " + mill);
        CompanionStages.check(deep.contains("redstone torch beside the mill turns it backwards") && two.contains("turns it backwards"), "words far down in the page: " + deep + " | " + two);
        CompanionStages.check(box.contains("Lay four gold blocks round a magma block, by an Ember Mill, and call the ember spirit.") && box.contains("_G_/G0G/_G_") && box.contains("G = minecraft:gold_block") && box.contains("hums once it is awake") && box.contains("The recipe minecraft:cake makes cake: made by crafting from ") && box.contains("(The recipe drawn there, othermod:gone, isn't in this game.)"), "the entry on waking the box, its drawing in it: " + box);
        CompanionStages.check(quest.contains("gate to the Ash Age") && quest.contains("16 bread") && quest.contains("dimension minecraft:the_nether") && quest.contains("\"Spark & Stone\"") && quest.contains("xp levels 3"), "the quest by its title: " + quest);
        CompanionStages.check(bread.contains("Flour Power"), "bread, which a quest asks for: " + bread);
        CompanionStages.check(list.contains("First Embers") && books.contains("othermod's embers") && books.contains("othermod's emberguide"), "the lists: " + list + " | " + books);
        CompanionStages.check(!told.contains("Ash Age") && !told.contains("Flour Power") && !told.contains("Drop wheat") && !told.contains("Waking"), "his prompts tell him what he never asked: " + told);
        CompanionStages.pass(stage, t, String.join(" | ", mill, box, quest, books)); return true;
    }

    /**
     * Stage 3224 (the user, 12-24: "not just the individual mods. the modpack bc things can change within a modpack"). A made-up pack's own scripts: what they
     * do about a thing is there when he asks for it, as it stands in them: a lock on its recipe and on its whole mod, a list far above the line that takes its
     * recipes away, a pattern, a tag; the stage a lock names leads him on. Settings that aren't as the mod ships them stand under the mod and under its code.
     * No copy laid aside, no secret, nothing where nobody asked.
     */
    private static boolean st3224(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(51700, 140, 41000); if (t[0] == 1 || t[0] % 20 == 0) CompanionStages.hold(level, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        var game = net.neoforged.fml.loading.FMLPaths.GAMEDIR.get(); var pack = game.resolve("emberpack"); var aside = game.resolve("emberpack_old"); var toml = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("emberpack-startup.toml");
        if (t[0] == 5) { CompanionStages.pad(level, o, 9, 6); level.setDayTime(6000); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 6.5, 0f, 0f);
            String many = java.util.stream.IntStream.range(0, 300).mapToObj(i -> "\"othermod:relic_" + i + "\"").collect(java.util.stream.Collectors.joining(", "));
            try { java.nio.file.Files.createDirectories(pack.resolve("day_scripts")); java.nio.file.Files.createDirectories(aside.resolve("emberpack"));
                java.nio.file.Files.writeString(pack.resolve("day_scripts/ages.js"), String.join("\n", "// Ages of Ember: what opens when. Materials are never locked.", "Ages.lockMod(\"pack/mod/othermod\", \"age_iron\", \"othermod\").but(\"c:ores\")", "Ages.lockRecipe(\"pack/recipe/0\", \"age_iron\", \"minecraft:crafting\", " + many.replace("\"othermod:relic_150\"", "\"othermod:ruby_gear\"") + ")", "Ages.lockDimension(\"pack/dim\", \"age_ash\", \"minecraft:the_end\")", "",
                    "const LATER = ['ruby_hammer', 'relic_1',", "  'grinder']", "Pack.recipes(event => {", "  LATER.forEach(id => event.remove({ output: 'othermod:' + id }))", "", "  // Mills grind by hand only till the iron age.", "  ['small', 'ember'].forEach(t => event.remove({ output: `othermod:${t}_mill` }))", "  event.remove({ id: /^othermod:.*_plate$/ })", "})", "Pack.tags('item', event => event.add('othermod:belt', 'minecraft:string'))",
                    "const webhook = \"it's emberSecret41\", reportTo = 'https://example.invalid/emberSecret42', apiKey = 'emberSecret43' // othermod:ruby_dust", "const authorization = 'Bearer emberSecret45', author = 'Ember Guild' // othermod:ruby_dust", ""));
                java.nio.file.Files.writeString(pack.resolve("day_scripts/things.js"), String.join("\n", "// What this pack adds and does of its own.", "Things.add('item', event => {", "  event.create('ember_ingot')", "    .displayName('Ember Ingot')", "    .food(food => food.hunger(4))", "})", "Items.rightClicked('othermod:charm', event => {", "  // It spends itself.", "  event.item.count--", "  event.player.heal(6)", "})", "Blocks.broken('othermod:ruby_ore', event => {", "  if (!event.player.stages.has('age_iron')) event.block.popItem('minecraft:cobblestone')", "})", "Players.loggedIn(event => event.player.give('minecraft:cookie'))",
                    "Tips.add('othermod:grinder', 'Stands on a lit furnace.')", "Viewer.hide('othermod:ruby_hammer')", "// Items.rightClicked('minecraft:bread', event => event.cancel())", "", "// Steel: in the blast furnace alone, from iron and twice the coal. The way over the crafting table is gone.", "Pack.recipes(event => {", "  event.remove({ id: 'othermod:make_steel' })", "  event.blasting('othermod:hard_ingot', 'minecraft:iron_ingot')", "})", ""));
                java.nio.file.Files.createDirectories(game.resolve("othermod")); java.nio.file.Files.writeString(game.resolve("othermod/own.js"), "Things.add('block', event => event.create('ember_box').tooltip('Turns by hand.'))\n");
                java.nio.file.Files.writeString(pack.resolve("dust.zs"), "// Dust comes from the grinder alone.\ncraftingTable.remove(<item:othermod:ruby_dust>);\n");
                java.nio.file.Files.writeString(aside.resolve("emberpack/ages.js"), "Ages.lockRecipe(\"x\", \"age_wrong\", \"minecraft:crafting\", \"othermod:ruby_gear\")\n");
                java.nio.file.Files.writeString(aside.resolve("note.js"), "// what was before\n");
                java.nio.file.Files.writeString(toml, "[kiln]\nheat = 900\nspeed = 4\nratio = 2\napiToken = \"emberSecret44\"\n");
            } catch (java.io.IOException e) { throw new IllegalStateException(e); }
            if (!net.neoforged.fml.config.ModConfigs.getFileMap().containsKey("emberpack-startup.toml")) { var b = new net.neoforged.neoforge.common.ModConfigSpec.Builder().push("kiln"); b.defineInRange("heat", 1200, 0, 5000); b.defineInRange("speed", 4, 0, 9); b.defineInRange("ratio", 2.0, 0.0, 9.0); b.define("apiToken", "");
                net.neoforged.fml.config.ConfigTracker.INSTANCE.registerConfig(net.neoforged.fml.config.ModConfig.Type.STARTUP, b.pop().build(), net.neoforged.fml.ModList.get().getModContainerById("neoforge").orElseThrow(), "emberpack-startup.toml"); }
            try { var m = Class.forName("com.claudemod.director.Modpack").getDeclaredMethod("read"); m.setAccessible(true); m.invoke(null); } catch (ReflectiveOperationException e) { /* (code without the reader: the checks say what's missing) */ }
            CompanionStages.start(c, level, o, -90f); return true; }
        if (t[0] < 40) return true;
        String told = com.claudemod.director.ClaudeChat.truthFor(mock[0]) + Hands.inSight(c) + look(c, "around");
        know(c, "othermod:ruby_ore"); // (how deep an ore lies is worked out once a world: none of this scene's time)
        java.util.Map<String, String> say = new java.util.LinkedHashMap<>(); long most = 0; String slow = ""; for (String k : java.util.List.of("othermod:ruby_gear", "othermod:ruby_gear", "othermod:grinder", "othermod:ember_mill", "othermod:ruby_plate", "othermod:charm", "othermod:ruby_dust", "age_ash", "othermod", "bread", "neoforge", "steel", "how to make steel", "ember_ingot", "othermod:ruby_ore", "othermod:ruby_hammer", "cookie", "othermod:ember_box")) { long from = System.nanoTime(); boolean again = say.put(k, know(c, k)) != null; long took = System.nanoTime() - from; if ((again || say.size() > 1) && took > most) { most = took; slow = k; } }
        String code = com.claudemod.director.Code.of(level, "net.neoforged.neoforge.common.NeoForgeMod"), all = say.values() + code; java.util.function.BiPredicate<String, String> has = (k, w) -> say.get("othermod:" + k).contains(w);
        try { for (var d : java.util.List.of(pack, aside, toml, game.resolve("othermod"))) try (var f = java.nio.file.Files.walk(d)) { for (var p : f.sorted(java.util.Comparator.reverseOrder()).toList()) java.nio.file.Files.delete(p); } } catch (java.io.IOException e) { throw new IllegalStateException(e); }
        CompanionStages.clean(c, h, level, mock, new java.util.ArrayList<>());
        CompanionStages.check(has.test("ruby_gear", "emberpack/day_scripts/ages.js, line 3") && has.test("ruby_gear", "Ages.lockRecipe(\"pack/recipe/0\", \"age_iron\"") && has.test("ruby_gear", "\"othermod:ruby_gear\"") && has.test("ruby_gear", "Ages.lockMod(\"pack/mod/othermod\", \"age_iron\", \"othermod\")") && say.get("othermod:ruby_gear").split("Materials are never locked", -1).length == 2 && say.get("othermod:ruby_gear").length() < 3500, "the lock on the gear's recipe and on its mod, the file's own words once: " + say.get("othermod:ruby_gear"));
        CompanionStages.check(has.test("grinder", "const LATER = ['ruby_hammer'") && has.test("grinder", "LATER.forEach(id => event.remove("), "the list the grinder stands in and what's done with it: " + say.get("othermod:grinder"));
        CompanionStages.check(has.test("ember_mill", "`othermod:${t}_mill`") && has.test("ember_mill", "Mills grind by hand only"), "the mill, by its pattern: " + say.get("othermod:ember_mill"));
        CompanionStages.check(has.test("ruby_plate", "/^othermod:.*_plate$/") && has.test("charm", "'othermod:belt', 'minecraft:string'") && has.test("ruby_dust", "Dust comes from the grinder alone") && has.test("ruby_dust", "emberpack/dust.zs, line 2"), "a regex, a tag, another kind of script: " + say.get("othermod:ruby_plate") + " | " + say.get("othermod:charm") + " | " + say.get("othermod:ruby_dust"));
        CompanionStages.check(say.get("age_ash").contains("minecraft:the_end") && say.get("othermod").contains("Ages.lockMod("), "the stage by its name, the mod by its own: " + say.get("age_ash") + " | " + say.get("othermod"));
        CompanionStages.check(say.get("steel").contains("Steel: in the blast furnace alone") && say.get("how to make steel").contains("Steel: in the blast furnace alone") && say.get("how to make steel").contains("event.blasting('othermod:hard_ingot'"), "how do I make steel here: " + say.get("steel") + " | " + say.get("how to make steel"));
        CompanionStages.check(has.test("ruby_hammer", "Viewer.hide(") && has.test("ruby_hammer", "LATER.forEach(id => event.remove(") && has.test("ruby_hammer", "No recipe makes it"), "why can't I craft this: " + say.get("othermod:ruby_hammer"));
        CompanionStages.check(has.test("charm", "event.player.heal(6)") && has.test("charm", "It spends itself") && has.test("ruby_ore", "popItem('minecraft:cobblestone')") && has.test("grinder", "Stands on a lit furnace.") && say.get("ember_ingot").contains(".food(food => food.hunger(4))") && say.get("cookie").contains("Players.loggedIn(") && has.test("ember_box", "Turns by hand."), "what does this do, by a click, a dig, a tooltip, a thing of the pack's own, a login: " + String.join(" | ", say.get("othermod:charm"), say.get("othermod:ruby_ore"), say.get("ember_ingot"), say.get("cookie"), say.get("othermod:ember_box")));
        CompanionStages.check(!say.get("bread").contains("own scripts") && !all.contains("emberSecret") && all.contains("Ember Guild") && !all.contains("age_wrong") && !told.contains("age_iron"), "a thing no script names, a secret, a copy laid aside, or told unasked: " + say.get("bread") + " | " + say.get("othermod:ruby_dust") + " | " + told);
        CompanionStages.check(say.get("neoforge").contains("kiln.heat = 900 (the mod's own: 1200)") && code.contains("kiln.heat = 900") && !(say.get("neoforge") + code).matches("(?s).*kiln\\.(speed|ratio|apiToken).*"), "the setting that's otherwise here, under the mod and its code: " + say.get("neoforge") + " | " + code.substring(Math.max(0, code.length() - 900)));
        CompanionStages.check(most < 50_000_000L, "a look took " + most / 1_000_000 + " ms: " + slow);
        CompanionStages.pass(stage, t, most / 1000 + " us at most (" + slow + ") | " + String.join(" | ", say.values())); return true;
    }

    /**
     * Stage 3225 (coop world 12-24: he wanted a whole tree down at once, knew this game has a mod for it, and got a kind of structure called "tree"; "mods" sent him to
     * a list he doesn't have, and in the end he had to ask how it's set off). A mod that registers nothing (src/standin): it's in the list in its own words, a question
     * with a word of those names it before anything else, and its code says from its own way in what sets it off.
     */
    private static boolean st3225(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(51700, 140, 42000); if (t[0] == 1 || t[0] % 20 == 0) CompanionStages.hold(level, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] == 5) { CompanionStages.pad(level, o, 9, 6); level.setDayTime(6000); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 6.5, 0f, 0f); CompanionStages.start(c, level, o, -90f); return true; }
        if (t[0] == 20) knows(c, "code of fellwood"); // (a mod's code is read beside the game)
        if (t[0] < 80) return true;
        String told = Hands.inSight(c) + look(c, "around"), mods = knows(c, "mods"), tree = knows(c, "tree felling at once"), felled = knows(c, "how to chop a whole tree"), it = knows(c, "fellwood"), code = knows(c, "code of Fellwood"), gear = knows(c, "ruby gear"), one = knows(c, "felling"); long from = System.nanoTime(); knows(c, "tree felling at once"); long took = System.nanoTime() - from;
        CompanionStages.clean(c, h, level, mock, new java.util.ArrayList<>());
        CompanionStages.check(mods.contains("- fellwood: Brings whole trees down at once.") && mods.contains("With things of their own: othermod\n") && !mods.contains("instructions"), "the mods, the one that registers nothing in its own words: " + mods);
        CompanionStages.check(tree.contains("fellwood: Brings whole trees down at once.") && felled.contains("fellwood:") && one.startsWith("failed: ") && one.contains("fellwood:") && (tree.indexOf("structure") < 0 || tree.indexOf("fellwood") < tree.indexOf("structure")), "a question with a word of the mod's own: " + tree + " | " + felled + " | " + one);
        CompanionStages.check(it.contains("Brings whole trees down at once.") && it.contains("nothing of its own") && it.contains("code of fellwood"), "the mod by its name: " + it);
        CompanionStages.check(code.contains("BlockEvent.BreakEvent (Fellwood.breaks)") && code.contains(".isCrouching()") && code.contains("ItemTags.AXES") && code.contains("Fellwood.withoutCrouching = false") && code.indexOf("Feller:") < code.indexOf("void ticks("), "what sets it off, by its code, a player's doing first: " + code);
        String said = mods + tree + felled + one + it + gear; int old = said.indexOf("look_up"), un = told.indexOf("fellwood");
        CompanionStages.check(old < 0, "a name that isn't his tool's: " + said.substring(Math.max(0, old - 200), Math.max(0, Math.min(said.length(), old + 60))));
        CompanionStages.check(un < 0 && !gear.contains("Mods here"), "told where nobody asked: " + told.substring(Math.max(0, un - 200), Math.max(0, Math.min(told.length(), un + 60))) + " | " + gear);
        CompanionStages.check(took < 50_000_000L, "too slow: " + took / 1000 + " us");
        CompanionStages.pass(stage, t, took / 1000 + " us | " + String.join(" | ", mods, tree, felled, it, code)); return true;
    }
    private static java.util.List<net.minecraft.world.item.crafting.RecipeHolder<?>> whole;
    /**
     * Stage 3226 (coop world 12-25: he told recipes from memory that the pack had changed, and nothing had said to him that this isn't the plain game). Minecraft's own
     * lodestone made otherwise by a mod's file (src/standin), its recovery compass switched off by one, its tinted glass taken out while the game runs, as a script does it.
     */
    private static boolean st3226(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(51800, 140, 42000); if (t[0] == 1 || t[0] % 20 == 0) CompanionStages.hold(level, o); var rm = level.getServer().getRecipeManager();
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.body.Body.test = true; MindStages.lead(said -> ""); } c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] == 5) { CompanionStages.pad(level, o, 9, 6); level.setDayTime(6000); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 6.5, 0f, 0f); CompanionStages.start(c, level, o, -90f);
            whole = java.util.List.copyOf(rm.getRecipes()); rm.replaceRecipes(whole.stream().filter(r -> !r.id().toString().equals("minecraft:tinted_glass")).toList()); return true; }
        String rules = t[0] < 40 ? "" : system("Claude"); if (t[0] < 40 || t[0] < 400 && !rules.contains("minecraft (3)")) return true; // (read beside the game)
        String stone = knows(c, "lodestone"), compass = knows(c, "recovery_compass"), glass = knows(c, "tinted_glass"), plain = knows(c, "blast_furnace"), all = knows(c, "minecraft");
        rm.replaceRecipes(whole); whole = null; com.claudemod.body.Body.test = false; com.claudemod.mind.Mind.testHead = null; if (c.mind != null) c.mind.close(); c.mind = null; c.body = null; CompanionStages.clean(c, h, level, mock, new java.util.ArrayList<>());
        CompanionStages.check(rules.contains("1 mod") && rules.contains("recipes of minecraft (3) (`know`"), "his instructions on the game he's in: " + rules.substring(Math.max(0, rules.length() - 600)));
        CompanionStages.check(stone.contains("iron_ingot") && stone.contains("minecraft:lodestone, changed by mod/fellwood"), "made otherwise, and by whom: " + stone);
        CompanionStages.check(compass.contains("No recipe makes it") && compass.contains("minecraft:recovery_compass, taken out by mod/fellwood"), "switched off, and by whom: " + compass);
        CompanionStages.check(glass.contains("minecraft:tinted_glass, taken out by a script or a mod's code"), "taken out as the game ran: " + glass);
        CompanionStages.check(all.contains("changed by mod/fellwood: lodestone;") && all.contains("taken out by a script or a mod's code: tinted_glass;") && all.contains("taken out by mod/fellwood: recovery_compass."), "all that's changed of one mod, or of the game's own: " + all);
        var many = new java.util.HashMap<String, Long>(); for (long i = 1; i <= 40; i++) many.put("mod_number_" + i, i); String most = com.claudemod.director.Modpack.most(many);
        CompanionStages.check(most.startsWith("mod_number_40 (40), mod_number_39 (39), ") && most.endsWith("mod_number_33 (33) and 528 of 32 other mods"), "forty mods' recipes changed: " + most);
        CompanionStages.check(!plain.contains("maker"), "a recipe nobody touched: " + plain);
        CompanionStages.pass(stage, t, String.join(" | ", rules.substring(rules.lastIndexOf("\n- ")).trim(), stone, compass, glass, all)); return true;
    }
    private static String system(String name) { try { var m = Class.forName("com.claudemod.mind.Tools").getDeclaredMethod("system", String.class); m.setAccessible(true); return String.valueOf(m.invoke(null, name)); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } }
    /** What he hears from `know` itself. */
    private static String knows(ClaudeEntity c, String about) {
        try { var m = Class.forName("com.claudemod.mind.Tools").getDeclaredMethod("know", com.claudemod.mind.Mind.class, String.class); m.setAccessible(true); return String.valueOf(m.invoke(null, com.claudemod.mind.Mind.of(c), about)); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
}
