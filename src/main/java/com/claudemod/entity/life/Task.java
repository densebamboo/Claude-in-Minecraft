package com.claudemod.entity.life;

import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;

/** One concrete step of Claude playing the game. WorkGoal executes them in order. */
public sealed interface Task {
    /** Walk until within {@code within} blocks of pos. */
    record GoTo(BlockPos pos, double within) implements Task {}
    /** Mine a block like a player: walk in reach, swing, crack, break, keep the drops. */
    record Break(BlockPos pos) implements Task {}
    /** Place a block (or plant a seed) from his inventory. */
    record Place(BlockPos pos, Item item, net.minecraft.core.Direction facing, net.minecraft.world.level.block.state.BlockState want) implements Task { public Place(BlockPos pos, Item item) { this(pos, item, null, null); } public Place(BlockPos pos, Item item, net.minecraft.core.Direction facing) { this(pos, item, facing, null); } } // want: the state a build plans there (a stair's facing, a door's hinge); his click is chosen to give it (WorkGoal.placeAimed) // facing: which way a chest's or furnace's front is to look (null: whatever the spot suggests)
    /** Open or close a door. */
    record UseDoor(BlockPos pos, boolean open) implements Task {}
    /** Open a chest, take a stack (take=true) or leave one item of {@code leave}, close it. */
    record Chest(BlockPos pos, boolean take, Item leave, int max) implements Task { public Chest(BlockPos pos, boolean take, Item leave) { this(pos, take, leave, Integer.MAX_VALUE); } } // max: how many of that item to take (what was asked for, not the chest's whole stock)
    /** Put everything he doesn't need into a chest. */
    record Deposit(BlockPos pos) implements Task { public Deposit { StackTraceElement[] st = Thread.currentThread().getStackTrace(); com.claudemod.ClaudeMod.LOGGER.info("[Claude chest] trip to {} queued by {}", pos == null ? "?" : pos.toShortString(), st.length > 2 ? st[2].getFileName() + ":" + st[2].getLineNumber() + " " + st[2].getMethodName() : "?"); } } // (which rule sent him to a chest: the user, "no debugging without exact logs")
    /** Load a furnace with input and fuel, wait for it, take the results. */
    record Smelt(BlockPos pos, Item input, int count) implements Task {}
    /** Put items and fuel into a furnace and walk away (it cooks while he does other things). */
    record FurnaceLoad(BlockPos pos, Item input, int count) implements Task {}
    /** Go back to a loaded furnace, wait for it to finish, and take the results. */
    record FurnaceTake(BlockPos pos) implements Task {}
    /** Fight an entity until it dies or he gives up. */
    record Attack(UUID target, int maxTicks) implements Task {}
    /** Get away from the mobs on him (low health, unarmed against a crowd, a creeper), toward the player; then heal up. */
    record Flee(int maxTicks) implements Task {}
    /** To the edge of the cell he stands in, toward the cell beside it, sneaking (the game holds a sneaking player on his block): a player's lean to look down past a lip, into a hole among grown crops. */
    record Edge(BlockPos cell, BlockPos toward) implements Task {}
    /** Turn dirt or grass into farmland with a hoe. */
    record Till(BlockPos pos) implements Task {}
    /** Throw items to the player, the way players hand each other things. */
    record Toss(Item item, int count, java.util.function.Predicate<net.minecraft.world.item.ItemStack> only, java.util.UUID to) implements Task { public Toss(Item item, int count) { this(item, count, null, null); } public Toss(Item item, int count, java.util.function.Predicate<net.minecraft.world.item.ItemStack> only) { this(item, count, only, null); } } // to: the player it is for (null: the one he is with); // only: which stacks of that item (a potion by what's in the bottle); null: any
    /** Eat something to heal, or drink a potion (only: which bottle of that item, by what it holds; null any). */
    record Eat(Item food, java.util.function.Predicate<net.minecraft.world.item.ItemStack> only) implements Task { public Eat(Item food) { this(food, null); } }
    /** Pillar up {@code steps} blocks by placing blocks under himself; steps < 0 mines his pillar back down. */
    record Pillar(int steps) implements Task {}
    /** A drop off a ledge (4+ down) or a jump over a gap, from the lip cell to the landing (kind Leaps.DROP / WALK_JUMP / SPRINT_JUMP; down and hp as planned): ActionPath plans it, Leaps does it. */
    record Leap(BlockPos from, BlockPos land, int kind, int down, float hp) implements Task {}
    /** While tunnelling: if the tunnel broke into a cave, go explore it, then come back. */
    record CheckForCave() implements Task {}
    /** A torch on the side of a block (the wall is in direction {@code wall} from pos). */
    record WallTorch(BlockPos pos, net.minecraft.core.Direction wall) implements Task {}
    /** Look around and mine any ore he can see within {@code radius} (strip-mine walls, cave walls). */
    record MineVisibleOres(int radius) implements Task {}
    /** Walk over nearby dropped items so they get picked up. */
    record Pickup(int maxTicks) implements Task {}
    /** A step of his mine just dug: seal any wall/floor/ceiling opening into a cave so the mine stays an enclosed tube. */
    record SealStep(net.minecraft.core.BlockPos feet, net.minecraft.core.Direction dir, int width, int tall) implements Task {}
    /** Done with a tree: look it over and go back for any log still standing (a player doesn't leave floating tops). */
    record FinishTree(net.minecraft.core.BlockPos base, int round) implements Task {}
    record ChopTree(net.minecraft.core.BlockPos base, int round) implements Task {} // one tree, taken down like a player (WorkGoal.doChopTree)
    /** A sapling back where a felled tree stood, once the leaves have dropped one. */
    record Replant(net.minecraft.core.BlockPos pos, int tries) implements Task { public Replant(net.minecraft.core.BlockPos pos) { this(pos, 0); } }
    /** Stand still for a while (looking around, or at the player if {@code atPlayer}). */
    record Wait(int ticks, boolean atPlayer) implements Task {}
    /** Fish with a rod like a player: cast at the water, wait for the bite, reel in; until {@code catches} or the time runs out. */
    record Fish(BlockPos water, int catches, int maxTicks) implements Task {}
    /** The End fight, ticked every tick (DragonFight.tick): the crystals, then the dragon. */
    record Dragon(int maxTicks) implements Task {}
    /** Nether travel the way players do it (WorkGoal.doBore): straight through, an L along the axes at feet height y; rock dug 1x2, gaps and lava floored, rails over lava, lava that shows plugged. */
    record Bore(BlockPos goal, int y) implements Task {}
    /** Straight up out of the ground (WorkGoal.doShaft): the block over his head dug, a jump, a block under his feet, from the rock cell at {@code foot} to the land at {@code top}; a step aside where what's over him would come down on him. */
    record Shaft(BlockPos foot, int top) implements Task {}
    /** Blaze rods the way players farm a spawner (WorkGoal.doPocket): walled into the cell beside the cage (FortressFight.pocketAt), the blazes hit as they come to the window over it, till {@code goal} rods are on him. */
    record Pocket(BlockPos spawner, BlockPos cell, int goal, int maxTicks, boolean guard) implements Task { public Pocket(BlockPos spawner, BlockPos cell, int goal, int maxTicks) { this(spawner, cell, goal, maxTicks, false); } } // guard: no rods job, only his cover while they're on him
    /** A right-click the way a player makes one (WorkGoal.doUse): on a block from in reach and sight of it (pos), on a creature from beside it (entity), or in the air (neither), with that item in hand (null: an empty hand), {@code times} over; in the air with {@code hold} (ticks, 0: as long as the thing itself wants) the button is kept down that long; what came of it goes to Hands.done for the step that asked. */
    record Use(BlockPos pos, UUID entity, Item item, int times, boolean sneak, int hold) implements Task { public Use(BlockPos pos, UUID entity, Item item, int times, boolean sneak) { this(pos, entity, item, times, sneak, 0); } public Use(BlockPos pos, UUID entity, Item item, int times) { this(pos, entity, item, times, false); } }
    /** Riding what he's mounted on (a boat, a saddled horse, a pig, a strider, a camel) to a spot: steered straight at it with a rider's own inputs. */
    record Ride(BlockPos to) implements Task {}
    /** Across water (or ice) by boat: from the shore cell, the boat put on at launch, steered through the way's points, out onto landing, the boat taken back up (WorkGoal.doBoat). */
    record Boat(BlockPos shore, BlockPos launch, java.util.List<BlockPos> way, BlockPos landing, boolean stayOn) implements Task {} // stayOn: the plan ran out on the water (the loaded land's edge): he stays in at landing, the rest planned from the boat
}
