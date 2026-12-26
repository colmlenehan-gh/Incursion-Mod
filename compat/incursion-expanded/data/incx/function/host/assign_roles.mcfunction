execute store result score #count incx_g if entity @a[tag=incx_playing,tag=!incx_pending]
execute unless score #count incx_g matches 3.. run return fail
tag @a[tag=incx_playing,sort=random,limit=1] add incx_tyrant
tag @a[tag=incx_playing,tag=!incx_tyrant,sort=random,limit=1] add incx_titan
tag @a[tag=incx_playing,tag=!incx_tyrant,tag=!incx_titan,sort=random,limit=1] add incx_thor
tellraw @a[tag=incx_tyrant] {"text":"You are the Ashen Tyrant. You want collision. Your identity is secret.","color":"aqua"}
tellraw @a[tag=incx_tyrant] [{"text":"Secret Titan: ","color":"gold"},{"selector":"@a[tag=incx_titan]"}]
tellraw @a[tag=incx_titan] {"text":"You are Secret Titan. At midpoint /trigger incx_action set 5 when target Earth is selected.","color":"aqua"}
tellraw @a[tag=incx_thor] {"text":"You are Thor, protector. At midpoint you can pray; use /trigger incx_action set 4.","color":"aqua"}
tellraw @a [{"text":"Public champion Thor: ","color":"gold"},{"selector":"@a[tag=incx_thor]"}]
give @a[tag=incx_thor] minecraft:mace[minecraft:custom_data={incx_relic:"mjolnir"},minecraft:custom_model_data=780001,minecraft:custom_name='{"text": "Mjolnir", "italic": false}',minecraft:max_stack_size=1] 1
scoreboard players set @a[tag=incx_thor] incx_honour 50
give @a[tag=incx_titan] minecraft:gold_ingot[minecraft:custom_data={incx_relic:"balance_gauntlet"},minecraft:custom_model_data=780003,minecraft:custom_name='{"text": "Balance Gauntlet", "italic": false}',minecraft:max_stack_size=1] 1
scoreboard players set #phase incx_g 1
title @a[tag=incx_playing] title {"text":"CIVILISATION ERA","color":"gold"}
tellraw @a {"text":"Gather resources. Host: /function incx:host/incursion to begin collision countdown.","color":"aqua"}
recipe give @a[tag=incx_playing] incx:uru_ingot
recipe give @a[tag=incx_playing] incx:heart_of_storm
recipe give @a[tag=incx_playing] incx:living_worldwood
recipe give @a[tag=incx_playing] incx:titan_scanner
