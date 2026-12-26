scoreboard players set @s incx_cd 10
execute if score @s incx_action matches 1 run function incx:help
execute unless entity @s[tag=incx_playing,tag=!incx_dead,tag=!incx_pending] run scoreboard players set @s incx_action 0
execute if score @s incx_action matches 2 run function incx:travel
execute if score @s incx_action matches 3 run function incx:escape
execute if score @s incx_action matches 4 run function incx:thor
execute if score @s incx_action matches 5 run function incx:snap
execute if score @s incx_action matches 6 run function incx:status
execute if score @s incx_action matches 7 run function incx:ritual
execute if score @s incx_action matches 10..17 run function incx:vote
execute if score @s incx_action matches 20 run function incx:activate
execute if score @s incx_action matches 21 run function incx:disarm
execute if score @s incx_action matches 22 run function incx:sign
execute if score @s incx_action matches 23 run function incx:oxygen
execute if score @s incx_action matches 24 run function incx:summit
execute if score @s incx_action matches 25 run function incx:return_home
execute if score @s incx_action matches 26 run function incx:aid
execute if score @s incx_action matches 27 run function incx:power
execute if score @s incx_action matches 28 run function incx:pray
execute if score @s incx_action matches 29 run function incx:forge
execute if score @s incx_action matches 30 run function incx:scan
scoreboard players set @s incx_action 0
