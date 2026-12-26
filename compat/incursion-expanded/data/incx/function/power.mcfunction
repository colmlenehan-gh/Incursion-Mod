execute unless score @s incx_jailed matches 0 run return fail
execute unless score @s incx_power_cd matches 0 run return fail
execute if items entity @s weapon.mainhand minecraft:mace[minecraft:custom_data~{incx_relic:"mjolnir"}] if score @s incx_honour matches 40.. run return run function incx:power/bolt
execute if items entity @s weapon.mainhand minecraft:netherite_axe[minecraft:custom_data~{incx_relic:"stormaxe"}] run return run function incx:power/axe
tellraw @s {"text":"Hold a relic; Mjolnir requires honour 40+.","color":"aqua"}
