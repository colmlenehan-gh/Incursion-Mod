execute unless entity @s[tag=incx_thor] run return fail
execute unless score #phase incx_g matches 3 run return fail
effect give @s minecraft:regeneration 15 1 true
effect give @s minecraft:resistance 15 2 true
tellraw @s {"text":"Thor protection activated.","color":"aqua"}
