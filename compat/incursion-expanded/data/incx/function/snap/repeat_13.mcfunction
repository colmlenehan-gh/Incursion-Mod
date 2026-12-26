execute if score #count incx_g matches 1.. as @a[tag=incx_playing,tag=!incx_dead,tag=!incx_titan,tag=!incx_thor,scores={incx_earth=13},sort=random,limit=1] run function incx:permanent_death
scoreboard players remove #count incx_g 1
execute if score #count incx_g matches 1.. run function incx:snap/repeat_13
