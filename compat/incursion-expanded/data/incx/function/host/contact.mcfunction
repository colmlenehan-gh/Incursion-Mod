execute unless score #phase incx_g matches 1..3 run return fail
scoreboard players set #contact incx_g 1
tellraw @a {"text":"First Contact unlocked. Summit Station is open (action 24).","color":"aqua"}
