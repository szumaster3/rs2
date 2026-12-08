package content.global.skill.cooking

import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.SkillDialogueHandler
import core.game.dialogue.SkillDialogueHandler.SkillDialogue
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.tools.START_DIALOGUE
import shared.consts.Items

/**
 * Represents the cooking dialogue.
 * @author Ceikry
 * @author bushtail - fixing it up
 */
class CookingDialogue(vararg val args: Any) : DialogueFile() {

    /**
     * Represents the raw item used for cooking.
     */
    var initial = 0

    /**
     * Represents the product item (e.g., cooked food or sinew).
     */
    var product = 0

    /**
     * Represents the scenery (object) used for cooking, like a fire or a stove.
     */
    var scenery: Scenery? = null

    /**
     * Whether the sinew drying option is enabled.
     */
    private var isSinew = false

    /**
     * Optional item ID, used when sinew cooking is triggered.
     */
    var itemId = 0

    /**
     * Handles interaction logic for the dialogue interface.
     *
     * @param componentID The id of the component.
     * @param buttonID The id of the button clicked by the player.
     */
    override fun handle(componentID: Int, buttonID: Int) {
        when (stage) {
            START_DIALOGUE -> {
                when (args.size) {
                    2 -> {
                        initial = args[0] as Int
                        if (CookableItems.intentionalBurn(initial)) {
                            // Intentional burning case
                            product = CookableItems.getIntentionalBurn(initial).id
                        } else {
                            product = CookableItems.forId(initial)!!.cooked
                        }
                        scenery = args[1] as Scenery
                    }

                    5 -> {
                        initial = args[0] as Int
                        product = args[1] as Int
                        isSinew = args[2] as Boolean
                        scenery = args[3] as Scenery
                        itemId = args[4] as Int
                        if (isSinew) {
                            options("Dry the meat into sinew", "Cook the meat")
                            stage = if (amountInInventory(player!!, initial) > 1) 100 else 101
                            return
                        }
                    }
                }
                display()
            }

            100 -> {
                when (buttonID) {
                    1 -> {
                        product = Items.SINEW_9436
                        display()
                    }

                    2 -> {
                        product = CookableItems.forId(initial)!!.cooked
                        display()
                    }
                }
            }

            101 -> {
                when (buttonID) {
                    1 -> {
                        end()
                        CookingRewrite.cook(player!!, scenery, initial, Items.SINEW_9436, 1)
                    }

                    2 -> {
                        end()
                        CookingRewrite.cook(player!!, scenery, initial, CookableItems.forId(initial)!!.cooked, 1)
                    }
                }
            }
        }
    }

    /**
     * Opens the native production dialogue with cooking operations.
     */
    fun display() {
        val p = player ?: return
        val raw = initial
        val result = product
        val source = scenery ?: return
        end()
        if (p.dialogueInterpreter.dialogue != null) return

        val roast = when (raw) {
            Items.BARLEY_6006, Items.SKEWERED_CHOMPY_7230, Items.SKEWERED_RABBIT_7224,
            Items.SKEWERED_BIRD_MEAT_9984, Items.SKEWERED_BEAST_9992 -> true
            else -> false
        }
        val type = if (roast) SkillDialogue.ROAST_ONE_OPTION else SkillDialogue.COOK_ONE_OPTION
        object : SkillDialogueHandler(p, type, Item(raw)) {
            override val amountTitle = if (roast) "How many would you like to roast?" else "How many would you like to cook?"

            override fun getAll(index: Int): Int = amountInInventory(p, raw)

            override fun create(amount: Int, index: Int) {
                val count = amount.coerceAtMost(amountInInventory(p, raw))
                if (count > 0) CookingRewrite.cook(p, source, raw, result, count)
            }
        }.open()
    }
}
