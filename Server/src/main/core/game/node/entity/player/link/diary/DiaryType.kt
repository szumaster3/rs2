package core.game.node.entity.player.link.diary

import content.data.items.LampItem
import core.cache.def.impl.DataMap
import core.game.diary.DiaryLevel
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs
import java.util.*

/**
 * @author afaroutdude
 */
enum class DiaryType(
    val displayName: String,
    private val clientDiaryIndex: Int,
    val levelNames: Array<String>,
    val achievements: Array<Array<String>>,
    val rewards: Array<Array<Item>>,
    val info: String,
    val npcs: IntArray
) {
    KARAMJA(
        "Karamja",
        0,
        arrayOf("Easy", "Medium", "Hard"),
        arrayOf(
            arrayOf(
                "Pick 5 bananas from the plantation located east of the<br><br>volcano.",
                "Use the rope swing to travel to the small island<br><br>north-west of Karamja, where the Moss Giants are.<br><br>Requires level 10 Agility.",
                "Mine some gold from the rocks on the north-west peninsula<br><br>of Karamja.<br><br>Use the gold rocks in north Brimhaven, not those near the<br><br>dungeon.",
                "Travel to Port Sarim via the dock, east of Musa Point.",
                "Travel to Ardougne via the port near Brimhaven.",
                "Explore Cairn Island to the west of Karamja.<br><br>Fairy ring CKR is nearby.",
                "Use the Fishing spots north of the banana plantation.<br><br>Requires level 5 Fishing.",
                "Collect 5 seaweed from anywhere on Karamja.",
                "Attempt the TzHaar Fight Pits or Fight Cave.",
                "Kill a Jogre in the Pothole dungeon."
            ),
            arrayOf(
                "Claim a ticket from the Agility arena in Brimhaven.<br><br>Claim a ticket from the active pillar in the arena.",
                "Discover hidden wall in the dungeon below the volcano.",
                "Visit the Isle of Crandor via the dungeon below the<br><br>volcano.",
                "Use Vigroy and Hajedy's cart service.",
                "Earn 100% favour in the village of Tai Bwo Wannai<br><br>Cleanup.<br><br>Requires level 10 Woodcutting.",
                "Cook a spider on stick.<br><br>Requires level 16 Cooking.",
                "Charter the Lady of the Waves from Cairn Isle to Port<br><br>Khazard.",
                "Cut a log from a teak tree.<br><br>Cut the tree in the Tai Bwo Wannai village area.",
                "Cut a log from a mahogany tree.<br><br>Cut the tree in the Tai Bwo Wannai village area.",
                "Catch a karambwan.<br><br>Requires level 65 Fishing.",
                "Exchange gems, a gout tuber, trading sticks for a machete<br><br>(talk to Safta Doc in anvil house in Tai Bwo Wannai).",
                "Use the gnome glider to travel to Karamja.",
                "Grow a healthy fruit tree in the patch near Brimhaven.<br><br>Requires level 27 Farming.",
                "Trap a Horned Graahk.<br><br>Requires level 41 Hunter.",
                "Chop the vines to gain deeper access to Brimhaven<br><br>Dungeon.<br><br>Requires level 10 Woodcutting.",
                "Cross the lava using the stepping stones within Brimhaven<br><br>Dungeon.<br><br>Requires level 12 Agility.",
                "Climb the stairs within Brimhaven Dungeon. They're in the<br><br>north, and lead up to Greater Demons.",
                "Charter a ship from the shipyard in the far east of<br><br>Karamja (Southern-most dock).",
                "Mine a red topaz from a gem rock (can be mined from Tai<br><br>Bwo Wannai Cleanup as well as the Shilo Village gem<br><br>mine).<br><br>Requires level 40 Mining."
            ),
            arrayOf(
                "Become the Champion of the Fight Pits.",
                "Successfully kill a Ket-Zek in the Fight Caves.<br><br>High combat and Prayer levels are recommended.",
                "Eat an oomlie wrap.",
                "Craft some nature runes.<br><br>Requires level 44 Runecrafting.",
                "Cook a karambwan thoroughly.<br><br>Requires level 30 Cooking.",
                "Kill a deathwing in the dungeon (south west of shilo)<br><br>under the Kharazi Jungle (south of the door in Shaman's<br><br>Cave).",
                "Use the crossbow shortcut south of the volcano.",
                "Collect 5 palm leaves (south of Shilo near oomlie).<br><br>Requires level 15 Woodcutting.",
                "Be assigned a Slayer task by Duradel (or his replacement<br><br>Lapalok if you have completed While Guthix Sleeps) in<br><br>Shilo Village.",
                "Kill a metal dragon in Brimhaven Dungeon."
            )
        ),
        arrayOf(
            arrayOf(Item(Items.KARAMJA_GLOVES_1_11136), Item(LampItem.KARAMJA_ACHIEVEMENT_EASY.item)),
            arrayOf(Item(Items.KARAMJA_GLOVES_2_11138), Item(LampItem.KARAMJA_ACHIEVEMENT_MEDIUM.item)),
            arrayOf(Item(Items.KARAMJA_GLOVES_3_11140), Item(LampItem.KARAMJA_ACHIEVEMENT_HARD.item))
        ),
        "To start marking off tasks in your journal, speak to Pirate<br><br>Jackie the Fruit in Brimhaven, Kaleb Paramay in Shilo<br><br>Village or one of the Jungle Foresters north of the<br><br>Kharazi Jungle.",
        intArrayOf(NPCs.PIRATE_JACKIE_THE_FRUIT_1055, NPCs.KALEB_PARAMAYA_512, NPCs.JUNGLEFORESTER_M_401)

    ),
    VARROCK(
        "Varrock",
        1,
        arrayOf("Easy", "Medium", "Hard"),
        arrayOf(
            arrayOf(
                "Have Thessalia show you what outfits you can wear.",
                "Have Aubury teleport you to the essence mine.",
                "Mine some iron ore in the Mining spot, south-east of<br><br>Varrock.<br><br>Requires level 15 Mining and a usable Pickaxe.",
                "Make a plank at the sawmill.<br><br>Requires 1 log and 100 coins.",
                "Enter the second level of the Stronghold of Security.",
                "Jump over the fence, south of Varrock.<br><br>Requires level 13 Agility.",
                "Chop down a dying tree in the Lumber Yard.<br><br>Requires a usable Hatchet.",
                "Buy a copy of the Varrock Herald.<br><br>Requires 50 coins.",
                "Give a stray dog a bone.<br><br>Requires Bones.",
                "Make a bowl on the pottery wheel then fire it in the<br><br>pottery oven, all in the Barbarian Village.<br><br>Requires level 8 Crafting; bring soft clay.",
                "Enter Edgeville Dungeon using the entrance to the south<br><br>of Edgeville.",
                "Move your player-owned house portal to a different<br><br>location using the Varrock estate agent.",
                "Speak to Haig Halen after obtaining at least 50 kudos.<br><br>Speak to the curator in the Varrock Museum.",
                "Enter the Earth Altar using an earth tiara or talisman.",
                "Have Elsie tell you a story.<br><br>Requires a cup of tea to give to Elsie.",
                "Mine some limestone near Paterdomus, the temple to the<br><br>east of Varrock.<br><br>Requires level 10 Mining and usable pickaxe.",
                "Catch a trout in the river to the east of Barbarian<br><br>Village.<br><br>Requires level 20 Fishing bring fly fishing rod and<br><br>feathers.",
                "Venture through the cobwebbed corridor in Varrock Sewers.",
                "Find the highest point in Varrock.<br><br>Try the guard towers of Varrock Palace."
            ),
            arrayOf(
                "Have the Apothecary in Varrock make you a Strength<br><br>potion.<br><br>Requires Limpwurt root, Red spider eggs, and 5 coins.",
                "Enter the Champions' Guild.<br><br>Requires 33 Quest Points.",
                "Take the Dagon'Hai shortcut to the chaos portal.<br><br>Bring a chaos talisman or chaos tiara.",
                "Get a full complement of rats on your rat pole.",
                "Escape from the spider lair in Varrock Sewers with some<br><br>red spider eggs.",
                "Use the spirit tree north-east of the Grand Exchange.",
                "Perform the four emotes from the Stronghold of Security.<br><br>Perform Idea, Stomp, Flap and Slap Head.",
                "Select a colour for a new kitten.",
                "Use the shortcut under the wall, north-west of the Grand<br><br>Exchange.<br><br>Requires level 21 Agility.",
                "Enter the A Soul's Bane rift.<br><br>Requires a rope.",
                "Teleport to the Digsite using a Digsite pendant.",
                "Craft an earth tiara on the Earth Altar.<br><br>Requires a blank tiara and an earth talisman.",
                "Pickpocket a guard in the Varrock Palace courtyard.<br><br>Requires level 40 Thieving.",
                "Use the Teleport to Varrock spell.<br><br>Requires a law rune, fire rune, 3 air runes Level 25<br><br>Magic.",
                "Get a Slayer task from Vannaka in Edgeville Dungeon.",
                "Buy twenty mahogany planks from the Sawmill Operator in<br><br>one transaction.",
                "Pick a fruit from the White Tree.",
                "Use the hot air balloon to travel from Varrock to<br><br>somewhere else.",
                "Get a Cat training medal from Gertrude.<br><br>Requires 100 rats caught by your pet cat.",
                "Dial to the fairy ring west of Varrock code: (D-K-R).<br><br>Requires a Dramen/Lunar staff.",
                "Browse through Oziach's Armour Shop in Varrock."
            ),
            arrayOf(
                "Pick poison ivy from your bush Farming patch in Varrock<br><br>(west of Champions' Guild).",
                "Use the pipe shortcut in Varrock Sewers, near the moss<br><br>giants.<br><br>Requires level 51 Agility.",
                "Trade furs with the Fancy Dress Seller for a spottier<br><br>cape (located south-east of the eastern Varrock bank).",
                "Smith an adamantite medium helm on the south-east anvil<br><br>in Varrock, next to Aubury's Rune Shop.",
                "Speak to Orlando Smith when you have achieved 153 kudos.",
                "Talk to Romily Weaklax and give him a wild pie.",
                "Craft an air battlestaff.",
                "Give your player-owned house a fancy stone or tropical<br><br>wood finish at the Varrock estate agent's.",
                "Make a Varrock teleport tablet on a mahogany lectern.",
                "Obtain a new set of Family Crest gauntlets from<br><br>Dimintheis.",
                "Make a waka canoe near Edgeville.<br><br>Requires level 57 Woodcutting and an axe.",
                "Use the Home Teleport spell in the Ancient Magicks<br><br>spellbook to teleport to Edgeville.",
                "Use the skull sceptre to teleport to Barbarian Village.<br><br>Requires Skull sceptre."
            )
        ),
        arrayOf(
            arrayOf(Item(Items.VARROCK_ARMOUR_1_11756), Item(LampItem.VARROCK_ACHIEVEMENT_EASY.item)),
            arrayOf(Item(Items.VARROCK_ARMOUR_2_11757), Item(LampItem.VARROCK_ACHIEVEMENT_MEDIUM.item)),
            arrayOf(Item(Items.VARROCK_ARMOUR_3_11758), Item(LampItem.VARROCK_ACHIEVEMENT_HARD.item))
        ),
        "To start marking off tasks in your journal, speak to<br><br>Rat Burgiss south of the city, Reldo in the palace<br><br>library, or Vannaka in the sewers.",
        intArrayOf(NPCs.SUROK_RAT_5833, NPCs.RELDO_WITHBOOK_2660, NPCs.VANNAKA_1597)

    ),
    LUMBRIDGE(
        "Lumbridge",
        2,
        arrayOf("Beginner", "Easy", "Medium"),
        arrayOf(
            arrayOf(
                "Climb to the highest point in Lumbridge (Climb the ladder<br><br>near the bank).",
                "Raise the flag on the roof of the Lumbridge Bank.",
                "Speak to the Duke of Lumbridge.",
                "Speak with the Doomsayer about the Warning System.",
                "Pass through the Al Kharid gate (10 coins needed if the<br><br>Prince Ali Rescue quest is not completed).",
                "Mine some clay in the Mining patch north of the<br><br>Champions' Guild (The patch is in south-west Varrock).",
                "Make some soft clay in the Draynor Village potter's house<br><br>(Use a container of water with mined clay. You must do<br><br>this inside of the potter's house).",
                "Make a pot on the potter's wheel in the Draynor Village<br><br>potter's house (It is located in the northern part of the<br><br>village).",
                "Fire a pot in the kiln in the Draynor Village potter's<br><br>house (It is located across the room from the potter's<br><br>wheel).",
                "Enter the courtyard of the spooky mansion in Draynor<br><br>Village (The courtyard is edged near Veronica).",
                "Visit the Draynor Village market.",
                "Find out about the Rules of Conduct from the Draynor Town<br><br>Crier (Players should talk to him).",
                "Climb to the top of the Wizards' Tower (This is the level<br><br>where the demon is caged).",
                "Mine some copper in the Mining spot to the south-east of<br><br>Lumbridge Swamp.",
                "Catch some shrimp in the Fishing spot to the east of<br><br>Lumbridge Swamp.",
                "Sell a raw shrimp to the fishing shop (The fishing shop<br><br>is located north-west of Lumbridge Castle).",
                "Look through Father Aereck's selection of gravestones<br><br>(Players need to talk to him).",
                "Play the organ in the Lumbridge Church.",
                "Ring the bell in the Lumbridge Church (The bell is<br><br>located at the topmost floor).",
                "Talk to the Lumbridge Guide.",
                "Browse the Lumbridge General Store.",
                "Visit Fred the Farmer's chicken and sheep farm (Players<br><br>should go into Fred's hut).",
                "Grind some flour in the windmill north of Lumbridge."
            ),
            arrayOf(
                "Mine some iron ore from the Al Kharid Mining spot.",
                "Obtain a cowhide from a cow in the field north-east of<br><br>Lumbridge (Players can just kill a cow).",
                "Have Ellis tan your cow-hide to make soft leather at his<br><br>shop in Al Kharid (1 coin is needed).",
                "Craft a pair of soft leather gloves (Needle and thread is<br><br>needed).",
                "Catch a pike in the river to the east of Lumbridge Castle<br><br>(Pike is caught by Bait fishing).",
                "Smelt a steel bar in the Lumbridge furnace.",
                "Search the shed in Lumbridge Swamp (The hut used to enter<br><br>Zanaris, members should not equip the Lunar staff or<br><br>Dramen staff).",
                "Kill a giant rat in Lumbridge Swamp.",
                "Cut down a dead tree in Lumbridge Swamp.",
                "Light a campfire from normal logs in Lumbridge Swamp.",
                "Cook some rat meat on a campfire in Lumbridge Swamp (The<br><br>task is completed even if the meat is burnt).",
                "Craft a water rune at the Water Altar.",
                "Get a replacement Ghostspeak Amulet from Father Urhney<br><br>(If players own the amulet(s), they are required to drop<br><br>them before talking to Urhney).",
                "Taunt the demon at the top of the Wizards' Tower (By<br><br>choosing the option from the cage).",
                "Have Sedridor teleport you to the Essence Mine.",
                "Access the bank in Draynor Village.",
                "Have the Wise Old Man check your bank for unnecessary<br><br>quest-related items (Empty your bank from any quest items<br><br>you want to keep, e.g. Silverlight, Blurite sword).",
                "Discover what the Wise Old Man is watching through his<br><br>telescope (The telescope is on the upper floor).",
                "Defeat a zombie in the sewers under the jail."
            ),
            arrayOf(
                "Smith a steel longsword on the anvil in the jailhouse<br><br>sewers.",
                "Get Beefy Bill to bank some flour, cowhide or raw beef<br><br>for you.<br><br>Use a pot of flour, cowhide or raw beef.",
                "Use the teleport Lumbridge spell (Not the Home Teleport<br><br>spell).",
                "Light a willow log fire on top of the Lumbridge Castle<br><br>gatehouse.",
                "Cook a lobster on the range in Lumbridge Castle kitchen.",
                "Try to obtain an Anti-dragonbreath shield from Duke<br><br>Horacio (There is no need to drop the shield if you<br><br>already have one).",
                "Cut a willow tree, east of Lumbridge Castle (Managing to<br><br>get a bird's nest also works).",
                "Smelt a silver bar in the Lumbridge furnace.",
                "Craft a holy symbol in the Lumbridge furnace.",
                "Catch a salmon in the river to the east of Lumbridge<br><br>castle (Salmon is caught by Fly fishing).",
                "Mine some silver from the mining spot north of Al Kharid.",
                "Mine some coal in the mining spot south-west of Lumbridge<br><br>swamp."
            )
        ),
        arrayOf(
            arrayOf(Item(Items.EXPLORERS_RING_1_13560), Item(LampItem.LUMBRIDGE_ACHIEVEMENT_BEGINNER.item)),
            arrayOf(Item(Items.EXPLORERS_RING_2_13561), Item(LampItem.LUMBRIDGE_ACHIEVEMENT_EASY.item)),
            arrayOf(Item(Items.EXPLORERS_RING_3_13562), Item(LampItem.LUMBRIDGE_ACHIEVEMENT_MEDIUM.item))
        ),
        "To start marking off tasks in your journal, speak to<br><br>Explorer Jack near the Lumbridge General Store, Bob<br><br>in his axe store or Ned in his house in Draynor Village.",
        intArrayOf(NPCs.ATLUM_EXPLORER_JACK_7969, NPCs.BOB_519, NPCs.NED_743)

    ),
    FALADOR(
        "Falador",
        4,
        arrayOf("Easy", "Medium", "Hard"),
        arrayOf(
            arrayOf(
                "Buy a Farming amulet from Sarah on the farm north of Port<br><br>Sarim.<br><br>Sarah is found in the house south west of the cabbage<br><br>patch, not around the farming patches.",
                "Buy a stat-boosting beer from a waitress in the Rising<br><br>Sun tavern.",
                "Buy a black chainbody from Wayne's Chains, and try it on<br><br>in the shop.<br><br>Buy from Wayne's stock, south-west corner of Falador.",
                "Climb to the top of the White Knights' Castle.",
                "Discover your family crest from Sir Renitee.",
                "Enter the mole's lair under Falador Park.",
                "Feed Ridgeley, the hairdresser's pet.",
                "Fill a bucket from the pump north of the west Falador<br><br>bank.<br><br>The pump is between the hairdresser and the mace store.",
                "Heal an elemental wizard by casting an appropriate<br><br>elemental spell on him (Air, Water, Earth, Fire).<br><br>Cast fire spell on fire wizard and so on.",
                "Kill a duck in Falador Park.",
                "Kill a highwayman on the road south of Falador.",
                "Make a mind tiara.<br><br>Use a mind talisman and a blank tiara.",
                "Talk to Party Pete.<br><br>Find Party Pete in the Falador Party Room.",
                "Recharge your Prayer points at the altar south-west of<br><br>Port Sarim.<br><br>Near Mudskipper Point.",
                "Take the boat to Entrana."
            ),
            arrayOf(
                "Craft a Fruit basket using the loom at the farm north of<br><br>Port Sarim.",
                "Crawl under Falador's south wall.",
                "Grapple up, and then jump off the north Falador wall.",
                "Increase your reputation with the White Knights by<br><br>killing a black knight.",
                "Kill an ice giant in the Asgarnian Ice Dungeon.",
                "Light a bullseye lantern in the chemist's.",
                "Pickpocket a Falador guard.",
                "Place a scarecrow to protect your sweetcorn as it grows<br><br>in the patch north of Port Sarim.",
                "Salute Sir Tiffy Cashien while wearing full initiate<br><br>armour.",
                "Smith blurite crossbow limbs on Thurgo's anvil.",
                "Travel from Port Sarim to Musa Point for free (with a<br><br>little help from Charos).<br><br>Talk to any sailor whilst wearing ring of charos and<br><br>travel for free.",
                "Visit the Port Sarim rat pits.<br><br>Port Sarim is the final rat pit from the quest."
            ),
            arrayOf(
                "Ascend the Dark Wizards' Tower while wearing full<br><br>proselyte armour.<br><br>You need to wear full proselyte armour.",
                "Change your family crest to the Saradomin symbol.<br><br>70 Prayer needed (boosting has no effect).",
                "Craft 140 or more Mind runes simultaneously.<br><br>At level 56 Runecrafting, 28 essence of one type is<br><br>enough.",
                "Cut down a Yew tree or Magic tree that you grew in<br><br>Falador Park.<br><br>If you have 57 or 72 Farming you can eat a garden pie to<br><br>do this task.",
                "Dial to the fairy ring on Mudskipper Point.<br><br>Fairy Ring Code: A I Q, Lunar staff or Dramen staff is<br><br>needed.",
                "Dye a cape pink with Pink dye from Betty in Port Sarim.<br><br>20 coins for pink Dye. Capes are dropped by highwaymen<br><br>north of Betty's shop.",
                "Enter the Mining Guild.",
                "Kill a mogre at Mudskipper Point.<br><br>Mogre (miniquest) is needed. Fishing explosive used as<br><br>lure can be bought from slayer masters.",
                "Kill a skeletal wyvern in the Asgarnian Ice Dungeon.",
                "Summon an Ibis in the Port Sarim fish store."
            )
        ),
        arrayOf(
            arrayOf(Item(Items.FALADOR_SHIELD_1_14577), Item(LampItem.FALADOR_ACHIEVEMENT_EASY.item)),
            arrayOf(Item(Items.FALADOR_SHIELD_2_14578), Item(LampItem.FALADOR_ACHIEVEMENT_MEDIUM.item)),
            arrayOf(Item(Items.FALADOR_SHIELD_3_14579), Item(LampItem.FALADOR_ACHIEVEMENT_HARD.item))
        ),
        "To start marking off tasks in your journal, speak to<br><br>Redbeard Frank outside the bar in Port Sarim, The<br><br>Chemist west of Rimmington, or Sir Vyvin's Squire in the<br><br>Falador Castle courtyard.",
        intArrayOf(NPCs.REDBEARD_FRANK_375, NPCs.CHEMIST_367, NPCs.SQUIRE_606)

    ),
    FREMENNIK(
        "Fremennik",
        3,
        arrayOf("Easy", "Medium", "Hard"),
        arrayOf(
            arrayOf(
                "Kill a cave crawler in the Fremennik Slayer Dungeon.<br><br>Bring an Anti-poison potion for safety.",
                "Kill five rock crabs on the shore near Rellekka or on<br><br>Waterbirth Island.",
                "Find the highest tree on the Fremennik mainland.<br><br>Find the windswept tree north-east of the Keldagrim<br><br>entrance, next to fairy ring DKS.",
                "View the rewards in the Barbarian Assault tutorial.",
                "Speak to Otto Godblessed about barbarian training.",
                "Collect three seaweed from the shore north-east of<br><br>Rellekka.<br><br>Can drop and pick up 3 times.",
                "Find the Hunting Expert on the northern ice plains.",
                "Catch a fish off one of Rellekka's piers.",
                "Recharge your Summoning points near Rellekka's gate.<br><br>You must not have full summoning points.",
                "Kill an adult black unicorn."
            ),
            arrayOf(
                "Learn of the history of the Fremennik and the<br><br>Outerlanders from Chieftain Brundt.",
                "Watch a shouting match between Fremennik Isles tower<br><br>guards (the guards can be found between Jatizso and<br><br>Neitiznot in one of the towers).",
                "Interact with a Pet rock.",
                "Make three vials in the furnace building at Rellekka.<br><br>Bring 3 molten glass and a glassblowing pipe .",
                "Charm the Fossegrimen into accepting a raw bass.",
                "Wear yak-hide armour and kill an ice troll.",
                "Make cheese in the dairy churn in Rellekka.",
                "Use a fairy ring to appear on a mountaintop, near the<br><br>windswept tree.<br><br>Fairy ring D-K-S.",
                "Look at Yrsa's options for recolouring your boots in her<br><br>clothes shop in Rellekka.<br><br>Bring 500 coins. You do not need to change boots to<br><br>complete this task.",
                "Successfully hunt a sabre-toothed kyatt.<br><br>Bring a Teasing stick, Hatchet, and a Knife.",
                "Steal a fish from the fishing stall in the Rellekka<br><br>marketplace.<br><br>As lobsters are not considered fish they don't count."
            ),
            arrayOf(
                "Kill three dagannoths in the first layer of the<br><br>Waterbirth Island Dungeon.<br><br>Talk to Jarvald on the westernmost dock in Rellekka.",
                "Wear rockshell, spined or skeletal armour and have the<br><br>locals use an honorific with your Fremennik name.",
                "Complete the Barbarian Outpost Agility Course.<br><br>Use a Games necklace to get there fast.",
                "Mine pure essence on Lunar Isle.<br><br>Bring a Pickaxe, Don't forget your Seal of Passage!.",
                "Make a barbarian pyre ship from arctic pine.",
                "Catch a tuna without a harpoon.<br><br>There are plenty of tuna catching spots on the docks<br><br>around the Fremennik Province.",
                "Bake a pie using Magic.",
                "Kill a Mithril dragon.",
                "Get mahogany from your Etceterian subjects.<br><br>37,500 coins for one day with 100% approval should yield<br><br>1 mahogany log."
            )
        ),
        arrayOf(
            arrayOf(Item(Items.FREMENNIK_SEA_BOOTS_1_14571), Item(LampItem.FREMENNIK_ACHIEVEMENT_EASY.item)),
            arrayOf(Item(Items.FREMENNIK_SEA_BOOTS_2_14572), Item(LampItem.FREMENNIK_ACHIEVEMENT_MEDIUM.item)),
            arrayOf(Item(Items.FREMENNIK_SEA_BOOTS_3_14573), Item(LampItem.FREMENNIK_ACHIEVEMENT_HARD.item))
        ),
        "To start marking off tasks in your journal, speak to<br><br>Council Workman on the bridge between the Seers' Village<br><br>and Rellekka, Yrsa in Rellekka or Advisor Ghrim on the<br><br>Miscellania.",
        intArrayOf(NPCs.VT_COUNCIL_WORKMEN_1287, NPCs.YRSA_1301, NPCs.MISC_ADVISOR_GHRIM_1375)
    ),
    SEERS_VILLAGE(
        "Seers' Village",
        5,
        arrayOf("Easy", "Medium", "Hard"),
        arrayOf(
            arrayOf(
                "Pick 5 flax.<br><br>The flax field is south of Seers' Village.",
                "Walk clockwise around the Mysterious statue 2 times.<br><br>Start at the south end of the statue and walk without<br><br>stopping.",
                "Have Sir Galahad make you a cup of tea.<br><br>Sir Galahad lives west of McGrubor's Wood.",
                "Take the poison chalice to King Arthur.",
                "Spin 5 bow strings.<br><br>Use the house north-east of the Seers' Village altar.",
                "Fill five pots with flour from Sinclair Mansion.",
                "Give five locals a glass of cider in the Foresters' Arms.",
                "Plant jute seeds.",
                "Use the churn in Sinclair Mansion garden.<br><br>A bucket of milk can be obtained by using a bucket on the<br><br>dairy cow in the garden.",
                "Buy a candle from the candle maker.<br><br>3 coins required; Candle shop is in Catherby. A black<br><br>candle is not counted.",
                "Pray at Seers' Village altar.",
                "Catch a mackerel."
            ),
            arrayOf(
                "Use the Sinclair Mansion to Fremennik agility shortcut.<br><br>Skill boosts such as summer pies WILL work.",
                "Talk to Thormac the Sorcerer about making mystic staves.<br><br>None.",
                "Transport a full load of coal to Seers' Village.",
                "Find the highest point in Seers' Village.",
                "Defeat each type of elemental in the Elemental Workshop.<br><br>Defeating the Earth Elemental from mining it first will<br><br>not count.",
                "Teleport to Camelot.",
                "Kill one tower archer on each tower of the Ranging Guild<br><br>using a longbow.",
                "Have the Ranging Guild competition judge congratulate you<br><br>for acquiring over 1,000 Archery tickets.",
                "Buy something from the ticket exchange in the Ranging<br><br>Guild.<br><br>The Coif is the cheapest at 100 tickets.",
                "Use a familiar to make a fire from maple logs within<br><br>Seers' Village.<br><br>A pyrelord or a forge regent can be used.",
                "Get a pet fish from Harry.",
                "Catch and cook a bass in Catherby.<br><br>Use a big net to catch the bass, and the range next to<br><br>the bank."
            ),
            arrayOf(
                "Teleport to the Ranging Guild.<br><br>Combat bracelet with at least one charge is required.",
                "Cut five sets of yew logs.",
                "Fletch a magic shortbow in the Seers' Village Bank.<br><br>By using a spicy stew, this can be done at 74 fletching.<br><br>Also at Level 77 with a Fletching potion.",
                "Enter the Seers' Village courthouse with your Piety<br><br>prayer turned on.",
                "Use the fairy ring in McGrubor's Wood.<br><br>Fairy ring code A-L-S.",
                "Burn a magic log in Seers' Village.<br><br>You have to use a tinderbox; using a pyrelord or a bow<br><br>doesn't work.",
                "High Alch a magic shortbow in the Seers' Village bank.<br><br>It is easier to high alch the bow you made to check off<br><br>another achievement rather than buy another.",
                "Catch five sharks in Catherby.",
                "Cook 5 sharks in Catherby using the Cooking gauntlets.",
                "Charge five water orbs in one go.",
                "Use the grapple shortcut to get from the water obelisk<br><br>island to Catherby shore.<br><br>This should be attempted after charging the 5 water orbs."
            )
        ),
        arrayOf(
            arrayOf(Item(Items.SEERS_HEADBAND_1_14631), Item(LampItem.SEERS_ACHIEVEMENT_EASY.item)),
            arrayOf(Item(Items.SEERS_HEADBAND_2_14662), Item(LampItem.SEERS_ACHIEVEMENT_MEDIUM.item)),
            arrayOf(Item(Items.SEERS_HEADBAND_3_14663), Item(LampItem.SEERS_ACHIEVEMENT_HARD.item))
        ),
        "To start marking off tasks in your journal, speak to<br><br>any seer in Seers' Village, Stankers by the coal<br><br>trucks or Sir Kay in Camelot.",
        intArrayOf(NPCs.SEER_388, NPCs.STANKERS_383, NPCs.SIR_KAY_241)
    ),
    ARDOUGNE(
        "Ardougne",
        6,
        arrayOf("Easy", "Medium", "Hard", "Elite"),
        arrayOf(
            arrayOf(
                "Have Wizard Cromperty teleport you to the essence mine.<br><br>Talk to Cromperty and ask him to teleport you to the mine<br><br>to complete the task.",
                "Attempt to steal from any stall in Ardougne Market, or<br><br>from any guard.<br><br>The baker's stall is the easiest to steal from.",
                "Sell silk to the silk trader in Ardougne for 60 coins<br><br>each.",
                "Use the altar in West Ardougne's church.<br><br>Your prayer points can be full.",
                "Enter the Castle Wars waiting room.<br><br>You do not need to play a Castle Wars game.",
                "Go out fishing on the Fishing Trawler.<br><br>You do not need to complete the trawler trip.",
                "Enter the Combat Training Camp north of Ardougne.",
                "Talk to a civilian in West Ardougne about selling a cat.",
                "Kill a Unicow in the Tower of Life.",
                "Get a civilian to throw a tomato at the army Recruiter in<br><br>West Ardougne.<br><br>Talk to the Recruiter, not the civilians, and this will<br><br>make the civilians throw a tomato at him.",
                "Sail from East Ardougne to Brimhaven on Karamja.",
                "Attempt to pick-lock a certain door east of the gem stall<br><br>in Ardougne's marketplace.",
                "Spend some Penguin points with Larry (or Chuck) at<br><br>Ardougne Zoo.",
                "Use the Summoning obelisk to the east of the Fight Arena.",
                "Pop a balloon in the monastery south of Ardougne.",
                "Buy a water-filled vial from the general store run by<br><br>Aemad and Kortan.",
                "Use the noticeboard near the Observatory to gather<br><br>information about shooting stars.",
                "Kill something on the Khazard Battlefield.<br><br>The Battlefield is north of The Tree Gnome Village.<br><br>Killing any creature on any side will work.",
                "Buy a skewered kebab from the Poison Arrow pub.<br><br>A skewered kebab will cost you 25 coins from Marion.",
                "View the Hunter equipment in Aleck's shop.<br><br>Aleck and his shop are located in Yanille .",
                "Talk to the Chief Servant at the servants' guild to find<br><br>out about servants for your house.<br><br>The servants' guild is located in the northeastern corner<br><br>of Ardougne.",
                "Use a Ring of Duelling to teleport to Castle Wars.<br><br>Choose the Castle Wars option on the Ring of Duelling.",
                "Talk to Tindel Marchant about identifying swords.<br><br>Located on the docks of Port Khazard."
            ),
            arrayOf(
                "Enter the unicorn pen in Ardougne Zoo using the fairy<br><br>rings.",
                "Teleport to the Wilderness using the lever in Ardougne.",
                "Grapple over Yanille's southern wall.<br><br>You will need a mithril grapple and a mithril (or higher)<br><br>crossbow.",
                "Craft some runes (any kind) at Ourania Altar.<br><br>If the player takes the long route, there is no need to<br><br>protect against the NPCs.",
                "Sell some rubium to Ezekial Lovecraft in the town of<br><br>Witchaven.<br><br>Ezekial Lovecraft is the owner of the fishing shop in<br><br>Witchhaven.",
                "Pick watermelons from the Farming patch north of<br><br>Ardougne.<br><br>10 curry leaves can be used as payment to ensure your<br><br>watermelons grow.",
                "Cast the Ardougne Teleport spell.",
                "Travel to Castle Wars by hot-air balloon.",
                "Claim buckets of sand from Bert in Yanille.",
                "After Meeting History, return to the past and talk to<br><br>Sarah about Herblore.",
                "Catch a fish at the Fishing Platform using either a net<br><br>or rod.",
                "Cross the River Dougne using the log balance.",
                "Pickpocket the master farmer north of Ardougne.",
                "Attempt to steal a nature rune from a chest in Ardougne.",
                "Mine some coal from the rocks east of Ardougne.<br><br>There are two mines east of Ardougne, the one to the west<br><br>of the trail is the one you want to go to.",
                "Kill a swordchick in the Tower of Life.<br><br>Use a raw swordfish and a raw chicken on the<br><br>South-Western altar."
            ),
            arrayOf("Recharge a bracelet of combat or a necklace of skills at<br><br>the Legends' Guild.<br><br>Use the bracelet of combat/necklace of skills on the<br><br>totem pole in Legend's Guild.", "Kill a shadow warrior in the Legends' Guild basement.", "Enter the Magic Guild in Yanille.", "Use the portal in the Magic Guild to teleport to<br><br>Thormac's tower (west portal).", "Be on the winning side in a game of Castle Wars.<br><br>A draw will not count.", "Cast the Ourania Teleport spell.", "Pickpocket a watchman in Yanille while wearing gloves of<br><br>silence.<br><br>The attempt must be successful to count.", "Kill a frogeel in the Tower of Life.<br><br>Use a Raw Cave Eel and Giant Frog Legs on the appropriate<br><br>altar (Western altar).", "Have a zookeeper put you in Ardougne Zoo's monkey cage.", "Kill your own jade vine after the Back to my Roots quest.", "Use the Air Guitar emote near the musician southeast of<br><br>the monastery south of Ardougne.<br><br>Most music needed for this achievement can be unlocked by<br><br>doing quests.", "Cast the Watchtower Teleport spell.<br><br>Requires 2 law runes and 2 earth runes. Simply teleport.<br><br>Teleport tabs don't work.", "Cross the monkey bars in the Yanille Agility Dungeon.", "Catch a red salamander from the Hunter area outside of<br><br>Ourania Altar.<br><br>Requires a small fishing net and a rope to set up traps.", "Pick a papaya or coconut from the fruit tree patch near<br><br>Tree Gnome Village.<br><br>It takes about 16 hours for these trees to grow.", "Attempt to steal blood runes from the chest in the Chaos<br><br>Druid Tower's dungeon.<br><br>Does not need to be successful, merely attempting to open<br><br>the chest will complete the task.", "Use a catapult in Castle Wars after gaining the knowledge<br><br>from the Catapult Construction quest.<br><br>Just use a rock with a catapult and shoot. You don't need<br><br>to hit anyone or anything."),
            arrayOf("Catch a manta ray in the Fishing Trawler minigame.", "Have an abyssal titan familiar hold essence for you,<br><br>while runecrafting at Ourania Altar.<br><br>*You cannot use Evil Dave's spicy stews to boost<br><br>Summoning.", "Attempt to picklock the door to the basement in Yanille<br><br>Agility Dungeon.", "Remove pure essence from a giant pouch at Ourania Altar.", "Make a rune crossbow yourself from scratch, performing<br><br>every step within either Witchaven or Yanille (not<br><br>Ardougne or elsewhere).")
        ),
        arrayOf(arrayOf(Item(Items.ARDOUGNE_CLOAK_1_15345), Item(Items.ANTIQUE_LAMP_15346)), arrayOf(Item(Items.ARDOUGNE_CLOAK_2_15347), Item(Items.ANTIQUE_LAMP_15348)), arrayOf(Item(Items.ARDOUGNE_CLOAK_3_15349), Item(Items.ANTIQUE_LAMP_15350)), arrayOf(Item(Items.ANTIQUE_LAMP_15351, 4))),
        "To start making off tasks in your journal, speak to<br><br>Doctor Orbon, the Ardougne town crier or Aleck to claim your<br><br>rewards.",
        intArrayOf(NPCs.DOCTOR_ORBON_290, NPCs.PMOD_TOWN_CRIER_EAST_ARDOYNE_6138, NPCs.ALECK_5110, NPCs.ALECK_5110)
    );

    fun levelIndex(level: DiaryLevel): Int = levelNames.indexOfFirst { it.equals(level.name, ignoreCase = true) }

    // CS2 1539 selects one ordered component enum per diary.
    val childIds: IntArray by lazy {
        val enumId = DataMap.get(DIARY_COMPONENT_ENUMS).getInt(clientDiaryIndex)
        val widgets = DataMap.get(enumId).indexedIntValues()
        for (index in widgets.indices) {
            val widget = widgets[index]
            check(widget ushr 16 == Components.AREA_TASK_259) { "Invalid diary component $widget for $name" }
            widgets[index] = widget and 0xffff
        }
        widgets
    }

    /**
     * Returns the NPC id associated with a diary level.
     *
     * @param level The level index of the diary.
     * @return The NPC id that can be spoken to for this level's rewards.
     */
    fun getNpc(level: Int): Int = npcs[level]

    /**
     * Checks whether the player has any reward equipment from this diary type.
     *
     * @param player The player to check.
     * @return True if the player has any non-lamp reward equipment, false otherwise.
     */
    fun hasRewardEquipment(player: Player): Boolean {
        return rewards.any { tier ->
            tier.any { item ->
                !item.name.lowercase(Locale.getDefault()).contains("lamp") && player.hasItem(item)
            }
        }
    }

    /**
     * Retrieves all reward items for a diary level.
     *
     * @param level The level index.
     * @return An array of items representing the rewards for the level.
     */
    fun getRewards(level: Int): Array<Item> = rewards[level]

    /**
     * Retrieves all achievement tasks for a diary level.
     *
     * @param level The level index.
     * @return An array of strings representing the tasks for the level.
     */
    fun getAchievements(level: Int): Array<String> = achievements[level]

    companion object {
        private const val DIARY_COMPONENT_ENUMS = 1633
        private val types = values()

        /**
         * Returns the diary type for child id.
         *
         * @param child The interface child id.
         * @return The matching DiaryType, or null if no match is found.
         */
        fun forChild(child: Int): DiaryType? =
            types.find { type -> child in type.childIds }
    }
}
