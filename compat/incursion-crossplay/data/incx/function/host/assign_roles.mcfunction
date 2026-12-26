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
give @a[tag=incx_thor] minecraft:trident 1
give @a[tag=incx_titan] minecraft:gold_ingot 1
scoreboard players set #phase incx_g 1
title @a[tag=incx_playing] title {"text":"CIVILISATION ERA","color":"gold"}
tellraw @a {"text":"Gather resources. Host: /function incx:host/incursion to begin collision countdown.","color":"aqua"}
