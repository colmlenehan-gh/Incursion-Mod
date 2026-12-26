scoreboard players set #e12 incx_world 4
scoreboard players set #e12 incx_core 0
scoreboard players set #e12 incx_ready 0
tellraw @a {"text":"Earth 12 logically destroyed. Survivors elsewhere are not lost.","color":"aqua"}
execute as @a[tag=incx_playing,tag=!incx_dead,scores={incx_loc=12}] run function incx:permanent_death
