package content.global.skill.fletching

import content.global.skill.summoning.familiar.npc.BeaverNPC
import content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.plugin.ZogreUtils
import content.region.kandarin.east_ardougne.diary.ArdougneAchievementDiary
import core.api.*
import core.game.dialogue.SkillDialogueHandler
import core.game.dialogue.SkillDialogueHandler.SkillDialogue
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.zone.ZoneBorders
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import core.tools.StringUtils
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds

private const val SACRED_CLAY_KNIFE = Items.SACRED_CLAY_FLETCHING_KNIFE_14111

/**
 * Carving logs, fitting crossbow limbs and stringing bows.
 * @author ceik, Vexia
 * @see <a href="https://runescape.wiki/w/Fletching?oldid=2040436">Fletching reference</a>
 */
class BowFletchingPlugin : InteractionListener {
    override fun defineListeners() {
        val bows = BowRecipe.values()
        val crossbows = bows.filter { it.stock != null }
        val cuts = listOf(ARROW_SHAFTS, OGRE_SHAFTS) + bows.map { it.carve() }
        val knives = intArrayOf(Items.KNIFE_946, SACRED_CLAY_KNIFE)
        for ((log, options) in cuts.groupBy { it.base }) {
            onUseWith(IntType.ITEM, knives, log) { player, knife, _ ->
                if (clockReady(player, Clocks.SKILLING)) offerCuts(player, knife, options)
                return@onUseWith true
            }
            onUseWith(IntType.NPC, log, NPCs.LORE_BEAVER_6808) { player, _, target ->
                if (target is BeaverNPC && target.canFletchFor(player) && clockReady(player, Clocks.SKILLING)) {
                    offerCuts(player, target, options)
                }
                return@onUseWith true
            }
        }

        val limbs = crossbows.map { requireNotNull(it.limbs) }.toIntArray()
        val strings = intArrayOf(Items.BOW_STRING_1777, Items.CROSSBOW_STRING_9438)
        for (bow in bows) {
            val stringing = bow.string()
            onUseWith(IntType.ITEM, strings, bow.unstrung) { player, string, _ ->
                if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
                if (string.id != stringing.extra) {
                    sendMessage(player, "That's not the right kind of string for this.")
                } else {
                    offerAssembly(player, stringing)
                }
                return@onUseWith true
            }

            val stock = bow.stock ?: continue
            val assembly = bow.fitLimbs(stock)
            onUseWith(IntType.ITEM, limbs, stock) { player, limb, _ ->
                if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true
                if (limb.id != assembly.extra) {
                    sendMessage(player, "That's not the right limb to attach to that stock.")
                } else {
                    offerAssembly(player, assembly)
                }
                return@onUseWith true
            }
        }
    }

    private fun offerCuts(player: Player, tool: Node, options: List<BowStep>) {
        val type = when (options.size) {
            1 -> SkillDialogue.ONE_OPTION
            2 -> SkillDialogue.TWO_OPTION
            3 -> SkillDialogue.THREE_OPTION
            else -> SkillDialogue.FOUR_OPTION
        }

        val products = options.map { Item(it.product) }.toTypedArray()
        val handler = object : SkillDialogueHandler(player, type, *products) {
            override fun create(amount: Int, index: Int) {
                val step = options.getOrNull(index) ?: return
                if (amount > 0) BowTask(player, step, amount, tool).start()
            }

            override fun getAll(index: Int): Int =
                options.getOrNull(index)?.available(player) ?: 0

            override fun getName(item: Item): String {
                val name = item.name

                return when {// https://youtu.be/oEaNmK4qYw0?si=YuePq6y84iFbU11H&t=82
                    item.id == Items.ARROW_SHAFT_52 -> "15 Arrow shafts"
                    name.endsWith("stock", true) -> "Crossbow Stock"
                    name.endsWith("shortbow (u)", true) ->
                        name.replace("shortbow (u)", "Short Bow", true)
                    name.endsWith("longbow (u)", true) ->
                        name.replace("longbow (u)", "Long Bow", true)
                    else -> super.getName(item)
                }
            }
        }

        if (options.size == 1) {
            handler.create(handler.getAll(0), 0)
        } else {
            handler.open()
        }
    }

    private fun offerAssembly(player: Player, step: BowStep) {
        sendSkillDialogue(player) {
            withItems(step.product)
            create { _, amount ->
                if (amount > 0) BowTask(player, step, amount).start()
            }
            calculateMaxAmount { step.available(player) }
        }
    }
}

