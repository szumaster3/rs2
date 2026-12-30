package content.region.kandarin.port_khazard.quest.fight_arena.dialogue

import content.data.Quests

import core.api.getQuestStage
import core.api.setQuestStage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

/**
 * Represents the Jeremy Servil dialogue.
 *
 * # Relations
 * - [Fight Arena][content.region.kandarin.port_khazard.quest.fight_arena.FightArena]
 */
@Initializable
class JeremyServilDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        npc = npc.getShownNPC(player)
        when (getQuestStage(player!!, Quests.FIGHT_ARENA.questName)) {
            in 20..39 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Hello.").also { stage++ }
                1 -> npcl(Chathead.CHILD_SAD, "Please " + (if (player!!.isMale) "Sir" else "Madam") + ", don't hurt me.").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Sshh. This uniform is a disguise. I'm here to help. Where do they keep the keys?").also { stage++ }
                3 -> npcl(Chathead.CHILD_SAD, "The guard always keeps hold of them.").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "Don't lose heart, I'll be back.").also { stage++ }
                5 -> {
                    end()
                    setQuestStage(player!!, Quests.FIGHT_ARENA.questName, 40)
                }
            }

            in 40..67 -> npcl(Chathead.CHILD_SAD, "The guard always keeps hold of them.").also { stage = END_DIALOGUE }
            68 -> npcl(Chathead.CHILD_NORMAL, "Please set me free, then we can find my dad.").also { stage = END_DIALOGUE }
            else -> npcl(Chathead.CHILD_SAD, "Please " + (if (player!!.isMale) "Sir" else "Madam") + ", don't hurt me.").also { stage = END_DIALOGUE }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.JEREMY_SERVIL_265)
}
