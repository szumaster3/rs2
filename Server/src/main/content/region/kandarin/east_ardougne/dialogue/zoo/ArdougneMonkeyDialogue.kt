package content.region.kandarin.east_ardougne.dialogue.zoo

import core.api.inEquipment
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Ardougne Monkey dialogue.
 * @author qmqz (original MonkeyChildThingZooDialogue)
 */
@Initializable
class ArdougneMonkeyDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        if (!inEquipment(player, Items.MSPEAK_AMULET_4021, 1)) {
            npc(Chathead.OLD_LAUGH1, "Eeekeek ookeek!").also { stage = END_DIALOGUE }
        } else {
            var a = 1..5
            when (a.random()) {
                1 -> npc(Chathead.OLD_LAUGH1, "Arr!").also { stage = 10 }
                2 -> npcl(Chathead.OLD_LAUGH1, "Let me go, can't ye hear them? Howlin' in the dark...").also { stage = 20 }
                3 -> npcl(Chathead.OLD_DEFAULT, "I'm not goin' back in that brewery, not fer all the Bitternuts I can carry!").also { stage = END_DIALOGUE }
                4 -> npc(Chathead.OLD_DEFAULT, "Are ye here for...the stuff?").also { stage = 30 }
                5 -> npc(Chathead.OLD_DISTRESSED, "Arr! Yer messin with me monkey plunder!").also { stage = 40 }
            }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            10 -> player(Chathead.JOLLY, "Arr!").also { stage++ }
            11 -> npc(Chathead.OLD_LAUGH1, "Arr!").also { stage++ }
            12 -> player(Chathead.JOLLY, "Arr!").also { stage++ }
            13 -> npc(Chathead.OLD_LAUGH1, "Arr!").also { stage++ }
            14 -> player(Chathead.JOLLY, "Arr!").also { stage++ }
            15 -> npc(Chathead.OLD_LAUGH1, "Arr!").also { stage++ }
            16 -> player(Chathead.JOLLY, "Arr!").also { stage++ }
            17 -> npc(Chathead.OLD_LAUGH1, "Bored now...").also { stage = END_DIALOGUE }

            20 -> player(Chathead.ASKING, "What do you mean?").also { stage++ }
            21 -> npc(Chathead.OLD_DISTRESSED, "I'm not hangin' around te be killed!").also { stage++ }
            22 -> npc(Chathead.OLD_DISTRESSED, "The Horrors, the Horrors!").also { stage = END_DIALOGUE }

            30 -> player(Chathead.ASKING, "What?").also { stage++ }
            31 -> npc(Chathead.OLD_DEFAULT, "You know...the 'special' bananas?").also { stage++ }
            32 -> player(Chathead.ASKING, "No... why do you ask?").also { stage++ }
            33 -> npc(Chathead.OLD_SAD, "No reason. Have a nice day.").also { stage = END_DIALOGUE }

            40 -> player(Chathead.ASKING, "What?").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = ArdougneMonkeyDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.BREW_MONKEY_4363)
}
