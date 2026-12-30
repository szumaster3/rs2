package content.region.asgarnia.taverley.quest.wolf_whistle.dialogue

import content.data.GameAttributes
import content.data.Quests
import core.api.getAttribute
import core.api.isQuestComplete
import core.api.addItemOrDrop
import core.api.setAttribute
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.tools.END_DIALOGUE
import shared.consts.Items

/**
 * Represents the Stikkletrix dialogue.
 */
class StikkletrixDialogue : DialogueFile() {
        override fun handle(componentID: Int, buttonID: Int) {
            when (stage) {
                0 -> player(Chathead.EXTREMELY_SHOCKED, "This must be Stikkletrix.").also { stage++ }
                1 -> playerl(Chathead.SAD, "The poor fool didn't stand a chance against the wolves.").also { stage++ }
                2 -> player(Chathead.NEUTRAL, "Let's see what he has in his pack: three unfinished", "Strength potions, two burnt lobsters, a guam leaf with a", "footprint on it...").also {
                    stage++
                }

                3 -> player(Chathead.NEUTRAL, "and some wolf bones!").also {
                    val p = player!!
                    if (!getAttribute(p, GameAttributes.WOLF_WHISTLE_STIKKLEBRIX, false) &&
                        !isQuestComplete(p, Quests.WOLF_WHISTLE.questName)
                    ) {
                        addItemOrDrop(p, Items.WOLF_BONES_2859, 2)
                        setAttribute(p, GameAttributes.WOLF_WHISTLE_STIKKLEBRIX, true)
                    }
                    stage++
                }

                4 -> player(Chathead.NEUTRAL, "It looks he got enough wolf bones for Pikkupstix and", "then died. How tragic!").also { stage++ }
                5 -> player(Chathead.NEUTRAL, "Well, his sacrifice will not be in vain.").also { stage = END_DIALOGUE }
            }
        }
    }