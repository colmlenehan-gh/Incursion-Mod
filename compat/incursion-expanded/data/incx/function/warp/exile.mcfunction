execute in incx:exile run tp @s 0 295 0
execute in incx:exile positioned 0 295 0 run fill -6 294 -6 6 294 6 minecraft:sandstone replace minecraft:air
execute in incx:exile run spawnpoint @s 0 295 0
title @s title {"text":"EXILE","color":"gold"}
effect give @s minecraft:slow_falling 120 0 true
tellraw @s {"text":"Your Earth has been exiled to a distant universe.","color":"aqua"}
