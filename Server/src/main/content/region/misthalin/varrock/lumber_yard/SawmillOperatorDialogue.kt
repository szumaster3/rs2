package content.region.misthalin.varrock.lumber_yard

import content.data.Quests
import content.global.skill.construction.item.PlankType
import core.api.*
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.dialogue.IfTopic
import core.game.dialogue.SkillDialogueHandler
import core.game.dialogue.Topic
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Sawmill Operator dialogue.
 * @author Vexia (original SawmillOperator)
 */
class SawmillOperatorDialogue : DialogueFile() {
    internal var saleCoins = 0

    override fun handle(componentID: Int, buttonID: Int) {
        npc = NPC(NPCs.POH_SAWMILL_OPP_4250)
        when (stage) {
            0 -> {
                val p = player ?: return
                val teak = amountInInventory(p, SPECIAL_TEAK) > 0
                val mahogany = amountInInventory(p, SPECIAL_MAHOGANY) > 0

                if (!teak && !mahogany) {
                    npcl(Chathead.FRIENDLY, "Hello. Do you want me to make some planks for you or would you be interested in some other housing supplies?")
                    stage = 1
                } else {
                    if (teak && mahogany) {
                        npcl(Chathead.FRIENDLY, "Those are some nice-looking logs you've got there! I'll give you 1300 for the special teak, and 3900 for the special mahogany.")
                    } else {
                        npcl(Chathead.FRIENDLY, "That's a nice-looking ${if (teak) "teak" else "mahogany"} log you have there! I'll give you ${if (teak) 1300 else 3900} for it.")
                    }
                    stage = 48
                }
            }

            1 -> showTopics(
                IfTopic("I have some questions about a cat.", 30, saleCoins == 0 && getQuestStage(player!!, Quests.GERTRUDES_CAT.questName) in 1..99),
                Topic("Planks please!", 10),
                Topic("What kind of planks can you make?", 20),
                Topic("Can I buy some housing supplies?", 12),
                Topic("Nothing, thanks.", 41)
            )

            10 -> npc(Chathead.HALF_ASKING, "What kind of planks do you want?").also { stage++ }

            11 -> {
                val p = player ?: return
                val logs = intArrayOf(
                    Items.LOGS_1511,
                    Items.OAK_LOGS_1521,
                    Items.TEAK_LOGS_6333,
                    Items.MAHOGANY_LOGS_6332
                )
                end()
                if (!anyInInventory(p, *logs)) {
                    sendDialogue(p, "You are not carrying any logs to cut into planks.")
                } else {
                    openInterface(p, Components.POH_SAWMILL_403)
                }
            }

            12 -> end().also {
                openNpcShop(player!!, NPCs.POH_SAWMILL_OPP_4250)
            }

            20 -> npc(Chathead.FRIENDLY, "I can make planks from wood, oak, teak and mahogany.", "I don't make planks from other woods as they're no", "good for making furniture.").also { stage++ }
            21 -> npc(Chathead.FRIENDLY, "Wood and oak are all over the place, but teak and", "mahogany can only be found in a few places like", "Karamja and Etceteria.").also { stage = 1 }

            30 -> npcl(Chathead.HALF_ASKING, "A cat? What makes you ask about that?").also { stage++ }
            31 -> playerl(Chathead.SAD, "I'm looking for a cat named Fluffs and my sources tell me she may be in your sawmill.").also { stage++ }
            32 -> npcl(Chathead.HALF_ASKING, "Your sources? Who's been talking about my sawmill behind my back? This is a business. We don't have animals on the premises.").also { stage = 1 }

            48 -> {
                val p = player ?: return
                stage = 50
                when {
                    check(p, SPECIAL_MAHOGANY) -> {
                        npcl(Chathead.HALF_ASKING, "...Or, I could convert the rest of your regular teak and mahogany logs into planks, in exchange for two special mahogany logs.")
                    }

                    check(p, SPECIAL_TEAK) -> {
                        npcl(Chathead.HALF_ASKING, "...Or, I could convert the rest of your regular teak logs into planks, in exchange for two special teak logs.")
                    }

                    else -> handle(componentID, buttonID)
                }
            }

            50, 58 -> {
                val p = player ?: return
                showTopics(
                    Topic("Sell special logs.", 60, true),
                    IfTopic("Convert teak logs.", 61, check(p, SPECIAL_TEAK), true),
                    IfTopic("Convert teak and mahogany logs.", 62, check(p, SPECIAL_MAHOGANY), true),
                    IfTopic("Why do you want these logs so bad?", 59, stage == 50),
                    Topic("Nothing.", 64),
                    title = "What would you like to do?"
                )
            }

            59 -> player(Chathead.HALF_ASKING, "Why do you want these logs so bad?").also { stage = 51 }
            51 -> npc(Chathead.FRIENDLY, "Well, as you can see, they've got a rather unique grain", "pattern.").also { stage++ }
            52 -> npc(Chathead.FRIENDLY, "To the right buyer they're priceless.").also { stage++ }
            53 -> player(Chathead.HALF_ASKING, "So, who might this buyer be?").also { stage++ }
            54 -> npc(Chathead.FRIENDLY, "Oh it's Mister Terr-").also { stage++ }
            55 -> npc(Chathead.FRIENDLY, "Hey. Wait a minute...").also { stage++ }
            56 -> npc(Chathead.FRIENDLY, "Ha ha! I'll not let you cut me out of this transaction.").also { stage++ }
            57 -> npc(Chathead.FRIENDLY, "So, shall we talk business?").also { stage++ }

            60 -> {
                val p = player ?: return
                end()
                offer(p)
            }

            61, 62 -> {
                val p = player ?: return
                val special = if (stage == 61) SPECIAL_TEAK else SPECIAL_MAHOGANY
                val wood = if (special == SPECIAL_TEAK) "teak" else "mahogany"

                if (exchange(p, special)) {
                    val logs = if (special == SPECIAL_TEAK) "teak" else "teak and mahogany"
                    val plank = if (special == SPECIAL_TEAK) PlankType.TEAK.plank else PlankType.MAHOGANY.plank
                    // https://youtu.be/FO_diqJyXQo?si=_j3KQOgGAqzL6iwR
                    sendItemDialogue(p, plank, "The vendor takes two special $wood logs and converts all of your regular $logs logs into planks.")
                } else {
                    npc(Chathead.FRIENDLY, "Sorry, I couldn't convert your logs.")
                }
                stage = 64
            }

            63 -> {
                sendItemDialogue(player!!, Items.COINS_8898, "The vendor hands you $saleCoins coins.")
                stage = 64
            }

            64 -> npc(Chathead.FRIENDLY, "Now, is there anything else you wanted?").also { stage = 1 }
            41 -> npc(Chathead.FRIENDLY, "Well, come back when you want some. You can't get", "good quality planks anywhere but here!").also { stage = END_DIALOGUE }
        }
    }

