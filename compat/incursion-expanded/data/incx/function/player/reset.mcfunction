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
tellraw @s {"text":"Incursion Expanded Crossplay loaded. Wait for the host to start; /trigger incx_action set 1 opens help.","color":"aqua"}
scoreboard players set @s incx_honour 0
scoreboard players set @s incx_aid_cd 0
scoreboard players set @s incx_power_cd 0
scoreboard players set @s incx_prayed 0
scoreboard players set @s incx_force 0
scoreboard players set @s incx_jailed 0
scoreboard players set @s incx_tech 0
scoreboard players set @s incx_lead 0
scoreboard players set @s incx_recipe 0
scoreboard players set @s incx_hunger 0
scoreboard players set @s incx_penalty 0
scoreboard players set @s incx_pkill_prev 0
scoreboard players add @s incx_pkills 0
scoreboard players operation @s incx_pkill_prev = @s incx_pkills
tag @s remove incx_donor
