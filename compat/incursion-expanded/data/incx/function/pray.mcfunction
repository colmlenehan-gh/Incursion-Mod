execute unless entity @s[tag=incx_thor] run return fail
execute unless score #phase incx_g matches 3 run return fail
execute unless score @s incx_prayed matches 0 run return fail
scoreboard players set @s incx_prayed 1
execute if score @s incx_honour matches 70.. run scoreboard players set @s incx_force 1
execute if score @s incx_honour matches 70.. run title @s title {"text":"ALLFATHER FORCE GRANTED","color":"gold"}
execute if score @s incx_honour matches 0..69 run tellraw @s {"text":"Judgement denied: protect others to earn honour.","color":"aqua"}
execute if score @s incx_honour matches ..-1 run title @s title {"text":"UNWORTHY","color":"gold"}
