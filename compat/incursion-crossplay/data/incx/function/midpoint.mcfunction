scoreboard players set #phase incx_g 3
title @a[tag=incx_playing] title {"text":"MIDPOINT","color":"gold"}
tellraw @a {"text":"Hardcore begins. Titan snap unlocked. Thor may exercise judgement.","color":"aqua"}
tellraw @a [{"text":"The Ashen Tyrant is ","color":"red"},{"selector":"@a[tag=incx_tyrant]"}]
playsound minecraft:entity.lightning_bolt.thunder master @a[tag=incx_playing] ~ ~ ~ 0.6 1
