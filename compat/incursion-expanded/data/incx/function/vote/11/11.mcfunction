execute store result score #yes incx_g if entity @a[tag=incx_playing,tag=!incx_dead,scores={incx_earth=11,incx_vote=11,incx_vtarget=0}]
execute unless score #yes incx_g > #eligible incx_g run return fail
execute store result score @s incx_tmp run clear @s minecraft:amethyst_shard 0
execute unless score @s incx_tmp matches 4.. run return fail
clear @s minecraft:amethyst_shard 4
scoreboard players set #e11 incx_plan 11
tellraw @a {"text":"Earth 11: concord project completed.","color":"aqua"}
scoreboard players set @s incx_vote 0
