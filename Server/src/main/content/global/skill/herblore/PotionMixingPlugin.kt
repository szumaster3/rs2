package content.global.skill.herblore

import content.data.Quests
import core.api.*
import core.game.dialogue.SkillDialogueHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Sounds

class PotionMixingPlugin : InteractionListener {
    override fun defineListeners() {
        for (recipe in UnfinishedPotion.values()) register(recipe.recipe)
        for (recipe in FinishedPotion.values()) register(recipe.recipe)
    }

    private fun register(recipe: PotionRecipe) {
        onUseWith(IntType.ITEM, recipe.ingredient, recipe.base, *recipe.extraBases) { player, _, _ ->
            if (recipe.available(player) == 0) {
                sendMessage(player, "You don't have enough ingredients to make this potion.")
                return@onUseWith true
            }
            val handler = object : SkillDialogueHandler(player, SkillDialogue.ONE_OPTION, Item(recipe.product)) {
                override fun create(amount: Int, index: Int) {
                    val count = minOf(amount, recipe.available(player))
                    if (count > 0) PotionMixingTask(player, count, recipe).start()
                }

                override fun getAll(index: Int): Int = recipe.available(player)
            }
            if (recipe.available(player) <= 1) handler.create(1, 0) else handler.open()
            return@onUseWith true
        }
    }
}

internal class PotionRecipe(
    val base: Int,
    val ingredient: Int,
    val product: Int,
    val level: Int,
    val xp: Double,
    val quantity: Int = 1,
    val extraBases: IntArray = intArrayOf(),
    val byproduct: Item? = null,
    val quest: Quests? = null,
    val requireCompletion: Boolean = false,
) {
    val unfinished = base == Items.VIAL_OF_WATER_227 || base == Items.COCONUT_MILK_5935

    fun available(player: Player): Int {
        var count = minOf(amountInInventory(player, base), amountInInventory(player, ingredient) / quantity)
        for (id in extraBases) count = minOf(count, amountInInventory(player, id))
        return count
    }

    fun mix(player: Player): Boolean {
        val changes = InventoryChanges(player)
        if (!changes.removeItem(Item(base)) || !changes.removeItem(Item(ingredient, quantity))) return false
        for (id in extraBases) if (!changes.removeItem(Item(id))) return false
        if (!changes.addItem(Item(product))) return false
        if (byproduct != null && !changes.addItem(byproduct)) return false
        return changes.commit()
    }
}

/**
 * Enum representing unfinished potions used in Herblore.
 * @author Vexia, oftheshire
 */
