execute unless score #match mh.state matches 2 run return 0
scoreboard players set #match mh.state 1
execute as @a[tag=manhunt.active,scores={mh.role=2}] run function manhunt_reborn:give_compass
execute as @a[tag=manhunt.active,scores={mh.role=2}] at @s run spawnpoint @s
tellraw @a [{"text":"[Manhunt] ","color":"gold"},{"text":"The hunt has started!","color":"white","bold":true}]
