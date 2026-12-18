package content.region.misthalin.barbarian_village.dialogue

import content.data.GameAttributes
import core.game.component.Component
import core.api.runTask
import core.api.sendMessage
import core.api.setAttribute
import core.game.dialogue.Dialogue
import core.game.dialogue.FaceAnim
import core.game.node.entity.player.Player
import core.game.world.GameWorld.settings
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import core.tools.secondsToTicks
import shared.consts.Components
import shared.consts.NPCs

/**
 * Represents the Guard dialogue.
 */
@Initializable
class GuardDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        val hasRead = player.savedData.globalData.hasReadPlaques()
        if (!hasRead) {
            npcl(FaceAnim.ANNOYED, "Ahem! Can I help you?")
        } else {
            npcl(FaceAnim.HALF_ASKING, "Can I help you?").also { stage = 10 }
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> player(FaceAnim.FRIENDLY, "I'd like to go up to the training centre, please.").also { stage++ }
            1 -> npc(FaceAnim.ANNOYED, "Sorry, citizen, you can't go up there.").also { stage++ }
            2 -> player(FaceAnim.HALF_ASKING, "Why not?").also { stage++ }
            3 -> npc(FaceAnim.NEUTRAL, "You must learn about player safety before entering the", "training centre.").also { stage++ }
            4 -> player(FaceAnim.HALF_ASKING, "Oh. How do I do that?").also { stage++ }
            5 -> npc(FaceAnim.NEUTRAL, "Each of these gublinches have been caught breaking the", "Rules of ${settings!!.name}. You should read the plaques on", "each of their cells to learn what they did wrong.").also { stage++ }
            6 -> player(FaceAnim.SAD, "Oh, right. I can enter the training centre once I have", "done that?").also { stage++ }
            7 -> npc(FaceAnim.NEUTRAL, "Yes. Once you have examined each of the plaques,", "come and speak to me and I will tell you about the", "Report Abuse function.").also { stage++ }
            8 -> npc(FaceAnim.NEUTRAL, "After that, I can let you into the training centre,", "upstairs.").also { stage++ }
            9 -> {
                player(FaceAnim.FRIENDLY, "Okay, thanks for the help.").also { stage = END_DIALOGUE }
                sendMessage(player, "You need to read the jail plaques before the guard will allow you upstairs.")
            }
            10 -> player(FaceAnim.FRIENDLY, "Can I go upstairs?").also { stage++ }
            11 -> npc(FaceAnim.NEUTRAL, "Yes citizen. Before you do, I am instructed to give", "you one final piece of information.").also { stage++ }
            12 -> player(FaceAnim.NEUTRAL, "Oh, okay then.").also { stage++ }
            13 -> npc(FaceAnim.NEUTRAL, "In your travels around ${settings!!.name}, should you find a", "player who acts in a way that breaks one of our rules,", "you should report them.").also { stage++ }
            14 -> npc(FaceAnim.NEUTRAL, "Reporting is very simple and easy to do. Simply click", "the Report Abuse button at the button of the screen", "and you will be shown of following screen:").also { stage++ }
            15 -> {
                val report = if (buttonId == 27) null else {
                    player.packetDispatch.sendVarcString(24, "")
                    player.interfaceManager.openModalPane(Component(Components.SNAPSHOT_MAIN_V2_594))
                }
                if (report == null) {
                    npc("Simply enter the player's name in the box and click the", "rule that the offender was breaking.").also { stage = 17 }
                    return true
                }
                val owner = player
                val session = owner.session
                stage = 16
                report.afterClose = {
                    if (owner.session === session && owner.dialogueInterpreter.dialogue === this && stage == 16) {
                        npc("Simply enter the player's name in the box and click the", "rule that the offender was breaking.")
                        stage = 17
                    }
                }
                runTask(owner, secondsToTicks(5)) {
                    if (owner.session === session && owner.interfaceManager.opened === report) {
                        owner.interfaceManager.close(report)
                    }
                }
            }

            16 -> npc("Simply enter the player's name in the box and click the", "rule that the offender was breaking.").also { stage++ }
            17 -> player(FaceAnim.HALF_ASKING, "Okay. Then what?").also { stage++ }
            18 -> npc(FaceAnim.HALF_GUILTY, "That's it! It really is that simple and it only takes a", "moment to do. Now you may enter the training", "centre. Good luck, citizen.").also { stage++ }
            19 -> {
                setAttribute(player, GameAttributes.PLAYER_SAFETY_TRAINING_CENTRE_ACCESS, true)
                player(FaceAnim.HALF_GUILTY, "Thanks!").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.SOPS_GUARDIAN_7142)
}
