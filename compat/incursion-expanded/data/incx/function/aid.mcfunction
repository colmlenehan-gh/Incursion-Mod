execute unless score @s incx_aid_cd matches 0 run return fail
execute unless items entity @s weapon.mainhand minecraft:bread run return fail
tag @s add incx_donor
execute store result score #tmp incx_g if entity @a[tag=incx_playing,tag=!incx_dead,tag=!incx_donor,distance=..8,nbt={foodLevel:10},limit=1]
execute if score #tmp incx_g matches 1.. run function incx:aid/grant
tag @s remove incx_donor
