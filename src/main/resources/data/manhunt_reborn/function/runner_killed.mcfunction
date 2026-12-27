execute unless score #match mh.state matches 1..2 run return 0
scoreboard players set #match mh.state 3
title @a times 10 70 20
title @a title {"text":"RUNNER ELIMINATED","color":"red","bold":true}
title @a subtitle {"text":"The Hunters win!","color":"white"}
schedule function manhunt_reborn:full_reset 4s replace
