execute unless score #match mh.state matches 1 run return 0
scoreboard players set #match mh.state 3
title @a times 10 100 30
title @a title {"text":"THE RUNNER WINS","color":"green","bold":true}
title @a subtitle {"text":"The Ender Dragon has been defeated.","color":"white"}
schedule function manhunt_reborn:full_reset 5s replace
