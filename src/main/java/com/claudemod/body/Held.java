package com.claudemod.body;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Harm;
import com.claudemod.entity.life.Owners;
import com.claudemod.mind.Job;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The keys of the controls as his hands press them: several at once, for as long as he says, his crosshair on what he names.
 * What spares who he's with and what's somebody's, and keeps him off a drop, holds for these as for every job.
 */
public final class Held implements Move {
    /** The game's own, by their ids in its list of controls (Options, without "key."). */
    public static final Set<String> KEYS = Stream.concat(Stream.of("forward", "back", "left", "right", "jump", "sneak", "sprint", "attack", "use", "drop", "swapOffhand", "inventory", "scrollUp", "scrollDown"), IntStream.rangeClosed(1, 9).mapToObj(i -> "hotbar." + i)).collect(Collectors.toCollection(LinkedHashSet::new));
    /** The wheel, by the notch: no key of that list, and a player's all the same. */ private static final Map<String, Integer> WHEEL = Map.of("scrollUp", 1, "scrollDown", -1);
    private static final String VIEW = "only changes what's drawn on a screen";
    /** Those he has another way, or that do nothing in the world. */
    public static final Map<String, String> ELSE = Map.ofEntries(Map.entry("chat", "is your `say`"), Map.entry("command", "is your `say` with a / in front"), Map.entry("pickItem", "is your `hold`"), Map.entry("playerlist", "shows who's online, and you're told that"), Map.entry("advancements", "shows what you hear of in chat as you get it"), Map.entry("socialInteractions", "is for muting people"),
        Map.entry("screenshot", VIEW), Map.entry("togglePerspective", VIEW), Map.entry("smoothCamera", VIEW), Map.entry("fullscreen", VIEW), Map.entry("spectatorOutlines", "is for spectators"), Map.entry("saveToolbarActivator", "is for creative mode"), Map.entry("loadToolbarActivator", "is for creative mode"));

    private String what; private BlockPos at; private Vec3 point; private Entity who; private int hold; private Held then; private String before = ""; private double top = -999;
    private final Set<String> keys = new LinkedHashSet<>(), mods = new LinkedHashSet<>(), no = new LinkedHashSet<>(); private final List<String> said = new ArrayList<>(); private End end;
    private Vec3 from; private float yaw, pitch; private float health; private Map<String, Integer> had; private int levels, lead, n, since = -1, waits, air; private boolean off;
    private Use click; private Keys mine; private Entity foe; private BlockPos mark, /** Where he sees that: a ship's block lies elsewhere. */ shown; private BlockState was;

    /** at or who: what he looks at meanwhile, point: that very point there; neither: where he looks. hold: ticks; 1 is a press. */
    Held(String what, BlockPos at, Vec3 point, Entity who, int hold) { this.what = what; this.at = at; this.point = point; this.who = who; this.hold = Math.max(1, hold); }

