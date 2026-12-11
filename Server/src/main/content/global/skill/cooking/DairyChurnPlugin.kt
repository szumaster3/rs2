package content.global.skill.cooking

import content.global.skill.cooking.cookables.Dairy.Churnable
import core.api.*
import core.game.dialogue.InputType
import core.game.event.ResourceProducedEvent
import core.game.interaction.IntType
import core.game.interaction.InterfaceListener
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillPulse
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import shared.consts.*

/**
 * Handles interactions with dairy churns.
 * @author 'Vexia (original DairyChurnOptionPlugin)
 * @author 'Vexia (original DairyProduct)
 */
class DairyChurnPlugin : InteractionListener, InterfaceListener {

    private val ingredients = intArrayOf(
        Items.BUCKET_OF_MILK_1927,
        Items.POT_OF_CREAM_2130,
        Items.PAT_OF_BUTTER_6697
    )

    private val churns = intArrayOf(
        Scenery.DAIRY_CHURN_10093,
        Scenery.DAIRY_CHURN_10094,
        Scenery.DAIRY_CHURN_25720,
        Scenery.DAIRY_CHURN_34800,
        Scenery.DAIRY_CHURN_35931
    )

    override fun defineListeners() {
        on(churns, IntType.SCENERY, "churn") { player, _ ->
            openChurn(player)
            return@on true
        }

        onUseWith(IntType.SCENERY, ingredients, *churns) { player, _, _ ->
            openChurn(player)
            return@onUseWith true
        }
    }

    override fun defineInterfaceListeners() {
        registerChurnProduct(Components.COOKING_CHURN_OP1_72, 3, Churnable.CHEESE)
        registerChurnProduct(Components.COOKING_CHURN_OP2_73, 4, Churnable.BUTTER)
        registerChurnProduct(Components.COOKING_CHURN_OP2_73, 5, Churnable.CHEESE)
        registerChurnProduct(Components.COOKING_CHURN_OP3_74, 5, Churnable.CREAM)
        registerChurnProduct(Components.COOKING_CHURN_OP3_74, 6, Churnable.BUTTER)
        registerChurnProduct(Components.COOKING_CHURN_OP3_74, 7, Churnable.CHEESE)
    }

    private fun openChurn(player: Player) {
        if (!hasLevelDyn(player, Skills.COOKING, Churnable.CREAM.level)) {
            sendMessage(player, "You must have a Cooking level of at least 21 to use this.")
            return
        }
        val interfaceId = when {
            player.inventory.containsItem(Churnable.BUCKET_OF_MILK.product) -> Components.COOKING_CHURN_OP3_74
            player.inventory.containsItem(Churnable.CREAM.product) -> Components.COOKING_CHURN_OP2_73
            player.inventory.containsItem(Churnable.BUTTER.product) -> Components.COOKING_CHURN_OP1_72
            else -> {
                sendMessage(player, "You need some milk, cream or butter to use the churn.")
                return
            }
        }
        if (player.dialogueInterpreter.dialogue != null) player.dialogueInterpreter.close()
        openChatbox(player, interfaceId)
    }

    private fun registerChurnProduct(interfaceId: Int, componentId: Int, product: Churnable) {
        onNative(interfaceId, componentId) { player, _, operation, _, slot, _ ->
            if (slot != -1) return@onNative false
            if (!hasLevelDyn(player, Skills.COOKING, product.level)) {
                sendMessage(player, "You need a Cooking level of at least ${product.level} to make $product.")
                return@onNative true
            }
            when (operation) {
                0 -> player.pulseManager.run(DairyChurnPulse(player, product, 1))
                1 -> player.pulseManager.run(DairyChurnPulse(player, product, 5))
                2 -> player.pulseManager.run(DairyChurnPulse(player, product, 10))
                3 -> {
                    closeChatBox(player)
                    sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { input ->
                        val amount = input as? Int ?: return@sendInputDialogue
                        if (amount > 0) player.pulseManager.run(DairyChurnPulse(player, product, amount))
                    }
                }
                else -> return@onNative false
            }
            return@onNative true
        }
    }
}

/**
 * Handles the churning process for dairy products.
 * @author 'Vexia
 */
private class DairyChurnPulse(
    player: Player,
    private val churnable: Churnable,
    private var amount: Int
) : SkillPulse<Item?>(player, churnable.product) {

    companion object {
        private val CHURN_ANIMATION = Animation(Animations.PLAYER_CHURNS_MILK_SHORT_2793)
        private const val ANIMATION_REFRESH_TICKS = 10
    }

    private var ingredient: Churnable? = null
    private var cycle: Int = 0
    private var ticks = 0

    override fun checkRequirements(): Boolean {
        if (!hasLevelDyn(player, Skills.COOKING, churnable.level)) {
            sendMessage(player, "You need a Cooking level of at least ${churnable.level} to make $churnable.")
            return false
        }
        val current = ingredient
        if (current != null && player.inventory.containsItem(current.product)) return true
        val next = player.findIngredient(churnable) ?: run {
            sendMessage(player, "You need some milk to churn $churnable.")
            return false
        }
        ingredient = next
        node = next.product
        cycle = Churnable.getChurnDelay(next, churnable)
        ticks = 0
        closeChatBox(player)
        return true
    }

    override fun animate() {
        if (ticks % ANIMATION_REFRESH_TICKS == 0) {
            player.animate(CHURN_ANIMATION)
        }
        if (ticks == 0) playAudio(player, Sounds.CHURN_2574, 1)
    }

    override fun reward(): Boolean {
        ticks++
        if (ticks < cycle) return false

        val ingredientId = ingredient?.product ?: return true
        if (!removeItem(player, ingredientId)) return true
        ingredient = null
        ticks = 0

        addItem(player, churnable.product.id)
        when (ingredientId.id) {
            Items.BUCKET_OF_MILK_1927 -> addItemOrDrop(player, Items.BUCKET_1925)
            Items.POT_OF_CREAM_2130 -> addItemOrDrop(player, Items.EMPTY_POT_1931)
        }

        sendMessage(player, "You make $churnable.")
        player.dispatch(ResourceProducedEvent(churnable.product.id, 1, ingredientId, ingredientId.id))
        rewardXP(player, Skills.COOKING, churnable.xp)

        amount--
        return amount <= 0
    }
}

private fun Player.findIngredient(forProduct: Churnable): Churnable? {
    if (forProduct == Churnable.BUCKET_OF_MILK) return null
    if (forProduct == Churnable.CHEESE && inventory.containsItem(Churnable.BUTTER.product)) return Churnable.BUTTER
    if (forProduct != Churnable.CREAM && inventory.containsItem(Churnable.CREAM.product)) return Churnable.CREAM
    return if (inventory.containsItem(Churnable.BUCKET_OF_MILK.product)) Churnable.BUCKET_OF_MILK else null
}