private enum class BowRecipe(
    val log: Int,
    val unstrung: Int,
    val finished: Int,
    val level: Int,
    val xp: Double,
    val stringAnimation: Int,
    val stock: Int? = null,
    val limbs: Int? = null,
    val limbAnimation: Int? = null,
) {
    SHORT_BOW(Items.LOGS_1511, Items.SHORTBOW_U_50, Items.SHORTBOW_841, 5, 5.0, Animations.STAR_USE_TELESCOPE_6678),
    LONG_BOW(Items.LOGS_1511, Items.LONGBOW_U_48, Items.LONGBOW_839, 10, 10.0, Animations.NATURAL_ROCKS_METEORITE_STRIKE_6684),
    OAK_SHORTBOW(Items.OAK_LOGS_1521, Items.OAK_SHORTBOW_U_54, Items.OAK_SHORTBOW_843, 20, 16.5, Animations.STAR_SPRITE_PET_SPAWN_6679),
    OAK_LONGBOW(Items.OAK_LOGS_1521, Items.OAK_LONGBOW_U_56, Items.OAK_LONGBOW_845, 25, 25.0, Animations.NATURAL_ROCKS_METEORITE_HIT_6685),
    COMP_OGRE_BOW(Items.ACHEY_TREE_LOGS_2862, Items.UNSTRUNG_COMP_BOW_4825, Items.COMP_OGRE_BOW_4827, 30, 45.0, Animations.NATURAL_ROCKS_METEORITE_HIT_6685),
    WILLOW_SHORTBOW(Items.WILLOW_LOGS_1519, Items.WILLOW_SHORTBOW_U_60, Items.WILLOW_SHORTBOW_849, 35, 33.3, Animations.STAR_SPRITE_PET_DESPAWN_6680),
    WILLOW_LONGBOW(Items.WILLOW_LOGS_1519, Items.WILLOW_LONGBOW_U_58, Items.WILLOW_LONGBOW_847, 40, 41.5, Animations.STARSPRITE_IDLE_6686),
    MAPLE_SHORTBOW(Items.MAPLE_LOGS_1517, Items.MAPLE_SHORTBOW_U_64, Items.MAPLE_SHORTBOW_853, 50, 50.0, Animations.SHOOTING_STAR_FALLING_6681),
    MAPLE_LONGBOW(Items.MAPLE_LOGS_1517, Items.MAPLE_LONGBOW_U_62, Items.MAPLE_LONGBOW_851, 55, 58.3, Animations.STARSPRITE_IDLE_EXTRA_6687),
    YEW_SHORTBOW(Items.YEW_LOGS_1515, Items.YEW_SHORTBOW_U_68, Items.YEW_SHORTBOW_857, 65, 67.5, Animations.SHOOTING_STAR_FALLING_IMPACT_6682),
    YEW_LONGBOW(Items.YEW_LOGS_1515, Items.YEW_LONGBOW_U_66, Items.YEW_LONGBOW_855, 70, 75.0, Animations.STARSPRITE_CRAWL_6688),
    MAGIC_SHORTBOW(Items.MAGIC_LOGS_1513, Items.MAGIC_SHORTBOW_U_72, Items.MAGIC_SHORTBOW_861, 80, 83.3, Animations.SHOOTING_STAR_FALLEN_POSITION_STILL_6683),
    MAGIC_LONGBOW(Items.MAGIC_LOGS_1513, Items.MAGIC_LONGBOW_U_70, Items.MAGIC_LONGBOW_859, 85, 91.5, Animations.STARSPRITE_WALK_6689),
    BRONZE_CBOW(Items.LOGS_1511, Items.BRONZE_CBOW_U_9454, Items.BRONZE_CROSSBOW_9174, 9, 6.0, Animations.XBOWS_STRINGING_CROSSBOW_BRONZE_6671,
        Items.WOODEN_STOCK_9440, Items.BRONZE_LIMBS_9420, Animations.XBOWS_FLETCHING_WOOD_BRONZE_4436),
    BLURITE_CBOW(Items.OAK_LOGS_1521, Items.BLURITE_CBOW_U_9456, Items.BLURITE_CROSSBOW_9176, 24, 16.0, Animations.XBOWS_STRINGING_CROSSBOW_BLURITE_6672,
        Items.OAK_STOCK_9442, Items.BLURITE_LIMBS_9422, Animations.XBOWS_FLETCHING_OAK_BLURITE_4437),
    IRON_CBOW(Items.WILLOW_LOGS_1519, Items.IRON_CBOW_U_9457, Items.IRON_CROSSBOW_9177, 39, 22.0, Animations.XBOWS_STRINGING_CROSSBOW_IRON_6673,
        Items.WILLOW_STOCK_9444, Items.IRON_LIMBS_9423, Animations.XBOWS_FLETCHING_WILLOW_IRON_4438),
    STEEL_CBOW(Items.TEAK_LOGS_6333, Items.STEEL_CBOW_U_9459, Items.STEEL_CROSSBOW_9179, 46, 27.0, Animations.XBOWS_STRINGING_CROSSBOW_STEEL_6674,
        Items.TEAK_STOCK_9446, Items.STEEL_LIMBS_9425, Animations.XBOWS_FLETCHING_TEAK_STEEL_4439),
    MITHRIL_CBOW(Items.MAPLE_LOGS_1517, Items.MITHRIL_CBOW_U_9461, Items.MITH_CROSSBOW_9181, 54, 32.0, Animations.XBOWS_STRINGING_CROSSBOW_MITHRIL_6675,
        Items.MAPLE_STOCK_9448, Items.MITHRIL_LIMBS_9427, Animations.XBOWS_FLETCHING_MAPLE_MITHRIL_4440),
    ADAMANT_CBOW(Items.MAHOGANY_LOGS_6332, Items.ADAMANT_CBOW_U_9463, Items.ADAMANT_CROSSBOW_9183, 61, 41.0, Animations.XBOWS_STRINGING_CROSSBOW_ADAMANTITE_6676,
        Items.MAHOGANY_STOCK_9450, Items.ADAMANTITE_LIMBS_9429, Animations.XBOWS_FLETCHING_MAHOGANY_ADAMANTITE_4441),
    RUNITE_CBOW(Items.YEW_LOGS_1515, Items.RUNITE_CBOW_U_9465, Items.RUNE_CROSSBOW_9185, 69, 50.0, Animations.XBOWS_STRINGING_CROSSBOW_RUNITE_6677,
        Items.YEW_STOCK_9452, Items.RUNITE_LIMBS_9431, Animations.XBOWS_FLETCHING_YEW_RUNITE_4442);

    fun carve(): BowStep {
        val bones = if (this == COMP_OGRE_BOW) Items.WOLF_BONES_2859 else null
        return BowStep(log, stock ?: unstrung, level, xp, bones, firstCutTicks = if (stock == null) 3 else 2)
    }

    fun fitLimbs(stockId: Int) = BowStep(
        stockId, unstrung, level, xp * 2, requireNotNull(limbs), requireNotNull(limbAnimation),
    )

    fun string(): BowStep {
        val string = if (stock == null) Items.BOW_STRING_1777 else Items.CROSSBOW_STRING_9438
        return BowStep(unstrung, finished, level, xp, string, stringAnimation)
    }
}

