execute unless score #phase incx_g matches 0 run return fail
execute store result score #count incx_g if entity @a
execute unless score #earths incx_g matches 3..15 run return fail
execute unless score #per incx_g matches 1..100 run return fail
execute unless score #total incx_g matches 3..300 run return fail
scoreboard players operation #max incx_g = #earths incx_g
scoreboard players operation #max incx_g *= #per incx_g
execute unless score #count incx_g matches 3.. run tellraw @a {"text":"Incursion needs at least 3 players online.","color":"red"}
execute unless score #count incx_g matches 3.. run return fail
execute if score #count incx_g > #total incx_g run return fail
execute if score #count incx_g > #max incx_g run return fail
scoreboard players set #phase incx_g -1
scoreboard players set #next incx_g 1
tag @a add incx_pending
tag @a add incx_playing
execute if score #earths incx_g matches 1.. run scoreboard players set #e1 incx_world 1
execute if score #earths incx_g matches 2.. run scoreboard players set #e2 incx_world 1
execute if score #earths incx_g matches 3.. run scoreboard players set #e3 incx_world 1
execute if score #earths incx_g matches 4.. run scoreboard players set #e4 incx_world 1
execute if score #earths incx_g matches 5.. run scoreboard players set #e5 incx_world 1
execute if score #earths incx_g matches 6.. run scoreboard players set #e6 incx_world 1
execute if score #earths incx_g matches 7.. run scoreboard players set #e7 incx_world 1
execute if score #earths incx_g matches 8.. run scoreboard players set #e8 incx_world 1
execute if score #earths incx_g matches 9.. run scoreboard players set #e9 incx_world 1
execute if score #earths incx_g matches 10.. run scoreboard players set #e10 incx_world 1
execute if score #earths incx_g matches 11.. run scoreboard players set #e11 incx_world 1
execute if score #earths incx_g matches 12.. run scoreboard players set #e12 incx_world 1
execute if score #earths incx_g matches 13.. run scoreboard players set #e13 incx_world 1
execute if score #earths incx_g matches 14.. run scoreboard players set #e14 incx_world 1
execute if score #earths incx_g matches 15.. run scoreboard players set #e15 incx_world 1
tellraw @a {"text":"Assigning independent Earth dimensions one player at a time. Terrain is generated at each destination.","color":"aqua"}