internal enum class UnfinishedPotion(val base: Int, val ingredient: Int, val product: Int, val level: Int, val quest: Quests? = null) {
    MAGIC_ESSENCE(Items.VIAL_OF_WATER_227, Items.STAR_FLOWER_9017, Items.MAGIC_ESSENCE_UNF_9019, 57, Quests.FAIRYTALE_II_CURE_A_QUEEN),
    GUAM(Items.VIAL_OF_WATER_227, Herbs.GUAM.product.id, Items.GUAM_POTION_UNF_91, 3),
    ROGUE_PURSE(Items.VIAL_OF_WATER_227, Herbs.ROGUES_PUSE.product.id, Items.ROGUES_PURSE_POTION_UNF_4840, 3),
    MARRENTILL(Items.VIAL_OF_WATER_227, Herbs.MARRENTILL.product.id, Items.MARRENTILL_POTION_UNF_93, 5),
    TARROMIN(Items.VIAL_OF_WATER_227, Herbs.TARROMIN.product.id, Items.TARROMIN_POTION_UNF_95, 12),
    OGRE(Items.VIAL_OF_WATER_227, Items.JANGERBERRIES_247, Items.VIAL_2389, 14),
    HARRALANDER(Items.VIAL_OF_WATER_227, Herbs.HARRALANDER.product.id, Items.HARRALANDER_POTION_UNF_97, 22),
    RANARR(Items.VIAL_OF_WATER_227, Herbs.RANARR.product.id, Items.RANARR_POTION_UNF_99, 30),
    TOADFLAX(Items.VIAL_OF_WATER_227, Herbs.TOADFLAX.product.id, Items.TOADFLAX_POTION_UNF_3002, 34),
    SPIRIT_WEED(Items.VIAL_OF_WATER_227, Herbs.SPIRIT_WEED.product.id, Items.SPIRIT_WEED_POTION_UNF_12181, 40),
    WERGALI(Items.VIAL_OF_WATER_227, Herbs.WERGALI.product.id, Items.WERGALI_POTION_UNF_14856, 41),
    IRIT(Items.VIAL_OF_WATER_227, Herbs.IRIT.product.id, Items.IRIT_POTION_UNF_101, 45),
    AVANTOE(Items.VIAL_OF_WATER_227, Herbs.AVANTOE.product.id, Items.AVANTOE_POTION_UNF_103, 50),
    KWUARM(Items.VIAL_OF_WATER_227, Herbs.KWUARM.product.id, Items.KWUARM_POTION_UNF_105, 55),
    SNAPDRAGON(Items.VIAL_OF_WATER_227, Herbs.SNAPDRAGON.product.id, Items.SNAPDRAGON_POTION_UNF_3004, 63),
    CADANTINE(Items.VIAL_OF_WATER_227, Herbs.CADANTINE.product.id, Items.CADANTINE_POTION_UNF_107, 66),
    LANTADYME(Items.VIAL_OF_WATER_227, Herbs.LANTADYME.product.id, Items.LANTADYME_POTION_UNF_2483, 69),
    DWARF_WEED(Items.VIAL_OF_WATER_227, Herbs.DWARF_WEED.product.id, Items.DWARF_WEED_POTION_UNF_109, 72),
    TORSTOL(Items.VIAL_OF_WATER_227, Herbs.TORSTOL.product.id, Items.TORSTOL_POTION_UNF_111, 75),
    STRONG_WEAPON_POISON(Items.COCONUT_MILK_5935, Items.CACTUS_SPINE_6016, Items.WEAPON_POISON_PLUS_UNF_5936, 73),
    SUPER_STRONG_WEAPON_POISON(Items.COCONUT_MILK_5935, Items.CAVE_NIGHTSHADE_2398, Items.WEAPON_POISON_PLUS_PLUS_UNF_5939, 82),
    STRONG_ANTIPOISON(Items.COCONUT_MILK_5935, Herbs.TOADFLAX.product.id, Items.ANTIPOISON_PLUS_UNF_5942, 68),
    SUPER_STRONG_ANTIPOISON(Items.COCONUT_MILK_5935, Herbs.IRIT.product.id, Items.ANTIPOISON_PLUS_PLUS_UNF_5951, 79);

    val recipe = PotionRecipe(base, ingredient, product, level, 0.0, quest = quest)
}

/**
 * Represents finished potions in the Herblore skill.
 * @author Vexia, oftheshire
 */
