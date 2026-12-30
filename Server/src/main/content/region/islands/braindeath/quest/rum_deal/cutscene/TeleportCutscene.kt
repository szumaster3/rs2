package content.region.islands.braindeath.quest.rum_deal.cutscene

import content.region.islands.braindeath.quest.rum_deal.dialogue.CaptainBraindeathDialogue
import core.api.*
import core.game.activity.Cutscene
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Graphics
import shared.consts.Music
import shared.consts.NPCs

class TeleportCutscene(player: Player) : Cutscene(player) {

    override fun setup() {
        setExit(Location(2144, 5108, 1))
        if (player.settings.isRunToggled) {
            player.settings.toggleRun()
        }
        loadRegion(8527)
        addNPC(CAPTAIN, 6, 7, Direction.NORTH)
    }

    override fun runStage(stage: Int) {
        when (stage) {
            0 -> {
                fadeToBlack()
                setMinimapState(player, 2)
                timedUpdate(6)
            }

            1 -> {
                teleport(player, 0, 4, 1)
                playAudio(player, Music.BLISTERING_BARNACLES_498)
                moveCamera(7, 4)
                rotateCamera(7, 6)
                fadeFromBlack()
                timedUpdate(4)
            }

            2 -> dialogueUpdate(CAPTAIN, Chathead.SAD, "Arrr... 'Tis lookin' bleak...")
            3 -> {
                sendNPCDialogue(player, PIRATE, "Cap'n!", Chathead.HAPPY)
                addNPC(PIRATE, 1, 4, Direction.NORTH_WEST)
                timedUpdate(3)
            }

            4 -> {
                sendNPCDialogue(player, PIRATE, "Good news Cap'n!", Chathead.HAPPY)
                timedUpdate(2)
            }

            5 -> {
                move(getNPC(PIRATE)!!, 0, 6)
                move(getNPC(PIRATE)!!, 0, 7)
                timedUpdate(4)
            }

            6 -> {
                face(getNPC(PIRATE)!!, getNPC(CAPTAIN)!!)
                face(getNPC(CAPTAIN)!!, getNPC(PIRATE)!!)
                dialogueUpdate(PIRATE, Chathead.HAPPY, "I found us a hero down by the docks!")
            }

            7 -> dialogueUpdate(CAPTAIN, Chathead.FRIENDLY, "Be they heroic, brave and true?")
            8 -> dialogueUpdate(PIRATE, Chathead.HAPPY, "Aye! They also be gullible, tied up and unconscious!")
            9 ->
                dialogueUpdate(
                    PIRATE,
                    Chathead.HAPPY,
                    "They were willing to help out some random stranger" +
                        "with a good enough sob story, so I smacked them with a" +
                        "bottle and rowed them over.",
                )

            10 -> dialogueUpdate(CAPTAIN, Chathead.HAPPY, "Brilliant! The island's location will remain a secret!")
            11 -> dialogueUpdate(CAPTAIN, Chathead.HAPPY, "Bring 'em here and wake 'em up.")
            12 -> {
                getNPC(CAPTAIN)!!.location.transform(Direction.NORTH)!!
                dialogueUpdate(CAPTAIN, Chathead.HAPPY, "We may make it through this yet...")
                setQuestStageNonmonotonic(player, 101, 2)
            }

            13 -> {
                endWithoutFade()
                openDialogue(player, CaptainBraindeathDialogue(1))
                sendGraphics(
                    Graphics(shared.consts.Graphics.STUNNED_1_80, 96),
                    player.location,
                )
            }
        }
    }

    companion object {
        const val CAPTAIN = NPCs.DEAL_CAPTIAN_BRAINDEATH_2827
        const val PIRATE = NPCs.DEAL_ISLAND_PETE_2826
    }
}
