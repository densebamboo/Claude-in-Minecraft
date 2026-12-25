package com.claudemod.body;

import java.util.List;
import java.util.regex.Pattern;

import com.claudemod.entity.ClaudeEntity;
import com.google.gson.JsonObject;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** The tools of his mind's for the right button, any window, the crafting grid and the furnace. */
final class Hand {
    private Hand() {}
    static final List<Act> ACTS = List.of(
        new Act("use", "Right-click, as a player does: a block, a creature, or only the thing in your hand. Doors, levers, chests, workstations, beds, boats, villagers, food, buckets, and whatever a mod adds. Something eaten or drunk is held down till it's gone. You hear what the game made of it, and what's in the window if one opens.",
            in("\"on\":{\"type\":\"string\",\"description\":\"x y z of a block, with decimals that very point on it, or a creature or person by name (the nearest you see); left out: only what's in your hand\"},\"with\":{\"type\":\"string\",\"description\":\"the item to have in your hand for it; left out: what's there now; \\\"\\\": an empty hand\"},\"crouch\":{\"type\":\"boolean\"},\"times\":{\"type\":\"integer\"},\"hold\":{\"type\":\"number\",\"description\":\"seconds to hold the button for a thing with no end of its own, as a bow; 1 when left out\"}"),
            (m, in) -> { ClaudeEntity g = m.g; String on = str(in, "on"); Vec3 point = point(on); BlockPos at = point != null ? of(g, point) : xyz(on); Entity who = at == null && !on.isEmpty() ? near(g, on) : null; if (at == null && who == null && !on.isEmpty()) return "failed: you see no " + on + " here. A block goes by its x y z.";
                return new Use(at, who, in.has("with") ? str(in, "with") : null, in.has("crouch") && in.get("crouch").getAsBoolean(), num(in, "times"), in.has("hold") ? (int) Math.round(in.get("hold").getAsDouble() * 20) : 0).at(point); }),
        new Act("window", "What stands in the window or screen that's open, as it is now.", in(""), (m, in) -> Window.look()),
        new Act("press", "Press something in the window that's open: a button by the words on it, \"trade 2\", a line of a list, something in your pack, \"slot 12\", \"scroll down\", \"enter\", or \"close\".",
            in("\"what\":{\"type\":\"string\"},\"shift\":{\"type\":\"boolean\",\"description\":\"with shift held\"},\"button\":{\"type\":\"string\",\"enum\":[\"left\",\"right\"],\"description\":\"which mouse button; left when left out\"},\"times\":{\"type\":\"integer\"}", "what"), (m, in) -> Window.press(str(in, "what"), in.has("shift") && in.get("shift").getAsBoolean(), str(in, "button").equalsIgnoreCase("right"), num(in, "times"))),
        new Act("type", "Type into a box of the window that's open; what stood in it is replaced. On a sign that's open for you: all its lines. With a book and quill in your hand: a page of it.", in("\"text\":{\"type\":\"string\"},\"into\":{\"type\":\"string\",\"description\":\"which box, where there are more; in a book `page 2`, or `title`, which signs it for good\"}", "text"), (m, in) -> Window.type(str(in, "text"), str(in, "into"))),
        new Act("key", "The keys of your controls as your own hands press them, for what no other tool does: forward, back, left, right, jump, sneak, sprint, attack (left button), use (right button), drop, swapOffhand, hotbar.1 to hotbar.9, inventory (your own pack as a window), and every key a mod has added, by its name there. Several go down together: \"sneak, attack\". You stay where you are but for the keys you walk with. With no name you get the mods' list.",
            in("\"what\":{\"type\":\"string\"},\"at\":{\"type\":\"string\",\"description\":\"x y z, with decimals that very point, or a creature or person by name, to look at meanwhile, however far; left out: where you look now. What you throw or shoot with `use` comes down there, as far as it flies\"},\"seconds\":{\"type\":\"number\",\"description\":\"how long they're held; left out: one press, or with `until` a minute at most\"}," + Until.SAYS + "," + Body.THEIRS),
            (m, in) -> { String on = str(in, "at"); Vec3 point = point(on); BlockPos at = point != null ? of(m.g, point) : xyz(on); Entity who = at == null && !on.isEmpty() ? near(m.g, on) : null; if (at == null && who == null && !on.isEmpty()) return "failed: you see no " + on + " here. A spot goes by its x y z.";
                return new Held(str(in, "what"), at, point, who, in.has("seconds") ? (int) Math.round(in.get("seconds").getAsDouble() * 20) : str(in, "until").isEmpty() ? 1 : 1200, Body.theirs(in)); }),
        new Act("take", "Out of the open window into your pack, or with `from` out of a chest, a furnace, anything with a window: you go there on foot, open it, take that and shut it again. If it's still in a furnace's fire and done within a minute, you wait there for it, else you hear how long it takes. With none open and no `from`, off you: something you wear.", in("\"what\":{\"type\":\"string\",\"description\":\"an item, a slot's number, a row of slots: 0-26, or with `from` several things: diamond, bread\"},\"count\":{\"type\":\"integer\",\"description\":\"left out: all of it\"},\"from\":{\"type\":\"string\",\"description\":\"x y z of what it's in; left out: the window that's open\"},\"theirs\":{\"type\":\"boolean\",\"description\":\"with `from`, true: also out of what's somebody's. Left out, that is only opened, and you hear whose it is, or what the game says of it\"}", "what"), (m, in) -> { BlockPos at = xyz(str(in, "from")); return at != null ? new Box(at, str(in, "what"), num(in, "count"), false, in.has("theirs") && in.get("theirs").getAsBoolean()) : in.has("from") ? "failed: `from` is a spot, like 12 64 -30." : Window.take(str(in, "what"), num(in, "count")); }),
        new Act("put", "Out of your pack into the open window.", in("\"item\":{\"type\":\"string\"},\"in\":{\"type\":\"string\",\"description\":\"a slot's number, or a row of slots to share it over; left out: where the window sends it\"},\"count\":{\"type\":\"integer\",\"description\":\"left out: all you have\"}", "item"), (m, in) -> Window.put(str(in, "item"), str(in, "in"), num(in, "count"))),
        new Act("craft", "Make something in a crafting grid out of what's on you, and first whatever goes into it. What takes a 3x3 grid needs a crafting table: one in reach, else the one on you goes down for it and comes along again, else you walk to the nearest you've seen, up to 32 blocks off, else you make one first if what's on you is enough for both. If something is missing you hear what, and nothing is used up.", in("\"item\":{\"type\":\"string\"},\"count\":{\"type\":\"integer\"},\"fuel\":{\"type\":\"string\",\"description\":\"what to burn to smelt first what it's short of, raw iron for the ingots say; left out: nothing is smelted\"}", "item"), (m, in) -> Window.craft(str(in, "item"), num(in, "count"), str(in, "fuel"))),
        new Act("smelt", "Put something through a furnace, blast furnace or smoker, and stay till all of it is out, or with `leave` only load it. None in reach: the one on you goes down for it and comes along again; none on you: you walk to the nearest you've seen, up to 32 blocks off.", in("\"item\":{\"type\":\"string\",\"description\":\"what goes in\"},\"count\":{\"type\":\"integer\",\"description\":\"left out: all you have\"},\"fuel\":{\"type\":\"string\",\"description\":\"what to burn; left out: what's burning in it already\"},\"leave\":{\"type\":\"boolean\",\"description\":\"true: put it in with fuel for all of it and go on with the next thing. It cooks by itself, the furnace stays, and `take` with `from` fetches what's done\"}", "item"), (m, in) -> new Smelt(str(in, "item"), num(in, "count"), str(in, "fuel"), in.has("leave") && in.get("leave").getAsBoolean())));

