execute in incx:prison run tp @s 0 -57 0
execute in incx:prison positioned 0 -57 0 run fill -6 -58 -6 6 -58 6 minecraft:deepslate_bricks replace minecraft:air
execute in incx:prison run spawnpoint @s 0 -57 0
title @s title {"text":"PRISON","color":"gold"}
tellraw @s {"text":"Prison. Your role powers and travel are suppressed.","color":"aqua"}
