package content.region.asgarnia.falador.quest.recruitment_drive.dialogue

import content.region.asgarnia.falador.quest.recruitment_drive.RDUtils
import content.region.asgarnia.falador.quest.recruitment_drive.RecruitmentDrive
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.system.task.Pulse
import core.game.world.GameWorld
import shared.consts.Components
import shared.consts.NPCs
import shared.consts.Vars

/**
 * Represents the Lady Table dialogue.
 */
class LadyTableDialogue(private val state: Int = 0) : DialogueFile() {

    companion object {
        const val ATTRIBUTE_STATUES_READY = "rd:statues-ready"
        const val ATTRIBUTE_STATUES_ATTEMPT = "rd:statues-attempt"
    }

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.LADY_TABLE_2283)
        when (state) {
            1 -> handleTaskBegin()
            2 -> handleTaskFail()
        }
    }

    private fun handleTaskBegin() {
        when (stage) {
            0 -> {
                player!!.lock()
                player!!.faceLocation(location(2458, 4980, 0))
                removeAttributes(player!!, ATTRIBUTE_STATUES_READY, ATTRIBUTE_STATUES_ATTEMPT)
                setAttribute(player!!, "rd:statues", (1..12).random())
                setVarbit(player!!, Vars.VARBIT_RECIPE_FOR_DISASTER_STATUES_STATE_658, getAttribute(player!!, "rd:statues", 0))
                npcl(Chathead.FRIENDLY, "Welcome, ${player!!.name}. This room will test your observation skills.").also { stage++ }
            }
            1 -> npcl(Chathead.FRIENDLY, "Study the statues closely. There is one missing statue in this room.").also { stage++ }
            2 -> npcl(Chathead.FRIENDLY, "We will also mix the order up a little, to make things interesting for you!").also { stage++ }
            3 -> npcl(Chathead.FRIENDLY, "You have 10 seconds to memorise the statues... starting NOW!").also { stage++ }
            4 -> {
                end()
                player!!.unlock()
                startStatueMemorizationPulse()
            }
        }
    }

    private fun startStatueMemorizationPulse() {
        val participant = player ?: return
        val attempt = Any()
        setAttribute(participant, ATTRIBUTE_STATUES_ATTEMPT, attempt)
        GameWorld.Pulser.submit(
            object : Pulse(1, participant) {
                var counter = 0

                override fun pulse(): Boolean {
                    if (participant.location.regionId != 9805 ||
                        getAttribute<Any?>(participant, ATTRIBUTE_STATUES_ATTEMPT, null) !== attempt) return true
                    return when (counter++) {
                        16 -> {
                            openOverlay(participant, Components.FADE_TO_BLACK_120)
                            sendNPCDialogueLines(participant, NPCs.LADY_TABLE_2283, Chathead.FRIENDLY, true, "We will now dim the lights and bring the missing statue", "back in.")
                            false
                        }
                        23 -> {
                            setVarbit(participant, Vars.VARBIT_RECIPE_FOR_DISASTER_STATUES_STATE_658, 0)
                            openOverlay(participant, Components.FADE_FROM_BLACK_170)
                            setAttribute(participant, ATTRIBUTE_STATUES_READY, true)
                            removeAttribute(participant, ATTRIBUTE_STATUES_ATTEMPT)
                            sendNPCDialogue(participant, NPCs.LADY_TABLE_2283, "Please touch the statue you think has been added.", Chathead.FRIENDLY)
                            true
                        }
                        else -> false
                    }
                }
            },
        )
    }

    private fun handleTaskFail() {
        when (stage) {
            0 ->
                if (
                    getAttribute(player!!, RecruitmentDrive.stageFail, false) &&
                    !getAttribute(player!!, RecruitmentDrive.stagePass, false)
                ) {
                    setAttribute(player!!, RecruitmentDrive.stageFail, true)
                    npc(
                        Chathead.SAD,
                        "No... I am very sorry.",
                        "Apparently you are not up to the challenge.",
                        "I will return you where you came from, better luck in the",
                        "future."
                    )
                    stage++
                }
            1 -> {
                end()
                lock(player!!, 10)
                removeAttribute(player!!, SirReenItchoodDialogue.ATTRIBUTE_CLUE)
                setAttribute(player!!, RecruitmentDrive.stagePass, false)
                setAttribute(player!!, RecruitmentDrive.stageFail, false)
                RDUtils.failSequence(player!!)
            }
        }
    }
}
