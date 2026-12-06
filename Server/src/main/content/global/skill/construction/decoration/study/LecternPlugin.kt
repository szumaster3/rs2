package content.global.skill.construction.decoration.study

import content.data.GameAttributes
import content.global.skill.construction.Decoration
import content.region.misthalin.varrock.diary.VarrockAchievementDiary
import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.dialogue.InputType
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation.*
import core.game.interaction.OptionHandler
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.combat.spell.MagicStaff
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Components
import shared.consts.Items
import shared.consts.Scenery
import shared.consts.Animations
import shared.consts.Vars

/**
 * Handles lectern interactions.
 */
@Initializable
class LecternPlugin : OptionHandler() {

    /**
     * Represents all teleport-tablet buttons inside the lectern interface.
     */
    private enum class TeleportTabButton(val buttonId: Int, val requiredLevel: Int, val xp: Double, val tabItem: Int, val requiredDecorations: Array<Decoration>, vararg requiredItems: Item) {
        ARDOUGNE(2, 51, 61.0, Items.ARDOUGNE_TELEPORT_8011, arrayOf(Decoration.TEAK_EAGLE_LECTERN, Decoration.MAHOGANY_EAGLE_LECTERN), SOFT_CLAY, Item(Items.LAW_RUNE_563, 2), Item(Items.WATER_RUNE_555, 2)),
        BONES_TO_BANANNAS(3, 15, 25.0, Items.BONES_TO_BANANAS_8014, arrayOf(Decoration.DEMON_LECTERN, Decoration.TEAK_DEMON_LECTERN, Decoration.MAHOGANY_DEMON_LECTERN), SOFT_CLAY, Item(Items.NATURE_RUNE_561), Item(Items.EARTH_RUNE_557, 2), Item(Items.WATER_RUNE_555, 2)),
        BONES_TO_PEACHES(4, 60, 35.5, Items.BONES_TO_PEACHES_8015, arrayOf(Decoration.MAHOGANY_DEMON_LECTERN), SOFT_CLAY, Item(Items.NATURE_RUNE_561, 2), Item(Items.EARTH_RUNE_557, 4), Item(Items.WATER_RUNE_555, 4)),
        CAMELOT(5, 45, 55.5, Items.CAMELOT_TELEPORT_8010, arrayOf(Decoration.TEAK_EAGLE_LECTERN, Decoration.MAHOGANY_EAGLE_LECTERN), SOFT_CLAY, Item(Items.LAW_RUNE_563), Item(Items.AIR_RUNE_556, 5)),
        ENCHANT_DIAMOND(6, 57, 67.0, Items.ENCHANT_DIAMOND_8019, arrayOf(Decoration.TEAK_DEMON_LECTERN, Decoration.MAHOGANY_DEMON_LECTERN), SOFT_CLAY, Item(Items.COSMIC_RUNE_564), Item(Items.EARTH_RUNE_557, 10)),
        ENCHANT_DRAGONSTONE(7, 68, 78.0,Items.ENCHANT_DRAGONSTN_8020, arrayOf(Decoration.MAHOGANY_DEMON_LECTERN), SOFT_CLAY, Item(Items.COSMIC_RUNE_564), Item(Items.EARTH_RUNE_557, 15), Item(Items.WATER_RUNE_555, 15)),
        ENCHANT_EMERALD(8, 27, 37.0, Items.ENCHANT_EMERALD_8017, arrayOf(Decoration.DEMON_LECTERN, Decoration.TEAK_DEMON_LECTERN, Decoration.MAHOGANY_DEMON_LECTERN), SOFT_CLAY, Item(Items.COSMIC_RUNE_564), Item(Items.AIR_RUNE_556, 3)),
        ENCHANT_ONYX(9, 87, 97.0, Items.ENCHANT_ONYX_8021, arrayOf(Decoration.MAHOGANY_DEMON_LECTERN), SOFT_CLAY, Item(Items.COSMIC_RUNE_564), Item(Items.EARTH_RUNE_557, 20), Item(Items.FIRE_RUNE_554, 20)),
        ENCHANT_RUBY(10, 49, 59.0, Items.ENCHANT_RUBY_8018, arrayOf(Decoration.TEAK_DEMON_LECTERN, Decoration.MAHOGANY_DEMON_LECTERN), SOFT_CLAY, Item(Items.COSMIC_RUNE_564), Item(Items.FIRE_RUNE_554, 5)),
        ENCHANT_SAPPHIRE(11, 7, 17.5, Items.ENCHANT_SAPPHIRE_8016, arrayOf(Decoration.OAK_LECTERN, Decoration.EAGLE_LECTERN, Decoration.TEAK_EAGLE_LECTERN, Decoration.MAHOGANY_EAGLE_LECTERN, Decoration.DEMON_LECTERN, Decoration.TEAK_DEMON_LECTERN, Decoration.MAHOGANY_DEMON_LECTERN), SOFT_CLAY, Item(Items.COSMIC_RUNE_564), Item(Items.WATER_RUNE_555)),
        FALADOR(12, 37, 48.0, Items.FALADOR_TELEPORT_8009, arrayOf(Decoration.EAGLE_LECTERN, Decoration.TEAK_EAGLE_LECTERN, Decoration.MAHOGANY_EAGLE_LECTERN), SOFT_CLAY, Item(Items.LAW_RUNE_563), Item(Items.WATER_RUNE_555), Item(Items.AIR_RUNE_556, 3)),
        LUMBRIDGE(13, 31, 41.0, Items.LUMBRIDGE_TELEPORT_8008, arrayOf(Decoration.EAGLE_LECTERN, Decoration.TEAK_EAGLE_LECTERN, Decoration.MAHOGANY_EAGLE_LECTERN), SOFT_CLAY, Item(Items.LAW_RUNE_563), Item(Items.EARTH_RUNE_557), Item(Items.AIR_RUNE_556, 3)),
        HOUSE(14, 40, 30.0, Items.TELEPORT_TO_HOUSE_8013, arrayOf(Decoration.MAHOGANY_EAGLE_LECTERN), SOFT_CLAY, Item(Items.LAW_RUNE_563), Item(Items.EARTH_RUNE_557), Item(Items.AIR_RUNE_556)),
        VARROCK(15, 25, 35.0, Items.VARROCK_TELEPORT_8007, arrayOf(Decoration.OAK_LECTERN, Decoration.EAGLE_LECTERN, Decoration.TEAK_EAGLE_LECTERN, Decoration.MAHOGANY_EAGLE_LECTERN, Decoration.DEMON_LECTERN, Decoration.TEAK_DEMON_LECTERN, Decoration.MAHOGANY_DEMON_LECTERN), SOFT_CLAY, Item(Items.LAW_RUNE_563), Item(Items.FIRE_RUNE_554), Item(Items.AIR_RUNE_556, 3)),
        WATCHTOWER(16, 58, 68.0, Items.WATCHTOWER_TPORT_8012, arrayOf(Decoration.MAHOGANY_EAGLE_LECTERN), SOFT_CLAY, Item(Items.LAW_RUNE_563, 2), Item(Items.EARTH_RUNE_557, 2));

