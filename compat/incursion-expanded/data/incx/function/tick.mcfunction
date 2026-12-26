execute as @a unless score @s incx_epoch = #epoch incx_g run function incx:player/reset
scoreboard players remove @a[scores={incx_cd=1..}] incx_cd 1
scoreboard players remove @a[scores={incx_power_cd=1..}] incx_power_cd 1
scoreboard players remove @a[scores={incx_aid_cd=1..}] incx_aid_cd 1
scoreboard players enable @a[scores={incx_cd=0}] incx_action
scoreboard players enable @a incx_target
execute as @a[scores={incx_action=1..,incx_cd=0}] at @s run function incx:action
execute if score #phase incx_g matches -1 as @a[tag=incx_pending,sort=random,limit=1] run function incx:assign
execute if score #phase incx_g matches -1 unless entity @a[tag=incx_pending] run function incx:host/assign_roles
execute as @a[tag=incx_playing,tag=!incx_dead] if score @s incx_deaths > @s incx_prev run function incx:death
execute as @a[tag=incx_dead,gamemode=!spectator] run gamemode spectator @s
execute as @a[tag=incx_playing,tag=!incx_dead] at @s run function incx:boundary
scoreboard players add #ticks incx_g 1
execute if score #ticks incx_g matches 20.. run function incx:second
