scoreboard players set @s incx_power_cd 200
execute if entity @s[tag=incx_thor] run effect give @s minecraft:levitation 3 1 true
effect give @s minecraft:slow_falling 12 0 true
effect give @s minecraft:strength 10 1 true
particle minecraft:electric_spark ~ ~1 ~ 1 1 1 0.1 20 normal @s
tellraw @s {"text":"Stormaxe surge.","color":"aqua"}
