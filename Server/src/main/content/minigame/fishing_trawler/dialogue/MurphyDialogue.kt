package content.minigame.fishing_trawler.dialogue

import content.data.Quests
import content.global.activity.treasure_trails.ClueScroll
import content.global.activity.treasure_trails.plugin.CoordinateScroll
import content.global.skill.summoning.SummoningPouch
import content.global.skill.summoning.pets.Pet
import content.global.skill.summoning.pets.Pets
import content.minigame.fishing_trawler.plugin.FishingTrawlerActivity
import core.api.*
import core.game.activity.ActivityManager
import core.game.container.impl.EquipmentContainer
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Murphy dialogue.
 */
@Initializable
class MurphyDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        when {
            getAttribute(player, ATTR_NAVIGATION, false) &&
                !hasAnItem(player, Items.SEXTANT_2574).exists() &&
                player.inventory.toArray().filterNotNull().any { ClueScroll.getClueScrolls()[it.id] is CoordinateScroll } -> {
                playerl(Chathead.FRIENDLY, "Ahoy there!")
                stage = 30
            }
            player.questRepository.getStage(Quests.RECIPE_FOR_DISASTER_PIRATE_PETE.id) == 100 -> {
                if (!hasAnItem(player, FISHBOWL_HELMET).exists() && !hasAnItem(player, DIVING_APPARATUS).exists()) {
                    playerl(Chathead.FRIENDLY, "Hello Murphy. Do you have a spare set of diving gear?")
                    stage = 100
                } else {
                    options("Go Diving.", "Talk about something else.")
                    stage = 110
                }
            }
            else -> openTrawlerDialogue()
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.FRIENDLY, "Well hello my brave adventurer.").also { stage++ }
            1 -> playerl(Chathead.FRIENDLY, "What are you up to?").also { stage++ }
            2 -> npcl(Chathead.FRIENDLY, "Getting ready to go fishing of course. There's no time to waste!").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "I've got all the supplies I need from the shop at the end of the pier. They sell good rope, although their bailing buckets aren't too effective.").also { stage = 5 }

            5 -> options(
                "What fish do you catch?",
                "Your boat doesn't look too safe.",
                "Could I help?",
            ).also { stage++ }

            6 -> when (buttonId) {
                1 -> player("What fish do you catch?").also { stage++ }
                2 -> player("Your boat doesn't look too safe.").also { stage = 8 }
                3 -> player("Could I help?").also { stage = 11 }
            }
            7 -> npcl(Chathead.FRIENDLY, "I get all sorts, anything that lies on the sea bed, you never know what you're going to get until you pull up the net!").also { stage = 5 }
            8 -> npcl(Chathead.FRIENDLY, "That's because it's not, the darn thing's full of holes.").also { stage++ }
            9 -> playerl(Chathead.FRIENDLY, "Oh, so I suppose you can't go out for a while?").also { stage++ }
            10 -> npcl(Chathead.FRIENDLY, "Oh no, I don't let a few holes stop an experienced sailor like me. I could sail these seas in a barrel, I'll be going out soon enough.").also { stage = 5 }
            11 -> npcl(Chathead.FRIENDLY, "Well of course you can! I'll warn you though, the seas are merciless and without fishing experience you won't catch much.").also { stage++ }
            12 -> npcl(Chathead.FRIENDLY, "You need a fishing level of 15 or above to catch any fish on the trawler.").also { stage++ }
            13 -> npcl(Chathead.FRIENDLY, "On occasions the net rips, so you'll need some rope to repair it.").also { stage++ }
            14 -> npcl(Chathead.FRIENDLY, "Repairing the net is difficult in the harsh conditions so you'll find it easier with a higher Crafting level.").also { stage++ }
            15 -> playerl(Chathead.WORRIED, "Right...ok.").also { stage++ }
            16 -> npcl(Chathead.FRIENDLY, "There's also a slight problem with leaks.").also { stage++ }
            17 -> playerl(Chathead.SCARED, "Leaks?!").also { stage++ }
            18 -> npcl(Chathead.FRIENDLY, "Nothing some swamp paste won't fix...").also { stage++ }
            19 -> playerl(Chathead.HALF_ASKING, "Swamp paste?").also { stage++ }
            20 -> npcl(Chathead.HALF_ASKING, "Oh, and one more thing... I hope you're a good swimmer?").also { stage++ }

            21 -> options(
                "Actually, I think I'll leave it.",
                "I'll be fine, let's go.",
                "What's swamp paste?",
            ).also { stage++ }

            22 -> when (buttonId) {
                1 -> player("Actually, I think I'll leave it.").also { stage++ }
                2 -> player("I'll be fine, let's go.").also { stage = 24 }
                3 -> player("What's swamp paste?").also { stage = 25 }
            }
            23 -> npcl(Chathead.FRIENDLY, "Bloomin' land lovers!!!").also { stage = 50 }
            24 -> npcl(Chathead.FRIENDLY, "Aye aye! Meet me on board the trawler. I just need to get a few things together.").also { stage = 50 }
            25 -> npcl(Chathead.FRIENDLY, "Swamp tar mixed with flour which is then heated over a fire.").also { stage++ }
            26 -> playerl(Chathead.HALF_ASKING, "Where can I find swamp tar?").also { stage++ }
            27 -> npcl(Chathead.FRIENDLY, "Unfortunately the only supply of swamp tar is in the swamps below Lumbridge.").also { stage = 50 }

            30 -> npcl(Chathead.FRIENDLY, "Ahoy!").also { stage++ }
            31 -> playerl(Chathead.FRIENDLY, "I'm trying to learn how to be a navigator.").also { stage++ }
            32 -> npcl(Chathead.FRIENDLY, "Well, you've come to the right place, ${navigationAddress()}! What do you need to know?").also { stage++ }
            33 -> player(Chathead.FRIENDLY, "The professor said that I need to have a sextant. Do", "you know where I can get one?").also { stage++ }
            34 -> npc(Chathead.FRIENDLY, "Hmm. I used to use a sextant when I was a young", "fella.").also { stage++ }
            35 -> playerl(Chathead.FRIENDLY, "Do you still have it?").also { stage++ }
            36 -> npcl(Chathead.FRIENDLY, "Aye.").also { stage++ }
            37 -> player("Could I have it?").also { stage++ }
            38 -> npcl(Chathead.FRIENDLY, "Aye.").also { stage++ }
            39 -> {
                if (hasAnItem(player, Items.SEXTANT_2574).exists()) {
                    end()
                    return true
                }
                if (!addItem(player, Items.SEXTANT_2574, 1)) {
                    npcl(Chathead.NEUTRAL, "You don't have enough space for the sextant. Come back to me when you do.")
                    stage = 50
                    return true
                }
                sendItemDialogue(player, Items.SEXTANT_2574, "Murphy has given you his old sextant.")
                stage++
            }
            40 -> player(Chathead.THINKING, "Don't you still need it?").also { stage++ }
            41 -> npcl(Chathead.FRIENDLY, "I can tell from the taste of the sea spray where I am, ${navigationAddress()}!").also { stage++ }
            42 -> player(Chathead.HAPPY, "Wow!").also { stage = 50 }
            50 -> end()

            60 -> npcl(Chathead.FRIENDLY, "Good day to you land lover. Fancy hitting the high seas again?").also { stage = 61 }
            61 -> options(
                "No thanks, I still feel ill from last time.",
                "We keep sinking! Can you give me some advice?",
                "Yes, let's do it!",
            ).also { stage = 62 }
            62 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "No thanks, I still feel ill from last time.").also { stage = 63 }
                2 -> playerl(Chathead.FRIENDLY, "We keep sinking! Can you give me some advice?").also { stage = 65 }
                3 -> playerl(Chathead.FRIENDLY, "Yes, let's do it!").also { stage = 80 }
            }
            63 -> npcl(Chathead.FRIENDLY, "Hah! ...Softy.").also { stage = 50 }
            65 -> npcl(Chathead.FRIENDLY, "Aye aye matey! We'll soon get you ship shape!").also { stage = 66 }
            66 -> npcl(Chathead.FRIENDLY, "You need a Fishing level of 15 or above to catch any fish on the trawler.").also { stage = 67 }
            67 -> npcl(Chathead.FRIENDLY, "On occasion the net rips, so you'll need some rope to repair it.").also { stage = 68 }
            68 -> npcl(Chathead.FRIENDLY, "Repairing the net is difficult in the harsh conditions so you'll find it easier with a higher Crafting level.").also { stage = 69 }
            69 -> playerl(Chathead.FRIENDLY, "Ah yes, got it.").also { stage = 70 }
            70 -> npcl(Chathead.FRIENDLY, "There's also a slight problem with leaks.").also { stage = 71 }
            71 -> playerl(Chathead.FRIENDLY, "Don't say!").also { stage = 72 }
            72 -> npcl(Chathead.FRIENDLY, "Nothing some swamp paste won't fix...").also { stage = 73 }
            73 -> playerl(Chathead.FRIENDLY, "Right so I need lots of swamp paste and plenty of rope. Thanks Murphy!").also { stage = 74 }
            74 -> npcl(Chathead.FRIENDLY, "If all else fails use a bailing bucket!").also { stage = 50 }
            80 -> {
                val trawler = ActivityManager.getActivity("fishing trawler") as? FishingTrawlerActivity
                if (trawler?.isAtSea() == true) {
                    npcl(Chathead.FRIENDLY, "Aye aye! Meet me on board the trawler.")
                    stage = 81
                } else {
                    npcl(Chathead.FRIENDLY, "Aye aye! Meet me on board the trawler. I just need to get a few things together.")
                    stage = 50
                }
            }
            81 -> npcl(Chathead.FRIENDLY, "Oh hang on. I'm already on a fishing trip with someone. You'll have to try back in a few minutes.").also { stage = 82 }
            82 -> playerl(Chathead.FRIENDLY, "How can you be here and on board the boat?!").also { stage = 83 }
            83 -> npcl(Chathead.FRIENDLY, "That's Game Magic son.").also { stage = 84 }
            84 -> playerl(Chathead.FRIENDLY, "What?!").also { stage = 85 }
            85 -> npcl(Chathead.FRIENDLY, "Never mind. Just try back later OK?").also { stage = 50 }

            100 -> {
                if (hasAnItem(player, FISHBOWL_HELMET, DIVING_APPARATUS).exists()) {
                    end()
                } else if (freeSlots(player) < 2) {
                    sendDialogue(player, "You need two free inventory spaces for the diving gear.")
                    stage = 50
                } else {
                    npcl(Chathead.FRIENDLY, "Here you are. I'm sure the previous owner won't be needing this now, anyway.")
                    stage = 101
                }
            }
            101 -> {
                if (hasAnItem(player, FISHBOWL_HELMET, DIVING_APPARATUS).exists() || freeSlots(player) < 2) {
                    end()
                    return true
                }
                if (!addItem(player, FISHBOWL_HELMET)) {
                    end()
                    return true
                }
                if (!addItem(player, DIVING_APPARATUS)) {
                    removeItem(player, FISHBOWL_HELMET)
                    end()
                    return true
                }
                playerl(Chathead.FRIENDLY, "Thanks!")
                stage = 103
            }
            103 -> playerl(Chathead.FRIENDLY, "Wait... Why won't the previous owner be needing it?").also { stage = 104 }
            104 -> npcl(Chathead.FRIENDLY, "He... Erm...").also { stage = 105 }
            105 -> npcl(Chathead.FRIENDLY, "He's given up diving to follow his childhood dream of becoming a circus performer.").also { stage = 106 }
            106 -> playerl(Chathead.FRIENDLY, "That's it?").also { stage = 107 }
            107 -> npcl(Chathead.FRIENDLY, "Yep. He most definitely didn't die in a horrific diving incident whilst wearing that diving suit, anyway.").also { stage = 108 }
            108 -> playerl(Chathead.FRIENDLY, "...").also { stage = 50 }
            110 -> when (buttonId) {
                1 -> if ((!inInventory(player, FISHBOWL_HELMET) && !player.equipment.contains(FISHBOWL_HELMET, 1)) ||
                    (!inInventory(player, DIVING_APPARATUS) && !player.equipment.contains(DIVING_APPARATUS, 1))) {
                    npcl(Chathead.FRIENDLY, "Ahoy! Up for a dive today?")
                    stage = 111
                } else {
                    npcl(Chathead.FRIENDLY, "Ahoy there! All set for a dive?")
                    stage = 113
                }
                2 -> openTrawlerDialogue()
            }
            111 -> playerl(Chathead.FRIENDLY, "Sadly no, I don't have my diving helmet or diving backpack with me.").also { stage = 112 }
            112 -> npcl(Chathead.FRIENDLY, "Ah well, can't be helped.").also { stage = 50 }
            113 -> options("Yes, Let's go diving.", "Not just yet.").also { stage = 114 }
            114 -> when (buttonId) {
                1 -> playerl(Chathead.FRIENDLY, "Yes, Let's go diving.").also { stage = 120 }
                2 -> playerl(Chathead.FRIENDLY, "Not just yet.").also { stage = 115 }
            }
            115 -> npcl(Chathead.FRIENDLY, "Ok, well I'll be here if you change your mind.").also { stage = 50 }
            120 -> when {
                !player.equipment.contains(FISHBOWL_HELMET, 1) || !player.equipment.contains(DIVING_APPARATUS, 1) -> npcl(Chathead.FRIENDLY, "Well I can't take you out until you are properly geared up. We lost three diving parties that way!").also { stage = 121 }
                player.settings.weight > 27.0 -> npcl(Chathead.FRIENDLY, "Well that's the sort of spirit I like to see. However you are far too heavy to go diving right now.").also { stage = 123 }
                (player.equipment[EquipmentContainer.SLOT_WEAPON] != null || player.equipment[EquipmentContainer.SLOT_SHIELD] != null) && freeSlots(player) < 2 -> npcl(Chathead.FRIENDLY, "Well let's be...").also { stage = 130 }
                inEquipmentOrInventory(player, Items.GNOMEBALL_751) -> npcl(Chathead.FRIENDLY, "Now, do you have a gnomeball on you?").also { stage = 140 }
                (player.familiarManager.familiar as? Pet)?.let { isCat(it.itemId) } == true -> npcl(Chathead.FRIENDLY, "You want that cat of yours to drown or something?").also { stage = 150 }
                player.inventory.toArray().filterNotNull().any { isCat(it.id) } -> npcl(Chathead.FRIENDLY, "You know, I can see your cat right there.").also { stage = 160 }
                player.familiarManager.hasFamiliar() -> npcl(Chathead.FRIENDLY, "You seem to have something following you there, ${player.username}. I don't think they would react well to going underwater, so you'll have to leave them behind.").also { stage = 170 }
                Pets.hasPet(player) || player.inventory.toArray().filterNotNull().any { SummoningPouch.get(it.id) != null } -> npcl(Chathead.FRIENDLY, "Ok, one last thing.").also { stage = 180 }
                else -> end() // TODO.
            }
            121 -> playerl(Chathead.FRIENDLY, "Ok, well I'll just put my diving helmet and diving backpack on.").also { stage = 50 }
            123 -> playerl(Chathead.FRIENDLY, "What do you mean?").also { stage = 124 }
            124 -> npcl(Chathead.FRIENDLY, "Well, I can't take you diving if you are carrying more than 27kg worth of equipment. We arrived at that number through trial and error, and the errors were not pretty let me assure you.").also { stage = 125 }
            125 -> playerl(Chathead.FRIENDLY, "So what can I do?").also { stage = 126 }
            126 -> npcl(Chathead.FRIENDLY, "Well, if you pop over to a bank and leave all your heavy equipment behind then I'll take you out. See you then!").also { stage = 50 }
            130 -> npcl(Chathead.FRIENDLY, "Err, how do you plan on swimming with your hands full?").also { stage = 131 }
            131 -> playerl(Chathead.FRIENDLY, "What do you mean?").also { stage = 132 }
            132 -> npcl(Chathead.FRIENDLY, "Well, when you hit the water you will start swimming. If you can't free up your hands by putting everything away then you will sink like a stone.").also { stage = 133 }
            133 -> npcl(Chathead.FRIENDLY, "All you have to do is have 2 spaces to store the items and you are good to go.").also { stage = 134 }
            134 -> npcl(Chathead.FRIENDLY, "Even if you aren't carrying a shield or weapon it's always handy to have some free space for an emergency.").also { stage = 135 }
            135 -> npcl(Chathead.FRIENDLY, "See you then!").also { stage = 50 }
            140 -> playerl(Chathead.FRIENDLY, "Yes, I do, why do you ask?").also { stage = 141 }
            141 -> npcl(Chathead.FRIENDLY, "Well you will need to leave them on the surface. They are so full of air that they will stop you diving properly.").also { stage = 142 }
            142 -> playerl(Chathead.FRIENDLY, "Right, I'll go put it in the bank.").also { stage = 50 }
            150 -> playerl(Chathead.FRIENDLY, "You mean that you can't make them an adorable set of tiny diving gear?").also { stage = 151 }
            151 -> npcl(Chathead.FRIENDLY, "No. Just...no.").also { stage = 152 }
            152 -> npcl(Chathead.FRIENDLY, "I'm not taking you out for a dive with that cat following you.").also { stage = 153 }
            153 -> npcl(Chathead.FRIENDLY, "I'm not a cat person, and it'd have to stay on the ship while you were down.").also { stage = 50 }
            160 -> playerl(Chathead.FRIENDLY, "What do you mean?").also { stage = 161 }
            161 -> npcl(Chathead.FRIENDLY, "I'm looking at it. See, it's just there in your bag!").also { stage = 162 }
            162 -> npcl(Chathead.FRIENDLY, "I'm not taking you out with that cat. I'm not some sort of cat-sitter, so go and put it somewhere safe, then come back.").also { stage = 163 }
            163 -> playerl(Chathead.FRIENDLY, "O'kay...").also { stage = 164 }
            164 -> playerl(Chathead.FRIENDLY, "I still think I should get some cat-sized diving gear...").also { stage = 50 }
            170 -> playerl(Chathead.FRIENDLY, "Ok Murphy.").also { stage = 50 }
            180 -> npcl(Chathead.FRIENDLY, "Do you have any followers, familiars, Summoning Pouches or the like on you?").also { stage = 181 }
            181 -> playerl(Chathead.FRIENDLY, "Would that be a bad thing?").also { stage = 182 }
            182 -> npcl(Chathead.FRIENDLY, "Yes, those poor animals tend not to react well to water.").also { stage = 183 }
            183 -> playerl(Chathead.FRIENDLY, "Good point, I'll go drop them off where they can't be harmed.").also { stage = 50 }
        }
        return true
    }

    private fun openTrawlerDialogue() {
        if (player.getAttribute(ATTR_PLAYED, false)) {
            playerl(Chathead.FRIENDLY, "Hello again Murphy.")
            stage = 60
        } else {
            playerl(Chathead.FRIENDLY, "Good day to you Sir.")
            stage = 0
        }
    }

    private fun isCat(id: Int): Boolean = Pets.isGrownCat(id) || Pets.forId(id)?.isKitten(id) == true

    private fun navigationAddress(): String = if (player.isMale) "my son" else "m'hearty"

    override fun newInstance(player: Player?): Dialogue = MurphyDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.MURPHY_NORMAL_464)

    companion object {
        internal const val ATTR_NAVIGATION = "/save:trails:sextant-referred"
        internal const val ATTR_PLAYED = "/save:ft-played"
        private const val FISHBOWL_HELMET = Items.FISHBOWL_HELMET_7534
        private const val DIVING_APPARATUS = Items.DIVING_APPARATUS_7535
    }
}