internal enum class FinishedPotion(val recipe: PotionRecipe) {
    SERUM_207(UnfinishedPotion.TARROMIN, Items.ASHES_592, Items.SERUM_207_3_3410, 15, 50.0, Quests.SHADES_OF_MORTTON),
    SHRINK_ME_QUICK(UnfinishedPotion.TARROMIN, Items.SHRUNK_OGLEROOT_11205, Items.SHRINK_ME_QUICK_11204, 52, 6.0, Quests.GRIM_TALES),
    MAGIC_ESSENCE(UnfinishedPotion.MAGIC_ESSENCE, Items.GORAK_CLAW_POWDER_9018, Items.MAGIC_ESSENCE_3_9022, 57, 130.0),
    ATTACK_POTION(UnfinishedPotion.GUAM, Items.EYE_OF_NEWT_221, Items.ATTACK_POTION_3_121, 3, 25.0),
    ANTIDOTE_POTION(UnfinishedPotion.MARRENTILL, Items.UNICORN_HORN_DUST_235, Items.ANTIPOISON_3_175, 5, 37.5),
    RELIC_BALM(UnfinishedPotion.ROGUE_PURSE, Items.CLEAN_SNAKE_WEED_1526, Items.RELICYMS_BALM_3_4844, 8, 40.0),
    STRENGTH_POTION(UnfinishedPotion.TARROMIN, Items.LIMPWURT_ROOT_225, Items.STRENGTH_POTION_3_115, 12, 50.0),
    OGRE_POTION(UnfinishedPotion.GUAM, Items.JANGERBERRIES_247, Items.VIAL_2390, 14, 10.0),
    RESTORE_POTION(UnfinishedPotion.HARRALANDER, Items.RED_SPIDERS_EGGS_223, Items.RESTORE_POTION_3_127, 22, 62.5),
    ENERGY_POTION(UnfinishedPotion.HARRALANDER, Items.CHOCOLATE_DUST_1975, Items.ENERGY_POTION_3_3010, 26, 67.5),
    DEFENCE_POTION(UnfinishedPotion.RANARR, Items.WHITE_BERRIES_239, Items.DEFENCE_POTION_3_133, 30, 75.0),
    SUPER_FISHING_EXPLOSIVE(UnfinishedPotion.GUAM, Items.RUBIUM_12630, Items.SUPER_FISHING_EXPLOSIVE_12633, 31, 55.0),
    AGILITY_POTION(UnfinishedPotion.TOADFLAX, Items.TOADS_LEGS_2152, Items.AGILITY_POTION_3_3034, 34, 80.0),
    COMBAT_POTION(UnfinishedPotion.HARRALANDER, Items.GOAT_HORN_DUST_9736, Items.COMBAT_POTION_3_9741, 36, 84.0),
    PRAYER_POTION(UnfinishedPotion.RANARR, Items.SNAPE_GRASS_231, Items.PRAYER_POTION_3_139, 38, 87.5),
    SUMMONING_POTION(UnfinishedPotion.SPIRIT_WEED, Items.COCKATRICE_EGG_12109, Items.SUMMONING_POTION_3_12142, 40, 92.0),
    CRAFTING_POTION(UnfinishedPotion.WERGALI, Items.FROG_SPAWN_5004, Items.CRAFTING_POTION_3_14840, 42, 95.0),
    SUPER_ATTACK(UnfinishedPotion.IRIT, Items.EYE_OF_NEWT_221, Items.SUPER_ATTACK_3_145, 45, 100.0),
    SUPER_ANTIDOTE(UnfinishedPotion.IRIT, Items.UNICORN_HORN_DUST_235, Items.SUPER_ANTIPOISON_3_181, 48, 106.3),
    FISHING_POTION(UnfinishedPotion.AVANTOE, Items.SNAPE_GRASS_231, Items.FISHING_POTION_3_151, 50, 112.5),
    SUPER_ENERGY(UnfinishedPotion.AVANTOE, Items.MORT_MYRE_FUNGUS_2970, Items.SUPER_ENERGY_3_3018, 52, 117.5),
    HUNTER_POTION(UnfinishedPotion.AVANTOE, Items.KEBBIT_TEETH_DUST_10111, Items.HUNTER_POTION_3_10000, 53, 120.0),
    SUPER_STRENGTH(UnfinishedPotion.KWUARM, Items.LIMPWURT_ROOT_225, Items.SUPER_STRENGTH_3_157, 55, 125.0),
    FLETCHING_POTION(UnfinishedPotion.WERGALI, Items.WIMPY_FEATHER_11525, Items.FLETCHING_POTION_3_14848, 58, 132.0),
    WEAPON_POISON(UnfinishedPotion.KWUARM, Items.DRAGON_SCALE_DUST_241, Items.WEAPON_POISON_187, 60, 137.5),
    SUPER_RESTORE(UnfinishedPotion.SNAPDRAGON, Items.RED_SPIDERS_EGGS_223, Items.SUPER_RESTORE_3_3026, 63, 142.5),
    SUPER_DEFENCE(UnfinishedPotion.CADANTINE, Items.WHITE_BERRIES_239, Items.SUPER_DEFENCE_3_163, 66, 150.0),
    ANTIFIRE_POTION(UnfinishedPotion.LANTADYME, Items.DRAGON_SCALE_DUST_241, Items.ANTIFIRE_3_2454, 69, 157.5),
    SUPER_RANGING_POTION(UnfinishedPotion.DWARF_WEED, Items.WINE_OF_ZAMORAK_245, Items.RANGING_POTION_3_169, 72, 162.5),
    SUPER_MAGIC(UnfinishedPotion.LANTADYME, Items.POTATO_CACTUS_3138, Items.MAGIC_POTION_3_3042, 76, 172.5),
    ZAMORAK_BREW(UnfinishedPotion.TORSTOL, Items.JANGERBERRIES_247, Items.ZAMORAK_BREW_3_189, 78, 175.0),
    SARADOMIN_BREW(UnfinishedPotion.TOADFLAX, Items.CRUSHED_NEST_6693, Items.SARADOMIN_BREW_3_6687, 81, 180.0),
    STRONG_WEAPON_POISON(UnfinishedPotion.STRONG_WEAPON_POISON, Items.RED_SPIDERS_EGGS_223, Items.WEAPON_POISON_PLUS_5937, 73, 165.0),
    SUPER_STRONG_WEAPON_POISON(UnfinishedPotion.SUPER_STRONG_WEAPON_POISON, Items.POISON_IVY_BERRIES_6018, Items.WEAPON_POISON_PLUS_PLUS_5940, 82, 190.0),
    STRONG_ANTIDOTE(UnfinishedPotion.STRONG_ANTIPOISON, Items.YEW_ROOTS_6049, Items.ANTIPOISON_PLUS_3_5945, 68, 155.0),
    SUPER_STRONG_ANTIDOTE(UnfinishedPotion.SUPER_STRONG_ANTIPOISON, Items.MAGIC_ROOTS_6051, Items.ANTIPOISON_PLUS_PLUS_3_5954, 79, 177.5),
    BLAMISH_OIL(UnfinishedPotion.HARRALANDER, Items.BLAMISH_SNAIL_SLIME_1581, Items.BLAMISH_OIL_1582, 25, 80.0),

