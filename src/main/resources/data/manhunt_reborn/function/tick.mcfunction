execute unless data storage manhunt_reborn:state {lobby_placed:1b} run function manhunt_reborn:place_once
execute as @a[tag=!manhunt.checked] run function manhunt_reborn:check_first_join
execute as @a[tag=manhunt.lobby] run gamemode adventure @s
execute as @a[tag=manhunt.lobby] run effect give @s minecraft:regeneration 5 255 true
execute as @a[tag=manhunt.lobby] run effect give @s minecraft:resistance 5 255 true
execute as @a[scores={mh.role=1..2}] run function manhunt_reborn:check_death
execute if score #match mh.state matches 1 if entity @a[scores={mh.dragon=1..}] run function manhunt_reborn:runner_wins
