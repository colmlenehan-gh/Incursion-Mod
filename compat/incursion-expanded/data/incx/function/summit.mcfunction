execute unless score #contact incx_g matches 1 run return fail
execute unless score @s incx_jailed matches 0 run return fail
execute if entity @s[tag=incx_space] run return fail
scoreboard players set @s incx_loc -1
function incx:warp/summit
