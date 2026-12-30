package content.global.skill.smithing

import content.data.GameAttributes
import content.data.Quests
import core.api.*
import core.game.container.impl.EquipmentContainer
import core.game.dialogue.Chathead
import core.game.dialogue.InputType
import core.game.event.ResourceProducedEvent
import core.game.interaction.Clocks
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.tools.Log
import core.tools.RandomFunction
import core.tools.StringUtils
import shared.consts.*

val FURNACES = intArrayOf(Scenery.FURNACE_4304, Scenery.FURNACE_6189, Scenery.LAVA_FORGE_9390, Scenery.FURNACE_11010, Scenery.FURNACE_11666, Scenery.FURNACE_12100, Scenery.FURNACE_12809, Scenery.SMALL_FURNACE_14921, Scenery.FURNACE_18497, Scenery.CLAY_FORGE_21303, Scenery.FURNACE_26814, Scenery.FURNACE_30021, Scenery.FURNACE_30510, Scenery.FURNACE_36956, Scenery.FURNACE_37651, Scenery.FURNACE_45310)

class SmeltingPlugin : InteractionListener, InterfaceListener {

    override fun defineListeners() {

        onUseWith(IntType.SCENERY, Items.PERFECT_GOLD_ORE_446, *FURNACES) { player, _, _ ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true

            sendSkillDialogue(player) {
                withItems(Items.PERFECT_GOLD_BAR_2365)

                create { _, amount ->
                    var remaining = amount

                    queueScript(player, 0, QueueStrength.WEAK) { stage ->
                        if (stage > 0 && inInventory(player, Items.PERFECT_GOLD_ORE_446)) {
                            val smelted = inventoryTransaction(player) {
                                removeItem(Items.PERFECT_GOLD_ORE_446) &&
                                        addItem(Items.PERFECT_GOLD_BAR_2365)
                            }

                            if (!smelted) return@queueScript stopExecuting(player)

                            sendMessage(player, "You retrieve a bar of gold from the furnace.")
                            rewardXP(player, Skills.SMITHING, 22.5)

                            remaining--
                        }

                        if (remaining <= 0) return@queueScript stopExecuting(player)

                        if (!inInventory(player, Items.PERFECT_GOLD_ORE_446)) {
                            sendMessage(
                                player,
                                if (remaining == amount) "You do not have any gold ore to smelt."
                                else "You have run out of gold ore."
                            )
                            return@queueScript stopExecuting(player)
                        }

                        sendMessage(player, "You place a lump of gold in the furnace.")
                        playAudio(player, Sounds.FURNACE_2725)
                        animate(player, 3243)

                        return@queueScript delayScript(player, 4)
                    }
                }

                calculateMaxAmount {
                    amountInInventory(player, Items.PERFECT_GOLD_ORE_446)
                }
            }

            return@onUseWith true
        }

        /*
         * Handles creating cannonballs.
         */

        onUseWith(IntType.SCENERY, Items.STEEL_BAR_2353, *FURNACES) { player, _, _ ->
            if (!clockReady(player, Clocks.SKILLING)) return@onUseWith true

            if (!isQuestComplete(player, Quests.DWARF_CANNON.questName)) {
                sendDialogue(player, "You need to complete the ${Quests.DWARF_CANNON.questName} quest in order to do this.")
                return@onUseWith true
            }

            if (getDynLevel(player, Skills.SMITHING) < 35) {
                sendDialogue(player, "You need a Smithing level of at least 35 in order to do this.")
                return@onUseWith true
            }

            if (!inInventory(player, Items.AMMO_MOULD_4)) {
                sendDialogue(player, "You need an ammo mould in order to make a cannonball.")
                return@onUseWith true
            }

            if (!hasSpaceFor(player, Item(Items.CANNONBALL_2, 4))) {
                sendDialogue(player, "You do not have enough inventory space.")
                return@onUseWith true
            }

            sendSkillDialogue(player) {
                withItems(Items.STEEL_BAR_2353) // https://youtu.be/DCXEX2eMReA?si=AADJTBRiVCiFFJ0N&t=157

                create { _, amount ->
                    var remaining = amount

                    queueScript(player, 0, QueueStrength.WEAK) { stage: Int ->
                        if (remaining <= 0) return@queueScript stopExecuting(player)

                        if (!inInventory(player, Items.STEEL_BAR_2353)) {
                            sendMessage(
                                player,
                                if (remaining == amount) "You need a steel bar to make cannonballs."
                                else "You have run out of steel bars."
                            )
                            return@queueScript stopExecuting(player)
                        }

                        when (stage % 4) {
                            0 -> {
                                sendMessage(player, "You heat the steel bar into a liquid state.")
                                playAudio(player, Sounds.FURNACE_2725)
                                animate(player, Animations.DUNGEON_ULTHVEN_CRASSIAN_LEVIATHAN_BITE_ATTACK_LEFT_3243)
                                return@queueScript delayScript(player, 3)
                            }

                            1 -> {
                                sendMessage(player, "You pour the molten metal into your cannonball mould.")
                                animate(player, Animations.HUMAN_PICKUPFLOOR_827)
                                return@queueScript delayScript(player, 1)
                            }

                            2 -> {
                                sendMessage(player, "The molten metal cools slowly to form 4 cannonballs.")
                                return@queueScript delayScript(player, 3)
                            }

                            3 -> {
                                if (removeItem(player, Item(Items.STEEL_BAR_2353, 1))) {
                                    addItem(player, Items.CANNONBALL_2, 4)
                                    rewardXP(player, Skills.SMITHING, 25.6)
                                } else {
                                    return@queueScript stopExecuting(player)
                                }

                                animate(player, Animations.HUMAN_PICKUPFLOOR_827)

                                remaining--

                                return@queueScript delayClock(player, Clocks.SKILLING, 3, true)
                            }

                            else -> return@queueScript stopExecuting(player)
                        }
                    }
                }

                calculateMaxAmount {
                    amountInInventory(player, Items.STEEL_BAR_2353)
                }
            }

            return@onUseWith true
        }

        /*
         * Handles furnace options interaction.
         */

        on(IntType.SCENERY, "smelt", "smelt-ore") { player, node ->
            if (node.id == Scenery.FURNACE_26814 && !isDiaryComplete(player, DiaryType.VARROCK, 0)) {
                if (!GameWorld.settings!!.isMembers) {
                    sendNPCDialogue(player, NPCs.JEFFERY_6298, "Keep away from that! It's dangerous!")
                } else {
                    sendNPCDialogue(player, NPCs.JEFFERY_6298, "You want to use my furnace?", Chathead.HALF_ASKING)
                    addDialogueAction(player) { _, _ ->
                        sendNPCDialogue(
                            player,
                            NPCs.JEFFERY_6298,
                            "No one can use my furnace! Only I can use my furnace!",
                            Chathead.ANNOYED
                        )
                    }
                    sendMessage(
                        player,
                        "You need to have completed the easy tasks in the Varrock Diary in order to use this."
                    )
                }
                return@on true
            }
            openChatbox(player, Components.SMELTING_311)
            return@on true
        }

        /*
         * Handles use option for tutorial furnace.
         */

        on(Scenery.FURNACE_3044, IntType.SCENERY, "use") { player, _ ->
            if (!inBorders(player, getRegionBorders(TUTORIAL_REGION))) {
                openChatbox(player, Components.SMELTING_311)
                return@on true
            }

            val hasTin = inInventory(player, Items.TIN_ORE_438)
            val hasCopper = inInventory(player, Items.COPPER_ORE_436)

            val message = if (hasTin != hasCopper) {
                "You do not have the required ores to make this bar."
            } else {
                "This is a furnace for smelting metal. To use it simply click on the ore you wish to smelt then click on the furnace you would like to use."
            }

            sendChatboxMessage(player, message)
            return@on true
        }

        /*
         * Handles use the ores on furnaces.
         */

        onUseWith(IntType.SCENERY, getOreIds(), *FURNACES) { player, _, with ->
            if (with.id != Scenery.FURNACE_26814 || isDiaryComplete(player, DiaryType.VARROCK, 0)) {
                openChatbox(player, Components.SMELTING_311)
                return@onUseWith true
            }

            if (!GameWorld.settings!!.isMembers) {
                sendNPCDialogue(player, NPCs.JEFFERY_6298, "Keep away from that! It's dangerous!")
                return@onUseWith true
            }

            findLocalNPC(player, NPCs.JEFFERY_6298)?.let { face(it, player, 3) }

            sendNPCDialogue(player, NPCs.JEFFERY_6298, "You want to use my furnace?", Chathead.HALF_ASKING)
            addDialogueAction(player) { _, _ ->
                sendNPCDialogue(player, NPCs.JEFFERY_6298, "No one can use my furnace! Only I can use my furnace!", Chathead.ANNOYED)
            }

            return@onUseWith true
        }

        /*
         * Handles tutorial island interaction.
         */

        onUseWith(IntType.SCENERY, tutorialOres, Scenery.FURNACE_3044) { player, used, _ ->
            if (!inInventory(player, Items.TIN_ORE_438) || !inInventory(player, Items.COPPER_ORE_436)) {
                sendChatboxMessage(player,
                    "You do not have the required ores to make this bar.",
                )
                return@onUseWith false
            }
            if (removeItem(player, Item(Items.TIN_ORE_438, 1)) && removeItem(player, Item(Items.COPPER_ORE_436, 1))) {
                animate(player, smeltAnimation)
                playAudio(player, Sounds.FURNACE_2725, 1)
                sendChatboxMessage(player, "You smelt the copper and tin together in the furnace.")
                sendChatboxMessage(player, "You retrieve a bar of bronze from the furnace.", 3)
                queueScript(player, 3, QueueStrength.SOFT) {
                    addItem(player, Items.BRONZE_BAR_2349)
                    rewardXP(player, Skills.SMITHING, Bar.BRONZE.experience)
                    player.dispatch(
                        ResourceProducedEvent(
                            Bar.BRONZE.product.id,
                            1,
                            used.asItem(),
                            original = if (used.id != Items.TIN_ORE_438) Items.COPPER_ORE_436 else Items.TIN_ORE_438,
                        ),
                    )
                    return@queueScript stopExecuting(player)
                }
            }
            return@onUseWith true
        }
    }

