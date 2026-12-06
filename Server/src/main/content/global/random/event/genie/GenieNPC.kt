package content.global.random.event.genie

import content.global.random.RandomEventNPC
import core.api.addItemOrDrop
import core.api.playAudio
import core.api.poofClear
import core.api.utils.WeightBasedTable
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.map.RegionManager
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds

/**
 * Delivers the Genie's lamp without requiring an NPC interaction.
 * @author Vexia
 */
class GenieNPC(
    override var loot: WeightBasedTable? = null,
) : RandomEventNPC(NPCs.GENIE_409) {

    override fun init() {
        if (initialized || finalized) return
        super.init()
        announce(this, player)
        addItemOrDrop(player, Items.LAMP_2528)
        terminate()
    }

    override fun tick() {
        if (!finalized) super.tick()
    }

    override fun talkTo(npc: NPC) = Unit

    companion object {
        /**
         * Delivers a selected gift reward without replacing an active random event.
         */
        fun giveGiftLamp(player: Player) {
            addItemOrDrop(player, Items.LAMP_2528)
            val genie = NPC(NPCs.GENIE_409)
            val location = RegionManager.getSpawnLocation(player, genie) ?: return
            genie.location = location
            genie.init()
            announce(genie, player)
            poofClear(genie)
        }

        private fun announce(genie: NPC, player: Player) {
            playAudio(player, Sounds.GENIE_APPEAR_2301)
            genie.face(player)
            genie.sendChat("Greetings, ${player.name.replaceFirstChar { it.titlecase() }}!")
        }
    }
}
