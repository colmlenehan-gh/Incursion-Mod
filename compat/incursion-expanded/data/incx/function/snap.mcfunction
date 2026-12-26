execute unless entity @s[tag=incx_titan] run return fail
execute unless score #phase incx_g matches 3 run return fail
execute unless score #snap incx_g matches 0 run return fail
execute unless items entity @s weapon.mainhand minecraft:gold_ingot[minecraft:custom_data~{incx_relic:"balance_gauntlet_active"}] run return fail
execute unless score @s incx_target matches 1..15 run return fail
execute if score @s incx_target > #earths incx_g run return fail
execute if score @s incx_target matches 1 run function incx:snap/earth_1
execute if score @s incx_target matches 2 run function incx:snap/earth_2
execute if score @s incx_target matches 3 run function incx:snap/earth_3
execute if score @s incx_target matches 4 run function incx:snap/earth_4
execute if score @s incx_target matches 5 run function incx:snap/earth_5
execute if score @s incx_target matches 6 run function incx:snap/earth_6
execute if score @s incx_target matches 7 run function incx:snap/earth_7
execute if score @s incx_target matches 8 run function incx:snap/earth_8
execute if score @s incx_target matches 9 run function incx:snap/earth_9
execute if score @s incx_target matches 10 run function incx:snap/earth_10
execute if score @s incx_target matches 11 run function incx:snap/earth_11
execute if score @s incx_target matches 12 run function incx:snap/earth_12
execute if score @s incx_target matches 13 run function incx:snap/earth_13
execute if score @s incx_target matches 14 run function incx:snap/earth_14
execute if score @s incx_target matches 15 run function incx:snap/earth_15