private val ARROW_SHAFTS = BowStep(Items.LOGS_1511, Items.ARROW_SHAFT_52, 1, 5.0, amount = 15, firstCutTicks = 2)
private val OGRE_SHAFTS = BowStep(Items.ACHEY_TREE_LOGS_2862, Items.OGRE_ARROW_SHAFT_2864, 5, 6.4)

internal fun fletchArrowShafts(player: Player, amount: Int) {
    val knife = findItem(player, Items.KNIFE_946) ?: return
    if (amount > 0) BowTask(player, ARROW_SHAFTS, amount, knife).start()
}

private class BowStep(
    val base: Int,
    val product: Int,
    val level: Int,
    val xp: Double,
    val extra: Int? = null,
    val animation: Int = if (base == Items.MAGIC_LOGS_1513) Animations.HUMAN_MAGIC_FLETCHING_7211 else Animations.HUMAN_FLETCHING_1248,
    val amount: Int = 1,
    val firstCutTicks: Int = 3,
) {
    fun available(player: Player): Int {
        val count = amountInInventory(player, base)
        return if (extra == null) count else minOf(count, amountInInventory(player, extra))
    }

    fun message(quantity: Int): String {
        if (extra == Items.BOW_STRING_1777) return "You add a string to the bow."
        if (extra == Items.CROSSBOW_STRING_9438) return "You add a string to the crossbow."
        if (extra != null && extra != Items.WOLF_BONES_2859) return "You attach the metal limbs to the stock."
        // https://youtu.be/nIcAqkjDWNg?si=OWSArEyqw-94DHQ1&t=126
        if (quantity > 1) return "You carefully cut the wood into $quantity arrow shafts."
        val name = getItemName(product).replace("(u)", "").trim().lowercase()
        val article = if (StringUtils.isPlusN(name)) "an" else "a"

        return "You carefully cut the logs into $article $name."
    }
}

