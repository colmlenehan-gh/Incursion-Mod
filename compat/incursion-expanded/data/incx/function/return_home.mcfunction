execute unless score @s incx_jailed matches 0 run return fail
execute unless score @s incx_loc matches -1 run return fail
scoreboard players operation @s incx_loc = @s incx_earth
function incx:warp/current
