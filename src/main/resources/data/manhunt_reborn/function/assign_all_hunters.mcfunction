clear @a minecraft:compass
scoreboard players set @a mh.role 2
scoreboard players set @a mh.lastdeath 0
scoreboard players set #match mh.state 0
tellraw @a [{"text":"[Manhunt] ","color":"green"},{"text":"All players have been assigned as Hunters.","color":"white"}]
