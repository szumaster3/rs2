package content.global.skill.herblore

import content.data.Quests

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Items

class GuthixRestBrewingPlugin : InteractionListener {

    override fun defineListeners() {

        onUseWith(IntType.ITEM, herbsArray, *teaMixes) { player, used, base ->
            handleMix(player, used.asItem(), base.asItem())
            return@onUseWith true
        }
    }

    private fun handleMix(player: Player, from: Item, to: Item): Boolean {
        if (!hasRequirement(player, Quests.DRUIDIC_RITUAL.questName)) return false
        if (getQuestStage(player, Quests.ONE_SMALL_FAVOUR.questName) <= 0) {
            sendMessage(player, "You must start One Small Favour to make Guthix Rest Tea.")
            return false
        }

        if (getDynLevel(player, Skills.HERBLORE) < 18) {
            sendMessage(player, "You need a Herblore level of at least 18 to mix a Guthix Rest Tea.")
            return false
        }

        val herb: Item
        val mix: Item

        if (from.id in herbIds) {
            herb = from
            mix = to
        } else {
            herb = to
            mix = from
        }

        val upgradedTea = GuthixRest.nextMix(mix.id, herb.id)
        if (upgradedTea == null) {
            sendMessage(player, "Nothing interesting happens.")
            return false
        }

        val changes = InventoryChanges(player)
        if (!changes.replaceItem(mix, Item(upgradedTea.product)) ||
            !changes.replaceItem(herb, null) || !changes.commit()
        ) return false

        sendMessage(
            player,
            "You place the ${herb.name.lowercase().replace(" leaf", "")} into the steamy mixture" +
                    if (upgradedTea == GuthixRest.COMPLETE_MIX) {
                        " and make Guthix Rest Tea."
                    } else {
                        "."
                    }
        )

        rewardXP(player, Skills.HERBLORE, upgradedTea.xp)
        return true
    }

    companion object {
        private val herbIds = setOf(
            Items.CLEAN_GUAM_249,
            Items.CLEAN_MARRENTILL_251,
            Items.CLEAN_HARRALANDER_255
        )

        private val herbsArray = herbIds.toIntArray()

        private val teaMixes = GuthixRest.values()
            .map { it.product }
            .toIntArray() + Items.CUP_OF_HOT_WATER_4460
    }
}

private enum class GuthixRest(val ingredients: List<Int>, val product: Int) {
    HERB_TEA_MIX_1(listOf(Items.CLEAN_HARRALANDER_255), Items.HERB_TEA_MIX_4464),
    HERB_TEA_MIX_2(listOf(Items.CLEAN_GUAM_249), Items.HERB_TEA_MIX_4466),
    HERB_TEA_MIX_3(listOf(Items.CLEAN_MARRENTILL_251), Items.HERB_TEA_MIX_4468),
    HERB_TEA_MIX_4(listOf(Items.CLEAN_HARRALANDER_255, Items.CLEAN_MARRENTILL_251), Items.HERB_TEA_MIX_4470),
    HERB_TEA_MIX_5(listOf(Items.CLEAN_HARRALANDER_255, Items.CLEAN_GUAM_249), Items.HERB_TEA_MIX_4472),
    HERB_TEA_MIX_6(listOf(Items.CLEAN_GUAM_249, Items.CLEAN_GUAM_249), Items.HERB_TEA_MIX_4474),
    HERB_TEA_MIX_7(listOf(Items.CLEAN_GUAM_249, Items.CLEAN_MARRENTILL_251), Items.HERB_TEA_MIX_4476),
    HERB_TEA_MIX_8(listOf(Items.CLEAN_HARRALANDER_255, Items.CLEAN_MARRENTILL_251, Items.CLEAN_GUAM_249), Items.HERB_TEA_MIX_4478),
    HERB_TEA_MIX_9(listOf(Items.CLEAN_GUAM_249, Items.CLEAN_GUAM_249, Items.CLEAN_MARRENTILL_251), Items.HERB_TEA_MIX_4480),
    HERB_TEA_MIX_10(listOf(Items.CLEAN_GUAM_249, Items.CLEAN_GUAM_249, Items.CLEAN_HARRALANDER_255), Items.HERB_TEA_MIX_4482),
    COMPLETE_MIX(listOf(Items.CLEAN_GUAM_249, Items.CLEAN_GUAM_249, Items.CLEAN_MARRENTILL_251, Items.CLEAN_HARRALANDER_255), Items.GUTHIX_REST_3_4419);

    // The four additions grant 59.5 XP in total.
    val xp: Double get() = if (this == COMPLETE_MIX) 16.0 else 13.5 + ingredients.size * 0.5

    companion object {
        private val all = values()
        private val transitions by lazy {
            val byIngredients = all.associateBy { it.ingredients.sorted() }
            val herbs = all.flatMap { it.ingredients }.distinct()
            val mixes = HashMap<Int, Map<Int, GuthixRest>>()
            fun next(ingredients: List<Int>): Map<Int, GuthixRest> = HashMap<Int, GuthixRest>().apply {
                for (herb in herbs) {
                    byIngredients[(ingredients + herb).sorted()]?.let { put(herb, it) }
                }
            }
            mixes[Items.CUP_OF_HOT_WATER_4460] = next(emptyList())
            for (mix in all) mixes[mix.product] = next(mix.ingredients)
            mixes
        }

        /**
         * Returns the recipe obtained by adding a herb to an existing tea mix.
         */
        fun nextMix(teaId: Int, herbId: Int): GuthixRest? =
            transitions[teaId]?.get(herbId)
    }
}
