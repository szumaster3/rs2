package content.global.skill.runecrafting.item

import core.cache.def.impl.ItemDefinition
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.plugin.Plugin
import shared.consts.Items

/**
 * @author Ceikry, Player Name
 */
class RunePouchPlugin : OptionHandler() {
    @Throws(Throwable::class)
    override fun newInstance(arg: Any?): Plugin<Any> {
        for (i in Items.SMALL_POUCH_5509..Items.GIANT_POUCH_5515) {
            ItemDefinition.forId(i).handlers["option:fill"] = this
            ItemDefinition.forId(i).handlers["option:empty"] = this
            ItemDefinition.forId(i).handlers["option:check"] = this
            ItemDefinition.forId(i).handlers["option:drop"] = this
        }
        return this
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        when (option) {
            "fill" -> player.pouchManager.fillPouch(node.id)
            "empty" -> player.pouchManager.withdrawFromPouch(node.id)
            "check" -> player.pouchManager.checkAmount(node.id)
            "drop" -> player.dialogueInterpreter.open(9878, Item(node.id))
        }
        return true
    }

    override fun isWalk(): Boolean = false
}
