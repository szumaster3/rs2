package content.global.skill.agility.courses.dorgeshkaan

import core.api.*
import core.game.global.action.ClimbActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Scenery

class DorgeshKaanListener : InteractionListener {
    private val course = DorgeshKaanCourse()

    private fun active(player: Player) = course.getCourse(player) as DorgeshKaanCourse

    override fun defineListeners() {
        on(NPCs.TURGALL_5779, IntType.NPC, "talk-to") { player, _ ->
            active(player).talk(player)
            return@on true
        }
        onUseWith(IntType.SCENERY, Items.SPANNER_10975, Scenery.BOILER_22635, Scenery.CONSOLE_22634) { player, _, target ->
            active(player).extract(player, target.id == Scenery.BOILER_22635)
            return@onUseWith true
        }
        on(Scenery.STAIRS_22608, IntType.SCENERY, "climb-up") { player, node ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location(node.location.x, 5236, 3))
            return@on true
        }
        on(Scenery.STAIRS_22609, IntType.SCENERY, "climb-down") { player, node ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_PICKUPFLOOR_827), Location(node.location.x, 5239, 2))
            return@on true
        }
        on(Scenery.STAIRS_22650, IntType.SCENERY, "climb-up") { player, node ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location(node.location.x, 5197, 3))
            return@on true
        }
        on(Scenery.STAIRS_22651, IntType.SCENERY, "climb-down") { player, node ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_PICKUPFLOOR_827), Location(node.location.x, 5194, 2))
            return@on true
        }
        on(Scenery.LADDER_22600, IntType.SCENERY, "climb-up") { player, _ ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location(2719, 5241, 3))
            return@on true
        }
        on(Scenery.LADDER_TOP_22666, IntType.SCENERY, "climb-down") { player, _ ->
            ClimbActionHandler.climb(player, Animation(Animations.HUMAN_PICKUPFLOOR_827), Location(2715, 5241, 0))
            return@on true
        }
    }
}
