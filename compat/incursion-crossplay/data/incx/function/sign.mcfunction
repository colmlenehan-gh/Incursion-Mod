execute unless entity @s[tag=incx_tyrant] run return fail
execute unless score #phase incx_g matches 3 run return fail
execute if score @s incx_target matches 1 run scoreboard players set #e1 incx_signed 1
execute if score @s incx_target matches 2 run scoreboard players set #e2 incx_signed 1
execute if score @s incx_target matches 3 run scoreboard players set #e3 incx_signed 1
execute if score @s incx_target matches 4 run scoreboard players set #e4 incx_signed 1
execute if score @s incx_target matches 5 run scoreboard players set #e5 incx_signed 1
execute if score @s incx_target matches 6 run scoreboard players set #e6 incx_signed 1
execute if score @s incx_target matches 7 run scoreboard players set #e7 incx_signed 1
execute if score @s incx_target matches 8 run scoreboard players set #e8 incx_signed 1
execute if score @s incx_target matches 9 run scoreboard players set #e9 incx_signed 1
execute if score @s incx_target matches 10 run scoreboard players set #e10 incx_signed 1
execute if score @s incx_target matches 11 run scoreboard players set #e11 incx_signed 1
execute if score @s incx_target matches 12 run scoreboard players set #e12 incx_signed 1
execute if score @s incx_target matches 13 run scoreboard players set #e13 incx_signed 1
execute if score @s incx_target matches 14 run scoreboard players set #e14 incx_signed 1
execute if score @s incx_target matches 15 run scoreboard players set #e15 incx_signed 1
tellraw @s {"text":"Tyrant pact signed for selected Earth.","color":"aqua"}
