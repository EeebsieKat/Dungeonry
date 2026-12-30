# Entrance (9x6x9)
fill 55 101 5 63 106 13 cobblestone hollow
fill 55 101 5 63 101 13 spruce_planks
fill 55 106 5 63 106 13 spruce_planks
fill 55 102 5 55 105 5 stripped_spruce_log
fill 55 102 13 55 105 13 stripped_spruce_log
fill 63 102 5 63 105 5 stripped_spruce_log
fill 63 102 13 63 105 13 stripped_spruce_log
fill 57 102 13 61 105 13 air
setblock 59 101 13 jigsaw[orientation=south_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
setblock 59 101 9 jigsaw[orientation=up_north]{name:"dungeonry:start",target:"minecraft:empty",pool:"minecraft:empty",final_state:"minecraft:spruce_planks",joint:"rollable"}
setblock 57 105 7 lantern[hanging=true]
setblock 61 105 7 lantern[hanging=true]
setblock 57 105 11 lantern[hanging=true]
setblock 61 105 11 lantern[hanging=true]
setblock 56 102 6 crafting_table
setblock 62 102 6 cauldron
setblock 54 101 5 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:tavern/entrance",posX:1,posY:0,posZ:0,sizeX:9,sizeY:6,sizeZ:9,ignoreEntities:1b}
setblock 54 102 5 redstone_block

# Hall (7x6x9) - layer 1 stays plain for tunnels
fill 55 101 19 61 106 27 cobblestone hollow
fill 55 101 19 61 101 27 spruce_planks
fill 55 106 19 61 106 27 spruce_planks
fill 55 102 19 55 105 19 stripped_spruce_log
fill 55 102 27 55 105 27 stripped_spruce_log
fill 61 102 19 61 105 19 stripped_spruce_log
fill 61 102 27 61 105 27 stripped_spruce_log
fill 56 102 19 60 105 19 air
setblock 58 101 19 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 56 102 27 60 105 27 air
setblock 58 101 27 jigsaw[orientation=south_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 55 102 23 55 105 23 stripped_spruce_log
fill 61 102 23 61 105 23 stripped_spruce_log
setblock 58 105 23 lantern[hanging=true]
setblock 54 101 19 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:tavern/hall",posX:1,posY:0,posZ:0,sizeX:7,sizeY:6,sizeZ:9,ignoreEntities:1b}
setblock 54 102 19 redstone_block

# Corner (7x6x7)
fill 55 101 33 61 106 39 cobblestone hollow
fill 55 101 33 61 101 39 spruce_planks
fill 55 106 33 61 106 39 spruce_planks
fill 55 102 33 55 105 33 stripped_spruce_log
fill 55 102 39 55 105 39 stripped_spruce_log
fill 61 102 33 61 105 33 stripped_spruce_log
fill 61 102 39 61 105 39 stripped_spruce_log
fill 56 102 33 60 105 33 air
setblock 58 101 33 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 61 102 34 61 105 38 air
setblock 61 101 36 jigsaw[orientation=east_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
setblock 58 105 36 lantern[hanging=true]
setblock 54 101 33 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:tavern/corner",posX:1,posY:0,posZ:0,sizeX:7,sizeY:6,sizeZ:7,ignoreEntities:1b}
setblock 54 102 33 redstone_block

# Cap (7x6x2) - old kegs and cobwebs
fill 55 101 45 61 106 46 cobblestone
fill 55 101 45 61 101 45 spruce_planks
fill 55 106 45 61 106 45 spruce_planks
fill 56 102 45 60 103 45 stripped_spruce_log[axis=z]
fill 56 104 45 60 105 45 cobweb
setblock 58 101 45 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
setblock 54 101 45 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:tavern/cap",posX:1,posY:0,posZ:0,sizeX:7,sizeY:6,sizeZ:2,ignoreEntities:1b}
setblock 54 102 45 redstone_block

# Keg store (11x6x11)
fill 55 101 52 65 106 62 cobblestone hollow
fill 55 101 52 65 101 62 spruce_planks
fill 55 106 52 65 106 62 spruce_planks
fill 55 102 52 55 105 52 stripped_spruce_log
fill 55 102 62 55 105 62 stripped_spruce_log
fill 65 102 52 65 105 52 stripped_spruce_log
fill 65 102 62 65 105 62 stripped_spruce_log
fill 58 102 52 62 105 52 air
setblock 60 101 52 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 58 102 62 62 105 62 air
setblock 60 101 62 jigsaw[orientation=south_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 56 102 54 56 103 60 stripped_spruce_log[axis=x]
setblock 56 104 55 stripped_spruce_log[axis=x]
setblock 56 104 59 stripped_spruce_log[axis=x]
fill 64 102 54 64 103 60 stripped_spruce_log[axis=x]
setblock 64 104 55 stripped_spruce_log[axis=x]
setblock 64 104 59 stripped_spruce_log[axis=x]
setblock 60 105 55 lantern[hanging=true]
setblock 60 105 59 lantern[hanging=true]
setblock 58 102 57 trial_spawner
setblock 57 102 53 barrel[facing=up]
setblock 63 102 61 barrel[facing=up]
setblock 54 101 52 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:tavern/keg_store",posX:1,posY:0,posZ:0,sizeX:11,sizeY:6,sizeZ:11,ignoreEntities:1b}
setblock 54 102 52 redstone_block

# Wine cellar (13x6x11)
fill 55 101 68 67 106 78 cobblestone hollow
fill 55 101 68 67 101 78 spruce_planks
fill 55 106 68 67 106 78 spruce_planks
fill 55 102 68 55 105 68 stripped_spruce_log
fill 55 102 78 55 105 78 stripped_spruce_log
fill 67 102 68 67 105 68 stripped_spruce_log
fill 67 102 78 67 105 78 stripped_spruce_log
fill 59 102 68 63 105 68 air
setblock 61 101 68 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 59 102 78 63 105 78 air
setblock 61 101 78 jigsaw[orientation=south_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 67 102 71 67 105 75 air
setblock 67 101 73 jigsaw[orientation=east_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 57 102 70 57 102 76 spruce_planks
fill 57 103 70 57 103 76 decorated_pot
fill 59 102 70 59 102 76 spruce_planks
fill 59 103 70 59 103 76 decorated_pot
fill 64 102 70 64 102 71 spruce_planks
fill 64 103 70 64 103 71 decorated_pot
fill 64 102 75 64 102 76 spruce_planks
fill 64 103 75 64 103 76 decorated_pot
setblock 58 105 73 lantern[hanging=true]
setblock 61 105 71 lantern[hanging=true]
setblock 61 105 75 lantern[hanging=true]
setblock 65 105 73 lantern[hanging=true]
setblock 63 102 73 trial_spawner
setblock 56 102 77 chest[facing=east]
setblock 54 101 68 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:tavern/wine_cellar",posX:1,posY:0,posZ:0,sizeX:13,sizeY:6,sizeZ:11,ignoreEntities:1b}
setblock 54 102 68 redstone_block

# Taproom (13x6x13)
fill 55 101 84 67 106 96 cobblestone hollow
fill 55 101 84 67 101 96 spruce_planks
fill 55 106 84 67 106 96 spruce_planks
fill 55 102 84 55 105 84 stripped_spruce_log
fill 55 102 96 55 105 96 stripped_spruce_log
fill 67 102 84 67 105 84 stripped_spruce_log
fill 67 102 96 67 105 96 stripped_spruce_log
fill 59 102 84 63 105 84 air
setblock 61 101 84 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 59 102 96 63 105 96 air
setblock 61 101 96 jigsaw[orientation=south_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 55 102 88 55 105 92 air
setblock 55 101 90 jigsaw[orientation=west_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 67 102 88 67 105 92 air
setblock 67 101 90 jigsaw[orientation=east_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:tavern/rooms",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 56 102 87 58 102 87 stripped_spruce_log[axis=x]
setblock 57 103 87 brewing_stand
setblock 58 103 87 candle[candles=3,lit=true]
setblock 56 102 85 barrel[facing=up]
setblock 58 102 85 cauldron
setblock 58 102 93 spruce_fence
setblock 58 103 93 spruce_pressure_plate
setblock 57 102 93 spruce_stairs[facing=west]
setblock 59 102 93 spruce_stairs[facing=east]
setblock 64 102 93 spruce_fence
setblock 64 103 93 spruce_pressure_plate
setblock 63 102 93 spruce_stairs[facing=west]
setblock 65 102 93 spruce_stairs[facing=east]
setblock 64 102 87 spruce_fence
setblock 64 103 87 spruce_pressure_plate
setblock 63 102 87 spruce_stairs[facing=west]
setblock 65 102 87 spruce_stairs[facing=east]
setblock 58 105 87 lantern[hanging=true]
setblock 64 105 87 lantern[hanging=true]
setblock 58 105 93 lantern[hanging=true]
setblock 64 105 93 lantern[hanging=true]
setblock 61 102 90 trial_spawner
setblock 66 102 95 chest[facing=west]
setblock 54 101 84 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:tavern/taproom",posX:1,posY:0,posZ:0,sizeX:13,sizeY:6,sizeZ:13,ignoreEntities:1b}
setblock 54 102 84 redstone_block