execute unless score #match mh.state matches 0 run return run tellraw @a [{"text":"[Manhunt] ","color":"yellow"},{"text":"A match is already running or resetting.","color":"white"}]
execute unless score #match mh.setup matches 2 run return run tellraw @a [{"text":"[Manhunt] ","color":"red"},{"text":"Assign all Hunters and select a Runner before starting.","color":"white"}]
execute unless entity @a[tag=manhunt.active,scores={mh.role=1}] run return run tellraw @a [{"text":"[Manhunt] ","color":"red"},{"text":"A Runner is missing!","color":"white"}]
execute unless entity @a[tag=manhunt.active,scores={mh.role=2}] run return run tellraw @a [{"text":"[Manhunt] ","color":"red"},{"text":"A Hunter is missing!","color":"white"}]

scoreboard players set #match mh.state 2
scoreboard players set #travel mh.travel 0
scoreboard players set @a[tag=manhunt.active,scores={mh.role=1..2}] mh.dragon 0
execute store success score #teleport_success mh.travel run manhunt_start_teleport

execute if score #teleport_success mh.travel matches 1 run clear @a[tag=manhunt.active,scores={mh.role=1..2}] minecraft:compass
execute if score #teleport_success mh.travel matches 1 run effect clear @a[tag=manhunt.active,scores={mh.role=1..2}] minecraft:regeneration
execute if score #teleport_success mh.travel matches 1 run effect clear @a[tag=manhunt.active,scores={mh.role=1..2}] minecraft:resistance
execute if score #teleport_success mh.travel matches 1 run tag @a[tag=manhunt.active,scores={mh.role=1..2}] remove manhunt.lobby
execute if score #teleport_success mh.travel matches 1 run gamemode survival @a[tag=manhunt.active,scores={mh.role=1..2}]
execute if score #teleport_success mh.travel matches 1 run tellraw @a [{"text":"[Manhunt] ","color":"gold"},{"text":"The match is starting...","color":"white","bold":true}]
execute if score #teleport_success mh.travel matches 1 run schedule function manhunt_reborn:finish_travel 2t replace

execute unless score #teleport_success mh.travel matches 1 run scoreboard players set #match mh.state 0
