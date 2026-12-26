package com.claudemod.test;

import java.util.Map;

/** What a player can do by the game's own lists (its advancements, stats, windows, items, blocks and creatures), a call of his a line, as PackTry reads them. */
final class AbleStages {
    private AbleStages() {}
    static final Map<Integer, String> ALL = Map.ofEntries(
        // A line in the water: he stays at it till the float is pulled under, and pulls. (Before: `use` was over once the float lay still, and a bite is over before he has thought.)
        Map.entry(3460, """
            /clear @s
            /fill ~1 ~-5 ~-6 ~14 ~-1 ~6 stone
            /fill ~2 ~-4 ~-5 ~13 ~-1 ~5 water
            /give @s fishing_rod[enchantments={levels:{"minecraft:lure":5}}]
            wait 20
            use {"on":"~3 ~-1 ~","with":"fishing_rod"} => ^(?!CAN'T).*your pack: .*\\+\\d
            /execute if entity @e[type=fishing_bobber,distance=..40] => failed
            use {"on":"~3 ~-1 ~","with":"fishing_rod","times":3} => ^(?!CAN'T).*3 bites.*\\+\\d
            # the key alone is a press and no more; the line that's out from it is pulled in, and he casts again
            key {"what":"use","at":"~3 ~-1 ~"} => there it stays
            use {"on":"~3 ~-1 ~","with":"fishing_rod"} => ^(?!CAN'T).*1 bite, pulled in.*\\+\\d
            # something quicker has his hand meanwhile, and the line is gone: once more
            /item replace entity @s weapon.offhand with shield
            cut use {"on":"~3 ~-1 ~","with":"fishing_rod"} => ^(?!CAN'T).*1 bite, pulled in.*\\+\\d
            use {"on":"~1 ~-1 ~4","with":"fishing_rod"} => there it stays"""),
        // A click where his crosshair is on a creature, a spyglass for as long as he says, and a mod's thrown thing in its own arc, once he has seen it fly. (Before: always the piece nearest his eyes; a whole minute; aimed straight.)
        Map.entry(3461, """
            /clear @s
            /summon armor_stand ~2 ~ ~ {NoGravity:1b,ArmorItems:[{id:"iron_boots",count:1},{},{},{id:"iron_helmet",count:1}]}
            wait 5
            key {"what":"use","at":"~2.5 ~0.3 ~0.5"} => \\+1 iron_boots
            key {"what":"hotbar.2"}
            key {"what":"use","at":"~2.5 ~1.8 ~0.5"} => \\+1 iron_helmet
            /kill @e[type=armor_stand]
            /clear @s
            key {"what":"hotbar.1"}
            /give @s othermod:bolas 3
            key {"what":"use","at":"~9 ~ ~"} => flew from
            /kill @e[type=item]
            key {"what":"use","at":"~9 ~ ~"} => flew from
            /execute positioned ~9 ~ ~ if entity @e[type=item,distance=..1.3] => passed
            /kill @e[type=item]
            key {"what":"use","at":"~6 ~ ~3"} => flew from
            /execute positioned ~6 ~ ~3 if entity @e[type=item,distance=..1.3] => passed
            /clear @s
            /give @s spyglass
            /effect give @s luck 10
            use {"with":"spyglass","hold":2} => right-clicked spyglass
            /execute if entity @s[nbt={active_effects:[{id:"minecraft:luck"}]}] => passed"""),
        // On a mount that walks on lava, over lava. (Before: "you stopped: there's lava".)
        Map.entry(3462, """
            /forceload add ~-40 ~-20 ~70 ~20
            wait 20
            /effect give @s fire_resistance 600
            /fill ~-6 ~37 ~-6 ~36 ~39 ~6 stone
            /fill ~6 ~39 ~-5 ~20 ~39 ~5 lava
            /tp @s ~ ~40 ~
            wait 10
            /summon strider ~2 ~ ~ {Saddle:1b}
            /clear @s
            /give @s warped_fungus_on_a_stick
            wait 5
            use {"on":"strider","with":"warped_fungus_on_a_stick"} => you're in the
            go {"to":"~28 ~ ~"} => ^you're at.*still on the strider
            /kill @e[type=strider]"""),
        // On a horse over a gap it can jump, and not into one it can't. (Before: he stopped before every one.)
        Map.entry(3463, """
            /forceload add ~-40 ~-20 ~70 ~20
            wait 20
            /fill ~-6 ~38 ~-6 ~15 ~39 ~6 stone
            /fill ~19 ~38 ~-6 ~34 ~39 ~6 stone
            /fill ~48 ~38 ~-6 ~60 ~39 ~6 stone
            /tp @s ~ ~40 ~
            wait 10
            /summon horse ~2 ~ ~ {Tame:1b,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.jump_strength",base:0.7},{id:"minecraft:generic.movement_speed",base:0.22}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~28 ~ ~"} => ^you're at.*still on the horse
            go {"to":"~28 ~ ~"} => ^CAN'T: you stopped: at .* it goes down.*still on the horse
            go {"to":"~-28 ~ ~"} => ^you're at.*still on the horse
            /kill @e[type=horse]"""),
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
