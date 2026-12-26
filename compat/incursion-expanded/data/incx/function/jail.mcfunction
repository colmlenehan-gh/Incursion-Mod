scoreboard players set @s incx_jailed 1
scoreboard players set @s incx_loc -2
function incx:warp/prison
tellraw @a {"text":"The Tyrant has been jailed.","color":"aqua"}