    companion object {
        private const val FIRST_MODEL = 3
        private const val FIRST_ACTION = 12
        private const val FIRST_LABEL = 15
        private const val CUSTOM_AMOUNT = -1
        private val amounts = intArrayOf(CUSTOM_AMOUNT, 10, 5, 1)
        private val bars = listOf(
            Bar.BRONZE, Bar.BLURITE, Bar.IRON, Bar.SILVER, Bar.STEEL,
            Bar.GOLD, Bar.MITHRIL, Bar.ADAMANT, Bar.RUNITE,
        )

        private val smeltAnimation = Animation(Animations.DUNGEON_ULTHVEN_CRASSIAN_LEVIATHAN_BITE_ATTACK_LEFT_3243)
        private val tutorialOres = intArrayOf(Items.TIN_ORE_438, Items.COPPER_ORE_436)

        private const val TUTORIAL_REGION = 12436

        private fun getOreIds(): IntArray {
            val ids = mutableListOf<Int>()
            for (bar in Bar.values()) {
                for (item in bar.ores) {
                    ids.add(item.id)
                }
            }
            return ids.toIntArray()
        }
    }

    /**
     * @author 'Vexia
     * @author 'Vexia (original SmeltingInterface.BarButton)
     */
    override fun defineInterfaceListeners() {
        onOpen(Components.SMELTING_311) { player, component ->
            // The nine models in interface_311 line up with the nine labelled button groups.
            bars.forEachIndexed { index, bar ->
                sendItemZoomOnInterface(player, component.id, FIRST_MODEL + index, bar.product.id, 160)
                val canSmelt = getDynLevel(player, Skills.SMITHING) >= bar.level &&
                    bar.ores.all { player.inventory.contains(it.id, it.amount) } &&
                    (bar != Bar.BLURITE || isQuestComplete(player, Quests.THE_KNIGHTS_SWORD.questName))
                val color = if (canSmelt) "000000" else "a00000"
                val name = if (bar == Bar.RUNITE) "Rune" else StringUtils.formatDisplayName(bar.name)
                sendString(player, "<br><br><br><br><col=$color>$name", component.id, FIRST_LABEL + index * amounts.size)
            }
            true
        }

        onNative(Components.SMELTING_311) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            // IF3 lists X, 10, 5 and 1 on consecutive static components for each bar.
            val index = button - FIRST_ACTION
            if (index !in 0 until bars.size * amounts.size) return@onNative false
            val bar = bars[index / amounts.size]
            val amount = amounts[index % amounts.size]
            closeChatBox(player)
            if (amount == CUSTOM_AMOUNT) {
                sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->
                    val requested = value as? Int ?: return@sendInputDialogue
                    if (requested > 0) {
                        SmeltingTask(player, null, bar, requested).start()
                    }
                }
            } else {
                SmeltingTask(player, null, bar, amount).start()
            }
            true
        }
    }
}

