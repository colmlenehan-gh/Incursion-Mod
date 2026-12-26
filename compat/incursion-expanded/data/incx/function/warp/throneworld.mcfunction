execute in incx:throneworld run tp @s 0 -57 0
execute in incx:throneworld positioned 0 -57 0 run fill -6 -58 -6 6 -58 6 minecraft:blackstone replace minecraft:air
execute in incx:throneworld run spawnpoint @s 0 -57 0
title @s title {"text":"THRONEWORLD","color":"gold"}
execute in incx:throneworld run fill -3 -57 4 3 -54 4 minecraft:polished_blackstone_bricks replace minecraft:air
execute in incx:throneworld run fill -1 -57 2 1 -57 3 minecraft:gold_block replace minecraft:air
tellraw @s {"text":"Throneworld has formed. Surviving citizens can rebuild here.","color":"aqua"}
