scoreboard players operation @s incx_vote = @s incx_action
scoreboard players operation @s incx_vtarget = @s incx_target
execute if score @s incx_vote matches 11 run scoreboard players set @s incx_vtarget 0
execute if score @s incx_vote matches 13..14 run scoreboard players set @s incx_vtarget 0
execute if score @s incx_vote matches 16..17 run scoreboard players set @s incx_vtarget 0
tellraw @s {"text":"Vote registered. /trigger incx_action set 20 activates a majority-approved plan.","color":"aqua"}
