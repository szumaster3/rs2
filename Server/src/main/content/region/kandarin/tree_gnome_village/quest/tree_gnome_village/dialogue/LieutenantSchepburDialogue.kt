package content.region.kandarin.tree_gnome_village.quest.tree_gnome_village.dialogue

import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class LieutenantSchepburDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC
        npcl(Chathead.OLD_DEFAULT, "Move into position lads! eh? Who are you and what do you want?").also { stage++ }
        return true
    }

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        when (stage) {
            0 -> npcl(Chathead.OLD_DEFAULT, "Move into position lads! eh? Who are you and what do you want?").also { stage++ }
            1 -> playerl(Chathead.ASKING, "Who are you then?").also { stage++ }
            2 -> npcl(Chathead.OLD_DEFAULT, "Lieutenant Schepbur, commanding officer of the new Armoured Tortoise Regiment.").also { stage++ }
            3 -> playerl(Chathead.FRIENDLY, "There's only two tortoises here, that's hardly a regiment.").also { stage++ }
            4 -> npcl(Chathead.OLD_DEFAULT, "This is just the beginning! Gnome breeders and trainers are already working to expand the number of units.").also { stage++ }
            5 -> npcl(Chathead.OLD_DEFAULT, "Soon we'll have hundreds of these beauties, nay thousands! And they will not only carry mages and archers but other fiendish weapons of destruction of gnome devising.").also { stage++ }
            6 -> npcl(Chathead.OLD_DEFAULT, "An army of giant tortoises will march upon this battlefield and rain the fire of our wrath upon all our enemies! Nothing will be able to stop us!").also { stage++ }
            7 -> playerl(Chathead.THINKING, "Oooookayy...... I'll leave you to it then....").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LIEUTENANT_SCHEPBUR_3817)
}
