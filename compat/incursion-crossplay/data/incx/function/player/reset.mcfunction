tag @s remove incx_playing
tag @s remove incx_pending
tag @s remove incx_dead
tag @s remove incx_tyrant
tag @s remove incx_titan
tag @s remove incx_thor
tag @s remove incx_space
scoreboard players operation @s incx_epoch = #epoch incx_g
scoreboard players set @s incx_earth 0
scoreboard players set @s incx_loc 0
scoreboard players set @s incx_vote 0
scoreboard players set @s incx_vtarget 0
scoreboard players set @s incx_cd 0
scoreboard players set @s incx_tmp 0
scoreboard players set @s incx_o2 0
scoreboard players set @s incx_action 0
scoreboard players set @s incx_target 0
scoreboard players add @s incx_deaths 0
scoreboard players operation @s incx_prev = @s incx_deaths
tellraw @s {"text":"Incursion Crossplay loaded. Wait for the host to start; /trigger incx_action set 1 opens help.","color":"aqua"}
