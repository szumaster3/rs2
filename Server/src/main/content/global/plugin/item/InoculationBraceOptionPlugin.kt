package content.global.plugin.item

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.system.command.Privilege
import core.game.world.repository.Repository
import shared.consts.Items
import kotlin.math.roundToInt

class InoculationBraceOptionPlugin : InteractionListener, Commands {

    companion object {
        private const val MAX_PROTECTION = 275.0
        private const val MAX_CHARGES = 1000
        private const val CHARGE_PER_DAMAGE = MAX_CHARGES / MAX_PROTECTION

        fun applyDiseaseAbsorption(player: Player, incomingDamage: Int): Int {
            if (incomingDamage <= 0) return 0

            val bracelet = player.equipment.get(EquipmentSlot.HANDS.ordinal) ?: return 0
            if (bracelet.id != Items.INOCULATION_BRACE_11088) return 0

            val charges = getCharge(bracelet).coerceIn(0, MAX_CHARGES)
            val protection = (charges / CHARGE_PER_DAMAGE).roundToInt()

            if (protection <= 0) {
                setCharge(bracelet, 0)

                if (removeItem(player, bracelet, Container.EQUIPMENT)) {
                    sendMessage(player, "Your inoculation bracelet crumbles to dust.")
                }

                return 0
            }

            val blocked = incomingDamage.coerceAtMost(protection)
            val usedCharges = (blocked * CHARGE_PER_DAMAGE)
                .roundToInt()
                .coerceAtMost(charges)

            val remainingCharges = charges - usedCharges
            val remainingProtection = (remainingCharges / CHARGE_PER_DAMAGE).roundToInt()

            if (remainingProtection <= 0) {
                setCharge(bracelet, 0)

                if (removeItem(player, bracelet, Container.EQUIPMENT)) {
                    sendMessage(player, "Your bracelet crumbles to dust after absorbing disease damage.")
                }
            } else {
                setCharge(bracelet, remainingCharges)
                sendMessage(player, "Your bracelet absorbs $blocked points of disease damage. Remaining protection: $remainingProtection.")
            }

            return blocked
        }
    }

    override fun defineListeners() {
        on(Items.INOCULATION_BRACE_11088, IntType.ITEM, "check") { player, node ->
            val charges = getCharge(node.asItem()).coerceIn(0, MAX_CHARGES)
            val protection = (charges / CHARGE_PER_DAMAGE).roundToInt()

            sendMessage(
                player,
                "Your bracelet will protect you from $protection more points of disease damage."
            )

            return@on true
        }

        onEquip(Items.INOCULATION_BRACE_11088) { player, node ->
            val item = node.asItem()
            val charges = getCharge(item).coerceIn(0, MAX_CHARGES)
            val protection = (charges / CHARGE_PER_DAMAGE).roundToInt()

            if (protection <= 0) {
                if (inventoryTransaction(player) {
                        removeFromSlot(item)
                    }
                ) {
                    sendMessage(player, "Your inoculation bracelet has no remaining protection and crumbles to dust.")
                }

                return@onEquip false
            }

            setCharge(item, charges)
            return@onEquip true
        }
    }

    override fun defineCommands() {
        define(
            "disease",
            privilege = Privilege.ADMIN,
            description = "Applies disease hits for testing purposes."
        ) { player, args ->
            if (args.size != 3) {
                sendMessage(player, "Usage: ::disease username hits")
                return@define
            }

            val targetName = args[1]
            val damage = args[2].toIntOrNull()
            val targetPlayer = Repository.getPlayerByName(targetName)

            when {
                targetPlayer == null ->
                    sendMessage(player, "Player '$targetName' does not exist.")

                damage == null || damage <= 0 ->
                    sendMessage(player, "Hits must be a positive number.")

                else -> {
                    applyDisease(player, targetPlayer, damage)
                    sendMessage(player, "Applied $damage disease hits to $targetName.")
                }
            }
        }
    }
}