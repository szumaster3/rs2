package content.region.kandarin.gnome_stronghold.quest.waterfall.dialogue

import core.api.hasSpaceFor
import core.api.sendMessage
import core.game.dialogue.Dialogue
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import shared.consts.Animations
import shared.consts.Components

@Initializable
class MithrilSeedsDialogue(player: Player? = null) : Dialogue(player) {

    private var flower: Scenery? = null

    override fun open(vararg args: Any?): Boolean {
        flower = args[0] as Scenery
        options("Pick the flowers.", "Leave the flowers.")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (interfaceId) {
            Components.MULTI2_228 -> when (buttonId) {
                1 -> {
                    player.lock(2)
                    player.faceLocation(flower!!.getFaceLocation(player.location))
                    player.animate(ANIMATION)
                    Pulser.submit(
                        object : Pulse(2, player, flower) {
                            override fun pulse(): Boolean {
                                val reward = Item(2460 + (flower!!.id - 2980 shl 1))
                                if (reward == null || !hasSpaceFor(player,reward)) {
                                    sendMessage(player,"Not enough space in your inventory.")
                                    return true
                                }
                                if (SceneryBuilder.remove(flower)) {
                                    player.inventory.add(reward)
                                    sendMessage(player,"You pick the flowers.")
                                }
                                return true
                            }
                        },
                    )
                }
            }
        }
        end()
        return true
    }

    override fun getIds(): IntArray = intArrayOf(1 shl 16 or 1)

    companion object {
        private val ANIMATION = Animation(Animations.HUMAN_PICKUPFLOOR_827)
    }
}
