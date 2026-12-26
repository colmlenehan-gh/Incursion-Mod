execute if score #e12 incx_world matches 4..5 run return fail
execute if entity @s[tag=incx_space] run return run function incx:land
execute if score #phase incx_g matches 4 run return run function incx:land
execute store result score @s incx_tmp run clear @s minecraft:ender_pearl 0
execute unless score @s incx_tmp matches 1.. run return fail
clear @s minecraft:ender_pearl 1
function incx:land
