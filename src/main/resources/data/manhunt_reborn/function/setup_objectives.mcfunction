scoreboard objectives add mh.role dummy
scoreboard objectives add mh.dragon minecraft.killed:minecraft.ender_dragon
scoreboard objectives add mh.state dummy
scoreboard objectives add mh.setup dummy
scoreboard objectives add mh.travel dummy

scoreboard players set #match mh.state 0
scoreboard players set #match mh.setup 0
scoreboard players set #travel mh.travel 0
scoreboard players set #teleport_success mh.travel 0

data modify storage manhunt_reborn:state objectives_initialized set value 1b