    GUTHIX_BALANCE_UNF_1(Items.RESTORE_POTION_1_131, Items.GARLIC_1550, Items.GUTHIX_BALANCE_UNF_7658, 22, 25.0, Quests.IN_AID_OF_THE_MYREQUE),
    GUTHIX_BALANCE_1(Items.GUTHIX_BALANCE_UNF_7658, Items.SILVER_DUST_7650, Items.GUTHIX_BALANCE_1_7666, 22, 25.0, Quests.IN_AID_OF_THE_MYREQUE),
    SANFEW_STEP_1_1(Items.SUPER_RESTORE_1_3030, Items.UNICORN_HORN_DUST_235, Items.MIXTURE_STEP_1_1_10915, 65, 28.5, Quests.ZOGRE_FLESH_EATERS, true),
    SANFEW_STEP_2_1(Items.MIXTURE_STEP_1_1_10915, Items.CLEAN_SNAKE_WEED_1526, Items.MIXTURE_STEP_2_1_10923, 65, 31.5, Quests.ZOGRE_FLESH_EATERS, true),
    SANFEW_SERUM_1(Items.MIXTURE_STEP_2_1_10923, Items.NAIL_BEAST_NAILS_10937, Items.SANFEW_SERUM_1_10931, 65, 36.0, Quests.ZOGRE_FLESH_EATERS, true),

    GUTHIX_BALANCE_UNF_2(Items.RESTORE_POTION_2_129, Items.GARLIC_1550, Items.GUTHIX_BALANCE_UNF_7656, 22, 25.0, Quests.IN_AID_OF_THE_MYREQUE),
    GUTHIX_BALANCE_2(Items.GUTHIX_BALANCE_UNF_7656, Items.SILVER_DUST_7650, Items.GUTHIX_BALANCE_2_7664, 22, 25.0, Quests.IN_AID_OF_THE_MYREQUE),
    SANFEW_STEP_1_2(Items.SUPER_RESTORE_2_3028, Items.UNICORN_HORN_DUST_235, Items.MIXTURE_STEP_1_2_10913, 65, 38.0, Quests.ZOGRE_FLESH_EATERS, true),
    SANFEW_STEP_2_2(Items.MIXTURE_STEP_1_2_10913, Items.CLEAN_SNAKE_WEED_1526, Items.MIXTURE_STEP_2_2_10921, 65, 42.0, Quests.ZOGRE_FLESH_EATERS, true),
    SANFEW_SERUM_2(Items.MIXTURE_STEP_2_2_10921, Items.NAIL_BEAST_NAILS_10937, Items.SANFEW_SERUM_2_10929, 65, 48.0, Quests.ZOGRE_FLESH_EATERS, true),

