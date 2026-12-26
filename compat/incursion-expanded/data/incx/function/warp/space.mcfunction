execute in incx:space run tp @s 0 -57 0
execute in incx:space positioned 0 -57 0 run fill -6 -58 -6 6 -58 6 minecraft:quartz_block replace minecraft:air
execute in incx:space run spawnpoint @s 0 -57 0
title @s title {"text":"SPACE","color":"gold"}
effect give @s minecraft:slow_falling 30 0 true
tellraw @s {"text":"Orbit station: oxygen 180 seconds; use action 2 to land.","color":"aqua"}
