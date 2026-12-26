execute store result score #eligible incx_g if entity @a[tag=incx_playing,tag=!incx_dead,scores={incx_earth=8}]
scoreboard players operation #eligible incx_g /= #two incx_g
execute if score @s incx_vote matches 10 run function incx:vote/8/10
execute if score @s incx_vote matches 11 run function incx:vote/8/11
execute if score @s incx_vote matches 12 run function incx:vote/8/12
execute if score @s incx_vote matches 13 run function incx:vote/8/13
execute if score @s incx_vote matches 14 run function incx:vote/8/14
execute if score @s incx_vote matches 15 run function incx:vote/8/15
execute if score @s incx_vote matches 16 run function incx:vote/8/16
execute if score @s incx_vote matches 17 run function incx:vote/8/17
