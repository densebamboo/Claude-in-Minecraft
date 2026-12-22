package com.claudemod.entity.life;

import java.util.List;

/** One step of a plan Claude made: a skill with a target ("oak_log", "iron_pickaxe", "them") and a count. */
public final class Skills {
    private Skills() {}

    /** where: near_you (around Claude), near_them (around the player), looked_at (what the player is looking at). */
    public record Step(String skill, String target, int count, String where, Why why) {
        public Step(String skill, String target, int count) { this(skill, target, count, "near_you", null); }
        public Step(String skill, String target, int count, String where) { this(skill, target, count, where, null); }
        @Override public String toString() { return "Step[skill=" + skill + ", target=" + target + ", count=" + count + ", where=" + where + "]"; }
    }
    /** What a step was queued for, carried with it: the queue drops the step once that no longer holds (ClaudeLife.staleSteps). A stone axe out of his chest "with nothing to fight with" for a pile, the pile collected and a diamond sword made meanwhile, still walked 70 off through a dark cave at night: rehearsal s1-71d160c0-1 14:01:59-14:03:23, 20 -> 6 HP; stage 2781. */
    public record Why(String what, java.util.function.Predicate<com.claudemod.entity.ClaudeEntity> holds) {}
    /** Steps to disk and back: their order, the job set aside and their standing rules outlive a restart (ClaudeLife.saveStanding). */
    public static net.minecraft.nbt.ListTag save(java.util.Collection<Step> steps) {
        var l = new net.minecraft.nbt.ListTag();
        for (Step s : steps) { var t = new net.minecraft.nbt.CompoundTag(); t.putString("skill", s.skill()); t.putString("target", s.target() == null ? "" : s.target()); t.putInt("count", s.count()); t.putString("where", s.where() == null ? "near_you" : s.where()); l.add(t); }
        return l;
    }
    public static List<Step> load(net.minecraft.nbt.ListTag l) {
        List<Step> out = new java.util.ArrayList<>();
        for (int i = 0; i < l.size(); i++) { var t = l.getCompound(i); out.add(new Step(t.getString("skill"), t.getString("target"), t.getInt("count"), t.getString("where"))); }
        return out;
    }

    /** Ordinary player skills, always available. (A method, not a constant: a constant's value survives a live code push, a method body doesn't.) */
    public static List<String> player() {
        return List.of(
            "obtain", "gear_up", "shelter", "sleep", "collect", "dig_down", "strip_mine", "explore_cave", "explore", "ender_pearls", "barter", "craft", "smelt", "build_my_place", "plant_saplings", "adopt_place", "start_mine", "retrieve_stash", "build_here", "watch_build", "copy_me", "build_blueprint", "design", "until", "design_build", "farm", "harvest", "fish", "loot", "blaze_rods", "find_stronghold", "light_end_portal", "fight_dragon", "buried_treasure", "search_houses", "village_food", "village_beds", "village_iron", "make_obsidian", "build_portal", "complete_portal", "enter_portal", "find_fortress", "build_highway", "stair_steps",
            "enchant", "anvil", "brew", "drink", "fight", "look_in", "sort_chests", "eat", "light_up", "light_mine", "return_drops", "recover_drops", "recover_left", "pick_up", "dig_at", "bend_rule", "place_at", "undo", "when", "scoop_at", "use_on", "use_entity", "use_item", "hold", "toss", "gui", "find", "look_up", "ride", "write", "drop_down", "move", "ask", "carve", "store", "wear", "take_off", "take_from_chest", "give", "place", "go_to", "follow", "wait");
    }

    public static final List<String> PLAYER = player();

}
