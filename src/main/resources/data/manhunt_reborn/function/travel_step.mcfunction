scoreboard players add #travel mh.travel 1
tellraw @a [{"text":"[Manhunt] > spreadplayers 0 0 50 100 false @a","color":"gray"}]
spreadplayers 0 0 50 100 false @a
execute if score #travel mh.travel matches ..6 run schedule function manhunt_reborn:travel_step 2t replace
execute if score #travel mh.travel matches 7.. run schedule function manhunt_reborn:finish_travel 2t replace