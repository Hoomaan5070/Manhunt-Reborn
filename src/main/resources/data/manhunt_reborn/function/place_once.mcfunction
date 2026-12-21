execute store success storage manhunt_reborn:state placement_success byte 1 run place template manhunt_reborn:lobby 0 245 0
execute if data storage manhunt_reborn:state {placement_success:1b} run data modify storage manhunt_reborn:state lobby_placed set value 1b
