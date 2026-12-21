clear @a minecraft:compass
execute unless entity @a[scores={mh.role=2}] run return run tellraw @a [{"text":"[Manhunt] ","color":"red"},{"text":"No Hunters are available. Run assign_all_hunters first.","color":"white"}]
execute as @r[scores={mh.role=2}] run function manhunt_reborn:set_runner
