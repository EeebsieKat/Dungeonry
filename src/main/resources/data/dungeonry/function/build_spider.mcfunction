# Entrance (9x6x9)
fill 75 101 5 83 106 13 cobblestone hollow
fill 75 101 5 83 101 13 mossy_cobblestone
fill 75 106 5 83 106 13 cobblestone
fill 75 102 5 75 105 5 stripped_dark_oak_log
fill 75 102 13 75 105 13 stripped_dark_oak_log
fill 83 102 5 83 105 5 stripped_dark_oak_log
fill 83 102 13 83 105 13 stripped_dark_oak_log
fill 77 102 13 81 105 13 air
setblock 79 101 13 jigsaw[orientation=south_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:spider/rooms",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
setblock 79 101 9 jigsaw[orientation=up_north]{name:"dungeonry:start",target:"minecraft:empty",pool:"minecraft:empty",final_state:"minecraft:mossy_cobblestone",joint:"rollable"}
setblock 76 105 6 cobweb
setblock 82 105 6 cobweb
setblock 76 105 12 cobweb
setblock 82 105 12 cobweb
setblock 76 104 6 cobweb
setblock 82 105 11 cobweb
setblock 76 102 6 bone_block
setblock 82 102 12 soul_lantern
setblock 76 102 12 soul_lantern
setblock 74 101 5 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:spider/entrance",posX:1,posY:0,posZ:0,sizeX:9,sizeY:6,sizeZ:9,ignoreEntities:1b}
setblock 74 102 5 redstone_block

# Hall (7x6x9)
fill 75 101 19 81 106 27 cobblestone hollow
fill 75 101 19 81 101 27 mossy_cobblestone
fill 75 106 19 81 106 27 cobblestone
fill 75 102 19 75 105 19 stripped_dark_oak_log
fill 75 102 27 75 105 27 stripped_dark_oak_log
fill 81 102 19 81 105 19 stripped_dark_oak_log
fill 81 102 27 81 105 27 stripped_dark_oak_log
fill 76 102 19 80 105 19 air
setblock 78 101 19 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:spider/rooms",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
fill 76 102 27 80 105 27 air
setblock 78 101 27 jigsaw[orientation=south_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:spider/rooms",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
setblock 76 105 23 cobweb
setblock 80 105 23 cobweb
setblock 76 104 23 cobweb
setblock 78 105 23 soul_lantern[hanging=true]
setblock 74 101 19 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:spider/hall",posX:1,posY:0,posZ:0,sizeX:7,sizeY:6,sizeZ:9,ignoreEntities:1b}
setblock 74 102 19 redstone_block

# Corner (7x6x7)
fill 75 101 33 81 106 39 cobblestone hollow
fill 75 101 33 81 101 39 mossy_cobblestone
fill 75 106 33 81 106 39 cobblestone
fill 75 102 33 75 105 33 stripped_dark_oak_log
fill 75 102 39 75 105 39 stripped_dark_oak_log
fill 81 102 33 81 105 33 stripped_dark_oak_log
fill 81 102 39 81 105 39 stripped_dark_oak_log
fill 76 102 33 80 105 33 air
setblock 78 101 33 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:spider/rooms",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
fill 81 102 34 81 105 38 air
setblock 81 101 36 jigsaw[orientation=east_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:spider/rooms",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
setblock 76 105 38 cobweb
setblock 76 104 38 cobweb
setblock 76 105 37 cobweb
setblock 78 105 36 soul_lantern[hanging=true]
setblock 74 101 33 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:spider/corner",posX:1,posY:0,posZ:0,sizeX:7,sizeY:6,sizeZ:7,ignoreEntities:1b}
setblock 74 102 33 redstone_block

# Cap (7x6x2)
fill 75 101 45 81 106 46 cobblestone
fill 75 101 45 81 101 45 mossy_cobblestone
fill 76 102 45 80 105 45 cobweb
fill 77 102 45 79 103 45 bone_block
setblock 78 101 45 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:spider/rooms",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
setblock 74 101 45 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:spider/cap",posX:1,posY:0,posZ:0,sizeX:7,sizeY:6,sizeZ:2,ignoreEntities:1b}
setblock 74 102 45 redstone_block

# Web nest (11x6x11)
fill 75 101 52 85 106 62 cobblestone hollow
fill 75 101 52 85 101 62 mossy_cobblestone
fill 75 106 52 85 106 62 cobblestone
fill 75 102 52 75 105 52 stripped_dark_oak_log
fill 75 102 62 75 105 62 stripped_dark_oak_log
fill 85 102 52 85 105 52 stripped_dark_oak_log
fill 85 102 62 85 105 62 stripped_dark_oak_log
fill 78 102 52 82 105 52 air
setblock 80 101 52 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:spider/rooms",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
fill 78 102 62 82 105 62 air
setblock 80 101 62 jigsaw[orientation=south_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:spider/rooms",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
fill 85 102 55 85 105 59 air
setblock 85 101 57 jigsaw[orientation=east_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:spider/rooms",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
fill 76 102 53 76 105 53 cobweb
fill 84 102 53 84 105 53 cobweb
fill 76 102 61 76 105 61 cobweb
fill 84 102 61 84 105 61 cobweb
setblock 77 105 53 cobweb
setblock 76 105 54 cobweb
setblock 83 105 61 cobweb
setblock 84 105 60 cobweb
setblock 77 102 57 cobweb
setblock 77 103 57 cobweb
setblock 82 102 59 cobweb
setblock 78 102 59 cobweb
setblock 80 102 57 trial_spawner
setblock 80 105 55 soul_lantern[hanging=true]
setblock 80 105 59 soul_lantern[hanging=true]
setblock 76 102 57 chest[facing=east]
setblock 74 101 52 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:spider/web_nest",posX:1,posY:0,posZ:0,sizeX:11,sizeY:6,sizeZ:11,ignoreEntities:1b}
setblock 74 102 52 redstone_block

# Egg chamber (13x6x11)
fill 75 101 68 87 106 78 cobblestone hollow
fill 75 101 68 87 101 78 mossy_cobblestone
fill 75 106 68 87 106 78 cobblestone
fill 75 102 68 75 105 68 stripped_dark_oak_log
fill 75 102 78 75 105 78 stripped_dark_oak_log
fill 87 102 68 87 105 68 stripped_dark_oak_log
fill 87 102 78 87 105 78 stripped_dark_oak_log
fill 79 102 68 83 105 68 air
setblock 81 101 68 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:spider/rooms",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
fill 79 102 78 83 105 78 air
setblock 81 101 78 jigsaw[orientation=south_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:spider/rooms",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
fill 75 102 71 75 105 75 air
setblock 75 101 73 jigsaw[orientation=west_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"dungeonry:spider/rooms",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
setblock 77 102 70 mushroom_stem
setblock 78 102 70 mushroom_stem
setblock 77 102 71 mushroom_stem
setblock 84 102 75 mushroom_stem
setblock 85 102 75 mushroom_stem
setblock 85 102 76 mushroom_stem
setblock 85 102 70 mushroom_stem
setblock 77 103 70 mushroom_stem
setblock 85 103 75 mushroom_stem
setblock 78 102 71 cobweb
setblock 77 104 70 cobweb
setblock 84 102 76 cobweb
setblock 85 104 75 cobweb
setblock 86 102 70 cobweb
setblock 86 105 69 cobweb
setblock 76 105 77 cobweb
setblock 83 102 72 trial_spawner
setblock 79 102 75 trial_spawner
setblock 81 105 73 soul_lantern[hanging=true]
setblock 86 102 77 barrel[facing=up]
setblock 74 101 68 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:spider/egg_chamber",posX:1,posY:0,posZ:0,sizeX:13,sizeY:6,sizeZ:11,ignoreEntities:1b}
setblock 74 102 68 redstone_block

# Spider drop (9x6x9)
fill 75 101 84 83 106 92 cobblestone hollow
fill 75 101 84 83 101 92 mossy_cobblestone
fill 75 106 84 83 106 92 cobblestone
fill 75 102 84 75 105 84 stripped_dark_oak_log
fill 75 102 92 75 105 92 stripped_dark_oak_log
fill 83 102 84 83 105 84 stripped_dark_oak_log
fill 83 102 92 83 105 92 stripped_dark_oak_log
fill 77 102 84 81 105 84 air
setblock 79 101 84 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"minecraft:empty",final_state:"minecraft:mossy_cobblestone",joint:"aligned"}
fill 78 101 87 80 101 89 iron_bars
setblock 77 102 86 soul_lantern
setblock 81 102 86 soul_lantern
setblock 77 102 90 soul_lantern
setblock 81 102 90 soul_lantern
setblock 76 105 91 cobweb
setblock 82 105 91 cobweb
setblock 76 105 85 cobweb
setblock 74 101 84 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:spider/drop",posX:1,posY:0,posZ:0,sizeX:9,sizeY:6,sizeZ:9,ignoreEntities:1b}
setblock 74 102 84 redstone_block

# Tavern drop (9x6x9)
fill 75 101 98 83 106 106 cobblestone hollow
fill 75 101 98 83 101 106 spruce_planks
fill 75 106 98 83 106 106 cobblestone
fill 75 102 98 75 105 98 stripped_spruce_log
fill 75 102 106 75 105 106 stripped_spruce_log
fill 83 102 98 83 105 98 stripped_spruce_log
fill 83 102 106 83 105 106 stripped_spruce_log
fill 77 102 98 81 105 98 air
setblock 79 101 98 jigsaw[orientation=north_up]{name:"dungeonry:door",target:"dungeonry:door",pool:"minecraft:empty",final_state:"minecraft:spruce_planks",joint:"aligned"}
fill 78 101 101 80 101 103 iron_bars
setblock 77 102 100 lantern
setblock 81 102 100 lantern
setblock 77 102 104 lantern
setblock 81 102 104 lantern
setblock 74 101 98 structure_block[mode=save]{mode:"SAVE",name:"dungeonry:tavern/drop",posX:1,posY:0,posZ:0,sizeX:9,sizeY:6,sizeZ:9,ignoreEntities:1b}
setblock 74 102 98 redstone_block