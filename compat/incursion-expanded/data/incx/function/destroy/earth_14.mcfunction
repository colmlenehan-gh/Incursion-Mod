scoreboard players set #e14 incx_world 4
scoreboard players set #e14 incx_core 0
scoreboard players set #e14 incx_ready 0
tellraw @a {"text":"Earth 14 logically destroyed. Survivors elsewhere are not lost.","color":"aqua"}
execute as @a[tag=incx_playing,tag=!incx_dead,scores={incx_loc=14}] run function incx:permanent_death
