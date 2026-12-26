execute unless items entity @s weapon.mainhand minecraft:compass[minecraft:custom_data~{incx_relic:"titan_scanner"}] run return fail
execute unless score @s incx_power_cd matches 0 run return fail
scoreboard players set @s incx_power_cd 1200
execute if entity @a[tag=incx_titan,tag=!incx_dead,distance=..8] run tellraw @s {"text":"Scanner detected a nearby anomalous signature; not definitive.","color":"aqua"}
execute unless entity @a[tag=incx_titan,tag=!incx_dead,distance=..8] run tellraw @s {"text":"Scanner found no unusual signature.","color":"aqua"}
