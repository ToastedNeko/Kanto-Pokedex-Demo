/*
* Gen 1 game base stats
* Source: pret/pokered on GitHub, a community rebuild of Pokémon Red's code
*
* */

package com.puggles.pokedexdemo

data class Gen1Stats(
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val speed: Int,
    val special: Int,
)

// Gen 1 stats ordered by: HP, Attack, Defense, Speed, and Special
val gen1Stats: Map<Int, Gen1Stats> = mapOf(
    1 to Gen1Stats(45, 49, 49, 45, 65),   // Bulbasaur
    2 to Gen1Stats(60, 62, 63, 60, 80),   // Ivysaur
    3 to Gen1Stats(80, 82, 83, 80, 100),   // Venusaur
    4 to Gen1Stats(39, 52, 43, 65, 50),   // Charmander
    5 to Gen1Stats(58, 64, 58, 80, 65),   // Charmeleon
    6 to Gen1Stats(78, 84, 78, 100, 85),   // Charizard
    7 to Gen1Stats(44, 48, 65, 43, 50),   // Squirtle
    8 to Gen1Stats(59, 63, 80, 58, 65),   // Wartortle
    9 to Gen1Stats(79, 83, 100, 78, 85),   // Blastoise
    10 to Gen1Stats(45, 30, 35, 45, 20),   // Caterpie
    11 to Gen1Stats(50, 20, 55, 30, 25),   // Metapod
    12 to Gen1Stats(60, 45, 50, 70, 80),   // Butterfree
    13 to Gen1Stats(40, 35, 30, 50, 20),   // Weedle
    14 to Gen1Stats(45, 25, 50, 35, 25),   // Kakuna
    15 to Gen1Stats(65, 80, 40, 75, 45),   // Beedrill
    16 to Gen1Stats(40, 45, 40, 56, 35),   // Pidgey
    17 to Gen1Stats(63, 60, 55, 71, 50),   // Pidgeotto
    18 to Gen1Stats(83, 80, 75, 91, 70),   // Pidgeot
    19 to Gen1Stats(30, 56, 35, 72, 25),   // Rattata
    20 to Gen1Stats(55, 81, 60, 97, 50),   // Raticate
    21 to Gen1Stats(40, 60, 30, 70, 31),   // Spearow
    22 to Gen1Stats(65, 90, 65, 100, 61),   // Fearow
    23 to Gen1Stats(35, 60, 44, 55, 40),   // Ekans
    24 to Gen1Stats(60, 85, 69, 80, 65),   // Arbok
    25 to Gen1Stats(35, 55, 30, 90, 50),   // Pikachu
    26 to Gen1Stats(60, 90, 55, 100, 90),   // Raichu
    27 to Gen1Stats(50, 75, 85, 40, 30),   // Sandshrew
    28 to Gen1Stats(75, 100, 110, 65, 55),   // Sandslash
    29 to Gen1Stats(55, 47, 52, 41, 40),   // Nidoran♀
    30 to Gen1Stats(70, 62, 67, 56, 55),   // Nidorina
    31 to Gen1Stats(90, 82, 87, 76, 75),   // Nidoqueen
    32 to Gen1Stats(46, 57, 40, 50, 40),   // Nidoran♂
    33 to Gen1Stats(61, 72, 57, 65, 55),   // Nidorino
    34 to Gen1Stats(81, 92, 77, 85, 75),   // Nidoking
    35 to Gen1Stats(70, 45, 48, 35, 60),   // Clefairy
    36 to Gen1Stats(95, 70, 73, 60, 85),   // Clefable
    37 to Gen1Stats(38, 41, 40, 65, 65),   // Vulpix
    38 to Gen1Stats(73, 76, 75, 100, 100),   // Ninetales
    39 to Gen1Stats(115, 45, 20, 20, 25),   // Jigglypuff
    40 to Gen1Stats(140, 70, 45, 45, 50),   // Wigglytuff
    41 to Gen1Stats(40, 45, 35, 55, 40),   // Zubat
    42 to Gen1Stats(75, 80, 70, 90, 75),   // Golbat
    43 to Gen1Stats(45, 50, 55, 30, 75),   // Oddish
    44 to Gen1Stats(60, 65, 70, 40, 85),   // Gloom
    45 to Gen1Stats(75, 80, 85, 50, 100),   // Vileplume
    46 to Gen1Stats(35, 70, 55, 25, 55),   // Paras
    47 to Gen1Stats(60, 95, 80, 30, 80),   // Parasect
    48 to Gen1Stats(60, 55, 50, 45, 40),   // Venonat
    49 to Gen1Stats(70, 65, 60, 90, 90),   // Venomoth
    50 to Gen1Stats(10, 55, 25, 95, 45),   // Diglett
    51 to Gen1Stats(35, 80, 50, 120, 70),   // Dugtrio
    52 to Gen1Stats(40, 45, 35, 90, 40),   // Meowth
    53 to Gen1Stats(65, 70, 60, 115, 65),   // Persian
    54 to Gen1Stats(50, 52, 48, 55, 50),   // Psyduck
    55 to Gen1Stats(80, 82, 78, 85, 80),   // Golduck
    56 to Gen1Stats(40, 80, 35, 70, 35),   // Mankey
    57 to Gen1Stats(65, 105, 60, 95, 60),   // Primeape
    58 to Gen1Stats(55, 70, 45, 60, 50),   // Growlithe
    59 to Gen1Stats(90, 110, 80, 95, 80),   // Arcanine
    60 to Gen1Stats(40, 50, 40, 90, 40),   // Poliwag
    61 to Gen1Stats(65, 65, 65, 90, 50),   // Poliwhirl
    62 to Gen1Stats(90, 85, 95, 70, 70),   // Poliwrath
    63 to Gen1Stats(25, 20, 15, 90, 105),   // Abra
    64 to Gen1Stats(40, 35, 30, 105, 120),   // Kadabra
    65 to Gen1Stats(55, 50, 45, 120, 135),   // Alakazam
    66 to Gen1Stats(70, 80, 50, 35, 35),   // Machop
    67 to Gen1Stats(80, 100, 70, 45, 50),   // Machoke
    68 to Gen1Stats(90, 130, 80, 55, 65),   // Machamp
    69 to Gen1Stats(50, 75, 35, 40, 70),   // Bellsprout
    70 to Gen1Stats(65, 90, 50, 55, 85),   // Weepinbell
    71 to Gen1Stats(80, 105, 65, 70, 100),   // Victreebel
    72 to Gen1Stats(40, 40, 35, 70, 100),   // Tentacool
    73 to Gen1Stats(80, 70, 65, 100, 120),   // Tentacruel
    74 to Gen1Stats(40, 80, 100, 20, 30),   // Geodude
    75 to Gen1Stats(55, 95, 115, 35, 45),   // Graveler
    76 to Gen1Stats(80, 110, 130, 45, 55),   // Golem
    77 to Gen1Stats(50, 85, 55, 90, 65),   // Ponyta
    78 to Gen1Stats(65, 100, 70, 105, 80),   // Rapidash
    79 to Gen1Stats(90, 65, 65, 15, 40),   // Slowpoke
    80 to Gen1Stats(95, 75, 110, 30, 80),   // Slowbro
    81 to Gen1Stats(25, 35, 70, 45, 95),   // Magnemite
    82 to Gen1Stats(50, 60, 95, 70, 120),   // Magneton
    83 to Gen1Stats(52, 65, 55, 60, 58),   // Farfetch'd
    84 to Gen1Stats(35, 85, 45, 75, 35),   // Doduo
    85 to Gen1Stats(60, 110, 70, 100, 60),   // Dodrio
    86 to Gen1Stats(65, 45, 55, 45, 70),   // Seel
    87 to Gen1Stats(90, 70, 80, 70, 95),   // Dewgong
    88 to Gen1Stats(80, 80, 50, 25, 40),   // Grimer
    89 to Gen1Stats(105, 105, 75, 50, 65),   // Muk
    90 to Gen1Stats(30, 65, 100, 40, 45),   // Shellder
    91 to Gen1Stats(50, 95, 180, 70, 85),   // Cloyster
    92 to Gen1Stats(30, 35, 30, 80, 100),   // Gastly
    93 to Gen1Stats(45, 50, 45, 95, 115),   // Haunter
    94 to Gen1Stats(60, 65, 60, 110, 130),   // Gengar
    95 to Gen1Stats(35, 45, 160, 70, 30),   // Onix
    96 to Gen1Stats(60, 48, 45, 42, 90),   // Drowzee
    97 to Gen1Stats(85, 73, 70, 67, 115),   // Hypno
    98 to Gen1Stats(30, 105, 90, 50, 25),   // Krabby
    99 to Gen1Stats(55, 130, 115, 75, 50),   // Kingler
    100 to Gen1Stats(40, 30, 50, 100, 55),   // Voltorb
    101 to Gen1Stats(60, 50, 70, 140, 80),   // Electrode
    102 to Gen1Stats(60, 40, 80, 40, 60),   // Exeggcute
    103 to Gen1Stats(95, 95, 85, 55, 125),   // Exeggutor
    104 to Gen1Stats(50, 50, 95, 35, 40),   // Cubone
    105 to Gen1Stats(60, 80, 110, 45, 50),   // Marowak
    106 to Gen1Stats(50, 120, 53, 87, 35),   // Hitmonlee
    107 to Gen1Stats(50, 105, 79, 76, 35),   // Hitmonchan
    108 to Gen1Stats(90, 55, 75, 30, 60),   // Lickitung
    109 to Gen1Stats(40, 65, 95, 35, 60),   // Koffing
    110 to Gen1Stats(65, 90, 120, 60, 85),   // Weezing
    111 to Gen1Stats(80, 85, 95, 25, 30),   // Rhyhorn
    112 to Gen1Stats(105, 130, 120, 40, 45),   // Rhydon
    113 to Gen1Stats(250, 5, 5, 50, 105),   // Chansey
    114 to Gen1Stats(65, 55, 115, 60, 100),   // Tangela
    115 to Gen1Stats(105, 95, 80, 90, 40),   // Kangaskhan
    116 to Gen1Stats(30, 40, 70, 60, 70),   // Horsea
    117 to Gen1Stats(55, 65, 95, 85, 95),   // Seadra
    118 to Gen1Stats(45, 67, 60, 63, 50),   // Goldeen
    119 to Gen1Stats(80, 92, 65, 68, 80),   // Seaking
    120 to Gen1Stats(30, 45, 55, 85, 70),   // Staryu
    121 to Gen1Stats(60, 75, 85, 115, 100),   // Starmie
    122 to Gen1Stats(40, 45, 65, 90, 100),   // Mr. Mime
    123 to Gen1Stats(70, 110, 80, 105, 55),   // Scyther
    124 to Gen1Stats(65, 50, 35, 95, 95),   // Jynx
    125 to Gen1Stats(65, 83, 57, 105, 85),   // Electabuzz
    126 to Gen1Stats(65, 95, 57, 93, 85),   // Magmar
    127 to Gen1Stats(65, 125, 100, 85, 55),   // Pinsir
    128 to Gen1Stats(75, 100, 95, 110, 70),   // Tauros
    129 to Gen1Stats(20, 10, 55, 80, 20),   // Magikarp
    130 to Gen1Stats(95, 125, 79, 81, 100),   // Gyarados
    131 to Gen1Stats(130, 85, 80, 60, 95),   // Lapras
    132 to Gen1Stats(48, 48, 48, 48, 48),   // Ditto
    133 to Gen1Stats(55, 55, 50, 55, 65),   // Eevee
    134 to Gen1Stats(130, 65, 60, 65, 110),   // Vaporeon
    135 to Gen1Stats(65, 65, 60, 130, 110),   // Jolteon
    136 to Gen1Stats(65, 130, 60, 65, 110),   // Flareon
    137 to Gen1Stats(65, 60, 70, 40, 75),   // Porygon
    138 to Gen1Stats(35, 40, 100, 35, 90),   // Omanyte
    139 to Gen1Stats(70, 60, 125, 55, 115),   // Omastar
    140 to Gen1Stats(30, 80, 90, 55, 45),   // Kabuto
    141 to Gen1Stats(60, 115, 105, 80, 70),   // Kabutops
    142 to Gen1Stats(80, 105, 65, 130, 60),   // Aerodactyl
    143 to Gen1Stats(160, 110, 65, 30, 65),   // Snorlax
    144 to Gen1Stats(90, 85, 100, 85, 125),   // Articuno
    145 to Gen1Stats(90, 90, 85, 100, 125),   // Zapdos
    146 to Gen1Stats(90, 100, 90, 90, 125),   // Moltres
    147 to Gen1Stats(41, 64, 45, 50, 50),   // Dratini
    148 to Gen1Stats(61, 84, 65, 70, 70),   // Dragonair
    149 to Gen1Stats(91, 134, 95, 80, 100),   // Dragonite
    150 to Gen1Stats(106, 110, 90, 130, 154),   // Mewtwo
    151 to Gen1Stats(100, 100, 100, 100, 100),   // Mew
)