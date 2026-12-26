execute store result score #count incx_g if entity @a[tag=incx_playing,tag=!incx_dead,scores={incx_earth=15}]
execute unless score #count incx_g matches 2.. run return fail
scoreboard players operation #count incx_g /= #two incx_g
execute store result score #eligible incx_g if entity @a[tag=incx_playing,tag=!incx_dead,tag=!incx_titan,tag=!incx_thor,scores={incx_earth=15}]
execute unless score #eligible incx_g matches 1.. run return fail
scoreboard players operation #count incx_g < #eligible incx_g
scoreboard players set #snap incx_g 1
tellraw @a {"text":"The Titan snapped Earth 15.","color":"aqua"}
tellraw @a [{"text":"Secret Titan revealed: ","color":"red"},{"selector":"@s"}]
function incx:snap/repeat_15
clear @s minecraft:gold_ingot[minecraft:custom_data~{incx_relic:"balance_gauntlet_active"}] 1
give @s minecraft:gold_ingot[minecraft:custom_data={incx_relic:"balance_gauntlet_cracked"},minecraft:custom_model_data=780005,minecraft:custom_name='{"text": "Cracked Balance Gauntlet", "italic": false}',minecraft:max_stack_size=1] 1