    private static String in(String properties, String... needs) { return "{\"type\":\"object\",\"properties\":{" + properties + "},\"required\":[" + String.join(",", java.util.Arrays.stream(needs).map(n -> "\"" + n + "\"").toList()) + "]}"; }
    private static String str(JsonObject in, String k) { return in.has(k) && in.get(k).isJsonPrimitive() ? in.get(k).getAsString().strip() : ""; }
    static int num(JsonObject in, String k) { return in.has(k) ? Math.max(0, in.get(k).getAsInt()) : 0; }
    private static final Pattern XYZ = Pattern.compile("(-?\\d+)[ ,]+(-?\\d+)[ ,]+(-?\\d+)");
    static BlockPos xyz(String s) { var x = XYZ.matcher(s); return x.matches() ? new BlockPos(Integer.parseInt(x.group(1)), Integer.parseInt(x.group(2)), Integer.parseInt(x.group(3))) : null; }
    private static final Pattern POINT = Pattern.compile("(-?\\d+(?:\\.\\d+)?)[ ,]+(-?\\d+(?:\\.\\d+)?)[ ,]+(-?\\d+(?:\\.\\d+)?)");
    /** A spot with decimals: that very point, as a mouse gets to any on a face. Null: whole numbers, a block. */
    private static Vec3 point(String s) { var x = POINT.matcher(s); return s.contains(".") && x.matches() ? new Vec3(Double.parseDouble(x.group(1)), Double.parseDouble(x.group(2)), Double.parseDouble(x.group(3))) : null; }
    /** The block that point is on: on a face it's on the border of two, and one of them is mostly air. */
    private static BlockPos of(ClaudeEntity g, Vec3 p) { for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(p.add(-0.01, -0.01, -0.01)), BlockPos.containing(p.add(0.01, 0.01, 0.01)))) if (!g.level().getBlockState(q).isAir()) return q.immutable(); return BlockPos.containing(p); }
    /** The nearest he sees that goes by that name, its own or its kind's, as he turns his head for it. */
    static Entity near(ClaudeEntity g, String name) { return all(g, name).stream().findFirst().orElse(null); }
    static List<Entity> all(ClaudeEntity g, String name) {
        com.claudemod.entity.life.Perception.lookAll(g); return com.claudemod.entity.life.Perception.known(g, Entity.class, e -> named(e, name) && com.claudemod.entity.life.Perception.seesNow(g, e));
    }
    /** It goes by that name, its own or its kind's. */
    static boolean named(Entity e, String name) {
        String w = name.replaceFirst("^\\w+:", "").replace('_', ' '); return e.getName().getString().equalsIgnoreCase(w) || e.getType().getDescription().getString().equalsIgnoreCase(w) || net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().replace('_', ' ').equalsIgnoreCase(w);
    }
}