        val requiredItemsList = requiredItems.toList()

        /**
         * Checks that the player meets all requirements for crafting the tablet.
         */
        fun checkRequirements(player: Player): Boolean {
            val objectId = player.getAttribute<Int>(GameAttributes.CON_LECTERN_OBJECT) ?: 0

            if (
                player.spellBookManager.spellBook == 192 &&
                getStatLevel(player, Skills.MAGIC) < requiredLevel
            ) {
                sendMessage(player, "You need a Magic level of $requiredLevel to make that.")
                return false
            }

            if (this == BONES_TO_PEACHES && !player.savedData.activityData.unlockBoneToPeachSpell) {
                sendMessage(player, "You need the Bones to Peaches ability from Mage Training Arena first.")
                return false
            }

            if (requiredDecorations.none { it.objectId == objectId }) {
                sendMessage(player, "You're unable to make this tablet on this lectern.")
                return false
            }

            if (!inInventory(player, SOFT_CLAY.id)) {
                sendMessage(player, "You need a piece of soft clay in order to make a tablet.")
                return false
            }

            val missingItems =
                requiredItemsList.filter { item ->
                    val staff = MagicStaff.forId(item.id)
                    val hasStaff = staff != null && anyInEquipment(player, *staff.staves)
                    !hasStaff && !inInventory(player, item.id, item.amount)
                }

            val productName = getItemName(tabItem).lowercase()
            if (missingItems.isNotEmpty()) {
                val names = missingItems.joinToString(", ") { getItemName(it.definition!!.id).lowercase() }
                sendMessage(
                    player,
                    "You need $names to make $productName."
                )
                return false
            }

            return true
        }

        companion object {
            private val byId = values().associateBy { it.buttonId }
            /**
             * Gets the matching [TeleportTabButton] definition for a button id.
             */
            fun forId(id: Int) = byId[id]
        }
    }

    override fun newInstance(arg: Any?): Plugin<Any> {
        (Scenery.LECTERN_13642..Scenery.LECTERN_13648).forEach { id ->
            SceneryDefinition.forId(id).handlers["option:study"] = this
        }
        return this
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val id = node.asScenery().id
        setAttribute(player, GameAttributes.CON_LECTERN_OBJECT, id)

        player.lock(3)
        player.animator.animate(Animation(Animations.FEUD_POISONING_BEER_1894))
        queueScript(player, 2, QueueStrength.SOFT) {
            openInterface(player, Components.POH_MAGIC_TABLETS_400)
            return@queueScript stopExecuting(player)
        }
        return true
    }

