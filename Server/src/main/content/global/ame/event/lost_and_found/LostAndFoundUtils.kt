package content.global.ame.event.lost_and_found

import content.data.RandomEvent
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.world.GameWorld
import core.game.world.map.Location
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.Vars

/**
 * Utils for Lost And Found random event.
 */
object LostAndFoundUtils {
    val eventLocation = Location(2338, 4747, 0)
    const val essenceMineKey = "laf:essence-mine"

    fun cleanup(player: Player) {
        setMinimapState(player, 0)
        player.properties.teleportLocation = getAttribute(player, RandomEvent.save(), null)
        removeAttributes(player, essenceMineKey, RandomEvent.save())
    }

    fun isOddAppendage(
        player: Player,
        scenery: Scenery,
    ): Boolean {
        val index = scenery.getWrapper().id - 8994
        val current = scenery.getWrapper().getChild(player).id
        return (0..3).none { i ->
            index != i && SceneryDefinition.forId(8994 + i).getChildObject(player)?.id == current
        }
    }

    fun setRandomAppendage(player: Player) {
        var value = 0
        val oddIndex = RandomFunction.random(4)
        val mod = if (RandomFunction.RANDOM.nextBoolean()) 0 else 1
        val offset = RandomFunction.random(4) * 2

        for (i in 0..3) {
            value = value or ((offset + if (i == oddIndex) (1 - mod) else mod) shl (i * 5))
        }
        setVarp(player, Vars.VARP_RE_DRILL_DEMON_SIGN_531, value)
    }

    fun reward(player: Player) {
        val runes = player.getAttribute("teleport:items", emptyArray<Item>())
        val roll = (8..14).random()

        if (!getAttribute(player, essenceMineKey, false)) {
            if (runes.isNotEmpty()) {
                removeAttribute(player, "teleport:items")
                if (!inventoryTransaction(player) { runes.all { addItem(it) } }) {
                    runes.forEach { addItemOrDrop(player, it.id, it.amount) }
                }
                val message = "Abyssal Services apologize for any inconvenience. Please accept these runes as recompense."
                if (runes.size == 1) {
                    sendItemDialogue(player, runes[0], message)
                } else {
                    sendDoubleItemDialogue(player, runes[0], runes[1], message)
                }
            }
        } else {
            if (!GameWorld.settings!!.isMembers) {
                addItemOrDrop(player, Items.RUNE_ESSENCE_1437, roll)
            } else {
                addItemOrDrop(player, Items.PURE_ESSENCE_7937, roll)
            }
        }
    }
}
