package content.region.kandarin.port_khazard.quest.fight_arena.dialogue

import content.data.Quests

import core.api.inventoryTransaction
import core.api.addItemOrDrop
import core.api.getQuestStage
import core.api.removeItem
import core.api.sendMessage
import core.api.setQuestStage
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.Items.COINS_995
import shared.consts.NPCs

/**
 * Represents the Khazard Barman dialogue.
 *
 * # Relations
 * - [Fight Arena][content.region.kandarin.port_khazard.quest.fight_arena.FightArena]
 */
@Initializable
class KhazardBarmanDialogue(player: Player? = null) : Dialogue(player) {

    override fun handle(componentID: Int, buttonID: Int): Boolean {
        if (getQuestStage(player!!, Quests.FIGHT_ARENA.questName) in 50..100) {
            when (stage) {
                0 -> playerl(Chathead.HAPPY, "Hello.").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "Hi, what can I get you? We have a range of quality brews.").also { stage++ }
                2 -> options("I'll have a beer please.", "I'd like a Khali brew please.", "Got any news?").also { stage++ }
                3 -> when (buttonID) {
                    1 -> playerl(Chathead.NEUTRAL, "I'll have a beer please.").also { stage = 4 }
                    2 -> playerl(Chathead.NEUTRAL, "I'd like a Khali brew please.").also { stage = 7 }
                    3 -> playerl(Chathead.ASKING, "Got any news?").also { stage = 5 }
                }
                4 -> npcl(Chathead.FRIENDLY, "There you go, that's two gold coins.").also { stage = 8 }
                5 -> npcl(Chathead.NEUTRAL, "If you want to see the action around here you should visit the famous Khazard fight arena. I've seen some grand battles in my time. Ogres, goblins, even dragons have fought there.").also { stage++ }
                6 -> npcl(Chathead.WORRIED, "Although you have to feel sorry for some of the slaves sent in there.").also { stage = END_DIALOGUE }
                7 -> npcl(Chathead.FRIENDLY, "There you go, that's five gold coins. I suggest lying down before you drink it. That way you have less distance to collapse.").also { stage = 9 }
                8 -> {
                    if (removeItem(player!!, Item(COINS_995, 2))) {
                        end()
                        addItemOrDrop(player!!, Items.BEER_1917, 1)
                        stage = END_DIALOGUE
                    } else {
                        end()
                        playerl(Chathead.STRUGGLE, "Oh, I don't have enough money with me.").also { stage = END_DIALOGUE }
                    }
                }

                9 -> {
                    var paid = false
                    var space = false
                    val bought = inventoryTransaction(player!!) {
                        paid = removeItem(COINS_995, 5)
                        space = paid && addItem(Items.KHALI_BREW_77)
                        space
                    }
                    when {
                        !paid ->
                            playerl(Chathead.STRUGGLE, "Oh, I don't have enough money with me.").also { stage = END_DIALOGUE }
                        !space -> {
                            end()
                            sendMessage(player!!, "You need some free inventory space.")
                        }
                        else -> {
                            end()
                            if (bought && getQuestStage(player!!, Quests.FIGHT_ARENA.questName) in 50..59) {
                                setQuestStage(player!!, Quests.FIGHT_ARENA.questName, 60)
                            }
                        }
                    }
                }
            }
        } else {
            when (stage) {
                0 -> playerl(Chathead.HAPPY, "Hello. I'll have a beer please.").also { stage++ }
                1 -> npcl(Chathead.FRIENDLY, "There you go, that's two gold coins.").also { stage++ }
                2 -> {
                    end()
                    if (!removeItem(player!!, Item(COINS_995, 2))) {
                        playerl(Chathead.STRUGGLE, "Oh, I don't have enough money with me.")
                    } else {
                        addItemOrDrop(player!!, Items.BEER_1917, 1)
                    }
                }
            }
        }
        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.ANGOR_259)
}