    /**
     * Handles the magic tablet interface.
     */
    class MagicTabletInterface : InterfaceListener {

        // script2678 selects the enabled tablet models using varclient_943.
        private val lecternTypes =
            mapOf(
                Decoration.OAK_LECTERN to 1,
                Decoration.EAGLE_LECTERN to 2,
                Decoration.DEMON_LECTERN to 3,
                Decoration.TEAK_EAGLE_LECTERN to 4,
                Decoration.TEAK_DEMON_LECTERN to 5,
                Decoration.MAHOGANY_EAGLE_LECTERN to 6,
                Decoration.MAHOGANY_DEMON_LECTERN to 7,
            )

        override fun defineInterfaceListeners() {

            onOpen(Components.POH_MAGIC_TABLETS_400) { player, _ ->
                val deco =
                    Decoration.forObjectId(
                        getAttribute(player, GameAttributes.CON_LECTERN_OBJECT, 0)
                    )
                setVarc(player, Vars.VARC_POH_LECTERN_TYPE_943, lecternTypes[deco] ?: 0)
                return@onOpen true
            }

            onNative(Components.POH_MAGIC_TABLETS_400) { player, _, operation, button, slot, _ ->
                if (slot != -1) return@onNative false
                val tablet = TeleportTabButton.forId(button) ?: return@onNative false
                val amount = when (operation) {
                    OP1 -> 1
                    OP2 -> 5
                    OP3 -> 10
                    OP4 -> {
                        sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->
                            val requested = value as? Int ?: return@sendInputDialogue
                            if (requested > 0) makeTablets(player, tablet, requested)
                        }
                        return@onNative true
                    }
                    OP5 -> amountInInventory(player, SOFT_CLAY.id)
                    else -> return@onNative false
                }
                makeTablets(player, tablet, amount)
                true
            }
        }

        private fun makeTablets(player: Player, tablet: TeleportTabButton, amount: Int) {
            if (!player.interfaceManager.hasMainComponent(Components.POH_MAGIC_TABLETS_400)) return
            if (!tablet.checkRequirements(player)) {
                resetAnimator(player)
                return
            }
            if (amount <= 0 || !player.interfaceManager.close()) return
            val lectern = getAttribute(player, GameAttributes.CON_LECTERN_OBJECT, 0)
            var remaining = amount.coerceAtMost(amountInInventory(player, SOFT_CLAY.id))

            queueScript(player, 1, QueueStrength.NORMAL) { stage ->
                if (getAttribute(player, GameAttributes.CON_LECTERN_OBJECT, 0) != lectern ||
                    !tablet.checkRequirements(player)) return@queueScript stopExecuting(player)
                if (stage % 2 == 0) {
                    val hasStaff = MagicStaff.values().any { staff -> anyInEquipment(player, *staff.staves) }
                    player.animate(Animation(if (hasStaff) 4068 else 4067))
                    return@queueScript delayScript(player, 3)
                }

                val ingredients = tablet.requiredItemsList.filterNot { item ->
                    val staff = MagicStaff.forId(item.id)
                    staff != null && anyInEquipment(player, *staff.staves)
                }
                if (!removeItems(player, ingredients)) return@queueScript stopExecuting(player)
                rewardXP(player, Skills.MAGIC, tablet.xp)
                addItemOrDrop(player, tablet.tabItem)
                if (tablet == TeleportTabButton.VARROCK &&
                    (lectern == Decoration.MAHOGANY_EAGLE_LECTERN.objectId ||
                        lectern == Decoration.MAHOGANY_DEMON_LECTERN.objectId)) {
                    finishDiaryTask(player, DiaryType.VARROCK, 2, VarrockAchievementDiary.Companion.HardTasks.MAKE_VARROCK_TELEPORT_TABLET_OR_MAHOGANY_LECTERN)
                    setVarbit(player, Vars.VARBIT_DIARY_VARROCK_MAKE_TELEPORT_TABLET_OR_LECTERN_4035, 1, true)
                }
                remaining--
                if (remaining > 0) delayScript(player, 1) else stopExecuting(player)
            }
        }

        private fun removeItems(player: Player, items: List<Item>): Boolean {
            for (item in items) {
                if (!removeItem(player, item)) {
                    sendMessage(player, "You do not have ${item.definition?.name?.lowercase()} to make the tablet.")
                    return false
                }
            }
            return true
        }
    }

    companion object {
        private val SOFT_CLAY = Item(Items.SOFT_CLAY_1761)
    }
}
