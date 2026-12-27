execute unless data storage manhunt_reborn:state {lobby_placed:1b} run function manhunt_reborn:place_once
execute if score #match mh.state matches 1 if entity @a[tag=manhunt.active,scores={mh.role=1,mh.dragon=1..}] run function manhunt_reborn:runner_wins
