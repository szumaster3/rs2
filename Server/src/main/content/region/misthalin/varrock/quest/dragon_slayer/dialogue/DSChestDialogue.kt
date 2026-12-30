package content.region.misthalin.varrock.quest.dragon_slayer.dialogue

import content.region.misthalin.varrock.quest.dragon_slayer.DragonSlayer
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.node.item.GroundItemManager

/**
 * Represents the dialogue used for the Dragon Slayer chest.
 *
 * @author Vexia
 */
class DSChestDialogue : DialogueFile() {

    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return

        when (stage) {
            0 -> sendDialogue(p, "As you open the chest, you notice an inscription on the lid:").also { stage++ }
            1 -> sendDialogueLines(p, "Here I rest the map to my beloved home. To whoever finds it, I beg", "of you, let it be. I was honour-bound not to destroy the map piece,", "but I have used all my magical skill to keep it from being recovered.").also { stage++ }
            2 -> sendDialogueLines(p, "This map leads to the lair of the beast that destroyed my home,", "devoured my family, and burned to a cinder all that I love. But", "revenge would not benefit me now, and to disturb this beast is to risk", "bringing its wrath down upon another land.").also { stage++ }
            3 -> sendDialogueLines(p, "I cannot stop you from taking this map piece now, but think on this:", "if you can slay the Dragon of Crandor, you are a greater hero than", "my land ever produced. There is no shame in backing out now.").also { stage++ }
            4 -> sendItemDialogue(p, DragonSlayer.MAGIC_PIECE.id, "You find a map piece in the chest.").also { stage++ }
            5 -> {
                if (!p.inventory.add(DragonSlayer.MAGIC_PIECE)) {
                    GroundItemManager.create(DragonSlayer.MAGIC_PIECE, p)
                }
                end()
            }
        }
    }
}