    /** Where his view goes over to from there, one spot after another, with the keys still down. */ private List<Vec3> over = List.of(); Held over(List<Vec3> to) { over = to; return this; }
    /** What he points at is on what moves: his eyes and his hand go along with it, and the spots his view goes over to with that. own: they all, as they lie among its own blocks, null till he has looked; lies: the first of them, where that's known. */
    private FarSight.Along along; private List<Vec3> own; private Vec3 lies; Held lies(Vec3 own) { lies = own; return this; }
    private void board(ClaudeEntity g) {
        if (own != null) return; own = List.of(); if (at == null || FarSight.decks(g).isEmpty()) return;
        along = FarSight.along(g, at); if (along == null && point != null && aimed(g, point) instanceof FarSight.Aboard b && b.seen.closerThan(point, 1)) along = FarSight.along(g, b); if (along == null) return;
        var h = lies != null || point != null ? null : Use.aboard(g, g.getEyePosition(), along.block, along.cell()); Vec3 first = lies != null ? lies : point != null ? along.in(point) : h != null ? h.getLocation() : Vec3.atCenterOf(along.block);
        own = Stream.concat(Stream.of(first), over.stream().map(along::in)).toList();
    }
    private void rides(ClaudeEntity g) { if (along == null) return; along.goes(g); at = along.cell(); List<Vec3> now = own.stream().map(along::out).toList(); point = now.get(0); over = now.subList(1, now.size()); }
    /** The keys that go down as these come up: what needs a second one while he's still in the air. */
    Held then(Held next) { then = next; return this; }
    private Stream<Held> all() { return Stream.iterate(this, h -> h != null, h -> h.then); }
    private void next(ClaudeEntity g) { blow(g); mine = null; foe = null; mark = null; before += pressed() + ", then "; what = then.what; at = then.at; point = then.point; who = then.who; hold = then.hold; over = then.over; along = then.along; own = then.own; keys.clear(); keys.addAll(then.keys); mods.clear(); mods.addAll(then.mods); then = then.then; lead = lead(); n = 0; since = -1; }
    /** His eyes, his crouch and what's in his hand are there a tick before a button goes down. */
    private int lead() { return mods.isEmpty() && Stream.of("attack", "use", "drop", "swapOffhand", "scrollUp", "scrollDown").noneMatch(keys::contains) ? 0 : 1; }
    private String pressed() { return (hold > 1 ? "held " : "pressed ") + String.join(" and ", Stream.concat(keys.stream(), mods.stream().map(Held::label)).toList()) + (hold > 1 ? String.format(Locale.ROOT, " for %.1f s", (n - lead) / 20.0) : ""); }

    @Override public String now() { return (hold > 1 ? "holding " : "pressing ") + (what.isBlank() ? "a key" : what) + (then == null ? "" : ", then " + then.now()); }
    @Override public int got() { return n; }
    @Override public double left(ClaudeEntity g) { return Math.max(0, lead + hold - n) + (then == null ? 0 : then.left(g)); }

    // ------------------------------------------------------------------ which keys

    private static String one(String s) { return Window.flat(s).replace(" ", ""); }
    static String label(String key) { return Component.translatable(key).getString(); }
    private static String own(String s) { String w = one(s); return w.equals("crouch") ? "sneak" : Stream.concat(KEYS.stream(), ELSE.keySet().stream()).filter(k -> one(k).equals(w) || one("key." + k).equals(w) || one(label("key." + k)).equals(w)).findFirst().orElse(null); }
    private List<String> named() { return Stream.of(what.split("[,+]")).map(String::strip).filter(s -> !s.isEmpty()).toList(); }
    /** What he named, sorted out; null: all of it is known. */
    private String find(Client c) {
        keys.clear(); mods.clear(); for (String s : named()) { String own = own(s), w = Window.flat(s); if (own != null) { if (ELSE.containsKey(own)) return "that key " + ELSE.get(own); keys.add(own); continue; }
            var all = c.keys.keySet(); List<String> is = all.stream().filter(k -> Window.flat(k).equals(w) || Window.flat(label(k)).equals(w)).toList(); if (is.isEmpty()) is = all.stream().filter(k -> Window.flat(label(k)).contains(w)).toList();
            if (is.size() != 1) return (is.isEmpty() ? "no key is called " + s + ". The game's: " + String.join(", ", KEYS) + ". " : "more than one is called that. ") + list(c, is.isEmpty() ? all : is); mods.add(is.get(0)); }
        return keys.isEmpty() && mods.isEmpty() ? list(c, c.keys.keySet()) : null;
    }
    private static String list(Client c, java.util.Collection<String> l) { return "The mods' keys: " + String.join(" | ", l.stream().map(k -> label(k) + " (" + c.keys.get(k).getModInfos().get(0).getDisplayName() + ")").toList()); }

