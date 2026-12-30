package content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.npc

import content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.plugin.ZogreUtils
import core.api.*
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import shared.consts.NPCs

class ZavisticRarveNPC(id: Int = 0, location: Location? = null, private val player: Player? = null) : AbstractNPC(id, location) {
    private var clearTime = 0

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC = ZavisticRarveNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.ZOGRE_HUMAN_ZAVISTIC_RARVE_2059)

    override fun handleTickActions() {
        super.handleTickActions()
        if (player != null) {
            if (player.location.getDistance(getLocation()) > 4 || !player.isActive || clearTime++ > 300) {
                poofClear(this)
                core.api.removeAttribute(player, ZogreUtils.NPC_ACTIVE)
                clearLogoutListener(player, "zfe-wizard")
            }
        }
    }

    companion object {
        @JvmStatic
        fun spawnWizard(player: Player) {
            val wizard = ZavisticRarveNPC(NPCs.ZOGRE_HUMAN_ZAVISTIC_RARVE_2059, player = player)
            wizard.location = Location.create(2598, 3087, 0)
            wizard.isWalks = false
            wizard.isAggressive = false
            wizard.isRespawn = false
            setAttribute(player, ZogreUtils.NPC_ACTIVE, true)
            var spawned = false
            registerLogoutListener(player, "zfe-wizard") {
                removeAttribute(player, ZogreUtils.NPC_ACTIVE)
                if (spawned) wizard.clear()
            }
            GameWorld.Pulser.submit(
                object : Pulse(0, wizard) {
                    override fun pulse(): Boolean {
                        if (!player.isActive || !getAttribute(player, ZogreUtils.NPC_ACTIVE, false)) return true
                        wizard.init()
                        spawned = true
                        openDialogue(player, NPCs.ZOGRE_HUMAN_ZAVISTIC_RARVE_2059, wizard)
                        return true
                    }
                },
            )
        }
    }
}