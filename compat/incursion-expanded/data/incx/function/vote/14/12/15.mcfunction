execute store result score #yes incx_g if entity @a[tag=incx_playing,tag=!incx_dead,scores={incx_earth=14,incx_vote=12,incx_vtarget=15}]
execute unless score #yes incx_g > #eligible incx_g run return fail
execute if score #e15 incx_world matches 4..5 run return fail
execute unless score #phase incx_g matches 3 run return fail
execute unless score @s incx_loc matches 15 run return fail
execute if score #e15 incx_core matches 1.. run return fail
execute store result score @s incx_tmp run clear @s minecraft:obsidian 0
execute unless score @s incx_tmp matches 8.. run return fail
clear @s minecraft:obsidian 8
scoreboard players set #e15 incx_core 30
scoreboard players set #e15 incx_ready 1
tellraw @a {"text":"Core plan armed on Earth 15. Defenders use action 21 within 30 seconds.","color":"aqua"}
scoreboard players set @s incx_vote 0
