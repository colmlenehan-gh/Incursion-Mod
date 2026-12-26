execute if score #paused incx_g matches 1 run return fail
scoreboard players remove @s incx_o2 1
effect give @s minecraft:slow_falling 3 0 true
title @s actionbar [{"text":"Oxygen: ","color":"aqua"},{"score":{"name":"@s","objective":"incx_o2"}}]
execute if score @s incx_o2 matches ..0 if score #phase incx_g matches 3.. run function incx:permanent_death
execute if score @s incx_o2 matches ..0 if score #phase incx_g matches 2 run function incx:emergency_return
