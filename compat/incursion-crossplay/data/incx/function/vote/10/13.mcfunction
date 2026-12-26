execute store result score #yes incx_g if entity @a[tag=incx_playing,tag=!incx_dead,scores={incx_earth=10,incx_vote=13,incx_vtarget=0}]
execute unless score #yes incx_g > #eligible incx_g run return fail
execute if score #e10 incx_ark matches 1 run return fail
execute store result score @s incx_tmp run clear @s minecraft:iron_ingot 0
execute unless score @s incx_tmp matches 16.. run return fail
clear @s minecraft:iron_ingot 16
scoreboard players set #e10 incx_ark 1
tellraw @a {"text":"Earth 10: ark project completed.","color":"aqua"}
scoreboard players set @s incx_vote 0
