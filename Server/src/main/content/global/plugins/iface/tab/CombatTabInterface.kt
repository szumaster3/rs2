package content.global.plugins.iface.tab

import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.combat.CombatSwingHandler
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.plugin.Plugin

/**
 * Handles the combat tab interface.
 *
 * @author Emperor, Vexia
 */
class CombatTabInterface : InterfaceListener {

    override fun defineInterfaceListeners() {

        onNative(884) { player, _, operation, buttonID, slot, _ ->
            operation == InterfaceOperation.OP1 && slot == -1 && handleButton(player, buttonID)
        }
    }

    private fun handleButton(player: Player, buttonID: Int): Boolean {
        when (buttonID) {
            15 -> {
                GameWorld.Pulser.submit(object : Pulse(1, player) {
                    override fun pulse(): Boolean {
                        player.settings.toggleRetaliating()
                        return true
                    }
                })
            }

            4 -> {
                GameWorld.Pulser.submit(object : Pulse(1, player) {
                    override fun pulse(): Boolean {
                        val inter = player.getExtension(WeaponInterface::class.java) as? WeaponInterface
                        if (inter != null && inter.isSpecialBar) {
                            player.settings.toggleSpecialBar()
                            if (player.settings.isSpecialToggled) {
                                val handler = CombatStyle.MELEE.swingHandler.getSpecial(player.equipment.getNew(3)?.id ?: -1)
                                if (handler != null) {
                                    @Suppress("UNCHECKED_CAST")
                                    val plugin = handler as? Plugin<Any>
                                    if (plugin?.fireEvent("instant_spec", player) == true) {
                                        handleInstantSpec(player, handler, plugin)
                                    }
                                }
                            }
                        }
                        return true
                    }
                })
            }

            11, 12, 13, 14 -> {
                val inter = player.getExtension(WeaponInterface::class.java) as? WeaponInterface ?: return false
                if (!inter.setAttackStyle(buttonID)) return false
                if (player.properties.autocastSpell != null) inter.selectAutoSpell(-1, false)
                player.properties.combatPulse.updateStyle()
            }
            else -> return false
        }
        return true
    }

    companion object {
        private fun handleInstantSpec(player: Player, handler: CombatSwingHandler, plugin: Plugin<Any>) {
            handler.swing(player, player.properties.combatPulse.getVictim(), null)
        }
    }
}
