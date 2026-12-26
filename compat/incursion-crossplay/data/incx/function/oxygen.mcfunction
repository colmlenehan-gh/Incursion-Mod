execute unless entity @s[tag=incx_space] run return fail
execute store result score @s incx_tmp run clear @s minecraft:glass_bottle 0
execute unless score @s incx_tmp matches 1.. run return fail
clear @s minecraft:glass_bottle 1
scoreboard players add @s incx_o2 60
execute if score @s incx_o2 matches 181.. run scoreboard players set @s incx_o2 180
tellraw @s {"text":"Oxygen restored.","color":"aqua"}
