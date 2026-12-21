execute unless entity @a[scores={mh.role=1}] run return run tellraw @a [{"text":"[Manhunt] A Runner must be selected first.","color":"red"}]
execute unless entity @a[scores={mh.role=2}] run return run tellraw @a [{"text":"[Manhunt] At least one Hunter is required.","color":"red"}]
execute if score #match mh.state matches 2 run return run tellraw @a [{"text":"[Manhunt] The travel sequence is already running.","color":"yellow"}]
clear @a minecraft:compass
tag @a[scores={mh.role=1..2}] remove manhunt.lobby
effect clear @a[scores={mh.role=1..2}] minecraft:regeneration
scoreboard players set #match mh.state 2
scoreboard players set #travel mh.travel 0
scoreboard players set @a mh.dragon 0
tellraw @a [{"text":"[Manhunt] Travel sequence starting...","color":"gold","bold":true}]
schedule function manhunt_reborn:travel_step 1t replace
