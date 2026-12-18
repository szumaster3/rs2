package content.global.skill.summoning.familiar.dialogue.spirit

import core.api.animate
import core.api.inEquipment
import core.api.inInventory
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import java.util.*

/**
 * Represents the Spirit Cobra familiar dialogue.
 */
@Initializable
class SpiritCobraDialogue : Dialogue {

    private var branch = -1

    override fun newInstance(player: Player?): Dialogue = SpiritCobraDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC

        if (inInventory(player, Items.RING_OF_CHAROS_A_6465, 1) || inEquipment(player, Items.RING_OF_CHAROS_A_6465, 1)) {
            npcl(Chathead.CHILD_NEUTRAL, "You are under my power!")
            stage = 20
            branch = 4
            return true
        }

        branch = Random().nextInt(5)
        when (branch) {
            0 -> npcl(Chathead.CHILD_NEUTRAL, "Do we have to do thissss right now?")
            1 -> npcl(Chathead.CHILD_NEUTRAL, "You are feeling ssssleepy...")
            2 -> npcl(Chathead.CHILD_NEUTRAL, "I'm bored, do ssssomething to entertain me...")
            3 -> playerl(Chathead.FRIENDLY, "Your will is my command...")
            4 -> npcl(Chathead.CHILD_NEUTRAL, "I am king of the world!")
        }
        stage = 0
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "Yes, I'm afraid so."); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "You are under my sssspell..."); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "I will do as you ask..."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "Do we have to do thissss right now?"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "Not at all, I had just finished!"); stage = END_DIALOGUE }
                }
            }
            1 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "I am feeling sssso ssssleepy..."); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "You will bring me lotssss of sssstuff!"); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "What ssssort of sssstuff?"); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "What ssssort of sssstuff have you got?"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "All kindsss of sssstuff."); stage++ }
                    5 -> { npcl(Chathead.CHILD_NEUTRAL, "Then just keep bringing sssstuff until I'm ssssatissssfied!"); stage = END_DIALOGUE }
                }
            }
            2 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "Errr, I'm not here to entertain you, you know."); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "You will do as I assssk..."); stage = END_DIALOGUE }
                }
            }
            3 -> {
                when (stage) {
                    0 -> { npcl(Chathead.CHILD_NEUTRAL, "I'm bored, do ssssomething to entertain me..."); stage++ }
                    1 -> { playerl(Chathead.FRIENDLY, "I'll dance for you!");
                        end()
                        animate(player, Animations.EMOTE_DANCE_866, true)
                        stage = END_DIALOGUE
                    }
                }
            }
            4 -> {
                when (stage) {
                    0 -> { playerl(Chathead.FRIENDLY, "You know, I think there is a law against snakes being the king."); stage++ }
                    1 -> { npcl(Chathead.CHILD_NEUTRAL, "My will is your command..."); stage++ }
                    2 -> { playerl(Chathead.FRIENDLY, "I am yours to command..."); stage++ }
                    3 -> { npcl(Chathead.CHILD_NEUTRAL, "I am king of the world!"); stage++ }
                    4 -> { playerl(Chathead.FRIENDLY, "All hail King Serpentor!"); stage = END_DIALOGUE }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.SPIRIT_COBRA_6802, NPCs.SPIRIT_COBRA_6803)
}
