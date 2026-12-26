scoreboard players remove #left incx_g 1
execute store result bossbar incx:clock value run scoreboard players get #left incx_g
execute if score #phase incx_g matches 2 if score #left incx_g <= #half incx_g run function incx:midpoint
execute if score #left incx_g matches ..0 run function incx:resolution