    GUTHIX_BALANCE_UNF_3(Items.RESTORE_POTION_3_127, Items.GARLIC_1550, Items.GUTHIX_BALANCE_UNF_7654, 22, 25.0, Quests.IN_AID_OF_THE_MYREQUE),
    GUTHIX_BALANCE_3(Items.GUTHIX_BALANCE_UNF_7654, Items.SILVER_DUST_7650, Items.GUTHIX_BALANCE_3_7662, 22, 25.0, Quests.IN_AID_OF_THE_MYREQUE),
    SANFEW_STEP_1_3(Items.SUPER_RESTORE_3_3026, Items.UNICORN_HORN_DUST_235, Items.MIXTURE_STEP_1_3_10911, 65, 47.5, Quests.ZOGRE_FLESH_EATERS, true),
    SANFEW_STEP_2_3(Items.MIXTURE_STEP_1_3_10911, Items.CLEAN_SNAKE_WEED_1526, Items.MIXTURE_STEP_2_3_10919, 65, 52.5, Quests.ZOGRE_FLESH_EATERS, true),
    SANFEW_SERUM_3(Items.MIXTURE_STEP_2_3_10919, Items.NAIL_BEAST_NAILS_10937, Items.SANFEW_SERUM_3_10927, 65, 60.0, Quests.ZOGRE_FLESH_EATERS, true),

    GUTHIX_BALANCE_UNF_4(Items.RESTORE_POTION_4_2430, Items.GARLIC_1550, Items.GUTHIX_BALANCE_UNF_7652, 22, 25.0, Quests.IN_AID_OF_THE_MYREQUE),
    GUTHIX_BALANCE_4(Items.GUTHIX_BALANCE_UNF_7652, Items.SILVER_DUST_7650, Items.GUTHIX_BALANCE_4_7660, 22, 25.0, Quests.IN_AID_OF_THE_MYREQUE),
    SANFEW_STEP_1_4(Items.SUPER_RESTORE_4_3024, Items.UNICORN_HORN_DUST_235, Items.MIXTURE_STEP_1_4_10909, 65, 57.0, Quests.ZOGRE_FLESH_EATERS, true),
    SANFEW_STEP_2_4(Items.MIXTURE_STEP_1_4_10909, Items.CLEAN_SNAKE_WEED_1526, Items.MIXTURE_STEP_2_4_10917, 65, 63.0, Quests.ZOGRE_FLESH_EATERS, true),
    SANFEW_SERUM_4(Items.MIXTURE_STEP_2_4_10917, Items.NAIL_BEAST_NAILS_10937, Items.SANFEW_SERUM_4_10925, 65, 72.0, Quests.ZOGRE_FLESH_EATERS, true),

    RECOVER_SPECIAL(Items.SUPER_ENERGY_3_3018, Items.PAPAYA_FRUIT_5972, Items.RECOVER_SPECIAL_3_15301, 84, 200.0),
    SUPER_ANTIFIRE(Items.ANTIFIRE_3_2454, Items.PHOENIX_FEATHER_4621, Items.SUPER_ANTIFIRE_3_15305, 85, 210.0),
    EXTREME_ATTACK(Items.SUPER_ATTACK_3_145, Items.CLEAN_AVANTOE_261, Items.EXTREME_ATTACK_3_15309, 88, 220.0),
    EXTREME_STRENGTH(Items.SUPER_STRENGTH_3_157, Items.CLEAN_DWARF_WEED_267, Items.EXTREME_STRENGTH_3_15313, 89, 230.0),
    EXTREME_DEFENCE(Items.SUPER_DEFENCE_3_163, Items.CLEAN_LANTADYME_2481, Items.EXTREME_DEFENCE_3_15317, 90, 240.0),
    EXTREME_MAGIC(Items.MAGIC_POTION_3_3042, Items.GROUND_MUD_RUNES_9594, Items.EXTREME_MAGIC_3_15321, 91, 250.0),
    EXTREME_RANGING(PotionRecipe(Items.RANGING_POTION_3_169, Items.GRENWALL_SPIKES_12539, Items.EXTREME_RANGING_3_15325, 92, 260.0, quantity = 5)),
    SUPER_PRAYER(PotionRecipe(Items.PRAYER_POTION_3_139, Items.BONEMEAL_6810, Items.SUPER_PRAYER_3_15329, 94, 270.0, byproduct = Item(Items.EMPTY_POT_1931))),
    OVERLOAD(PotionRecipe(
        Items.EXTREME_ATTACK_3_15309, Items.CLEAN_TORSTOL_269, Items.OVERLOAD_3_15333, 96, 1000.0,
        extraBases = intArrayOf(Items.EXTREME_STRENGTH_3_15313, Items.EXTREME_DEFENCE_3_15317, Items.EXTREME_MAGIC_3_15321, Items.EXTREME_RANGING_3_15325),
        byproduct = Item(Items.VIAL_229, 4),
    ));

