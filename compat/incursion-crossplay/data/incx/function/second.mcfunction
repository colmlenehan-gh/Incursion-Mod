scoreboard players set #ticks incx_g 0
execute if score #phase incx_g matches 2..3 if score #paused incx_g matches 0 run function incx:countdown
execute if score #phase incx_g matches 2..3 if score #paused incx_g matches 0 run function incx:environment
execute if score #phase incx_g matches 2..3 as @a[tag=incx_playing,tag=!incx_dead,tag=incx_space] run function incx:space_tick
execute if score #phase incx_g matches 2..3 if score #paused incx_g matches 0 run function incx:core_tick
execute if score #phase incx_g matches 2..3 run bossbar set incx:clock players @a[tag=incx_playing]
execute if score #phase incx_g matches 1..3 run effect give @a[tag=incx_thor,tag=incx_playing,tag=!incx_dead] minecraft:strength 3 3 true
execute if score #phase incx_g matches 1..3 run effect give @a[tag=incx_thor,tag=incx_playing,tag=!incx_dead] minecraft:health_boost 3 9 true
execute if score #phase incx_g matches 1..3 run effect give @a[tag=incx_titan,tag=incx_playing,tag=!incx_dead] minecraft:resistance 3 1 true
execute if score #phase incx_g matches 1..3 if score #snap incx_g matches 0 run effect give @a[tag=incx_titan,tag=incx_playing,tag=!incx_dead] minecraft:strength 3 1 true
