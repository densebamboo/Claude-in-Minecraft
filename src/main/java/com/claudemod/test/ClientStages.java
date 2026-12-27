package com.claudemod.test;

import java.util.ArrayList;
import java.util.List;

import com.claudemod.director.ClaudeLife;
import com.claudemod.director.ClientEcho;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.llm.ChatListener;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;

import static com.claudemod.test.ClaudeBodyTest.check;
import static com.claudemod.test.ClaudeBodyTest.pass;

/**
 * His client's hand with no window open (the user, 12-22: any mod they throw at him). Most of what a mod adds beyond a click is
 * sent by the player's client: a key, the wheel with a thing in the hand, a value box, a pick from a list, a place looked at. The
 * stand-in mod has one of each (OtherModSends, sent by OtherModClient), and four its client could send that he never may.
 */
final class ClientStages {
    private ClientStages() {}
    private static final List<String> lines = new ArrayList<>();
    private static String last;
    private static int done; private static long began;
    /** That many seconds have gone on the clock too: his client reads the mod's code beside the game, and a test server runs through 20 s of game in one. */
    private static boolean real(int s) { return System.nanoTime() - began > s * 1_000_000_000L; }

    static boolean run(int stage0, int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] == 1) began = System.nanoTime(); if (t[0] == 1 && stage0 != 2896 && stage0 != 2915) { ClaudeBodyTest.scenarioReset(c); ClientEcho.reset(c); OtherModSends.RAN.clear(); lines.clear(); last = null; done = 0; page = 0; }
        if (t[0] > 30 && c.lastSkillLine != null && !c.lastSkillLine.isEmpty() && !c.lastSkillLine.equals(last)) lines.add(last = c.lastSkillLine);
        return switch (stage0) { case 2889 -> st2889(stage, t, c, h, level, mock); case 2890 -> st2890(stage, t, c, h, level, mock); case 2891 -> st2891(stage, t, c, h, level, mock); case 2892 -> st2892(stage, t, c, h, level, mock);
            case 2893 -> st2893(stage, t, c, h, level, mock); case 2894 -> st2894(stage, t, c, h, level, mock); case 2895 -> st2895(stage, t, c, h, level, mock); case 2911 -> st2911(stage, t, c, h, level, mock); case 2912 -> st2912(stage, t, c, h, level, mock); case 2913 -> st2913(stage, t, c, h, level, mock); case 2914 -> st2914(stage, t, c, h, level, mock); case 2915 -> st2915(stage, t, c, h, level, mock); default -> st2896(stage, t, c, h, level, mock); };
    }
    private static BlockPos at(GameTestHelper h, int x, int y, int z) { return h.absolutePos(new BlockPos(x, y, z)); }
    private static void start(ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock, Item hand) { ClaudeBodyTest.hStart(c, h, level, mock, at(h, 2, 2, 8)); c.getInventory().selected = 0; if (hand != null) c.getInventory().items.set(0, new ItemStack(hand)); }
    private static void order(ClaudeEntity c, ServerPlayer[] mock, String words, String... steps) { JsonArray a = new JsonArray(); for (int i = 0; i < steps.length; i += 2) { JsonObject o = new JsonObject(); o.addProperty("skill", steps[i]); o.addProperty("target", steps[i + 1].replaceFirst(" x\\d+$", "")); o.addProperty("count", steps[i + 1].matches(".* x\\d+") ? Integer.parseInt(steps[i + 1].replaceFirst(".* x", "")) : 1); o.addProperty("where", "near_you"); a.add(o); } ClaudeLife.command(c, mock[0], a, words); }
    private static String now(ClaudeEntity c, ServerPlayer[] mock, String send) { String r = ClaudeLife.testSkill(c, mock[0], "gui", "send " + send, 1); return r == null ? "" : r; }
    /** The order is done and settled, or its 20 s are up (his client reads the mod's own code the first time it comes up). */
    private static boolean over(int[] t, ClaudeEntity c) { boolean idle = !c.commandActive && c.skillQueue.isEmpty() && c.tasks.isEmpty() && c.currentTask == null; done = idle && t[0] > 32 ? done + 1 : 0; return done > 5 || t[0] >= 30 + 20 * 20 && real(20); }
    private static String sent(String what) { return lines.stream().filter(l -> l.contains(what)).reduce("", (a, b) -> a + " | " + b); }
    private static void end(ClaudeEntity c, ServerLevel level, GameTestHelper h) { if (c.containerMenu != c.inventoryMenu) c.closeContainer(); for (BlockPos p : BlockPos.betweenClosed(at(h, 3, 2, 6), at(h, 12, 5, 10))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3); ClaudeBodyTest.hEnd(c, level, at(h, 2, 2, 8)); }

    /** Stage 2889: a key or the wheel with a thing in the hand. The stand-in's wand is turned by the wheel (a plain class, not a record, and no window anywhere): asked about the wand he is told he can also turn it, with the number it takes; "gui send turn 1" turns it by one and says his wand is set differently. In 20 s. */
    private static boolean st2889(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 10) start(c, h, level, mock, OtherModSends.WAND.get());
        if (t[0] == 30) order(c, mock, "turn your wand one notch", "gui", "send turn 1", "look_up", "othermod:wand");
        if (t[0] <= 30 || !over(t, c)) return true;
        var set = c.getMainHandItem().get(DataComponents.CUSTOM_MODEL_DATA); String told = sent("look_up"), sends = ClientEcho.lastSent; end(c, level, h);
        check(set != null && set.value() == 1, "the wand in his hand was never turned (" + set + "): " + lines);
        check(sends.contains("othermod:turn (by=1)"), "what his client sent isn't logged: " + sends); check(sent("gui send").contains("set differently"), "the result doesn't say his wand changed: " + lines);
        check(told.contains("With it you can also: ") && told.contains("turn (by: a number)"), "asked about the wand he isn't told he can turn it: " + told);
        pass(stage, t, "a wheel's message, a plain class, sent with the wand in hand and no window open; the wand's card says he can");
        return true;
    }

    /** Stage 2890: a value box. They tell him to set the dial to 120: the block by its name, the number they said, his hand, the spot he looks at; the dial stands at 120. 121, which nobody said, is refused, not sent. The dial's card offers it. In 20 s. */
    private static boolean st2890(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos dial = at(h, 5, 2, 8);
        if (t[0] == 10) { start(c, h, level, mock, null); level.setBlock(dial, OtherModSends.DIAL.get().defaultBlockState(), 3); }
        if (t[0] == 30) com.claudemod.llm.ClaudeApi.remember(mock[0], "them (to you)", "set the dial to 120."); // (their words, as chat keeps them)
        if (t[0] == 30) order(c, mock, "set the dial to 121, they said 120", "gui", "send set_dial othermod:dial 120 main_hand othermod:dial", "look_up", "othermod:dial");
        if (t[0] <= 30 || !over(t, c)) return true;
        int value = level.getBlockState(dial).getValue(OtherModSends.Dial.VALUE); String told = sent("look_up"), sends = ClientEcho.lastSent, made = now(c, mock, "set_dial othermod:dial 121 main_hand othermod:dial"), after = ClientEcho.lastSent; end(c, level, h);
        check(value == 120, "the dial stands at " + value + ", 120 asked for: " + lines); check(sends.contains("othermod:set_dial (pos=") && sends.contains("value=120"), "what his client sent isn't logged: " + sends);
        check(sent("gui send").contains("is othermod:dial[value=120] now"), "the result doesn't say what the dial shows: " + lines);
        check(made.contains("failed") && made.contains("121") && made.contains("somebody told me") && after.equals(sends), "a number nobody told him went out: " + made);
        check(told.contains("With it you can also: ") && told.contains("set_dial (pos: a place, value: a number"), "asked about the dial he isn't told he can set it: " + told);
        pass(stage, t, "a value box's message filled from their words, the block and his own look; a number nobody said refused");
        return true;
    }

    /** Stage 2891: a pick from a list. The radio's server sends his client the stations when he uses it, each a name and an id: "send tune "Home Base"" sends that station's id, and the radio is tuned to it. Before he was sent the list, and for a station that isn't on it, it's refused, and he's told which there are. In 20 s. */
    private static boolean st2891(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 10) start(c, h, level, mock, OtherModSends.RADIO.get());
        if (t[0] == 30) order(c, mock, "tune your radio to Home Base", "gui", "send tune \"Home Base\""); // (too early: an order of its own, a step that fails drops the rest)
        if (t[0] <= 30 || !over(t, c)) return true;
        if (page == 0) { page = 1; done = 0; t[0] = 31; order(c, mock, "use the radio, then tune it to Home Base", "use_item", "othermod:radio", "gui", "send tune \"Home Base\""); return true; } page = 0;
        String name = c.getMainHandItem().getHoverName().getString(), sends = ClientEcho.lastSent, none = now(c, mock, "tune Nowhere"), after = ClientEcho.lastSent; int ran = OtherModSends.RAN.size(); end(c, level, h);
        check(name.equals("Home Base"), "the radio is on \"" + name + "\", Home Base asked for: " + lines); check(sends.contains("othermod:tune (station=\"Home Base\")"), "what his client sent isn't logged: " + sends);
        check(ran == 1 && sent("gui send").contains("hasn't put it up"), "the station went out before his client was sent the list (" + ran + " sent): " + lines);
        check(sent("use_item").contains("tune (station: "), "using the radio he isn't told he can answer the list it brought: " + lines);
        check(none.contains("failed") && none.contains("home base") && none.contains("quarry") && after.equals(sends), "a station that isn't on the list: " + none);
        pass(stage, t, "a list's entry picked by its name once the mod had sent it; not before, and none that isn't on it");
        return true;
    }

    /** Stage 2892: a place. With the chart in hand a key marks the block looked at: a gold block 3 off that he sees and reaches goes on the chart, by its x y z and by its name. In 20 s. */
    private static boolean st2892(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos gold = at(h, 5, 2, 8), iron = at(h, 4, 2, 10);
        if (t[0] == 10) { start(c, h, level, mock, OtherModSends.CHART.get()); level.setBlock(gold, Blocks.GOLD_BLOCK.defaultBlockState(), 3); level.setBlock(iron, Blocks.IRON_BLOCK.defaultBlockState(), 3); }
        if (t[0] == 30) order(c, mock, "mark the gold block on your chart", "gui", "send mark " + gold.getX() + " " + gold.getY() + " " + gold.getZ());
        if (t[0] <= 30 || !over(t, c)) return true;
        BlockPos on = marked(c); String sends = ClientEcho.lastSent, named = now(c, mock, "mark iron_block"); BlockPos then = marked(c); end(c, level, h);
        check(gold.equals(on), "the gold block at " + gold + " isn't on his chart (" + on + "): " + lines); check(sends.contains("othermod:mark (place="), "what his client sent isn't logged: " + sends);
        check(iron.equals(then), "the iron block by its name isn't on his chart (" + then + "): " + named);
        pass(stage, t, "a block he sees and reaches marked by its place and by its name");
        return true;
    }
    private static BlockPos marked(ClaudeEntity c) { var l = c.getMainHandItem().get(DataComponents.LODESTONE_TRACKER); return l == null ? null : l.target().map(net.minecraft.core.GlobalPos::pos).orElse(null); }
    private static String xyz(BlockPos p) { return p.getX() + " " + p.getY() + " " + p.getZ(); }

    /** Stage 2893: REFUSED, out of sight. The chart's server takes any place its client names; his hand doesn't. A gold block 4 off behind a wall, and one in plain sight but 9 off, are refused (each with why) and never sent; the wall gone, the first one is. */
    private static boolean st2893(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos gold = at(h, 6, 2, 8), far = at(h, 11, 2, 9);
        if (t[0] == 10) { start(c, h, level, mock, OtherModSends.CHART.get()); level.setBlock(gold, Blocks.GOLD_BLOCK.defaultBlockState(), 3); level.setBlock(far, Blocks.GOLD_BLOCK.defaultBlockState(), 3); for (BlockPos p : BlockPos.betweenClosed(at(h, 5, 2, 6), at(h, 5, 5, 8))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 3); }
        if (t[0] == 30) order(c, mock, "mark the gold block on your chart", "gui", "send mark " + xyz(gold));
        if (t[0] <= 30 || !over(t, c)) return true;
        String hid = sent("gui send"); for (BlockPos p : BlockPos.betweenClosed(at(h, 5, 2, 6), at(h, 5, 5, 8))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        String off = now(c, mock, "mark " + xyz(far)); int ran = OtherModSends.RAN.size(); String before = ClientEcho.lastSent; // (the wall gone first: it hid this one too)
        String open = now(c, mock, "mark " + xyz(gold)); BlockPos on = marked(c); end(c, level, h);
        check(ran == 0 && before.isEmpty(), "a place he can't see or reach was sent (" + ran + "): " + hid + " | " + off);
        check(hid.contains("failed") && hid.contains("don't see a block there"), "behind the wall: " + hid); check(off.contains("failed") && off.contains("out of my reach"), "9 off: " + off);
        check(gold.equals(on), "the wall gone, the block he sees isn't marked (" + on + "): " + open);
        pass(stage, t, "a place behind a wall and one out of reach refused and never sent; seen and reached, sent");
        return true;
    }

    /** Stage 2894: REFUSED, made up. A turn of 5000 nobody told him, a place far out that nobody showed him, a station's id he was never sent, each with its own thing in his hand: refused with why, none sent; and the dial's with no dial in his reach, which no player's client standing there sends. A wheel's own small turn, 2, is sent. */
    private static boolean st2894(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 10) start(c, h, level, mock, OtherModSends.WAND.get());
        if (t[0] == 30) order(c, mock, "turn the wand", "gui", "send turn 5000");
        if (t[0] <= 30 || !over(t, c)) return true;
        var pack = c.getInventory().items; ItemStack wand = pack.get(0); String much = sent("gui send"), dial = now(c, mock, "set_dial 1 2 3 5 main_hand 1 2 3"); pack.set(0, new ItemStack(OtherModSends.CHART.get())); String place = now(c, mock, "mark 900 70 -900"); pack.set(0, new ItemStack(OtherModSends.RADIO.get())); c.useHeld(); String id = now(c, mock, "tune 00000000-0000-0047-0000-000000000003"); pack.set(0, wand); int ran = OtherModSends.RAN.size(); String before = ClientEcho.lastSent, two = now(c, mock, "turn 2"); var set = c.getMainHandItem().get(DataComponents.CUSTOM_MODEL_DATA); end(c, level, h);
        check(ran == 0 && before.isEmpty(), "something made up was sent (" + ran + "): " + much + " | " + place + " | " + id + " | " + dial); check(dial.contains("failed") && dial.contains("nothing of othermod's") || dial.contains("isn't in my hand"), "the dial's message with no dial here: " + dial);
        check(much.contains("failed") && much.contains("5000") && much.contains("somebody told me"), "a number of his own: " + much); check(place.contains("failed") && place.contains("never showed it"), "a place of his own: " + place); check(id.contains("failed") && id.contains("never told of"), "an id of his own: " + id);
        check(set != null && set.value() == 2, "a small turn, which a wheel gives, wasn't sent: " + two);
        pass(stage, t, "a number, a place and an id nobody gave him refused and never sent; a wheel's own small turn sent");
        return true;
    }

    /** Stage 2895: REFUSED, an operator's. He is even made an operator here, and the stand-in's vault is open: its rule for operators, its world setting, its gift and its jump, whose server side (but for the first) checks nothing, are each refused with why and never sent, and none is offered to him. The vault's own pick still goes. In 20 s. */
    private static boolean st2895(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos vault = at(h, 5, 2, 8); var server = level.getServer(); var ops = server.getPlayerList().getOps();
        if (t[0] == 10) { start(c, h, level, mock, OtherModSends.WAND.get()); level.setBlock(vault, OtherMod.VAULT.get().defaultBlockState(), 3); c.getInventory().items.set(1, new ItemStack(Items.DIAMOND)); server.setFlightAllowed(false); ops.add(new ServerOpListEntry(c.getGameProfile(), 4, false)); }
        if (t[0] == 30) order(c, mock, "look what the vault can do", "use_on", "othermod:vault", "look_up", "othermod:wand", "gui", "send othermod:set_rule true");
        if (t[0] <= 30 || !over(t, c)) return true;
        String rule = sent("gui send"), told = sent("look_up"), window = com.claudemod.director.Hands.describe(c); double y = c.getY();
        String speed = now(c, mock, "othermod:set_speed 50"), gift = now(c, mock, "othermod:grant diamond"), jump = now(c, mock, "othermod:jump 5"), winch = now(c, mock, "othermod:winch 5"); List<String> ran = List.copyOf(OtherModSends.RAN); String before = ClientEcho.lastSent, pick = now(c, mock, "othermod:pick 0 ruby_dust"); c.closeContainer(); String price = now(c, mock, "othermod:search ruby 1");
        int diamonds = c.inventory.count(x -> x.is(Items.DIAMOND)), sleep = server.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE); boolean flight = server.isFlightAllowed(), moved = Math.abs(c.getY() - y) > 1;
        ops.remove(c.getGameProfile()); server.setFlightAllowed(true); server.getGameRules().getRule(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE).set(100, server); end(c, level, h);
        String does = "com/llamalad7/mixinextras/service/MixinExtrasService"; check(ClientEcho.kids(does).contains(does + "Impl"), "who does a thing in a library packed inside a mod isn't known to the reader: " + ClientEcho.kids(does));
        check(ran.isEmpty() && before.isEmpty() && !flight && sleep == 100 && diamonds == 1 && !moved, "what he may never send reached the server: " + ran + ", rule " + flight + ", setting " + sleep + ", " + diamonds + " diamonds, moved " + moved);
        check(rule.contains("failed") && rule.contains("only for an operator"), "the operator's rule: " + rule); check(speed.contains("failed") && speed.contains("setting"), "the world setting: " + speed);
        check(gift.contains("failed") && gift.contains("hands out things"), "the gift: " + gift); check(price.contains("failed") && price.contains("hands out things"), "a price he names himself: " + price); check(jump.contains("failed") && jump.contains("somewhere else"), "the jump: " + jump); check(winch.contains("failed") && winch.contains("winds"), "what a parent class does, named by himself: " + winch);
        for (String s : new String[] {"set_rule", "set_speed", "grant", "jump", "winch"}) check(!told.contains(s) && !window.contains(s), s + " is offered to him: " + told + " | " + window);
        check(pick.contains("my client sent othermod:pick"), "the vault's own pick, a player's to send, was refused too: " + pick);
        pass(stage, t, "an operator's rule, a world setting, a gift and a jump refused, operator or not, and never offered; the window's own pick sent");
        return true;
    }

    /** Stage 2911: worn slots a mod adds, by that mod's own key and window: no word of any mod in his code. A charm in his pack, tagged for the stand-in's belt: asked about it he hears the key that opens the belt; he opens it, puts the charm in, sees it there, and takes it off again. In 20 s. */
    private static boolean st2911(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 10) { start(c, h, level, mock, OtherModSends.CHARM.get()); OtherModSends.BELTS.clear(); }
        if (t[0] == 30) order(c, mock, "put your charm on", "look_up", "othermod:charm", "gui", "send othermod:open_belt", "look_up", "othermod:charm", "gui", "put othermod:charm 0");
        if (t[0] <= 30 || !over(t, c)) return true;
        String told = sent("look_up"), window = com.claudemod.director.Hands.describe(c); var belt = OtherModSends.BELTS.get(c.getUUID()); boolean on = belt != null && belt.getItem(0).is(OtherModSends.CHARM.get()); String off = ClaudeLife.testSkill(c, mock[0], "gui", "take 0", 1); boolean back = belt != null && belt.isEmpty() && c.inventory.count(x -> x.is(OtherModSends.CHARM.get())) == 1; end(c, level, h);
        check(on, "the charm isn't on his belt: " + lines); check(told.contains("othermod:open_belt"), "asked about the charm he never hears of the key that opens the belt: " + told); check(window.contains("charm"), "the belt's window doesn't show the charm he wears: " + window); check(back, "it didn't come off again: " + off);
        pass(stage, t, "a charm put on, seen and taken off through the mod's own key and window"); return true;
    }

    /** Stage 2912: a craft steered by a held key. The stand-in's craft goes only while its rider's client keeps saying the key is down; "send drive" with a count of 8 holds it 2 s: some 4 blocks on, then it stands, and he's still on it. In 20 s. */
    private static boolean st2912(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos from = at(h, 3, 2, 8);
        if (t[0] == 10) { start(c, h, level, mock, null); craft = new OtherModSends.Craft(OtherModSends.CRAFT.get(), level); craft.setNoGravity(true); craft.setPos(from.getX() + 0.5, from.getY(), from.getZ() + 0.5); level.addFreshEntity(craft); c.startRiding(craft, true); }
        if (t[0] == 30) order(c, mock, "drive it forward for two seconds", "look_up", "othermod:craft", "gui", "send drive othermod:craft 1 x8");
        if (t[0] <= 30 || !over(t, c)) return true;
        if (rest++ < 20) { if (rest == 1) stood = craft.getX(); return true; } rest = 0;
        double went = craft.getX() - from.getX() - 0.5; boolean on = c.getVehicle() == craft, still = Math.abs(craft.getX() - stood) < 0.7; String told = sent("look_up"); int ran = OtherModSends.RAN.size(); c.stopRiding(); craft.discard(); end(c, level, h);
        check(ran == 8, "the key was said down " + ran + " times, 8 wanted: " + lines); check(went > 3 && went < 5.5 && still && on, "the craft went " + String.format("%.1f", went) + " (4 wanted), stands " + still + ", he's on it " + on + ": " + lines);
        check(told.contains("drive (craftId: "), "asked about the craft he isn't told he can drive it: " + told);
        pass(stage, t, "a held key's message sent 8 times over 2 s drove the craft " + String.format("%.1f", went) + " blocks, then it stood"); return true;
    }
    /** Stage 2913: a use held as long as he says. The lance charges till it's let go: "hold 3" lets go at 3 s (his fixed hold was 1.25 s), and with no time given it's as before. The sprayer puffs once a click: held 2 s it puffs every 4 ticks, as with a player's button kept down. In 20 s. */
    private static boolean st2913(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 10) { start(c, h, level, mock, OtherModSends.LANCE.get()); c.getInventory().items.set(1, new ItemStack(OtherModSends.SPRAYER.get())); }
        if (t[0] == 30) order(c, mock, "charge the lance for three seconds, then spray for two", "use_item", "othermod:lance hold 3", "use_item", "othermod:sprayer hold 2");
        if (t[0] <= 30 || !over(t, c)) return true;
        int charge = count(c, OtherModSends.LANCE.get()), puffs = count(c, OtherModSends.SPRAYER.get()); end(c, level, h);
        check(charge >= 58 && charge <= 64, "the lance was let go after " + charge + " ticks, 60 asked for: " + lines); check(puffs >= 8 && puffs <= 12, "the sprayer puffed " + puffs + " times in 2 s, about 10 wanted: " + lines);
        pass(stage, t, "the lance let go at " + charge + " ticks, " + puffs + " puffs in 2 s"); return true;
    }
    /**
     * Stage 2914 (rr-audit 01:28:21 12-22, the guild master's contract: "right-clicking the guild_master with an empty hand did nothing", three times, and he told the user no menu opens for him): a click that only
     * puts a screen up on the client. The stand-in's clerk sends "open the clerk's desk" and calls the click a FAIL: he hears what came, in words, and what that screen can send back (sign: yes or no, and a name);
     * he signs as Riverside. Before the click the same message is refused; the porter beside her has a screen of his own, and what that one sends is refused while hers is up. A block of that shape is clicked once,
     * not on every side, and its line goes to the place its own message named. In 20 s.
     */
    private static boolean st2914(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos ledger = at(h, 4, 2, 6);
        if (t[0] == 10) { start(c, h, level, mock, null); level.setBlock(ledger, OtherModSends.LEDGER.get().defaultBlockState(), 3); clerk = stand(OtherModSends.CLERK.get().create(level), level, at(h, 4, 2, 8)); porter = stand(OtherModSends.PORTER.get().create(level), level, at(h, 4, 2, 9)); }
        if (t[0] == 30) order(c, mock, "sign up with the clerk, call it Riverside", "gui", "send othermod:sign yes Riverside"); // (too early: an order of its own, a step that fails drops the rest)
        if (t[0] <= 30 || !over(t, c)) return true;
        if (page == 0) { page = 1; done = 0; t[0] = 31; order(c, mock, "click the clerk, then sign", "use_entity", "othermod:clerk", "gui", "send sign yes Riverside"); return true; }
        String click = sent("use_entity"), signs = sent("gui send"), first = lines.stream().filter(l -> l.contains("gui send") && l.contains("failed")).findFirst().orElse(""), carry = page == 1 ? now(c, mock, "othermod:carry 3") : "", name = clerk.getCustomName() == null ? "" : clerk.getCustomName().getString(); List<String> ran = List.copyOf(OtherModSends.RAN);
        // (a guild signed for long ago takes no name: "none" is none, not a guild called None; and the porter's own screen up, an amount below nothing is no amount, whoever said it)
        String bare = page == 1 ? now(c, mock, "othermod:sign yes none") : "", less = ""; boolean same = clerk.getCustomName() != null && clerk.getCustomName().getString().equals(name); int signed = OtherModSends.RAN.size();
        if (page == 1) { c.interactOn(porter, net.minecraft.world.InteractionHand.MAIN_HAND); less = now(c, mock, "othermod:carry -1"); } int after = OtherModSends.RAN.size(); clerk.discard(); porter.discard();
        if (page == 1) { page = 2; said = new String[] {click, first, carry, name, ran.toString(), signs, bare + (same ? "" : " and the clerk is called something else") + (signed == ran.size() + 1 ? "" : " and it never came"), less + (after == signed ? "" : " and it was sent")}; lines.clear(); OtherModSends.RAN.clear(); done = 0; t[0] = 31; order(c, mock, "write in the ledger", "use_on", "othermod:ledger", "gui", "send write " + xyz(ledger) + " \"two loads\""); return true; }
        page = 0; String use = sent("use_on"); end(c, level, h);
        check(!said[0].contains("did nothing") && said[0].contains("othermod:open_desk (desk: clerk, mobId: the ") && said[0].contains("clerk"), "the click that put the clerk's screen up is told as: " + said[0]);
        check(said[0].contains("sign (signed: yes or no, name: text or none)") && !said[0].contains("carry"), "what the clerk's screen can send back isn't said, or the porter's is: " + said[0]);
        check(said[1].contains("failed") && said[1].contains("hasn't put it up"), "signed before any screen was up: " + said[1]); check(said[3].equals("Riverside") && said[4].equals("[sign]"), "the clerk has \"" + said[3] + "\", Riverside asked for; the server got " + said[4]);
        check(said[5].contains("othermod:signed_up (signed: yes)") && !said[5].contains("What a player could do"), "the clerk's answer to his signature isn't in the result: " + said[5]);
        check(said[6].contains("name=none") && !said[6].contains("something else") && !said[6].contains("never came"), "signed with no name: " + said[6]); check(said[7].contains("never below nothing") && !said[7].contains("was sent"), "an amount below nothing: " + said[7]);
        check(said[2].contains("failed") && said[2].contains("is another"), "the porter's message with the clerk's screen up: " + said[2]);
        check(use.contains("othermod:open_ledger (at: " + xyz(ledger)) && use.contains("write (at: a place, line: text)"), "the ledger's click is told as: " + use); check(ran.equals(List.of("open_ledger", "write two loads")), "the ledger was clicked once and written in once; the server got " + ran);
        pass(stage, t, "a click that puts a screen up: what came and what can be sent back are said, the contract is signed with its name; not before, not another's; a block of that shape clicked once"); return true;
    }
    /**
     * Stage 2915 (the same case with the new head, and the answer that comes late): "sign us up with the clerk, call it Riverside" by chat. His click brings the clerk's screen, he signs, hears "signed: yes" in the
     * same result and says so. Three seconds on, his hands idle, somebody else's seal comes from that mod: it wakes him, once, and he passes it on. The mod's beat, sent every half second all along, never reaches him.
     */
    private static boolean st2915(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57250, c, h, level, mock);
        if (t[0] == 1) { ClientEcho.reset(c); OtherModSends.RAN.clear(); rest = 0; } if (t[0] == 10) MindStages.foes.add(clerk = stand(OtherModSends.CLERK.get().create(level), level, o.offset(3, 0, 0)));
        if (t[0] > 12 && t[0] % 10 == 0) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(c, new OtherModSends.Hum(t[0]));
        if (t[0] == 20) MindStages.lead(said -> said.contains("sign us up") ? MindStages.call("a1", "use", "\"on\":\"othermod:clerk\"") : said.contains("{a1}") ? MindStages.call("b1", "use", "\"on\":\"send sign yes Riverside\"") : said.contains("{b1}") ? MindStages.call("c1", "say", "\"text\":\"signed\"") : said.contains("sealed (by") ? MindStages.call("d1", "say", "\"text\":\"ana sealed it\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "sign us up with the clerk, call it Riverside", false);
        if (t[0] < 41) return true; String last = com.claudemod.director.ClaudeChat.lastSaid, all = MindStages.api.all();
        if ("signed".equals(last) && rest++ == 60) { net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(c, new OtherModSends.Sealed("Ana")); net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(c, new OtherModSends.Sealed("Ana")); }
        if (!"ana sealed it".equals(last)) { check(t[0] < 40 + 20 * 40 || !real(40), "after 40 s he last said \"" + last + "\"; the server got " + OtherModSends.RAN + "; told: " + all); return true; }
        String name = clerk.getCustomName() == null ? "" : clerk.getCustomName().getString(); clerk.discard(); rest = 0; MindStages.rules();
        check(name.equals("Riverside") && OtherModSends.RAN.equals(List.of("sign")), "the clerk has \"" + name + "\", the server got " + OtherModSends.RAN + ": " + all); check(all.contains("signed_up (signed: yes)"), "the clerk's own answer never reached him: " + all);
        check(all.split("sealed \\(by", -1).length == 2, "the seal came to him " + (all.split("sealed \\(by", -1).length - 1) + " times: " + all); check(!all.contains("othermod:hum"), "the mod's beat reached him: " + all);
        MindStages.done(stage, t, c, level, o, "asked by chat he clicks the clerk, signs with the name, hears it's signed; a seal that comes later wakes him once, the mod's steady beat never"); return true;
    }
    private static net.minecraft.world.entity.Mob clerk, porter; private static int page; private static String[] said;
    private static net.minecraft.world.entity.Mob stand(net.minecraft.world.entity.Mob m, ServerLevel level, BlockPos p) { m.setNoAi(true); m.setPersistenceRequired(); m.setPos(p.getX() + 0.5, p.getY(), p.getZ() + 0.5); level.addFreshEntity(m); return m; }
    private static int count(ClaudeEntity c, Item i) { var d = c.inventory.find(s -> s.is(i)).get(DataComponents.CUSTOM_MODEL_DATA); return d == null ? 0 : d.value(); }
    private static OtherModSends.Craft craft; private static double stood; private static int rest;

    /** Stage 2896: the new head does it from its own look. Told to set the dial to 90, he looks at it, hears he can also set it, and does: the dial stands at 90. In 30 s. */
    private static boolean st2896(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57150, c, h, level, mock), dial = o.offset(3, 0, 0); String look = "\"at\":\"" + xyz(dial) + "\"";
        if (t[0] == 10) level.setBlock(dial, OtherModSends.DIAL.get().defaultBlockState(), 2);
        if (t[0] == 20) MindStages.lead(said -> said.contains("set that dial") ? MindStages.call("a1", "look", look) : said.contains("still being read") ? MindStages.call("w" + t[0], "wait", "\"timeout_seconds\":3") : said.contains("{w") ? MindStages.call("a" + t[0], "look", look)
                : said.contains("With it you can also") ? MindStages.call("b1", "use", "\"on\":\"send set_dial " + xyz(dial) + " 90 main_hand " + xyz(dial) + "\"") : said.contains("{b1}") ? MindStages.call("c1", "say", "\"text\":\"its on 90\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "set that dial to 90", false);
        if (t[0] < 41) return true; int value = level.getBlockState(dial).getValue(OtherModSends.Dial.VALUE); boolean said = "its on 90".equals(com.claudemod.director.ClaudeChat.lastSaid);
        if (!said) { check(t[0] < 40 + 20 * 30 || !real(30), "the dial stands at " + value + " after 30 s; told: " + MindStages.api.all()); return true; }
        String all = MindStages.api.all(); MindStages.rules(); check(value == 90, "the dial stands at " + value + ", 90 asked for: " + all); check(all.contains("set_dial (pos: a place, value: a number"), "his look never said what he could do with the dial: " + all);
        MindStages.done(stage, t, c, level, o, "looked at the dial, heard he can set it, set it to the 90 they said"); return true;
    }
}
