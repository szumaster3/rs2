package content.minigame.barrows

import core.api.*
import core.game.global.action.ClimbActionHandler
import core.game.global.action.DoorActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import shared.consts.NPCs
import shared.consts.Scenery as Objects

/**
 * Registers the Barrows crypt and catacomb interactions.
 * @author Emperor
 */
class BarrowsInteractionListener : InteractionListener {
    override fun defineListeners() {
        BarrowsCrypt.registerDigSites()

        on((Objects.STAIRCASE_6702..Objects.STAIRCASE_6707).toList().toIntArray(), IntType.SCENERY, "climb-up") { player, node ->
            if (!inside(player, node.asScenery())) return@on false
            climbOut(player, node.id - Objects.STAIRCASE_6702)
            return@on true
        }

        on(Objects.ROPE_6708, IntType.SCENERY, "climb-up") { player, node ->
            if (!inCatacombs(player, node.asScenery())) return@on false
            val ropeVarbit = node.asScenery().morphDefinition.varbitID
            if (ropeVarbit !in 465..468 || getVarbit(player, ropeVarbit) != 1) return@on true
            val crypt = BarrowsSession.tunnelCrypt(player)
            ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_UP, crypt.tunnelReturn)
            return@on true
        }

        on(BarrowsDoors.OPENABLE_DOORS, IntType.SCENERY, "open") { player, node ->
            if (!inCatacombs(player, node.asScenery())) return@on false
            BarrowsDoors.open(player, node.asScenery())
            return@on true
        }

        for (crypt in BarrowsCrypt.values()) {
            on(crypt.sarcophagusId, IntType.SCENERY, "search") { player, node ->
                if (!inside(player, node.asScenery())) return@on false
                if (BarrowsSession.isLooted(player)) return@on true
                if (crypt == BarrowsSession.tunnelCrypt(player)) {
                    val start = player.location
                    sendPlainDialogue(player, false, "You find a hidden tunnel, do you want to enter?")
                    addDialogueAction(player) { p, _ ->
                        setTitle(p, 2)
                        sendOptions(p, "Select an Option", "Yeah, I'm fearless!", "No way, that looks scary!")
                        addDialogueAction(p) { target, button ->
                            if (button == 2 && target.location == start && BarrowsSession.isInside(target.location) && !BarrowsSession.isLooted(
                                    target
                                )
                            ) {
                                BarrowsLayout.entrance(target)?.let {
                                    target.properties.teleportLocation = it
                                }
                            }
                            closeDialogue(target)
                        }
                    }
                } else {
                    crypt.openSarcophagus(player, node.asScenery())
                }
                return@on true
            }
        }

        on(Objects.CHEST_6774, IntType.SCENERY, "open") { player, node ->
            if (!inCatacombs(player, node.asScenery())) return@on false
            BarrowsSession.openChest(player, node.asScenery())
            return@on true
        }

        on(Objects.CHEST_6775, IntType.SCENERY, "search") { player, node ->
            if (!inCatacombs(player, node.asScenery())) return@on false
            BarrowsSession.searchChest(player)
            return@on true
        }

        on(Objects.CHEST_6775, IntType.SCENERY, "close") { player, node ->
            if (!inCatacombs(player, node.asScenery())) return@on false
            BarrowsSession.closeChest(player)
            return@on true
        }


        on(NPCs.BARROWS_OLDMAN_2024, IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, StrangeOldManDialogue(), node.asNpc())
            return@on true
        }
    }

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, BarrowsDoors.OPENABLE_DOORS, "open") { entity, node ->
            DoorActionHandler.getDestination(entity, node.asScenery())
        }
    }

    private fun inside(player: Player, scenery: Scenery): Boolean =
        player.location.z == scenery.location.z &&
                BarrowsSession.isInside(player.location) && BarrowsSession.isInside(scenery.location)

    private fun inCatacombs(player: Player, scenery: Scenery): Boolean =
        player.location.z == 0 && inside(player, scenery)

    private fun climbOut(player: Player, index: Int) {
        ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_UP, BarrowsCrypt.getCrypt(index).exitLocation)
    }
}
