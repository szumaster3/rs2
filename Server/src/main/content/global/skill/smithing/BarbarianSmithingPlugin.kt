package content.global.skill.smithing

import content.region.kandarin.baxtorian.BarbarianTraining
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery
import kotlin.math.min

class BarbarianSmithingPlugin : InteractionListener {
    private val BAR_ITEM_IDS = BarbarianWeapon.values().map { it.requiredBar }.toIntArray()
    override fun defineListeners() {
        onUseWith(IntType.SCENERY, BAR_ITEM_IDS, Scenery.BARBARIAN_ANVIL_25349) { player, used, _ ->
            val weapon = BarbarianWeapon.product[used.id] ?: return@onUseWith true

            val canMakeSpear = player.savedData.activityData.barbarianSpearSmithing
            val canMakeHasta = player.savedData.activityData.barbarianHastaeSmithing

            if (!canMakeSpear && !canMakeHasta) {
                sendMessage(player, "You haven't learned to smith these weapons yet.")
                return@onUseWith true
            }

            sendSkillDialogue(player) {
                val items = mutableListOf<Item>()
                if (canMakeSpear) items.add(weapon.spearId.asItem())
                if (canMakeHasta) items.add(weapon.hastaId.asItem())

                withItems(*items.toTypedArray())

                create { button, amount ->
                    val product = items.getOrNull(button) ?: return@create
                    val remaining = min(amount, availableMaterials(player, weapon))
                    if (remaining > 0) BarbarianSmithingTask(player, weapon, product.id, remaining).start()
                }

                calculateMaxAmount { availableMaterials(player, weapon) }
            }

            return@onUseWith true
        }
    }
}

private fun availableMaterials(player: Player, weapon: BarbarianWeapon): Int =
    min(amountInInventory(player, weapon.requiredBar), amountInInventory(player, weapon.requiredWood))

/**
 * Represents the barbarian weapons.
 * @author Bishop (original BarbSpearListener.BarbSpears)
 */
private enum class BarbarianWeapon(
    val requiredWood: Int,
    val requiredBar: Int,
    val spearId: Int,
    val hastaId: Int,
    val requiredLevel: Int,
    val experience: Double
) {
    BRONZE(Items.LOGS_1511, Items.BRONZE_BAR_2349, Items.BRONZE_SPEAR_1237, Items.BRONZE_HASTA_11367, 5, 25.00),
    IRON(Items.OAK_LOGS_1521, Items.IRON_BAR_2351, Items.IRON_SPEAR_1239, Items.IRON_HASTA_11369, 20, 50.00),
    STEEL(Items.WILLOW_LOGS_1519, Items.STEEL_BAR_2353, Items.STEEL_SPEAR_1241, Items.STEEL_HASTA_11371, 35, 75.00),
    MITHRIL(Items.MAPLE_LOGS_1517, Items.MITHRIL_BAR_2359, Items.MITHRIL_SPEAR_1243, Items.MITHRIL_HASTA_11373, 55, 100.00),
    ADAMANT(Items.YEW_LOGS_1515, Items.ADAMANTITE_BAR_2361, Items.ADAMANT_SPEAR_1245, Items.ADAMANT_HASTA_11375, 75, 125.00),
    RUNE(Items.MAGIC_LOGS_1513, Items.RUNITE_BAR_2363, Items.RUNE_SPEAR_1247, Items.RUNE_HASTA_11377, 90, 150.00), ;

    companion object {
        /**
         * Map bars to weapons.
         */
        val product: Map<Int, BarbarianWeapon> = values().associateBy { it.requiredBar }
    }
}

private class BarbarianSmithingTask(
    player: Player,
    private val weapon: BarbarianWeapon,
    private val productId: Int,
    private var remaining: Int,
) : SkillingTask<Item>(player, cycleTicks = 1, strength = QueueStrength.WEAK) {
    private val attribute = if (productId == weapon.spearId) BarbarianTraining.SPEAR_FULL else BarbarianTraining.HASTA_FULL

    override fun canContinue(): Boolean {
        if (remaining <= 0) return false
        if (getStatLevel(player, Skills.SMITHING) < weapon.requiredLevel) {
            sendMessage(player, "You need a Smithing level of ${weapon.requiredLevel} to make this.")
            return false
        }

        if (!inInventory(player, Items.HAMMER_2347)) {
            sendDialogue(player, "You need a hammer to work the metal with.")
            return false
        }

        if (!inInventory(player, weapon.requiredBar)) {
            sendDialogue(player, "You don't have the necessary material for the weapon.")
            return false
        }

        if (!inInventory(player, weapon.requiredWood)) {
            sendDialogue(player, "You don't have the necessary logs for the weapon.")
            return false
        }
        return true
    }

    override fun process(): Boolean {
        val produced = inventoryTransaction(player) {
            removeItem(weapon.requiredBar) && removeItem(weapon.requiredWood) && addItem(productId)
        }
        if (!produced) return true
        animate(player, Animations.BRUT_HUMAN_SMITHING_6712)
        rewardXP(player, Skills.SMITHING, weapon.experience)
        sendMessage(player, "You make a ${getItemName(productId)}.")

        if (!getAttribute(player, attribute, false)) {
            sendDialogueLines(
                player,
                "You feel you have learned more of barbarian ways. Otto might wish",
                "to talk to you more."
            )
            setAttribute(player, attribute, true)
        }
        remaining--
        return remaining <= 0
    }
}
