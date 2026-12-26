execute if score #e14 incx_ark matches 0 if score #e14 incx_used matches 4.. run return fail
execute if score #e14 incx_used matches 16.. run return fail
execute store result score @s incx_tmp run clear @s minecraft:ender_eye 0
execute unless score @s incx_tmp matches 1.. run return fail
clear @s minecraft:ender_eye 1
scoreboard players add #e14 incx_used 1
tag @s add incx_space
scoreboard players set @s incx_loc 0
scoreboard players set @s incx_o2 180
function incx:warp/space
