clear @s minecraft:compass
scoreboard players set @s mh.role 1
title @s times 10 60 20
title @s title {"text":"RUNNER","color":"green","bold":true}
title @s subtitle {"text":"KILL THE ENDER DRAGON","color":"white"}
execute as @a[scores={mh.role=2}] run title @s times 10 60 20
execute as @a[scores={mh.role=2}] run title @s title {"text":"HUNTER","color":"red","bold":true}
execute as @a[scores={mh.role=2}] run title @s subtitle {"text":"KILL THE RUNNER","color":"white"}
tellraw @a [{"text":"[Manhunt] ","color":"green"},{"selector":"@s","color":"yellow"},{"text":" has been selected as the Runner.","color":"white"}]
