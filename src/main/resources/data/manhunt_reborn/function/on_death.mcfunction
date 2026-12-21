scoreboard players operation @s mh.lastdeath = @s mh.deaths
execute if score @s mh.role matches 1 run function manhunt_reborn:runner_killed
execute if score @s mh.role matches 2 run function manhunt_reborn:restore_hunter_compass
