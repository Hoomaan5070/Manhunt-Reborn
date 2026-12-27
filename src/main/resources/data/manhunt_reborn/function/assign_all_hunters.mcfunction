execute unless score #match mh.state matches 0 run return run tellraw @a {"text":"[Manhunt] Reset the match first.","color":"red"}
execute unless score #match mh.setup matches 0 run return run tellraw @a {"text":"[Manhunt] Roles have already been assigned. Use FULL RESET.","color":"red"}

# Count every online, living, non-spectator player. The Java tick maintains this tag.
scoreboard players set #player_count mh.travel 0
execute as @a[tag=manhunt.alive] run scoreboard players add #player_count mh.travel 1
execute unless score #player_count mh.travel matches 2.. run return run tellraw @a {"text":"[Manhunt] At least 2 living players are required!","color":"red"}

# No titles are shown for this step; only chat announces the assignment.
clear @a[tag=manhunt.alive] minecraft:compass
scoreboard players set @a[tag=manhunt.alive] mh.role 2
tag @a[tag=manhunt.alive] add manhunt.active
tag @a[tag=manhunt.alive] remove manhunt.lobby
scoreboard players set #match mh.setup 1

tellraw @a [{"text":"[Manhunt] ","color":"green"},{"text":"All living players have been assigned as Hunters.","color":"white"}]
