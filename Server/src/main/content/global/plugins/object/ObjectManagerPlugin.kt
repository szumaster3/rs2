package content.global.plugins.`object`

import core.api.playAudio
import core.api.replaceScenery
import core.cache.def.impl.SceneryDefinition
import core.game.global.action.DoorActionHandler
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Animations
import shared.consts.Sounds

/**
 * Plugin used for handling the opening and closing
 * of (double) door & gates & fences.
 *
 * @author Emperor
 */
@Initializable
class ObjectManagerPlugin : OptionHandler() {

    @Throws(Throwable::class)
    override fun newInstance(arg: Any?): Plugin<Any> {
        SceneryDefinition.setOptionHandler("open", this)
        SceneryDefinition.setOptionHandler("close", this)
        SceneryDefinition.setOptionHandler("shut", this)
        SceneryDefinition.setOptionHandler("go-through", this)
        return this
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val scenery = node as Scenery

        if (scenery.type != 9 && !player.location.equals(node.location) && !player.location.isNextTo(scenery) && scenery.name.contains("cupboard", ignoreCase = true)) {
            return true
        }

        val name = scenery.name.lowercase()

        if (name.contains("drawers") || name.contains("wardrobe") || name.contains("cupboard")) {
            val replacementId = when (option) {
                "open" -> furnitureOpenIds[scenery.id] ?: scenery.id + 1
                "close", "shut" -> furnitureCloseIds[scenery.id] ?: scenery.id - 1
                else -> return false
            }
            val replacement = SceneryDefinition.getDefinitions()[replacementId] ?: return false
            val family = listOf("drawers", "wardrobe", "cupboard").first { name.contains(it) }
            val validOption = if (option == "open") {
                replacement.hasAction("close") || replacement.hasAction("shut")
            } else {
                replacement.hasAction("open")
            }
            if (!replacement.name.contains(family, ignoreCase = true) || !validOption) return false
            when (option) {
                "open" -> {
                    when {
                        name.contains("drawers") -> {
                            player.animate(Animation(Animations.PLAYER_OPENING_DRAWER_9429))
                            playAudio(player, Sounds.DRAWER_OPEN_64)
                            player.packetDispatch.sendMessage("You open the drawers.")
                        }
                        name.contains("wardrobe") -> {
                            player.animate(Animation(Animations.HUMAN_OPENBIGCUPBOARD_545))
                            playAudio(player, Sounds.WARDROBE_OPEN_96)
                            player.packetDispatch.sendMessage("You open the wardrobe.")
                        }
                        name.contains("cupboard") -> {
                            val animation = when {
                                name.contains("large") -> Animations.HUMAN_OPENBIGCUPBOARD_545
                                isWardrobeModel(scenery) -> Animations.HUMAN_OPENHIGHCUPBOARD_542
                                else -> Animations.HUMAN_OPENCUPBOARD_538
                            }
                            player.animate(Animation(animation))
                            playAudio(player, Sounds.CUPBOARD_OPEN_58)
                            player.packetDispatch.sendMessage("You open the cupboard.")
                        }
                    }
                    replaceScenery(scenery, replacementId, -1)
                    return true
                }

                "close", "shut" -> {
                    when {
                        name.contains("drawers") -> {
                            player.animate(Animation(Animations.PLAYER_CLOSING_DRAWER_12598))
                            playAudio(player, Sounds.DRAWER_CLOSE_63)
                            player.packetDispatch.sendMessage("You close the drawers.")
                        }
                        name.contains("wardrobe") -> {
                            player.animate(Animation(Animations.HUMAN_CLOSEHIGHCUPBOARD_541))
                            playAudio(player, Sounds.WARDROBE_CLOSE_95)
                            player.packetDispatch.sendMessage("You close the wardrobe.")
                        }
                        name.contains("cupboard") -> {
                            val animation = if (name.contains("large") || isWardrobeModel(scenery)) {
                                Animations.HUMAN_CLOSEHIGHCUPBOARD_541
                            } else {
                                Animations.HUMAN_CLOSECUPBOARD_539
                            }
                            player.animate(Animation(animation))
                            playAudio(player, Sounds.CUPBOARD_CLOSE_57)
                            player.packetDispatch.sendMessage("You close the cupboard.")
                        }
                    }
                    replaceScenery(scenery, replacementId, -1)
                    return true
                }
            }
            return true
        }

        if (name.contains("trapdoor") || name.contains("trap door")) {
            val replacementId = trapdoorOpenIds[scenery.id] ?: trapdoorCloseIds[scenery.id] ?: return false
            val replacement = SceneryDefinition.getDefinitions()[replacementId] ?: return false
            val validOption = when (option) {
                "open" -> replacement.hasAction("close") || replacement.hasAction("shut")
                "close", "shut" -> replacement.hasAction("open")
                else -> false
            }
            if (!validOption) return false
            replaceScenery(scenery, replacementId, -1)
            return true
        }

        if (!(name.contains("door") || name.contains("gate") || name.contains("fence") || name.contains("wall") || name.contains("exit") || name.contains("entrance"))) {
            return false
        }

        DoorActionHandler.handleDoor(player, scenery)
        return true
    }

    private fun isWardrobeModel(scenery: Scenery): Boolean =
        scenery.definition.modelIds?.any { it == 1951 || it == 1953 || it == 1949 } == true

    override fun getDestination(n: Node, node: Node): Location? {
        val o = node as Scenery
        return if (o.type < 4 || o.type == 9) {
            DoorActionHandler.getDestination(n as Player, o)
        } else {
            null
        }
    }

    companion object {
        private val furnitureOpenIds = mapOf(367 to 370, 368 to 371, 369 to 372)
        private val furnitureCloseIds = mapOf(370 to 367, 371 to 368, 372 to 369, 390 to 388, 5624 to 5622)
        private val trapdoorOpenIds = mapOf(
            3432 to 3433, 4174 to 4173,
            4712 to 4713, 4879 to 4880, 5131 to 5132, 5267 to 5268,
            7434 to 7435, 12744 to 12745, 21921 to 21922, 26933 to 26934,
            28675 to 28676, 28741 to 28742, 30571 to 30572, 37745 to 37746,
            39274 to 39275, 39330 to 39331,
        )
        private val trapdoorCloseIds = trapdoorOpenIds.entries.associate { (closed, open) -> open to closed }
    }
}
