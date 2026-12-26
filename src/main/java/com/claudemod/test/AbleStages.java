package com.claudemod.test;

import java.util.Map;

/** What a player can do by the game's own lists (its advancements, stats, windows, items, blocks and creatures), a call of his a line, as PackTry reads them. */
final class AbleStages {
    private AbleStages() {}
    static final Map<Integer, String> ALL = Map.ofEntries(
        // What the game works out itself from what lies in the grid is written nowhere: he hears that, not that it can't be, and by hand it goes. (Before: "tipped_arrow isn't made in a crafting grid".)
        Map.entry(3464, """
            /clear @s
            /setblock ~2 ~ ~ crafting_table
            craft tipped_arrow => !isn't made in a crafting grid
            craft tipped_arrow => works out tipped_arrow itself
            craft suspicious_stew => works out suspicious_stew itself
            craft glass => glass.*smelting of sand
            /give @s arrow 8
            /give @s lingering_potion[potion_contents={potion:"minecraft:poison"}]
            use block ~2 ~ ~ => OPEN: Crafting
            put arrow in 1-4 x4 => -4 arrow
            put lingering_potion in 5 => put 1
            put arrow in 6-9 x4 => -4 arrow
            take 0 => \\+8 .*arrow
            press close
            /clear @s
            /give @s leather_boots
            /give @s red_dye
            use block ~2 ~ ~ => OPEN: Crafting
            put leather_boots in 1 => put 1
            put red_dye in 2 => put 1
            take 0 => leather_boots
            press close
            /data get entity @s Inventory => dyed_color
            /clear @s
            /give @s stone_pickaxe[damage=100]
            /give @s stone_pickaxe[damage=90]
            use block ~2 ~ ~ => OPEN: Crafting
            put stone_pickaxe in 1 x1 => put 1
            put stone_pickaxe in 2 x1 => put 1
            take 0 => stone_pickaxe
            press close
            /clear @s => Removed 1 item"""),
        // So many different ones of a kind, one after the other; `times` stays with the same one. (Before: the second wheat went to the cow that was in love already.)
        Map.entry(3465, """
            /clear @s
            /summon cow ~2 ~ ~1 {NoAI:1b}
            /summon cow ~5 ~ ~-2 {NoAI:1b}
            /summon cow ~8 ~ ~3 {NoAI:1b}
            /give @s wheat 5
            wait 5
            use {"on":"cow","with":"wheat"} => -1 wheat
            use {"on":"cow","with":"wheat","times":2} => ^CAN'T
            /execute if entity @e[type=cow,distance=..24,nbt=!{InLove:0}] => 1
            use {"on":"2 cow","with":"wheat"} => ^(?!CAN'T).*2 different ones took it.*-2 wheat
            /execute if entity @e[type=cow,distance=..24,nbt=!{InLove:0}] => 3
            use {"on":"2 cows","with":"wheat"} => ^CAN'T.*none of the 3
            /summon cow ~2 ~ ~-3 {NoAI:1b}
            /summon cow ~4 ~ ~-4 {NoAI:1b}
            /summon cow ~6 ~ ~-4 {NoAI:1b}
            wait 5
            use {"on":"6 cow","with":"wheat"} => ^(?!CAN'T).*2 different ones took it.*you have no more wheat
            /kill @e[type=cow]
            /kill @e[type=experience_orb]
            /summon sheep ~-2 ~ ~1 {NoAI:1b}
            /summon sheep ~-5 ~ ~-2 {NoAI:1b,Sheared:1b}
            /summon sheep ~-8 ~ ~2 {NoAI:1b}
            /summon sheep ~-3 ~ ~5 {NoAI:1b}
            /give @s shears
            wait 5
            use {"on":"9 sheep","with":"shears"} => ^(?!CAN'T).*3 different ones took it, 1 didn't
            /execute if entity @e[type=sheep,distance=..24,nbt={Sheared:1b}] => 4
            /kill @e[type=sheep]
            /kill @e[type=item]
            use {"on":"2 sheep","with":"shears"} => you see no"""));
}