    // ------------------------------------------------------------------ pressing them

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (end != null) return end; Client c = Client.of(g); if (from == null) all().forEach(h -> h.board(g)); all().forEach(h -> h.rides(g)); if (from == null && !c.sync()) return null;
        if (from == null) {
            if (all().anyMatch(h -> h.named().isEmpty() || h.named().stream().anyMatch(s -> own(s) == null)) && !c.keys()) { c.reading(++waits); return null; } String none = all().map(h -> h.find(c)).filter(java.util.Objects::nonNull).findFirst().orElse(null); if (none != null) return End.cant(none);
            for (String id : all().flatMap(h -> h.mods.stream()).toList()) { Mods.Code code = Mods.of(c.keys.get(id)); if (code == null) { c.reading(++waits); return null; } if (code.keys().isEmpty()) return End.cant("I found nothing in that mod that listens for " + label(id)); }
            if (all().anyMatch(h -> WHEEL.keySet().stream().anyMatch(h.keys::contains)) && !c.wheels()) { c.reading(++waits); return null; }
            if (all().anyMatch(h -> !h.over.isEmpty() && h.at != null && !c.ready(g.level().getBlockState(h.along != null ? h.along.block : h.at).getBlock(), g.getMainHandItem().getItem()))) return null; // (or the mouse went off before the button was down)
            from = g.position(); yaw = g.getYRot(); pitch = g.getXRot(); lead = lead(); note(g, c);
        }
        if (eats(g, k)) return null;
        top = Math.max(top, g.getY()); if (then != null && n >= lead + hold && !off && !Window.up(g) && !(missed() && mine.kept == Keys.SWEEPS && air < 20) && (click == null || !then.keys.contains("use"))) { if (n == lead + hold && (then.keys.stream().anyMatch(keys::contains) || then.mods.stream().anyMatch(mods::contains))) { n++; return null; } next(g); } // (the same key again: it comes up first, "jump; jump" is two presses)
        boolean down = since < 0 && !off && n < lead + hold && !(n > lead && Window.up(g)); /* (a window that opens takes every key off him) */ Vec3 look = aim(g);
        if (!down && since < 0 && missed() && mine.kept == Keys.SWEEPS && air++ < 20 && aimed(g, look) instanceof EntityHitResult h && h.getEntity() == foe) { k.look = look; k.exact = true; left(g, k, h, false); return null; } // (one press, and his sword would have swept somebody beside it: his body jumps first, then the blow goes out)
        if (down) press(g, k, c, look); else if (since < 0) since = 0;
        if (click != null) { click.let = !down; Runnable first = k.work; k.work = null; End e = click.tick(g, k); if (first != null) { Runnable then = k.work; k.work = first; if (then != null) also(k, then); } if (down || k.look == null) k.look = look; if (e != null) { click = null; if (said.size() < 6 && !said.contains(e.says())) said.add(e.says()); note(g, c); } }
        if (down) { n++; return null; }
        if (click != null || !c.sync() || ++since < 4 || !g.onGround() && !g.isInWater() && !g.onClimbable() && !g.isPassenger() && !g.isFallFlying() && !g.getAbilities().flying && ++air < 100) return null; // (what came of it he knows once he's down again)
        String up = said.stream().anyMatch(s -> s.contains("OPEN: ")) ? "" : Window.see(g, this); return up == null ? null : (end = over(g, c, up));
    }
    private void note(ClaudeEntity g, Client c) { had = Job.names(g); levels = g.experienceLevel; health = g.getHealth(); c.fresh(); }

    /** Down to six with a meal on him, and more of this to come than that takes: he lets go, eats and holds on. (Main, 12-26 12:54: 170 s at a crank, his food at 0 and ten health gone, with meat on him.) */
    private boolean eats(ClaudeEntity g, Keys k) {
        if (click != null || since >= 0 || off) return false; Reflex r = Body.of(g).reflex; if (n > lead && n < lead + hold - 60 && (g.onGround() || g.isPassenger()) && r.hungers()) return true;
        return k.exact = r.returns >= 0; // (what he held first, and no second meal)
    }

    private void press(ClaudeEntity g, Keys k, Client c, Vec3 look) {
        k.look = look; k.exact = true; k.sneak = k.off = keys.contains("sneak"); k.sprint = keys.contains("sprint"); for (int i = 0; i < 9; i++) if (n == 0 && keys.contains("hotbar." + (i + 1))) k.slot = i;
        HitResult left = keys.contains("attack") ? aimed(g, look) : null; k.lowers = left instanceof EntityHitResult && !keys.contains("use") && (mine == null || missed());
        if (n < lead) return; boolean first = n == lead; k.his = true; keys.forEach(c::hold);
        if (keys.contains("jump")) { k.jump = true; if (first && !g.isPassenger() && !g.onGround() && !g.isInWater() && !g.onClimbable()) g.tryToStartFallFlying(); } // (LocalPlayer.aiStep: in the air that key opens what he glides with)
        int ahead = (keys.contains("forward") ? 1 : 0) - (keys.contains("back") ? 1 : 0), side = (keys.contains("right") ? 1 : 0) - (keys.contains("left") ? 1 : 0);
        if (ahead != 0 || side != 0) { Vec3 way = Vec3.directionFromRotation(0, Keys.yaw(g, look) + (float) Math.toDegrees(Math.atan2(side, ahead))); String drop = k.sneak || k.jump || !g.onGround() || g.isInWater() || g.isPassenger() ? "" : Fight.drop(g, g.position().add(way.scale(0.5)));
            if (drop.isEmpty()) k.walk = way; else { off = true; no.add("you let go at the edge, " + drop + ": with jump held too you'd go over it"); return; } }
        if (left != null) left(g, k, left, first);
        if (keys.contains("use") && click == null && k.on == null) { /* (Minecraft.startUseItem: not while he digs) */ HitResult on = aimed(g, look); int rest = lead + hold - n; click = new Use(on instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK ? b.getBlockPos() : null, on instanceof EntityHitResult e ? e.getEntity() : null, null, k.sneak, on.getType() == HitResult.Type.MISS && g.getMainHandItem().getUseDuration(g) == 0 ? 1 + (rest - 1) / 4 : 1, rest).here(on); }
        for (String id : mods) if (!c.key(id) && first && keys.stream().noneMatch(WHEEL::containsKey)) no.add("nothing in that mod takes " + label(id) + " as things are, as far as can be told here");
        if ((n - lead) % 4 == 0) WHEEL.forEach((w, by) -> { if (keys.contains(w) && !c.wheel(by)) k.slot = Math.floorMod(g.getInventory().selected - by, 9); }); // (kept turning: five notches a second; what no mod takes moves his hand one slot on)
        if (!keys.isEmpty()) c.held(first ? 0 : 1);
        if (!first) return;
        if (keys.contains("drop")) also(k, () -> { if (!g.getMainHandItem().isEmpty()) { Keys.left(g, ServerboundPlayerActionPacket.Action.DROP_ITEM, BlockPos.ZERO, Direction.DOWN); g.swing(InteractionHand.MAIN_HAND); } }); if (keys.contains("swapOffhand")) also(k, () -> Keys.left(g, ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
        if (keys.contains("inventory")) { if (Window.up(g)) c.close(); else if (g.getVehicle() instanceof HasCustomInventoryScreen v) v.openCustomInventoryScreen(g); else c.pack = true; }
    }
    private static void also(Keys k, Runnable r) { Runnable was = k.work; k.work = was == null ? r : () -> { was.run(); r.run(); }; }

    /** The left button on what his crosshair is on: a creature gets one blow, however long it's held; a block is dug as long as it's down. */
    private void left(ClaudeEntity g, Keys k, HitResult on, boolean first) {
        if (gone(g)) { boolean his = shown.equals(at) && over.isEmpty(); said.add(it() + " is gone"); mark = null; if (his) { off = true; return; } } // (what he had it on: he lets go)
        if (on instanceof EntityHitResult h) { Entity e = h.getEntity(); mark = null;
            String whose = e instanceof OwnableEntity o && o.getOwnerUUID() != null ? "somebody's pet" : Body.order(g).theirs || e instanceof Player ? null : Owners.whose(g, e);
            if (e instanceof Player || whose != null) { no.add(e.getName().getString() + " is where your crosshair is" + (whose == null ? "" : ", " + whose) + ": you didn't strike"); off = e == who; return; }
            if (mine != null && !missed() && foe == e) return; if (g.isUsingItem()) { lost = "your blow at the " + e.getName().getString().toLowerCase(Locale.ROOT) + " didn't go out: you were using your " + Stacks.say(g.getUseItem()) + ", and a click is lost then"; return; } lost = null; foe = e; k.hit = e; mine = k; return; }
        if (!(on instanceof BlockHitResult h) || h.getType() == HitResult.Type.MISS) { if (first) also(k, () -> { Client c = Client.of(g); if (!c.asks(0, InteractionHand.MAIN_HAND)) return; c.tells(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty(g), true); g.swing(InteractionHand.MAIN_HAND); }); return; }
        BlockPos p = h.getBlockPos(); shown = FarSight.cell(h); if (!p.equals(mark)) { mark = p; was = g.level().getBlockState(p); String whose = Body.stays(g, p); if (whose != null) { no.add(it() + " is " + whose + " and stands as it was"); off = shown.equals(at); mark = null; return; } }
        var stands = Harm.on(g, p, shown); if (stands != null) { no.add(stands.getName().getString() + " stands on " + it()); return; }
        k.on = shown; also(k, () -> Body.of(g).left.hold(g, h, first));
    }
    /** His last blow never went out: Keys took it back. */
    private boolean missed() { return mine != null && mine.hit == null; }
    private String it() { return "the " + Way.name(was) + " at " + Job.xyz(shown) + (shown.equals(mark) ? "" : ", on what can move,"); }
    private boolean gone(ClaudeEntity g) { return mark != null && g.level().getBlockState(mark).getBlock() != was.getBlock(); }

    // ------------------------------------------------------------------ where he looks

    /** What his crosshair is on with his eyes there, as the game's client picks it (GameRenderer.pick): the nearer of a creature and a block, and nothing if that one is past its own reach. On a ship it's an Aboard. */
    static HitResult aimed(net.minecraft.server.level.ServerPlayer g, Vec3 eye, Vec3 look) {
        double arm = g.entityInteractionRange(), reach = g.blockInteractionRange(); Vec3 way = look.subtract(eye).normalize(), end = eye.add(way.scale(Math.max(arm, reach))); BlockHitResult b = g.level().clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, g));
        if (b.getType() != HitResult.Type.MISS && !b.getLocation().closerThan(eye, Math.max(arm, reach) + 1)) { b = FarSight.aims(g, g.serverLevel(), eye, way, Math.max(arm, reach)); if (b == null) b = BlockHitResult.miss(end, Direction.getNearest(way.x, way.y, way.z), BlockPos.containing(end)); } if (b.getType() != HitResult.Type.MISS) end = FarSight.seen(b);
        EntityHitResult e = ProjectileUtil.getEntityHitResult(g, eye, end, new net.minecraft.world.phys.AABB(eye, end).inflate(1), x -> !x.isSpectator() && x.isPickable(), eye.distanceToSqr(end)); HitResult on = e != null ? e : b;
        Vec3 at = FarSight.seen(on); return at.closerThan(eye, e != null ? arm : reach) ? on : BlockHitResult.miss(at, Direction.getNearest(way.x, way.y, way.z), BlockPos.containing(at));
    }
    private static HitResult aimed(ClaudeEntity g, Vec3 look) { return aimed(g, g.getEyePosition(), look); }
    /** How far his view is over from what he has the button on, down and to the right. */ private net.minecraft.world.phys.Vec2 path = net.minecraft.world.phys.Vec2.ZERO;
    private Vec3 aim(ClaudeEntity g) {
        Vec3 from = spot(g); if (over.isEmpty() && along == null) return from; Vec3 eye = g.getEyePosition(), on = from.subtract(eye); float tilt = tilt(on), yaw = Keys.yaw(on);
        if (!over.isEmpty()) { double way = net.minecraft.util.Mth.clamp((n - lead) / (double) Math.max(1, Math.min(hold - 3, 20 * over.size())), 0, 1) * over.size(); int i = Math.min((int) way, over.size() - 1); // (a second each, or less; there two ticks before they come up, for a mod to have seen it)
            Vec3 a = i == 0 ? on : over.get(i - 1).subtract(eye), b = over.get(i).subtract(eye); float part = (float) (way - i); yaw = Keys.yaw(a); tilt = net.minecraft.util.Mth.lerp(part, tilt(a), tilt(b)); yaw = net.minecraft.util.Mth.rotLerp(part, yaw, b.horizontalDistance() < 0.05 ? yaw : Keys.yaw(b)); }
        if (along != null) { var was = path; path = new net.minecraft.world.phys.Vec2(tilt - tilt(on), net.minecraft.util.Mth.wrapDegrees(yaw - Keys.yaw(on))); if (n > lead && Client.of(g).grips()) return way(eye, g.getXRot() + path.x - was.x, g.getYRot() + path.y - was.y); } // (with a mod at the mouse only his own hand moves it: that the ship turns under him doesn't)
        if (over.isEmpty()) return from; var had = n > lead ? Client.of(g).drag : net.minecraft.world.phys.Vec2.ZERO; return way(eye, tilt - had.y, yaw - had.x); // (what a mod took of it isn't gone over again)
    }
    private static Vec3 way(Vec3 eye, float tilt, float yaw) { return eye.add(Vec3.directionFromRotation(tilt, yaw).scale(8)); }
    private static float tilt(Vec3 way) { return (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())); }
    private Vec3 spot(ClaudeEntity g) {
        Vec3 eye = g.getEyePosition(), to; if (who == null && at == null) return eye.add(Vec3.directionFromRotation(pitch, yaw).scale(8));
        if (who != null) { if (Keys.reaches(g, who)) return Keys.aim(g, who); to = who.getBoundingBox().getCenter(); } else if (point != null) { if (aimed(g, point).getType() != HitResult.Type.MISS) return point; to = point; } else { BlockHitResult b = com.claudemod.entity.life.FarSight.there(g.level(), at, at) ? Use.sight(g, eye, at) : null; if (b != null) return b.getLocation(); to = Vec3.atCenterOf(at); }
        double[] f = keys.contains("use") ? flies(g.getMainHandItem()) : null; if (f != null && who == null && point == null && com.claudemod.entity.life.FarSight.there(g.level(), at, at)) to = lands(g, eye, to); if (f == null) return to; double t = 0; Vec3 look = to;
        for (int n = 0; n < 4; n++) { Vec3 d = to.subtract(eye).add(0, 0.1, 0).subtract(g.getMainHandItem().getItem() instanceof CrossbowItem ? Vec3.ZERO : Keys.along(g, t)); double flat = d.horizontalDistance(), lo = -1.5, hi = 0.75; if (flat < 1e-4) return to;
            for (int i = 0; i < 24; i++) { double a = (lo + hi) / 2; double[] y = Fight.fly(f[0], f[1], a, flat); if (y == null || y[0] < d.y) lo = a; else hi = a; } double[] y = Fight.fly(f[0], f[1], hi, flat); if (y != null) t = y[1]; /* (what of his own movement it takes along till then) */ hi += Math.toRadians(f[2]); look = eye.add(new Vec3(d.x / flat * Math.cos(hi), Math.sin(hi), d.z / flat * Math.cos(hi)).scale(8)); } // (too far: as far as it goes)
        return look;
    }
    /** Where a flight to that spot ends: on the ground of it, when it's empty; on top of a block that's open above and has another before it, or that he throws himself to with a pearl. Aimed at its middle, half a block under that, a pearl over 20 came down 3 short, and 2 too far for the empty one. */
    private Vec3 lands(ClaudeEntity g, Vec3 eye, Vec3 mid) {
        java.util.function.Predicate<BlockPos> solid = p -> !g.level().getBlockState(p).getCollisionShape(g.level(), p).isEmpty(); if (g.level().getBlockState(at).isAir()) return solid.test(at.below()) ? Vec3.atBottomCenterOf(at) : mid;
        return solid.test(at) && !solid.test(at.above()) && (g.getMainHandItem().getItem() instanceof EnderpearlItem || solid.test(at.relative(Direction.getNearest(eye.x - mid.x, 0, eye.z - mid.z)))) ? Vec3.atBottomCenterOf(at.above()) : mid;
    }
    /** How what's in his hand leaves it: its pace, what it falls a tick, and by how many degrees over his crosshair. null: it doesn't fly, or straight on. (The game's own numbers. shortcut: thrown from a stand; and a mod's thing goes straight on till he has seen one fly.) */
    private double[] flies(ItemStack s) {
        Item i = s.getItem(); if (i instanceof BowItem) return new double[] {Math.max(0.3, 3 * BowItem.getPowerForTime(hold)), 0.05, 0}; if (i instanceof CrossbowItem) return new double[] {3.15, 0.05, 0}; if (i instanceof TridentItem) return new double[] {2.5, 0.05, 0};
        if (i instanceof ThrowablePotionItem) return new double[] {0.5, 0.05, -20}; if (i instanceof ExperienceBottleItem) return new double[] {0.7, 0.07, -20}; return i instanceof EnderpearlItem || i instanceof SnowballItem || i instanceof EggItem ? new double[] {1.5, 0.03, 0} : Flown.SEEN.get(i);
    }

    // ------------------------------------------------------------------ what came of it

    /** Why his click on a creature was lost. */
    private String lost;
    private void blow(ClaudeEntity g) {
        if (lost != null) no.add(lost); lost = null;
        if (missed()) no.add("your blow at the " + foe.getName().getString().toLowerCase(Locale.ROOT) + " didn't go out" + (mine.kept == null ? "" : ": " + mine.kept)); if (mine != null && !missed()) said.add("you struck the " + foe.getName().getString().toLowerCase(Locale.ROOT) + (foe instanceof net.minecraft.world.entity.boss.EnderDragonPart q ? "'s " + q.name : "") + (foe.isAlive() ? "" : ", and that was the end of it")); if (mark != null) said.add(it() + (gone(g) ? " is gone" : " still stands"));
    }
    private End over(ClaudeEntity g, Client c, String up) {
        blow(g); if (then != null) no.add("you didn't get to press " + then.what); List<String> all = new ArrayList<>(no); all.addAll(said);
        if (Stream.of("swapOffhand", "scrollUp", "scrollDown").anyMatch(keys::contains)) all.add("in your hand now: " + Stacks.say(g.getMainHandItem()) + ", in your other hand: " + Stacks.say(g.getOffhandItem())); if (!over.isEmpty() && !c.dragged.isEmpty()) all.add("your mouse went " + Stream.of(c.drag.y < -0.5 ? Math.round(-c.drag.y) + " degrees up" : c.drag.y > 0.5 ? Math.round(c.drag.y) + " degrees down" : "", c.drag.x > 0.5 ? Math.round(c.drag.x) + " degrees to the right" : c.drag.x < -0.5 ? Math.round(-c.drag.x) + " degrees to the left" : "").filter(s -> !s.isEmpty()).collect(Collectors.joining(" and ")) + ", and " + c.dragged + " took that for itself: your view stayed where it was"); all.addAll(Window.came(g, c, had, levels)); all.addAll(Window.missed(c)); if (Math.abs(g.getHealth() - health) > 0.01) all.add(String.format(Locale.ROOT, "health %.1f -> %.1f", health, g.getHealth()));
        double far = g.position().distanceTo(from); if (far > 0.1) all.add(String.format(Locale.ROOT, "you're at %.1f %.1f %.1f now, %.1f from where you were", g.getX(), g.getY(), g.getZ(), far)); if (top - Math.max(from.y, g.getY()) > 1.5) all.add(String.format(Locale.ROOT, "up to y %.0f, %.0f above where you stood", top, top - from.y));
        if (all.isEmpty() && up.isEmpty() && lead > 0 && c.sent.isEmpty()) all.add("nothing came of it that can be shown to you");
        String out = before + pressed() + (all.isEmpty() ? "" : ": " + String.join("; ", all)) + (up.isEmpty() ? "" : ". " + up);
        if (mine == null && !gone(g) && Stream.of("sneak", "jump", "attack").anyMatch(keys::contains)) { var by = g.serverLevel().players().stream().filter(p -> p != g && com.claudemod.entity.life.Whereabouts.seesNow(g, p)).map(p -> p.getGameProfile().getName()).toList(); if (!by.isEmpty()) ClaudeMod.LOGGER.info("[Claude keys] before {}: {}, nothing broken, nobody hurt (Held.over)", by, String.join(" and ", keys)); }
        ClaudeMod.LOGGER.info("[Claude keys] {} (Held.over)", out); return no.isEmpty() ? End.done(out) : End.cant(out);
    }
}
