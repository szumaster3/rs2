package content.region.misthalin.varrock.dialogue

import content.global.plugins.inter.with_npc.DecantPlugin
import core.game.dialogue.Dialogue
import core.game.ge.GuidePrices
import core.game.ge.GuidePrices.GuideType
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Bob Barter dialogue.
 * @author 'Vexia
 */
@Initializable
class BobBarterDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        val trained = player.savedData.globalData.isGeTutorial()
        stage = when (args.getOrNull(1)) {
            "info-herbs" -> 43
            "decant" -> if (trained) 21 else 40
            else -> if (trained) 0 else 40
        }
        return handle(0, 0)
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player("Hi.").also { stage++ }
            1 -> npc("Hello, chum, fancy buyin' some designer", "jewellery? They've come all the way from", "Ardougne! Most pukka!").also { stage++ }
            2 -> player("erm, no. I'm all set, thanks.").also { stage++ }
            3 -> npc("Okay, chum, so what can I do for you? I can tell", "you the very latest herb prices, or perhaps I could", "help you decant your potions.").also { stage++ }
            4 -> options("Who are you?", "Can you...", "Sorry, I've got to split.").also { stage++ }
            5 -> when (buttonId) {
                1 -> player("Who are you?").also { stage = 6 }
                2 -> options("Can you decant some potions for me?", "Help me out with the prices for herbs?", "Sorry, I've got to split.").also { stage = 20 }
                3 -> player("Sorry, I've got to split.").also { stage = 30 }
            }
            6 -> npc("Why, I'm Bob! Your friendly seller of smashin' goods!").also { stage++ }
            7 -> player("So what do you have to sell?").also { stage++ }
            8 -> npc("Oh, not much at the moment. Cuz, ya know.", "Business being so well and cushie.").also { stage++ }
            9 -> player("You don't really look like you're being so", "successful.").also { stage++ }
            10 -> npc("You plonka! It's all a show, innit! If I let people", "knows I'm in good business they'll want a", "share of the moolah!").also { stage++ }
            11 -> player("You conveniently have a response for everything.").also { stage++ }
            12 -> npc("That's the Ardougne way, my son.").also { stage = 4 }
            20 -> when (buttonId) {
                1 -> {
                    stage = 21
                    return handle(interfaceId, buttonId)
                }
                2 -> {
                    end()
                    GuidePrices.open(player, GuideType.HERBS)
                }
                3 -> player("Sorry, I've got to split.").also { stage = 30 }
            }
            21 -> {
                val result = DecantPlugin.decantInventory(player)
                npc(if (result) "There you go, chum." else "Sorry, I can't do anything with those potions.")
                stage = END_DIALOGUE
            }
            30 -> npc("Buying bananas, then?").also { stage++ }
            31 -> player("What?").also { stage++ }
            32 -> npc("You know, split? Banana? Banana split?").also { stage++ }
            33 -> player("Hahaha. No wait. That's not funny.").also { stage = END_DIALOGUE }
            40 -> player("Hello.").also { stage++ }
            41 -> npc("Mate, I haven't got time for you yet. I suggest you", "speak with Brugsen Bursen or the Grand Exchange", "Tutor near the entrance for a lesson.").also { stage++ }
            42 -> npc("Brugsen will give an interesting lesson on the Grand", "Exchange and the Tutor will give a simpler, plain", "lesson.").also { stage = END_DIALOGUE }
            43 -> npc("You'll need a tiny bit of training first, chum.", "I suggest you speak with Brugsen Bursen or the", "Grand Exchange Tutor near the entrance for a lesson.").also { stage++ }
            44 -> npc("Brugsen will give an interesting lesson on the Grand", "Exchange and the Tutor will give a smaller, plain", "lesson.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = BobBarterDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.EXCHANGE_BOB_BARTER_6524)
}
