execute unless score @s incx_jailed matches 0 run return fail
execute unless score #phase incx_g matches 2..3 run return fail
execute if entity @s[tag=incx_space] run return fail
execute if score @s incx_loc matches 1 run function incx:escape/earth_1
execute if score @s incx_loc matches 2 run function incx:escape/earth_2
execute if score @s incx_loc matches 3 run function incx:escape/earth_3
execute if score @s incx_loc matches 4 run function incx:escape/earth_4
execute if score @s incx_loc matches 5 run function incx:escape/earth_5
execute if score @s incx_loc matches 6 run function incx:escape/earth_6
execute if score @s incx_loc matches 7 run function incx:escape/earth_7
execute if score @s incx_loc matches 8 run function incx:escape/earth_8
execute if score @s incx_loc matches 9 run function incx:escape/earth_9
execute if score @s incx_loc matches 10 run function incx:escape/earth_10
execute if score @s incx_loc matches 11 run function incx:escape/earth_11
execute if score @s incx_loc matches 12 run function incx:escape/earth_12
execute if score @s incx_loc matches 13 run function incx:escape/earth_13
execute if score @s incx_loc matches 14 run function incx:escape/earth_14
execute if score @s incx_loc matches 15 run function incx:escape/earth_15
