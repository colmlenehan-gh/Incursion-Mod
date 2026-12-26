execute unless entity @s[tag=incx_thor] run return fail
execute unless score #stormaxe incx_g matches 0 run return fail
execute unless block ~ ~-1 ~ minecraft:smithing_table run return fail
execute store result score @s incx_tmp run clear @s minecraft:netherite_ingot 0
execute unless score @s incx_tmp matches 1.. run return fail
execute store result score @s incx_tmp run clear @s minecraft:iron_ingot[minecraft:custom_data~{incx_relic:"uru_ingot"}] 0
execute unless score @s incx_tmp matches 3.. run return fail
execute store result score @s incx_tmp run clear @s minecraft:amethyst_shard[minecraft:custom_data~{incx_relic:"heart_of_storm"}] 0
execute unless score @s incx_tmp matches 1.. run return fail
execute store result score @s incx_tmp run clear @s minecraft:oak_log[minecraft:custom_data~{incx_relic:"living_worldwood"}] 0
execute unless score @s incx_tmp matches 1.. run return fail
clear @s minecraft:netherite_ingot 1
clear @s minecraft:iron_ingot[minecraft:custom_data~{incx_relic:"uru_ingot"}] 3
clear @s minecraft:amethyst_shard[minecraft:custom_data~{incx_relic:"heart_of_storm"}] 1
clear @s minecraft:oak_log[minecraft:custom_data~{incx_relic:"living_worldwood"}] 1
scoreboard players set #stormaxe incx_g 1
give @s minecraft:netherite_axe[minecraft:custom_data={incx_relic:"stormaxe"},minecraft:custom_model_data=780002,minecraft:custom_name='{"text": "Stormaxe", "italic": false}',minecraft:max_stack_size=1] 1
title @a title {"text":"STORMAXE FORGED","color":"gold"}
