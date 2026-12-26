scoreboard players set #phase incx_g 3
execute as @a[tag=incx_titan,tag=!incx_dead] run clear @s minecraft:gold_ingot[minecraft:custom_data~{incx_relic:"balance_gauntlet"}]
execute as @a[tag=incx_titan,tag=!incx_dead] run give @s minecraft:gold_ingot[minecraft:custom_data={incx_relic:"balance_gauntlet_active"},minecraft:custom_model_data=780004,minecraft:custom_name='{"text": "Balance Gauntlet · Stones", "italic": false}',minecraft:max_stack_size=1] 1
title @a[tag=incx_playing] title {"text":"MIDPOINT","color":"gold"}
tellraw @a {"text":"Hardcore begins. Titan snap unlocked. Thor may exercise judgement.","color":"aqua"}
tellraw @a [{"text":"The Ashen Tyrant is ","color":"red"},{"selector":"@a[tag=incx_tyrant]"}]
playsound minecraft:entity.lightning_bolt.thunder master @a[tag=incx_playing] ~ ~ ~ 0.6 1