/**
 * Represents a smithing bar definition.
 * @author 'Vexia
 */
enum class Bar(
    val level: Int,
    val experience: Double,
    val product: Item,
    vararg ores: Item
) {
    BRONZE(1, 6.2, Item(Items.BRONZE_BAR_2349, 1), Item(Items.COPPER_ORE_436, 1), Item(Items.TIN_ORE_438, 1)),
    BLURITE(8, 8.0, Item(Items.BLURITE_BAR_9467, 1), Item(Items.BLURITE_ORE_668, 1)),
    IRON(15, 12.5, Item(Items.IRON_BAR_2351, 1), Item(Items.IRON_ORE_440, 1)),
    SILVER(20, 13.7, Item(Items.SILVER_BAR_2355, 1), Item(Items.SILVER_ORE_442, 1)),
    STEEL(30, 17.5, Item(Items.STEEL_BAR_2353, 1), Item(Items.COAL_453, 2), Item(Items.IRON_ORE_440, 1)),
    GOLD(40, 22.5, Item(Items.GOLD_BAR_2357, 1), Item(Items.GOLD_ORE_444, 1)),
    PERFECT_GOLD(40, 22.5, Item(Items.PERFECT_GOLD_BAR_2365, 1), Item(Items.PERFECT_GOLD_ORE_446, 1)),
    MITHRIL(50, 30.0, Item(Items.MITHRIL_BAR_2359, 1), Item(Items.MITHRIL_ORE_447, 1), Item(Items.COAL_453, 4)),
    ADAMANT(70, 37.5, Item(Items.ADAMANTITE_BAR_2361, 1), Item(Items.ADAMANTITE_ORE_449, 1), Item(Items.COAL_453, 6)),
    RUNITE(85, 50.0, Item(Items.RUNITE_BAR_2363, 1), Item(Items.RUNITE_ORE_451, 1), Item(Items.COAL_453, 8));

    val ores: Array<Item> = Array(ores.size) { ores[it] }

    companion object {

        private val idToBar = HashMap<Int, Bar>()
        private val oreIdToBar = HashMap<Int, Bar>()

        init {
            for (bar in values()) {
                idToBar[bar.product.id] = bar

                for (ore in bar.ores) {
                    oreIdToBar[ore.id] = bar
                }
            }
        }

        /**
         * Finds bar by product item id.
         */
        @JvmStatic
        fun forId(id: Int): Bar? = idToBar[id]

        /**
         * Finds bar by ore item id.
         */
        fun forOre(id: Int): Bar? = oreIdToBar[id]
    }
}

