scoreboard players set @s incx_power_cd 200
effect give @s minecraft:levitation 2 0 true
effect give @s minecraft:slow_falling 12 0 true
particle minecraft:electric_spark ~ ~1 ~ 1 1 1 0.1 16 normal @s
playsound minecraft:entity.lightning_bolt.thunder master @s ~ ~ ~ 0.4 1
tellraw @s {"text":"Mjolnir thunder leap.","color":"aqua"}
