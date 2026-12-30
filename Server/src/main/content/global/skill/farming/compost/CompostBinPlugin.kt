package content.global.skill.farming.compost

import core.api.sendMessage
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.IntType
import core.game.interaction.InteractionListener

class CompostBinPlugin : InteractionListener {

    override fun defineListeners() {
        val ids = (7836..7839).flatMap {
            SceneryDefinition.forId(it).childrenIds!!.toList()
        }.distinct().toIntArray()

        on(ids, IntType.SCENERY, "close") { player, node ->
            val cBin = CompostBins.forObject(node.asScenery()) ?: return@on false
            val bin = cBin.getBinForPlayer(player)

            if (!bin.isFull()) {
                sendMessage(player, "This shouldn't be happening. Report this.")
            } else {
                bin.close()
            }

            return@on true
        }

        on(ids, IntType.SCENERY, "open") { player, node ->
            val cBin = CompostBins.forObject(node.asScenery()) ?: return@on false
            val bin = cBin.getBinForPlayer(player)

            if (!bin.isFinished) {
                sendMessage(player, "I should probably wait until it is done to open it.")
            } else {
                bin.open()
            }

            return@on true
        }

        on(ids, IntType.SCENERY, "take-tomato") { player, node ->
            val cBin = CompostBins.forObject(node.asScenery()) ?: return@on false
            val bin = cBin.getBinForPlayer(player)

            if (!bin.isTomatoes || !bin.isFinished) {
                sendMessage(player, "This shouldn't be happening. Report this.")
                return@on true
            }

            if (player.inventory.isFull) {
                sendMessage(player, "You don't have enough inventory space to do this.")
                return@on true
            }

            val reward = bin.takeItem()
            if (reward != null) {
                player.inventory.add(reward)
            }

            return@on true
        }
    }
}