package content.region.misthalin.varrock.lumber_yard.sawmill

import content.data.GameAttributes
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillTrainingArea.Companion.insideMill
import content.region.misthalin.varrock.lumber_yard.sawmill.SawmillJob.Companion.JILL
import core.api.getAttribute
import core.api.setAttribute
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.dialogue.IfTopic
import core.game.dialogue.Topic
import core.game.global.action.DoorActionHandler
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.tools.END_DIALOGUE

class OverseerDialogue(private val finishJob: Boolean = false) : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> {
                if (!finishJob) {
                    npc(Chathead.HALF_ASKING,"Yes? What do you want? I'm very busy!")
                    stage = 1
                    return
                }
                val job = SawmillJob(player!!)
                if (!job.complete) return end()
                showTopics(
                    Topic("Yes.", 40, true),
                    Topic("No.", END_DIALOGUE, true),
                    title = "Are you ready to complete this order?<br>(All planks remaining in the wagon will be submitted)",
                )
            }
            40 -> {
                val job = SawmillJob(player!!)
                val repeat = job.hasCompletedJob
                if (!job.deliver()) return end()
                if (repeat) npc(Chathead.FRIENDLY,"Ah, another order complete! There's plenty more to", "keep you busy")
                else npc(Chathead.FRIENDLY,"Good job! I'll fill in the paperwork and send them on", "their way.")
                stage = END_DIALOGUE
            }
            1 -> {
                val explained = getAttribute(player!!, GameAttributes.SAWMILL_TRAINING_GUIDE, false)
                showTopics(
                    IfTopic(Chathead.HALF_ASKING,"What is this place?", 3, !explained),
                    Topic(Chathead.HALF_ASKING,"Who are you?", 20),
                    Topic(Chathead.HALF_ASKING,"What should I be doing?", 30),
                    Topic(Chathead.NEUTRAL,if (explained) "Bye." else "Nothing, thanks.", END_DIALOGUE)
                )
            }
            3 -> npcl(Chathead.FRIENDLY,"This is the sawmill training area, where we take the more qualified woodcutters on work experience.").also { stage++ }
            4 -> player(Chathead.HALF_ASKING,"Work experience?").also { stage++ }
            5 -> npcl(Chathead.FRIENDLY,"Yeah. You work, you gain experience. You DO NOT gain planks, as I have to tell everyone.").also { stage++ }
            6 -> player(Chathead.HALF_ASKING,"Not even a few...").also { stage++ }
            7 -> npc(Chathead.FRIENDLY,"NO PLANKS!").also { stage++ }
            8 -> {
                player(Chathead.NEUTRAL,"Okay, okay.")
                setAttribute(player!!, GameAttributes.SAWMILL_TRAINING_GUIDE, true)
                stage = 1
            }
            20 -> npc(Chathead.FRIENDLY,"The name's Jill. I'm the sawmill overseer.").also { stage++ }
            21 -> player(Chathead.FRIENDLY,"Pleased to meet y-").also { stage++ }
            22 -> npc(Chathead.FRIENDLY,"I'm in charge of this place, so no fooling around!").also { stage = 1 }
            30 -> npcl(Chathead.FRIENDLY,"Well, first grab a job from the board. There's short and long jobs: pick whichever you fancy.").also { stage++ }
            31 -> npc(Chathead.FRIENDLY,"Then you stock up on wood from the piles and stack", "it in the hopper. The machine will do its magic and,", "before you know it, you'll have a stack of planks at", "the other end.").also { stage++ }
            32 -> npcl(Chathead.FRIENDLY,"Take these, with a saw, to the workbench to cut the planks you need.").also { stage++ }
            33 -> npcl(Chathead.FRIENDLY,"All the finished planks go straight into the cart, but you can take out any excess planks and use them for the next batch, if you like.").also { stage = END_DIALOGUE }
        }
    }
}

internal class SawmillExitDialogue(private val door: Scenery, private val origin: Location) : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> {
                npcl(JILL, Chathead.FRIENDLY, "You can't leave with sawmill wood in your inventory.")
                stage = 1
            }
            1 -> showTopics(
                Topic("Yes.", 2, true),
                Topic("No.", END_DIALOGUE, true),
                title = "Leave the sawmill and lose all your sawmill wood?",
            )
            2 -> {
                val p = player ?: return end()
                if (p.location != origin || p.isTeleporting || !insideMill(p) || !door.isActive) return end()
                val destination = DoorActionHandler.getEndLocation(p, door)
                end()
                if (!insideMill(destination)) DoorActionHandler.handleAutowalkDoor(p, door, destination)
            }
            END_DIALOGUE -> end()
        }
    }
}
