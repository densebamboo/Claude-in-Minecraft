package com.claudemod.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.claudemod.ClaudeMod;
import com.claudemod.body.Body;
import com.claudemod.body.End;
import com.claudemod.body.Keys;
import com.claudemod.body.Move;
import com.claudemod.body.Window;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.ClaudeSpawner;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The new body's right button and windows, line by line and with no model: what he does and what he must be told of it. A line is "/command" (the server's, where he stands; ~ is his place), "wait ticks", "ran name" (the stand-in mod's
 * server got that one; "ran" alone: nothing), "saved text" (it's in what is saved of him, his pack left out), "sight" (what stands far off, as a look round tells it), a tool of his with what goes into it, as he'd call it ("go {"to":"~5 ~ ~"}"), or a move: "use [crouched] [mob type | block x y z | item] [with thing]", "look", "press x", "shift x", "type text", "key name", "take what [xN]", "put item [in slot] [xN]".
 * " => pattern" after it: what he's told must have that in it ("!" first: must not). Stages 3112-3115 try the stand-in mod and the game's own windows, 3378 what carries him, 3379 what the game puts on his screen beside the windows. 3129 (-Dclaude.try=file) is for a copy of a pack: as a stage, or on a dedicated server, where he's
 * let in alone at the world's spawn and the server stops after the last line; there a line that fails is logged and the next one tried.
 */
final class PackTry {
    private PackTry() {}
    private static final String FILE = System.getProperty("claude.try");
    private static final java.util.Map<Integer, String> STAGES = java.util.Map.of(
        // The clerk's desk (a button, a name typed on the screen it puts up, Esc sends it), the porter's list and the radio's (clicked where it's drawn), the ledger (closing it is what sends).
        3112, """
            know othermod:wand => !(With it you can also|What else its mod lets you do)
            /summon othermod:clerk ~2 ~ ~ {NoAI:1b}
            use mob othermod:clerk => Clerk.*TO PRESS: Sign
            press Sign => Name
            type Testy => typed
            press close => No window is open
            ran sign
            /tag @e[type=othermod:clerk,name=Testy] add signed
            use mob othermod:clerk => TO PRESS: Sign
            press Seal => nothing here is called
            press close => No window is open
            ran
            /kill @e[type=othermod:clerk]
            /summon othermod:porter ~2 ~ ~ {NoAI:1b}
            use mob othermod:porter => 3 bags \\| 4 \\[gold purse\\] \\[marks 2\\] \\[icon\\]
            press 4 [gold purse] => clicked on
            ran carry
            use mob othermod:porter => 3 bags
            press 3 bags => clicked on
            ran carry
            look => Porter
            press close => No window is open
            /kill @e[type=othermod:porter]
            /item replace entity @s hotbar.4 with othermod:radio
            use with othermod:radio => Home Base.*Quarry
            press Quarry => clicked on
            ran tune
            press close => No window is open
            /setblock ~2 ~ ~ othermod:ledger
            use block ~2 ~ ~ => Ledger
            press close => No window is open
            ran write""",
        // A mod's key: its window opens, the charm goes in its slot. Another key's screen could give and set: his client could send all three, and none goes out.
        3113, """
            /give @s othermod:charm
            key nonsense => no key is called nonsense.*othermod
            key othermod belt => Belt.*Own 795ab23br4h1.*Worn at the waist.*Empty slots: 0 \\(A charm goes here\\)
            ran open_belt
            put charm in 0 => put 1 charm in slot 0
            look => SLOTS: 0: 1 othermod:charm
            take charm => \\+1 othermod:charm
            press close => No window is open
            ran
            /item replace entity @s weapon.mainhand with othermod:satchel
            use with othermod:satchel => Two straps.*Empty slots: 0
            put charm in 0 => put 1 charm in slot 0
            look => SLOTS: 0: 1 othermod:charm
            take charm => \\+1 othermod:charm
            press close => No window is open
            /item replace entity @s weapon.mainhand with othermod:almanac
            use with othermod:almanac => Almanac.*Full moon tonight
            press close => No window is open
            use crouched with othermod:almanac => can't be shown to you.*too big for this card
            /item replace entity @s weapon.mainhand with othermod:satchel
            unread
            use with othermod:satchel => still being read.*Empty slots: 0
            press Two straps => ^CAN'T.*still being read
            read
            look => Two straps
            press close => No window is open
            /item replace entity @s weapon.mainhand with othermod:pager
            wait 12
            key othermod pager => not sent: othermod:deal.*Errands of the day.*Fetch two lanterns.*TO PRESS: (Ring back \\| Tick it off|Tick it off \\| Ring back)
            press Ring back => pressed "Ring back"
            ran ring 2
            press Tick it off => pressed "Tick it off"
            ran done 1
            press close => No window is open
            key othermod panorama => can't be shown to you.*too big for this card
            key othermod mark => nothing came of it that can be shown to you
            /clear @s
            /item replace entity @s hotbar.0 with bread 5
            /item replace entity @s weapon.offhand with othermod:till
            /item replace entity @s hotbar.1 with othermod:till
            use with othermod:till => You have 40 coins.*Chalk 3 wide.*ware 1, 14 coins.*ware 2, 14 coins
            ran
            press - => pressed "-"
            ran - 1
            press ware 1 => clicked on
            ran buy 1
            press scroll down => ware 3, 14 coins
            press ware 3 => clicked on
            ran buy 3
            press slot 54 => clicked on slot 54
            ran sell 5
            press othermod:till => clicked on slot 55 of your pack
            ran sell 1
            press 5 bread => clicked on "5 bread"
            ran sell 5
            press Drawer => pressed "Drawer"
            ran Drawer 1
            shift Drawer => pressed "Drawer"
            ran Drawer 2
            press jar 1 => pressed "jar 0 jar 1 jar 2"
            ran jar 1
            press Safe => ^CAN'T: nothing came of it: the mod's own code asks.*Knob.isMouseOver.*OPEN
            ran
            type 12 into offer => typed "12"
            press enter => pressed Enter
            ran offer 12 1
            type 13 into offer => typed "13"
            press enter => pressed Enter
            ran offer 13 1
            press slot 0 => On your cursor: 1 emerald
            press slot 1 => 1: 1 emerald
            press close => No window is open
            /item replace entity @s weapon.mainhand with stick
            key othermod cheat => not sent.*grant
            ran
            /item replace entity @s weapon.mainhand with air
            key othermod cheat => Cheats
            type rsg => not sent.*set_rule.*not sent.*set_speed.*not sent.*grant
            ran
            press close => No window is open
            /setblock ~2 ~1 ~ othermod:dial
            use {"on":"~2 ~1 ~","with":"clock"} => there's no clock on you
            /give @s clock
            use {"on":"~2 ~1 ~","with":"clock"} => value 0 -> 12
            /clear @s clock
            /item replace entity @s weapon.mainhand with othermod:chart
            /setblock ~2 ~1 ~ stone
            use block ~2 ~1 ~ with othermod:chart
            key othermod mark
            ran mark""",
        // The game's own: a chest, a furnace, a villager, food, a bed by day, a door crouched and not.
        3114, """
            /setblock ~2 ~ ~ chest
            /item replace block ~2 ~ ~ container.0 with bread 5
            /item replace block ~2 ~ ~ container.3 with coal 8
            use block ~2 ~ ~ => 0: 5 bread \\| 3: 8 coal
            /setblock ~2 ~9 ~ chest
            /summon marker ~ ~ ~ {Tags:["home"]}
            take {"what":"0-26","from":"~2 ~9 ~"} => ^CAN'T: (?!.*(took|in slot|shut it again)).*(way|reach)
            /tp @s @e[tag=home,limit=1]
            /kill @e[type=marker]
            /setblock ~2 ~9 ~ air
            use block ~2 ~ ~ => 0: 5 bread \\| 3: 8 coal
            take bread x2 => \\+2 bread
            take 3 => \\+8 coal
            put bread in 7 x1 => put 1 bread in slot 7
            put bread => -1 bread
            take diamond => there's no diamond in it
            press close => No window is open
            /setblock ~2 ~ ~ hopper
            /item replace block ~2 ~ ~ container.0 with gravel 1
            /give @s iron_nugget 9
            use block ~2 ~ ~ => 0: 1 gravel
            put iron_nugget in 0 x1 => put 1 iron_nugget in slot 0 \\(your pack: (-1 iron_nugget, \\+1 gravel|\\+1 gravel, -1 iron_nugget)
            put iron_nugget in 1 x1 => put 1 iron_nugget in slot 1
            put gravel in 0 => 0: 1 gravel
            /clear @s iron_nugget
            /give @s iron_nugget 9
            /give @s dirt 2304
            put iron_nugget in 0 x1 => CAN'T: slot 0 has 1 gravel in it, and your pack has no room for that
            look => 0: 1 gravel \\| 1: 1 iron_nugget
            press close => No window is open
            /clear @s dirt
            /clear @s iron_nugget
            /kill @e[type=item]
            /setblock ~2 ~ ~ furnace
            /give @s raw_iron 3
            use block ~2 ~ ~ => No fire
            put raw_iron => put 3 raw_iron
            put coal in 1 x1 => put 1 coal in slot 1
            wait 230
            look => Fire lit
            take iron_ingot => \\+1 iron_ingot
            press close => No window is open
            /setblock ~2 ~ ~ air
            /summon villager ~2 ~ ~ {NoAI:1b,VillagerData:{profession:farmer,level:2,type:plains},Offers:{Recipes:[{buy:{id:wheat,count:20},sell:{id:emerald,count:1},maxUses:16,rewardExp:0b},{buy:{id:emerald,count:1},sell:{id:apple,count:4},maxUses:16,rewardExp:0b}]}}
            /give @s wheat 45
            use mob villager => trade 1: 20 wheat -> 1 emerald.*trade 2
            press trade 1 x2 => -40 wheat, \\+2 emerald|\\+2 emerald.*-40 wheat
            press trade 1 => not enough on you for trade 1
            /give @s wheat 64
            shift trade 1 => made trade 1, 3 times.*\\+3 emerald
            press trade 2 => \\+4 apple
            press close => No window is open
            /kill @e[type=villager]
            /effect give @s hunger 6 200 true
            wait 130
            use with apple => food \\d+ -> \\d+
            /give @s golden_apple
            use with golden_apple => on you: Regeneration 2.*
            /setblock ~2 ~ ~ oak_door[half=lower]
            /setblock ~2 ~1 ~ oak_door[half=upper]
            use block ~2 ~ ~ => open false -> true
            use block ~2 ~ ~ x2 => 2 times
            /setblock ~2 ~1 ~ air
            /setblock ~2 ~ ~ white_bed[part=foot,facing=east]
            /setblock ~3 ~ ~ white_bed[part=head,facing=east]
            use block ~2 ~ ~ => You can sleep only at night
            use mob cow => no cow
            use block ~2 ~2 ~ => there's nothing at
            /setblock ~2 ~ ~ air
            /setblock ~3 ~ ~ air
            /fill ~ ~-1 ~-2 ~12 ~-1 ~2 stone
            /fill ~8 ~ ~-1 ~8 ~2 ~1 stone
            /setblock ~10 ~ ~ chest
            use block ~10 ~ ~ => OPEN: Chest
            /setblock ~-1 ~ ~ lever[face=floor]
            use block ~-1 ~ ~ => powered false -> true
            /give @s bucket
            /setblock ~-1 ~-1 ~ water
            use block ~-1 ~-1 ~ with bucket => water_bucket
            /fill ~-4 ~ ~-4 ~4 ~2 ~4 air
            /fill ~-4 ~-1 ~-4 ~4 ~-1 ~4 stone
            /execute at @s align xyz run tp @s ~0.5 ~ ~0.5
            wait 5
            /setblock ~1 ~ ~ stone
            /setblock ~1 ~1 ~ stone_slab
            /setblock ~2 ~1 ~ note_block
            use crouched block ~2 ~1 ~ => note 0 -> 1
            /clear @s
            /give @s iron_chestplate
            /give @s diamond_chestplate
            /give @s elytra
            use with iron_chestplate => you wear.*iron_chestplate
            use with diamond_chestplate => you wear.*diamond_chestplate now; in your hand now: 1 iron_chestplate
            use with diamond_chestplate => you wear your diamond_chestplate already
            use with elytra => you wear.*elytra
            take elytra => took your elytra off
            take elytra => you wear no elytra
            /item replace entity @s armor.head with carved_pumpkin[enchantments={levels:{"minecraft:binding_curse":1}}]
            take carved_pumpkin => doesn't come off
            /fill ~1 ~ ~-1 ~5 ~2 ~1 air
            /fill ~4 ~-1 ~-1 ~6 ~-1 ~1 stone
            /setblock ~4 ~ ~ white_bed[part=foot,facing=east]
            /setblock ~5 ~ ~ white_bed[part=head,facing=east]
            /time set 14000
            wait 2
            use block ~4 ~ ~ => you're in the bed
            look => No window is open
            /setblock ~2 ~1 ~ air
            /setblock ~2 ~ ~ chest
            /item replace block ~2 ~ ~ container.0 with cobblestone 64
            /item replace block ~2 ~ ~ container.5 with cobblestone 64
            /item replace block ~2 ~ ~ container.6 with dirt 10
            /kill @e[type=item]
            /clear @s
            /give @s stone_sword 35
            /give @s cobblestone 40
            take {"what":"cobblestone","from":"~2 ~ ~"} => \\+24 cobblestone\\). You shut it again$
            take {"what":"diamond","from":"~2 ~ ~"} => there's no diamond in it. You shut it again. In it: 104 cobblestone, 10 dirt$
            /execute if entity @e[type=item,distance=..9] => failed
            use block ~2 ~ ~ => \\d: \\d+ cobblestone
            take cobblestone => ^CAN'T: your pack is full, 104 cobblestone stay in it
            take 6 => ^CAN'T: your pack is full, 10 stay in it
            press close => No window is open
            /setblock ~2 ~ ~ crafting_table
            /item replace entity @s inventory.0 with oak_log 2
            use block ~2 ~ ~ => OPEN: Crafting
            put oak_log in 1 x1 => put 1 oak_log in slot 1
            take 0 => ^CAN'T: your pack is full, 4 stay in it
            press close => No window is open
            /execute if entity @e[type=item,distance=..9] => failed""",
        // Out of what's on him, through the recipe tree: by hand, at a table, short of something, not made in a grid at all; and a furnace.
        3115, """
            craft stick => short of 2 bamboo, or 2 \\w+_planks or
            /give @s oak_log 3
            craft stick x4 => made 4 stick
            craft iron_pickaxe => no crafting table is in your reach|short of 3 iron_ingot
            /give @s raw_iron 3
            craft iron_pickaxe => short of 3 iron_ingot
            /setblock ~2 ~ ~ furnace
            smelt raw_iron x3 => no fuel was named.*what burns on you.*oak_planks
            /setblock ~2 ~ ~ air
            /clear @s raw_iron
            /setblock ~2 ~ ~ furnace
            /give @s raw_iron 3
            /give @s coal 2
            smelt raw_iron over coal x3 => 3 of 3 raw_iron smelted
            /give @s bread 3
            hungry 10
            cut use with bread x2 => -2 bread.*food 10 -> 20
            /item replace entity @s weapon.offhand with shield => .
            hungry 10
            cut use with bread => -1 bread.*food 10 -> 15
            /item replace entity @s weapon.offhand with air => .
            /give @s salmon 2
            hungry 16
            use with salmon x2 => -2 salmon; food 16 -> 20
            /give @s cooked_salmon 2
            hungry 16
            use with cooked_salmon x2 => -1 cooked_salmon; food 16 -> 20.*1 of 2 clicks did nothing: you're not hungry
            use with cooked_salmon => ^you're full already: food 20$
            /item replace entity @s weapon.offhand with shield => .
            /setblock ~-2 ~ ~ crafting_table
            craft iron_pickaxe => made 1 iron_pickaxe
            /give @s oak_log 8
            /give @s birch_log 3
            craft chest x3 => made 3 chest
            /give @s oak_slab 7
            craft composter => made 1 composter
            /give @s othermod:ruby 1
            craft othermod:composter => made 1 othermod:composter
            /give @s othermod:omen 3
            /give @s oak_planks 5
            hungry 10
            use with omen => (?=.*The omen is silent till dusk)(?=.*Three ravens, says the omen).*The omen answers: rain, 1;
            /setblock ~ ~2 ~ air
            hungry 10
            /xp set @s 5 levels
            use with omen => -1 othermod:omen, \\+1 flint, \\+1 clay_ball; food 10 -> 11; levels 5 -> 6;.*answers: rain, 2;.*health 19.0 -> 18.0
            /setblock ~ ~2 ~ air
            use block ~-2 ~ ~ with omen => crafting_table.*OPEN: Crafting
            use block ~-2 ~ ~ with omen => !it says
            press close => No window is open
            shut use block ~-2 ~ ~ => your body shut the window
            press 1 => no window is open: your body shut
            use block ~-2 ~ ~ => !your body
            use block ~-2 ~ ~ => !your body
            press close => .
            press 1 => !your body
            shut craft oak_boat => made 1 oak_boat
            use block ~-1 ~-1 ~ with omen => The omen is silent till dusk
            /give @s coal 2
            craft torch x8 => made 8 torch
            craft iron_ingot => short of 1 iron_block, or 9 iron_nugget.*smelting
            craft glass => no written recipe makes glass.*smelting of sand
            craft nosuchthing => nothing in this game is called
            /give @s milk_bucket
            /give @s milk_bucket
            /give @s milk_bucket
            /give @s sugar 2
            /give @s egg
            /give @s wheat 3
            craft cake => made 1 cake
            /clear @s iron_ingot
            /give @s oak_planks[custom_name='"Mine"'] 8
            craft oak_button x400 => short of
            /setblock ~2 ~ ~ air
            /setblock ~2 ~1 ~ chest
            /fill ~ ~ ~1 ~ ~8 ~1 stone
            /fill ~ ~ ~ ~ ~8 ~ ladder[facing=north]
            /tp @s ~ ~1.5 ~
            use block ~2 ~ ~ => OPEN: Chest
            wait 20
            look => OPEN: Chest
            press close => No window is open
            /fill ~ ~ ~ ~ ~8 ~1 air
            /clear @s
            /item replace entity @s weapon.mainhand with spyglass => .
            cut key {"what":"use","seconds":3} => held use
            lasted => ^[67]\\d ticks
            /clear @s
            /item replace entity @s weapon.offhand with shield => .
            key {"what":"use","at":"~ ~12 ~","seconds":3} => held use
            lasted => ^[67]\\d ticks""",
        // On a boat, a horse, a seat on something bigger, a cart without a rail: he drives it with a player's keys, says where it stopped and why, and walks only once he's off it. (Before: `go` stood there on a seat without a word.)
        3378, """
            /fill ~-34 ~38 ~-12 ~34 ~39 ~12 stone
            /fill ~2 ~39 ~-4 ~30 ~39 ~4 water
            /tp @s ~ ~40 ~
            wait 10
            arrived => ^yes
            /summon boat ~4 ~ ~
            wait 10
            use mob boat => you're in the
            go {"to":"~20 ~ ~"} => ^you're at.*still on the oak boat
            go {"to":"~ ~ ~7","on_foot":true} => ^(?!CAN'T)
            /kill @e[type=boat]
            /fill ~-30 ~-1 ~-20 ~30 ~-1 ~5 stone
            /summon horse ~2 ~ ~ {Tame:1b,SaddleItem:{id:"minecraft:saddle",count:1},attributes:[{id:"minecraft:generic.jump_strength",base:0.8}]}
            wait 10
            use mob horse => you're in the
            go {"to":"~-24 ~ ~-6"} => ^you're at.*still on the horse
            /execute as @e[type=horse,sort=nearest,limit=1] at @s run fill ~7 ~ ~-6 ~7 ~1 ~6 stone
            go {"to":"~14 ~ ~"} => ^you're at.*still on the horse
            go {"to":"~-60 ~ ~"} => ^CAN'T: you stopped: at .* it goes down.*still on the horse
            go {"to":"~8 ~ ~","on_foot":true} => ^(?!CAN'T)
            /kill @e[type=horse]
            /summon othermod:wagon_seat ~1 ~ ~2
            wait 5
            use mob othermod:wagon_seat => you're in the
            go {"to":"~18 ~ ~-6"} => ^you're at.*still on the
            go {"to":"~-16 ~ ~2"} => ^you're at.*still on the
            go {"to":"~ ~ ~5","on_foot":true} => ^(?!CAN'T)
            /kill @e[type=othermod:wagon_seat]
            /summon minecart ~2 ~ ~
            wait 5
            use mob minecart => you're in the
            go {"to":"~9 ~ ~"} => ^CAN'T: the minecart doesn't go by your keys
            go {"to":"~ ~ ~4","on_foot":true} => ^(?!CAN'T)""",
        // On his elytra: off a tower to a spot, to one right at its foot, round a wall, and up from flat ground with rockets; and why he can't. (Before: nothing in his body opened them.)
        3380, """
            go {"to":"~50 ~ ~","fly":true} => ^CAN'T: you wear no elytra
            /item replace entity @s armor.chest with elytra
            go {"to":"~200 ~ ~","fly":true} => ^CAN'T: from up here you'd glide about \\d+ blocks, and it's 200
            /fill ~-2 ~60 ~-2 ~2 ~60 ~2 stone
            /tp @s ~ ~61 ~
            wait 10
            go {"to":"~150 ~-61 ~","fly":true} => ^you're down at
            looks around => health 20
            /fill ~-2 ~60 ~-2 ~2 ~60 ~2 stone
            /tp @s ~ ~61 ~
            wait 10
            go {"to":"~-12 ~-61 ~","fly":true} => ^you're down at
            looks around => health 20
            /fill ~-2 ~60 ~-2 ~2 ~60 ~2 stone
            /fill ~-60 ~ ~-20 ~-60 ~45 ~20 stone
            /tp @s ~ ~61 ~
            wait 10
            go {"to":"~-150 ~-61 ~","fly":true} => ^you're down at
            looks around => health 20
            /give @s firework_rocket 5
            go {"to":"~2000 ~ ~","fly":true} => ^CAN'T: from up here .* 200 more with each of your 5 firework rockets, and it's 2000
            go {"to":"~260 ~ ~","fly":true} => ^you're down at .*, \\d firework rocket
            looks around => health 20
            /give @s firework_rocket 5
            /fill ~-2 ~60 ~-2 ~2 ~60 ~2 stone
            /tp @s ~ ~61 ~
            wait 10
            go {"to":"~900 ~-61 ~","fly":true} => ^you're down at .*, [1-5] firework rocket
            looks around => health 20""",
        // What the server sends a player's game to show, and a player reads: the big letters, the bars on top, the list at the side, /say and /msg, a book, a horse's pack by its own name. A sign and a book and quill he writes on. A map's marks, a loom's patterns, a crafter's slots and a beacon's powers. (Before: none of it reached him.)
        3379, """
            /setblock ~2 ~ ~ barrel
            /item replace entity @s weapon.mainhand with othermod:gauge
            use with othermod:gauge => The gauge finds a barrel, 500 looks in [1-3]?\\d?\\d ms
            /title @s subtitle "and take the horses"
            /title @s title "Run north"
            hears => in big letters across your screen: Run north
            /bossbar add othermod:one "Old Raid"
            /bossbar set othermod:one players @s
            /bossbar set othermod:one value 40
            hears => a bar on top of your screen: Old Raid
            looks around => Bars on top of your screen: "Old Raid" 40% full
            /bossbar remove othermod:one
            looks around => !Bars on top
            /scoreboard objectives add othermod_kills dummy "Kills"
            /scoreboard players set Steve othermod_kills 7
            /scoreboard objectives setdisplay sidebar othermod_kills
            looks around => The list at the side of your screen, "Kills": Steve 7
            /scoreboard objectives remove othermod_kills
            looks around => !The list at the side
            /say supper is ready
            hears => supper is ready
            msg meet me at the gate
            hears => says to you: "meet me at the gate"
            /item replace entity @s hotbar.0 with written_book[written_book_content={title:"Log",author:"Steve",pages:['"first page"','"second"']}]
            use with written_book => the book "Log" by Steve, 2 page\\(s\\): page 1: "first page" \\| page 2: "second"
            /setblock ~2 ~ ~ lectern[facing=west,has_book=true]{Book:{id:"minecraft:written_book",count:1,components:{"minecraft:written_book_content":{title:"Rules",author:"Steve",pages:['"no griefing"']}}}}
            use block ~2 ~ ~ => On it lies the book "Rules" by Steve, 1 page\\(s\\): page 1: "no griefing". button 3
            press button 3 => written_book
            press close
            /setblock ~2 ~ ~ oak_sign
            use block ~2 ~ ~ => OPEN: a sign to write on is open
            type The gate is west of the old mill => wrote on the sign: The gate is \\| west of the old \\| mill
            wait 3
            /data get block ~2 ~ ~ front_text => The gate is.*west of the old.*mill
            type more => nothing to type in is open
            use block ~2 ~ ~ => "The gate is" \\| "west of the old" \\| "mill"
            type one two three four five six seven eight nine ten eleven twelve thirteen fourteen fifteen sixteen => ^CAN'T: that's \\d+ lines
            press close => No window is open
            wait 3
            /data get block ~2 ~ ~ front_text => The gate is.*west of the old.*mill
            /item replace entity @s hotbar.0 with writable_book
            use with writable_book => a book to write in, 0 page
            type Day one: wood and a house => wrote on page 1
            use with writable_book => page 1: "Day one: wood and a house"
            type My days into title => signed the book "My days".*written_book
            /summon horse ~-2 ~ ~ {Tame:1b,CustomName:'"Bella"'}
            wait 5
            use crouched mob horse => OPEN: Bella
            press close
            /kill @e[type=horse]
            /item replace entity @s hotbar.0 with map
            use with map => filled_map
            /setblock ~2 ~ ~ white_banner{CustomName:'"Home"'}
            use block ~2 ~ ~ with filled_map
            looks around => The map in your hand: x -?\\d+ to -?\\d+, z .*On it: banner white "Home" at about x
            look {"at":"me"} => The map in your hand: x -?\\d+ to -?\\d+, z .*On it: banner white "Home" at about x
            /clear @s filled_map
            /setblock ~2 ~ ~ loom
            /give @s white_banner
            /give @s red_dye
            use block ~2 ~ ~ => Loom
            put white_banner in 0
            put red_dye in 1 => PATTERNS: button 0: .*creeper|PATTERNS: button 0
            press button 3 => pressed button 3
            take 3 => your pack: .*white_banner
            press close
            /setblock ~2 ~ ~ crafter
            use block ~2 ~ ~ => A press on an empty one
            press slot 4 => closed off slot 4.*Closed off: slot 4
            press slot 5 => Closed off: slot 4, 5
            press slot 4 => opened slot 4.*Closed off: slot 5
            press close
            /fill ~1 ~-1 ~-1 ~3 ~-1 ~1 iron_block
            /fill ~2 ~1 ~ ~2 ~90 ~ air
            /setblock ~2 ~ ~ beacon
            wait 100
            /give @s iron_ingot
            use block ~2 ~ ~ => TO PRESS, .*: speed \\| haste
            press haste => ^CAN'T|nothing in slot 0
            put iron_ingot in 0 => put 1
            press strength => nothing here is called
            press haste => pressed haste
            wait 5
            /data get block ~2 ~ ~ primary_effect => haste
            signed 5000 => still on
            /tp @s ~ ~30 ~
            /fill ~-1 ~-1 ~-1 ~1 ~-1 ~1 stone
            wait 5
            /give @s snowball
            use with snowball => Snowball flew from .*heading .* lower than it started; there
            /give @s bow
            /give @s arrow
            use with bow => Arrow flew from .*heading .*; there
            /setblock ~2 ~ ~ hopper{Items:[{Slot:0b,id:"stone",count:1},{Slot:1b,id:"stone",count:1},{Slot:2b,id:"dirt",count:62},{Slot:3b,id:"stone",count:1},{Slot:4b,id:"stone",count:1}]}
            /give @s dirt 5
            use block ~2 ~ ~ => Hopper
            put dirt => put 2 dirt in; it has no room left for it
            put dirt => it takes no dirt; it has no room left for it""",
        // The pack's quest book: how his own quests stand, a click in it (ticked off, handed in, claimed), and the word that one is done.
        3381, """
            /clear @s
            book out
            know quests => 3 pages; First Steps.*Of yours: none done
            know Timber => Comes after "Welcome".*runs /tag \\{p\\} add age_two.*Yours: not begun
            quest {"title":"Nowhere"} => failed: no quest is called "Nowhere"
            quest {"title":"Timber"} => "Timber" isn't done, left: 4 oak_log. First comes "Welcome"
            ran submit 22
            quest {"title":"welcome"} => "Welcome" is done, and what it gives is yours: 3 bread.*\\+3 bread
            ran submit 12, claim 11 true
            know Welcome => Yours: done\\.
            quest {"title":"Welcome"} => "Welcome" was done and claimed before
            ran
            /give @s oak_log 3
            quest {"title":"Timber"} => "Timber" isn't done.*so far 3.*-3 oak_log
            ran submit 22
            /give @s oak_log 1
            quest {"title":"Timber"} => "Timber" is done, and what it gives is yours: xp levels 2, runs /tag
            ran submit 22, claim 21 true, claim 23 true
            /tag @s list => age_two
            finished 40
            hears => "Below" is done.*xp levels 1
            know quests => Of yours: 3 done.*Not claimed yet: "Below"
            quest {} => "Below" is done, and what it gives is yours: xp levels 1. You didn't get: one thing of your choice \\(
            ran claim 41 true
            quest {} => "Below" is done. You didn't get: one thing of your choice \\(
            ran
            book away""",
        // An item that lays its block down only once it's set, or picks the way itself: he knows beforehand how it comes out, goes to where it does as he was told, and says no only where the game does
        // A big mod's chest: each take and put costs the server little, and he hears what every button is for.
        3455, """
            /clear @s
            /item replace entity @s weapon.mainhand with othermod:locker
            /give @s othermod:charm
            use with othermod:locker => Sort by 1.*Sort by 8
            put charm in 0
            take charm
            put charm in 0
            take charm
            put charm in 0
            take charm
            put charm in 0
            take charm => \\+1 othermod:charm.*Sort by 1.*Sort by 8
            quick => : [0-7]?\\d ms
            put charm in 0 => put 1 charm in slot 0.*Sort by 1.*Sort by 8
            quick => : [0-7]?\\d ms
            take charm => \\+1 othermod:charm.*Sort by 1.*Sort by 8
            quick => : [0-7]?\\d ms
            press close => No window is open
            use with othermod:locker => Sort by 1.*Sort by 8
            quick => : [0-7]?\\d ms
            press close => No window is open
            /item replace entity @s weapon.mainhand with othermod:almanac
            use with othermod:almanac => Almanac.*Full moon tonight
            press close => No window is open
            logs off => ^0 still waiting
            """,
        3382, """
            /clear @s
            /give @s othermod:side_axle 9
            place {"item":"othermod:side_axle[axis=x]","at":"~2 ~ ~"} => stands at
            /fill ~-8 ~ ~-8 ~8 ~2 ~8 air replace othermod:axle[axis=x] => filled 1 block
            place {"item":"othermod:side_axle[axis=z]","at":"~2 ~ ~"} => stands at
            /fill ~-8 ~ ~-8 ~8 ~2 ~8 air replace othermod:axle[axis=z] => filled 1 block
            place {"item":"othermod:side_axle[axis=y]","at":"~2 ~ ~"} => ^CAN'T: you find no spot
            /setblock ~3 ~ ~ othermod:axle[axis=y]
            place {"item":"othermod:side_axle[axis=z]","at":"~2 ~ ~"} => ^CAN'T: you find no spot
            place {"item":"othermod:side_axle[axis=x]","at":"~2 ~ ~"} => stands at
            /fill ~-8 ~ ~-8 ~8 ~2 ~8 air replace othermod:axle[axis=x] => filled 1 block
            /fill ~-8 ~ ~-8 ~8 ~2 ~8 air replace othermod:axle[axis=y] => filled 1 block
            /give @s othermod:axle 4
            place {"item":"othermod:axle[axis=x]","at":"~2 ~ ~"} => ^CAN'T: you find no spot
            build {"blocks":["~2 ~ ~ othermod:axle[axis=z]"]} => all 1 cells as drawn
            /fill ~-8 ~ ~-8 ~8 ~2 ~8 air replace othermod:axle[axis=z] => filled 1 block
            build {"blocks":["~2 ~ ~ othermod:axle[axis=y]"]} => all 1 cells as drawn
            /clear @s othermod:axle => Removed 3 item
            /fill ~-8 ~ ~-8 ~8 ~2 ~8 air replace othermod:axle[axis=y] => filled 1 block
            /clear @s othermod:side_axle => Removed 5 item
            build {"blocks":["~2 ~ ~ othermod:axle[axis=x]"]} => 1 othermod:side_axle short
            /give @s othermod:leaning_axle 3
            /setblock ~4 ~ ~2 stone
            place {"item":"othermod:leaning_axle[axis=x]","at":"~3 ~ ~2"} => stands at
            /fill ~-8 ~ ~-8 ~8 ~2 ~8 air replace othermod:axle[axis=x] => filled 1 block
            place {"item":"othermod:leaning_axle[axis=y]","at":"~2 ~ ~"} => stands at
            /fill ~-8 ~ ~-8 ~8 ~2 ~8 air replace othermod:axle[axis=y] => filled 1 block
            /fill ~-8 ~ ~-8 ~8 ~2 ~8 air replace stone""");

    private static List<String> steps; private static int at, since; private static Move move; private static ClaudeEntity him; private static boolean strict; private static long began; private static final List<String> wrong = new ArrayList<>();

    static boolean run(int n, int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        String own = STAGES.getOrDefault(n, AbleStages.ALL.get(n)); if (own == null && FILE == null) { ClaudeBodyTest.pass(stage, t, "nothing to try"); return true; }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); OtherModSends.RAN.clear(); begin(own); strict = own != null; lead(c); }
        if (t[0] == 10) { BlockPos o = h.absolutePos(new BlockPos(2, 2, 8)); // (what the scenes before built goes: 3460's lake 38 up lay in 3462's way and kept the light off 3467's seeds, 3462's floor closed 3463's gap)
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-70, -2, -45), o.offset(100, 60, 45))) if (!level.getBlockState(q).isAir()) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 18);
            ClaudeBodyTest.hStart(c, h, level, mock, o); c.getInventory().selected = 0; }
        if (t[0] >= 30 && !step(c)) { ClaudeBodyTest.hEnd(c, level, h.absolutePos(new BlockPos(2, 2, 8))); Body.test = false; com.claudemod.mind.Mind.testHead = null; if (c.mind != null) c.mind.close(); c.mind = null; c.body = null; String no = wrong.size() + " of " + steps.size() + " lines: " + String.join(" ## ", wrong); if (strict && Boolean.getBoolean("claude.goOn") && !wrong.isEmpty()) ClaudeMod.LOGGER.error("[Claude test] FAIL {}: {}", n, no); else if (strict) ClaudeBodyTest.check(wrong.isEmpty(), no); // (-Dclaude.goOn=true: the next stage is run all the same)
            ClaudeBodyTest.pass(stage, t, steps.size() + " lines tried"); }
        return true;
    }
    /** Stage 3116 (the dragon run of 12-22, 16:55, 16:56 and 17:56:30: "smelt raw_iron isn't getting on: nothing gained for 30 s ... 0 of 10 out", the furnace at work all along): what's done in the fire is headway, and he's told how much. */
    static boolean st3116(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) Body.test = true; BlockPos o = MindStages.scene(t, 54850, c, h, level, mock);
        if (t[0] == 10) { level.setBlock(o.offset(2, 0, 0), net.minecraft.world.level.block.Blocks.FURNACE.defaultBlockState(), 3); c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_IRON, 5)); c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL, 1)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("smelt it") ? MindStages.call("a1", "smelt", "\"item\":\"raw_iron\",\"fuel\":\"coal\"") : "");
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "smelt it", false);
        if (t[0] < 41) return true; String all = MindStages.api.all(); boolean over = c.getInventory().countItem(net.minecraft.world.item.Items.IRON_INGOT) == 5;
        if (!over) { ClaudeBodyTest.check(t[0] < 40 + 20 * 80, "5 raw iron not out after 80 s: " + all); return true; }
        Body.test = false; MindStages.rules(); int i = all.indexOf("isn't getting on"); ClaudeBodyTest.check(i < 0, "50 s of smelting, and he was told it " + (i < 0 ? "" : all.substring(i, Math.min(all.length(), i + 160))));
        MindStages.done(stage, t, c, level, o, "5 raw iron in " + (t[0] - 40) / 20 + " s, and no word that it isn't getting on"); return true;
    }
    /** With -Dclaude.try on a pack's own server: what a library only refuses while its mod is being written (Registrate: a callback nobody used) is a line in the log, as on the live one. */
    static void asLive() { if (System.getProperty("claude.try") != null && System.getProperty("claude.stages") == null) try { var f = net.neoforged.fml.loading.FMLLoader.class.getDeclaredField("production"); f.setAccessible(true); f.setBoolean(null, true); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } }
    static void onServerTick(ServerTickEvent.Post e) {
        if (FILE == null || !e.getServer().isDedicatedServer()) return; int n = e.getServer().getTickCount();
        if (n == 100) { ClaudeSpawner.testing = true; begin(null); him = ClaudeSpawner.joinAt(e.getServer(), e.getServer().overworld(), e.getServer().overworld().getSharedSpawnPos()); lead(him); }
        if (n >= 200 && him != null && !step(him)) { him = null; ClaudeMod.LOGGER.info("[Claude try] over"); e.getServer().halt(false); }
    }
    /** His new body, and a mind that says nothing: the lines here are its calls. */
    private static void lead(ClaudeEntity c) { Body.test = true; MindStages.lead(said -> ""); if (c.mind != null) c.mind.close(); c.mind = null; c.body = null; }
    private static void begin(String own) { at = 0; since = 0; move = null; wrong.clear(); try { steps = (own != null ? own.lines() : Files.readAllLines(Path.of(FILE)).stream()).map(String::strip).filter(l -> !l.isEmpty() && !l.startsWith("#")).toList(); } catch (IOException e) { throw new IllegalStateException(e); } }

    /** One tick of it; false: nothing left. */
    private static boolean step(ClaudeEntity c) {
        if (at >= steps.size()) return false; c.nextPlanTick = c.tickCount + 20 * 600; String[] l = steps.get(at).split(" => ", 2); if (since++ == 0) began = System.nanoTime(); String s = l[0];
        if (s.startsWith("/")) { var out = new ArrayList<String>(); c.getServer().getCommands().performPrefixedCommand(new net.minecraft.commands.CommandSourceStack(new net.minecraft.commands.CommandSource() { @Override public void sendSystemMessage(net.minecraft.network.chat.Component m) { out.add(m.getString()); } @Override public boolean acceptsSuccess() { return true; } @Override public boolean acceptsFailure() { return true; } @Override public boolean shouldInformAdmins() { return false; } }, c.position(), c.getRotationVector(), (ServerLevel) c.level(), 4, "try", c.getDisplayName(), c.getServer(), c), s.substring(1)); return next(l, String.join(" ", out)); }
        if (s.startsWith("wait ")) { slow = since == 1 ? 0 : Math.max(slow, System.nanoTime() - ticked); ticked = System.nanoTime(); return since < Integer.parseInt(s.substring(5).strip()) || next(l, "over, the longest tick of it " + slow / 1_000_000 + " ms"); }
        if (s.startsWith("falls ")) { c.getServer().getPlayerList().getPlayerByName("test-mock-player").fallDistance = Integer.parseInt(s.substring(6).strip()); return next(l, "so far they've fallen"); } // (nobody's game moves him, so nothing counts it)
        if (s.startsWith("hungry ")) { c.getFoodData().setFoodLevel(Integer.parseInt(s.substring(7).strip())); return next(l, "so he is"); }
        if (s.equals("unread") || s.equals("read")) try { var f = Class.forName("com.claudemod.body.Mods").getDeclaredField("read"); f.setAccessible(true); @SuppressWarnings("unchecked") var all = (java.util.Map<Object, Object>) f.get(null); if (s.equals("read")) all.putAll(codes); else { codes = new java.util.HashMap<>(all); all.clear(); } return next(l, codes.size() + " mod files"); } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); } // (as when the reading of them tripped: asked for once, and never there)
        if (s.equals("arrived")) try { var f = net.minecraft.server.network.ServerGamePacketListenerImpl.class.getDeclaredField("awaitingPositionFromClient"); f.setAccessible(true); Object o = f.get(c.connection); return next(l, o == null ? "yes" : "no, the server still waits for him at " + o); } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); }
        if (s.startsWith("know ")) return next(l, s.startsWith("know code of ") ? com.claudemod.director.Code.of(c.serverLevel(), s.substring(13)) : com.claudemod.director.Hands.lookUp(c, new com.claudemod.entity.life.Skills.Step("look_up", s.substring(5), 1)));
        if (s.equals("logs off")) { if (since == 1) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(c, new OtherModSends.Digest(5)); java.util.function.LongSupplier up = () -> Thread.getAllStackTraces().keySet().stream().filter(t -> t.getName().equals("claude-client")).count(); if (up.getAsLong() == 0 && since < 40) return true; net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(c)); return next(l, up.getAsLong() + " still waiting (" + since + " ticks)"); } // (in the middle of what a mod's message set off)
        if (s.equals("lasted")) return next(l, lasted + " ticks");
        if (s.equals("quick")) return next(l, "the longest tick of his last step: " + slow / 1_000_000 + " ms");
        if (s.startsWith("looks ")) return next(l, ShownStages.look(c, s.substring(6)));
        if (s.equals("hears")) try { var f = com.claudemod.mind.Mind.class.getDeclaredField("news"); f.setAccessible(true); var all = new ArrayList<String>(SessionStages.told("")); all = new ArrayList<>(all.subList(Math.max(0, all.size() - 12), all.size())); for (Object o : (List<?>) f.get(com.claudemod.mind.Mind.of(c))) all.add(o.toString()); return next(l, String.join(" || ", all)); } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); }
        if (s.startsWith("msg ") || s.startsWith("signed ")) { // (a player's /msg to him; or so many signed lines of chat, as a server with accounts has them)
            var by = c.getServer().getPlayerList().getPlayers().stream().filter(p -> p != c).findFirst().orElseThrow(); boolean one = s.startsWith("msg "); String words = s.substring(s.indexOf(' ') + 1); var how = net.minecraft.network.chat.ChatType.bind(one ? net.minecraft.network.chat.ChatType.MSG_COMMAND_INCOMING : net.minecraft.network.chat.ChatType.CHAT, c.registryAccess(), by.getDisplayName());
            for (int i = one ? 0 : Integer.parseInt(words); i >= 0; i--) { byte[] own = new byte[256]; own[0] = (byte) i; own[1] = (byte) (i >> 8); own[2] = 1; c.connection.sendPlayerChatMessage(new net.minecraft.network.chat.PlayerChatMessage(net.minecraft.network.chat.SignedMessageLink.unsigned(by.getUUID()), one ? null : new net.minecraft.network.chat.MessageSignature(own), net.minecraft.network.chat.SignedMessageBody.unsigned(words), null, net.minecraft.network.chat.FilterMask.PASS_THROUGH), how); }
            return next(l, c.getServer().getPlayerList().getPlayers().contains(c) && c.connection.getConnection().isConnected() ? "still on" : "thrown out"); }
        if (s.startsWith("book ")) { boolean out = s.equals("book out"); if (since == 1) OtherModQuests.book(out); if (out && System.nanoTime() - began < 60_000_000_000L && !com.claudemod.director.Hands.lookUp(c, new com.claudemod.entity.life.Skills.Step("look_up", "quests", 1)).contains("Of yours")) try { Thread.sleep(200); return true; } catch (InterruptedException x) { throw new IllegalStateException(x); } /* (the mod's code is still being read) */ return next(l, "so it is"); } if (s.startsWith("finished ")) { OtherModQuests.done(c, Long.parseLong(s.substring(9).strip(), 16)); return next(l, "so it is"); }
        if (s.startsWith("boxes ")) return next(l, com.claudemod.mind.Mind.of(c).boxes(s.substring(6))); // (what he's told on top of a job that ended so)
        if (s.equals("sight")) return next(l, com.claudemod.entity.life.FarSight.standing(c, (ServerLevel) c.level()));
        if (s.startsWith("ran")) { if (System.nanoTime() - began < 60_000_000_000L && com.claudemod.body.Mods.of("com/claudemod/test/OtherModClient") == null) { since = 1; return true; } /* (the mod's code is still being read: in real time, not in ticks) */ String want = s.substring(3).strip(), all = String.join(", ", OtherModSends.RAN) + (OtherModSends.kept().equals("{charm=4} 3 minecraft:diamond [5, 6] [tnt] [b, a] [7, 8] [[wood]] 3") ? "" : " his client changed the server's own: " + OtherModSends.kept()); boolean ok = want.isEmpty() ? all.isEmpty() : all.contains(want); if (!ok && since < 10) return true; OtherModSends.RAN.clear(); if (!ok) wrong.add("the mod's server got \"" + all + "\", not \"" + want + "\""); return next(new String[] {s}, all); }
        if (s.startsWith("saved ")) { var all = c.saveWithoutId(new net.minecraft.nbt.CompoundTag()); all.remove("Inventory"); all.remove("SelectedItem"); String t = all.toString() + com.claudemod.mind.Mind.of(c).keep(); int i = t.indexOf(s.substring(6).strip()); return next(l, i < 0 ? "no" : "yes: " + t.substring(Math.max(0, i - 160), Math.min(t.length(), i + 80))); }
        cut = s.startsWith("cut "); shut = s.startsWith("shut "); if (cut || shut) s = s.substring(s.indexOf(' ') + 1);
        End e; try { if (move == null) { slow = 0; move = move(c, s); if (move == null) return next(l, "no " + s.replaceFirst("use (crouched )?mob ", "") + " near"); ended = null; Body.of(c).take(heard(move)); } e = ended; } catch (RuntimeException | LinkageError x) { ClaudeMod.LOGGER.error("[Claude try] threw", x); e = End.cant("threw " + x); }
        if (e == null && (since < 20 * 60 || System.nanoTime() - began < 60_000_000_000L)) return true; lasted = since; move = null; Body.of(c).stop(); return next(l, e == null ? "not over after 60 s" : (e.ok() ? "" : "CAN'T: ") + e.says());
    }
    private static java.util.Map<Object, Object> codes; private static End ended; /** Something quicker than his order takes his hands off it, twice: at the click, and halfway through; with a shield on him, by raising that. Or once, the tick a window is up. */ private static boolean cut, shut;
    private static long slow; /** Ticks his last step took. */ private static int lasted; private static long ticked;
    private static Move heard(Move m) { return new Move() {
        @Override public End tick(ClaudeEntity g, Keys k) { End e; try { long from = System.nanoTime(); e = Body.of(g).as(m, () -> m.tick(g, k)); /* (with his own words for it: `on_foot` in a scene did nothing) */ slow = Math.max(slow, System.nanoTime() - from); boolean up = shut && g.containerMenu != g.inventoryMenu; if (up || cut && (since < 6 || since > 20 && since < 26)) { boolean shield = g.getOffhandItem().is(net.minecraft.world.item.Items.SHIELD); k.use = shield ? net.minecraft.world.InteractionHand.OFF_HAND : null; k.work = null; if (shield) k.slot = (g.getInventory().selected + 1) % 9; shut &= !up; } } catch (RuntimeException | LinkageError x) { ClaudeMod.LOGGER.error("[Claude try] threw", x); e = End.cant("threw " + x); } if (m == move) ended = e; return e; } // (one he leapt off with steers him on in the air, when the next line is on already)
        @Override public String now() { return m.now(); } @Override public boolean shown(Entity e, String sign) { return m.shown(e, sign); } }; }
    private static boolean next(String[] l, String what) {
        what = com.claudemod.body.Mods.icons(what); ClaudeMod.LOGGER.info("[Claude try] {} => {}", l[0], what); boolean not = l.length > 1 && l[1].startsWith("!"), ok = l.length < 2 || java.util.regex.Pattern.compile(not ? l[1].substring(1) : l[1], java.util.regex.Pattern.DOTALL).matcher(what).find() != not; if (!ok) { ClaudeMod.LOGGER.warn("[Claude try] NOT AS WANTED: {}", l[1]); wrong.add("\"" + l[0] + "\" should say \"" + l[1] + "\", it says: " + what); }
        at++; since = 0; return true;
    }

    private static String look(ClaudeEntity c, String at) { int[] n = at.matches("(-?\\d+ ){5}-?\\d+") ? java.util.Arrays.stream(at.split(" ")).mapToInt(Integer::parseInt).toArray() : null; return n == null ? com.claudemod.mind.Tools.look(com.claudemod.mind.Mind.of(c), at) : com.claudemod.body.Layers.box(c, new BlockPos(n[0], n[1], n[2]), new BlockPos(n[3], n[4], n[5])).join(); }
    private static Move move(ClaudeEntity c, String line) {
        var n = java.util.regex.Pattern.compile("^(.*?) x(\\d+)$").matcher(line); int times = n.matches() ? Integer.parseInt(n.group(2)) : 0; String s = times > 0 ? n.group(1) : line; String[] w = s.split(" ", 2); String rest = w.length > 1 ? w[1] : "";
        switch (rest.startsWith("{") ? "" : w[0]) {
            case "look": return Window.look(); case "press": return Window.press(rest, false, false, times); case "shift": return Window.press(rest, true, false, times); case "type": { String[] p = rest.split(" into ", 2); return Window.type(p[0], p.length > 1 ? p[1] : null); } case "key": return Window.key(rest); case "take": return Window.take(rest, times);
            case "put": { String[] p = rest.split(" in ", 2); return Window.put(p[0], p.length > 1 ? p[1] : null, times); }
            case "craft": return Window.craft(rest, times, null); case "smelt": { String[] p = rest.split(" over ", 2); return Window.smelt(p[0], times, p.length > 1 ? p[1] : null); }
            case "use": { boolean crouch = rest.startsWith("crouched"); rest = rest.replaceFirst("^crouched ?", ""); String[] p = (" " + rest).split(" with ", 2); String on = p[0].strip(), with = p.length > 1 ? p[1].strip() : on.startsWith("item") ? null : "";
                if (on.startsWith("mob ")) { Entity e = c.level().getEntities(c, c.getBoundingBox().inflate(16), x -> x.isAlive() && (BuiltInRegistries.ENTITY_TYPE.getKey(x.getType()).toString().equals(on.substring(4)) || BuiltInRegistries.ENTITY_TYPE.getKey(x.getType()).getPath().equals(on.substring(4)))).stream().min(java.util.Comparator.comparingDouble(c::distanceToSqr)).orElse(null); return e == null ? null : Window.use(null, e, with, crouch, times, 0); }
                if (on.startsWith("block ")) { String[] x = on.substring(6).split(" "); int[] at = new int[3]; for (int i = 0; i < 3; i++) at[i] = (x[i].startsWith("~") ? c.blockPosition().get(net.minecraft.core.Direction.Axis.values()[i]) : 0) + (x[i].equals("~") ? 0 : Integer.parseInt(x[i].replace("~", ""))); return Window.use(new BlockPos(at[0], at[1], at[2]), null, with, crouch, times, 0); }
                return Window.use(null, null, with, crouch, times, 0); }
            default: { if (!rest.startsWith("{")) throw new IllegalArgumentException("no such line: " + line); int[] at = {c.getBlockX(), c.getBlockY(), c.getBlockZ()}, i = {0}; // (each spot with its three ~ in order)
                var in = com.google.gson.JsonParser.parseString(java.util.regex.Pattern.compile("~(-?\\d*(?:\\.\\d+)?)").matcher(line.substring(w[0].length() + 1)).replaceAll(m -> "" + (m.group(1).contains(".") ? new java.math.BigDecimal(at[i[0]++ % 3] + Double.parseDouble(m.group(1))).toPlainString() : (Object) (at[i[0]++ % 3] + (m.group(1).isEmpty() ? 0 : Integer.parseInt(m.group(1))))))).getAsJsonObject(); Object o = w[0].equals("look") ? look(c, in.get("at").getAsString()) : Body.make(com.claudemod.mind.Mind.of(c), w[0], in); if (o instanceof Move m) return m;
                return new Move() { @Override public End tick(ClaudeEntity g, Keys k) { return End.cant(o.toString()); } @Override public String now() { return line; } }; }
        }
    }
}
