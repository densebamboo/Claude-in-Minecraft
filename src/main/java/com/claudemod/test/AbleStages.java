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
            # (what the line brought in may still be in the air when he casts, and the hook takes hold of that: as a player's does)
            use {"on":"~3 ~-1 ~","with":"fishing_rod"} => ^(?!CAN'T).*(1 bite, pulled in|your hook took hold of).*\\+\\d
            # something quicker has his hand meanwhile, and the line is gone: once more
            /item replace entity @s weapon.offhand with shield
            cut use {"on":"~3 ~-1 ~","with":"fishing_rod"} => ^(?!CAN'T).*1 bite, pulled in.*\\+\\d
            use {"on":"~1 ~-1 ~4","with":"fishing_rod"} => there it stays"""),
        // Off a pier, the water's edge five before him: (his eyes rest on who he's with, out over the water) every cast goes as far as the first, and what he pulls in comes to him. (Before: his eyes went to the float, the next cast after them, and the catch struck the pier.)
        Map.entry(3558, """
            /clear @s
            /fill ~2 ~ ~-4 ~30 ~5 ~4 stone
            /fill ~11 ~1 ~-3 ~29 ~5 ~3 water
            /fill ~2 ~6 ~-4 ~10 ~6 ~4 oak_slab
            /tp @s ~5 ~6.5 ~
            /tp test-mock-player ~18 ~ ~
            /fill ~1 ~ ~-4 ~20 ~6 ~4 air replace barrier
            /give @s fishing_rod[enchantments={levels:{"minecraft:lure":5}}]
            wait 30
            use {"with":"fishing_rod","times":5} => ^(?!CAN'T).*5 bites, pulled in
            /execute if entity @e[type=item,distance=..30] => failed"""),
        // What doesn't get to him, and what his hook took hold of, he hears. (Before: "1 bite, pulled in", and his pack as it was.)
        Map.entry(3559, """
            /clear @s
            /fill ~2 ~ ~-4 ~30 ~5 ~4 stone
            /fill ~14 ~1 ~-3 ~29 ~5 ~3 water
            /fill ~2 ~6 ~-4 ~13 ~6 ~4 oak_slab
            /tp @s ~5 ~6.5 ~
            /tp test-mock-player ~18 ~ ~
            /fill ~1 ~ ~-4 ~20 ~6 ~4 air replace barrier
            /give @s fishing_rod[enchantments={levels:{"minecraft:lure":5}}]
            wait 30
            use {"with":"fishing_rod"} => 1 bite, pulled in; .*(didn't get to you, you saw it last at|it didn't get to you)
            /kill @e[type=item]
            /summon item ~3 ~1.3 ~ {Item:{id:"minecraft:cod",count:1},NoGravity:1b}
            wait 30
            use {"with":"fishing_rod"} => your hook took hold of 1 cod lying at
            use {"with":"fishing_rod"} => \\+1 cod"""),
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
            /execute positioned ~9 ~ ~ if entity @e[type=item,distance=..2] => passed
            /kill @e[type=item]
            key {"what":"use","at":"~6 ~ ~3"} => flew from
            /execute positioned ~6 ~ ~3 if entity @e[type=item,distance=..2] => passed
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
        // On a horse round what stands in between: out of a paddock by its gate, two wide; through two walls by the gaps it fits through, not the nearer ones a block wide; round a thicket. Over a low fence one that jumps well enough gets in; where there's no way out again he hears why. (Before: straight on, held at the first fence.)
        Map.entry(3981, """
            /forceload add ~-40 ~-40 ~100 ~40
            wait 20
            /fill ~-8 ~38 ~-20 ~64 ~39 ~20 grass_block
            /fill ~-5 ~40 ~-5 ~9 ~40 ~5 oak_fence
            /fill ~-4 ~40 ~-4 ~8 ~40 ~4 air
            /fill ~6 ~40 ~5 ~7 ~40 ~5 oak_fence_gate[facing=south,open=true]
            /fill ~20 ~40 ~-20 ~20 ~43 ~20 stone
            /fill ~20 ~40 ~10 ~20 ~43 ~11 air
            /fill ~20 ~40 ~-10 ~20 ~43 ~-10 air
            /fill ~26 ~40 ~-20 ~26 ~43 ~20 stone
            /fill ~26 ~40 ~-14 ~26 ~43 ~-13 air
            /fill ~26 ~40 ~10 ~26 ~43 ~10 air
            /fill ~41 ~40 ~-13 ~47 ~43 ~20 bamboo
            /fill ~32 ~42 ~-20 ~33 ~42 ~20 oak_log
            /fill ~32 ~42 ~-3 ~33 ~42 ~-2 air
            /fill ~50 ~40 ~4 ~60 ~40 ~14 oak_fence
            /fill ~51 ~40 ~5 ~59 ~40 ~13 air
            /tp @s ~ ~40 ~
            wait 10
            /summon horse ~2 ~ ~ {Tame:1b,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.jump_strength",base:0.4},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~ ~ ~-12"} => ^you're at.*still on the horse
            go {"to":"~34 ~ ~","within":3} => ^you're at.*still on the horse
            go {"to":"~20 ~ ~2","within":3} => ^you're at.*still on the horse
            /data merge entity @e[type=horse,limit=1,sort=nearest] {attributes:[{id:"minecraft:generic.jump_strength",base:0.7},{id:"minecraft:generic.movement_speed",base:0.3}]}
            go {"to":"~ ~ ~18"} => ^you're at.*still on the horse
            /data merge entity @e[type=horse,limit=1,sort=nearest] {attributes:[{id:"minecraft:generic.jump_strength",base:0.4},{id:"minecraft:generic.movement_speed",base:0.3}]}
            go {"to":"~ ~ ~-18"} => ^CAN'T: no way there for the horse over what you've seen: oak fence is in the way at .*2 wide and 3 high.*still on the horse
            /kill @e[type=horse]"""),
        // 01-02, twice in a full pack: his body had begun on a bread as he was told to eat one. "You're full already", or "in your hand now: oak_planks", and no word of the one he ate; a third time he ate two.
        Map.entry(3965, """
            /clear @s
            /item replace entity @s weapon.mainhand with oak_planks 6
            /effect give @s minecraft:hunger 2 200
            wait 45
            /give @s bread 4
            wait 12
            use {"with":"bread"} => your pack: -1 bread; food 1\\d -> (1[89]|20)
            /clear @s bread => Removed 3"""),
        // 01-02: things within 8 blocks, and he ran 29 s out of the house and round for one of them. A few steps round he goes; that far he lets it lie, and says how far it is.
        Map.entry(3966, """
            /forceload add ~-10 ~-70 ~10 ~10
            wait 20
            /summon marker ~ ~ ~
            /fill ~-5 ~ ~-64 ~5 ~4 ~4 air
            /fill ~-5 ~-1 ~-64 ~5 ~-1 ~4 stone
            /fill ~-4 ~-1 ~-12 ~4 ~3 ~-3 stone hollow
            /fill ~-3 ~ ~-3 ~3 ~2 ~-3 glass
            /fill ~-3 ~ ~-12 ~3 ~2 ~-12 air
            /summon item ~ ~ ~-4.5 {Item:{id:"minecraft:emerald",count:1},PickupDelay:0}
            look {"at":"~ ~-1 ~-5"}
            wait 20
            look {"at":"emerald"} => emerald lying
            pick_up {"within":8,"on_foot":true} => !left lying
            /clear @s emerald => Removed 1
            /tp @s @e[type=marker,limit=1,sort=nearest]
            /fill ~-4 ~-1 ~-60 ~4 ~3 ~-3 stone hollow
            /fill ~-3 ~ ~-3 ~3 ~2 ~-3 glass
            /fill ~-3 ~ ~-60 ~3 ~2 ~-60 air
            /summon item ~ ~ ~-4.5 {Item:{id:"minecraft:emerald",count:1},PickupDelay:0}
            look {"at":"~ ~-1 ~-5"}
            wait 20
            look {"at":"emerald"} => emerald lying
            /effect give @s minecraft:luck 18
            pick_up {"within":8,"on_foot":true} => left lying: 1 emerald .* s from here
            /execute if entity @s[nbt={active_effects:[{id:"minecraft:luck"}]}] => Test passed
            /kill @e[type=marker]"""),
        // 01-02: 12 s on a belt that ran against him as fast as he runs, free floor beside it. He feels that it carries him, and steps off it; the next time he goes beside it from the start.
        Map.entry(3967, """
            /forceload add ~-10 ~-20 ~10 ~10
            wait 20
            /fill ~-4 ~-1 ~-16 ~4 ~-1 ~4 stone
            /fill ~-4 ~ ~-16 ~4 ~4 ~4 air
            /fill ~-1 ~ ~-16 ~-1 ~2 ~2 stone
            /fill ~ ~-1 ~-13 ~ ~-1 ~ othermod:mover
            /tp @s ~ ~ ~
            /effect give @s minecraft:luck 6
            go {"to":"~ ~ ~-15","within":1} => ^(?!CAN'T)
            /execute if entity @s[nbt={active_effects:[{id:"minecraft:luck"}]}] => Test passed
            /tp @s ~ ~ ~15
            wait 5
            /effect clear @s
            /effect give @s minecraft:luck 5
            go {"to":"~ ~ ~-15","within":1} => ^(?!CAN'T)
            /execute if entity @s[nbt={active_effects:[{id:"minecraft:luck"}]}] => Test passed"""),
        // 01-02: his steps and pillars stood about by the hundred. Up out of a pit in his own hall: with the stairs a little way off he leaves nothing behind; with none he builds up as before, and out where nobody lives too.
        Map.entry(3968, """
            /forceload add ~-10 ~-10 ~40 ~10
            wait 20
            /fill ~-4 ~ ~-4 ~30 ~9 ~6 air
            /fill ~-4 ~-1 ~-4 ~30 ~6 ~6 stone
            /fill ~ ~ ~ ~26 ~6 ~1 air
            /fill ~21 ~ ~ ~21 ~ ~1 stone_stairs[facing=east]
            /fill ~22 ~ ~ ~22 ~0 ~1 stone
            /fill ~22 ~1 ~ ~22 ~1 ~1 stone_stairs[facing=east]
            /fill ~23 ~ ~ ~23 ~1 ~1 stone
            /fill ~23 ~2 ~ ~23 ~2 ~1 stone_stairs[facing=east]
            /fill ~24 ~ ~ ~24 ~2 ~1 stone
            /fill ~24 ~3 ~ ~24 ~3 ~1 stone_stairs[facing=east]
            /fill ~25 ~ ~ ~25 ~3 ~1 stone
            /fill ~25 ~4 ~ ~25 ~4 ~1 stone_stairs[facing=east]
            /fill ~26 ~ ~ ~26 ~4 ~1 stone
            /fill ~26 ~5 ~ ~26 ~5 ~1 stone_stairs[facing=east]
            /summon marker ~ ~ ~
            /tp @s @e[type=marker,limit=1]
            /clear @s cobblestone
            /give @s cobblestone 64
            wait 10
            go {"to":"~-2 ~7 ~","within":0} => ^(?!CAN'T)
            /clear @s cobblestone 0 => Found (?!64)
            /fill ~2 ~-7 ~ ~8 ~-1 ~1 air
            /give @s jungle_planks 24
            build {"blocks":["~-1 ~ ~-3 ~-1 ~ ~2 jungle_planks","~1 ~ ~-3 ~8 ~ ~-3 jungle_planks"]} => as drawn
            /tp @s @e[type=marker,limit=1]
            /clear @s cobblestone
            /give @s cobblestone 64
            wait 10
            go {"to":"~-2 ~7 ~","within":0} => ^(?!CAN'T)
            /clear @s cobblestone 0 => Found 64
            /tp @s @e[type=marker,limit=1]
            /clear @s cobblestone
            /give @s cobblestone 64
            wait 10
            /fill ~21 ~ ~ ~26 ~6 ~1 air
            go {"to":"~-2 ~7 ~","within":0} => ^(?!CAN'T)
            /clear @s cobblestone 0 => Found (?!64)
            /kill @e[type=marker]"""),
        // A lake across his way on a horse, no bottom to be seen from its bank, and a ford further along; before it a step down under low branches, its back in them till it's all over the edge. Never into the deep water: it throws him off. With the ford gone he hears what's in the way.
        Map.entry(3974, """
            /forceload add ~-20 ~-30 ~60 ~30
            wait 20
            /fill ~-8 ~30 ~-14 ~50 ~39 ~14 grass_block
            /fill ~-8 ~40 ~-14 ~50 ~43 ~-14 stone
            /fill ~-8 ~40 ~14 ~50 ~43 ~14 stone
            /fill ~-8 ~40 ~-13 ~5 ~40 ~13 grass_block
            /fill ~6 ~42 ~-13 ~8 ~42 ~6 birch_leaves[persistent=true]
            /fill ~15 ~33 ~-13 ~20 ~39 ~13 water
            /fill ~15 ~33 ~-12 ~20 ~38 ~-8 stone
            /tp @s ~ ~41 ~
            wait 10
            /summon horse ~2 ~ ~ {Tame:1b,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.jump_strength",base:0.4},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~32 ~-1 ~"} => ^you're at.*still on the horse
            go {"to":"~-30 ~1 ~"} => ^you're at.*still on the horse
            /fill ~10 ~-8 ~-20 ~25 ~-3 ~20 water replace stone
            go {"to":"~32 ~-1 ~"} => ^CAN'T: no way there for the horse.*water is in the way.*still on the horse
            /kill @e[type=horse]"""),
        // On a horse with his head in a block: he gets off. (Before: his body walked, which takes nobody anywhere from a saddle, and he choked to death in ten seconds. Main, 01-01.)
        Map.entry(3976, """
            /summon horse ~2 ~ ~ {NoAI:1b,Tame:1b,SaddleItem:{id:"minecraft:saddle",count:1}}
            wait 5
            use {"on":"horse","with":""} => you're in the
            /effect give @s instant_health
            /fill ~-1 ~2 ~-1 ~1 ~2 ~1 oak_log
            wait 60
            looks around => ^(?!.*Riding).*health (1[7-9]|20)
            /fill ~-4 ~2 ~-4 ~4 ~2 ~4 air replace oak_log
            /kill @e[type=horse]"""),
        // Of the monsters he's to fight the nearest stands where he can't get at it; the one that comes up and bites him he strikes first. (Before: he stayed at the first, and the others had him down to eight.)
        Map.entry(3977, """
            /difficulty normal
            /time set 18000
            /clear @s
            /item replace entity @s weapon.mainhand with diamond_sword
            /item replace entity @s armor.chest with diamond_chestplate
            /fill ~3 ~ ~ ~3 ~4 ~ bedrock
            /summon husk ~3.5 ~5 ~0.5 {NoAI:1b,PersistenceRequired:1b,Tags:["over"]}
            /summon husk ~-9 ~ ~ {PersistenceRequired:1b,Tags:["comes"],Attributes:[{id:"minecraft:generic.max_health",base:60}],Health:60f}
            look {"at":"around"}
            wait 5
            fight {"who":"monsters","count":1} => ^killed
            /execute if entity @e[tag=comes] => failed
            /kill @e[type=husk]
            /time set 1000"""),
        // On a horse down a lane three wide between rows of a mod's cushions, one row jutting in: past them all, there and back, slow horse and fast.
        Map.entry(3972, """
            /forceload add ~-10 ~-10 ~40 ~10
            wait 20
            /fill ~-3 ~39 ~-4 ~27 ~42 ~4 stone
            /fill ~-2 ~40 ~-3 ~26 ~42 ~3 air
            /fill ~4 ~40 ~-2 ~20 ~40 ~-2 othermod:cushion
            /fill ~4 ~40 ~2 ~20 ~40 ~2 othermod:cushion
            /fill ~12 ~40 ~-3 ~12 ~40 ~-1 othermod:cushion
            /tp @s ~ ~40 ~
            wait 10
            /summon horse ~ ~ ~ {Tame:1b,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.jump_strength",base:0.75},{id:"minecraft:generic.movement_speed",base:0.25}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~24 ~ ~"} => ^you're at.*still on the horse
            go {"to":"~-22 ~ ~"} => ^you're at.*still on the horse
            go {"to":"~22 ~ ~"} => ^you're at.*still on the horse
            go {"to":"~-22 ~ ~"} => ^you're at.*still on the horse
            /kill @e[type=minecart]
            /kill @e[type=horse]
            wait 5
            /summon horse ~ ~ ~ {Tame:1b,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.jump_strength",base:0.75},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~24 ~ ~"} => ^you're at.*still on the horse
            go {"to":"~-22 ~ ~"} => ^you're at.*still on the horse
            go {"to":"~22 ~ ~"} => ^you're at.*still on the horse
            go {"to":"~-22 ~ ~"} => ^you're at.*still on the horse
            /fill ~9 ~ ~-3 ~9 ~ ~3 othermod:cushion
            go {"to":"~22 ~ ~"} => ^CAN'T: .*cushion.*still on the horse
            /kill @e[type=minecart]
            /kill @e[type=horse]
            wait 5"""),
        // On a horse up to somebody right over him: by the steps on the far side, and where there are none he hears that, not that he's there. Past a mod's cushions, which take whatever steps on them, by the gap; and when it sits in something itself he's told that's why it won't go. (Before: "done", four blocks below them; and a horse that sat down in a seat, again and again.)
        Map.entry(3979, """
            /forceload add ~-20 ~-30 ~60 ~30
            wait 20
            /fill ~-8 ~38 ~-12 ~50 ~39 ~12 grass_block
            /fill ~12 ~40 ~-5 ~22 ~43 ~5 stone
            /fill ~23 ~40 ~-1 ~23 ~42 ~1 stone
            /fill ~24 ~40 ~-1 ~24 ~41 ~1 stone
            /fill ~25 ~40 ~-1 ~25 ~40 ~1 stone
            /fill ~36 ~40 ~-12 ~37 ~40 ~12 othermod:cushion
            /fill ~36 ~40 ~7 ~37 ~40 ~8 air
            /tp @s ~ ~40 ~
            wait 10
            /summon horse ~2 ~ ~ {Tame:1b,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.jump_strength",base:0.4},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~7 ~ ~"} => ^you're at.*still on the horse
            go {"to":"~6 ~4 ~"} => ^you're at.*still on the horse
            /execute if block ~ ~-1 ~ stone => passed
            go {"to":"~14 ~-4 ~"} => ^you're at.*still on the horse
            go {"to":"~14 ~ ~"} => ^you're at.*still on the horse
            go {"to":"~-14 ~ ~"} => ^you're at.*still on the horse
            /fill ~-6 ~-2 ~-12 ~-1 ~6 ~12 air replace stone
            go {"to":"~-9 ~4 ~"} => ^CAN'T: no way there for the horse.*under it
            /summon minecart ~ ~ ~
            /ride @e[type=horse,limit=1,sort=nearest] mount @e[type=minecart,limit=1,sort=nearest]
            go {"to":"~-9 ~ ~"} => ^CAN'T: the horse sits in the minecart
            /kill @e[type=horse]
            /kill @e[type=minecart]"""),
        // By "horse" he means one with room on it, not the one his friend sits on, though it stands nearer; the list says who sits where; a creature goes by where it stands too. And a gate he wants shut stays shut when somebody was quicker. (Before: the friend's horse, and his shield went up; "there's nothing at"; four times the gate open again.)
        Map.entry(3980, """
            /clear @s
            /item replace entity @s weapon.offhand with shield
            /setblock ~ ~ ~3 oak_fence_gate[facing=south,open=false]
            use {"on":"~ ~ ~3","with":"","open":false} => shut already: you didn't click
            /execute if block ~ ~ ~3 oak_fence_gate[open=false] => passed
            use {"on":"~ ~ ~3","with":"","open":true} => open false -> true
            use {"on":"~ ~ ~3","with":"","open":true} => open already: you didn't click
            use {"on":"~ ~-1 ~2","with":"","open":true} => doesn't open or shut
            /summon cow ~ ~ ~-3 {NoAI:1b}
            /tp test-mock-player ~3 ~ ~
            /summon horse ~3 ~ ~ {NoAI:1b,Tame:1b,SaddleItem:{id:"minecraft:saddle",count:1},Tags:["theirs"]}
            /summon horse ~-6 ~ ~ {NoAI:1b,Tame:1b,SaddleItem:{id:"minecraft:saddle",count:1}}
            /ride test-mock-player mount @e[tag=theirs,limit=1]
            wait 10
            look {"at":"around"}
            wait 10
            use {"on":"~ ~ ~-3","with":""} => right-clicked Cow
            look {"at":"horse"} => test-mock-player on it
            use {"on":"horse","with":""} => you're in the Horse
            /ride test-mock-player dismount
            /kill @e[type=horse]
            /kill @e[type=cow]"""),
        // Down the same steps from ten starts a tenth of a block apart: whichever step it gallops off, it isn't hurt and nor is he.
        Map.entry(3975, """
            /forceload add ~-40 ~-20 ~100 ~20
            wait 20
            /fill ~-6 ~38 ~-6 ~10 ~39 ~6 stone
            /fill ~11 ~34 ~-6 ~20 ~35 ~6 stone
            /fill ~21 ~30 ~-6 ~34 ~31 ~6 stone
            /fill ~35 ~27 ~-6 ~36 ~28 ~6 stone
            /fill ~37 ~24 ~-6 ~38 ~25 ~6 stone
            /fill ~39 ~21 ~-6 ~40 ~22 ~6 stone
            /fill ~41 ~18 ~-6 ~42 ~19 ~6 stone
            /fill ~43 ~15 ~-6 ~56 ~16 ~6 stone
            /fill ~57 ~14 ~-6 ~57 ~15 ~6 stone
            /fill ~58 ~13 ~-6 ~58 ~14 ~6 stone
            /fill ~59 ~12 ~-6 ~59 ~13 ~6 stone
            /fill ~60 ~11 ~-6 ~60 ~12 ~6 stone
            /fill ~61 ~10 ~-6 ~61 ~11 ~6 stone
            /fill ~62 ~9 ~-6 ~62 ~10 ~6 stone
            /fill ~63 ~8 ~-6 ~80 ~9 ~6 stone
            /tp @s ~ ~40 ~
            wait 10
            /summon marker ~ ~ ~ {Tags:["home"]}
            /summon horse ~1.6 ~ ~ {Tame:1b,Health:20f,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.max_health",base:20},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~48 ~-23 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            /kill @e[type=horse]
            /tp @s @e[tag=home,limit=1]
            wait 5
            /summon horse ~1.7 ~ ~ {Tame:1b,Health:20f,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.max_health",base:20},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~48 ~-23 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            /kill @e[type=horse]
            /tp @s @e[tag=home,limit=1]
            wait 5
            /summon horse ~1.8 ~ ~ {Tame:1b,Health:20f,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.max_health",base:20},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~48 ~-23 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            /kill @e[type=horse]
            /tp @s @e[tag=home,limit=1]
            wait 5
            /summon horse ~1.9 ~ ~ {Tame:1b,Health:20f,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.max_health",base:20},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~48 ~-23 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            /kill @e[type=horse]
            /tp @s @e[tag=home,limit=1]
            wait 5
            /summon horse ~2.0 ~ ~ {Tame:1b,Health:20f,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.max_health",base:20},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~48 ~-23 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            /kill @e[type=horse]
            /tp @s @e[tag=home,limit=1]
            wait 5
            /summon horse ~2.1 ~ ~ {Tame:1b,Health:20f,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.max_health",base:20},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~48 ~-23 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            /kill @e[type=horse]
            /tp @s @e[tag=home,limit=1]
            wait 5
            /summon horse ~2.2 ~ ~ {Tame:1b,Health:20f,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.max_health",base:20},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~48 ~-23 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            /kill @e[type=horse]
            /tp @s @e[tag=home,limit=1]
            wait 5
            /summon horse ~2.3 ~ ~ {Tame:1b,Health:20f,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.max_health",base:20},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~48 ~-23 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            /kill @e[type=horse]
            /tp @s @e[tag=home,limit=1]
            wait 5
            /summon horse ~2.4 ~ ~ {Tame:1b,Health:20f,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.max_health",base:20},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~48 ~-23 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            /kill @e[type=horse]
            /tp @s @e[tag=home,limit=1]
            wait 5
            /summon horse ~2.5 ~ ~ {Tame:1b,Health:20f,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.max_health",base:20},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~48 ~-23 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            /kill @e[type=horse]
            /tp @s @e[tag=home,limit=1]
            wait 5
            /kill @e[tag=home]"""),
        // Down a slope on a horse, which falls six for nothing: steps of four; ledges three deep and two wide, where it sails over the next one at full pace; a stair; and not over a cliff. (Before: "it goes down 4 blocks", wherever the land had fallen by four)
        Map.entry(3534, """
            /forceload add ~-40 ~-20 ~100 ~20
            wait 20
            /fill ~-6 ~38 ~-6 ~10 ~39 ~6 stone
            /fill ~11 ~34 ~-6 ~20 ~35 ~6 stone
            /fill ~21 ~30 ~-6 ~34 ~31 ~6 stone
            /fill ~35 ~27 ~-6 ~36 ~28 ~6 stone
            /fill ~37 ~24 ~-6 ~38 ~25 ~6 stone
            /fill ~39 ~21 ~-6 ~40 ~22 ~6 stone
            /fill ~41 ~18 ~-6 ~42 ~19 ~6 stone
            /fill ~43 ~15 ~-6 ~56 ~16 ~6 stone
            /fill ~57 ~14 ~-6 ~57 ~15 ~6 stone
            /fill ~58 ~13 ~-6 ~58 ~14 ~6 stone
            /fill ~59 ~12 ~-6 ~59 ~13 ~6 stone
            /fill ~60 ~11 ~-6 ~60 ~12 ~6 stone
            /fill ~61 ~10 ~-6 ~61 ~11 ~6 stone
            /fill ~62 ~9 ~-6 ~62 ~10 ~6 stone
            /fill ~63 ~8 ~-6 ~80 ~9 ~6 stone
            /tp @s ~ ~40 ~
            wait 10
            /summon horse ~2 ~ ~ {Tame:1b,Health:20f,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.max_health",base:20},{id:"minecraft:generic.movement_speed",base:0.3}]}
            wait 5
            use {"on":"horse","with":""} => you're in the
            go {"to":"~28 ~-8 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            go {"to":"~22 ~-15 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            go {"to":"~22 ~-7 ~"} => ^you're at.*still on the horse
            /execute if entity @e[type=horse,distance=..3,nbt={Health:20f}] => passed
            go {"to":"~28 ~ ~"} => ^CAN'T: you stopped: at .* it goes down.*still on the horse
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
            use {"on":"2 sheep","with":"shears"} => you see no"""),
        // one that let the click go by didn't take it, whatever came up in his other hand (coop world, 12-26 11:09: "5 different ones took it", and the shears had worn by 3); what he throws at them counts, what he eats himself doesn't. Those that only answer a click are told as that.
        Map.entry(3507, """
            /fill ~-20 ~ ~-20 ~20 ~4 ~20 air
            /fill ~-20 ~-1 ~-20 ~20 ~-1 ~20 stone
            /clear @s
            /kill @e[type=sheep,distance=..30]
            /kill @e[type=cow,distance=..30]
            /summon sheep ~-2 ~ ~1 {NoAI:1b}
            /summon sheep ~-5 ~ ~-2 {NoAI:1b,Sheared:1b}
            /summon sheep ~-3 ~ ~5 {NoAI:1b}
            /give @s shears
            /item replace entity @s weapon.offhand with shield
            wait 5
            use {"on":"3 sheep","with":"shears"} => ^(?!CAN'T).*2 different ones took it, 1 didn't \\(.*shield in your other hand
            use {"on":"3 sheep","with":"shears"} => ^CAN'T.*none of the 3
            /kill @e[type=sheep]
            /kill @e[type=item]
            /summon cow ~2 ~ ~1 {NoAI:1b}
            /summon cow ~5 ~ ~-2 {NoAI:1b}
            /summon cow ~3 ~ ~5 {NoAI:1b}
            /give @s wheat 5
            /give @s snowball 5
            wait 5
            use {"on":"cow","with":"wheat"} => hearts over it.*-1 wheat
            use {"on":"3 cow","with":"wheat"} => ^(?!CAN'T).*2 different ones took it, 1 didn't \\(.*; hearts over 2.*-2 wheat
            use {"on":"2 cow","with":"snowball"} => ^(?!CAN'T).*2 different ones took it.*-2 snowball
            /kill @e[type=cow]
            /summon pig ~2 ~ ~1 {NoAI:1b}
            /summon pig ~5 ~ ~-2 {NoAI:1b}
            /give @s carrot 5
            wait 5
            use {"on":"pig","with":"carrot"} => -1 carrot
            hungry 10
            use {"on":"2 pig","with":"carrot"} => ^(?!CAN'T).*1 different ones took it, 1 didn't
            /kill @e[type=pig]
            /kill @e[type=item]
            /summon villager ~2 ~ ~1 {NoAI:1b,VillagerData:{profession:"minecraft:nitwit",level:1,type:"minecraft:plains"}}
            /summon villager ~5 ~ ~-2 {NoAI:1b,VillagerData:{profession:"minecraft:nitwit",level:1,type:"minecraft:plains"}}
            wait 5
            use {"on":"villager","with":""} => right-clicked (Nitwit|Villager): it answered the click, and nothing of yours went or came
            use {"on":"2 villager","with":""} => ^(?!CAN'T).*2 different ones answered your click and none took it
            /kill @e[type=villager]"""),
        // The stations: enchanting, anvil, grindstone, smithing, stonecutter, each by its window.
        Map.entry(3466, """
            /clear @s
            /xp set @s 30 levels
            /setblock ~2 ~ ~ enchanting_table
            /give @s iron_sword
            /give @s lapis_lazuli 3
            use block ~2 ~ ~ => OPEN: Enchant
            put iron_sword in 0 => -1 iron_sword
            put lapis_lazuli in 1 => -3 lapis_lazuli
            look
            press button 0 => ^(?!CAN'T).*button 0: empty.*button 1: empty.*button 2: empty
            # enchanted now, so no line has anything (he guessed at five names for one, none of them told him so)
            press button 1 => CAN'T.*that line is empty
            press line 3 => CAN'T.*nothing here is called.*button 0: empty
            press button 30 => CAN'T.*no such button.*button 0: empty
            take 0 => iron_sword
            /give @s book
            put book in 0 => button 0: needs level
            press button 2 => CAN'T.*(that line is empty|it costs 3 lapis_lazuli, and 2 lie in slot 1)
            take 0 => book
            press close
            /data get entity @s Inventory => enchantments
            /clear @s
            /setblock ~2 ~ ~ anvil
            /give @s diamond_pickaxe[damage=500]
            /give @s diamond 2
            use block ~2 ~ ~ => OPEN: Repair
            put diamond_pickaxe in 0 => -1 diamond_pickaxe
            put diamond in 1 x1 => -1 diamond
            look
            type Digger => named it "Digger"
            take 2 => \\+1 diamond_pickaxe "Digger"
            press close
            /data get entity @s Inventory => custom_name.*Digger
            /clear @s
            /give @s iron_axe[enchantments={levels:{"minecraft:efficiency":1}}]
            /give @s enchanted_book[stored_enchantments={levels:{"minecraft:unbreaking":2}}]
            /xp set @s 30 levels
            use block ~2 ~ ~ => OPEN: Repair
            put iron_axe in 0 => -1 iron_axe
            put enchanted_book in 1 => -1 enchanted_book
            take 2 => iron_axe
            press close
            /data get entity @s Inventory => unbreaking
            /setblock ~2 ~ ~ grindstone
            use block ~2 ~ ~ => OPEN: Repair
            put iron_axe in 0 => -1 iron_axe
            take 2 => iron_axe
            press close
            /data get entity @s Inventory => ^(?!.*efficiency)
            /clear @s
            /setblock ~2 ~ ~ smithing_table
            /give @s netherite_upgrade_smithing_template
            /give @s diamond_chestplate
            /give @s netherite_ingot
            use block ~2 ~ ~ => OPEN: Upgrade
            put netherite_upgrade_smithing_template in 0 => -1 netherite_upgrade
            put diamond_chestplate in 1 => -1 diamond_chestplate
            put netherite_ingot in 2 => -1 netherite_ingot
            take 3 => \\+1 netherite_chestplate
            press close
            /clear @s
            /setblock ~2 ~ ~ stonecutter
            /give @s stone 4
            use block ~2 ~ ~ => OPEN: Stonecutter
            put stone in 0 => -4 stone
            look
            press button 2 => ^(?!CAN'T)
            take 1 => \\+1 stone_brick_stairs
            press close
            /clear @s
            /setblock ~2 ~ ~ cartography_table
            /give @s map
            use {"with":"map"} => \\+1 filled_map
            /give @s map 2
            use block ~2 ~ ~ => OPEN: Cartography
            put filled_map in 0 => -1 filled_map
            put map in 1 => -2 map
            take 2 => \\+2 filled_map
            press close
            /clear @s
            /setblock ~2 ~ ~ air"""),
        // A field and the animals by it: tilled, sown, grown with bone meal; milked, tamed, seated, named, saddled, led and tied up.
        Map.entry(3467, """
            /clear @s
            /summon marker ~ ~ ~ {Tags:["home"]}
            /setblock ~2 ~-1 ~ dirt
            /give @s iron_hoe
            use block ~2 ~-1 ~ with iron_hoe => dirt.*it's farmland now
            /give @s wheat_seeds 3
            place {"item":"wheat_seeds","at":"~2 ~ ~"} => ^(?!CAN'T)
            /execute if block ~2 ~ ~ wheat => passed
            /give @s bone_meal 12
            use block ~2 ~ ~ with bone_meal x6 => age 0 -> 7
            /setblock ~-2 ~ ~ oak_sapling
            use block ~-2 ~ ~ with bone_meal => bone_meal
            /setblock ~-2 ~ ~ air
            /clear @s
            /give @s bucket
            /summon cow ~3 ~ ~2 {NoAI:1b}
            wait 5
            use {"on":"cow","with":"bucket"} => \\+1 milk_bucket
            /effect give @s poison 60 0
            use {"with":"milk_bucket"} => -1 milk_bucket.*\\+1 bucket|\\+1 bucket.*-1 milk_bucket
            /execute if entity @s[nbt={active_effects:[{id:"minecraft:poison"}]}] => failed
            /give @s name_tag[custom_name='"Bessie"']
            use {"on":"cow","with":"name_tag"} => ^(?!CAN'T).*-1 name_tag
            /execute if entity @e[type=cow,name=Bessie] => passed
            /give @s lead 2
            /setblock ~-2 ~ ~ oak_fence
            use {"on":"Bessie","with":"lead"} => it's on a lead.*-1 lead
            use {"on":"~-2 ~ ~","with":""} => ^(?!CAN'T)
            /execute if entity @e[type=leash_knot,distance=..12] => passed
            use {"on":"leash knot","with":""} => ^(?!CAN'T)
            /execute if entity @e[type=leash_knot,distance=..12] => failed
            /kill @e[type=cow]
            wait 25
            /kill @e[type=item]
            /tp @s @e[tag=home,limit=1]
            /clear @s
            /summon wolf ~3 ~ ~2
            /give @s bone 40
            wait 5
            use {"on":"wolf","with":"bone","times":30} => it's tame, sitting.*-\\d+ bone
            /execute if entity @e[type=wolf,nbt={Sitting:1b}] => passed
            looks around => wolf \\d [a-z-]+ \\(tame, sitting\\)
            use {"on":"wolf","with":""} => it's tame, was tame, sitting
            /execute if entity @e[type=wolf,nbt={Sitting:0b}] => passed
            /give @s blue_dye
            use {"on":"wolf","with":"blue_dye"} => -1 blue_dye
            /kill @e[type=wolf]
            wait 25
            /summon pig ~3 ~ ~2 {NoAI:1b}
            /give @s saddle
            /give @s carrot_on_a_stick
            wait 5
            use {"on":"pig","with":"saddle"} => it's saddled.*-1 saddle
            use {"on":"pig","with":"carrot_on_a_stick"} => you're in the Pig
            key {"what":"sneak"} => ^(?!CAN'T)
            /kill @e[type=pig]
            wait 25
            /summon sheep ~3 ~ ~2 {NoAI:1b}
            /give @s blue_dye
            wait 5
            use {"on":"sheep","with":"blue_dye"} => ^(?!CAN'T).*-1 blue_dye
            /execute if entity @e[type=sheep,nbt={Color:11b}] => passed
            /kill @e[type=sheep]
            wait 25
            /kill @e[type=marker]"""),
        // Boxes that keep what's in them, honey, and copper waxed and scraped.
        Map.entry(3468, """
            /clear @s
            /setblock ~2 ~ ~ ender_chest
            /give @s emerald 5
            use block ~2 ~ ~ => OPEN: Ender Chest
            put emerald in 0 => -5 emerald
            press close
            use block ~2 ~ ~ => 0: 5 emerald
            take emerald => \\+5 emerald
            press close
            /setblock ~2 ~ ~ air
            /give @s shulker_box
            place {"item":"shulker_box","at":"~2 ~ ~"} => ^(?!CAN'T)
            use block ~2 ~ ~ => OPEN: Shulker Box
            put emerald in 0 => -5 emerald
            press close
            dig {"at":"~2 ~ ~"} => ^(?!CAN'T)
            pick_up {"item":"shulker_box"}
            /data get entity @s Inventory => shulker_box.*emerald|emerald.*shulker_box
            /clear @s
            /setblock ~2 ~ ~ beehive[honey_level=5]
            /give @s glass_bottle 2
            /give @s shears
            use block ~2 ~ ~ with glass_bottle => \\+1 honey_bottle
            /setblock ~2 ~ ~ beehive[honey_level=5]
            use block ~2 ~ ~ with shears => honey_level 5 -> 0
            wait 40
            pick_up {} => .*
            /clear @s honeycomb 0 => [Ff]ound 3
            /effect give @s poison 60 0
            use {"with":"honey_bottle"} => honey_bottle
            /execute if entity @s[nbt={active_effects:[{id:"minecraft:poison"}]}] => failed
            /setblock ~2 ~ ~ copper_block
            use block ~2 ~ ~ with honeycomb => it's waxed_copper_block now
            /give @s iron_axe
            use block ~2 ~ ~ with iron_axe => it's copper_block now
            /setblock ~2 ~ ~ weathered_copper
            use block ~2 ~ ~ with iron_axe => it's exposed_copper now
            /setblock ~2 ~ ~ copper_bulb
            /setblock ~2 ~1 ~ lever[face=floor]
            use block ~2 ~1 ~ => powered false -> true
            /execute if block ~2 ~ ~ copper_bulb[lit=true] => passed
            /setblock ~2 ~1 ~ air
            /setblock ~2 ~ ~ air"""),
        // In a cart on rails: in, along a track with a bend, and out.
        Map.entry(3469, """
            /clear @s
            /fill ~1 ~-1 ~-3 ~24 ~-1 ~14 stone
            /fill ~2 ~ ~ ~14 ~ ~ rail[shape=east_west]
            /setblock ~15 ~ ~ rail[shape=south_west]
            /fill ~15 ~ ~1 ~15 ~ ~10 rail[shape=north_south]
            /summon minecart ~2 ~ ~
            wait 10
            use {"on":"minecart","with":""} => you're in the Minecart
            go {"to":"~11 ~ ~"} => ^you're at
            go {"to":"~2 ~ ~8"} => ^you're at
            go {"to":"~-4 ~ ~","on_foot":true} => ^(?!CAN'T)
            /execute if entity @e[type=minecart,distance=..14] => passed
            /kill @e[type=minecart]
            /give @s chest_minecart
            /setblock ~2 ~ ~ rail
            use block ~2 ~ ~ with chest_minecart => -1 chest_minecart
            use {"on":"minecart with chest","with":""} => OPEN
            press close
            /kill @e[type=chest_minecart]"""),
        // Smoker and blast furnace, brewing from the water on, a dispenser set off.
        Map.entry(3470, """
            /clear @s
            /setblock ~2 ~ ~ smoker
            /give @s beef 2
            /give @s coal 4
            smelt {"item":"beef","count":2,"fuel":"coal"} => 2 of 2
            /setblock ~2 ~ ~ blast_furnace
            /give @s raw_iron 2
            smelt {"item":"raw_iron","count":2,"fuel":"coal"} => 2 of 2
            /clear @s cooked_beef 0 => [Ff]ound 2
            /clear @s iron_ingot 0 => [Ff]ound 2
            /clear @s
            /setblock ~2 ~ ~ air
            /setblock ~2 ~-1 ~ water
            /give @s glass_bottle 3
            use block ~2 ~-1 ~ with glass_bottle x3 => -3 glass_bottle
            /setblock ~2 ~-1 ~ stone
            /setblock ~2 ~ ~ brewing_stand
            /give @s nether_wart
            /give @s blaze_powder
            /give @s sugar
            use block ~2 ~ ~ => OPEN: Brewing Stand
            put potion in 0 x1 => -1 potion
            put potion in 1 x1 => -1 potion
            put potion in 2 x1 => -1 potion
            put nether_wart in 3 => -1 nether_wart
            put blaze_powder in 4 => -1 blaze_powder
            wait 420
            look => (?i)awkward
            put sugar in 3 => -1 sugar
            wait 420
            take 0 => \\+1 potion
            press close
            use {"with":"potion"} => (?i)speed|swift
            /execute if entity @s[nbt={active_effects:[{id:"minecraft:speed"}]}] => passed
            /effect clear @s
            /clear @s
            /setblock ~2 ~ ~ dispenser[facing=up]
            /setblock ~2 ~ ~1 lever[face=floor]
            /give @s snowball 4
            use block ~2 ~ ~ => OPEN: Dispenser
            put snowball in 0 => -4 snowball
            press close
            use block ~2 ~ ~1 => powered false -> true
            wait 10
            use block ~2 ~ ~ => 0: 3 snowball
            press close
            /setblock ~2 ~ ~1 air
            /setblock ~2 ~ ~ air"""),
        // Brush and shears, a bowl at a mooshroom, a fish, an axolotl and a tadpole into the bucket.
        Map.entry(3472, """
            /clear @s
            /summon marker ~ ~ ~ {Tags:["home"]}
            /setblock ~2 ~ ~ suspicious_sand{LootTable:"minecraft:archaeology/desert_well",LootTableSeed:1L}
            /setblock ~2 ~-1 ~ stone
            /give @s brush
            use {"on":"~2 ~ ~","with":"brush"} => it's sand now
            /setblock ~2 ~ ~ air
            /summon armadillo ~3 ~ ~2 {NoAI:1b}
            wait 5
            use {"on":"armadillo","with":"brush"} => ^(?!CAN'T)
            wait 5
            /execute if entity @e[type=item,nbt={Item:{id:"minecraft:armadillo_scute"}}] => passed
            /kill @e[type=armadillo]
            /setblock ~2 ~ ~ pumpkin
            /give @s shears
            use {"on":"~2 ~ ~","with":"shears"} => it's carved_pumpkin now
            /setblock ~2 ~ ~ air
            /summon mooshroom ~3 ~ ~2 {NoAI:1b}
            /give @s bowl
            wait 5
            use {"on":"mooshroom","with":"bowl"} => \\+1 mushroom_stew
            /kill @e[type=mooshroom]
            wait 25
            /clear @s
            /tp @s @e[tag=home,limit=1]
            /fill ~2 ~-1 ~-1 ~4 ~-1 ~1 water
            /give @s water_bucket
            /summon cod ~2.5 ~-0.9 ~.5 {NoAI:1b}
            wait 5
            use {"on":"cod","with":"water_bucket"} => \\+1 cod_bucket
            /give @s water_bucket
            /summon axolotl ~2.5 ~-0.9 ~.5 {NoAI:1b}
            wait 5
            use {"on":"axolotl","with":"water_bucket"} => \\+1 axolotl_bucket
            /give @s water_bucket
            /summon tadpole ~2.5 ~-0.9 ~.5 {NoAI:1b}
            wait 5
            use {"on":"tadpole","with":"water_bucket"} => \\+1 tadpole_bucket
            use {"on":"~2 ~-1 ~","with":"axolotl_bucket"} => \\+1 bucket|\\+1 water_bucket
            /execute if entity @e[type=axolotl,distance=..8] => passed
            /kill @e[type=axolotl]
            /fill ~2 ~-1 ~-1 ~4 ~-1 ~1 stone
            /kill @e[type=marker]"""),
        // The blocks that take one click: berries, cake, pot, composter, jukebox, bell, candle, campfire, the parts of a circuit.
        // What he dug lies there and its time runs out: he hears that once, 90 s before. (Main, 12-26 13:18 and 13:24: he built on, and twelve blocks he'd dug for it were gone)
        Map.entry(3564, """
            /clear @s
            /give @s diamond_pickaxe
            /setblock ~4 ~ ~ coal_ore
            dig {"at":"~4 ~ ~"} => there lies 1 coal
            hears => ^(?!.*still lies)
            /data merge entity @e[type=item,sort=nearest,limit=1] {Age:4240s}
            wait 25
            hears => still lies 1 coal, the last at \\S+ \\S+ \\S+, gone in 1m2\\ds
            wait 60
            hears => ^(?!.*still lies.*still lies)
            /kill @e[type=item]"""),
        // He starves, one health every four seconds: he hears of it as of any wound. (Main, 12-26 12:55: 20 to 10 without a word, each hit counted as a wound of its own and too small to tell)
        Map.entry(3565, """
            /clear @s
            /effect clear @s
            /effect give @s instant_health 1 9
            wait 10
            hungry 0
            wait 500
            hears => hurt by starve \\(6\\): 20 -> 14 health
            wait 60
            hears => ^(?!.*hurt by starve.*hurt by starve)
            hungry 20
            /effect give @s instant_health 1 9"""),
        // Somebody falls before his eyes, deep enough to be hurt badly: he hears that once a fall. A hop off a ledge is no news. (Main, 12-26 14:05: about 150 blocks down, off a ship they stood on together, and he heard nothing)
        Map.entry(3566, """
            /gamemode survival test-mock-player
            /tp test-mock-player ~5 ~ ~
            falls 5
            wait 20
            hears => ^(?!.*is falling)
            falls 20
            wait 20
            hears => is falling, 5 off: from y -?\\d+, now -?\\d+\\.
            falls 25
            wait 20
            hears => ^(?!.*is falling.*is falling)
            falls 0
            wait 5
            /setblock ~2 ~ ~ stone
            /setblock ~2 ~1 ~ stone
            /setblock ~2 ~2 ~ stone
            wait 20
            falls 20
            wait 20
            hears => ^(?!.*is falling.*is falling)
            falls 0
            /fill ~2 ~ ~ ~2 ~2 ~ air"""),
        // What a mod's screen draws out of a slot is told with the slots and nowhere else; what it asks for stays, though the same lies in a slot. (Main, 12-26: one chest three times over, up to 28,000 letters)
        Map.entry(3567, """
            /clear @s
            /item replace entity @s weapon.offhand with othermod:till
            use with othermod:till => OPEN: Till(?=[^.]*1 gold_ingot)(?![^.]*emerald)(?!.*TO PRESS[^.]*(emerald|tray)).*SLOTS: 0: 1 emerald
            press slot 0 => clicked on slot 0
            press close => No window is open"""),
        // Only those within so many blocks of him, as with what he picks up; who stands farther off stays, and he's told
        Map.entry(3568, """
            /clear @s
            /give @s iron_sword
            /summon husk ~6 ~ ~ {NoAI:1b}
            /fill ~6 ~-1 ~-1 ~24 ~-1 ~1 stone
            /summon husk ~22 ~ ~ {NoAI:1b}
            wait 40
            fight {"who":"husk","within":10} => ^killed 1 husk[^;]*; 1 farther off, the nearest husk at
            fight {"who":"husk","within":5} => ^CAN'T: 1 farther off, the nearest husk at
            fight {"who":"husk"} => ^killed 1 husk[^;]*; no other husk in sight"""),
        // What a blast takes before his eyes is told as one thing, all of it. (Main, 12-26 19:24: one leaf told of 26 blocks, and a log set for a mended tree)
        Map.entry(3569, """
            /clear @s
            /fill ~8 ~-1 ~-1 ~10 ~-1 ~1 sandstone
            /fill ~8 ~3 ~-1 ~10 ~4 ~1 oak_leaves[persistent=true]
            /fill ~9 ~ ~ ~9 ~3 ~ oak_log
            /tp @s ~6 ~ ~
            wait 20
            /tp @s ~-6 ~ ~
            wait 60
            hears => !not as you last saw it
            /summon tnt ~8 ~ ~ {fuse:1s}
            wait 100
            hears => it's not as you last saw it:[^.]*gone (?=[^.]*oak_log)(?=[^.]*oak_leaves)(?=[^.]*sandstone)
            hears => ^(?!.*not as you last saw it.*not as you last saw it)
            /fill ~4 ~-1 ~-4 ~14 ~8 ~4 air"""),
        // What takes health off him is told once with its kind, the block's name if one did it, however little and though he has healed since. (Main, 12-26 19:10: fourteen shocks from a sea grass, not a word)
        Map.entry(3573, """
            /clear @s
            /effect give @s instant_health 1 9
            wait 10
            /damage @s 2 lightning_bolt
            wait 5
            /effect give @s instant_health 1 9
            wait 60
            hears => !You were hurt
            wait 60
            hears => You were hurt by lightningBolt \\(2\\)
            /setblock ~3 ~ ~ sweet_berry_bush[age=3]
            /setblock ~3 ~ ~1 stone
            /setblock ~3 ~1 ~1 stone
            /setblock ~3 ~ ~-1 stone
            /setblock ~3 ~1 ~-1 stone
            key {"what":"forward","seconds":2}
            wait 130
            hears => You were hurt by sweet_berry_bush \\(\\d+\\)
            /fill ~-6 ~ ~-3 ~6 ~2 ~3 air"""),
        // What his feet tread down as he lands. (Main, 12-26 16:18: a tomato and the soil under it, and he heard nothing then or later)
        Map.entry(3575, """
            /clear @s
            /setblock ~4 ~-1 ~ farmland[moisture=7]
            /setblock ~4 ~ ~ wheat[age=7]
            wait 40
            /tp @s ~4 ~2 ~
            wait 40
            hears => Trodden down as you landed, at [^:]*: gone (?=[^;]*1 farmland)(?=[^;]*1 wheat)[^;]*; new 1 dirt\\.
            hears => !not as you last saw it"""),
        Map.entry(3473, """
            /summon marker ~ ~ ~ {Tags:["home"]}
            /clear @s
            /setblock ~2 ~-1 ~ dirt
            /setblock ~2 ~ ~ sweet_berry_bush[age=3]
            use {"on":"~2 ~ ~","with":""} => age 3 -> 1
            /setblock ~2 ~ ~ cake
            hungry 10
            use {"on":"~2 ~ ~","with":"","times":2} => bites 0 -> 2
            /setblock ~2 ~ ~ flower_pot
            /give @s poppy
            use {"on":"~2 ~ ~","with":"poppy"} => it's potted_poppy now
            use {"on":"~2 ~ ~","with":""} => \\+1 poppy
            /setblock ~2 ~ ~ composter
            /give @s hay_block 20
            use {"on":"~2 ~ ~","with":"hay_block"} => level 0 -> 1; your pack: -1 hay_block
            /setblock ~2 ~ ~ composter[level=8]
            use {"on":"~2 ~ ~","with":""} => level 8 -> 0
            wait 30
            pick_up {}
            /tp @s @e[tag=home,limit=1]
            /clear @s bone_meal 0 => [Ff]ound 1
            /setblock ~2 ~ ~ jukebox
            /give @s music_disc_cat
            use {"on":"~2 ~ ~","with":"music_disc_cat"} => has_record false -> true
            use {"on":"~2 ~ ~","with":""} => has_record true -> false
            /setblock ~2 ~ ~ bell[facing=east]
            use {"on":"~2 ~ ~","with":""} => ^(?!CAN'T)
            /setblock ~2 ~ ~ candle
            /give @s flint_and_steel
            use {"on":"~2 ~ ~","with":"flint_and_steel"} => lit false -> true
            use {"on":"~2 ~ ~","with":""} => lit true -> false
            /setblock ~2 ~ ~ campfire
            /give @s beef 4
            use {"on":"~2 ~ ~","with":"beef","times":4} => -4 beef
            /setblock ~2 ~ ~ repeater
            use {"on":"~2 ~ ~","with":""} => delay 1 -> 2
            /setblock ~2 ~ ~ comparator
            use {"on":"~2 ~ ~","with":""} => mode compare -> subtract
            /setblock ~2 ~ ~ note_block
            use {"on":"~2 ~ ~","with":""} => note 0 -> 1
            /setblock ~2 ~ ~ daylight_detector
            use {"on":"~2 ~ ~","with":""} => inverted false -> true
            /setblock ~2 ~ ~ grass_block
            /give @s iron_shovel
            use {"on":"~2 ~ ~","with":"iron_shovel"} => it's dirt_path now
            /setblock ~2 ~ ~ air"""),
        // Dye and glow on a sign, dyed leather washed, a picture and a frame hung, a stand dressed.
        Map.entry(3474, """
            /clear @s
            /summon marker ~ ~ ~ {Tags:["home"]}
            /setblock ~2 ~ ~ oak_sign{front_text:{messages:['"hi"','""','""','""']}}
            /give @s red_dye
            /give @s glow_ink_sac
            use {"on":"~2 ~ ~","with":"red_dye"} => -1 red_dye
            use {"on":"~2 ~ ~","with":"glow_ink_sac"} => -1 glow_ink_sac
            /data get block ~2 ~ ~ front_text => has_glowing_text: 1b
            /setblock ~2 ~ ~ water_cauldron[level=3]
            /give @s leather_boots[dyed_color={rgb:255}]
            use {"on":"~2 ~ ~","with":"leather_boots"} => level 3 -> 2
            /data get entity @s Inventory => ^(?!.*dyed_color)
            /setblock ~2 ~ ~ air
            /fill ~4 ~ ~-3 ~4 ~4 ~3 stone
            /give @s painting
            /give @s item_frame
            /give @s clock
            use {"on":"~4 ~1 ~2","with":"painting"} => -1 painting
            use {"on":"~4 ~1 ~-1","with":"item_frame"} => -1 item_frame
            use {"on":"item frame","with":"clock"} => -1 clock
            /execute if entity @e[type=item_frame,nbt={Item:{id:"minecraft:clock"}}] => passed
            key {"what":"attack","at":"item frame"} => ^(?!CAN'T)
            wait 30
            pick_up {}
            /clear @s clock 0 => [Ff]ound 1
            /fill ~4 ~ ~-3 ~4 ~4 ~3 air
            /tp @s @e[tag=home,limit=1]
            /give @s armor_stand
            /give @s iron_helmet
            use {"on":"~2 ~-1 ~","with":"armor_stand"} => -1 armor_stand
            use {"on":"armor stand","with":"iron_helmet"} => -1 iron_helmet
            /kill @e[type=armor_stand]
            /kill @e[type=item_frame]
            /kill @e[type=painting]
            /kill @e[type=item]
            /kill @e[type=marker]"""),
        // Set alight, charged, bound, set up: each by one click with the thing in hand.
        Map.entry(3476, """
            /clear @s
            /setblock ~2 ~-1 ~ netherrack
            /give @s flint_and_steel
            /give @s fire_charge
            use {"on":"~2 ~-1 ~","with":"flint_and_steel"} => ^(?!CAN'T)
            /execute if block ~2 ~ ~ fire => passed
            /setblock ~2 ~ ~ air
            use {"on":"~2 ~-1 ~","with":"fire_charge"} => -1 fire_charge
            /execute if block ~2 ~ ~ fire => passed
            /setblock ~2 ~ ~ air
            /setblock ~2 ~ ~ tnt
            use {"on":"~2 ~ ~","with":"flint_and_steel"} => ^(?!CAN'T)
            /kill @e[type=tnt]
            /execute if block ~2 ~ ~ air => passed
            /setblock ~2 ~ ~ respawn_anchor
            /give @s glowstone 2
            use {"on":"~2 ~ ~","with":"glowstone","times":2} => charges 0 -> 2
            /setblock ~2 ~ ~ lodestone
            /give @s compass
            use {"on":"~2 ~ ~","with":"compass"} => ^(?!CAN'T)
            /data get entity @s Inventory => lodestone_tracker
            /setblock ~2 ~ ~ air
            /setblock ~2 ~-1 ~ obsidian
            /give @s end_crystal
            use {"on":"~2 ~-1 ~","with":"end_crystal"} => -1 end_crystal
            /execute if entity @e[type=end_crystal,distance=..6] => passed
            /kill @e[type=end_crystal]
            /setblock ~2 ~-1 ~ stone"""),
        // Thrown and shot at a spot, not at a creature: each lands where he aimed; and up on his own wind charge.
        Map.entry(3477, """
            /clear @s
            /summon marker ~ ~ ~ {Tags:["home"]}
            /fill ~12 ~ ~-1 ~12 ~3 ~1 stone
            /setblock ~12 ~1 ~ target
            /give @s bow
            /give @s arrow 5
            hold {"what":"bow"}
            key {"what":"use","at":"~12 ~1 ~","seconds":1.1} => ^(?!CAN'T).*-1 arrow
            wait 20
            /execute if entity @e[type=arrow,nbt={inGround:1b},distance=..14] => passed
            /execute positioned ~12 ~1 ~ if entity @e[type=arrow,distance=..1.6] => passed
            /kill @e[type=arrow]
            /give @s crossbow
            hold {"what":"crossbow"}
            key {"what":"use","seconds":1.5} => ^(?!CAN'T)
            key {"what":"use","at":"~12 ~1 ~"} => ^(?!CAN'T)
            wait 20
            /execute positioned ~12 ~1 ~ if entity @e[type=arrow,distance=..1.6] => passed
            /kill @e[type=arrow]
            /give @s trident
            hold {"what":"trident"}
            key {"what":"use","at":"~12 ~1 ~","seconds":1} => ^(?!CAN'T).*-1 trident
            wait 30
            /execute positioned ~12 ~1 ~ if entity @e[type=trident,distance=..2] => passed
            /kill @e[type=trident]
            /give @s egg
            hold {"what":"egg"}
            key {"what":"use","at":"~12 ~1 ~"} => ^(?!CAN'T).*-1 egg
            /give @s splash_potion[potion_contents={potion:"minecraft:healing"}]
            hold {"what":"splash_potion"}
            key {"what":"use","at":"~7 ~-1 ~"} => ^(?!CAN'T).*-1 splash_potion
            /give @s lingering_potion[potion_contents={potion:"minecraft:swiftness"}]
            hold {"what":"lingering_potion"}
            key {"what":"use","at":"~7 ~-1 ~"} => ^(?!CAN'T).*-1 lingering_potion
            wait 20
            /execute positioned ~7 ~ ~ if entity @e[type=area_effect_cloud,distance=..2] => passed
            /kill @e[type=area_effect_cloud]
            /give @s experience_bottle
            /xp set @s 0 points
            /xp set @s 0 levels
            hold {"what":"experience_bottle"}
            key {"what":"use","at":"~2 ~-1 ~"} => ^(?!CAN'T).*-1 experience_bottle
            /give @s wind_charge 2
            hold {"what":"wind_charge"}
            key {"what":"jump, use","at":"~ ~-1 ~"} => ^(?!CAN'T).*-1 wind_charge.*up to y -5\\d, [5-8] above where you stood
            /fill ~12 ~ ~-1 ~12 ~3 ~1 air
            /kill @e[type=marker]"""),
        // A villager cured, gold for a piglin, iron for a golem, a cookie for an allay, a pig on its stick.
        Map.entry(3478, """
            /clear @s
            /summon marker ~ ~ ~ {Tags:["home"]}
            /summon zombie_villager ~4 ~ ~ {NoAI:1b,Silent:1b,IsImmuneToZombification:1b,ArmorItems:[{},{},{},{id:"minecraft:iron_helmet",count:1}]}
            /give @s splash_potion[potion_contents={potion:"minecraft:weakness"}]
            /give @s golden_apple
            wait 5
            hold {"what":"splash_potion"}
            key {"what":"use","at":"zombie villager"} => ^(?!CAN'T).*-1 splash_potion
            wait 20
            use {"on":"zombie villager","with":"golden_apple"} => -1 golden_apple
            /execute if entity @e[type=zombie_villager,nbt=!{ConversionTime:-1}] => passed
            /effect clear @s
            /kill @e[type=zombie_villager]
            wait 25
            /tp @s @e[tag=home,limit=1]
            /summon piglin ~4 ~ ~ {IsImmuneToZombification:1b}
            /give @s golden_boots
            /item replace entity @s armor.feet with golden_boots
            /give @s gold_ingot 3
            wait 5
            use {"on":"piglin","with":"gold_ingot"} => -1 gold_ingot
            /kill @e[type=piglin]
            wait 25
            /tp @s @e[tag=home,limit=1]
            /summon iron_golem ~4 ~ ~ {NoAI:1b,Health:40f}
            /give @s iron_ingot 2
            wait 5
            use {"on":"iron golem","with":"iron_ingot"} => -1 iron_ingot
            /kill @e[type=iron_golem]
            wait 25
            /tp @s @e[tag=home,limit=1]
            /summon allay ~3 ~ ~1 {NoAI:1b}
            /give @s cookie
            wait 5
            use {"on":"allay","with":"cookie"} => -1 cookie
            use {"on":"allay","with":""} => \\+1 cookie
            /kill @e[type=allay]
            wait 25
            /tp @s @e[tag=home,limit=1]
            /summon pig ~3 ~ ~ {Saddle:1b}
            /give @s carrot_on_a_stick
            wait 5
            use {"on":"pig","with":"carrot_on_a_stick"} => you're in the Pig
            hold {"what":"carrot_on_a_stick"}
            go {"to":"~7 ~ ~"} => ^you're at
            go {"to":"~ ~ ~5"} => ^you're at
            use {"with":"carrot_on_a_stick"} => ^(?!CAN'T)
            go {"to":"~-3 ~ ~","on_foot":true} => ^(?!CAN'T)
            /kill @e[type=pig]
            /kill @e[type=marker]"""),
        // A vault and its key, the totem in the other hand, a map drawn, a horn blown, a lily pad on the water, a bundle.
        Map.entry(3479, """
            /clear @s
            /setblock ~2 ~ ~ vault
            /give @s trial_key
            wait 60
            use {"on":"~2 ~ ~","with":"trial_key"} => -1 trial_key
            /setblock ~2 ~ ~ air
            /give @s ominous_bottle
            use {"with":"ominous_bottle"} => -1 ominous_bottle
            /execute if entity @s[nbt={active_effects:[{id:"minecraft:bad_omen"}]}] => passed
            /effect clear @s
            /give @s totem_of_undying
            hold {"what":"totem_of_undying","other_hand":true} => ^(?!CAN'T)
            /damage @s 100
            wait 5
            /clear @s totem_of_undying 0 => No items
            /effect clear @s
            /give @s map
            use {"with":"map"} => \\+1 filled_map
            /give @s goat_horn
            use {"with":"goat_horn"} => ^(?!CAN'T)
            /setblock ~2 ~-1 ~ water
            /give @s lily_pad 2
            use {"on":"~2 ~-1 ~","with":"lily_pad"} => -1 lily_pad
            /execute if block ~2 ~ ~ lily_pad => passed
            /setblock ~2 ~ ~ air
            /setblock ~2 ~-1 ~ stone
            /give @s bundle
            /give @s cobblestone 5
            key {"what":"inventory"}
            look
            press cobblestone
            press {"what":"bundle","button":"right"}
            press close
            /data get entity @s Inventory => bundle_contents"""),
        // Won by staying on: a wild horse throws him till it's his; a cat takes no more fish than it needs; a calf fed is told by its looks. What nobody can see he isn't told: a parrot wears no collar, nor does a horse. Before a wall the pig says what's in its way.
        Map.entry(3496, """
            /clear @s
            /summon marker ~ ~ ~ {Tags:["home"]}
            /summon horse ~3 ~ ~2 {Temper:0}
            wait 5
            use {"on":"horse","with":"","times":25} => hearts over it.*you're in the Horse
            /execute if entity @e[type=horse,nbt={Tame:1b}] => passed
            /kill @e[type=horse]
            wait 25
            /tp @s @e[tag=home,limit=1]
            /summon parrot ~3 ~ ~ {NoAI:1b,Owner:[I;1,2,3,4]}
            /summon horse ~3 ~ ~2 {NoAI:1b,Tame:1b,Owner:[I;1,2,3,4]}
            /give @s lead
            wait 10
            looks around => parrot \\d [a-z-]+(, above)?,
            looks around => horse \\d [a-z-]+,
            use {"on":"horse","with":"lead"} => right-clicked Horse: it's on a lead; your pack: -1 lead
            /kill @e[type=horse]
            /kill @e[type=parrot]
            /kill @e[type=item]
            wait 25
            /tp @s @e[tag=home,limit=1]
            /give @s cod 40
            /summon cat ~3 ~ ~2 {NoAI:1b}
            wait 5
            use {"on":"cat","with":"cod","times":40} => it's tame; hearts over it.*-\\d+ cod
            /kill @e[type=cat]
            wait 25
            /give @s wheat 10
            /summon cow ~3 ~ ~1 {Age:-24000}
            wait 5
            looks around => cow \\d [a-z-]+ \\(young\\)
            use {"on":"cow","with":"wheat","times":4} => -4 wheat
            /kill @e[type=cow]
            wait 25
            /tp @s @e[tag=home,limit=1]
            /fill ~7 ~ ~-3 ~7 ~2 ~3 stone
            /summon pig ~2 ~ ~ {Saddle:1b}
            /give @s carrot_on_a_stick
            wait 5
            use {"on":"pig","with":"carrot_on_a_stick"} => you're in the Pig
            go {"to":"~10 ~ ~"} => ^you're at.*still on the pig
            /kill @e[type=pig]
            /fill ~7 ~ ~-3 ~7 ~2 ~3 air
            /kill @e[type=marker]"""),
        // One key after another without a thought between them: up on the wind charge under his feet and onto the wall while he's in the air. A key the game hasn't got is told before the first goes down; two blows one after the other are two.
        Map.entry(3497, """
            /clear @s
            /summon marker ~ ~ ~ {Tags:["home"]}
            /fill ~3 ~ ~-2 ~8 ~3 ~2 stone
            /give @s wind_charge 2
            hold {"what":"wind_charge"}
            key {"what":"jump, use; dance","at":"~ ~-1 ~"} => ^CAN'T: no key is called dance
            /clear @s wind_charge 0 => [Ff]ound 2
            key {"what":"jump, use; forward","at":"~ ~-1 ~; ~8 ~5 ~","seconds":1.5} => pressed jump and use, then held forward for 1.5 s.*you're at \\S+ -54\\.0 .*up to y -5\\d, [5-8] above where you stood
            /tp @s @e[tag=home,limit=1]
            /fill ~3 ~ ~-2 ~8 ~3 ~2 air
            /clear @s
            /summon iron_golem ~2 ~ ~ {NoAI:1b}
            wait 5
            key {"what":"attack; attack","at":"iron golem"} => struck the iron golem.*struck the iron golem
            /kill @e[type=iron_golem]
            /kill @e[type=marker]"""),
        // What's in his other hand is on him too, for every job (the coop world, 12-25 23:38: "there's no iron_pickaxe on you", twice, and he held it there): he takes it over as F does, a window gets it out of there, and what he had in his hand is in the other one then. What he spares, and a shield nobody named, stay where they are.
        Map.entry(3487, """
            /clear @s
            /fill ~-4 ~ ~-4 ~4 ~4 ~4 air
            /setblock ~2 ~ ~ diamond_ore
            /item replace entity @s weapon.mainhand with stone_pickaxe
            /item replace entity @s weapon.offhand with iron_pickaxe
            dig {"at":"~2 ~ ~","with":"iron_pickaxe"} => diamond
            /execute if items entity @s weapon.mainhand iron_pickaxe => Test passed
            /execute if items entity @s weapon.offhand stone_pickaxe => Test passed
            /item replace entity @s weapon.mainhand with stone_pickaxe
            /item replace entity @s weapon.offhand with iron_pickaxe
            /setblock ~2 ~ ~ diamond_ore
            dig {"at":"~2 ~ ~"} => !gives nothing
            /execute if items entity @s weapon.offhand stone_pickaxe => Test passed
            /item replace entity @s weapon.mainhand with stone_pickaxe
            /item replace entity @s weapon.offhand with iron_pickaxe
            stance {"spare":["iron_pickaxe"]}
            /setblock ~2 ~ ~ iron_ore
            dig {"at":"~2 ~ ~"} => raw_iron
            /execute if items entity @s weapon.offhand iron_pickaxe => Test passed
            /item replace entity @s weapon.mainhand with iron_pickaxe
            /item replace entity @s weapon.offhand with stone_pickaxe
            /setblock ~2 ~ ~ iron_ore
            dig {"at":"~2 ~ ~"} => raw_iron
            /execute if items entity @s weapon.offhand iron_pickaxe => Test passed
            stance {"spare":[]}
            /clear @s
            /item replace entity @s weapon.offhand with shield
            /setblock ~2 ~ ~ dirt
            dig {"at":"~2 ~ ~"} => dirt
            /execute if items entity @s weapon.offhand shield => Test passed
            /kill @e[type=item]
            /clear @s
            /item replace entity @s weapon.mainhand with stone_sword
            /item replace entity @s weapon.offhand with torch 3
            place {"item":"torch","at":"~2 ~ ~"} => stands at
            /execute if items entity @s weapon.offhand stone_sword => Test passed
            /setblock ~2 ~ ~ air
            /clear @s
            /item replace entity @s weapon.offhand with cobblestone 5
            build {"blocks":["~2 ~ ~ cobblestone"]} => all 1 cells as drawn
            /setblock ~2 ~ ~ air
            /clear @s
            /item replace entity @s weapon.mainhand with stone_sword
            /item replace entity @s weapon.offhand with cobblestone 5
            throw {"what":"cobblestone","count":2} => it lies at
            /clear @s cobblestone 0 => ound 3 
            /execute if items entity @s weapon.mainhand stone_sword => Test passed
            /kill @e[type=item]
            /item replace entity @s weapon.offhand with bread 2
            hungry 10
            use with bread => -1 bread.*food 10 -> 15
            /clear @s
            /item replace entity @s weapon.mainhand with stone_sword
            /item replace entity @s weapon.offhand with oak_planks 2
            craft stick => made 4 stick
            /execute if items entity @s weapon.mainhand stone_sword => Test passed
            /clear @s
            /item replace entity @s weapon.offhand with shield[damage=232]
            /item replace entity @s inventory.4 with shield
            hold {"what":"shield","other_hand":true} => your other hand: 1 shield, 336 uses left; also on you: 1 shield \\(104 uses left\\)
            /execute if items entity @s inventory.4 shield[damage=232] => Test passed
            /clear @s
            /setblock ~2 ~ ~ crafting_table
            /give @s cobblestone 2304
            /item replace entity @s weapon.offhand with iron_ingot 3
            craft bucket => made 1 bucket
            /setblock ~2 ~ ~ air
            /clear @s
            /item replace entity @s weapon.offhand with crafting_table
            /give @s oak_planks 8
            craft chest => made 1 chest
            /clear @s
            /setblock ~2 ~ ~ furnace
            /item replace entity @s weapon.offhand with raw_iron 1
            /give @s coal 1
            smelt raw_iron over coal x1 => 1 of 1 raw_iron smelted
            /clear @s
            /give @s raw_iron 1
            /item replace entity @s weapon.offhand with coal 1
            smelt raw_iron over coal x1 => 1 of 1 raw_iron smelted
            /setblock ~2 ~ ~ air
            /clear @s
            /setblock ~2 ~ ~ chest
            /item replace entity @s weapon.offhand with raw_iron 3
            store {"what":"raw_iron","in":"~2 ~ ~"} => !^CAN'T
            /clear @s raw_iron 0 => No items
            /setblock ~2 ~ ~ air
            /kill @e[type=item]
            /clear @s
            /item replace entity @s weapon.mainhand with stone_pickaxe
            /item replace entity @s weapon.offhand with iron_sword
            /summon cow ~3 ~ ~ {NoAI:1b}
            wait 5
            fight {"who":"cow"} => !^CAN'T
            /execute if items entity @s weapon.mainhand iron_sword => Test passed
            /kill @e[type=item]
            /clear @s
            /item replace entity @s weapon.offhand with bread 2
            hungry 10
            wait 80
            /data get entity @s foodLevel => 15|20
            /clear @s
            /item replace entity @s weapon.mainhand with stone_axe
            /item replace entity @s weapon.offhand with shield
            /give @s gold_ingot 3
            hold {"what":"gold_ingot","other_hand":true} => your other hand: 3 gold_ingot
            /execute if items entity @s weapon.mainhand stone_axe => Test passed
            /clear @s shield 0 => ound 1 
            /clear @s
            /item replace entity @s weapon.mainhand with iron_pickaxe
            /item replace entity @s weapon.offhand with stone_pickaxe
            stance {"spare":["iron_pickaxe"]}
            /fill ~2 ~ ~-1 ~4 ~2 ~1 deepslate
            /fill ~3 ~ ~ ~3 ~1 ~ air
            go {"to":"~3 ~ ~"} => !^CAN'T
            /clear @s iron_pickaxe[damage=0] 0 => ound 1 
            /clear @s stone_pickaxe[damage=0] 0 => No items
            stance {"spare":[]}
            /fill ~-4 ~ ~-4 ~4 ~4 ~4 air
            /clear @s
            /item replace entity @s weapon.offhand with cobblestone 12
            /setblock ~3 ~3 ~ stone
            go {"to":"~3 ~4 ~"} => !^CAN'T"""),
        // a bucket on water that runs (main, 12-25 23:54: five tries under a wheel, the source four blocks over it, and then he ran 90 blocks to the sea; twice in the dragon run): which water runs, and what his click went through
        Map.entry(3489, """
            /fill ~-1 ~-2 ~-1 ~4 ~-1 ~1 stone
            /fill ~1 ~-1 ~ ~3 ~-1 ~ air
            /setblock ~3 ~-1 ~ water
            /clear @s
            /item replace entity @s weapon.offhand with shield
            /give @s bucket
            wait 80
            look {"at":"~1 ~-1 ~ ~3 ~-1 ~"} => a = flowing_water, b = water
            look {"at":"around"} => flowing_water
            look {"at":"flowing_water"} => in sight at
            use {"on":"~2 ~-1 ~","with":"bucket"} => CAN'T.*right-clicked flowing_water at
            key {"what":"use","at":"~2.5 ~-0.9 ~0.5"} => right-clicked stone at [^:]*, through flowing_water at
            use {"on":"~3 ~-1 ~","with":"bucket"} => right-clicked water at .*water_bucket
            /setblock ~3 ~-1 ~ water
            wait 60
            /fill ~1 ~ ~ ~3 ~ ~ stone
            look {"at":"water"} => You last saw flowing_water at"""),
        // the same with decimals (main, 12-26 03:45: afloat in the open sea, a bucket "on 1084.5 62.8 ...": "from no spot you'd get to does it work", twice; his look went through the water to the ground under it)
        Map.entry(3502, """
            /fill ~-1 ~-2 ~-1 ~4 ~-1 ~1 stone
            /fill ~1 ~-1 ~ ~3 ~-1 ~ water
            /clear @s
            /give @s bucket
            use {"on":"~2.5 ~-0.2 ~0.5","with":"bucket"} => right-clicked water at .*water_bucket"""),
        // near enough, and his click lands on something else (main, 12-28 to 12-30: 36 of 55 clicks by a point, "no way there on foot: it's cut off from there" beside his own field, and a drop on the far side of the hill with it): he hears what his look ends on, what stands on what he clicked, and of no drop to where he walks anyway
        Map.entry(3992, """
            /execute align xz run tp @s ~0.5 ~ ~0.5
            /fill ~-3 ~ ~-3 ~8 ~4 ~3 air
            /fill ~-3 ~-1 ~-3 ~8 ~-1 ~3 stone
            /kill @e[type=marker]
            /summon marker ~ ~ ~
            /clear @s
            /setblock ~2 ~ ~ chest{Items:[{Slot:0b,id:"minecraft:iron_ingot",count:7},{Slot:1b,id:"minecraft:oak_log",count:5}]}
            /setblock ~2 ~ ~2 chest{Items:[{Slot:0b,id:"minecraft:gravel",count:64}]}
            take {"what":"oak_log","from":"~2 ~ ~","count":1} => !CAN'T
            /execute at @e[type=marker] run tp @s ~ ~ ~
            take {"what":"iron_ingot","from":"~2 ~ ~2","count":3} => there's no iron_ingot in it
            boxes not done, after 0.4 s: there's no iron_ingot in it. You shut it again. => In boxes you've opened: 7 iron_ingot at
            boxes not done, after 0.4 s: there's no iron_ingot in it. You shut it again. => !In boxes you've opened
            boxes not done, after 0.1 s: there's no gravel on you. => In boxes you've opened: 64 gravel at
            boxes not done, after 0.0 s: for 2 bucket you're short of 6 oak_log. => In boxes you've opened: 4 oak_log at
            boxes not done, after 0.1 s: there's no sand on you. => !In boxes you've opened
            /kill @e[type=marker]"""),
        // an item whose click only a player's own side answers, and only with a word to the server (main, 12-29 20:41: his spell book did "nothing")
        Map.entry(3990, """
            /execute align xz run tp @s ~0.5 ~ ~0.5 0 0
            /fill ~-3 ~ ~-3 ~8 ~4 ~3 air
            /fill ~-3 ~-1 ~-3 ~8 ~-1 ~3 stone
            /clear @s
            /give @s othermod:chant
            wait 200
            ran
            use {"with":"othermod:chant"} => told the server of it: othermod:chant
            ran chant lali2 the way he looks
            /clear @s
            /give @s othermod:chant 2
            use {"with":"othermod:chant"} => OPEN: .*Far isle.*1 (minecraft:)?map \\(North coast\\)
            press Far isle => A day to row(?!.*Far isle)
            ran isle 1
            press close => Far isle(?!.*A day to row)
            press close => No window is open"""),
        // what hangs free comes down with the one it hangs from, and so does he (main, 12-28 to 12-29: up into the vines for the top one, four to six down, several times over)
        Map.entry(3988, """
            /execute align xz run tp @s ~0.5 ~ ~0.5 -90 0
            /fill ~-3 ~ ~-4 ~8 ~11 ~4 air
            /fill ~-3 ~-1 ~-4 ~8 ~-1 ~4 stone
            /clear @s
            /summon marker ~ ~ ~
            /setblock ~3 ~10 ~ stone
            /fill ~3 ~2 ~ ~3 ~9 ~ weeping_vines_plant
            /setblock ~3 ~1 ~ weeping_vines
            wait 20
            dig {"at":"~3 ~1 ~","to":"~3 ~9 ~","on_foot":true} => Still standing
            /data get entity @s Health => 20.0f
            /execute at @e[type=marker,limit=1,sort=nearest] run tp @s ~ ~ ~
            /fill ~3 ~2 ~ ~3 ~9 ~ weeping_vines_plant
            /setblock ~3 ~1 ~ weeping_vines
            dig {"at":"~3 ~9 ~"} => hanging there you'd come down with it
            /data get entity @s Health => 20.0f"""),
        Map.entry(3993, """
            /execute align xz run tp @s ~0.5 ~ ~0.5
            /kill @e[type=marker]
            /summon marker ~ ~ ~
            /fill ~-6 ~-1 ~-5 ~12 ~17 ~5 glowstone hollow
            /clear @s
            /item replace entity @s weapon.offhand with shield
            /give @s bone_meal 8
            /give @s carrot 3
            /setblock ~2 ~-1 ~ farmland[moisture=7]
            /setblock ~2 ~ ~ carrots
            /setblock ~2 ~-1 ~2 grass_block
            /setblock ~2 ~ ~2 short_grass
            /setblock ~2 ~ ~-2 barrel
            /fill ~-4 ~ ~ ~-4 ~14 ~ stone
            /fill ~-3 ~ ~ ~-3 ~14 ~ ladder[facing=east]
            /fill ~7 ~ ~-1 ~9 ~2 ~1 obsidian
            wait 40
            use {"on":"~2.5 ~-0.05 ~0.5","with":"carrot"} => CAN'T.*your look at it ends on the carrots at
            /execute at @e[type=marker] run tp @s ~ ~ ~
            use {"on":"~2.5 ~-0.05 ~2.5","with":"bone_meal"} => CAN'T.*(?:your look at it ends on the short grass at|on top of it: short grass)
            /execute at @e[type=marker] run tp @s ~ ~ ~
            use {"on":"~2 ~-1 ~2","with":"bone_meal"} => on top of it: short grass
            /execute at @e[type=marker] run tp @s ~ ~ ~
            use {"on":"~2 ~ ~-2","with":"","crouch":true} => a block takes no click of its own while there's anything in either hand
            /execute at @e[type=marker] run tp @s ~ ~ ~
            go {"to":"~8 ~1 ~","on_foot":true,"within":0} => CAN'T.*no way there
            /execute at @e[type=marker] run tp @s ~ ~ ~
            go {"to":"~8 ~1 ~","on_foot":true,"within":0} => !leaves out the drop
            /kill @e[type=marker]"""),
        // his own work comes last (main, 12-26 11:18: twelve logs, no place named, and the first three came out of a tree he had built): three steps off three logs he put there, fourteen off a grown one; then only his are left
        // asked for a thing, he hears of what lies in the boxes he has opened, and not a word of one he hasn't (coop world, 12-26 12:56: 71 sand dug out of the beach, 3,902 in a chest)
        Map.entry(3561, """
            /fill ~-3 ~ ~-3 ~18 ~4 ~3 air
            /fill ~-3 ~-1 ~-3 ~18 ~-1 ~3 stone
            /clear @s
            /give @s iron_shovel
            /setblock ~2 ~ ~ chest{Items:[{Slot:0b,id:"minecraft:sand",count:64}]}
            /setblock ~-2 ~ ~ chest{Items:[{Slot:0b,id:"minecraft:gravel",count:64}]}
            /fill ~6 ~ ~-1 ~7 ~ ~1 sand
            /give @s sand 1
            /give @s dirt 1
            store {"what":"[\\"sand\\",\\"dirt\\"]","in":"~2 ~ ~"} => !there's no
            look {"at":"sand"} => in sight at .*In boxes you've opened: 65 sand at \\S+ \\S+ \\S+ \\(just now\\)\\.
            know sand => In boxes you've opened: 65 sand at
            look {"at":"gravel"} => !boxes you've opened
            know gravel => !boxes you've opened
            look {"at":"east"} => !boxes you've opened
            collect {"what":"sand","count":2} => !CAN'T
            hears => In boxes you've opened: 65 sand at"""),
        Map.entry(3560, """
            /fill ~-2 ~ ~-3 ~18 ~4 ~3 air
            /fill ~-2 ~-1 ~-3 ~18 ~-1 ~3 stone
            /clear @s
            /kill @e[type=marker]
            /summon marker ~ ~ ~
            /give @s oak_log 3
            /give @s iron_axe
            place {"item":"oak_log","at":"~3 ~ ~"} => stands at
            place {"item":"oak_log","at":"~3 ~ ~1"} => stands at
            place {"item":"oak_log","at":"~3 ~ ~2"} => stands at
            /execute at @e[type=marker] run fill ~14 ~ ~ ~14 ~1 ~ oak_log
            /execute at @e[type=marker] run setblock ~14 ~2 ~ oak_leaves[persistent=false,distance=1]
            wait 20
            collect {"what":"oak_log","count":2} => !CAN'T
            /execute at @e[type=marker] if block ~14 ~ ~ air if block ~14 ~1 ~ air => passed
            /execute at @e[type=marker] if block ~3 ~ ~ oak_log if block ~3 ~ ~1 oak_log if block ~3 ~ ~2 oak_log => passed
            hears => !your own work
            collect {"what":"oak_log","count":1} => !CAN'T
            hears => The oak_log at .* is your own work, and you've seen no other left\\. You go on
            /kill @e[type=marker]"""),
        // a point somebody's body fills (main, 12-26 03:47: a trader among five, clicked on at its place, chest high: "from no spot you'd get to does it work"): his look ends on them, and so does the click. One that only stands between him and it he goes round, as ever
        Map.entry(3504, """
            /execute align xz run tp @s ~0.5 ~ ~0.5
            /kill @e[type=villager,distance=..30]
            /fill ~-2 ~ ~-3 ~12 ~4 ~3 air
            /fill ~-2 ~-1 ~-3 ~12 ~-1 ~3 stone
            /clear @s
            /give @s stick
            /setblock ~2 ~ ~ short_grass
            /summon villager ~2 ~ ~ {NoAI:1b,PersistenceRequired:1b,CustomName:'"Nell"',VillagerData:{profession:"minecraft:farmer",level:2,type:"minecraft:plains"},Offers:{Recipes:[{buy:{id:"minecraft:emerald",count:3},sell:{id:"minecraft:bread",count:4},maxUses:12}]}}
            wait 20
            use {"on":"~2.5 ~1 ~0.5","with":""} => right-clicked Nell \\(in front of that point\\).*OPEN
            press close
            use {"on":"~2.5 ~1.4 ~0.5","with":""} => right-clicked Nell.*OPEN
            press close
            use {"on":"~2.5 ~1 ~0.5","with":"stick","crouch":true} => right-click on Nell \\(in front of that point\\) with stick, crouched
            /setblock ~2 ~ ~ air
            use {"on":"~2.5 ~ ~0.5","with":""} => right-clicked Nell.*OPEN
            press close
            /kill @e[type=villager,distance=..30]
            wait 25
            use {"on":"~2.5 ~ ~0.5","with":""} => right-click(ed)?( on)? stone at
            /summon villager ~9 ~ ~ {NoAI:1b,PersistenceRequired:1b,CustomName:'"Nell"',VillagerData:{profession:"minecraft:farmer",level:2,type:"minecraft:plains"},Offers:{Recipes:[{buy:{id:"minecraft:emerald",count:3},sell:{id:"minecraft:bread",count:4},maxUses:12}]}}
            wait 20
            use {"on":"~9.5 ~1.4 ~0.5","with":""} => right-clicked Nell.*OPEN
            press close
            /kill @e[type=villager,distance=..30]
            wait 25
            /summon cow ~-3 ~ ~ {NoAI:1b}
            wait 20
            use {"on":"~-4.5 ~ ~0.5","with":""} => right-click(ed)?( on)? stone at
            /kill @e[type=cow,distance=..30]"""),
        // how far he goes for what lies about is his to say (main, 12-26 03:43: coins, 30 blocks and on into the jungle at night; his own wish)
        // and with neither a name nor a number it's what he sees from there, in front of him or behind (main, 12-26 09:38: 100 blocks for one cobblestone he had left lying a minute before; his own report)
        Map.entry(3503, """
            /fill ~-11 ~ ~-2 ~32 ~4 ~2 air
            /fill ~-11 ~-1 ~-2 ~32 ~-1 ~2 stone
            /kill @e[type=item,distance=..60]
            /clear @s
            /summon item ~2.5 ~ ~0.5 {Item:{id:"minecraft:prismarine_shard",count:1}}
            /summon item ~-9.5 ~ ~0.5 {Item:{id:"minecraft:prismarine_shard",count:1}}
            /summon item ~30.5 ~ ~0.5 {Item:{id:"minecraft:cobblestone",count:1}}
            look {"at":"around"}
            wait 20
            /fill ~8 ~ ~-2 ~8 ~4 ~2 stone
            pick_up {} => 1 lies out of sight from where you began, the nearest 1 cobblestone at
            /clear @s prismarine_shard 0 => [Ff]ound 2
            /clear @s cobblestone 0 => ![Ff]ound 1
            go {"to":"~ ~ ~"}
            /fill ~-2 ~ ~-2 ~16 ~4 ~2 air
            /fill ~-2 ~-1 ~-2 ~16 ~-1 ~2 stone
            /kill @e[type=item,distance=..30]
            /clear @s
            /summon item ~4.5 ~ ~0.5 {Item:{id:"minecraft:emerald",count:3}}
            /summon item ~13.5 ~ ~0.5 {Item:{id:"minecraft:emerald",count:2}}
            /summon item ~15.5 ~ ~0.5 {Item:{id:"minecraft:emerald",count:1}}
            look {"at":"around"}
            wait 20
            pick_up {"what":"emerald","within":6} => 2 lie farther off, the nearest 2 emerald at
            /clear @s emerald 0 => [Ff]ound 3
            pick_up {"what":"emerald","within":2} => you see no emerald lying about that near: 2 lie farther off
            pick_up {"what":"emerald"} => !farther
            /clear @s emerald 0 => [Ff]ound 6"""),
        // prices (coop world, 12-26 01:43: "sells 1 saddle for 6 emerald", by the game's lists, passed on in a pack whose traders take coins): the lists' word says it's theirs; a trader's window he has read counts more, and shows whose money is used here
        Map.entry(3499, """
            /kill @e[type=villager,distance=..30]
            /summon villager ~2 ~ ~ {NoAI:1b,PersistenceRequired:1b,CustomName:'"Nell"',VillagerData:{profession:"minecraft:farmer",level:2,type:"minecraft:plains"},Offers:{Recipes:[{buy:{id:"minecraft:emerald",count:6},sell:{id:"minecraft:lily_of_the_valley",count:1},maxUses:12},{buy:{id:"minecraft:emerald",count:3},sell:{id:"minecraft:bread",count:4},maxUses:12}]}}
            wait 40
            know saddle => by the game's own lists: .*leatherworker \\(master\\) sells 1 saddle for 6 emerald.*You've had no trade window open here yet
            know dirt => !trade window
            /tag @s add othermod_stall
            use {"on":"villager"} => OPEN: .*36, 1 lily_of_the_valley
            press {"what":"close"}
            know saddle => !6 emerald
            know saddle => leatherworker \\(master\\) sells 1 saddle[;.] .*no trade window you had open here did.*day \\d+, Nell at .*36, 1 lily_of_the_valley
            know lily_of_the_valley => In a trade window here you saw it: day \\d+, Nell at [^"]*"36, 1 lily_of_the_valley"
            know leatherworker => by the game's own lists.*sells 1 saddle[;.]
            know leatherworker => !for \\d+ emerald
            saved Nell at => yes
            /tag @s remove othermod_stall
            use {"on":"villager"} => 6 emerald -> 1 lily_of_the_valley
            press {"what":"close"}
            know saddle => sells 1 saddle for 6 emerald.*You've seen it in no trade window here yet
            know lily_of_the_valley => "6 emerald -> 1 lily_of_the_valley[^"]*"; day \\d+, Nell at [^"]*"36, 1 lily_of_the_valley"
            /kill @e[type=villager,distance=..30]"""));
}
