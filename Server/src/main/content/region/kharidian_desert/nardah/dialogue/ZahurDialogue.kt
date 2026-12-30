package content.region.kharidian_desert.nardah.dialogue

import content.global.skill.herblore.Herbs
import content.region.kharidian_desert.nardah.plugin.ZAHUR_DECANT_FEE
import content.region.kharidian_desert.nardah.plugin.ZahurDecantResult
import content.region.kharidian_desert.nardah.plugin.decantToThreeDoses
import core.api.getAttribute
import core.api.setAttribute
import core.game.dialogue.DialogueFile
import core.game.node.item.Item
import core.tools.END_DIALOGUE
import shared.consts.Items

/**
 * Represents Zahur's herb cleaning and potion decanting dialogue.
 *
 * @author Empathy (original ZahurDialoguePlugin)
 */
class ZahurDialogue(private val herb: Item? = null, decant: Boolean = false) : DialogueFile() {

    override var stage = when {
        herb != null -> 10
        decant -> 23
        else -> 0
    }

    private var herbsToClean = emptyList<Pair<Int, Int>>()

    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        val inventory = p.inventory

        when (stage) {
            0 -> if (getAttribute(p, "/save:zahur-spoken-to", false)) {
                npc("Hello again. Do you need anything?")
                stage = 2
            } else {
                npc("Hi there. Do you need anything? I can clean herbs", "for a fee of 200 coins per herb. I can clean all of", "your herbs at once, or I can do individual herbs", "if you show them to me.")
                stage = 1
            }
            1 -> {
                npc("I can also decant your four-dose potions into", "three-dose potions for a fee of 50 coins.", "You do not need to bring any empty vials.")
                setAttribute(p, "/save:zahur-spoken-to", true)
                stage = 2
            }
            2 -> options(
                "Please clean all my herbs.",
                "Please decant my potions.",
                "Why would I pay for you to clean herbs?",
                "Who's that kid outside your shop?",
                "Maybe another time."
            ).also { stage++ }
            3 -> when (buttonID) {
                1 -> player("Please clean all my herbs.").also { stage = 10 }
                2 -> player("Please decant my potions.").also { stage = 20 }
                3 -> player("Why would I pay for you to clean herbs?").also { stage = 30 }
                4 -> player("Who's that kid outside your shop?").also { stage = 40 }
                5 -> player("Maybe another time.").also { stage = END_DIALOGUE }
            }
            10 -> {
                val candidates = inventory.toArray().withIndex().filter { (slot, item) ->
                    item != null && (herb == null || slot == herb.slot && item.id == herb.id) && Herbs.forItem(item) != null
                }
                herbsToClean = candidates.filter { (_, item) -> item!!.id !in JUNGLE_HERBS }.map { (slot, item) -> slot to item!!.id }
                if (herbsToClean.isEmpty()) {
                    if (candidates.isEmpty()) {
                        npc("I didn't find anything that I could clean.")
                    } else {
                        npc("I didn't find anything that I could clean.", "Unfortunately I'm not very good at cleaning jungle", "herbs.")
                    }
                    stage = END_DIALOGUE
                } else {
                    val price = herbsToClean.size * HERB_CLEANING_FEE
                    npc("I can clean ${herbsToClean.size} of your herbs for $price coins.", "Would you like me to do this?")
                    stage = 11
                }
            }
            11 -> options("Yes", "No").also { stage++ }
            12 -> when (buttonID) {
                1 -> {
                    val price = herbsToClean.size * HERB_CLEANING_FEE
                    if (herbsToClean.any { (slot, id) -> inventory.get(slot)?.id != id }) {
                        npc("I didn't find anything that I could clean.")
                    } else if (!inventory.remove(Item(Items.COINS_995, price), false)) {
                        npc("You don't have enough coins to pay for that.")
                    } else {
                        for ((slot, id) in herbsToClean) {
                            val clean = Herbs.forItem(Item(id)) ?: continue
                            inventory.replace(Item(clean.product.id), slot, false)
                        }
                        inventory.update()
                        npc("There, all done.")
                    }
                    stage = END_DIALOGUE
                }
                2 -> end()
            }
            20 -> npc("I can decant your four-dose potions into", "three-dose potions for $ZAHUR_DECANT_FEE coins.", "Would you like me to do this?").also { stage++ }
            21 -> options("Yes", "No").also { stage++ }
            22 -> when (buttonID) {
                1 -> player("Yes, please.").also { stage++ }
                2 -> end()
            }
            23 -> {
                when (decantToThreeDoses(p)) {
                    ZahurDecantResult.SUCCESS -> npc("There, all done.")
                    ZahurDecantResult.NO_POTIONS -> npc("I don't think you've got anything that I can decant.")
                    ZahurDecantResult.NO_COINS -> npc("You don't have enough coins to pay for that.")
                    ZahurDecantResult.NO_SPACE -> npc("You don't have enough room in your inventory", "for me to decant your potions.")
                }
                stage = END_DIALOGUE
            }
            30 -> npc("Many of my customers wish to sell the herbs which", "they can't clean to other adventurers. They might", "hope for a better price by doing this.").also { stage = 2 }
            40 -> npc("I do not know where he came from. He came to", "Nardah recently, and said his business might help", "my customers, so I let him have some space out there.").also { stage++ }
            41 -> npc("He seems very lost in the world, but I hope his", "work will be a success for him.").also { stage++ }
            42 -> npc("Now, would you like me to clean your herbs or", "combine your potions?").also { stage = 2 }
        }
    }

    companion object {
        private const val HERB_CLEANING_FEE = 200
        private val JUNGLE_HERBS = setOf(
            Items.GRIMY_ARDRIGAL_1527,
            Items.GRIMY_ROGUES_PURSE_1533,
            Items.GRIMY_SITO_FOIL_1529,
            Items.GRIMY_SNAKE_WEED_1525,
            Items.GRIMY_VOLENCIA_MOSS_1531,
        )
    }
}