private fun BeaverNPC.canFletchFor(player: Player): Boolean =
    player.familiarManager.familiar === this && owner === player && isActive && !isInvisible && ticks > 0

private class BowTask(
    player: Player,
    private val step: BowStep,
    private var remaining: Int,
    private val tool: Node? = null,
) : SkillingTask<BeaverNPC>(
    player,
    node = tool as? BeaverNPC,
    cycleTicks = if (tool == null) 2 else 3,
    // Shaft and stock batches finish at ticks 2, 5, 8, ... from the first animation.
    processDelay = if (tool == null) 2 else step.firstCutTicks,
    strength = QueueStrength.WEAK,
    waitForSkillingClock = false,
) {
    private val initialAmount = remaining
    private var currentKnife = tool as? Item

    override fun canContinue(): Boolean {
        if (getDynLevel(player, Skills.FLETCHING) < step.level) {
            sendDialogue(player, "You need a Fletching level of ${step.level} or above to do that.")
            return false
        }
        if ((step.product == Items.UNSTRUNG_COMP_BOW_4825 || step.product == Items.COMP_OGRE_BOW_4827) &&
            !ZogreUtils.knowsCompositeBow(player)
        ) {
            sendDialogue(player, "You need Grish to show you how to make a composite ogre bow.")
            return false
        }
        if (tool is Item && !inInventory(player, currentKnife ?: return false)) return false
        if (tool is BeaverNPC && !tool.canFletchFor(player)) return false
        if (!inInventory(player, step.base)) {
            val name = getItemName(step.base).lowercase()
            sendMessage(player, if (remaining == initialAmount) "You need $name to do this." else "You have run out of $name.")
            return false
        }
        val extra = step.extra
        if (extra != null && !inInventory(player, extra)) {
            sendMessage(player, "You need ${getItemName(extra).lowercase()} to do this.")
            return false
        }
        return true
    }

    override fun playAnimation() {
        player.animate(Animation.create(step.animation))
    }

    override fun process(): Boolean {
        val quantity = if (step === OGRE_SHAFTS) RandomFunction.randomInclusive(2, 6) else step.amount
        val inputs = listOfNotNull(Item(step.base), step.extra?.let { Item(it) })
        val product = Item(step.product, quantity)
        val knife = currentKnife?.takeIf { it.id == SACRED_CLAY_KNIFE && step.product in UNSTRUNG_BOWS }
        var nextKnife: Item? = null
        var noSpace = false
        val success = inventoryTransaction(player) {
            for (input in inputs) {
                if (!removeItem(input)) return@inventoryTransaction false
            }
            if (knife != null) {
                if (!discharge(knife, 2)) return@inventoryTransaction false
                nextKnife = replacementTool
            }
            addItem(product).also { noSpace = !it }
        }
        if (!success) {
            if (noSpace) sendDialogue(player, "You do not have enough inventory space.")
            return true
        }
        if (knife != null) currentKnife = nextKnife
        val breaks = knife != null && currentKnife == null
        val sound = when {
            tool != null -> Sounds.FLETCH_2605
            step.extra == Items.BOW_STRING_1777 -> Sounds.STRING_BOW_2606
            step.extra == Items.CROSSBOW_STRING_9438 -> Sounds.STRING_CROSSBOW_2924
            else -> Sounds.FLETCH_CROSSBOW_2922
        }
        playAudio(player, sound)
        if (breaks) {
            sendMessage(player, "Your sacred clay fletching knife disintegrates.")
        }
        rewardXP(player, Skills.FLETCHING, if (knife != null) step.xp * 2 else step.xp)
        sendMessage(player, step.message(quantity))
        when (step.product) {
            Items.YEW_STOCK_9452, Items.RUNITE_CBOW_U_9465, Items.RUNE_CROSSBOW_9185 ->
                ArdougneAchievementDiary.makeRuneCrossbowFromScratch(player, step.product)
            Items.MAGIC_SHORTBOW_861 -> if (SEERS_BANK.any { it.insideBorder(player) }) {
                finishDiaryTask(player, DiaryType.SEERS_VILLAGE, 2, 2)
            }
        }
        remaining--
        return breaks || remaining == 0
    }

    companion object {
        private val UNSTRUNG_BOWS = BowRecipe.values().filter { it.stock == null }.map { it.unstrung }.toSet()
        private val SEERS_BANK = listOf(ZoneBorders(2721, 3489, 2724, 3493, 0), ZoneBorders(2727, 3487, 2730, 3490, 0))
    }
}
