schedule clear manhunt_reborn:full_reset
scoreboard players set #match mh.state 0
scoreboard players set #match mh.setup 0
scoreboard players set #travel mh.travel 0
scoreboard players set #teleport_success mh.travel 0

title @a clear
execute as @a[tag=manhunt.active] run function manhunt_reborn:spawn_lobby

tellraw @a [{"text":"[Manhunt] ","color":"yellow"},{"text":"The match has been reset. Everyone has returned to the lobby.","color":"white"}]
