package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Owners;
import com.claudemod.mind.Job;
import com.claudemod.mind.Tools;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/** Into a chest, a furnace, whatever has a window, or out of it, in one go: there on foot, open, all he named, shut. (12-23: opening, a call for each kind and closing were too many: in 14 hours nothing of his was put away, and each death started him from wood.) */
final class Box implements Move {
    static final Act STORE = new Act("store", "Put things away in a chest, a barrel, anything with a window: you go there on foot, open it, put them in and shut it again. What lies in there is still yours after a death. With no `in` the chest on you goes down beside you, and stays there. `take` with `from` is the way back out.",
        "{\"type\":\"object\",\"properties\":{\"what\":{\"type\":\"string\",\"description\":\"one thing, or several: diamond, iron_ingot, bread\"},\"count\":{\"type\":\"integer\",\"description\":\"of each; left out: all of it\"},\"in\":{\"type\":\"string\",\"description\":\"x y z of what to put it in\"}},\"required\":[\"what\"]}",
        (m, in) -> { BlockPos at = Tools.xyz(Tools.str(in, "in")); return at == null && in.has("in") ? "failed: `in` is a spot, like 12 64 -30." : new Box(at, Tools.str(in, "what"), Hand.num(in, "count"), true); });

    private final String what; private final String[] kinds; private final int count; private final boolean in; private BlockPos at, /** That, as it lies: elsewhere for a ship's (FarSight.lies). */ real, down; private Move now; private boolean open; private int n; private final List<String> did = new ArrayList<>(), no = new ArrayList<>(); private String /** What it showed last; null: it never opened. */ holds, fire = "", /** What was put into it or taken out of it since he last shut it. */ since = ""; /** Till when he stands by for what is in the fire. */ private int till;
    /** The point he clicks to open it, and what a click elsewhere on it came to; null: wherever he gets at it. */ private Vec3 side; private String shy = "";
    /** at: where it stands; null: the chest on him, set down for it. count: of each; 0: all. in: into it, else out. theirs: also out of what's somebody's; else he takes nothing yet when it is, or when a line of the game's came as it opened: that he reads first, like anybody. */
    Box(BlockPos at, String what, int count, boolean in) { this.at = at; this.what = what; kinds = what.strip().split("\\s*,\\s*"); this.count = count; this.in = in; }
    @Override public boolean fetches(ItemStack t) { return !in && java.util.Arrays.stream(kinds).anyMatch(x -> !x.isEmpty() && Stacks.is(t, x)); }
    @Override public String now() { return (in ? "putting " + what + " away" : "taking " + what) + (at == null ? "" : (in ? " in" : " out of") + " what's at " + Job.xyz(at)) + (till > 0 && now == null ? ", still in the fire" : open || now == null ? "" : ", " + now.now()); }
    @Override public double left(ClaudeEntity g) { return till > g.tickCount ? till - g.tickCount : -1; }

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (at == null) {
            if (now == null) { int slot = Place.slot(g, Box::chest); if (slot < 0) return End.cant("there's no chest on you, and you named none with `in`"); ItemStack t = g.getInventory().getItem(slot); down = Station.room(g, t); if (down == null) return End.cant("there's no room beside you to set your " + Job.id(t.getItem()) + " down"); now = new Place(down, (BlockItem) t.getItem(), s -> true, Job.id(t.getItem()), true).said(); }
            End e = now.tick(g, k); if (e == null) return null; now = null; if (!e.ok()) return e; at = down; return null;
        }
        if (real == null) real = com.claudemod.entity.life.FarSight.lies(g, at); if (now == null && !open && Client.of(g).boxed == g.containerMenu && real.equals(Client.of(g).box)) open = Window.up(g); // (he had it open already, and has read what came with it)
        if (now == null && open && !in && waits(g)) return null;
        if (now == null && !open && Window.up(g)) Client.of(g).close(); // (another's: with no way to this one he took out of that. Stage 3114)
        if (now == null) now = !open ? new Use(real, null, null, false, 1, 0).brief(in).at(side) : (in ? Window.put(kinds[n], null, count) : Window.take(kinds[n], count)).brief();
        Vec3 idle; End e = now.tick(g, k); if (e == null) return null; idle = now instanceof Use u ? u.idle : null; now = null; boolean cut = Client.of(g).shut == Client.KEY;
        if (!open) { open = Window.up(g); var was = open && since.isEmpty() ? com.claudemod.entity.life.ChestLedger.last(g, real) : null; if (was != null) since = Stacks.since(was, Window.in(g, g.containerMenu), Stacks::id); boolean asks = open && !in && !Body.order(g).theirs; /* (what he puts in is his) */ String own = !asks || Owners.whose(g, real) == null ? null : own(g); if (own != null || asks && Client.of(g).answered && !Owners.hisOwn(g.serverLevel(), real)) /* (some mod's town tells whose its chest is only so, and is owed for what goes out of it; one he set down himself is his, whatever is said there) */ return End.cant("it's open, and you've taken nothing yet: `take` with `theirs` takes it all the same" + (own == null || own.isEmpty() ? "" : "; " + own + " of it you put in yourself") + ". " + e.says()); if (open || cut) return null;
            if (side == null && idle != null && (side = other(g, idle)) != null) { shy = e.says() + "; and from another side: "; return null; } return e.ok() || !shy.isEmpty() ? End.cant("no window opened there: " + shy + e.says()) : e; }
        if (!e.ok() && cut) { open = false; return null; } // (his hands were needed elsewhere, and it was shut: once more)
        String[] says = e.says().split("\\.? ?OPEN(: |$)", 2); List<String> to = e.ok() ? did : no; if (!to.contains(says[0] + fire)) to.add(says[0] + fire); if (says.length > 1) holds = says[1]; if (++n < kinds.length) return null;
        String lies = lies(g); Client.of(g).close(); String out = String.join("; ", did) + (did.isEmpty() || no.isEmpty() ? "" : "; but ") + String.join("; ", no) + (down == null ? "" : ". Your chest stands at " + Job.xyz(at)) + (holds == null ? "" : ". You shut it again" + lies);
        String near = in || !did.isEmpty() ? "" : com.claudemod.director.Shown.by(g, g.serverLevel(), s -> java.util.Arrays.stream(kinds).anyMatch(x -> Stacks.is(s, x))); return new End(!did.isEmpty(), near.isEmpty() ? out : out + ". In your sight: " + near); // (it's on the barrel beside it, for all to see)
    }
    /** The middle of another side of it than he clicked, free and nearest to his eyes; null: none. (One that shows its wares takes what he holds by its front, and opens from the others.) */
    private Vec3 other(ClaudeEntity g, Vec3 had) { Vec3 mid = at.getCenter(); return Stream.of(Direction.values()).filter(d -> d != Direction.getNearest(had.subtract(mid)) && g.level().getBlockState(real.relative(d)).getCollisionShape(g.level(), real.relative(d)).isEmpty()).map(d -> mid.relative(d, 0.5)).min(Comparator.comparingDouble(g.getEyePosition()::distanceToSqr)).orElse(null); }
    /** Of what he wants of somebody's, as much as he put in there himself; null: that's all of it. */
    private String own(ClaudeEntity g) {
        boolean all = true; List<String> own = new ArrayList<>(); for (String k : kinds) { int lies = 0; for (var s : g.containerMenu.slots) if (s.container != g.getInventory() && Stacks.is(s.getItem(), k)) lies += s.getItem().getCount();
            int his = Math.min(lies, com.claudemod.entity.life.ChestLedger.gave(g, real, i -> Stacks.is(new ItemStack(i), k))); if (his > 0) own.add(his + " " + k); all &= Window.range(k) == null && (count == 0 ? lies : Math.min(count, lies)) <= his; }
        return all ? null : String.join(", ", own);
    }
    /** What more he's told of it: of a chest what others changed in it, and if something didn't go as he said, what lies in it, by kind; of a furnace or a machine what it showed. (Slot by slot, every button with it, that was 1,343 letters after each of 155.) */
    private String lies(ClaudeEntity g) {
        var in = Window.in(g, g.containerMenu); if (Window.few(g)) return ": " + holds;
        return (since.isEmpty() ? "" : ". Since you last saw into it: " + since) + (no.isEmpty() || in.isEmpty() ? "" : ". In it: " + String.join(", ", in.entrySet().stream().map(e -> e.getValue() + " " + Stacks.id(e.getKey())).toList()));
    }
    /** What he wants is still in the fire, and done within a minute: he stands by for it. (12-23 16:54:25: `take` right behind `smelt` with `leave`: "there's no iron_ingot in it" at 23 %, and the four calls behind it fell away, twice.) */
    private boolean waits(ClaudeEntity g) {
        if (!(g.containerMenu instanceof AbstractFurnaceMenu m)) { if (till > 0) open = Window.up(g); return till > 0 && !open; } // (his hands were needed elsewhere, and it was shut)
        fire = ""; ItemStack raw = m.getSlot(0).getItem(), done = m.getSlot(2).getItem(); var r = raw.isEmpty() ? null : Smelt.recipe(g, Smelt.type(g.level().getBlockState(real)), raw); if (r == null) return false;
        ItemStack res = r.value().getResultItem(g.registryAccess()); int has = Stacks.is(done, kinds[n]) ? done.getCount() : 0, more = count == 0 ? raw.getCount() : Math.min(raw.getCount(), (count - has + res.getCount() - 1) / res.getCount()); if (!Stacks.is(res, kinds[n]) || more <= 0) return false;
        if (!m.isLit() && m.getSlot(1).getItem().isEmpty()) { fire = "; " + Stacks.say(raw) + " in it, and no fire"; return false; }
        double one = r.value().getCookingTime(), next = (1 - m.getBurnProgress()) * one, all = (more - 1) * one + next; if (till == 0 && all <= 1200) till = g.tickCount + (int) all + 20; if (g.tickCount < till) return true;
        fire = "; " + Stacks.say(raw) + " still in the fire, the next done in about " + Math.round(next / 20) + " s, all in about " + Math.round(((raw.getCount() - 1) * one + next) / 20) + " s"; return false;
    }
    private static boolean chest(ItemStack s) { return s.getItem() instanceof BlockItem b && (b.getBlock().defaultBlockState().is(Tags.Blocks.CHESTS) || b.getBlock().defaultBlockState().is(Tags.Blocks.BARRELS)); }
}
