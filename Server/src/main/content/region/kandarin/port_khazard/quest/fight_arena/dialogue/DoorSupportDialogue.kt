package content.region.kandarin.port_khazard.quest.fight_arena.dialogue

import content.data.Quests

import content.data.GameAttributes
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.global.action.DoorActionHandler
import core.game.node.entity.npc.NPC
import core.game.node.scenery.Scenery
import shared.consts.NPCs

/**
 * Handles interaction with Fight Arena doors.
 */
class DoorSupportDialogue(
    private val door: Scenery
) : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.ARENA_LEADGUARD_257)
        val completeOptionalTask = getAttribute(player!!, GameAttributes.FIGHT_ARENA_OPTIONAL_KILL, false)

        val firstFaceLoc = location(2585, 3141, 0)
        val secondFaceLoc = location(2603, 3155, 0)

        when (stage) {
            0 -> {
                if (isQuestComplete(player!!, Quests.FIGHT_ARENA.questName)) {
                    val pronoun = if (player!!.isMale) "him" else "her"
                    val opponent = if (completeOptionalTask) "General" else "General's pet"
                    npcl(Chathead.ANGRY, "You're $pronoun! The one who beat the $opponent! Begone, murderer!")
                    stage = 3
                } else {
                    face(player!!, firstFaceLoc)
                    playerl(Chathead.NEUTRAL, "This door appears to be locked.")
                    stage++
                }
            }
            1 -> {
                face(player!!, secondFaceLoc)
                npcl(Chathead.NEUTRAL, "Nice observation guard. You could have just asked to be let in like a normal person.")
                stage++
            }
            2 -> {
                end()
                if (!DoorActionHandler.handleAutowalkDoor(player!!, door)) return
                if (getQuestStage(player!!, Quests.FIGHT_ARENA.questName) in 10..19) setQuestStage(player!!, Quests.FIGHT_ARENA.questName, 20)
            }
            3 -> end()
        }
    }
}
