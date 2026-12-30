package content.region.kandarin.camelot.quest.merlins_crystal.dialogue

import content.data.GameAttributes
import core.api.sendDialogue
import core.api.removeItem
import core.api.addItemOrDrop
import core.api.inInventory
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Candle Maker dialogue.
 *
 * # Relations
 * - [Merlin Crystal][content.region.kandarin.camelot.quest.merlins_crystal.MerlinCrystal]
 * @author 'Vexia (original CandleMakerDialogue)
 * @author Splinter (original CandleMakerDialogue)
 */
class CandleMakerDialogueFile : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.CANDLE_MAKER_562)

        when (stage) {
            0 -> {
                if (player!!.getAttribute(GameAttributes.ATTR_STATE_TALK_CANDLE, false) == false) {
                    npcl(Chathead.NEUTRAL, "Hi! Would you be interested in some of my fine candles?")
                    stage++
                } else {
                    npcl(Chathead.THINKING, "Have you got any wax yet?")

                    if (inInventory(player!!, Items.BUCKET_OF_WAX_30)) {
                        stage = 25
                    } else {
                        stage = 20
                    }
                }
            }

            1 -> showTopics(
                Topic(Chathead.NEUTRAL, "Have you got any black candles?", 2),
                Topic(Chathead.NEUTRAL, "Yes please.", 10),
                Topic(Chathead.NEUTRAL, "No thank you.", END_DIALOGUE),
            )

            2 -> npcl(Chathead.AFRAID, "BLACK candles???").also { stage++ }
            3 -> npcl(Chathead.THINKING, "Hmmm. In the candle making trade, we have a tradition that it's very bad luck to make black candles.").also { stage++ }
            4 -> npcl(Chathead.THINKING, "VERY bad luck.").also { stage++ }
            5 -> playerl(Chathead.NEUTRAL, "I will pay good money for one...").also { stage++ }
            6 -> npcl(Chathead.THINKING, "I still dunno...").also { stage++ }
            7 -> npcl(Chathead.THINKING, "Tell you what. I'll supply you with a black candle...").also { stage++ }
            8 -> npcl(Chathead.THINKING, "IF you can bring me a bucket FULL of wax.").also {
                player!!.setAttribute(GameAttributes.ATTR_STATE_TALK_CANDLE, true)
                stage = END_DIALOGUE
            }

            10 -> {
                end()
                npc!!.openShop(player)
            }

            20 -> playerl(Chathead.NEUTRAL, "Nope, not yet.").also { stage = END_DIALOGUE }

            25 -> playerl(Chathead.NEUTRAL, "Yes, I have some now.").also { stage++ }
            26 -> {
                if (removeItem(player!!, Items.BUCKET_OF_WAX_30)) {
                    addItemOrDrop(player!!, Items.BLACK_CANDLE_38)
                    player!!.setAttribute(GameAttributes.ATTR_STATE_TALK_CANDLE, false)
                    sendDialogue(player!!, "You exchange the wax with the candle maker for a black candle.")
                } else {
                    playerl(Chathead.NEUTRAL, "I don't have any wax with me.")
                }
                stage = END_DIALOGUE
            }
        }
    }
}
