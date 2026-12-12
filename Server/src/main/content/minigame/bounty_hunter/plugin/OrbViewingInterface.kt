package content.minigame.bounty_hunter.plugin

import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.component.CloseEvent
import core.game.component.Component
import core.game.component.ComponentDefinition
import core.game.component.ComponentPlugin
import core.game.interaction.InterfaceOperation
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.plugin.ClassScanner.definePlugin
import core.plugin.Plugin
import shared.consts.Components
import shared.consts.Scenery

class OrbViewingInterface : ComponentPlugin() {
    override fun newInstance(arg: Any?): Plugin<Any> {
        ComponentDefinition.put(Components.TZHAAR_FIGHTPIT_ORB_374, this)
        ComponentDefinition.put(Components.CLANWARS_VIEWING_ORB_649, this)
        definePlugin(
            object : OptionHandler() {
                override fun newInstance(arg: Any?): Plugin<Any> {
                    SceneryDefinition.forId(Scenery.VIEWING_ORB_9391).handlers["option:look-into"] = this
                    SceneryDefinition.forId(Scenery.VIEWING_ORB_28194).handlers["option:look-into"] = this
                    SceneryDefinition.forId(Scenery.LOW_LEVEL_ORB_28209).handlers["option:view"] = this
                    SceneryDefinition.forId(Scenery.MID_LEVEL_ORB_28210).handlers["option:view"] = this
                    SceneryDefinition.forId(Scenery.HIGH_LEVEL_ORB_28211).handlers["option:view"] = this
                    return this
                }

                override fun handle(
                    player: Player,
                    node: Node,
                    option: String,
                ): Boolean {
                    if (player.getAttribute<Location>("view-location") != null) return false
                    var interfaceId = Components.CLANWARS_VIEWING_ORB_649
                    when (node.id) {
                        Scenery.VIEWING_ORB_9391 -> {
                            interfaceId = Components.TZHAAR_FIGHTPIT_ORB_374
                            setAttribute(player, "viewing-orb", FIGHT_PITS)
                        }

                        Scenery.VIEWING_ORB_28194 -> setAttribute(player, "viewing-orb", CLAN_WARS)
                        Scenery.LOW_LEVEL_ORB_28209,
                        Scenery.MID_LEVEL_ORB_28210,
                        Scenery.HIGH_LEVEL_ORB_28211,
                        ->
                            setAttribute(
                                player,
                                "viewing-orb",
                                BOUNTY_HUNTER[
                                    node.id -
                                        28209,
                                ],
                            )
                    }
                    viewOrb(player, interfaceId)
                    return true
                }

                override fun getDestination(
                    node: Node,
                    n: Node,
                ): Location? {
                    when (n.id) {
                        Scenery.VIEWING_ORB_28194 -> return n.location.transform(1, 0, 0)
                    }
                    return null
                }
            },
        )
        return this
    }

    override fun handle(
        player: Player,
        component: Component,
        opcode: Int,
        button: Int,
        slot: Int,
        itemId: Int,
    ): Boolean {
        if (opcode != InterfaceOperation.listenerId(InterfaceOperation.OP1) || slot != -1) return false
        val locations = player.getAttribute<Array<Location>>("viewing-orb") ?: return false
        val index = when (component.id) {
            Components.TZHAAR_FIGHTPIT_ORB_374 -> when (button) {
                5 -> -1
                in 11..15 -> 15 - button
                else -> return false
            }
            Components.CLANWARS_VIEWING_ORB_649 -> when (button) {
                9 -> -1
                13 -> if (locations === CLAN_WARS) 3 else 2
                16 -> if (locations === CLAN_WARS) 2 else 3
                19 -> 0
                22 -> 1
                25 -> 4
                else -> return false
            }
            else -> return false
        }
        if (index == -1) stopViewing(player, true)
        else move(player, locations.getOrNull(index) ?: return false)
        return true
    }

    private fun move(
        player: Player,
        location: Location,
    ) {
        lockInteractions(player, 100000000)
        player.properties.teleportLocation = location
        if (player.appearance.npcId == -1) {
            player.appearance.transformNPC(-2)
            refreshAppearance(player)
        }
    }

    private fun viewOrb(
        player: Player,
        interfaceId: Int,
    ) {
        val component = Component(interfaceId).setUncloseEvent(ViewCloseEvent())
        if (interfaceId == Components.CLANWARS_VIEWING_ORB_649) {
            val locations = player.getAttribute<Array<Location>>("viewing-orb")
            setVarc(player, VIEWING_ORB_STRUCT_VARC, if (locations === CLAN_WARS) CLAN_WARS_ORB_STRUCT else DEFAULT_ORB_STRUCT)
        }
        setAttribute(player, "view-location", player.location)
        player.interfaceManager.openSingleTab(component)
        player.pulseManager.run(
            object : Pulse(1, player) {
                override fun pulse(): Boolean = player.interfaceManager.singleTab !== component

                override fun stop() {
                    super.stop()
                    if (player.interfaceManager.singleTab === component) stopViewing(player, true)
                }
            },
        )
    }

    class ViewCloseEvent : CloseEvent {
        override fun close(
            player: Player,
            c: Component,
        ): Boolean {
            stopViewing(player, false)
            return true
        }
    }

    companion object {
        private const val VIEWING_ORB_STRUCT_VARC = 269
        private const val DEFAULT_ORB_STRUCT = 343
        private const val CLAN_WARS_ORB_STRUCT = 344

        private val FIGHT_PITS =
            arrayOf(
                Location.create(2388, 5138, 0),
                Location.create(2411, 5137, 0),
                Location.create(2409, 5158, 0),
                Location.create(2384, 5157, 0),
                Location.create(2398, 5150, 0),
            )

        private val CLAN_WARS =
            arrayOf(
                Location.create(3277, 3725, 0),
                Location.create(3315, 3725, 0),
                Location.create(3316, 3829, 0),
                Location.create(3277, 3827, 0),
                Location.create(3296, 3776, 0),
            )

        private val BOUNTY_HUNTER =
            arrayOf(
                arrayOf(
                    Location.create(2752, 5695, 0),
                    Location.create(2816, 5695, 0),
                    Location.create(2783, 5783, 0),
                    Location.create(2826, 5785, 0),
                    Location.create(2784, 5727, 0),
                ),
                arrayOf(
                    Location.create(3008, 5695, 0),
                    Location.create(3072, 5695, 0),
                    Location.create(3039, 5783, 0),
                    Location.create(3082, 5785, 0),
                    Location.create(3040, 5727, 0),
                ),
                arrayOf(
                    Location.create(3264, 5695, 0),
                    Location.create(3328, 5695, 0),
                    Location.create(3295, 5783, 0),
                    Location.create(3338, 5785, 0),
                    Location.create(3296, 5727, 0),
                ),
            )

        private fun stopViewing(
            player: Player,
            close: Boolean,
        ) {
            val returnLocation = player.getAttribute<Location>("view-location") ?: return
            if (close) {
                closeTabInterface(player)
                return
            }
            removeAttribute(player, "view-location")
            removeAttribute(player, "viewing-orb")
            player.unlock()
            player.appearance.transformNPC(-1)
            refreshAppearance(player)
            player.properties.teleportLocation = returnLocation
        }
    }
}
