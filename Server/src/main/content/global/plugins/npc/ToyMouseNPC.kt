package content.global.plugins.npc

import core.api.sendMessage
import core.game.interaction.InteractPlugin
import core.game.node.entity.combat.BattleState
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.NPCs

/*
 * TODO:
 *  Cats can chase these clockwork mice.
 *  If they catch them they will eat them and the clockwork mouse will be lost.
 *  In addition clockwork cats can chase clockwork mice, just like regular cats chase rats.
 */
@Initializable
class ToyMouseNPC(
    id: Int = 0,
    location: Location? = null,
) : AbstractNPC(id, location) {
    var ownerUID: Int = -1
    var clearTime = 0

    override fun construct(
        id: Int,
        location: Location,
        vararg objects: Any,
    ): AbstractNPC = ToyMouseNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.POH_TOY_MOUSE_3597)

    override fun handleTickActions() {
        super.handleTickActions()
        if (clearTime++ > 200) this.clear()
    }

    companion object {
        fun spawnToyMouse(player: Player) {
            val mouse = ToyMouseNPC(NPCs.POH_TOY_MOUSE_3597)
            mouse.location = Location.getRandomLocation(player.location, 1, true)
            mouse.isRespawn = false
            mouse.isWalks = true
            mouse.ownerUID = player.details.uid
            mouse.walkRadius = 3

            mouse.isActive = true
            // TODO: Projectile 1608 or 1774
            GameWorld.Pulser.submit(
                object : Pulse(0, mouse) {
                    override fun pulse(): Boolean {
                        mouse.init()
                        sendMessage(player, "You wind up the mouse.")
                        return true
                    }
                },
            )
        }
    }

    override fun checkImpact(state: BattleState?) {
        super.checkImpact(state)
    }

    override fun getInteraction(): InteractPlugin = super.getInteraction()
}
