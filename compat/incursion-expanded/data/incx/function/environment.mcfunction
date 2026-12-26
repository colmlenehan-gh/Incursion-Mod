execute as @a[tag=incx_playing,tag=!incx_dead] at @s run particle minecraft:ash ~ ~2 ~ 0.8 0.8 0.8 0.01 3 normal @s
execute if score #phase incx_g matches 3 as @a[tag=incx_playing,tag=!incx_dead] at @s run function incx:sky/near
execute if score #phase incx_g matches 3 run effect give @a[tag=incx_thor,tag=!incx_dead] minecraft:slow_falling 3 0 true
