package content.region.kharidian_desert.pollnivneach.dialogue

import core.api.addItemOrDrop
import core.api.freeSlots
import core.api.hasAnItem
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.plugin.Initializable
import core.tools.END_DIALOGUE
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents the Ali The Snake Charmer dialogue.
 * @author ceik (original SnakeCharmerBasket)
 */
@Initializable
class AliTheSnakeCharmerDialogue(player: Player? = null) : Dialogue(player) {

    override fun open(vararg args: Any?): Boolean {
        npc = args.getOrNull(0) as? NPC
        player("Wow a snake charmer. Can I have a go? Please?")
        stage = if (args.getOrNull(0) == true) 5 else 0
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> sendDialogue("The snake charmer fails to acknowledge you,", "he seems too deep into the music to notice you.").also { stage = END_DIALOGUE }
            5 -> sendDialogue("The snake charmer snaps out of his trance", "and directs his full attention to you.").also { stage++ }
            6 -> player(Chathead.JOLLY, "Wow a snake charmer. Can I have a go? Please?").also { stage++ }
            7 -> {
                val hasKitOnGround = GroundItemManager.getItems().any {
                    (it.id == Items.SNAKE_CHARM_4605 || it.id == Items.SNAKE_BASKET_4606) &&
                        !it.isRemoved && it.isActive() && it.dropperUid == player.details.uid
                }
                if (!hasAnItem(player, Items.SNAKE_CHARM_4605, Items.SNAKE_BASKET_4606).exists() && !hasKitOnGround) {
                    if (freeSlots(player) >= 2) {
                        addItemOrDrop(player, Items.SNAKE_CHARM_4605)
                        addItemOrDrop(player, Items.SNAKE_BASKET_4606)
                    } else {
                        GroundItemManager.create(Item(Items.SNAKE_CHARM_4605), player)
                        GroundItemManager.create(Item(Items.SNAKE_BASKET_4606), player)
                    }
                    npc(Chathead.ANNOYED, "If it means that you'll leave me alone, I would give you", "my snake charming super starter kit complete", "with flute and basket.")
                } else {
                    npc(Chathead.ANGRY, "I already gave you one!")
                }
                stage = END_DIALOGUE
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = AliTheSnakeCharmerDialogue(player)

    override fun getIds(): IntArray = intArrayOf(NPCs.FEUD_SNAKECHARMER_1872)
}
