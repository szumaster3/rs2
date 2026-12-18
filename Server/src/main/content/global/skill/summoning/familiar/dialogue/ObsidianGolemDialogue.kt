package content.global.skill.summoning.familiar.dialogue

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
 * Represents the Obsidian Golem familiar dialogue.
 */
@Initializable
class ObsidianGolemDialogue : Dialogue {

    private var branch = -1

    override fun newInstance(player: Player?): Dialogue = ObsidianGolemDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        npc = args[0] as NPC

        if (inEquipment(player, Items.FIRE_CAPE_6570, 1)) {
            branch = 0
            stage = 0
            npcl(Chathead.CHILD_NEUTRAL, "Truly, you are a powerful warrior, Master!")
            return true
        }

        branch = (Math.random() * 3).toInt() + 1
        stage = 0

        when (branch) {
            1 -> npcl(Chathead.CHILD_NEUTRAL, "How many foes have you defeated, Master?")
            2 -> npcl(Chathead.CHILD_NEUTRAL, "Master! We are truly a mighty duo!")
            3 -> npcl(Chathead.CHILD_NEUTRAL, "Do you ever doubt your programming, Master?")
        }

        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (branch) {
            0 -> when (stage) {
                0 -> npcl(Chathead.CHILD_NEUTRAL, "Let us go forth and prove our strength, Master!").also { stage++ }
                1 -> playerl(Chathead.HALF_ASKING, "Where would you like to prove it?").also { stage++ }
                2 -> npcl(Chathead.CHILD_NEUTRAL, "The caves of the TzHaar are filled with monsters for us to defeat, Master! TzTok-Jad shall quake in his slippers!").also { stage++ }
                3 -> playerl(Chathead.HALF_ASKING, "Have you ever met TzTok-Jad?").also { stage++ }
                4 -> npcl(Chathead.CHILD_NEUTRAL, "Alas, Master, I have not. No Master has ever taken me to see him.").also { stage = END_DIALOGUE }
            }

            1 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "Quite a few, I should think.").also { stage++ }
                1 -> npcl(Chathead.CHILD_NEUTRAL, "Was your first foe as mighty as the volcano, Master?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Um, not quite.").also { stage++ }
                3 -> npcl(Chathead.CHILD_NEUTRAL, "I am sure it must have been a deadly opponent, Master!").also { stage++ }
                4 -> player(Chathead.FRIENDLY, "*Cough*", "It might have been a chicken.", "*Cough*").also { stage = END_DIALOGUE }
            }

            2 -> when (stage) {
                0 -> playerl(Chathead.HALF_ASKING, "Do you think so?").also { stage++ }
                1 -> npcl(Chathead.CHILD_NEUTRAL, "Of course, Master! I am programmed to believe so.").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Do you do anything you're not programmed to?").also { stage++ }
                3 -> npcl(Chathead.CHILD_NEUTRAL, "No, Master.").also { stage++ }
                4 -> playerl(Chathead.FRIENDLY, "I guess that makes things simple for you...").also { stage = END_DIALOGUE }
            }

            3 -> when (stage) {
                0 -> playerl(Chathead.FRIENDLY, "I don't have programming. I can think about whatever I like.").also { stage++ }
                1 -> npcl(Chathead.CHILD_NEUTRAL, "What do you think about, Master?").also { stage++ }
                2 -> playerl(Chathead.FRIENDLY, "Oh, simple things: the sound of one hand clapping, where the gods come from...Simple things.").also { stage++ }
                3 -> npcl(Chathead.CHILD_NEUTRAL, "Paradox check = positive. Error. Reboot.").also { stage = END_DIALOGUE }
            }
        }

        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_OBSIDIAN_GOLEM_7345, NPCs.LORE_OBSIDIAN_GOLEM_COMBAT_7346)
}
