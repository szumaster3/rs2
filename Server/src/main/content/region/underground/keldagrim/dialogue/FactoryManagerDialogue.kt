package content.region.underground.keldagrim.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.START_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Factory Manager dialogue.
 */
@Initializable
class FactoryManagerDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            START_DIALOGUE -> npcl(Chathead.OLD_ANGRY1, "Don't bother me, can't you see I'm busy?").also { stage++ }
            1 -> playerl(Chathead.HALF_ASKING, "No, I can't... can I go into the factory?").also { stage++ }
            2 -> npcl(Chathead.OLD_NORMAL, "You can go in. The Consortium, in their infinite wisdom, has decided to open up the factory to all and sundry.").also { stage++ }
            3 -> playerl(Chathead.HALF_ASKING, "How come?").also { stage++ }
            4 -> npcl(Chathead.OLD_NORMAL, "We've built a new blast furnace and always have a shortage of people to work on it.").also { stage++ }
            5 -> playerl(Chathead.FRIENDLY, "I'll have a look, thanks.").also { stage++ }
            6 -> npcl(Chathead.OLD_NORMAL, "Just don't go causing any trouble, I still run this factory!").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = FactoryManagerDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.DWARF_CITY_FACTORY_GUARD_2171)
}
