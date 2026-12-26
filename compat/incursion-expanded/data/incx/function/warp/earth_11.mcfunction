execute in incx:earth_11 run tp @s 0 295 0
execute in incx:earth_11 positioned 0 295 0 run fill -4 294 -4 4 294 4 minecraft:glass replace minecraft:air
execute in incx:earth_11 run spawnpoint @s 0 295 0
effect give @s minecraft:slow_falling 120 0 true
title @s title {"text":"EARTH 11 \u00b7 SNOWY PLAINS","color":"gold"}
tellraw @s {"text":"This is a separate world. Step off the arrival platform and descend safely; set your own bed spawn after arriving.","color":"aqua"}
