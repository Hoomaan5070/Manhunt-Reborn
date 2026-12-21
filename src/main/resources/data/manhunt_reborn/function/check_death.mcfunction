execute unless score @s mh.lastdeath matches 0.. run scoreboard players operation @s mh.lastdeath = @s mh.deaths
execute if score @s mh.deaths > @s mh.lastdeath run function manhunt_reborn:on_death
