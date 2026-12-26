execute store result score #yes incx_g if entity @a[tag=incx_playing,tag=!incx_dead,scores={incx_earth=11,incx_vote=16,incx_vtarget=0}]
execute unless score #yes incx_g > #eligible incx_g run return fail
execute store result score @s incx_tmp run clear @s minecraft:ender_pearl 0
execute unless score @s incx_tmp matches 4.. run return fail
clear @s minecraft:ender_pearl 4
scoreboard players set #e11 incx_world 5
execute as @a[tag=incx_playing,tag=!incx_dead,scores={incx_loc=11}] run scoreboard players set @s incx_loc -4
execute as @a[tag=incx_playing,tag=!incx_dead,scores={incx_loc=-4}] run function incx:warp/exile
tellraw @a {"text":"Earth 11: banishment project completed.","color":"aqua"}
scoreboard players set @s incx_vote 0
