package content.global.random.event.evilchicken

import content.global.random.RandomEventNPC
import core.api.getWorldTicks
import core.api.utils.WeightBasedTable
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs

/**
 * Represents The Evil Chicken NPC.
 * @author Emperor.
 */
class EvilChickenNPC(
    override var loot: WeightBasedTable? = null,
) : RandomEventNPC(NPCs.EVIL_CHICKEN_8644) {

    private val phrases = arrayOf(
        "Bwuk",
        "Bwuk bwuk bwuk",
        "Flee from me, @name!",
        "Begone, @name!",
        "Bwaaaauuuk bwuk bwuk",
        "MUAHAHAHAHAAA!",
    )

    override fun talkTo(npc: NPC) {}

    override fun init() {
        super.init()
        attack(player)
        sendRandomPhrase()
        isRespawn = false
    }

    override fun finalizeDeath(killer: Entity?) {
        super.finalizeDeath(killer)
        GroundItemManager.create(
            Item(Items.FEATHER_314, RandomFunction.random(50, 300)),
            dropLocation,
            player,
        )
    }

    override fun tick() {
        if (!player.location.withinDistance(location, 8)) {
            terminate()
            return
        }

        if (getWorldTicks() % 10 == 0) {
            sendRandomPhrase()
        }

        super.tick()

        if (player.viewport.currentPlane?.npcs?.contains(this) != true) {
            clear()
        }
    }

    private fun sendRandomPhrase() {
        sendChat(
            phrases.random().replace(
                "@name",
                player.name.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase() else it.toString()
                },
            ),
        )
    }
}