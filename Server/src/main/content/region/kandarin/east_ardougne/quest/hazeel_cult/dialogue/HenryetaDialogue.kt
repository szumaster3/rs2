package content.region.kandarin.east_ardougne.quest.hazeel_cult.dialogue

import content.data.Quests

import core.api.getAttribute
import core.api.getQuestStage
import core.api.sendMessage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.NPCs

@Initializable
class HenryetaDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        val questStage = getQuestStage(player!!, Quests.HAZEEL_CULT.questName)

        when {
            (questStage == 0) -> {
                when (stage) {
                    0 -> npcl(Chathead.FRIENDLY, "Oh, hello. If you wish to look around the Carnillean family home please refrain from touching anything with those grubby hands of yours.").also { stage = END_DIALOGUE }
                }
            }

            (questStage in 0..2) -> {
                when (stage) {
                    0 -> npcl(Chathead.FRIENDLY, "Oh, hello. I'm afraid I'm not very presentable at the moment. I've been under incredible stress of late! It's ruining my complexion!").also { stage++ }
                    1 -> playerl(Chathead.FRIENDLY, "Why? What's wrong?").also { stage++ }
                    2 -> npcl(Chathead.FRIENDLY, "It's those awful cultists! I just don't feel safe here anymore!").also { stage = END_DIALOGUE }
                }
            }

            (questStage == 3) -> {
                when (stage) {
                    0 -> {
                        if (getAttribute(player, "hazeelcult:mahjarrat", false) && !getAttribute(player, "hazeelcult:carnillean", false)) {
                            playerl(Chathead.FRIENDLY, "Hello.").also { stage++ }
                        } else {
                            sendMessage(player, "They aren't interested in talking to you.").also {
                                stage = END_DIALOGUE
                            }
                        }
                    }

                    1 -> npcl(Chathead.SAD, "Those hooligans! They slaughtered my precious Scruffy! I shall never recover! I am emotionally scarred for life!").also { stage = END_DIALOGUE }
                    2 -> playerl(Chathead.NEUTRAL, "Yeah... Hopefully someone finds them soon.").also { stage = END_DIALOGUE }
                }
            }

            (questStage == 100) -> when (stage) {
                0 -> {
                    if (getAttribute(player, "hazeelcult:mahjarrat", false) && !getAttribute(
                            player, "hazeelcult:carnillean", false
                        )
                    ) {
                        playerl(Chathead.FRIENDLY, "Hello.").also { stage = 1 }
                    } else {
                        playerl(Chathead.FRIENDLY, "Hello.").also { stage = 3 }
                    }
                }

                1 -> npcl(
                    Chathead.HALF_ASKING,
                    "Oh, it's you. I'm very disappointed that you never found those awful cultists. You're quite useless really, aren't you?"
                ).also { stage++ }

                2 -> playerl(Chathead.HAPPY, "Yup, I guess I am.").also { stage = END_DIALOGUE }
                3 -> npcl(
                    Chathead.FRIENDLY,
                    "Hello again adventurer! Since you dealt with those horrible hooligan cultists, things have vastly improved for us around here!"
                ).also { stage++ }

                4 -> playerl(Chathead.HAPPY, "My pleasure, Lady Henryeta.").also { stage = END_DIALOGUE }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.CARNILLEAN_WIFE_889)
}
