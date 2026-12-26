scoreboard players operation @s incx_earth = #next incx_g
scoreboard players operation @s incx_loc = @s incx_earth
scoreboard players add #next incx_g 1
execute if score #next incx_g > #earths incx_g run scoreboard players set #next incx_g 1
tag @s remove incx_pending
gamemode survival @s
function incx:warp/current
tellraw @s [{"text":"Your Earth: ","color":"gold"},{"score":{"name":"@s","objective":"incx_earth"}}]
