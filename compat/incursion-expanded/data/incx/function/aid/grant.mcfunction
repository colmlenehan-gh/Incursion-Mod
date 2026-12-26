clear @s minecraft:bread 1
give @a[tag=incx_playing,tag=!incx_dead,tag=!incx_donor,distance=..8,nbt={foodLevel:10},limit=1,sort=nearest] minecraft:bread 1
scoreboard players add @s incx_honour 5
scoreboard players set @s incx_aid_cd 6000
tellraw @s {"text":"Aid delivered to a hungry citizen; honour increased.","color":"aqua"}
