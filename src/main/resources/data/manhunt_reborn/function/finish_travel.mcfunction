scoreboard players set #match mh.state 1
execute as @a[scores={mh.role=2}] run function manhunt_reborn:give_compass
tellraw @a [{"text":"[Manhunt] ","color":"gold"},{"text":"The hunt has started!","color":"white","bold":true}]
execute as @a[scores={mh.role=2}] at @s run spawnpoint @s
