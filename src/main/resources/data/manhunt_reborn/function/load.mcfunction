execute unless data storage manhunt_reborn:state {objectives_initialized:1b} run function manhunt_reborn:setup_objectives
function manhunt_reborn:place_once

execute unless score #match mh.state matches 0.. run scoreboard players set #match mh.state 0
execute unless score #travel mh.travel matches 0.. run scoreboard players set #travel mh.travel 0
execute unless score #teleport_success mh.travel matches 0.. run scoreboard players set #teleport_success mh.travel 0
execute if score #match mh.state matches 1..3 run function manhunt_reborn:full_reset
