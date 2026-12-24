package content.region.misthalin.lumbridge.dialogue

import content.region.misthalin.lumbridge.diary.LumbridgeAchievementDiary
import core.api.*
import core.game.dialogue.Chathead
import core.game.dialogue.DialogueFile
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

private const val BILL = NPCs.BEEFY_BILL_246
private val BANKABLE = intArrayOf(Items.RAW_BEEF_2132, Items.COWHIDE_1739, Items.POT_OF_FLOUR_1933)
private const val CHAROS = Items.RING_OF_CHAROS_A_6465

class BeefyBillPlugin : InteractionListener {
    override fun defineListeners() {
        on(BILL, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, BeefyBillDialogue(), node.asNpc())
            return@on true
        }
        on(BILL, IntType.NPC, "trade") { player, _ ->
            openNpcShop(player, BILL)
            return@on true
        }
        onUseWith(IntType.NPC, BANKABLE, BILL) { player, used, node ->
            openDialogue(player, BeefyBillBankDialogue(used.id), node.asNpc())
            return@onUseWith true
        }
    }
}

class BeefyBillDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            0 -> npcl(Chathead.FRIENDLY, "Beefy Bill at your service! I can bank your beef, your cowhides and your flour, and I've got other stuff for trade. What's it to be?").also { stage = 1 }
            1 -> options("Let's trade.", "I want you to bank things for me.", "Who are you?", "I'll have a think about it.").also { stage = 2 }
            2 -> choose(buttonID, intArrayOf(90, 10, 20, 40))
            10 -> npcl(Chathead.FRIENDLY, "Excellent. Just hand me the items, and I'll work out a price for you. I charge a 10% commission.").also { stage = END_DIALOGUE }
            20 -> npcl(Chathead.FRIENDLY, "I'm Beefy Bill, specialist meat transporter and general merchant.").also { stage = 21 }
            21 -> npcl(Chathead.FRIENDLY, "People bring me their beef, cowhides and flour, and I transport it all to the bank, keeping a mere 10% for my services. I also have stuff for sale.").also { stage = 22 }
            22 -> options("I want you to bank things for me.", "Let's trade.", "How do you pull your wagon?", "I'll have a think about it.").also { stage = 23 }
            23 -> choose(buttonID, intArrayOf(10, 90, 30, 40))
            30 -> npcl(Chathead.FRIENDLY, "Oh, I don't pull it myself! I use cattle to pull it for me.").also { stage = 31 }
            31 -> options("Isn't that disgusting?", "I want you to bank things for me.", "Let's trade.", "I'll have a think about it.").also { stage = 32 }
            32 -> choose(buttonID, intArrayOf(33, 10, 90, 40))
            33 -> npcl(Chathead.NEUTRAL, "Oh, stop being naive! I'm not letting your petty personal ethics stand in the way of my right to run a successful business.").also { stage = 34 }
            34 -> npcl(Chathead.NEUTRAL, "Now, do you want my services or not?").also { stage = 1 }
            40 -> npcl(Chathead.NEUTRAL, "Don't waste too much time thinking; time is money.").also { stage = END_DIALOGUE }
            90 -> { end(); openNpcShop(player!!, BILL) }
        }
    }

    private fun choose(button: Int, stages: IntArray) {
        stage = stages.getOrNull(button - 1) ?: return
        handle(0, 0)
    }
}

class BeefyBillBankDialogue(private val itemId: Int) : DialogueFile() {
    private data class Offer(val bank: Int, val fee: Int)
    private var offers = emptyList<Offer?>()

    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        when (stage) {
            0 -> {
                if (itemId !in BANKABLE) {
                    npcl(Chathead.NEUTRAL, "Sorry, I don't transport that sort of thing.")
                    stage = END_DIALOGUE
                    return
                }
                val amount = amountInInventory(p, itemId)
                val fees = when {
                    amount <= 11 -> listOf(1)
                    amount <= 22 -> listOf(1, 2)
                    else -> listOf(2, 3)
                }
                val paid = fees.map { fee -> Offer(minOf(amount - fee, fee * 10), fee) }.filter { it.bank > 0 }
                offers = paid + listOf(null) + if (amount > 0 && inEquipment(p, CHAROS)) listOf(Offer(amount, 0)) else emptyList()
                if (offers.size == 1) {
                    npcl(Chathead.NEUTRAL, "You don't have enough items for my commission.")
                    stage = END_DIALOGUE
                    return
                }
                val labels = offers.map { offer ->
                    when {
                        offer == null -> "Forget it."
                        offer.fee == 0 -> "[Charm] Bank ${offer.bank}, Bill keeps 0."
                        else -> "Bank ${offer.bank}, Bill keeps ${offer.fee}."
                    }
                }
                sendOptions(p, "Bill keeps 1 item out of every 10:", *labels.toTypedArray())
                stage = 1
            }
            1 -> {
                val offer = offers.getOrNull(buttonID - 1)
                if (offer == null) { end(); return }
                val total = offer.bank + offer.fee
                if (amountInInventory(p, itemId) < total || (offer.fee == 0 && !inEquipment(p, CHAROS))) {
                    end(); return
                }
                val banked = Item(itemId, offer.bank)
                if (!p.bank.hasSpaceFor(banked)) {
                    sendMessage(p, "You don't have enough space in your bank.")
                    end(); return
                }
                if (!removeItem(p, Item(itemId, total))) { end(); return }
                if (!p.bank.add(banked)) {
                    addItemOrDrop(p, itemId, total)
                    end(); return
                }

                finishDiaryTask(
                    p,
                    DiaryType.LUMBRIDGE,
                    2,
                    LumbridgeAchievementDiary.Companion.MediumTasks.BEEFY_BILL_BANK_ITEMS
                )

                npcl(Chathead.FRIENDLY, if (offer.fee == 0) "Um...okay, I suppose I'll do it for free." else "Pleasure doing business with ya, mate!")
                stage = END_DIALOGUE
            }
        }
    }
}
