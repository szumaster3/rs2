package content.global.plugins.inter.with_player

import core.game.interaction.NodeUsageEvent
import core.game.interaction.UseWithHandler
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Vexia (original ChristmasCrackerUsage)
 */
@Initializable
class ChristmasCrackerPlugin : UseWithHandler() {

    override fun newInstance(arg: Any?): Plugin<Any?> {
        addHandler(Items.CHRISTMAS_CRACKER_962, PLAYER_TYPE, this)
        return this
    }

    override fun handle(event: NodeUsageEvent): Boolean {
        val target = event.usedWith as Player
        if (target == null ||
            !target.isActive ||
            target.locks.isInteractionLocked() ||
            target.interfaceManager.opened != null
        ) {
            event.player.packetDispatch.sendMessage("The other player is currently busy.")
            return true
        }
        if (target.inventory.freeSlots() == 0) {
            event.player.sendMessage("The other player doesn't have enough inventory space.")
            return true
        }
        val player = event.player
        if (player.inventory.remove(event.usedItem)) {
            player.faceTemporary(target, 2)
            player.lock(3)
            player.animate(Animation.create(Animations.PLAYER_TAKE_ROCK_GRAPPLE_451))
            player.graphics(Graphics.create(Gfx.EXPLODINGVIAL_176))
            player.sendMessage("You pull a Christmas cracker...")
            val winner = RandomFunction.random(2) == 1
            player.sendMessage(
                if (winner) "You get the prize from the cracker." else "The person you pull the cracker with gets the prize.",
            )
            if (winner) {
                player.sendChat("Hey! I got the cracker!")
            } else {
                target.sendChat("Hey! I got the cracker!")
            }
            val hat = RandomFunction.getRandomElement(HATS)
            if (winner) {
                player.inventory.add(hat, player)
            } else {
                target.inventory.add(hat, target)
            }
        }
        return true
    }

    companion object {
        private val HATS = arrayOf(Item(Items.RED_PARTYHAT_1038), Item(Items.YELLOW_PARTYHAT_1040), Item(Items.BLUE_PARTYHAT_1042), Item(Items.GREEN_PARTYHAT_1044), Item(Items.PURPLE_PARTYHAT_1046), Item(Items.WHITE_PARTYHAT_1048))
    }
}