    private fun check(player: Player, id: Int): Boolean =
        amountInInventory(player, id) >= 2

    internal fun offer(player: Player, selectedId: Int? = null) {
        val teak = (selectedId == null || selectedId == SPECIAL_TEAK) &&
                amountInInventory(player, SPECIAL_TEAK) > 0

        val mahogany = (selectedId == null || selectedId == SPECIAL_MAHOGANY) &&
                amountInInventory(player, SPECIAL_MAHOGANY) > 0

        val products = when {
            teak && mahogany -> arrayOf(Item(SPECIAL_TEAK), Item(SPECIAL_MAHOGANY))
            teak -> arrayOf(Item(SPECIAL_TEAK))
            mahogany -> arrayOf(Item(SPECIAL_MAHOGANY))
            else -> return
        }

        object : SkillDialogueHandler(player, SkillDialogue.SELL_OPTION, *products) {
            override fun create(amount: Int, index: Int) {
                sell(player, products[index].id, amount)
            }
        }.open()
    }

    /**
     * Sells special logs to the Sawmill Operator for coins.
     */
    private fun sell(player: Player, id: Int, amount: Int) {
        val price = when (id) {
            SPECIAL_TEAK -> 1300
            SPECIAL_MAHOGANY -> 3900
            else -> return
        }

        val quantity = minOf(amount, amountInInventory(player, id))
        if (quantity <= 0) return

        val coins = quantity * price

        if (!inventoryTransaction(player) {
                removeItem(id, quantity) && addItem(Items.COINS_995, coins)
            }) {
            return
        }

        openDialogue(player, SawmillOperatorDialogue().apply {
            saleCoins = coins
            stage = 63
        })
    }

    /**
     * Exchanges two special logs for free conversion of eligible regular logs.
     */
    private fun exchange(player: Player, special: Int): Boolean {
        if (!check(player, special)) return false

        val teak = amountInInventory(player, Items.TEAK_LOGS_6333)
        val mahogany = if (special == SPECIAL_MAHOGANY)
            amountInInventory(player, Items.MAHOGANY_LOGS_6332)
        else 0

        if (teak == 0 && mahogany == 0) return false

        return inventoryTransaction(player) {
            removeItem(special, 2) &&
                    (teak == 0 || removeItem(Items.TEAK_LOGS_6333, teak)) &&
                    (mahogany == 0 || removeItem(Items.MAHOGANY_LOGS_6332, mahogany)) &&
                    (teak == 0 || addItem(PlankType.TEAK.plank, teak)) &&
                    (mahogany == 0 || addItem(PlankType.MAHOGANY.plank, mahogany))
        }
    }

    companion object {
        private const val SPECIAL_TEAK = Items.SPECIAL_TEAK_LOG_15289
        private const val SPECIAL_MAHOGANY = Items.SPECIAL_MAHOGANY_LOG_15290

        internal val SPECIAL_LOG_IDS = intArrayOf(SPECIAL_TEAK, SPECIAL_MAHOGANY)
    }
}