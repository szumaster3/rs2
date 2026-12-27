package content.global.skill.crafting

import content.data.LightSources
import core.api.*
import core.game.event.LitLightSourceEvent
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.tools.Log
import shared.consts.Items

/**
 * Handles lantern assembly, lens replacement, lighting and extinguishing light sources.
 * @author Ceikry
 */
class LanternCraftingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in LanternRecipe.values()) {
            onUseWith(IntType.ITEM, recipe.baseId, recipe.partId) { player, _, _ ->
                val changes = InventoryChanges(player)
                if (!changes.removeItem(Item(recipe.baseId)) ||
                    !changes.removeItem(Item(recipe.partId)) ||
                    !changes.addItem(Item(recipe.productId))
                ) return@onUseWith true

                val returned = recipe.returnedId
                if (returned != null && !changes.addItem(Item(returned))) return@onUseWith true
                if (changes.commit()) sendMessage(player, recipe.message)
                return@onUseWith true
            }
        }

        val lenses = intArrayOf(Items.LANTERN_LENS_4542, Items.SAPPHIRE_1607, Items.EMERALD_LENS_9066)
        onUseWith(IntType.ITEM, lenses, Items.BULLSEYE_LANTERN_4550, Items.SAPPHIRE_LANTERN_4702) { player, _, _ ->
            sendMessage(player, "The lantern is too hot to do that while it is lit.")
            return@onUseWith true
        }

        val lightableIds = LightSources.values()
            .filter { it.fullId > 0 && it.fullId != it.litId }
            .map { it.fullId }
            .toIntArray()

        onUseWith(IntType.ITEM, Items.TINDERBOX_590, *lightableIds) { player, _, with ->
            val source = LightSources.forId(with.id) ?: return@onUseWith false
            if (getStatLevel(player, Skills.FIREMAKING) < source.level) {
                sendMessage(player, "You need a Firemaking level of at least ${source.level} to light this.")
                return@onUseWith true
            }
            if (player.location.isInRegion(11059)) {
                sendMessage(player, "Your tinderbox is damp from the sea crossing. It won't light here.")
                return@onUseWith true
            }

            playAudio(player, source.sfxId)
            replaceSlot(player, with.asItem().slot, Item(source.litId))
            player.dispatch(LitLightSourceEvent(source.litId))
            sendMessage(player, "You light the ${getItemName(source.litId).lowercase()}.")
            return@onUseWith true
        }

        on(IntType.ITEM, "extinguish") { player, node ->
            val source = LightSources.forLitId(node.id)
            if (source == null) {
                log(this::class.java, Log.WARN, "UNHANDLED EXTINGUISH OPTION: ID = ${node.id}")
                return@on false
            }
            replaceSlot(player, node.asItem().slot, Item(source.fullId))
            return@on true
        }
    }
}

private const val INSERT_CANDLE = "You place the unlit candle inside the lantern."
private const val INSERT_LAMP   = "You place the oil lamp inside its metal frame."
private const val SWAP_SAPPHIRE = "You swap the lantern's sapphire for a lens."

private enum class LanternRecipe(
    val baseId: Int,
    val partId: Int,
    val productId: Int,
    val returnedId: Int? = null,
    val message: String = "You fashion the lens or gem onto the lantern.",
) {
    CANDLE(Items.CANDLE_LANTERN_4527, Items.CANDLE_36, Items.CANDLE_LANTERN_4529, message = INSERT_CANDLE),
    BLACK_CANDLE(Items.CANDLE_LANTERN_4527, Items.BLACK_CANDLE_38, Items.CANDLE_LANTERN_4532, message = INSERT_CANDLE),
    EMPTY_OIL(Items.OIL_LANTERN_FRAME_4540, Items.OIL_LAMP_4525, Items.OIL_LANTERN_4535, message = INSERT_LAMP),
    FILLED_OIL(Items.OIL_LANTERN_FRAME_4540, Items.OIL_LAMP_4522, Items.OIL_LANTERN_4537, message = INSERT_LAMP),
    BULLSEYE(Items.BULLSEYE_LANTERN_4544, Items.LANTERN_LENS_4542, Items.BULLSEYE_LANTERN_4546),
    SAPPHIRE(Items.BULLSEYE_LANTERN_4544, Items.SAPPHIRE_1607, Items.SAPPHIRE_LANTERN_4700),
    EMPTY_SAPPHIRE(Items.BULLSEYE_LANTERN_4546, Items.SAPPHIRE_1607, Items.SAPPHIRE_LANTERN_4700, Items.LANTERN_LENS_4542),
    FILLED_SAPPHIRE(Items.BULLSEYE_LANTERN_4548, Items.SAPPHIRE_1607, Items.SAPPHIRE_LANTERN_4701, Items.LANTERN_LENS_4542),
    EMPTY_BULLSEYE(Items.SAPPHIRE_LANTERN_4700, Items.LANTERN_LENS_4542, Items.BULLSEYE_LANTERN_4546, Items.SAPPHIRE_1607, SWAP_SAPPHIRE),
    FILLED_BULLSEYE(Items.SAPPHIRE_LANTERN_4701, Items.LANTERN_LENS_4542, Items.BULLSEYE_LANTERN_4548, Items.SAPPHIRE_1607, SWAP_SAPPHIRE),
    EMERALD(Items.BULLSEYE_LANTERN_4544, Items.EMERALD_LENS_9066, Items.EMERALD_LANTERN_9064),
    EMPTY_EMERALD(Items.BULLSEYE_LANTERN_4546, Items.EMERALD_LENS_9066, Items.EMERALD_LANTERN_9064, Items.LANTERN_LENS_4542),
    FILLED_EMERALD(Items.BULLSEYE_LANTERN_4548, Items.EMERALD_LENS_9066, Items.EMERALD_LANTERN_9064, Items.LANTERN_LENS_4542),
}
