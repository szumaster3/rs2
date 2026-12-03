package content.global.random.event.sandwich_lady

import content.data.GameAttributes
import content.global.random.RandomEventNPC
import core.api.utils.WeightBasedTable
import core.game.node.entity.npc.NPC
import core.tools.RandomFunction

/**
 * Represents the Sandwich lady NPC.
 * @author Ceikry
 */
class SandwichLadyNPC(
    override var loot: WeightBasedTable? = null,
) : RandomEventNPC(SANDWICH_LADY_NPC) {
    companion object {
        private const val SANDWICH_LADY_NPC = 8629
    }

    val phrases =
        arrayOf(
            "Hello, @name, can you hear me?",
            "Sandwiches, @name!",
            "Are you ignoring me @name??",
            "Yoohoo! Sandwiches, @name!",
            "Hello, @name?",
            "Come get your sandwiches @name!",
            "How could you ignore me like this @name?!",
            "Do you even want your sandwiches, @name?",
        )
    var assigned_item = 0

    override fun tick() {
        if (RandomFunction.random(1, 15) == 5) {
            sendChat(
                phrases.random().replace(
                    "@name",
                    player.name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                ),
            )
        }
        super.tick()
    }

    override fun init() {
        super.init()
        assignItem()
        sendChat(
            phrases.random().replace(
                "@name",
                player.name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
            ),
        )
    }

    fun assignItem() {
        assigned_item = SandwichLadyInterface.randomRefreshment()
        player.setAttribute(GameAttributes.S_LADY_ITEM, assigned_item)
    }

    override fun talkTo(npc: NPC) {
        player.dialogueInterpreter.open(SandwichLadyDialogue(false), npc)
    }
}
