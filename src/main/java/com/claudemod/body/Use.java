package com.claudemod.body;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Harm;
import com.claudemod.entity.life.Owners;
import com.claudemod.mind.Broken;
import com.claudemod.mind.Job;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The right button: on a block, on a creature, or just with what's in his hand; held as long as the thing wants it. It tells what the game made of it. */
final class Use implements Move {
    private BlockPos block, cell; private Vec3 spot; private Entity who; private String with; private final boolean crouch; private final int hold; private int times;
    private int at, held, done, since = -1; private Walk way; private boolean clicked, holds; private String what; private BlockState was; private Map<String, Integer> had; private List<Item> worn; private ItemStack stack; private float health; private int food, levels; private Map<Holder<MobEffect>, Integer> effects; private Entity rode; private String looks; private String drawn = ""; private boolean slept; private Keys mine; private int cut, came, hits; private String spared; private List<String> all = new ArrayList<>(); private Flown flown; private String there = "it"; private boolean told, here, full, taken; private BlockHitResult given;

    /** block or who: what the click goes on; neither: the thing in his hand. with: what's in that hand; null: as it is, "": nothing. hold: ticks to keep one down that has no end of its own (a bow). */
    Use(BlockPos block, Entity who, String with, boolean crouch, int times, int hold) { this.block = block; this.who = who; this.with = with; this.crouch = crouch; this.times = Math.max(1, times); this.hold = hold; what = who != null ? who.getName().getString() : block != null ? "what's at " + block.toShortString() : with == null || with.isEmpty() ? "what's in your hand" : with; }

    /** The button is up again: what broke him off is no more made up for, and no click follows. (Main, 12-27 03:02, 8 s of it at nothing with his shield in the other hand: 40 clicks, the shield up for 8 s after each) */ boolean let;
    /** With the keys, from where he stands: he goes nowhere for it, the click lands where his crosshair is, and he lets go when he said. */
    Use here(HitResult on) { here = true; if (on instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK) { given = b; spot = com.claudemod.entity.life.FarSight.seen(b); cell = com.claudemod.entity.life.FarSight.cell(b); } if (on instanceof net.minecraft.world.phys.EntityHitResult e) spot = e.getLocation(); return this; }

    /** A window comes up there, and on a ladder or a rope with nothing close under him it would be shut again: once he can click it he looks for a spot close by where he stands (`off`), as a floor beside the ladder he sees only from up there; none: `any` will do. */ private boolean any, off;
    /** What's to be done in that window is done in the tick it opens: he may hang there. */ Use anywhere() { any = true; return this; }
    /** Where it took his click on a block and nothing came of it; null: something did, or there was none. */ Vec3 idle;
    private boolean brief; /** Nobody asks what the window that opens looks like. */ Use brief(boolean on) { brief = on; return this; }
    /** How he wants that door to stand; null: he only clicks. */ private Boolean open; Use open(Boolean open) { this.open = open; return this; }
    private boolean hung(ClaudeEntity g, Vec3 at) { return !any && g.level().getBlockState(BlockPos.containing(at)).is(net.minecraft.tags.BlockTags.CLIMBABLE) && Window.deep(g, g.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(at)); }
    /** Not on the block's middle, but on that very point of it. */ private Vec3 point; Use at(Vec3 point) { this.point = point; return this; } /** That point on a ship, and as it lies among its blocks; and where his click went, as that lies. */ private com.claudemod.entity.life.FarSight.Along along; private Vec3 lies, struck;

