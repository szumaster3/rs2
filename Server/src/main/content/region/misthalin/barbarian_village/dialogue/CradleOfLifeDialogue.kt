package content.region.misthalin.barbarian_village.dialogue

import core.api.*
import core.game.container.Container
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.emote.Emotes
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Items

/**
 * Represents the Cradle of life dialogue.
 * @author 'Vexia
 */
class CradleOfLifeDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        if (player.getSavedData().globalData.getStrongHoldRewards()[3] &&
            player.getSavedData().globalData.getStrongHoldRewards()[2] &&
            player.getSavedData().globalData.getStrongHoldRewards()[1] &&
            player.getSavedData().globalData.getStrongHoldRewards()[0]
        ) {
            /*
             * Unlocks emotes for older accounts who don't have the previous level emotes.
             */
            unlockEmote(player, Emotes.FLAP)
            unlockEmote(player, Emotes.SLAP_HEAD)
            unlockEmote(player, Emotes.IDEA)
        }
        if (freeSlots(player) == 0 && !hasBoots()) {
            sendMessage(player, "You don't have enough inventory space.")
            end()
            return true
        }
        if (player.getSavedData().globalData.getStrongHoldRewards()[3]) {
            sendDialogueLines(
                player,
                "As your hand touches the cradle, you hear a voice in your head of a",
                "million dead adventurers....",
            )
            stage = 100
            return true
        }
        sendDialogueLines(
            player,
            "As your hand touches the cradle, you hear a voice in your head of a",
            "million dead adventurers....",
        )
        stage = 0
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                sendDialogue(player, "....welcome adventurer... you have a choice....")
                stage = 1
            }

            1 -> {
                sendDoubleItemDialogue(
                    player,
                    Items.FANCY_BOOTS_9005,
                    Items.FIGHTING_BOOTS_9006,
                    "You can choose between these two pair of boots.",
                )
                stage = 2
            }

            2 -> {
                sendDialogueLines(
                    player,
                    "They will both protect your feet exactly the same, however they look",
                    "very different. You can always come back and get another pair if",
                    "you lose them, or even swap them for the other style!",
                )
                stage = 4
            }

            4 -> {
                sendOptions(
                    player,
                    "Choose your style of boots",
                    "I'll take the colourful ones!",
                    "I'll take the fighting ones!",
                )
                stage = 5
            }

            5 ->
                when (buttonId) {
                    1 -> {
                        playerl(Chathead.HAPPY, "I'll take the colourful ones!")
                        if (!claimBoots(Items.FANCY_BOOTS_9005)) return true
                        unlockEmote(player, Emotes.STOMP)
                        stage = 6
                        player.getSavedData().globalData.getStrongHoldRewards()[3] = true
                    }

                    2 -> {
                        playerl(Chathead.HAPPY, "I'll take the fighting ones!")
                        if (!claimBoots(Items.FIGHTING_BOOTS_9006)) return true
                        unlockEmote(player, Emotes.STOMP)
                        player.getSavedData().globalData.getStrongHoldRewards()[3] = true
                        stage = 6
                    }
                }

            6 -> {
                sendDialogueLines(
                    player,
                    "Congratulations! You have succesfully navigated the Stronghold of",
                    "Security and learned to secure your account. You have unlocked",
                    "the 'Stamp Foot' emote. Remember to keep your account secure in",
                    "the future!",
                )
                stage = 7
            }

            7 -> end()
            100 ->
                if (!hasBoots()) {
                    sendDialogue(player, "You appear to have lost your boots!").also { stage = 101 }
                } else {
                    options("Yes, I'd like the other pair instead please!", "No thanks, I'll keep these!").also {
                        stage =
                            200
                    }
                }

            200 ->
                when (buttonId) {
                    1 ->
                        playerl(Chathead.HALF_GUILTY, "Yes, I'd like the other pair instead please!").also {
                            stage =
                                800
                        }
                    2 -> playerl(Chathead.HALF_GUILTY, "No thanks, I'll keep these!").also { stage = END_DIALOGUE }
                }

            800 -> {
                if (!swap(player.inventory)) {
                    if (!swap(player.equipment)) {
                        swap(player.bank)
                    }
                }
                end()
            }
            101 -> {
                sendDialogue(player, "....welcome adventurer... you have a choice....").also { stage = 1 }
            }
        }
        return true
    }

    private fun hasBoots(): Boolean = hasAnItem(player, Items.FANCY_BOOTS_9005, Items.FIGHTING_BOOTS_9006).container != null

    private fun claimBoots(id: Int): Boolean {
        if (hasBoots() || !addItem(player, id)) {
            end()
            sendMessage(player, if (hasBoots()) "You already have a pair of boots." else "You don't have enough inventory space.")
            return false
        }
        return true
    }

    private fun swap(container: Container): Boolean {
        if (container.contains(Items.FANCY_BOOTS_9005, 1)) {
            container.replace(Item(Items.FIGHTING_BOOTS_9006), container.getSlot(ITEMS[0]))
            return true
        }
        if (container.contains(Items.FIGHTING_BOOTS_9006, 1)) {
            container.replace(Item(Items.FANCY_BOOTS_9005), container.getSlot(ITEMS[1]))
            return true
        }
        return false
    }

    override fun getIds(): IntArray = intArrayOf(96873)

    companion object {
        private val ITEMS = arrayOf(Item(Items.FANCY_BOOTS_9005, 1), Item(Items.FIGHTING_BOOTS_9006, 1))
    }
}
