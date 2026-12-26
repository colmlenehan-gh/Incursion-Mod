scoreboard players set #e15 incx_world 4
scoreboard players set #e15 incx_core 0
scoreboard players set #e15 incx_ready 0
tellraw @a {"text":"Earth 15 logically destroyed. Survivors elsewhere are not lost.","color":"aqua"}
execute as @a[tag=incx_playing,tag=!incx_dead,scores={incx_loc=15}] run function incx:permanent_death
