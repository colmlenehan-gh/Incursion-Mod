execute unless score #phase incx_g matches 2..3 run return fail
execute if score #phase incx_g matches 2 run function incx:midpoint
function incx:resolution
