scoreboard players set #match mh.state 0
gamemode adventure @a
scoreboard players set #travel mh.travel 0
scoreboard players reset @a mh.role
scoreboard players reset @a mh.lastdeath
scoreboard players reset @a mh.dragon
clear @a minecraft:compass
tag @a add manhunt.lobby
effect give @a[tag=manhunt.lobby] minecraft:regeneration 5 255 true
effect give @a[tag=manhunt.lobby] minecraft:resistance 5 255 true
item replace entity @a weapon.mainhand with air
item replace entity @a weapon.offhand with air
spawnpoint @a 8 248 9
tp @a 8.5 248 9.5
tellraw @a [{"text":"[Manhunt] The match has been reset. Everyone has returned to the lobby.","color":"yellow"}]
