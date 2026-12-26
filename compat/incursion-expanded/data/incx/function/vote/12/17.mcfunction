execute store result score #yes incx_g if entity @a[tag=incx_playing,tag=!incx_dead,scores={incx_earth=12,incx_vote=17,incx_vtarget=0}]
execute unless score #yes incx_g > #eligible incx_g run return fail
execute unless score #phase incx_g matches 3 run return fail
execute unless score #e12 incx_signed matches 1 run return fail
execute store result score @s incx_tmp run clear @s minecraft:gold_ingot 0
execute unless score @s incx_tmp matches 8.. run return fail
clear @s minecraft:gold_ingot 8
scoreboard players set #e12 incx_plan 17
tellraw @a {"text":"Earth 12: bargain project completed.","color":"aqua"}
scoreboard players set @s incx_vote 0
