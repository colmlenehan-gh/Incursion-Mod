execute unless score #phase incx_g matches 0 run return fail
scoreboard players set #earths incx_g 11
scoreboard players set #total incx_g 60
scoreboard players set #per incx_g 20
tellraw @a {"text":"Set up 11 Earth sectors. /function incx:host/start","color":"aqua"}
