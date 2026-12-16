package content.region.kandarin.miniquest.barcrawl

import content.region.kandarin.miniquest.barcrawl.BarcrawlManager.Companion.getInstance
import core.api.inInventory
import shared.consts.Items
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueInterpreter
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.plugin.Initializable

/**
 * Represents the Alfred Grimhand's Barcrawl activity dialogue.
 * @author 'Vexia
 */
@Initializable
class BarcrawlDialogue(player: Player? = null) : Dialogue(player) {
    
    override fun open(vararg args: Any?): Boolean {
        npcId = args[0] as Int
        type = args[1] as BarcrawlType
        player("I'm doing Alfred Grimhand's Barcrawl.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> {
                interpreter.sendDialogues(npcId, null, *type!!.dialogue[0])
                stage = if (type!!.dialogue.size > 1) 1 else 2
            }

            1 -> {
                interpreter.sendDialogues(npcId, null, *type!!.dialogue[1])
                stage++
            }

            2 -> {
                end()
                val drink = type ?: return true
                val manager = getInstance(player)
                if (!manager.isStarted() || !inInventory(player, Items.BARCRAWL_CARD_455) || manager.isCompleted(drink.ordinal)) return true
                if (!player.inventory.remove(drink.coins)) return true
                drink.message(player, true)
                manager.complete(drink.ordinal)
                player.lock(6)
                Pulser.submit(
                    object : Pulse(6, player) {
                        override fun pulse(): Boolean {
                            drink.message(player, false)
                            drink.effect(player)
                            return true
                        }
                    },
                )
            }
        }
        return true
    }

    override fun newInstance(player: Player?): Dialogue = BarcrawlDialogue(player)

    override fun getIds(): IntArray = intArrayOf(DialogueInterpreter.getDialogueKey("barcrawl dialogue"))

    private var type: BarcrawlType? = null
    private var npcId = 0
}
