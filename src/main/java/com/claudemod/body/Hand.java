package com.claudemod.body;

import java.util.List;
import java.util.regex.Pattern;

import com.claudemod.entity.ClaudeEntity;
import com.google.gson.JsonObject;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

/** The tools of his mind's for the right button, any window, the crafting grid and the furnace. */
final class Hand {
    private Hand() {}
    static final List<Act> ACTS = List.of(
        new Act("use", "Right-click, as a player does: a block, a creature, or only the thing in your hand. Doors, levers, chests, workstations, beds, boats, villagers, food, buckets, and whatever a mod adds. Something eaten or drunk is held down till it's gone. You hear what the game made of it, and what's in the window if one opens.",
            in("\"on\":{\"type\":\"string\",\"description\":\"x y z of a block, or a creature or person by name (the nearest you see); left out: only what's in your hand\"},\"with\":{\"type\":\"string\",\"description\":\"the item to have in your hand for it; left out: what's there now; \\\"\\\": an empty hand\"},\"crouch\":{\"type\":\"boolean\"},\"times\":{\"type\":\"integer\"},\"hold\":{\"type\":\"number\",\"description\":\"seconds to hold the button for a thing with no end of its own, as a bow; 1 when left out\"}"),
            (m, in) -> { ClaudeEntity g = m.g; String on = str(in, "on"); BlockPos at = xyz(on); Entity who = at == null && !on.isEmpty() ? near(g, on) : null; if (at == null && who == null && !on.isEmpty()) return "failed: you see no " + on + " here. A block goes by its x y z.";
                return Window.use(at, who, in.has("with") ? str(in, "with") : null, in.has("crouch") && in.get("crouch").getAsBoolean(), num(in, "times"), in.has("hold") ? (int) Math.round(in.get("hold").getAsDouble() * 20) : 0); }),
        new Act("window", "What stands in the window or screen that's open, as it is now.", in(""), (m, in) -> Window.look()),
        new Act("press", "Press something in the window that's open: a button by the words on it, \"trade 2\", a line of a list, something in your pack, \"slot 12\", \"scroll down\", \"enter\", or \"close\".",
            in("\"what\":{\"type\":\"string\"},\"shift\":{\"type\":\"boolean\",\"description\":\"with shift held\"},\"times\":{\"type\":\"integer\"}", "what"), (m, in) -> Window.press(str(in, "what"), in.has("shift") && in.get("shift").getAsBoolean(), num(in, "times"))),
        new Act("type", "Type into a box of the window that's open; what stood in it is replaced.", in("\"text\":{\"type\":\"string\"},\"into\":{\"type\":\"string\",\"description\":\"which box, where there are more\"}", "text"), (m, in) -> Window.type(str(in, "text"), str(in, "into"))),
        new Act("key", "Press a key a mod has added to the controls, by its name there. With no name you get the list.", in("\"what\":{\"type\":\"string\"}"), (m, in) -> Window.key(str(in, "what"))),
        new Act("take", "Out of the open window into your pack; with none open, off you: something you wear.", in("\"what\":{\"type\":\"string\",\"description\":\"an item, a slot's number, or a row of slots: 0-26\"},\"count\":{\"type\":\"integer\",\"description\":\"left out: all of it\"}", "what"), (m, in) -> Window.take(str(in, "what"), num(in, "count"))),
        new Act("put", "Out of your pack into the open window.", in("\"item\":{\"type\":\"string\"},\"in\":{\"type\":\"string\",\"description\":\"a slot's number, or a row of slots to share it over; left out: where the window sends it\"},\"count\":{\"type\":\"integer\",\"description\":\"left out: all you have\"}", "item"), (m, in) -> Window.put(str(in, "item"), str(in, "in"), num(in, "count"))),
        new Act("craft", "Make something in a crafting grid out of what's on you, and first whatever goes into it. What takes a 3x3 grid needs a crafting table: one in reach, else the one on you goes down for it and comes along again, else you walk to the nearest you've seen, up to 32 blocks off. If something is missing you hear what, and nothing is used up.", in("\"item\":{\"type\":\"string\"},\"count\":{\"type\":\"integer\"},\"fuel\":{\"type\":\"string\",\"description\":\"what to burn to smelt first what it's short of, raw iron for the ingots say; left out: nothing is smelted\"}", "item"), (m, in) -> Window.craft(str(in, "item"), num(in, "count"), str(in, "fuel"))),
        new Act("smelt", "Put something through a furnace, blast furnace or smoker, and stay till all of it is out. None in reach: the one on you goes down for it and comes along again; none on you: you walk to the nearest you've seen, up to 32 blocks off.", in("\"item\":{\"type\":\"string\",\"description\":\"what goes in\"},\"count\":{\"type\":\"integer\",\"description\":\"left out: all you have\"},\"fuel\":{\"type\":\"string\",\"description\":\"what to burn; left out: what's burning in it already\"}", "item"), (m, in) -> Window.smelt(str(in, "item"), num(in, "count"), str(in, "fuel"))));

    private static String in(String properties, String... needs) { return "{\"type\":\"object\",\"properties\":{" + properties + "},\"required\":[" + String.join(",", java.util.Arrays.stream(needs).map(n -> "\"" + n + "\"").toList()) + "]}"; }
    private static String str(JsonObject in, String k) { return in.has(k) && in.get(k).isJsonPrimitive() ? in.get(k).getAsString().strip() : ""; }
    private static int num(JsonObject in, String k) { return in.has(k) ? Math.max(0, in.get(k).getAsInt()) : 0; }
    private static final Pattern XYZ = Pattern.compile("(-?\\d+)[ ,]+(-?\\d+)[ ,]+(-?\\d+)");
    static BlockPos xyz(String s) { var x = XYZ.matcher(s); return x.matches() ? new BlockPos(Integer.parseInt(x.group(1)), Integer.parseInt(x.group(2)), Integer.parseInt(x.group(3))) : null; }
    /** The nearest he sees that goes by that name, its own or its kind's, as he turns his head for it. */
    static Entity near(ClaudeEntity g, String name) {
        String w = name.replaceFirst("^\\w+:", "").replace('_', ' '); com.claudemod.entity.life.Perception.lookAll(g); return com.claudemod.entity.life.Perception.known(g, Entity.class, e -> (e.getName().getString().equalsIgnoreCase(w) || e.getType().getDescription().getString().equalsIgnoreCase(w) || net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().replace('_', ' ').equalsIgnoreCase(w)) && com.claudemod.entity.life.Perception.seesNow(g, e)).stream().findFirst().orElse(null);
    }
}
