execute store result score #yes incx_g if entity @a[tag=incx_playing,tag=!incx_dead,scores={incx_earth=15,incx_vote=10,incx_vtarget=10}]
execute unless score #yes incx_g > #eligible incx_g run return fail
execute if score #e10 incx_world matches 4..5 run return fail
execute unless score #phase incx_g matches 3 run return fail
execute store result score @s incx_tmp run clear @s minecraft:redstone_block 0
execute unless score @s incx_tmp matches 1.. run return fail
clear @s minecraft:redstone_block 1
scoreboard players add #e10 incx_hits 1
scoreboard players set #e10 incx_world 2
tellraw @a {"text":"Earth 10 scarred by a fictional meteor project.","color":"aqua"}
execute if score #e10 incx_hits matches 3.. run function incx:destroy/earth_10
scoreboard players set @s incx_vote 0
