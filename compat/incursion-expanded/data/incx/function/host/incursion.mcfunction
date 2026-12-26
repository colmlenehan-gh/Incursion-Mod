execute unless score #phase incx_g matches 1 run return fail
execute unless score #duration incx_g matches 10..31536000 run return fail
scoreboard players operation #left incx_g = #duration incx_g
scoreboard players operation #half incx_g = #duration incx_g
scoreboard players operation #half incx_g /= #two incx_g
scoreboard players set #phase incx_g 2
scoreboard players set #paused incx_g 0
scoreboard players set #snap incx_g 0
execute store result bossbar incx:clock max run scoreboard players get #duration incx_g
execute store result bossbar incx:clock value run scoreboard players get #left incx_g
bossbar set incx:clock visible true
title @a[tag=incx_playing] title {"text":"INCURSION","color":"gold"}
tellraw @a {"text":"Collision countdown started. At halfway, season deaths become permanent.","color":"aqua"}
