package content.global.plugins.iface.tab

/**
 * Representative level unlocks from the Skill Guide.
 * Sources: CS2 12–14, 977–1022, 2–3, 1567 and 2787–2788.
 * Each skill-guide level retains one representative entry per membership category.
 */
internal object ObjectiveSkillUnlocks {
    data class Unlock(val level: Int, val members: Boolean, val name: String)

    private val bySkill: Map<Int, List<Unlock>> = mapOf(
        1 to """
            5|0|Steel mace
            5|1|Ogre club
            10|0|Black mace
            10|1|White mace
            15|1|Ancient Mace (after Another Slice of H.A.M. and with 25 Prayer)
            20|0|Mithril mace
            20|1|Mithril claws
            30|0|Adamant mace
            30|1|Adamant claws
            40|0|Rune mace
            40|1|Rune claws
            50|1|Keris (after Contact!)
            60|0|Corrupt dragon mace
            60|1|Dragon claws
            70|1|Abyssal whip
            75|1|Bandos godsword
            78|1|Vesta's spear
            80|1|Stealing Creation - class 5 dagger
            99|1|Skill mastery
        """,
        2 to """
            5|1|Black halberd (with 10 Attack)
            10|1|Mithril halberd (with 20 Attack)
            15|1|Adamant halberd (with 30 Attack)
            19|1|River crossing to Al Kharid (with 8 Agility and 37 Ranged)
            20|1|Rune halberd (with 40 Attack)
            21|1|Karamja crossing, south of the volcano (with 53 Agility and 42 Ranged)
            22|1|Water Obelisk Island escape (with 36 Agility and 39 Ranged)
            30|1|Dragon halberd (with 60 Attack)
            35|1|Tuna (with 55 Fishing)
            37|1|Falador wall (with 11 Agility and 19 Ranged)
            38|1|Yanille wall (with 39 Agility and 21 Ranged)
            45|1|Leaping sturgeon (with 45 Agility and 70 Fishing)
            50|1|Swordfish (with 70 Fishing)
            60|1|Tzhaar-Ket-Om
            70|1|Bandos's Stronghold of the God Wars Dungeon
            75|1|Balmung (after Blood Runs Deep and with 75 Attack)
            76|1|Shark (with 96 Fishing)
            99|1|Skill mastery
        """,
        3 to """
            5|0|Oak bow Ammo: Arrows up to steel
            5|1|Steel dart
            10|1|Black dart
            16|1|Blurite crossbow Ammo: Bolts up to blurite
            19|1|Falador wall (with 11 Agility and 37 Strength)
            20|0|Coif
            20|1|Mithril dart
            21|1|Yanille wall (with 39 Agility and 38 Strength)
            25|1|Frog-leather body (with 25 Defence)
            26|1|Iron crossbow Ammo: Bolts up to iron
            28|1|Dorgeshuun crossbow Ammo: Bolts up to iron
            30|0|Maple bow Ammo: Arrows up to adamant
            30|1|Adamant dart
            31|1|Steel crossbow Ammo: Bolts up to steel
            33|1|Black crossbow Ammo: Bolts up to black
            35|1|Catherby cliff (after Fishing Contest, with 32 Agility and 35 Strength)
            36|1|Mithril crossbow Ammo: Bolts up to mithril
            37|1|River crossing to Al Kharid (with 8 Agility and 19 Strength)
            39|1|Water Obelisk Island escape (with 36 Agility and 22 Strength)
            40|0|Green dragonhide chaps
            40|1|Rune dart
            42|1|Karamja crossing, south of the volcano (with 53 Agility and 21 Strength)
            45|1|Chinchompa
            46|1|Adamant crossbow Ammo: Bolts up to adamant
            48|1|Zanik's crossbow (after The Chosen Commander) Ammo: Bolts up to adamant
            50|1|Blue dragonhide chaps
            55|1|Red chinchompa
            60|1|Dragon dart
            61|1|Runite crossbow Ammo: Bolts up to rune
            65|1|Third-Age range top (with 45 Defence)
            70|1|Black dragonhide chaps
            75|1|Chaos dwarf hand cannon (with 61 Firemaking and after Forgiveness of a Chaos Dwarf)
            78|1|Morrigan's javelin
            80|1|Stealing Creation - class 5 bow
            99|1|Skill mastery
        """,
        4 to """
            3|0|Confuse
            4|1|Opal-tipped bronze crossbow bolt
            5|0|Water Strike
            7|0|Sapphire items
            7|1|Sapphire-tipped mithril crossbow bolt
            9|0|Earth Strike
            10|1|Teleport to Mobilising Armies
            11|0|Weaken
            13|0|Fire Strike
            14|1|Jade-tipped blurite crossbow bolt
            15|0|Bones to Bananas
            17|0|Wind Bolt
            19|0|Curse
            20|0|Bind
            20|1|Wizard boots
            21|0|Low Level Alchemy
            23|0|Water Bolt
            24|1|Pearl-tipped iron crossbow bolt
            25|0|Teleport to Varrock
            27|0|Emerald items
            27|1|Emerald-tipped mithril crossbow bolt
            29|0|Earth Bolt
            29|1|Red topaz-tipped steel crossbow bolt
            30|1|Air battlestaff (with 30 Attack)
            31|0|Teleport to Lumbridge
            33|0|Telekinetic Grab
            35|0|Fire Bolt
            37|0|Teleport to Falador
            39|0|Crumble Undead
            40|1|Sacred clay staff
            41|0|Wind Blast
            43|0|Superheat Item
            45|1|Beginner wand
            47|0|Water Blast
            49|0|Ruby items
            49|1|Ruby-tipped adamant crossbow bolt
            50|0|Wizard's Mind Bomb will temporarily increase your Magic level by 3 levels.
            50|1|Snare
            51|1|Teleport to Ardougne (after Plague City)
            52|1|Shadow Rush
            53|0|Earth Blast
            54|1|Teleport to Paddewwa
            55|0|High-level Alchemy
            55|1|Teacher wand
            56|1|Blood Rush
            57|0|Diamond items
            57|1|Diamond-tipped adamant crossbow bolt
            58|1|Ice Rush
            59|0|Fire Blast
            60|1|Guthix cape
            61|1|Miasmic Rush
            62|1|Wind Wave
            63|1|Charge fire orbs
            64|1|Shadow Burst
            65|1|Bake Pie
            66|1|Cure Plant
            67|1|Contact
            68|1|Cure Other
            69|1|Teleport to Moonclan Island
            70|1|Ice Burst
            71|1|Cure Me
            72|1|Teleport to Lassar
            73|1|Enfeeble
            74|1|Cure Group
            75|1|Fire Wave
            76|1|Shadow Blitz
            77|1|Superglass Make
            78|1|Teleport to Dareeyak
            79|1|Entangle
            80|1|Stun
            81|1|Wind Surge
            82|1|Ice Blitz
            83|1|Fertile Soil
            84|1|Boost Potion Share
            85|0|Teleport Block
            85|1|Water Surge
            86|1|Smoke Barrage
            87|1|Onyx items
            88|1|Shadow Barrage
            89|1|Teleport to the Ice Plateau
            90|1|Earth Surge
            91|1|Energy Transfer
            92|1|Heal Other
            93|1|Vengeance Other
            94|1|Vengeance
            95|1|Fire Surge
            96|1|Teleport to Ghorrock
            97|1|Miasmic Barrage
            99|1|Skill mastery
        """,
        5 to """
            5|0|Steel full helm
            5|1|Steel boots
            10|0|Black full helm
            10|1|Black boots
            20|0|Mithril full helm
            20|1|Mithril boots
            25|1|Fremennik round shield
            30|0|Adamant full helm
            30|1|Gold helmet
            35|0|Adamant spikeshield
            35|1|Agile top (with 35 Hitpoints)
            40|0|Rune full helm
            40|1|Rune boots
            45|0|Rune spikeshield
            45|1|Healer hat
            50|1|Battle hood (with 60 Magic)
            55|1|Helm of Neitiznot (after Fremennik Isles)
            60|0|Corrupt dragon chainbody
            60|1|Dragon boots
            65|1|Bandos boots
            70|1|Torag's helm
            75|1|Dragonfire shield
            78|1|Vesta's chainbody
            80|1|Stealing Creation - class 5 helmet
            99|1|Skill mastery
        """,
        6 to """
            35|1|Agile top (with 35 Defence)
            70|1|Zamorak's Fortress in the God Wars Dungeon
            99|1|Skill mastery
        """,
        7 to """
            2|0|Repair somebody else's gravestone
            4|0|Burst of Strength
            7|0|Clarity of Thought
            8|0|Sharp Eye
            9|0|Mystic Will
            10|0|Rock Skin
            10|1|Initiate sallet (after Recruitment Drive and with 20 Defence)
            13|0|Superhuman Strength
            16|0|Improved Reflexes
            19|0|Rapid Restore
            20|1|Guthix robe top
            22|0|Rapid Heal
            25|0|Protect Item
            25|1|Ancient Mace (after Another Slice of H.A.M., with 15 Attack)
            26|0|Hawk Eye
            27|0|Mystic Lore
            28|0|Steel Skin
            31|0|Monastery
            34|0|Incredible Reflexes
            35|1|Protect from Summoning
            37|0|Protect from Magic
            40|0|Protect from Missiles
            40|1|Guthix cloak
            43|0|Protect from Melee
            44|0|Eagle Eye
            45|0|Mystic Might
            46|1|Retribution
            49|1|Redemption
            50|1|Sap Warrior
            52|1|Smite
            54|1|Sap Mage
            55|1|Spirit shield (after Summer's End and with 40 Defence)
            56|1|Sap Spirit
            59|1|Berserker
            60|1|Guthix stole
            62|1|Deflect Summoning
            65|1|Deflect Magic
            68|1|Deflect Missiles
            70|0|Bless somebody else's gravestone
            70|1|Piety (after King's Ransom)
            71|1|Deflect Melee
            74|1|Leech Attack
            75|1|Divine spirit shield (after Summer's End and with 75 Defence)
            76|1|Leech Ranged
            78|1|Leech Magic
            80|1|Leech Defence
            82|1|Leech Strength
            84|1|Leech Energy
            85|1|Bless spirit shields (after Summer's End)
            86|1|Leech Special Attack
            89|1|Wrath
            90|1|Create arcane spirit shields (after Summer's End and with 85 Smithing)
            92|1|Soul Split
            95|1|Turmoil
            99|1|Skill mastery
        """,
        8 to """
            5|1|Falador Agility shortcut
            8|1|River crossing to Al Kharid (with 37 Ranged and 19 Strength)
            10|1|Moss Giant Island rope swing
            11|1|Falador wall (with 19 Ranged and 37 Strength)
            12|1|Karamja Dungeon stepping stones
            13|1|Varrock south fence jump
            15|1|Edgeville Dungeon monkey bars
            16|1|Yanille Agility shortcut
            18|1|Watchtower wall climb
            20|1|Coal truck log balance
            21|1|Varrock Agility shortcut
            22|1|Karamja Dungeon pipe contortion
            25|1|Eagles' Peak Agility shortcut
            26|1|Falador wall crawl
            28|1|Draynor Manor broken railing
            29|1|Oo'glog Agility shortcut
            30|1|Agility Pyramid
            31|1|Draynor Manor stones to the Champions' Guild
            32|1|Catherby cliff (after Fishing Contest, with 35 Strength and 35 Ranged)
            33|1|Ardougne log balance shortcut
            34|1|Karamja Dungeon pipe contortion
            35|1|Barbarian Outpost Agility Course
            36|1|Water Obelisk Island escape (with 39 Ranged and 22 Strength)
            37|1|Gnome Stronghold shortcut
            38|1|Al Kharid mining pit cliffside scramble
            39|1|Yanille wall (with 21 Ranged and 38 Strength)
            40|1|High-level agility arena obstacles
            41|1|Trollheim easy cliffside scramble
            42|1|Dwarven Mine narrow crevice
            43|1|Trollheim medium cliffside scramble
            44|1|Trollheim advanced cliffside scramble
            45|1|Isafdar log balance
            46|1|Cosmic Temple medium narrow walkway
            47|1|Trollheim hard cliffside scramble
            48|1|Log balance to the Fremennik Province
            49|1|Yanille Dungeon contortion
            50|1|Crystal equipment
            51|1|Edgeville Dungeon to Varrock Sewers pipe
            52|1|Wilderness Agility Course
            53|1|Karamja crossing, south of the volcano (with 42 Ranged and 21 Strength)
            58|1|Port Phasmatys ectopool shortcut
            59|1|Elven overpass easy cliffside scramble
            60|1|God Wars Dungeon access
            61|1|Slayer Tower medium spiked chain climb
            62|1|Slayer Dungeon narrow crevice
            64|1|Trollheim Wilderness route
            65|1|Paterdomus Temple to Morytania shortcut
            66|1|Cosmic Temple advanced narrow walkway
            67|1|Yanille Dungeon rubble climb
            68|1|Elven overpass medium cliffside scramble
            70|1|Taverley Dungeon pipe squeeze
            71|1|Slayer Tower advanced spiked chain climb
            74|1|Shilo Village stepping stone
            80|1|Taverley Dungeon spiked blade jump
            81|1|Slayer Dungeon chasm jump
            85|1|Advanced Gnome Stronghold Course
            86|1|Kuradal's Dungeon wall climb
            90|1|Kuradal's Dungeon wall run
            99|1|Skill mastery
        """,
        9 to """
            3|1|Guam leaf
            4|1|Attack mix
            5|1|Marrentill
            6|1|Anti-poison mix
            8|1|Relicym's balm Rogue's Purse and snake weed (after starting Zogre Flesh Eaters)
            9|1|Relicym's Balm mix
            11|1|Tarromin
            12|1|Strength potion Tarromin & limpwurt root
            14|1|Strength mix
            19|1|Guam tar Guam & swamp tar
            20|1|Harralander
            22|1|Stat restore potion Harralander & red spiders' eggs
            24|1|Stat restore mix
            25|1|Ranarr
            26|1|Energy potion Harralander & chocolate dust
            29|1|Energy mix
            30|1|Toadflax
            31|1|Marrentill tar Marrentill & swamp tar
            33|1|Defence mix
            34|1|Agility potion Toadflax & toad legs
            35|1|Spirit weed
            36|1|Combat potion Harralander & ground desert goat horn
            37|1|Agility mix
            38|1|Prayer restore potion Ranarr & snape grass
            39|1|Tarromin tar Tarromin & swamp tar
            40|1|Irit leaf
            41|1|Wergali
            42|1|Crafting potion Wergali & frog spawn
            42|1|Prayer restore mix
            44|1|Harralander tar Harralander & swamp tar
            45|1|Super Attack potion Irit & eye of newt
            47|1|Super Attack mix
            48|1|Avantoe
            50|1|Irit gloves
            51|1|Super anti-poison mix
            52|1|Super energy potion Avantoe & Mort Myre fungi
            53|1|Fishing mix
            54|1|Kwuarm
            55|1|Super Strength potion Kwuarm & limpwurt root
            56|1|Super energy mix
            57|1|Magic essence potion Starflower & ground gorak claw
            58|1|Hunter mix
            58|1|Fletching potion Wergali & wimpy feather
            59|1|Snapdragon
            60|1|Avantoe gloves
            61|1|Magic essence mix
            63|1|Super restore potion Snapdragon & red spiders' eggs
            65|1|Cadantine
            66|1|Super Defence potion Cadantine & white berries
            67|1|Lantadyme
            68|1|Anti-poison+ Coconut milk, toadflax & yew roots
            69|1|Anti fire-breath potion Lantadyme & ground blue dragon scale
            70|1|Dwarf weed
            71|1|Super Defence mix
            72|1|Ranging potion Dwarf weed & wine of Zamorak
            73|1|Weapon poison+ Coconut milk, cactus spine & red spiders' eggs
            74|1|Anti-poison+ mix
            75|1|Torstol
            76|1|Magic potion Lantadyme & potato cactus
            78|1|Zamorak brew Torstol & jangerberries
            79|1|Anti-poison++ Coconut milk, irit & magic tree roots
            80|1|Ranging mix
            81|1|Saradomin Brew Toadflax & crushed bird nest
            82|1|Weapon poison++ Coconut milk, nightshade & poison ivy berries
            83|1|Magic mix
            84|1|Recover special Super energy potion & papaya
            85|1|Zamorak mix
            88|1|Extreme attack Super attack potion & avantoe
            89|1|Extreme strength Super strength potion & dwarf weed
            90|1|Extreme defence Super defence potion & lantadyme
            91|1|Extreme magic Magic potion & ground mud runes
            92|1|Extreme ranging Ranging potion & 5 grenwall spikes
            94|1|Super prayer restore Prayer restore potion & wyvern bonemeal
            99|1|Skill mastery
        """,
        10 to """
            2|1|Vegetable stall (after Fremennik Trials)
            5|1|Tea stall
            10|1|Farmer
            13|1|Ardougne, Rellekka and the Wilderness
            15|1|Rock cake stall
            20|1|Silk stall
            21|1|Pyramid Plunder - Room 1
            22|1|Wine stall
            25|1|Warrior
            27|1|Seed stall
            28|1|Upstairs in Ardougne and Rellekka
            30|1|Blackjack lure and knockout (after starting The Feud)
            31|1|Pyramid Plunder - Room 2
            32|1|Rogue
            35|1|Fur stall
            36|1|Cave goblin
            38|1|Master farmer
            40|1|Guard
            41|1|Pyramid Plunder - Room 3
            42|1|Fish stall
            43|1|Upstairs in Ardougne
            44|1|Wire from the Dorgeshuun wire machine.
            45|1|Fremennik citizen
            47|1|Rellekka
            49|1|Crossbow stall
            50|1|Silver stall
            51|1|Pyramid Plunder - Room 4
            52|1|Dorgesh-Kaan (average chests)
            53|1|Desert bandit
            55|1|Knight
            59|1|Chaos Druid Tower north of Ardougne
            61|1|Pyramid Plunder - Room 5
            63|1|Customs evidence files (after Rocking Out)
            65|1|Watchman
            70|1|Paladin
            71|1|Pyramid Plunder - Room 6
            72|1|King Lathas's castle in Ardougne
            75|1|Gnome
            78|1|Dorgesh-Kaan (rich chests)
            80|1|Hero
            81|1|Pyramid Plunder - Room 7
            82|1|Pick lock to enter Agility Dungeon from Yanille
            85|1|Elf
            90|1|Dwarf trader
            91|1|Pyramid Plunder - Room 8
            99|1|Skill mastery
        """,
        11 to """
            3|0|Polished buttons
            4|1|Candle lantern
            5|0|Gold ring
            6|0|Gold necklace
            7|0|Pie dish
            7|1|Gold bracelet
            8|0|Bowl
            8|1|Clockwork mechanism
            9|0|Leather cowl
            10|1|Cloth
            11|0|Leather vambraces
            11|1|Wood (with 11 Firemaking)
            12|1|Oil lamp
            13|1|Cut jade
            14|0|Leather body
            15|1|Snail helmet
            16|0|Holy symbol
            16|1|Cut red topaz
            17|1|Unholy symbol
            18|0|Leather chaps
            18|1|Silver sickle
            19|1|Plant pot
            20|0|Cut sapphire
            20|1|Stealing Creation - class 2 hat
            21|1|Vegetable sack
            22|0|Sapphire necklace
            23|0|Tiara
            23|1|Sextant
            24|0|Sapphire amulet
            25|1|Oak (with 25 Firemaking)
            26|1|Oil lantern
            27|0|Cut emerald
            28|0|Hard leather body
            28|1|Watch
            29|0|Emerald necklace
            30|1|Emerald bracelet
            31|0|Emerald amulet
            32|1|Spiked vambraces
            33|1|Vial
            34|0|Cut ruby
            35|1|Broodoo shield
            36|1|Fruit basket
            37|1|Rabbit-foot necklaces
            38|1|Coif
            40|0|Ruby necklace
            40|1|Stealing Creation - class 3 hat
            41|1|Studded body
            42|1|Fishbowl
            43|0|Cut diamond
            43|1|Yak-hide leg armour
            44|1|Studded chaps
            45|1|Snakeskin boots
            46|1|Glass orb
            47|1|Snakeskin vambraces
            48|1|Snakeskin bandana
            49|1|Bullseye lantern lens
            50|0|Ruby amulet
            51|1|Snakeskin chaps
            52|1|Seaweed net
            53|1|Snakeskin body
            54|1|Water battlestaff
            55|1|Cut dragonstone
            56|0|Diamond necklace
            57|1|Green dragonhide vambraces
            58|1|Diamond bracelet
            60|1|Green dragonhide chaps
            62|1|Fire battlestaff
            63|1|Green dragonhide body
            64|1|Repairing gloves of silence
            66|1|Air battlestaff
            67|1|Cut onyx
            68|1|Blue dragonhide chaps
            70|0|Diamond amulet
            70|1|Yew (with 70 Firemaking)
            71|1|Blue dragonhide body
            72|1|Dragonstone necklace
            73|1|Red dragonhide vambraces
            74|1|Dragonstone bracelet
            75|1|Red dragonhide chaps
            77|1|Red dragonhide body
            79|1|Feathered headdress
            80|1|Dragonstone amulet
            82|1|Onyx necklace
            84|1|Onyx bracelet
            85|1|Clockwork cat
            87|1|Dorgeshuun light orb
            90|1|Onyx amulet
            99|1|Skill mastery
        """,
        12 to """
            2|0|Mind runes
            5|0|Water runes
            6|1|Mist runes
            9|0|Earth runes
            10|0|Air Runecrafting gloves
            10|1|Dust runes
            11|0|2 Air runes per essence
            13|1|Mud runes
            14|0|Fire runes
            15|1|Smoke runes
            19|0|2 Water runes per essence
            19|1|Steam runes
            20|0|Body runes
            20|1|Stealing Creation - class 2 sacred clay
            22|0|3 Air runes per essence
            23|1|Lava runes
            25|1|Medium pouch Holds 6 extra essence
            26|0|2 Earth runes per essence
            27|1|Cosmic runes
            28|0|3 Mind runes per essence
            30|0|Earth Runecrafting gloves
            33|0|4 Air runes per essence
            35|0|2 Fire runes per essence
            35|1|Chaos runes
            38|0|3 Water runes per essence
            40|1|Stealing Creation - class 3 sacred clay
            42|0|4 Mind runes per essence
            44|0|5 Air runes per essence
            44|1|Nature runes
            46|0|2 Body runes per essence
            50|0|Runecrafting Guild
            50|1|Large pouch Holds 9 extra essence
            52|0|3 Earth runes per essence
            54|1|Law runes
            55|0|6 Air runes per essence
            56|0|5 Mind runes per essence
            57|0|4 Water runes per essence
            59|1|2 Cosmic runes per essence
            60|1|Stealing Creation - class 4 sacred clay
            65|1|Death runes (after Mourning's Ends Part II)
            66|0|7 Air runes per essence
            70|0|6 Mind runes per essence
            74|1|2 Chaos runes per essence
            75|1|Giant pouch Holds 12 extra essence
            76|0|5 Water runes per essence
            77|0|8 Air runes per essence
            77|1|Blood runes (after Legacy of Seergaze)
            78|0|4 Earth runes per essence
            80|1|Stealing Creation - class 5 sacred clay
            82|1|2 Astral runes per essence
            84|0|7 Mind runes per essence
            88|0|9 Air runes per essence
            91|1|2 Nature runes per essence
            92|0|3 Body runes per essence
            95|0|6 Water runes per essence
            98|0|8 Mind runes per essence
            99|0|10 Air runes per essence
            99|1|Skill mastery
        """,
        13 to """
            6|0|Steel pickaxe
            10|0|Blurite ore
            10|1|Limestone
            15|0|Iron ore
            20|0|Silver ore
            20|1|Size-2 stars
            21|0|Mithril pickaxe
            30|0|Coal
            30|1|Size-3 stars
            31|0|Adamant pickaxe
            35|1|Sandstone
            40|0|Gold
            40|1|Size-4 stars
            41|0|Rune pickaxe
            41|1|Inferno Adze (after All Fired Up, with 92 Firemaking)
            45|1|Granite
            46|1|Rubium ore (after Kennith's Concerns)
            50|1|Size-5 stars
            55|0|Mithril ore
            60|0|Mining Guild
            60|1|Size-6 stars
            61|1|Dragon pickaxe
            70|0|Adamantite ore
            70|1|Size-7 stars
            73|1|Living rock remains
            77|1|Concentrated coal deposits
            80|1|Size-8 stars
            85|0|Runite ore
            90|1|Size-9 stars
            99|1|Skill mastery
        """,
        14 to """
            2|0|Bronze mace 1 bar
            3|0|Bronze medium helm 1 bar
            3|1|Bronze crossbow bolt 1 bar makes 10
            4|0|Bronze sword 1 bar
            4|1|Bronze wire 1 bar
            5|0|Bronze scimitar 2 bars
            5|1|Bronze arrowhead 1 bar makes 15
            6|0|Bronze longsword 2 bars
            6|1|Bronze crossbow limbs 1 bar
            7|0|Bronze full helm 2 bars
            7|1|Bronze throwing knife 1 bar makes 5
            8|0|Bronze square shield 2 bars
            8|1|Blurite crossbow bolts 1 bar makes 10
            9|0|Bronze warhammer 3 bars
            10|0|Bronze battleaxe 3 bars
            11|0|Bronze chainbody 3 bars
            12|0|Bronze kiteshield 3 bars
            13|1|Blurite crossbow limbs 1 bar
            14|0|Bronze two-handed sword 3 bars
            15|0|Iron dagger 1 bar
            16|0|Iron hatchet 1 bar
            17|0|Iron mace 1 bar
            17|1|Iron spit 1 bar
            18|0|Iron medium helm 1 bar
            18|1|Iron crossbow bolt 1 bar makes 10
            19|0|Iron sword 1 bar
            19|1|Iron nails 1 bar makes 15
            20|0|Silver
            20|1|Iron arrowhead 1 bar makes 15
            21|0|Iron longsword 2 bars
            22|0|Iron full helm 2 bars
            22|1|Iron throwing knife 1 bar makes 5
            23|0|Iron square shield 2 bars
            23|1|Iron crossbow limbs 1 bar
            24|0|Iron warhammer 3 bars
            25|0|Iron battleaxe 3 bars
            26|0|Iron chainbody 3 bars
            26|1|Oil lantern frame 1 bar
            27|0|Iron kiteshield 3 bars
            28|1|Iron claws (after Death Plateau) 2 bars
            29|0|Iron two-handed sword 3 bars
            30|0|Steel dagger 1 bar
            30|1|Mind shield (after Elemental Workshop II)
            31|0|Steel hatchet 1 bar
            32|0|Steel mace 1 bar
            33|0|Iron platebody 5 bars
            33|1|Steel crossbow bolt 1 bar makes 10
            34|0|Steel sword 1 bar
            34|1|Steel dart tip (after Tourist Trap) 1 bar makes 10
            35|0|Steel scimitar 2 bars
            35|1|Steel arrowhead 1 bar makes 15
            36|0|Steel longsword 2 bars
            36|1|Steel studs 1 bar
            37|0|Steel full helm 2 bars
            37|1|Steel throwing knife 1 bar makes 5
            38|0|Steel square shield 2 bars
            39|0|Steel warhammer 3 bars
            40|0|Gold
            40|1|Stealing Creation - class 3 dagger
            41|0|Steel chainbody 3 bars
            42|0|Steel kiteshield 3 bars
            43|1|Steel claws (after Death Plateau) 2 bars
            44|0|Steel two-handed sword 3 bars
            46|0|Steel platelegs 3 bars
            48|0|Steel platebody 5 bars
            49|1|Bullseye lantern frame 1 bar
            50|0|Mithril dagger 1 bar
            50|1|Gold bowl (after starting Legends' Quest)
            51|0|Mithril hatchet 1 bar
            52|0|Mithril mace 1 bar
            53|0|Mithril medium helm 1 bar
            53|1|Mithril crossbow bolt 1 bar makes 10
            54|0|Mithril sword 1 bar
            54|1|Mithril nail 1 bar makes 15
            55|0|Mithril scimitar 2 bars
            55|1|Mithril arrowhead 1 bar makes 15
            56|0|Mithril longsword 2 bars
            56|1|Mithril crossbow limbs 1 bar
            57|0|Mithril full helm 2 bars
            57|1|Mithril throwing knife 1 bar makes 5
            58|0|Mithril square shield 2 bars
            59|0|Mithril warhammer 3 bars
            59|1|Mithril crossbow grapple tip 1 bar
            60|0|Mithril battleaxe 3 bars
            60|1|Dragon square shield
            61|0|Mithril chainbody 3 bars
            62|0|Mithril kiteshield 3 bars
            63|1|Mithril claws (after Death Plateau) 2 bars
            64|0|Mithril two-handed sword 3 bars
            66|0|Mithril platelegs 3 bars
            68|0|Mithril platebody 5 bars
            70|0|Adamant dagger 1 bar
            71|0|Adamant hatchet 1 bar
            72|0|Adamant mace 1 bar
            73|0|Adamant medium helm 1 bar
            73|1|Adamant crossbow bolt 1 bar makes 10
            74|0|Adamant sword 1 bar
            74|1|Adamant nail 1 bar makes 15
            75|0|Adamant scimitar 2 bars
            75|1|Adamant arrowhead 1 bar makes 15
            76|0|Adamant longsword 2 bars
            76|1|Adamant crossbow limbs 1 bar
            77|0|Adamant full helm 2 bars
            77|1|Member: Adamant throwing knives 1 bar makes 5
            78|0|Adamant square shield 2 bars
            79|0|Adamant warhammer 3 bars
            80|0|Adamant battleaxe 3 bars
            80|1|Godsword blade
            81|0|Adamant chainbody 3 bars
            82|0|Adamant kiteshield 3 bars
            83|1|Adamant claws (after Death Plateau) 2 bars
            84|0|Adamant two-handed sword 3 bars
            85|0|Rune dagger 1 bar
            85|1|Create arcane spirit shields (after Summer's End and with 90 Prayer)
            86|0|Rune hatchet 1 bar
            87|0|Rune mace 1 bar
            88|0|Rune medium helm 1 bar
            88|1|Rune crossbow bolt 1 bar makes 10
            89|0|Rune sword 1 bar
            89|1|Rune nails 1 bar makes 15
            90|0|Rune scimitar 2 bars
            90|1|Dragonfire shield
            91|0|Rune longsword 2 bars
            91|1|Rune crossbow limbs 1 bar
            92|0|Rune full helm 2 bars
            92|1|Repair dragon platebody
            93|0|Rune square shield 2 bars
            94|0|Rune warhammer 3 bars
            95|0|Rune battleaxe 3 bars
            96|0|Rune chainbody 3 bars
            97|0|Rune kiteshield 3 bars
            98|1|Rune claws (after Death Plateau) 2 bars
            99|0|Rune platelegs 3 bars
            99|1|Skill mastery
        """,
        15 to """
            5|0|Bait fishing
            5|1|Karambwanji - Net fishing
            10|0|Herring - Sea bait fishing
            15|0|Anchovie - Net fishing
            16|1|Big net fishing
            20|0|Fly fishing rod
            20|1|Stealing Creation - class 2 harpoon
            23|1|Cod - Big net fishing
            25|0|Pike - River bait fishing
            28|1|Slimy eel - River bait fishing
            30|0|Salmon - Fly-fishing
            33|1|Giant frogspawn - Net fishing
            35|0|Harpoon
            38|1|Cave eel - River bait fishing
            40|0|Lobster pot
            40|1|Volatile harpoon
            46|1|Bass - Big net fishing
            48|1|Heavy rod (with 15 Agility and 15 Strength)
            50|0|Swordfish - Harpoon fishing
            53|1|Lava eel - Bait fishing (oily fishing rod)
            55|1|Tuna (with 35 Strength)
            58|1|Leaping salmon (with 30 Strength and 30 Agility)
            60|1|Stealing Creation - class 4 harpoon
            62|1|Monkfish - Net fishing
            65|0|Swordfish gloves
            65|1|Karambwan - Vessel fishing
            68|1|Fishing Guild
            70|1|Swordfish (with 50 Strength)
            76|1|Shark - Harpoon fishing
            79|1|Sea turtle - Fishing Trawler
            80|1|Stealing Creation - class 5 harpoon
            81|1|Manta ray - Fishing Trawler
            85|1|Cavefish - cave bait fishing
            90|1|Shark gloves
            96|1|Shark (with 76 Strength)
            99|1|Skill mastery
        """,
        16 to """
            4|1|Chocolate milk
            5|0|Herring
            6|1|Fruit Blast
            7|1|Baked potato
            8|1|Pineapple punch
            9|1|Spicy sauce (topping ingredient)
            10|0|Redberry pie
            10|1|Mackerel
            11|1|Roasted bird meat
            12|1|Thin snail
            13|1|Scrambled egg (topping ingredient)
            14|1|Worm crunchies
            15|0|Trout
            16|1|Spider
            17|1|Lean snail
            18|1|Cod
            19|1|Dwarven Stout 4 Hammerstone hops
            20|0|Pike
            20|1|Nettle tea
            21|1|Cream
            22|1|Fat snail
            23|1|Scrambled egg and tomato (topping)
            24|1|Asgarnian Ale 4 Asgarnian hops
            25|0|Stew
            25|1|Fruit batta
            26|1|Toad batta
            27|1|Worm batta
            28|1|Slimy eel
            29|1|Mud pie
            30|0|Tuna
            30|1|Worm hole
            31|1|Fishcake
            32|0|Chefs' Guild
            32|1|Drunk Dragon
            33|1|Chocolate Saturday
            34|1|Garden pie
            35|0|Wine
            35|1|Rainbow fish
            37|1|Blurberry Special
            38|1|Butter
            39|1|Dragon Bitter 4 Krandorian hops
            40|0|Cake
            40|1|Tangled toads' legs
            41|1|Jubbly
            42|1|Chocolate bomb
            43|1|Bass
            44|1|Moonlight Mead 4 Bittercap mushrooms
            45|0|Swordfish
            46|1|Fried mushroom (topping ingredient)
            47|1|Fish pie
            48|1|Cheese
            49|1|Axeman's folly 1 Oak root
            50|0|Chocolate cake
            50|1|Oomlie wrap
            51|1|Baked potato with egg and tomato
            53|1|Lava eel
            54|1|Chef's Delight 4 Portions of chocolate dust
            55|0|Anchovy pizza
            57|1|Fried mushroom and onion (topping)
            58|1|Pitta bread
            59|1|Slayer's Respite 4 Wildblood hops
            60|1|Curry
            62|1|Monkfish
            64|1|Baked potato with mushroom and onion
            65|1|Pineapple pizza
            67|1|Tuna and sweetcorn (topping)
            68|1|Baked potato with tuna and sweetcorn
            70|1|Admiral pie
            80|1|Shark
            82|1|Sea turtle
            85|1|Wild pie
            88|1|Cavefish
            91|1|Manta ray
            93|1|Rocktail
            95|1|Summer pie
            99|1|Skill mastery
        """,
        17 to """
            4|1|Candle lantern
            5|1|Pyre logs
            11|1|Wood (with 11 Crafting)
            12|1|Oil lamp
            15|0|Oak logs
            15|1|Burn evil oak tree
            20|1|Iron spit
            21|1|Achey tree
            25|1|Oak (with 25 Crafting)
            26|1|Oil lantern
            30|0|Willow logs
            30|1|Burn evil willow tree
            33|1|Harpie bug lantern (not a light source)
            35|1|Oak
            40|1|Teak pyre logs
            42|1|Arctic pine logs
            43|1|Beacon near the River Salve
            45|0|Maple logs
            45|1|Burn evil maple tree
            47|1|Arctic pine pyre logs
            48|1|Beacon near the Jolly Boar
            49|1|Emerald lantern
            50|1|Willow
            52|1|Replace Dorgeshuun light orb
            53|1|Beacon north of Varrock Castle
            55|1|Teak
            58|1|Eucalyptus logs
            59|1|Beacon near the Grand Exchange
            60|0|Yew logs
            60|1|Burn evil yew tree
            61|1|Chaos dwarf hand cannon (after Forgiveness of a Chaos Dwarf and with 75 Ranged)
            62|1|Arctic pine
            63|1|Eucalyptus pyre logs
            65|1|Maple
            68|1|Eucalyptus (with 68 Crafting)
            70|1|Mahogany
            72|1|Beacon near Goblin Village (after Land of the Goblins)
            75|1|Magic logs
            76|1|Beacon near Burthorpe (with 56 Smithing)
            78|1|Eucalyptus
            79|1|Flame Gloves (after All Fired Up)
            80|1|Yew
            83|1|Beacon near the Trollheim shortcut (with 64 Agility)
            85|1|Burn elder evil tree
            87|1|Beacon near the entrance to the God Wars Dungeon (with 60 Crafting)
            89|1|Beacon near small temple in the Wilderness (with 70 Smithing or 59 Construction)
            92|1|Beacon on the Frozen Waste Plateau
            95|1|Magic
            99|1|Skill mastery
        """,
        18 to """
            6|0|Steel hatchet
            10|1|Light jungle (after Jungle Potion)
            12|1|Log canoe
            15|0|Oak tree
            15|1|Chop evil oak tree
            20|1|Stealing Creation - class 2 hatchet
            21|0|Mithril hatchet
            27|1|Dugout canoe
            30|0|Willow tree
            30|1|Chop evil willow tree
            31|0|Adamant hatchet
            35|1|Teak tree (after Jungle Potion)
            37|1|Cursed willow tree roots (after starting Summer's End)
            40|1|Volatile hatchet
            41|0|Rune hatchet
            42|1|Stable dugout canoe
            44|1|Lumberjack clothing
            45|1|Maple tree
            50|1|Mahogany tree (after Jungle Potion)
            54|1|Arctic pine tree
            57|1|Waka canoe
            58|1|Eucalyptus tree
            60|0|Yew tree
            60|1|Chop evil yew tree
            61|1|Dragon hatchet
            68|1|Choking ivy
            75|1|Magic tree
            80|1|Sawmill training
            82|1|Cursed magic tree (after Spirit of Summer)
            85|1|Chop elder evil tree
            99|1|Skill mastery
        """,
        19 to """
            5|1|Shortbow
            7|1|Bronze 'brutal' arrow (after starting Zogre Flesh Eaters)
            9|1|Bronze bolt
            10|1|Longbow
            11|1|Opal-tipped bronze bolt
            15|1|Iron arrow
            18|1|Iron 'brutal' arrow (after starting Zogre Flesh Eaters)
            20|1|Oak shortbow
            22|1|Iron dart
            24|1|Blurite bolt (after The Knight's Sword)
            25|1|Oak longbow
            26|1|Jade-tipped blurite bolt (after The Knight's Sword)
            30|1|Steel arrow
            32|1|Kebbit-tipped hunting bolt
            33|1|Steel 'brutal' arrow (after starting Zogre Flesh Eaters)
            35|1|Willow shortbow
            37|1|Steel dart
            38|1|Black 'brutal' arrow (after starting Zogre Flesh Eaters)
            39|1|Iron bolt
            40|1|Willow longbow
            41|1|Pearl-tipped iron bolt
            42|1|Long kebbit-tipped hunting bolt
            43|1|Silver bolt
            45|1|Mithril arrow
            46|1|Steel bolt
            48|1|Red topaz-tipped steel bolt
            49|1|Mithril 'brutal' arrow (after starting Zogre Flesh Eaters)
            50|1|Maple shortbow
            51|1|Barbed bolts
            52|1|Mithril dart
            53|1|Phoenix lair - cedar weaving ribbon
            54|1|Mithril bolt
            55|1|Maple longbow
            56|1|Sapphire-tipped mithril bolt
            58|1|Emerald-tipped mithril bolt
            59|1|Mithril grapple-tipped bolt
            60|1|Adamant arrow
            61|1|Adamantite bolt
            62|1|Adamant 'brutal' arrow (after starting Zogre Flesh Eaters)
            63|1|Ruby-tipped adamantite bolt
            65|1|Yew shortbow
            67|1|Adamant dart
            69|1|Runite bolt
            70|1|Yew longbow
            71|1|Dragonstone-tipped runite bolt
            73|1|Onyx-tipped runite bolt
            75|1|Rune arrow
            77|1|Rune 'brutal' arrow (after starting Zogre Flesh Eaters)
            80|1|Magic shortbow
            81|1|Rune dart
            85|1|Magic longbow
            90|1|Dragon arrow
            95|1|Dragon dart
            99|1|Skill mastery
        """,
        20 to """
            5|1|Crawling hand
            7|1|Cave bug
            10|1|Face mask
            15|1|Banshee
            17|1|Cave slime
            20|1|Rockslug
            22|1|Desert lizard
            25|1|Cockatrice
            30|1|Pyrefiend
            32|1|Mogre
            33|1|Harpie bug swarm
            35|1|Wall beast
            37|1|Killerwatt
            39|1|Molanisk
            40|1|Basilisk
            42|1|Fever spider
            45|1|Infernal mage
            47|1|Brine rat
            50|1|Bloodveld
            51|1|Phoenix (after In Pyre Need)
            52|1|Jelly
            55|1|Turoth
            56|1|Crystal chime
            57|1|Fungicide spray
            58|1|Cave horror
            59|1|Wild jade vine (after Back to My Roots)
            60|1|Nose peg
            63|1|Spiritual ranger
            65|1|Dust devil
            68|1|Spiritual warrior
            70|1|Kurask
            72|1|Skeletal wyvern
            75|1|Gargoyle
            78|1|Aquanite
            80|1|Nechryael
            83|1|Spiritual mage
            85|1|Abyssal demon
            90|1|Dark beast
            99|1|Skill mastery
        """,
        21 to """
            2|1|Marigold Protects onions, tomatoes and potatoes from disease
            3|1|Barley
            4|1|Hammerstone hop
            5|1|Onion
            7|1|Cabbage
            8|1|Asgarnian hop
            9|1|Guam
            10|1|Redberry bush
            11|1|Rosemary Protects cabbages from disease
            12|1|Tomato
            13|1|Jute plant
            14|1|Marrentill
            15|1|Oak tree
            16|1|Yanillian hop
            19|1|Tarromin
            20|1|Sweetcorn
            21|1|Krandorian hop
            22|1|Cadavaberry bush
            23|1|Able to make and place a scarecrow
            24|1|Nasturtium Protects watermelons from disease
            25|1|Woad
            26|1|Limpwurt
            27|1|Apple tree
            28|1|Wildblood hop
            29|1|Goutweed (after Eadgar's Ruse)
            30|1|Willow tree
            31|1|Strawberry
            32|1|Ranarr
            33|1|Banana tree
            36|1|Spirit weed
            37|1|Nurture evil magic tree saplings
            38|1|Toadflax
            39|1|Orange tree
            42|1|Curry tree
            44|1|Irit
            45|1|Maple tree
            46|1|Wergali
            47|1|Watermelon
            48|1|Jangerberry bush
            50|1|Avantoe
            51|1|Pineapple plant
            52|1|White lily Protects all neighbouring fruit and vegetables from disease
            53|1|Bittercap mushroom
            55|1|Cactus
            56|1|Kwuarm
            57|1|Papaya tree
            59|1|White berry bush
            60|1|Yew tree
            62|1|Snapdragon
            63|1|Belladonna
            67|1|Cadantine
            68|1|Palm tree
            70|1|Poison ivy bush
            72|1|Calquat tree
            73|1|Lantadyme
            75|1|Magic tree
            79|1|Dwarf weed
            83|1|Spirit tree (only 1 planted at a time)
            85|1|Torstol
            99|1|Skill mastery
        """,
        22 to """
            2|1|Brown rug
            3|1|Clay fireplace
            4|1|Wooden bookcase
            5|1|Tree
            6|1|Wooden shelves 1
            7|1|Beer barrel
            8|1|Wooden chair
            9|1|Wooden larder
            10|1|Pond
            11|1|Firepit with hook
            12|1|Cider barrel
            13|1|Rug
            14|1|Rocking chair
            15|1|Workshop
            16|1|Pluming stand
            17|1|Wooden workbench
            18|1|Curtains
            19|1|Oak chair
            20|1|Rick
            21|1|Wooden shaving stand
            22|1|Oak dining table
            23|1|Wooden shelves 3
            24|1|Small oven
            25|1|Maid
            26|1|Oak armchair
            27|1|Pump and tub
            28|1|Suit of armour
            29|1|Large oven
            30|1|Cook
            31|1|Carved oak dining table
            32|1|Combat room
            33|1|Oak larder
            34|1|Steel range
            35|1|Whetstone
            36|1|Mounted bass
            37|1|Menagerie
            38|1|Small map
            39|1|Jester game
            40|1|Study
            41|1|Globe
            42|1|Fancy range
            43|1|Teak larder
            44|1|Tool store 4
            45|1|Chapel
            46|1|Teak dresser
            47|1|Sink
            48|1|Teak staircase
            49|1|Wooden torches
            50|1|Teak altar
            51|1|Combat ring
            52|1|Teak pet house
            53|1|Steel candlesticks
            54|1|Dartboard
            55|1|Teak clock
            56|1|Thorny hedge
            57|1|Medium balance
            58|1|Medium map
            59|1|Lunar globe
            60|1|Yew tree
            61|1|Oak incense burners
            62|1|Maximum rooms: 25
            63|1|Stone wall
            64|1|Teak telescope
            65|1|Gazebo
            66|1|Rosemary
            67|1|Teak throne
            68|1|Oak lever
            69|1|Chapel organ
            70|1|Dungeon
            71|1|Marigolds
            72|1|Spike trap
            74|1|Guard dog
            75|1|Demon
            76|1|Roses
            77|1|Armillary sphere
            78|1|Large map
            79|1|Marble wall
            80|1|Spiked cage
            81|1|Balance beam
            82|1|Baby red dragon
            83|1|Rocnar
            84|1|Marble trap
            85|1|Tok-Xil
            86|1|Huge spider
            87|1|Gilded mahogany wardrobe
            88|1|Teleport trap
            89|1|Greater magic cage
            90|1|Dagannoth
            91|1|Magic dungeon treasure chest
            92|1|Natural pet house
            94|1|Hellhound
            95|1|Large orrery
            96|1|Marble wardrobe
            97|1|Marble spiral staircase
            99|1|Skill mastery
        """,
        23 to """
            3|1|Common kebbit (woodland)
            4|1|Feldip weasel fur clothing (jungle)
            5|1|Golden warbler (desert)
            7|1|Feldip weasel (jungle)
            9|1|Copper longtail (woodland)
            10|1|Desert devil fur clothing (desert)
            11|1|Cerulean twitch (polar)
            13|1|Desert devil (desert)
            15|1|Butterfly netting
            17|1|Baby impling
            19|1|Tropical wagtail (jungle)
            20|1|Lay up to 2 traps at a time
            22|1|Young impling
            23|1|Set a deadfall trap (limit of 1)
            24|1|Lucky rabbit's foot
            25|1|Sapphire glacialis butterfly (polar)
            27|1|Set a box trap
            28|1|Gourmet impling
            29|1|Set a net trap
            31|1|Set a pitfall trap
            33|1|Barb-tailed kebbit (jungle) Preferred bait: Raw rainbow fish
            35|1|Snowy knight butterfly (polar)
            36|1|Earth impling
            37|1|Prickly kebbit (northern woodland) Preferred bait: Barley
            38|1|Graahk-hide clothing
            39|1|Use smoke to mask the scent on a trap
            40|1|Spotted capes
            41|1|Horned graahk (Karamja)
            42|1|Essence impling
            43|1|Spotted kebbit (woodland)
            45|1|Black warlock butterfly (jungle)
            47|1|Orange salamander (desert) Preferred bait: Marrentill tar
            49|1|Razor-backed kebbit (woodland)
            50|1|Eclectic impling
            51|1|Sabre-toothed kebbit (polar) Preferred bait: Raw meat
            52|1|Kyatt fur clothing
            53|1|Chinchompa (woodland) Preferred bait: Spicy chopped tomatoes
            54|1|Gloves of silence
            55|1|Sabre-toothed kyatt (polar)
            56|1|Penguin (polar) (after Hunt for Red Raktuber) Preferred bait: Raw cod
            57|1|Dark kebbit (woodland)
            58|1|Nature impling
            59|1|Red salamander (lava) Preferred bait: Tarromin tar
            60|1|Lay up to 4 traps at a time
            63|1|Red chinchompa (jungle) Preferred bait: Spicy minced meat
            65|1|Magpie impling
            66|1|Spottier capes
            67|1|Black salamander (lava) Preferred bait: Harralander tar
            69|1|Dashing kebbit (woodland)
            71|1|Magical imp box
            74|1|Ninja impling
            76|1|Pirate impling (after Rocking Out)
            77|1|Grenwall (Isafdar) Required bait: Raw pawya meat
            80|1|Lay up to 5 traps at a time
            83|1|Dragon impling
            99|1|Skill mastery
        """,
        24 to """
            4|1|Bulldog
            10|1|Gecko
            13|1|Slime Spray
            16|1|Stony Shell
            17|1|Pester
            18|1|Electric Lash
            19|1|Venom Shot
            20|1|Stealing Creation - class 2 clay being - Strength XP
            22|1|Fireball Assault
            23|1|Cheese Feast
            25|1|Sandstorm
            28|1|Generate Compost
            29|1|Explode
            30|1|Penguin
            31|1|Vampire Touch
            32|1|Insane Ferocity
            33|1|Multichop
            34|1|Call to Arms
            35|1|Fremennik helm (after Fremennik Trials with 45 Defence)
            36|1|Bronze Bull Rush
            40|1|Unburden
            41|1|Herbcall
            42|1|Evil Flames
            43|1|Petrifying Gaze
            45|1|Helm of Neitiznot (after Fremennik Isles)
            46|1|Immense Heat
            47|1|Thieving Fingers
            49|1|Blood Drain
            50|1|Raven
            52|1|Tireless Run
            54|1|Abyssal Drain
            55|1|Dissolve
            56|1|Fish Rain
            57|1|Goad
            58|1|Doomsphere Device
            60|1|Squirrel
            61|1|Dust Cloud
            62|1|Abyssal Stealth
            63|1|Ophidian Incubation
            64|1|Poisonous Blast
            66|1|Toad Bark
            67|1|Testudo
            68|1|Swallow Whole
            69|1|Fruitfall
            70|1|Famine
            71|1|Arctic Blast
            72|1|Rise from the Ashes (after In Pyre Need)
            73|1|Volcanic Strength
            74|1|Crushing Claw
            75|1|Mantis Strike
            76|1|Inferno
            77|1|Deadly Claw
            78|1|Acorn Missile
            79|1|Titan's Constitution
            80|1|Raccoon
            83|1|Spike Shot
            85|1|Vulture
            86|1|Rune Bull Rush
            88|1|Healing Aura
            89|1|Boil
            90|1|Chameleon
            92|1|Magic Focus
            93|1|Essence Shipment
            95|1|Monkey
            96|1|Winter Storage
            99|1|Dragon
        """,
    ).mapValues { (_, entries) ->
        entries.lineSequence().map(String::trim).filter(String::isNotEmpty).map { line ->
            val parts = line.split('|', limit = 3)
            Unlock(parts[0].toInt(), parts[1] == "1", parts[2])
        }.toList()
    }

    fun forSkill(configId: Int, members: Boolean): List<Unlock> =
        bySkill[configId].orEmpty().filter { members || !it.members }
}
