execute store result score #yes incx_g if entity @a[tag=incx_playing,tag=!incx_dead,scores={incx_earth=10,incx_vote=15,incx_vtarget=13}]
execute unless score #yes incx_g > #eligible incx_g run return fail
execute if score #e13 incx_world matches 4..5 run return fail
execute store result score #tmp incx_g if entity @a[tag=incx_playing,tag=!incx_dead,scores={incx_earth=13,incx_vote=15,incx_vtarget=10}]
execute store result score #max incx_g if entity @a[tag=incx_playing,tag=!incx_dead,scores={incx_earth=13}]
scoreboard players operation #max incx_g /= #two incx_g
execute unless score #tmp incx_g > #max incx_g run return fail
execute store result score @s incx_tmp run clear @s minecraft:diamond 0
execute unless score @s incx_tmp matches 2.. run return fail
clear @s minecraft:diamond 2
scoreboard players set #e10 incx_plan 15
scoreboard players set #e13 incx_plan 15
tellraw @a {"text":"Earth 10 and 13 agreed to merge.","color":"aqua"}
scoreboard players set @s incx_vote 0
