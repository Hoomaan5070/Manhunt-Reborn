tag @s add manhunt.checked
execute unless data entity @s SpawnX run function manhunt_reborn:spawn_lobby
execute if data entity @s SpawnX if score @s mh.role matches ..0 run tag @s add manhunt.lobby
execute if entity @s[tag=manhunt.lobby] run gamemode adventure @s
