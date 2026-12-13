package com.claudemod.director;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.life.Task;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;

import java.util.*;

/**
 * "what's in my chests?": their chests opened and read out, the player's way (request bench 57 by chat 12-13: their chest by
 * them in his sight, he answered from his own chest's record, "not sure ... want me to check?"). The chest at the spot they name,
 * else the one they look at, else every chest in his sight within 8 of them (his own storage too when they say "your"): he walks
 * to each, opens it in reach, and says what's in each, counted by item.
 */
final class ChestLook {
    private ChestLook() {}
    private static final Map<UUID, Object[]> RUN = new HashMap<>(); // {the chests left to open, what each held}

    @SuppressWarnings("unchecked")
    static String step(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        if (!(g.level() instanceof ServerLevel level)) return null;
        Object[] run = RUN.get(g.getUUID());
        if (run == null || !st.target().startsWith("@")) {
            List<BlockPos> want = new ArrayList<>(); String t = st.target() == null ? "" : st.target().toLowerCase(Locale.ROOT);
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(-?\\d+)\\s+(-?\\d+)\\s+(-?\\d+)").matcher(t);
            if (m.find()) want.add(new BlockPos(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))));
            else if ("looked_at".equals(st.where()) && player != null) { BlockPos lk = com.claudemod.entity.life.WatchBuild.lookedAt(g, player); if (lk != null) want.add(lk); }
            if (want.isEmpty()) { boolean his = t.matches("(?s).*\\b(your|yours|his)\\b.*"); BlockPos near = player != null ? player.blockPosition() : g.blockPosition();
                for (BlockPos q : BlockPos.betweenClosed(near.offset(-8, -3, -8), near.offset(8, 3, 8))) { if (!(level.getBlockState(q).getBlock() instanceof ChestBlock)) continue;
                    boolean mine = g.storageChests.contains(q) || g.myStations.contains(q); if (mine != his) continue; // (theirs when they say "my", his own when "your")
                    if (!ClaudeLife.canSee(g, level, q) && q.distSqr(g.blockPosition()) > 6 * 6) continue; if (want.size() < 6) want.add(q.immutable()); } }
            want.removeIf(q -> !(level.getBlockEntity(q) instanceof Container));
            if (want.isEmpty()) return "failed: no chest of theirs in my sight near them to look in (point at one, or say where)";
            run = new Object[] {new ArrayDeque<>(want), new ArrayList<String>()}; RUN.put(g.getUUID(), run);
        }
        ArrayDeque<BlockPos> left = (ArrayDeque<BlockPos>) run[0]; List<String> said = (List<String>) run[1];
        while (!left.isEmpty()) {
            BlockPos q = left.peek();
            if (!(level.getBlockEntity(q) instanceof Container box)) { left.poll(); continue; }
            if (g.getEyePosition().distanceToSqr(q.getCenter()) > 4.5 * 4.5) { BlockPos to0 = ClaudeLife.standNear((net.minecraft.server.level.ServerLevel) g.level(), q.getCenter(), 2); g.tasks.add(new Task.GoTo(to0 != null ? to0 : q, to0 != null ? 0.8 : 2.5)); /* (a spot beside it: a GoTo at the chest block ended at once 4.3 off and looped) */ g.skillQueue.addFirst(new Skills.Step(st.skill(), "@" + left.size(), st.count(), st.where())); return "over to the chest at " + q.toShortString() + " to look in it"; }
            left.poll(); g.getLookControl().setLookAt(q.getCenter()); g.swing(net.minecraft.world.InteractionHand.MAIN_HAND); // (opened in reach: what a player sees)
            Map<String, Integer> n = new LinkedHashMap<>(); for (int i = 0; i < box.getContainerSize(); i++) { ItemStack s = box.getItem(i); if (!s.isEmpty()) n.merge(s.getHoverName().getString().toLowerCase(Locale.ROOT), s.getCount(), Integer::sum); }
            StringBuilder sb = new StringBuilder(); for (var e : n.entrySet()) sb.append(sb.length() > 0 ? ", " : "").append(e.getValue()).append(" ").append(e.getKey());
            said.add((said.isEmpty() && left.isEmpty() ? "" : "at " + q.getX() + " " + q.getY() + " " + q.getZ() + ": ") + (n.isEmpty() ? "nothing" : sb.toString()));
            ClaudeMod.LOGGER.info("[Claude chest] looked in the chest at {}: {} (ChestLook)", q.toShortString(), n.isEmpty() ? "empty" : sb);
        }
        RUN.remove(g.getUUID());
        String line = (said.size() == 1 ? "your chest has " : "your chests: ") + String.join("; ", said);
        if (player != null) ClaudeChat.say(player, line, "look_in: what's in their chests");
        return "done: " + line;
    }
}
