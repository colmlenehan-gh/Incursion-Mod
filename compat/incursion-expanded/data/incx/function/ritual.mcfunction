execute unless score @s incx_jailed matches 0 run return fail
execute unless entity @s[tag=incx_tyrant] run return fail
execute unless score #phase incx_g matches 3 run return fail
execute store result score @s incx_tmp run clear @s minecraft:nether_star 0
execute unless score @s incx_tmp matches 1.. run return fail
clear @s minecraft:nether_star 1
scoreboard players set #ritual incx_g 1
tellraw @a {"text":"The Tyrant performed the ritual.","color":"aqua"}
