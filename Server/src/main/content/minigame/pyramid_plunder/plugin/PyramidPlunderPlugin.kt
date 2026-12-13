package content.minigame.pyramid_plunder.plugin

import content.data.Quests

import core.Util
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.node.item.Item
import core.game.world.map.Location
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author ceik (original PharaohSceptre)
 */
class PyramidPlunderPlugin : InteractionListener {

    companion object {
        val SIMON_TEMPLETON = NPCs.AGILITY_PYRAMID_SIMON_3123
        val GUARDIAN_MUMMY = NPCs.NTK_MUMMY_GUARDIAN_4476
        val SCEPTRE = intArrayOf(
            Items.PHARAOHS_SCEPTRE_3_9044,
            Items.PHARAOHS_SCEPTRE_2_9046,
            Items.PHARAOHS_SCEPTRE_1_9048,
            Items.PHARAOHS_SCEPTRE_9050
        )
    }

    override fun defineListeners() {

        /*
         * Handles attempting to sell the pharaoh sceptre to Simon templeton NPCs.
         */

        onUseWith(IntType.NPC, SCEPTRE, SIMON_TEMPLETON) { player, used, with ->
            openDialogue(player, NPCs.AGILITY_PYRAMID_SIMON_3123, with as NPC, true, false, used.id)
            return@onUseWith true
        }

        /*
         * Handles the recharging of the pharaoh sceptres.
         */

        onUseWith(IntType.NPC, Items.PHARAOHS_SCEPTRE_9050, GUARDIAN_MUMMY) { player, used, _ ->
            openDialogue(player, 999876, used)
            return@onUseWith true
        }

        /*
         * Handles interaction with pharaoh Sceptre.
         */

        on(SCEPTRE, IntType.ITEM, "teleport", "operate") { player, node ->
            if (!hasRequirement(player, Quests.ICTHLARINS_LITTLE_HELPER.questName)) return@on false
            val sceptre = node.asItem()

            if (sceptre.id == SCEPTRE.last()) {
                sendDialogueLines(
                    player,
                    "This sceptre has no charges, talk to the Guardian Mummy in the",
                    "Jalsavrah Pyramid to recharge it."
                )
                return@on true
            }

            setTitle(player, 4)
            sendOptions(
                player,
                "Which Pyramid do you want to teleport to?",
                "Jalsavrah",
                "Jaleustrophos",
                "Jaldraocht",
                "I'm happy where I am actually."
            )

            addDialogueAction(player) { player, button ->
                val destination = when (button) {
                    2 -> PyramidPlunderMinigame.GUARDIAN_ROOM
                    3 -> Location.create(3342, 2827, 0)
                    4 -> Location.create(3233, 2902, 0)
                    else -> return@addDialogueAction
                }
                teleportWithSceptre(player, sceptre, destination)
            }
            return@on true
        }

        // wornitems_slot exposes the destination names from item params 528–530.
        on(SCEPTRE, IntType.ITEM, "jalsavrah", "jaleustrophos", "jaldraocht") { player, node ->
            if (!hasRequirement(player, Quests.ICTHLARINS_LITTLE_HELPER.questName)) return@on false
            val destination = when (getUsedOption(player)) {
                "jalsavrah" -> PyramidPlunderMinigame.GUARDIAN_ROOM
                "jaleustrophos" -> Location.create(3342, 2827, 0)
                "jaldraocht" -> Location.create(3233, 2902, 0)
                else -> return@on false
            }
            teleportWithSceptre(player, node.asItem(), destination)
            return@on true
        }
    }

    private fun teleportWithSceptre(player: Player, sceptre: Item, destination: Location) {
        val index = SCEPTRE.indexOf(sceptre.id)
        if (index !in 0 until SCEPTRE.lastIndex) return

        val slot = sceptre.slot
        val equipped = player.equipment[slot] === sceptre
        val container = if (equipped) player.equipment else player.inventory
        if (container[slot] !== sceptre) return

        if (!teleport(player, destination, TeleportManager.TeleportType.PHARAOH_SCEPTRE)) return

        container.replace(Item(SCEPTRE[index + 1]), slot)
        val chargesLeft = SCEPTRE.lastIndex - index - 1
        val message = if (chargesLeft > 0)
            "The sceptre has ${Util.convert(chargesLeft)} charge${if (chargesLeft != 1) "s" else ""} left."
        else
            "The sceptre has no charges left."
        sendMessage(player, message)
    }
}
