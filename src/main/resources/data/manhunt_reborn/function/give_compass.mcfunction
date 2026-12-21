execute unless score @s mh.role matches 2 run return 0
execute unless score #match mh.state matches 1 run return 0
clear @s minecraft:compass
give @s minecraft:compass[minecraft:custom_data={manhunt_tracker:1b},minecraft:custom_name='{"text":"Manhunt Tracker","color":"gold","italic":false}']
