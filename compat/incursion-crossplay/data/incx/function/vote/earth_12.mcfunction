execute store result score #eligible incx_g if entity @a[tag=incx_playing,tag=!incx_dead,scores={incx_earth=12}]
scoreboard players operation #eligible incx_g /= #two incx_g
execute if score @s incx_vote matches 10 run function incx:vote/12/10
execute if score @s incx_vote matches 11 run function incx:vote/12/11
execute if score @s incx_vote matches 12 run function incx:vote/12/12
execute if score @s incx_vote matches 13 run function incx:vote/12/13
execute if score @s incx_vote matches 14 run function incx:vote/12/14
execute if score @s incx_vote matches 15 run function incx:vote/12/15
execute if score @s incx_vote matches 16 run function incx:vote/12/16
execute if score @s incx_vote matches 17 run function incx:vote/12/17