    /** With nothing named to click on: where he looked as he first did. His eyes go after what flies, his next click doesn't: each cast fell shorter than the one before, and the catch against his pier. */ private Vec3 aim; private boolean strayed;
    private void back(ClaudeEntity g, Keys k) { if (strayed && aim != null) k.look = g.getEyePosition().add(aim.scale(64)); }
    /** What he pulls in, and where he saw it last; what his hook took hold of, and where that was. */ private final Map<net.minecraft.world.entity.item.ItemEntity, Vec3> pulled = new java.util.LinkedHashMap<>(); private final Map<Entity, String> hooked = new java.util.LinkedHashMap<>();
    /** That click brought the line in. */
    private void pulled(ClaudeEntity g, net.minecraft.world.entity.projectile.FishingHook line) {
        if (line == null || g.fishing == line) return; for (var i : g.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, line.getBoundingBox().inflate(0.1), i -> i.tickCount == 0)) pulled.put(i, i.position());
        if (line.getHookedIn() instanceof net.minecraft.world.entity.item.ItemEntity i) { pulled.put(i, i.position()); if (caught == null) caught = Job.names(g); }
    }
    /** What bit on his line, how often in a row it came back with nothing on it, and what he had when he pulled. */ private int bites, lost, pulls; private Map<String, Integer> caught;
    @Override public int got() { return bites + (flown != null && flown.waits() > 400 ? 1 : 0); } // (half a minute without a bite is nothing wrong)
    /** Something came of it with the one it was for: some of his went, wore or came, it changed or something showed over it, or he threw it at them. Not a click that went by them to his shield or his own mouth. */ boolean took() { return taken || !drawn.isEmpty(); } /** It answered the click, whatever came of that. */ boolean answered() { return hits > 0 && on == null; } /** What showed over it. */ String drawn() { return drawn; }
    @Override public String now() { return down != null ? down.now() : way != null ? way.now() + " to use " + there : flown != null && flown.waits() > 0 ? "waiting for a bite, " + flown.waits() / 20 + " s so far" + (bites > 0 ? ", " + bites + " before that" : "") : flown != null && flown.up() ? "watching what flew from your hand" : times > 1 && since > 20 ? "staying on the " + what + " till it throws you or is yours" : "using " + what + (cut > 0 ? ", broken off " + cut + " times: your hands were needed for something quicker" : ""); }
    /** The button, still down on that block after his first click. */ private Held down; @Override public double left(ClaudeEntity g) { return down == null ? -1 : down.left(g); }
    @Override public End tick(ClaudeEntity g, Keys k) {
        if (down != null) return down.tick(g, k); Client c = Client.of(g);
        if (had == null) { if (block != null && given == null && point != null) along = com.claudemod.entity.life.FarSight.along(g, block); if (along != null) lies = along.in(point); var ship = block == null || given != null ? null : com.claudemod.entity.life.FarSight.on(g, g.serverLevel(), block); if (given == null) cell = block; if (ship != null) { block = ship.getKey(); cell = ship.getValue(); } any |= block == null || g.level().getBlockState(block).getMenuProvider(g.level(), block) == null; if (point != null && wet(g, block)) point = null; /* (no point of water stops his look, only the water there does) */ note(g); }
        pulled.replaceAll((i, at) -> !i.isRemoved() && Keys.open(g, g.getEyePosition(), i.position()) ? i.position() : at); if (g.fishing != null && g.fishing.getHookedIn() instanceof Entity on) hooked.computeIfAbsent(on, x -> "your hook took hold of " + (on instanceof net.minecraft.world.entity.item.ItemEntity i ? Stacks.say(i.getItem()) + " lying" : on.getName().getString()) + " at " + Job.xyz(on.blockPosition()));
        if (let && since >= 0 && !clicked) return End.cant("your hands were needed for something quicker, so the last click of it didn't go out");
        if (!let && (since >= 0 && !clicked || mine != null && mine.dropped)) { cut++; if (with == null && who == null && block == null) with = Stacks.id(stack.getItem()); mine = null; since = -1; at = held = 0; clicked = holds = false; } // (a reflex had his hands: no click came of it, or half a meal. Once more, from the click)
        else if (holds && g.isUsingItem() && !Window.up(g)) { ItemStack s = g.getUseItem(); mine = null; if (s.getUseDuration(g) < 1200 /* (a spyglass ends too, after a minute) */ && !here ? !s.useOnRelease() || g.getUseItemRemainingTicks() > 0 : held < (let && cut + done > 0 ? 0 : hold > 0 ? hold : on != null && g.getUsedItemHand() == InteractionHand.OFF_HAND && s.getUseAnimation() == net.minecraft.world.item.UseAnim.BLOCK ? 0 /* (the click went on to his shield, and nobody asked for that) */ : 20)) { k.use = g.getUsedItemHand(); held++; mine = k; } else { LivingEntity e = Keys.someone(g); if (e == null) e = Harm.release(g); if (e != null) { spared = spared(g, s, e); hits--; g.stopUsingItem(); } /* (with who he's with in the way the string stayed drawn, and this never ended) */ } since = 0; return null; } // (let go by leaving the key alone; a shield a reflex put up isn't this; nor is a key held down once a window is up: it was the smith's trades that opened, his shield went up with the same click, and holding it shut them again five times over, main 12-23 12:48)
        else { mine = null; holds = false; }
        if (flown != null && flown.casts() && Body.of(g).reflex.hungers()) return null; // (down to six he lets go of his rod for a whole meal, then he casts again)
        if (since < 0) {
            if (block != null && !block.equals(cell)) { BlockPos by = com.claudemod.entity.life.FarSight.drives(g, g.serverLevel(), block, cell); if (by != null) cell = by; if (along != null) { along.goes(g); point = along.out(lies); } } // (a ship may drive off while he walks up to it: after it)
            if (with != null && !with.isEmpty() && block == null && who == null && !here && done == 0 && g.isUsingItem() && g.getUseItem().getFoodProperties(g) != null && Stacks.is(g.getUseItem(), with)) { // (his body has begun on just that: the bite is this one's now. It waited for it, clicked with a full stomach, and said nothing of what he ate, or he ate two)
                stack = g.getUseItem().copy(); c.fresh(); came = c.came; c.shut = ""; flown = new Flown(g, false); hits++; clicked = holds = true; since = 0; Body.of(g).reflex.returns = -1; k.use = g.getUsedItemHand(); held++; mine = k; return null; }
            int slot = with == null ? g.getInventory().selected : slot(g); if (with != null) { if (slot < 0 && block == null && who == null && g.getInventory().armor.stream().anyMatch(s -> Stacks.is(s, with))) return End.done("you wear your " + with + " already"); if (slot < 0 && done > 0 && !with.isEmpty()) { all.add("you have no more " + with); return over(g, c, ""); } if (slot < 0) return End.cant(with.isEmpty() ? "both your hands and your pack are full: no empty hand" + (block != null && !crouch ? ", and what's in it makes a difference to the " + Way.name(g.level().getBlockState(block)) + " there. You didn't click" : "") : "there's no " + with + " on you"); }
            if (block != null) there = (point != null ? "that point of " : "") + (!block.equals(cell) || Way.seen(g, cell) ? "the " + Way.name(g.level().getBlockState(block)) + " there" : "what's there, which you haven't seen yet");
            if (who != null && !who.isAlive()) return End.cant(what + " is gone"); Vec3 eye = eye(g, g.position()); Entity fills = fills(g, eye); BlockHitResult hit = block == null ? null : given != null ? given : hit(g, eye); if (here && who != null && !from(g, eye)) return End.cant(what + " is out of your reach"); if (block != null && fills == null && g.level().getBlockState(block).isAir() && (block.equals(cell) && Way.seen(g, cell) || Keys.open(g, g.getEyePosition(), Vec3.atCenterOf(cell)))) return End.cant("there's nothing at " + cell.toShortString());
            if (way != null || !here && (who != null || block != null) && (!from(g, eye) || hung(g, g.position()))) {
                if (way == null) { off = from(g, eye); String kept = ends(g, g.position()); if (near.isEmpty() && kept.startsWith("your")) near = "; from where you began " + kept; way = new Walk(() -> who != null ? who.blockPosition() : cell, 6, v -> from(g, eye(g, v)) && !(off && hung(g, v)), true).why(who != null ? null : v -> ends(g, v)); } End e = way.tick(g, k); boolean by = block != null && Body.stands(g) && cell.closerToCenterThan(eye, 8); /* (not in a leap: up there he was by a chest over a ladder, and the ladder's foot was too far from it) */ if (off && (e == null ? way.strays(cell, 8) : !e.ok())) { any = true; way = null; return null; } if (e == null && by && Way.seen(g, cell) && way.strays(cell, 8)) return End.cant("from nowhere you've seen can you click " + there + shut(g) + (!near.isEmpty() ? near : ends(g, g.position()).isEmpty() ? "" : "; from where you stand " + ends(g, g.position())) + ". You stay where you are: what you haven't seen yet begins farther from it than you could click it"); /* (4 blocks from it, and off up the whole mine for a side of it he hadn't seen: 127 steps, main 12-26 10:38) */ if (e == null) { if (!told && by && way.looks()) { told = true; com.claudemod.ClaudeMod.LOGGER.info("[Claude use] by {}, no spot in what he has seen: {} (Use.tick)", cell.toShortString(), there); Body.tell(g, "You're by " + com.claudemod.mind.Job.xyz(cell) + ", and from nowhere you've seen can you click " + there + shut(g) + ". You look on for such a spot where you haven't been yet, until you're stopped.", true); } return null; } way = null; return e.ok() ? null : e; } // (gravel under snow, for water: he looked for a side of it 36 off in a cave, 30 s, and was told only that he walks there to use it)
            if (open != null) { var is = block == null ? java.util.Optional.<Boolean>empty() : g.level().getBlockState(block).getOptionalValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN); String it = block == null ? "that" : "the " + Way.name(g.level().getBlockState(block)) + " at " + cell.toShortString(); if (is.isEmpty()) return End.cant(it + " doesn't open or shut; you didn't click"); if (is.get().equals(open)) return End.done(it + " is " + (open ? "open" : "shut") + " already: you didn't click"); }
            if (slot != g.getInventory().selected) { k.slot = slot; k.exact = true; return null; } // (only here: on the way his hand is for his meal, or for what he digs with. Taken away every other tick it never got a bite down, and he hardly moved)
            if (fills != null) { who = fills; what = who.getName().getString() + " (in front of that point)"; block = cell = null; point = null; }
            k.look = who != null ? Keys.aim(g, who) : hit == null ? null : spot; k.sneak = crouch; if (g.fishing == null) back(g, k); if (block != null) { String id = com.claudemod.director.Knowledge.id(g.level().getBlockState(block)); what = id.substring(id.indexOf(':') + 1) + " at " + cell.toShortString(); through = through(g, spot); if (wet(g, block)) hit = null; } // (a click goes through water: the bucket finds it by where he looks)
            k.exact = true; k.coast = (block != null || who != null) && !crouch; /* (on a ladder he lets go of the crouch for it) */ if (!c.ready(block == null ? null : g.level().getBlockState(block).getBlock(), who, g.getMainHandItem().getItem())) return null; if (at++ < 1 && !here) return null; HitResult on = hit; struck = hit == null ? null : hit.getLocation(); if (done == 0) stack = g.getMainHandItem().copy(); k.work = () -> { if ((block != null || who != null) && g.isShiftKeyDown() != crouch && cut < 20) return; /* (at an edge he crouches by himself, and a click then passes the table by and eats what's in his hand: 11:04 12-23; or opens a horse's bags where he wanted on it) */ if (flown == null) { note(g); c.fresh(); } /* (from the click on: what everybody read on his way there, and what the way cost him, is no answer to it) */ came = c.came; c.shut = ""; flown = new Flown(g, caught != null); if (aim == null && block == null && who == null && !here) aim = g.getLookAngle(); var line = g.fishing; if (block != null && showed == null) showed = com.claudemod.director.Shown.read(g, g.serverLevel(), block); if (click(g, on)) hits++; pulled(g, line); c.answered = !c.told.isEmpty(); clicked = true; holds = g.isUsingItem(); }; since = 0; return null; // (his eyes and his crouch first, the click a tick later; exact: no meal of his own begins in between and takes the click)
        }
        if (!here && caught == null && (g.fishing != null || flown.lost(g))) { // (a line in the water: he stays at it till something bites, and pulls. A bite is over within two seconds, before he has thought)
            if (flown.line(g, k)) { strayed = true; return null; } boolean bit = flown.bites(g);
            if (bit || flown.lost(g) && ++lost < 5) { if (bit) { bites++; lost = 0; caught = Job.names(g); } else if (flown.waits() > 0) cut++; if (with == null) with = Stacks.id(stack.getItem()); since = -1; at = 0; clicked = false; return null; }
        }
        if (caught != null && Stacks.since(caught, g).isEmpty() && ++pulls < 40) return null; caught = null; pulls = 0; // (it flies to him)
        if ((times == 1 || !here && g.fishing != null) && flown.goes(g, k)) { strayed = true; return null; }
        if (times > 1 && who != null) { boolean up = g.getVehicle() == who; if (up && !owned() && looks.equals(looks()) && ++since < 600) return null; if (up || !looks.equals(looks()) || drawn.equals("hearts")) times = 1; } // (up on one that's nobody's yet he stays till it throws him or is his; and once it's another than it was, the clicks have done what they can: a wolf that was tame by the fourth bone sat down and stood up by turns for the rest of thirty)
        if (times > 0) { back(g, k); k.exact |= times > 1; /* (no meal between two clicks: the next one would break it off) */ if (!c.still(came) && !c.sync() || ++since < (here && (times > 1 || done == 0 && hold > 3) ? 3 : times > 1 ? 4 : 5)) return null; done++;
            if (done == 1 && times == 1 && hold > 5 && held == 0 && block != null && !here && !Window.up(g)) { down = new Held(crouch ? "sneak, use" : "use", cell, spot, null, hold - 5).lies(block.equals(cell) ? null : struck); return null; }
            if (--times > 0 && !let) { since = -1; at = 0; held = 0; clicked = false; return null; } } // (four ticks between two clicks: the game's own pace for a button held)
        String up = Window.see(g, this, brief); return up == null ? null : over(g, c, up);
    }
    /** What he has seen lying full on a side of it. */
    private String shut(ClaudeEntity g) { StringBuilder b = new StringBuilder(); for (Direction d : Direction.values()) { BlockPos p = cell.relative(d); BlockState s = g.level().getBlockState(p); if (Way.seen(g, p) && net.minecraft.world.level.block.Block.isFaceFull(s.getShape(g.level(), p), d.getOpposite())) b.append(b.isEmpty() ? ": " : ", ").append(Way.name(s)).append(d == Direction.UP ? " on top of it" : d == Direction.DOWN ? " under it" : " " + d.getName() + " of it"); } return b.toString(); }
    /** What keeps his hand from it, from a spot. */
    private String near = ""; /* (told of where he had ended up looking for a spot, "5.5 from your eyes", he heard nothing of what was in the way: stage 3993) */
    private String ends(ClaudeEntity g, Vec3 v) { return who != null || cell == null ? "" : Dig.ends(g, eye(g, v), point != null ? point : Vec3.atCenterOf(cell), cell); }
    /** Where his eyes are for that click, when he stands there. */
    private Vec3 eye(ClaudeEntity g, Vec3 at) { return crouch ? at.add(0, g.getEyeHeight(net.minecraft.world.entity.Pose.CROUCHING), 0) : Dig.eye(g, at); }
    /** With his eyes there, he can click it. */
    private boolean from(ClaudeEntity g, Vec3 eye) { Entity fills = fills(g, eye); if (fills != null) return Keys.on(g, eye, Keys.aim(g, eye, fills), fills) != null; if (block != null && g.level().getBlockState(block).isAir()) return Keys.open(g, eye, Vec3.atCenterOf(cell)); /* (nothing to click, but he sees that from there. Between two chests he looked for a spot to click air from: "the nearest you'd get is 0 blocks from it") */ if (block != null) { Vec3 d = eye.subtract(eye(g, Vec3.atBottomCenterOf(cell))); return hit(g, eye) != null && (!g.level().dimensionType().bedWorks() || !g.level().getBlockState(block).isBed(g.level(), block, g) || Math.abs(d.x) <= 3 && Math.abs(d.y) <= 2 && Math.abs(d.z) <= 3); /* (a bed takes nobody from further off, ServerPlayer.bedInRange; where none is slept in it takes a click like any block: he left his cover for it and stood beside the blast) */ } return Keys.on(g, eye, Keys.aim(g, eye, who), who) != null; }

    /** Whose body that point is in, seen from there: whatever spot he clicks it from, his look ends on them (GameRenderer.pick). */
    private Entity fills(ClaudeEntity g, Vec3 eye) { if (point == null || !cell.equals(block)) return null; Vec3 to = point.lerp(eye, 0.01); Entity e = Keys.open(g, eye, to) ? Keys.before(g, eye, to) : null; return e != null && e.getBoundingBox().contains(to) ? e : null; }
    /** How far that point lies inside the block, as a mod's own numbers have it: he goes to the side it's nearest to. 0: it's on a face, or before one. */
    private double deep(ClaudeEntity g) { var s = g.level().getBlockState(block).getShape(g.level(), block); return Stream.of(net.minecraft.core.Direction.values()).mapToDouble(d -> { var h = s.clip(point.relative(d, 1), point, block); return h == null ? 0 : h.getLocation().distanceTo(point); }).min().orElse(0); }
    /** Where the crosshair goes for it. On a ship the block lies elsewhere, and the click with it; he looks to where he sees it. */
    private BlockHitResult hit(ClaudeEntity g, Vec3 eye) {
        if (point != null) { BlockHitResult h = cell.equals(block) ? Dig.clip(g, eye, point) : com.claudemod.entity.life.FarSight.elsewhere(g, g.serverLevel(), eye, point.subtract(eye).normalize(), g.blockInteractionRange()); if (h == null || h.getType() == HitResult.Type.MISS || !h.getBlockPos().equals(block)) return null;
            if (cell.equals(block) && (!h.getLocation().closerThan(eye, g.blockInteractionRange()) || Keys.before(g, eye, h.getLocation()) != null || !h.getLocation().closerThan(point, 0.25 + deep(g)))) return null; spot = point; return h; } // (a point on a face he sees from that face's side only; a quarter: a face can lie a little further in than its cell's)
        if (cell.equals(block)) { BlockHitResult h = sight(g, eye, block); if (h != null) spot = h.getLocation(); return h; }
        var h = aboard(g, eye, block, cell); if (h != null) spot = h.seen; return h;
    }
    /** What of that kind his hand gets at from where he last stood, as it lies, nearest first: the land's and a ship's. */
    static List<BlockPos> round(ClaudeEntity g, java.util.function.Predicate<BlockState> kind) {
        Vec3 at = Body.of(g).stood, eye = Dig.eye(g, at); BlockPos from = BlockPos.containing(at); int r = (int) Math.ceil(g.blockInteractionRange()); var ships = com.claudemod.entity.life.FarSight.decks(g).stream().noneMatch(p -> p.closerThan(from, r + 8)) ? Map.<BlockPos, BlockPos>of() : com.claudemod.entity.life.FarSight.aboard(g, g.serverLevel());
        return Stream.concat(BlockPos.betweenClosedStream(from.offset(-r, -r, -r), from.offset(r, r + 1, r)).filter(p -> kind.test(g.level().getBlockState(p))).map(BlockPos::immutable).filter(p -> sight(g, eye, p) != null), ships.keySet().stream().filter(p -> kind.test(g.level().getBlockState(p)) && aboard(g, eye, p, ships.get(p)) != null))
            .sorted(java.util.Comparator.comparingDouble(p -> ships.getOrDefault(p, p).distSqr(from))).toList();
    }
    /** A point of that block of a ship his crosshair can be on, seen in that cell; null: none in reach. */
    static com.claudemod.entity.life.FarSight.Aboard aboard(ClaudeEntity g, Vec3 eye, BlockPos block, BlockPos cell) {
        for (double x : new double[] {0.5, 0, 1}) for (double y : new double[] {0.5, 0, 1}) for (double z : new double[] {0.5, 0, 1}) { Vec3 d = new Vec3(cell.getX() + x, cell.getY() + y, cell.getZ() + z).subtract(eye).normalize(); BlockHitResult h = com.claudemod.entity.life.FarSight.elsewhere(g, g.serverLevel(), eye, d, g.blockInteractionRange()); if (h == null || !h.getBlockPos().equals(block)) continue; var a = com.claudemod.entity.life.FarSight.aims(g, g.serverLevel(), eye, d, g.blockInteractionRange()); if (a != null && Keys.before(g, eye, a.seen) == null) return a; }
        return null;
    }
    private int slot(ClaudeEntity g) {
        var inv = g.getInventory(); if (with.isEmpty()) { if (inv.getSelected().isEmpty()) return inv.selected; for (int i = 0; i < 36; i++) if (inv.items.get(i).isEmpty()) return i; Class<?> by = block == null ? null : minds(g.level().getBlockState(block).getBlock()); if (crouch || block == null && who == null || by != null && (by == net.minecraft.world.level.block.DecoratedPotBlock.class || !by.getName().startsWith("net.minecraft."))) return -1; // (the game's own take each their kind, a dye, a disc, a candle, and no tool; only the pot takes anything)
            full = true; if (idle(inv.getSelected())) return inv.selected; for (int i = 0; i < 36; i++) if (idle(inv.items.get(i))) return i; return by == null ? inv.selected : -1; } // (upright, a bed, a door, a lever, a villager takes the click with anything in his hand; crouched, that goes to the thing in it. Main, 12-24, 00:56: "no empty hand", at his bed at night)
        return Place.slot(g, t -> Stacks.is(t, with));
    }
    /** Whose code gives that block a say of its own about what's in the hand (BlockBehaviour.useItemOn); null: nobody's, as with a bed, a door or a lever: with his sword in it for an empty one he told a machine to make swords only (main, 12-25 00:03). shortcut: one whose mod listens for the click elsewhere isn't known by this; he hears of it afterwards, by what it shows. */
    private static Class<?> minds(net.minecraft.world.level.block.Block b) {
        try { for (Class<?> k = b.getClass(); k != net.minecraft.world.level.block.state.BlockBehaviour.class; k = k.getSuperclass()) for (var m : k.getDeclaredMethods()) if (m.getName().equals("useItemOn")) return k; return null; } catch (LinkageError e) { return b.getClass(); } // (its class names something only a client has)
    }
    /** A pickaxe or a sword: a right click does nothing with it, whatever it lands on. */
    private static boolean idle(ItemStack s) { return s.canPerformAction(net.neoforged.neoforge.common.ItemAbilities.PICKAXE_DIG) || s.canPerformAction(net.neoforged.neoforge.common.ItemAbilities.SWORD_DIG); }
    private static boolean wet(ClaudeEntity g, BlockPos p) { BlockState s = g.level().getBlockState(p); return !s.getFluidState().isEmpty() && s.getShape(g.level(), p).isEmpty(); }
    /** A point of that block his crosshair can be on, nothing between; null: none in reach. */
    static BlockHitResult sight(ClaudeEntity g, BlockPos p) { return sight(g, g.getEyePosition(), p); }
    static BlockHitResult sight(ClaudeEntity g, Vec3 eye, BlockPos p) { // (air and water have no shape: the whole cell)
        var through = !wet(g, p) ? ClipContext.Fluid.NONE : g.level().getFluidState(p).isSource() ? ClipContext.Fluid.SOURCE_ONLY : ClipContext.Fluid.ANY; var shape = g.level().getBlockState(p).getShape(g.level(), p, net.minecraft.world.phys.shapes.CollisionContext.of(g));
        return Dig.sight(g, eye, p, shape.isEmpty() ? List.of(new AABB(0, 0, 0, 1, 1, 1)) : shape.toAabbs(), through);
    }
    /** What runs or stands between his eyes and that spot, and stops no click: said of one that did nothing (12-25 23:55, a bucket: "right-clicked dirt ...: nothing changed on it", and it was the water over it he meant). */ private String through = "";
    private String through(ClaudeEntity g, Vec3 to) {
        Vec3 eye = g.getEyePosition(); if (to == null || !g.level().getFluidState(BlockPos.containing(eye)).isEmpty()) return ""; BlockPos p = g.level().clip(new ClipContext(eye, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, g)).getBlockPos();
        return p.equals(block) || !wet(g, p) ? "" : ", through " + com.claudemod.director.Knowledge.id(g.level().getBlockState(p)) + " at " + p.toShortString();
    }
    /** What was in his hand had that click too, after what he aimed at. */ private String on; /** And poured or took up something: whatever became of it since. */ private boolean poured; /** What the block showed before it. */ private com.claudemod.director.Shown.Read showed;
    /** The game got as far as what's in the hand with that click: the block took it for itself otherwise. */
    private static boolean reached; static { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent e) -> reached |= e.getUsePhase() == net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK); }
    /** The block never got that click: a mod's own code took it before. */
    private static boolean barred; static { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, true, net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock.class, e -> { if (!e.getLevel().isClientSide()) barred = e.isCanceled() || e.getUseBlock().isFalse(); }); }
    /** Why a click of his set no block. */ private String stops = "";
    /** Who took his last click there, in words, "" for the block itself; the spot where, as a little box a mod draws on a face of it, whose, and how many round it he has tried. */ private String theirs = "", owner; private Vec3 box; private int tried;
    private static String xyz(Vec3 p) { return String.format(java.util.Locale.ROOT, "%.1f %.1f %.1f", p.x, p.y, p.z); }
    /** The next free spot round that box, from where he stands; the lower ones first. (His windmill: the middle of the bearing's side is its box for which way to turn, five clicks and no sail moved.) */
    private boolean beside(ClaudeEntity g) {
        if (here || point != null && box == null) return false; if (box == null) { box = spot; owner = theirs; } Vec3 eye = eye(g, g.position()), way = box.subtract(eye).normalize(), side = Math.abs(way.y) > 0.9 ? new Vec3(1, 0, 0) : way.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(way);
        while (tried < 4) { Vec3 to = box.add(side.scale(tried % 2 == 0 ? 0.35 : -0.35)).add(up.scale(tried++ < 2 ? -0.35 : 0.35)); BlockHitResult h = cell.equals(block) ? Dig.clip(g, eye, to) : com.claudemod.entity.life.FarSight.aims(g, g.serverLevel(), eye, to.subtract(eye).normalize(), g.blockInteractionRange());
            if (h == null || h.getType() == HitResult.Type.MISS || !h.getBlockPos().equals(block)) continue; point = com.claudemod.entity.life.FarSight.seen(h); if (from(g, eye)) return true; }
        point = null; return false;
    }
    /** One right-click as the game's client makes it: a hand after the other, the thing aimed at first, then what's in the hand. */
    private boolean click(ClaudeEntity g, HitResult hit) {
        Client c = Client.of(g); c.mine(); c.another();
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = g.getItemInHand(hand); if (who == null && spares(g, held, hit instanceof BlockHitResult b ? b : null) || !c.asks(1, hand)) return false; if (who != null) { Vec3 spot = (here && this.spot != null ? this.spot : Keys.aim(g, who)).subtract(who.position()); ItemStack had = held.copy(); String is = looks(); InteractionResult r = Keys.click(g, hand, who, spot); if (!c.took()) c.used(who, hand, held); if (r.consumesAction()) { taken |= !ItemStack.matches(had, g.getItemInHand(hand)) || !is.equals(looks()) || g.getVehicle() == who || g.containerMenu != g.inventoryMenu; Keys.swung(g, hand, r); return true; } }
            else if (hit instanceof BlockHitResult b) { BlockState on = g.level().getBlockState(b.getBlockPos()); var ctx = new net.minecraft.world.item.context.UseOnContext(g, hand, b); var it = held.getItem(); boolean first = !crouch || held.isEmpty(); reached = barred = false; InteractionResult r = Keys.click(g, hand, b); boolean took = c.took(); theirs = !barred ? "" : took ? "something of " + c.taker() + "'s" : "something else"; if (!took && first) c.used(on.getBlock(), on, b.getBlockPos(), b, hand, held); if (!took && reached) c.used(it, ctx, held); if (r.consumesAction()) { Keys.swung(g, hand, r); return true; } if (!took && c.ate()) { Keys.swung(g, hand, InteractionResult.SUCCESS); return true; } if (!took && stops.isEmpty()) stops = Place.stops(g, hand, b); if (r == InteractionResult.FAIL) return false; }
            if (g.getItemInHand(hand).isEmpty() && who == null && (!(hit instanceof BlockHitResult b) || b.getType() == HitResult.Type.MISS)) c.tells(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickEmpty(g, hand), true);
            if (!g.getItemInHand(hand).isEmpty()) { if (spares(g, held, null)) return false; var it = held.getItem(); var pour = Broken.aim(g); InteractionResult r = Keys.click(g, hand); if (!c.took()) c.used(it, hand, held); poured |= Broken.poured(g, pour); if (r.consumesAction()) { taken |= hand == InteractionHand.MAIN_HAND && held.getUseAnimation() != net.minecraft.world.item.UseAnim.EAT && held.getUseAnimation() != net.minecraft.world.item.UseAnim.DRINK; if (who != null || block != null) on = Stacks.id(held.getItem()) + (hand == InteractionHand.MAIN_HAND ? " in your hand" : " in your other hand") + (g.isUsingItem() ? ", and that came up" : ""); Keys.swung(g, hand, r); return true; } } }
        return false;
    }

    /** That click would hurt somebody he's with: he doesn't make it. */
    private boolean spares(ClaudeEntity g, ItemStack held, BlockHitResult at) { var e = Harm.click(g, held, at); if (e != null) spared = spared(g, held, e); return e != null; }
    private static String spared(ClaudeEntity g, ItemStack held, LivingEntity e) { return String.format("you didn't use your %s: there it would hurt %s, %.1f blocks off", Stacks.id(held.getItem()), e.getName().getString(), g.distanceTo(e)); }

    // ------------------------------------------------------------------ what came of it

    private boolean owned() { return !(who instanceof OwnableEntity o) || o.getOwnerUUID() != null; }
    private String looks() { return com.claudemod.entity.life.Perception.looks(who); }
    @Override public boolean shown(Entity e, String sign) { if (e != who) return false; if (!sign.isEmpty()) drawn = sign; return true; }
    private void note(ClaudeEntity g) { looks = looks(); had = Job.names(g); worn = g.getInventory().armor.stream().map(ItemStack::getItem).toList(); health = g.getHealth(); food = g.getFoodData().getFoodLevel(); levels = g.experienceLevel; effects = effects(g); rode = g.getVehicle(); slept = g.isSleeping(); was = block == null ? null : g.level().getBlockState(block); }
    /** What holds that chest's lid down, over either half of it: then the game opens no window, and says nothing. */
    private static List<String> lid(Level l, BlockPos at) {
        BlockState s = l.getBlockState(at); if (!(l.getBlockEntity(at) instanceof LidBlockEntity)) return List.of();
        return Stream.of(at, s.getBlock() instanceof ChestBlock && s.getValue(ChestBlock.TYPE) != ChestType.SINGLE ? at.relative(ChestBlock.getConnectedDirection(s)) : at).distinct().filter(p -> ChestBlock.isChestBlockedAt(l, p)).map(BlockPos::above)
            .map(p -> (l.getBlockState(p).isRedstoneConductor(l, p) ? BuiltInRegistries.BLOCK.getKey(l.getBlockState(p).getBlock()).getPath() : "a cat") + " is on top of it, at " + Job.xyz(p)).toList();
    }
    private static Map<Holder<MobEffect>, Integer> effects(ClaudeEntity g) { Map<Holder<MobEffect>, Integer> m = new HashMap<>(); g.getActiveEffects().forEach(e -> m.put(e.getEffect(), e.getAmplifier())); return m; }
    private End over(ClaudeEntity g, Client c, String up) {
        if (spared != null) { if (hits == 0) return End.cant(spared); all.add(spared); }
        if (block != null) { BlockState is = g.level().getBlockState(block); if (is.getBlock() != was.getBlock()) all.add("it's " + (is.isAir() ? "gone" : BuiltInRegistries.BLOCK.getKey(is.getBlock()).getPath()) + " now"); else for (var p : was.getProperties()) if (!was.getValue(p).equals(is.getValue(p))) all.add(p.getName() + " " + was.getValue(p) + " -> " + is.getValue(p)); }
        for (int i = 0; i < worn.size(); i++) { ItemStack s = g.getInventory().armor.get(i); if (!s.isEmpty() && s.getItem() != worn.get(i)) all.add("you wear " + Stacks.say(s) + " now"); }
        String is = looks(), flew = flown.says(); if (!is.equals(looks)) all.add(is.isEmpty() ? "it isn't " + looks + " any more" : "it's " + is + (looks.isEmpty() ? "" : ", was " + looks)); if (!drawn.isEmpty()) all.add(drawn + " over it"); if (!flew.isEmpty()) all.add(flew); if (bites > 0) all.add(bites + (bites == 1 ? " bite" : " bites") + ", pulled in"); all.addAll(hooked.values());
        pulled.forEach((i, at) -> { if (i.isRemoved()) return; boolean open = Keys.open(g, g.getEyePosition(), i.position()); if (open) com.claudemod.entity.life.Perception.shown(g, i); all.add(Stacks.say(i.getItem()) + (open ? " lies at " + Job.xyz(i.blockPosition()) + ", it didn't get to you" : " didn't get to you, you saw it last at " + Job.xyz(BlockPos.containing(at)))); });
        String pack = Stacks.since(had, g); if (!pack.isEmpty()) all.add("your pack: " + pack); else if (with != null && !with.isEmpty() && !ItemStack.isSameItemSameComponents(stack, g.getMainHandItem())) all.add("in your hand now: " + Stacks.say(g.getMainHandItem()));
        if (block == null && who == null && stack != null && stack.has(net.minecraft.core.component.DataComponents.WRITABLE_BOOK_CONTENT)) all.add(Hud.book(stack)); // (his own game opens this one, the server says nothing)
        if (g.getFoodData().getFoodLevel() != food) all.add("food " + food + " -> " + g.getFoodData().getFoodLevel()); if (g.experienceLevel != levels) all.add("levels " + levels + " -> " + g.experienceLevel);
        g.getActiveEffects().forEach(e -> { if (!Integer.valueOf(e.getAmplifier()).equals(effects.get(e.getEffect()))) all.add("on you: " + e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1) + " for " + e.getDuration() / 20 + " s"); });
        if (g.getVehicle() != rode) all.add(g.getVehicle() == null ? "you got off" : "you're in the " + g.getVehicle().getName().getString()); if (g.isSleeping() != slept) all.add(g.isSleeping() ? "you're in the bed" : "you're up"); for (String s : new LinkedHashSet<>(c.told)) all.add("the game says: " + s); all.addAll(Window.missed(c)); if (!c.shut.isEmpty()) all.add(c.shut);
        if (hits == 0 && all.isEmpty() && !c.sent.isEmpty()) all.add("the mod's own side told the server of it: " + c.sent.stream().distinct().limit(3).collect(java.util.stream.Collectors.joining(", "))); // (a spell is cast so: he heard that the game does nothing with it. Main, 12-29 20:42; stage 3990)
        if (!c.drew.isEmpty()) all.add(c.drew); if (hits == 0 && all.isEmpty() && !c.taken.isEmpty()) all.add(c.taken); boolean none = hits == 0 && all.isEmpty(); var food = stack == null ? null : stack.getFoodProperties(g); String why = food != null && !g.canEat(food.canAlwaysEat()) ? "you're not hungry" : stops, hurt = Math.abs(g.getHealth() - health) > 0.01 ? String.format("health %.1f -> %.1f", health, g.getHealth()) : ""; // (a blow that fell meanwhile is no sign the click did anything)
        if (hits > 0 && showed != null && g.level().getBlockState(block).getBlock() == was.getBlock()) { String now = com.claudemod.director.Shown.since(showed, com.claudemod.director.Shown.read(g, g.serverLevel(), block)); if (!now.isEmpty()) all.add(now); } // (a machine's filter, set by a click with a thing that stays in his hand: "right-clicked basin. Your pack is as it was", main 12-25 00:03)
        if (!hurt.isEmpty()) all.add(hurt); if (hits > 0 && hits < done) all.add(done - hits + " of " + done + " clicks did nothing" + (why.isEmpty() ? "" : ": " + why));
        if (block != null && g.containerMenu != g.inventoryMenu) { c.boxed = g.containerMenu; c.had = Stacks.on(g); c.box = cell; /* (a ship's goes in no book of his: it isn't there next time) */ String whose = Owners.whose(g, block); if (whose != null) all.add("it's " + whose + "'s"); }
        if (on != null && c.over()) all.add("the click went on to the " + on + ", and what that opened lies on top: with an empty hand you'd have only what " + what + " opened");
        if (up.isEmpty() && block != null) all.addAll(lid(g.level(), block));
        boolean same = !none && !poured && up.isEmpty() && (on != null || block != null || who != null) && all.stream().allMatch(hurt::equals), past = same && on != null && block != null, lost = !theirs.isEmpty() && on == null && (same || none && !poured && up.isEmpty()); if (lost && done == 1 && beside(g)) { all.clear(); times = 1; done = hits = at = 0; since = -1; clicked = false; return null; }
        if (same && !past && block != null) idle = spot; if (lost) all.add(theirs + " took that click for itself, " + (box != null ? "there and beside it" : "at " + xyz(spot)) + ", so the " + Way.name(was) + " didn't get it, and nothing changed on it that you can see"); else if (same) all.add(on == null && who != null ? "it answered the click, and nothing of yours went or came" : on == null ? "it took the click, and nothing changed on it that you can see" : (past ? "nothing changed on it: " : "") + "the click went on to the " + on + (past && crouch && g.getMainHandItem().isEmpty() ? ": crouched, a block takes no click of its own while there's anything in either hand" : "")); // (an axe with a shield in the other hand strips only crouched, AxeItem.playerHasShieldUseIntent: five times "right-clicked jungle_log. Your pack is as it was", main 12-24 23:57)
        String sits = (who != null ? Stream.of(who) : Stream.of(block, cell).filter(java.util.Objects::nonNull).distinct().flatMap(q -> g.level().getEntitiesOfClass(Entity.class, new net.minecraft.world.phys.AABB(q), e -> !(e instanceof net.minecraft.world.entity.Mob || e instanceof net.minecraft.world.entity.vehicle.VehicleEntity)).stream()).distinct()) /* (a seat that's a block: what carries them stands in its cell, a horse or a cart there only passes) */.filter(e -> e != g.getVehicle()).flatMap(e -> e.getPassengers().stream()).map(e -> e.getName().getString()).collect(java.util.stream.Collectors.joining(", ")); if (!sits.isEmpty()) what += " (" + sits + " sits on it)";
        if (box != null && point != null) what += ", beside the spot at " + xyz(box) + " where " + owner + " takes a click for itself"; if (same || none) { what += through; BlockPos top = block == null || !block.equals(cell) ? null : block.above(); if (top != null && Way.seen(g, top) && !g.level().getBlockState(top).isAir()) what += " (on top of it: " + Way.name(g.level().getBlockState(top)) + ")"; } String out = "right-clicked " + what + (full ? " with " + Stacks.id(stack.getItem()) + " in your hand, as none is free and your pack is full" : "") + (done > 1 && bites == 0 ? " " + done + " times" : "") + (all.isEmpty() ? "" : ": " + String.join("; ", all)) + (up.isEmpty() ? "" : ". " + up); ClaudeMod.LOGGER.info("[Claude use] {} (Use.over)", out);
        if (none && up.isEmpty() && !why.isEmpty() && block == null && who == null) return End.done("you're full already: food " + g.getFoodData().getFoodLevel() + (hurt.isEmpty() ? "" : "; " + hurt));
        return past || lost ? End.cant(out) : none && up.isEmpty() ? End.cant("the game does nothing with a right-click on " + what + " with " + (g.getMainHandItem().isEmpty() ? "an empty hand" : Stacks.id(g.getMainHandItem().getItem())) + (crouch ? ", crouched" : "") + (why.isEmpty() ? "" : ": " + why) + (hurt.isEmpty() ? "" : "; " + hurt)) : End.done(out);
    }
}
