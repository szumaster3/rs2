package content.global.skill.cooking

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
 * Represents dairy products.
 */
private enum class Churnable(val product: Item, val xp: Double, val animation: Animation?) {
    BUCKET_OF_MILK(Item(Items.BUCKET_OF_MILK_1927), 0.0, null),
    CREAM(Item(Items.POT_OF_CREAM_2130), 18.0, Animation(Animations.PLAYER_CHURNS_MILK_SHORT_2793)),
    BUTTER(Item(Items.PAT_OF_BUTTER_6697), 41.0, Animation(Animations.HOOKS1_DWARVEN_AXE_WOODCUTTING_2794)),
    CHEESE(Item(Items.CHEESE_1985), 64.0, Animation(Animations.POSSESSED_SWORD_EMOTE_SPOTANIM_2795));

    override fun toString(): String = name.lowercase().replace("_", " ").replace("bucket of ", "")


    companion object {

        fun getChurnDelay(ingredient: Churnable, product: Churnable): Int = when (ingredient) {
            BUCKET_OF_MILK -> when (product) {
                CREAM -> 10
                BUTTER -> 20
                CHEESE -> 27
                else -> 0
            }

            CREAM -> when (product) {
                BUTTER -> 10
                CHEESE -> 17
                else -> 0
            }

            BUTTER -> if (product == CHEESE) 7 else 0
            CHEESE -> 0
        }
    }
}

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
        val level = getStatLevel(player, Skills.COOKING)
        val interfaceId = when {
            level >= 48 -> Components.COOKING_CHURN_OP3_74
            level >= 38 -> Components.COOKING_CHURN_OP2_73
            level >= 21 -> Components.COOKING_CHURN_OP1_72
            else -> {
                sendMessage(player, "You must have a Cooking level of at least 21 to use this.")
                return
            }
        }
        if (player.dialogueInterpreter.dialogue != null) player.dialogueInterpreter.close()
        openChatbox(player, interfaceId)
    }

    private fun registerChurnProduct(interfaceId: Int, componentId: Int, product: Churnable) {
        onNative(interfaceId, componentId) { player, _, operation, _, slot, _ ->
            if (slot != -1) return@onNative false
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
        private val BUCKET = Item(Items.BUCKET_1925)
    }

    private var ingredient: Churnable? = null
    private var cycle: Int = 0
    private var ticks = 0

    override fun checkRequirements(): Boolean {
        closeChatBox(player)
        ingredient = player.findIngredient(churnable) ?: run {
            sendMessage(player, "You need some milk to churn $churnable.")
            return false
        }
        node = ingredient!!.product
        cycle = Churnable.getChurnDelay(ingredient!!, churnable)
        animate()
        return true
    }

    override fun animate() {
        player.animate(churnable.animation)
        playAudio(player, Sounds.CHURN_2574, 1)
    }

    override fun reward(): Boolean {
        ticks++
        if (ticks < cycle) return false
        ticks = 0

        val ingredientId = player.findIngredient(churnable)?.product ?: return true
        if (!removeItem(player, ingredientId)) return true

        addItem(player, churnable.product.id)
        if (ingredientId.id == Items.BUCKET_OF_MILK_1927) addItemOrDrop(player, BUCKET.id)

        sendMessage(player, "You make $churnable.")
        player.dispatch(ResourceProducedEvent(churnable.product.id, 1, ingredientId, Items.BUCKET_OF_MILK_1927))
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
