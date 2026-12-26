scoreboard players set #e9 incx_world 4
scoreboard players set #e9 incx_core 0
scoreboard players set #e9 incx_ready 0
tellraw @a {"text":"Earth 9 logically destroyed. Survivors elsewhere are not lost.","color":"aqua"}
execute as @a[tag=incx_playing,tag=!incx_dead,scores={incx_loc=9}] run function incx:permanent_death