    constructor(base: UnfinishedPotion, ingredient: Int, product: Int, level: Int, xp: Double, quest: Quests? = base.quest) :
        this(base.product, ingredient, product, level, xp, quest)

    constructor(base: Int, ingredient: Int, product: Int, level: Int, xp: Double, quest: Quests? = null, requireCompletion: Boolean = false) :
        this(PotionRecipe(base, ingredient, product, level, xp, quest = quest, requireCompletion = requireCompletion))
}

/**
 * @author 'Vexia (original HerblorePulse)
 */
private class PotionMixingTask(
    player: Player,
    private var amount: Int,
    private val potion: PotionRecipe,
    mixingTicks: Int = if (amount == 1) 1 else 2,
) : SkillingTask<Item>(
    player,
    strength = QueueStrength.WEAK,
    cycleTicks = mixingTicks,
    processDelay = mixingTicks,
    resetAnimation = true,
) {

    override fun canContinue(): Boolean {
        if (amount <= 0) return false
        if (!isQuestComplete(player, Quests.DRUIDIC_RITUAL.questName)) {
            sendMessage(player, "You must complete the ${Quests.DRUIDIC_RITUAL.questName} quest before you can use Herblore.")
            return false
        }

        val level = player.skills.getLevel(Skills.HERBLORE, discardAssist = potion.level >= 84)
        if (level < potion.level) {
            sendMessage(player, "You need a Herblore level of at least ${potion.level} in order to do this.")
            return false
        }

        potion.quest?.let { quest ->
            val stage = getQuestStage(player, quest.questName)
            if (stage <= 0 || (potion.requireCompletion && stage != 100)) {
                val action = if (potion.requireCompletion) "complete" else "start"
                sendMessage(player, "You must $action ${quest.questName} to make this potion.")
                return false
            }
        }
        when (potion.product) {
            Items.VIAL_2389, Items.VIAL_2390 -> if (!isQuestComplete(player, Quests.WATCHTOWER.questName)) {
                sendMessage(player, "Hmmm...perhaps I shouldn't try to mix these items together.")
                sendMessage(player, "It might have unpredictable results...")
                return false
            }
            Items.RELICYMS_BALM_3_4844 -> if (!hasStarted(player, Quests.ZOGRE_FLESH_EATERS.questName)) {
                sendMessage(player, "You must start Zogre Flesh Eaters to make Relicym's balm.")
                return false
            }
            Items.SUPER_FISHING_EXPLOSIVE_12633 -> if (!isQuestComplete(player, Quests.KENNITHS_CONCERNS.questName)) {
                sendMessage(player, "You must complete Kennith's Concerns to make this explosive.")
                return false
            }
        }
        return potion.available(player) > 0
    }

    override fun playAnimation() {
        animate(player, Animations.HUMAN_HERBING_VIAL_363)
    }

    override fun process(): Boolean {
        if (!potion.mix(player)) return true

        val ingredient = getItemName(potion.ingredient).lowercase()
        if (potion.unfinished) {
            val base = if (potion.base == Items.COCONUT_MILK_5935) "coconut milk" else "vial of water"
            sendMessage(player, "You put the ${ingredient.removePrefix("clean ")} into the $base.")
        } else {
            rewardXP(player, Skills.HERBLORE, potion.xp)
            sendMessage(player, "You mix the $ingredient into your potion.")
        }
        playAudio(player, Sounds.GRIND_2608)
        return --amount == 0
    }
}