/**
 * @author 'Vexia
 */
internal class SmeltingTask(
    player: Player,
    node: Item?,
    private val bar: Bar?,
    private var amount: Int,
    private val castSuperheat: (() -> Boolean)? = null,
    private val prepareSuperheat: (() -> List<Item>?)? = null,
    private val completeSuperheat: (() -> Unit)? = null,
) : SkillingTask<Item>(
    player, node,
    cycleTicks = if (castSuperheat != null || prepareSuperheat != null) 1 else 5,
    strength = if (castSuperheat != null || prepareSuperheat != null) QueueStrength.NORMAL else QueueStrength.WEAK,
    processDelay = if (castSuperheat != null || prepareSuperheat != null) 0 else 4,
    resetAnimation = castSuperheat == null && prepareSuperheat == null,
) {
    private val superHeat = castSuperheat != null || prepareSuperheat != null
    private var ringDepleted = false
    private var hasProcessedOre = false

    override fun canStart(): Boolean = amount > 0

    override fun canContinue(): Boolean {
        if (bar == null || amount <= 0) {
            return false
        }
        if (getDynLevel(player, Skills.SMITHING) < bar.level) {
            sendMessage(
                player,
                "You need a Smithing level of at least ${bar.level} to smelt ${
                    bar.product.name.lowercase().replace(" bar", ".")
                }"
            )
            return false
        }

        if (bar == Bar.BLURITE && !isQuestComplete(player, Quests.THE_KNIGHTS_SWORD.questName)) {
            sendDialogue(player, "You need complete the Knights' Sword to smelt this bar.")
            return false
        }

        for (item in bar.ores) {
            if (!player.inventory.contains(item.id, item.amount)) {
                if (hasProcessedOre) {
                    val itemName = getItemName(item.id).lowercase()
                    sendMessage(player, "You have run out of $itemName to smelt.")
                } else {
                    sendMessage(player, "You do not have the required ores to make this bar.")
                }
                return false
            }
        }
        return true
    }


    override fun playAnimation() {
        if (!superHeat) {
            animate(player, Animations.DUNGEON_ULTHVEN_CRASSIAN_LEVIATHAN_BITE_ATTACK_LEFT_3243)
            playAudio(player, Sounds.FURNACE_2725)
        }
    }

    override fun process(): Boolean {
        if (castSuperheat != null && !castSuperheat.invoke()) return true
        val spellCost = if (prepareSuperheat != null) prepareSuperheat.invoke() ?: return true else emptyList()
        if (!superHeat) {
            sendMessage(
                player,
                "You place a lump of " + StringUtils.formatDisplayName(bar.toString()).lowercase() + " in the furnace.",
            )
        }
        val bar = bar ?: return true
        val refined = success(player)
        val doubleBar = refined && !superHeat && amount >= 2 &&
            withinDistance(player, Location(3107, 3500, 0)) &&
            player.achievementDiaryManager.getDiary(DiaryType.VARROCK)!!.level != -1 &&
            player.achievementDiaryManager.checkSmithReward(bar) &&
            bar.ores.all { inInventory(player, it.id, it.amount * 2) } &&
            RandomFunction.random(100) <= 10
        val amt = if (doubleBar) 2 else 1
        val processed = inventoryTransaction(player) {
            spellCost.all { removeItem(it) } &&
                bar.ores.all { removeItem(it.id, it.amount * amt) } &&
                (!refined || addItem(bar.product.id, amt))
        }
        if (!processed) return true
        hasProcessedOre = true
        if (superHeat) {
            completeSuperheat?.invoke()
            visualize(
                player,
                Animations.HUMAN_CASTSUPERHEATITEM_725,
                Graphics(shared.consts.Graphics.SUPERHEAT_REWORK_SPOTANIM_1_148, 96),
            )
        }
        if (refined) {
            if (doubleBar) {
                sendMessage(player, "The magic of the Varrock armour enables you to smelt 2 bars at the same time.")
            }
            player.dispatch(ResourceProducedEvent(bar.product.id, amt, player, -1))
            var xp = this.bar.experience * amt

            if (((player.equipment[EquipmentContainer.SLOT_HANDS] != null && player.equipment[EquipmentContainer.SLOT_HANDS]!!.id == Items.GOLDSMITH_GAUNTLETS_776)) && this.bar.product.id == Items.GOLD_BAR_2357) {
                xp = 56.2 * amt
            }
            rewardXP(player, Skills.SMITHING, xp)
            if (!superHeat) {
                sendMessage(
                    player,
                    "You retrieve a bar of " +
                            this.bar.product.name
                                .lowercase()
                                .replace(" bar", " from the furnace.")
                )
            }
        } else {
            sendMessage(player, "The ore is too impure and you fail to refine it.")
        }
        amount -= amt
        return amount < 1 || ringDepleted
    }

    private fun hasForgingRing(player: Player): Boolean = inEquipment(player, RING_OF_FORGING,1)

    fun success(player: Player): Boolean {
        if (bar === Bar.IRON && !superHeat) {
            if (hasForgingRing(player)) {
                var charges = player.getAttribute(GameAttributes.ROF_CHARGES,140) - 1
                if (charges <= 0) {
                    if (removeItem(player, Items.RING_OF_FORGING_2568, Container.EQUIPMENT)) {
                        charges = 140
                        sendMessage(
                            player,
                            "Your Ring of forging uses up its last charge and disintegrates."
                        )
                        ringDepleted = true
                    } else {
                        log(this.javaClass, Log.ERR, "Failed to delete empty ring of forging for player " + player.name)
                        return false
                    }
                }
                setAttribute(player,"/save:${GameAttributes.ROF_CHARGES}",charges)
                return true
            } else {
                return RandomFunction.nextBool()
            }
        }
        return true
    }

    companion object {
        private const val RING_OF_FORGING = Items.RING_OF_FORGING_2568
    }
}
