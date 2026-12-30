package content.region.kandarin.port_khazard.quest.fight_arena.plugin

import core.api.*
import core.game.interaction.InteractionListener
import core.game.node.entity.Entity
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.map.zone.ZoneBorders
import shared.consts.Items

class KhazardPrisonPlugin : InteractionListener, MapArea {
    private val westGate = location(2584, 3141, 0)
    private val northGate = location(2617, 3172, 0)

    // Only the visitor corridors and guard room. The cells and arena allow combat gear.
    private val prison = arrayOf(
        ZoneBorders(2585, 3139, 2603, 3141, 0, true),
        ZoneBorders(2585, 3142, 2585, 3144, 0, true),
        ZoneBorders(2602, 3142, 2603, 3144, 0, true),
        ZoneBorders(2604, 3141, 2606, 3142, 0, true),
        ZoneBorders(2607, 3142, 2612, 3145, 0, true),
        ZoneBorders(2613, 3139, 2619, 3151, 0, true),
        ZoneBorders(2616, 3152, 2617, 3154, 0, true),
        ZoneBorders(2614, 3155, 2618, 3157, 0, true),
        ZoneBorders(2617, 3158, 2619, 3171, 0, true),
        ZoneBorders(2615, 3171, 2616, 3171, 0, true)
    )

    override fun defineAreaBorders(): Array<ZoneBorders> = prison

    override fun areaEnter(entity: Entity) {
        if (entity is Player && !disguised(entity)) checkDisguise(entity)
    }

    override fun defineListeners() {
        onUnequip(intArrayOf(Items.KHAZARD_HELMET_74, Items.KHAZARD_ARMOUR_75)) { player, _ ->
            if (prison.any { it.insideBorder(player) }) checkDisguise(player)
            return@onUnequip true
        }
    }

    private fun disguised(player: Player) =
        allInEquipment(player, Items.KHAZARD_HELMET_74, Items.KHAZARD_ARMOUR_75)

    private fun checkDisguise(player: Player) {
        // Unequip hooks run before the equipment change can succeed or fail.
        if (getAttribute(player, "fight-arena:checking-disguise", false)) return
        setAttribute(player, "fight-arena:checking-disguise", true)
        submitWorldPulse(object : Pulse(1, player) {
            override fun pulse(): Boolean {
                removeAttribute(player, "fight-arena:checking-disguise")
                if (!player.isActive || player.isTeleporting || DeathTask.isDead(player) || player.getCutscene() != null ||
                    prison.none { it.insideBorder(player) } || disguised(player)) return true

                closeDialogue(player)
                val here = player.location
                teleport(player, if (here.getDistance(westGate) < here.getDistance(northGate)) westGate else northGate)
                sendMessage(player, "The Khazard guards throw you out of the jail.")
                return true
            }
        })
    }
}
