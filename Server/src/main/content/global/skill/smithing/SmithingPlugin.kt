package content.global.skill.smithing

import content.data.GameAttributes
import content.data.Quests
import content.region.kandarin.east_ardougne.diary.ArdougneAchievementDiary
import core.api.*
import core.game.event.ResourceProducedEvent
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.tools.RandomFunction
import core.tools.StringUtils
import shared.consts.*

/**
 * @author 'Vexia
 */
class SmithingPlugin : InteractionListener, InterfaceListener {

    companion object {

        internal val ANVIL = intArrayOf(
            Scenery.ANVIL_2782,
            Scenery.ANVIL_2783,
            Scenery.ANVIL_4306,
            Scenery.ANVIL_6150,
            Scenery.ANVIL_17073,
            Scenery.ANVIL_22725,
            Scenery.LATHE_26817,
            Scenery.ANVIL_26822,
            Scenery.ANVIL_37622,
            Scenery.ANVIL_43048
        )

        private val BARS = intArrayOf(
            Items.BRONZE_BAR_2349,
            Items.IRON_BAR_2351,
            Items.STEEL_BAR_2353,
            Items.MITHRIL_BAR_2359,
            Items.ADAMANTITE_BAR_2361,
            Items.RUNITE_BAR_2363,
            Items.BLURITE_BAR_9467
        )

        /**
         * Build smithing interface components.
         */
        fun buildComponents(player: Player, item: Item) {

            val type = BarType.getBarTypeForId(item.id)
                ?: return

            val interfaceId = Components.SMITHING_NEW_300
            openInterface(player, interfaceId)
            if (player.interfaceManager.opened?.id != interfaceId) return
            setAttribute(player, "smith-type", type)

            val isBlurite = type == BarType.BLURITE
            val bars = Bars.getBars(type)
            val visibleRows = bars.map { it.smithingType.child - 1 }.toSet()

            sendInterfaceConfig(player, interfaceId, 15, isBlurite)
            sendInterfaceConfig(player, interfaceId, 16, isBlurite)
            sendInterfaceConfig(player, interfaceId, 249, !isBlurite)
            SmithingType.values().map { it.child - 1 }.distinct().forEach { row ->
                sendInterfaceConfig(player, interfaceId, row, row !in visibleRows)
            }

            for (bar in bars) {
                val smithingType = bar.smithingType
                val hasLevel = player.getSkills().getLevel(Skills.SMITHING) >= bar.level
                val hasItems = player.inventory.contains(bar.barType.barType, smithingType.required)
                val name = smithingType.displayText
                val color = if (hasLevel) "<col=FFFFFF>" else ""
                val reqColor = if (hasItems) "<col=2DE120>" else ""
                val suffix = if (smithingType.required > 1) "s" else ""

                sendString(player, color + name, interfaceId, smithingType.displayName)
                sendString(player, reqColor + smithingType.required + " Bar" + suffix, interfaceId, smithingType.displayName + 1)
                sendItemOnInterface(player, interfaceId, smithingType.child, bar.product, smithingType.productAmount)
            }

            sendString(player, type.barName, interfaceId, 14)
        }
    }

    override fun defineListeners() {
        /*
         * Handles using the bars on anvil.
         */

        onUseWith(IntType.SCENERY, BARS, *ANVIL) { player, used, with ->
            if (!inInventory(player, Items.HAMMER_2347, 1)) {
                sendDialogue(player, "You need a hammer to work the metal with.")
                return@onUseWith false
            }
            if (!isQuestComplete(player, Quests.DORICS_QUEST.questName) && with.asScenery().id == Scenery.ANVIL_2782) {
                sendDialogue(player, "Property of Doric the Dwarf.")
                return@onUseWith false
            }
            if (!isQuestComplete(player, Quests.THE_KNIGHTS_SWORD.questName) && used.id == Items.BLURITE_BAR_9467) {
                sendDialogue(player, "You need complete the Knights' Sword to work the metal with.")
                return@onUseWith false
            }

            val bar = Bar.forId(used.asItem().id)
            var item = used.asItem()

            if (used.asItem().id == Items.HAMMER_2347) {
                for (i in player.inventory.toArray()) {
                    if (i == null) {
                        continue
                    }
                    val bar = Bar.forId(i.id)
                    if (bar != null) {
                        item = i
                        break
                    }
                }
            }
            if (bar == null) {
                return@onUseWith false
            }
            if (getStatLevel(player, Skills.SMITHING) < bar.level) {
                sendDialogue(player, "You need a Smithing level of at least " + bar.level + " to work " + getItemName(bar.product.id).lowercase() + "s.")
                return@onUseWith false
            }

            buildComponents(player, item!!)
            return@onUseWith true
        }
    }

    /**
     * @author 'Vexia
     */
    override fun defineInterfaceListeners() {
        onNative(Components.SMITHING_NEW_300) { player, component, operation, buttonID, slot, _ ->
            if (operation != 0 || slot != -1 || player.interfaceManager.opened !== component) return@onNative false
            val barType = getAttribute<BarType?>(player, "smith-type", null) ?: return@onNative false

            val item = Bars.getItemId(buttonID, barType)
            val bar = Bars.forId(item) ?: return@onNative true

            val amount = SmithingType.forButton(player, bar, buttonID, bar.barType.barType)

            setAttribute(player, "smith-bar", bar)
            setAttribute(player, "smith-item", bar)

            closeInterface(player)
            if (amount == -1) {
                sendInputDialogue(player, true, "Enter the amount:") { value ->
                    val requested = value as? Int ?: return@sendInputDialogue
                    if (requested > 0) SmithingTask(player, Item(item), bar, requested).start()
                }
                return@onNative true
            }

            SmithingTask(player, Item(item), bar, amount).start()
            return@onNative true
        }
    }
}

/**
 * @author Emperor
 */
internal enum class SmithingType(
    val required: Int,
    val child: Int,
    val displayName: Int,
    val button: IntArray,
    val productAmount: Int,
    val displayText: String,
) {
    TYPE_DAGGER(1, 18, 19, intArrayOf(24, 23, 22, 21), 1, "Dagger"),
    TYPE_AXE(1, 26, 27, intArrayOf(32, 31, 30, 29), 1, "Hatchet"),
    TYPE_MACE(1, 34, 35, intArrayOf(40, 39, 38, 37), 1, "Mace"),
    TYPE_MEDIUM_HELM(1, 42, 43, intArrayOf(48, 47, 46, 45), 1, "Medium helm"),
    TYPE_CROSSBOW_BOLT(1, 50, 51, intArrayOf(56, 55, 54, 53), 10, "Crossbow bolts"),
    TYPE_Crossbow_Bolt(1, 251, 252, intArrayOf(257, 256, 255, 254), 10, "Crossbow bolts"),
    TYPE_SWORD(1, 58, 59, intArrayOf(64, 63, 62, 61), 1, "Sword"),
    TYPE_DART_TIP(1, 66, 67, intArrayOf(72, 71, 70, 69), 10, "Dart tips"),
    TYPE_NAIL(1, 74, 75, intArrayOf(80, 79, 78, 77), 15, "Nails"),
    TYPE_BULLSEYE(1, 162, 163, intArrayOf(168, 167, 166, 165), 1, "Bullseye lantern"),
    TYPE_SPIT_IRON(1, 90, 91, intArrayOf(96, 95, 94, 93), 1, "Spit iron"),
    TYPE_WIRE(1, 82, 83, intArrayOf(88, 87, 86, 85), 1, "Bronze wire"),
    TYPE_ARROW_TIP(1, 106, 107, intArrayOf(112, 111, 110, 109), 15, "Arrow tips"),
    TYPE_SCIMITAR(2, 114, 115, intArrayOf(120, 119, 118, 117), 1, "Scimitar"),
    TYPE_CROSSBOW_LIMB(1, 122, 123, intArrayOf(128, 127, 126, 125), 1, "Crossbow limbs"),
    TYPE_Crossbow_Limb(1, 259, 260, intArrayOf(265, 264, 263, 262), 1, "Crossbow limbs"),
    TYPE_LONGSWORD(2, 130, 131, intArrayOf(136, 135, 134, 133), 1, "Longsword"),
    TYPE_THROWING_KNIFE(1, 138, 139, intArrayOf(144, 143, 142, 141), 5, "Throwing knife"),
    TYPE_FULL_HELM(2, 146, 147, intArrayOf(152, 151, 150, 149), 1, "Full helm"),
    TYPE_SQUARE_SHIELD(2, 154, 155, intArrayOf(160, 159, 158, 157), 1, "Square shield"),
    TYPE_OIL_LANTERN(1, 162, 163, intArrayOf(168, 167, 166, 165), 1, "Oil lantern frame"),
    TYPE_GRAPPLE_TIP(1, 170, 171, intArrayOf(176, 175, 174, 173), 1, "Grapple tip"),
    TYPE_STUDS(1, 98, 99, intArrayOf(104, 103, 102, 101), 1, "Studs"),
    TYPE_WARHAMMER(3, 178, 179, intArrayOf(184, 183, 182, 181), 1, "Warhammer"),
    TYPE_BATTLE_AXE(3, 186, 187, intArrayOf(192, 191, 190, 189), 1, "Battleaxe"),
    TYPE_CHAINBODY(3, 194, 195, intArrayOf(200, 199, 198, 197), 1, "Chainbody"),
    TYPE_KITE_SHIELD(3, 202, 203, intArrayOf(208, 207, 206, 205), 1, "Kiteshield"),
    TYPE_CLAWS(2, 210, 211, intArrayOf(216, 215, 214, 213), 1, "Claws"),
    TYPE_TWO_HAND_SWORD(3, 218, 219, intArrayOf(224, 223, 222, 221), 1, "2-h sword"),
    TYPE_PLATE_SKIRT(3, 226, 227, intArrayOf(232, 231, 230, 229), 1, "Plateskirt"),
    TYPE_PLATELEG(3, 234, 235, intArrayOf(240, 239, 238, 237), 1, "Platelegs"),
    TYPE_PLATEBODY(5, 242, 243, intArrayOf(248, 247, 246, 245), 1, "Platebody"),
    TYPE_PICKAXE(2, 267, 268, intArrayOf(273, 272, 271, 270), 1, "Pickaxe"),
    ;

    companion object {
        /**
         * Gets the smithing quantity based on the clicked button.
         *
         * @return the amount to smith, or `-1` if invalid
         */
        fun forButton(player: Player, bar: Bars?, button: Int, item: Int): Int {
            var count = 0
            if (bar == null) {
                return -1
            }
            for (i in bar.smithingType.button.indices) {
                if (bar.smithingType.button[i] != button) {
                    count++
                } else {
                    if (count == 0) {
                        count = 1
                    } else if (count == 1) {
                        count = 5
                    } else if (count == 2) {
                        count = -1
                    } else if (count == 3) {
                        count = player.inventory.getAmount(Item(item))
                    }
                    return count
                }
            }
            return -1
        }
    }
}

/**
 * @author Emperor
 */
internal enum class BarType(val barType: Int, @JvmField val experience: Double, val barName: String) {
    BRONZE(Items.BRONZE_BAR_2349, 12.5, "Bronze Smithing"),
    BLURITE(Items.BLURITE_BAR_9467, 17.0, "Blurite Smithing"),
    IRON(Items.IRON_BAR_2351, 25.0, "Iron Smithing"),
    STEEL(Items.STEEL_BAR_2353, 37.5, "Steel Smithing"),
    MITHRIL(Items.MITHRIL_BAR_2359, 50.0, "Mithril Smithing"),
    ADAMANT(Items.ADAMANTITE_BAR_2361, 62.5, "Adamant Smithing"),
    RUNITE(Items.RUNITE_BAR_2363, 75.0, "Runite Smithing"),
    ;

    companion object {
        /**
         * Returns the [BarType] to the given item id.
         *
         * @param itemId the id of the bar item
         * @return the matching [BarType], or `null` if no match is found
         */
        fun getBarTypeForId(itemId: Int): BarType? {
            when (itemId) {
                Items.BRONZE_BAR_2349 -> return BRONZE
                Items.IRON_BAR_2351 -> return IRON
                Items.STEEL_BAR_2353 -> return STEEL
                Items.MITHRIL_BAR_2359 -> return MITHRIL
                Items.ADAMANTITE_BAR_2361 -> return ADAMANT
                Items.RUNITE_BAR_2363 -> return RUNITE
                Items.BLURITE_BAR_9467 -> return BLURITE
            }
            return null
        }
    }
}

/**
 * Represents a smithing product that can be created from a specific bar type.
 * @author Emperor, Vexia
 */
internal enum class Bars(
    val barType: BarType,
    val smithingType: SmithingType,
    val product: Int,
    val level: Int,
) {
    BRONZE_DAGGER(BarType.BRONZE, SmithingType.TYPE_DAGGER, Items.BRONZE_DAGGER_1205, 1),
    BRONZE_AXE(BarType.BRONZE, SmithingType.TYPE_AXE, Items.BRONZE_HATCHET_1351, 1),
    BRONZE_MACE(BarType.BRONZE, SmithingType.TYPE_MACE, Items.BRONZE_MACE_1422, 2),
    BRONZE_MED_HELM(BarType.BRONZE, SmithingType.TYPE_MEDIUM_HELM, Items.BRONZE_MED_HELM_1139, 3),
    BRONZE_CROSSBOW_BOLT(BarType.BRONZE, SmithingType.TYPE_CROSSBOW_BOLT, Items.BRONZE_BOLTS_UNF_9375, 3),
    BRONZE_SWORD(BarType.BRONZE, SmithingType.TYPE_SWORD, Items.BRONZE_SWORD_1277, 4),
    BRONZE_DART_TIPS(BarType.BRONZE, SmithingType.TYPE_DART_TIP, Items.BRONZE_DART_TIP_819, 4),
    BRONZE_NAILS(BarType.BRONZE, SmithingType.TYPE_NAIL, Items.BRONZE_NAILS_4819, 4),
    BRONZE_WIRE(BarType.BRONZE, SmithingType.TYPE_WIRE, Items.BRONZE_WIRE_1794, 4),
    BRONZE_ARROW_TIPS(BarType.BRONZE, SmithingType.TYPE_ARROW_TIP, Items.BRONZE_ARROWTIPS_39, 5),
    BRONZE_SCIMITAR(BarType.BRONZE, SmithingType.TYPE_SCIMITAR, Items.BRONZE_SCIMITAR_1321, 5),
    BRONZE_CROSSBOW_LIMBS(BarType.BRONZE, SmithingType.TYPE_CROSSBOW_LIMB, Items.BRONZE_LIMBS_9420, 6),
    BRONZE_LONGSWORD(BarType.BRONZE, SmithingType.TYPE_LONGSWORD, Items.BRONZE_LONGSWORD_1291, 6),
    BRONZE_THROWING_KNIFE(BarType.BRONZE, SmithingType.TYPE_THROWING_KNIFE, Items.BRONZE_KNIFE_864, 7),
    BRONZE_FULL_HELM(BarType.BRONZE, SmithingType.TYPE_FULL_HELM, Items.BRONZE_FULL_HELM_1155, 7),
    BRONZE_SQUARE_SHIELD(BarType.BRONZE, SmithingType.TYPE_SQUARE_SHIELD, Items.BRONZE_SQ_SHIELD_1173, 8),
    BRONZE_WAR_HAMMER(BarType.BRONZE, SmithingType.TYPE_WARHAMMER, Items.BRONZE_WARHAMMER_1337, 9),
    BRONZE_BATTLEAXE(BarType.BRONZE, SmithingType.TYPE_BATTLE_AXE, Items.BRONZE_BATTLEAXE_1375, 10),
    BRONZE_CHAIN_BODY(BarType.BRONZE, SmithingType.TYPE_CHAINBODY, Items.BRONZE_CHAINBODY_1103, 11),
    BRONZE_KITE_SHIELD(BarType.BRONZE, SmithingType.TYPE_KITE_SHIELD, Items.BRONZE_KITESHIELD_1189, 12),
    BRONZE_CLAWS(BarType.BRONZE, SmithingType.TYPE_CLAWS, Items.BRONZE_CLAWS_3095, 13),
    BRONZE_TWO_HANDED(BarType.BRONZE, SmithingType.TYPE_TWO_HAND_SWORD, Items.BRONZE_2H_SWORD_1307, 14),
    BRONZE_PLATE_SKIRT(BarType.BRONZE, SmithingType.TYPE_PLATE_SKIRT, Items.BRONZE_PLATESKIRT_1087, 16),
    BRONZE_PLATE_LEGS(BarType.BRONZE, SmithingType.TYPE_PLATELEG, Items.BRONZE_PLATELEGS_1075, 16),
    BRONZE_PLATE_BODY(BarType.BRONZE, SmithingType.TYPE_PLATEBODY, Items.BRONZE_PLATEBODY_1117, 18),
    BRONZE_PICKAXE(BarType.BRONZE, SmithingType.TYPE_PICKAXE, Items.BRONZE_PICKAXE_1265, 5),
    IRON_DAGGER(BarType.IRON, SmithingType.TYPE_DAGGER, Items.IRON_DAGGER_1203, 15),
    IRON_AXE(BarType.IRON, SmithingType.TYPE_AXE, Items.IRON_HATCHET_1349, 16),
    IRON_MACE(BarType.IRON, SmithingType.TYPE_MACE, Items.IRON_MACE_1420, 17),
    IRON_MED_HELM(BarType.IRON, SmithingType.TYPE_MEDIUM_HELM, Items.IRON_MED_HELM_1137, 18),
    IRON_BOLT(BarType.IRON, SmithingType.TYPE_CROSSBOW_BOLT, Items.IRON_BOLTS_UNF_9377, 18),
    IRON_SWORD(BarType.IRON, SmithingType.TYPE_SWORD, Items.IRON_SWORD_1279, 19),
    IRON_DART_TIPS(BarType.IRON, SmithingType.TYPE_DART_TIP, Items.IRON_DART_TIP_820, 19),
    IRON_NAILS(BarType.IRON, SmithingType.TYPE_NAIL, Items.IRON_NAILS_4820, 19),
    IRON_SPIT(BarType.IRON, SmithingType.TYPE_SPIT_IRON, Items.IRON_SPIT_7225, 16),
    IRON_ARROW_TIPS(BarType.IRON, SmithingType.TYPE_ARROW_TIP, Items.IRON_ARROWTIPS_40, 20),
    IRON_SCIMITAR(BarType.IRON, SmithingType.TYPE_SCIMITAR, Items.IRON_SCIMITAR_1323, 20),
    IRON_CROSSBOW_LIMBS(BarType.IRON, SmithingType.TYPE_CROSSBOW_LIMB, Items.IRON_LIMBS_9423, 23),
    IRON_LONGSWORD(BarType.IRON, SmithingType.TYPE_LONGSWORD, Items.IRON_LONGSWORD_1293, 21),
    IRON_KNIFE(BarType.IRON, SmithingType.TYPE_THROWING_KNIFE, Items.IRON_KNIFE_863, 22),
    IRON_FULL_HELM(BarType.IRON, SmithingType.TYPE_FULL_HELM, Items.IRON_FULL_HELM_1153, 22),
    IRON_SQUARE_SHIELD(BarType.IRON, SmithingType.TYPE_SQUARE_SHIELD, Items.IRON_SQ_SHIELD_1175, 23),
    OIL_LANTERN_FRAME(BarType.IRON, SmithingType.TYPE_OIL_LANTERN, Items.OIL_LANTERN_FRAME_4540, 26),
    IRON_WAR_HAMMER(BarType.IRON, SmithingType.TYPE_WARHAMMER, Items.IRON_WARHAMMER_1335, 24),
    IRON_BATTLEAXE(BarType.IRON, SmithingType.TYPE_BATTLE_AXE, Items.IRON_BATTLEAXE_1363, 25),
    IRON_CHAIN_BODY(BarType.IRON, SmithingType.TYPE_CHAINBODY, Items.IRON_CHAINBODY_1101, 26),
    IRON_KITE_SHIELD(BarType.IRON, SmithingType.TYPE_KITE_SHIELD, Items.IRON_KITESHIELD_1191, 27),
    IRON_CLAWS(BarType.IRON, SmithingType.TYPE_CLAWS, Items.IRON_CLAWS_3096, 28),
    IRON_TWO_HANDED_SWORD(BarType.IRON, SmithingType.TYPE_TWO_HAND_SWORD, Items.IRON_2H_SWORD_1309, 29),
    IRON_PLATE_SKIRT(BarType.IRON, SmithingType.TYPE_PLATE_SKIRT, Items.IRON_PLATESKIRT_1081, 31),
    IRON_PLATE_LEGS(BarType.IRON, SmithingType.TYPE_PLATELEG, Items.IRON_PLATELEGS_1067, 31),
    IRON_PLATE_BODY(BarType.IRON, SmithingType.TYPE_PLATEBODY, Items.IRON_PLATEBODY_1115, 33),
    IRON_PICKAXE(BarType.IRON, SmithingType.TYPE_PICKAXE, Items.IRON_PICKAXE_1267, 20),
    STEEL_DAGGER(BarType.STEEL, SmithingType.TYPE_DAGGER, Items.STEEL_DAGGER_1207, 30),
    STEEL_AXE(BarType.STEEL, SmithingType.TYPE_AXE, Items.STEEL_HATCHET_1353, 31),
    STEEL_MACE(BarType.STEEL, SmithingType.TYPE_MACE, Items.STEEL_MACE_1424, 32),
    STEEL_MED_HELM(BarType.STEEL, SmithingType.TYPE_MEDIUM_HELM, Items.STEEL_MED_HELM_1141, 33),
    STEEL_CROSSBOW_BOLT(BarType.STEEL, SmithingType.TYPE_CROSSBOW_BOLT, Items.STEEL_BOLTS_UNF_9378, 33),
    STEEL_SWORD(BarType.STEEL, SmithingType.TYPE_SWORD, Items.STEEL_SWORD_1281, 34),
    STEEL_DART_TIPS(BarType.STEEL, SmithingType.TYPE_DART_TIP, Items.STEEL_DART_TIP_821, 34),
    STEEL_NAILS(BarType.STEEL, SmithingType.TYPE_NAIL, Items.STEEL_NAILS_1539, 34),
    STEEL_ARROW_TIPS(BarType.STEEL, SmithingType.TYPE_ARROW_TIP, Items.STEEL_ARROWTIPS_41, 35),
    STEEL_SCIMITAR(BarType.STEEL, SmithingType.TYPE_SCIMITAR, Items.STEEL_SCIMITAR_1325, 35),
    STEEL_CROSSBOW_LIMBS(BarType.STEEL, SmithingType.TYPE_CROSSBOW_LIMB, Items.STEEL_LIMBS_9425, 36),
    STEEL_LONGSWORD(BarType.STEEL, SmithingType.TYPE_LONGSWORD, Items.STEEL_LONGSWORD_1295, 36),
    STEEL_THROWING_KNIFE(BarType.STEEL, SmithingType.TYPE_THROWING_KNIFE, Items.STEEL_KNIFE_865, 37),
    STEEL_FULL_HELM(BarType.STEEL, SmithingType.TYPE_FULL_HELM, Items.STEEL_FULL_HELM_1157, 37),
    STEEL_STUDS(BarType.STEEL, SmithingType.TYPE_STUDS, Items.STEEL_STUDS_2370, 36),
    STEEL_SQUARE_SHIELD(BarType.STEEL, SmithingType.TYPE_SQUARE_SHIELD, Items.STEEL_SQ_SHIELD_1177, 38),
    STEEL_BULLSEYE(BarType.STEEL, SmithingType.TYPE_BULLSEYE, Items.BULLSEYE_LANTERN_4544, 49),
    STEEL_WAR_HAMMER(BarType.STEEL, SmithingType.TYPE_WARHAMMER, Items.STEEL_WARHAMMER_1339, 39),
    STEEL_BATTLE_AXE(BarType.STEEL, SmithingType.TYPE_BATTLE_AXE, Items.STEEL_BATTLEAXE_1365, 40),
    STEEL_CHAIN_BODY(BarType.STEEL, SmithingType.TYPE_CHAINBODY, Items.STEEL_CHAINBODY_1105, 41),
    STEEL_KITE_SHIELD(BarType.STEEL, SmithingType.TYPE_KITE_SHIELD, Items.STEEL_KITESHIELD_1193, 42),
    STEEL_CLAWS(BarType.STEEL, SmithingType.TYPE_CLAWS, Items.STEEL_CLAWS_3097, 43),
    STEEL_TWO_HANDED_SWORD(BarType.STEEL, SmithingType.TYPE_TWO_HAND_SWORD, Items.STEEL_2H_SWORD_1311, 44),
    STEEL_PLATE_SKIRT(BarType.STEEL, SmithingType.TYPE_PLATE_SKIRT, Items.STEEL_PLATESKIRT_1083, 46),
    STEEL_PLATE_LEGS(BarType.STEEL, SmithingType.TYPE_PLATELEG, Items.STEEL_PLATELEGS_1069, 46),
    STEEL_PLATE_BODY(BarType.STEEL, SmithingType.TYPE_PLATEBODY, Items.STEEL_PLATEBODY_1119, 48),
    STEEL_PICKAXE(BarType.STEEL, SmithingType.TYPE_PICKAXE, Items.STEEL_PICKAXE_1269, 35),
    BLURITE_CROSSBOW_BOLT(BarType.BLURITE, SmithingType.TYPE_Crossbow_Bolt, Items.BLURITE_BOLTS_UNF_9376, 8),
    BLURITE_CROSSBOW_LIMBS(BarType.BLURITE, SmithingType.TYPE_Crossbow_Limb, Items.BLURITE_LIMBS_9422, 13),
    MITHRIL_DAGGER(BarType.MITHRIL, SmithingType.TYPE_DAGGER, Items.MITHRIL_DAGGER_1209, 50),
    MITHRIL_HATCHET(BarType.MITHRIL, SmithingType.TYPE_AXE, Items.MITHRIL_HATCHET_1355, 51),
    MITHRIL_MACE(BarType.MITHRIL, SmithingType.TYPE_MACE, Items.MITHRIL_MACE_1428, 52),
    MITHRIL_MED_HELM(BarType.MITHRIL, SmithingType.TYPE_MEDIUM_HELM, Items.MITHRIL_MED_HELM_1143, 53),
    MITHRIL_CROSSBOW_BOLT(BarType.MITHRIL, SmithingType.TYPE_CROSSBOW_BOLT, Items.MITHRIL_BOLTS_UNF_9379, 53),
    MITHRIL_SWORD(BarType.MITHRIL, SmithingType.TYPE_SWORD, Items.MITHRIL_SWORD_1285, 54),
    MITHRIL_DART_TIPS(BarType.MITHRIL, SmithingType.TYPE_DART_TIP, Items.MITHRIL_DART_TIP_822, 54),
    MITHRIL_NAILS(BarType.MITHRIL, SmithingType.TYPE_NAIL, Items.MITHRIL_NAILS_4822, 54),
    MITHRIL_ARROW_TIPS(BarType.MITHRIL, SmithingType.TYPE_ARROW_TIP, Items.MITHRIL_ARROWTIPS_42, 55),
    MITHRIL_SCIMITAR(BarType.MITHRIL, SmithingType.TYPE_SCIMITAR, Items.MITHRIL_SCIMITAR_1329, 55),
    MITHRIL_CROSSBOW_LIMBS(BarType.MITHRIL, SmithingType.TYPE_CROSSBOW_LIMB, Items.MITHRIL_LIMBS_9427, 56),
    MITHRIL_LONGSWORD(BarType.MITHRIL, SmithingType.TYPE_LONGSWORD, Items.MITHRIL_LONGSWORD_1299, 56),
    MITHRIL_KNIFE(BarType.MITHRIL, SmithingType.TYPE_THROWING_KNIFE, Items.MITHRIL_KNIFE_866, 57),
    MITHRIL_FULL_HELM(BarType.MITHRIL, SmithingType.TYPE_FULL_HELM, Items.MITHRIL_FULL_HELM_1159, 57),
    MITHRIL_SQUARE_SHIELD(BarType.MITHRIL, SmithingType.TYPE_SQUARE_SHIELD, Items.MITHRIL_SQ_SHIELD_1181, 58),
    MITHRIL_GRAPPLE_TIPS(BarType.MITHRIL, SmithingType.TYPE_GRAPPLE_TIP, Items.MITH_GRAPPLE_TIP_9416, 59),
    MITHRIL_WAR_HAMMER(BarType.MITHRIL, SmithingType.TYPE_WARHAMMER, Items.MITHRIL_WARHAMMER_1343, 59),
    MITHRIL_BATTLEAXE(BarType.MITHRIL, SmithingType.TYPE_BATTLE_AXE, Items.MITHRIL_BATTLEAXE_1369, 60),
    MITHRIL_CHAIN_BODY(BarType.MITHRIL, SmithingType.TYPE_CHAINBODY, Items.MITHRIL_CHAINBODY_1109, 61),
    MITHRIL_KITE_SHIELD(BarType.MITHRIL, SmithingType.TYPE_KITE_SHIELD, Items.MITHRIL_KITESHIELD_1197, 62),
    MITHRIL_CLAWS(BarType.MITHRIL, SmithingType.TYPE_CLAWS, Items.MITHRIL_CLAWS_3099, 63),
    MITHRIL_TWO_HANDED_SWORD(BarType.MITHRIL, SmithingType.TYPE_TWO_HAND_SWORD, Items.MITHRIL_2H_SWORD_1315, 64),
    MITHRIL_PLATE_SKIRT(BarType.MITHRIL, SmithingType.TYPE_PLATE_SKIRT, Items.MITHRIL_PLATESKIRT_1085, 66),
    MITHRIL_PLATE_LEGS(BarType.MITHRIL, SmithingType.TYPE_PLATELEG, Items.MITHRIL_PLATELEGS_1071, 66),
    MITHRIL_PLATE_BODY(BarType.MITHRIL, SmithingType.TYPE_PLATEBODY, Items.MITHRIL_PLATEBODY_1121, 68),
    MITHRIL_PICKAXE(BarType.MITHRIL, SmithingType.TYPE_PICKAXE, Items.MITHRIL_PICKAXE_1273, 55),
    ADAMANT_DAGGER(BarType.ADAMANT, SmithingType.TYPE_DAGGER, Items.ADAMANT_DAGGER_1211, 70),
    ADAMANT_AXE(BarType.ADAMANT, SmithingType.TYPE_AXE, Items.ADAMANT_HATCHET_1357, 71),
    ADAMANT_MACE(BarType.ADAMANT, SmithingType.TYPE_MACE, Items.ADAMANT_MACE_1430, 72),
    ADAMANT_MEDIUM_HELM(BarType.ADAMANT, SmithingType.TYPE_MEDIUM_HELM, Items.ADAMANT_MED_HELM_1145, 73),
    ADAMANT_BOLT(BarType.ADAMANT, SmithingType.TYPE_CROSSBOW_BOLT, Items.ADAMANT_BOLTS_UNF_9380, 73),
    ADAMANT_SWORD(BarType.ADAMANT, SmithingType.TYPE_SWORD, Items.ADAMANT_SWORD_1287, 74),
    ADAMANT_DART_TIPS(BarType.ADAMANT, SmithingType.TYPE_DART_TIP, Items.ADAMANT_DART_TIP_823, 74),
    ADAMANT_NAILS(BarType.ADAMANT, SmithingType.TYPE_NAIL, Items.ADAMANTITE_NAILS_4823, 74),
    ADAMANT_ARROW_TIPS(BarType.ADAMANT, SmithingType.TYPE_ARROW_TIP, Items.ADAMANT_ARROWTIPS_43, 75),
    ADAMANT_SCIMITAR(BarType.ADAMANT, SmithingType.TYPE_SCIMITAR, Items.ADAMANT_SCIMITAR_1331, 75),
    ADAMANT_LIMBS(BarType.ADAMANT, SmithingType.TYPE_CROSSBOW_LIMB, Items.ADAMANTITE_LIMBS_9429, 76),
    ADAMANT_LONGSWORD(BarType.ADAMANT, SmithingType.TYPE_LONGSWORD, Items.ADAMANT_LONGSWORD_1301, 76),
    ADAMANT_KNIFE(BarType.ADAMANT, SmithingType.TYPE_THROWING_KNIFE, Items.ADAMANT_KNIFE_867, 77),
    ADAMANT_FULL_HELM(BarType.ADAMANT, SmithingType.TYPE_FULL_HELM, Items.ADAMANT_FULL_HELM_1161, 77),
    ADAMANT_SQUARE_SHIELD(BarType.ADAMANT, SmithingType.TYPE_SQUARE_SHIELD, Items.ADAMANT_SQ_SHIELD_1183, 78),
    ADAMANT_WAR_HAMMER(BarType.ADAMANT, SmithingType.TYPE_WARHAMMER, Items.ADAMANT_WARHAMMER_1345, 79),
    ADAMANT_BATTLEAXE(BarType.ADAMANT, SmithingType.TYPE_BATTLE_AXE, Items.ADAMANT_BATTLEAXE_1371, 80),
    ADAMANT_CHAIN_BODY(BarType.ADAMANT, SmithingType.TYPE_CHAINBODY, Items.ADAMANT_CHAINBODY_1111, 81),
    ADAMANT_KITE_SHIELD(BarType.ADAMANT, SmithingType.TYPE_KITE_SHIELD, Items.ADAMANT_KITESHIELD_1199, 82),
    ADAMANT_CLAWS(BarType.ADAMANT, SmithingType.TYPE_CLAWS, Items.ADAMANT_CLAWS_3100, 83),
    ADAMANT_TWO_HANDED_SWORD(BarType.ADAMANT, SmithingType.TYPE_TWO_HAND_SWORD, Items.ADAMANT_2H_SWORD_1317, 84),
    ADAMANT_PLATE_SKIRT(BarType.ADAMANT, SmithingType.TYPE_PLATE_SKIRT, Items.ADAMANT_PLATESKIRT_1091, 86),
    ADAMANT_PLATE_LEGS(BarType.ADAMANT, SmithingType.TYPE_PLATELEG, Items.ADAMANT_PLATELEGS_1073, 86),
    ADAMANT_PLATE_BODY(BarType.ADAMANT, SmithingType.TYPE_PLATEBODY, Items.ADAMANT_PLATEBODY_1123, 88),
    ADAMANT_PICKAXE(BarType.ADAMANT, SmithingType.TYPE_PICKAXE, Items.ADAMANT_PICKAXE_1271, 75),
    RUNE_DAGGER(BarType.RUNITE, SmithingType.TYPE_DAGGER, Items.RUNE_DAGGER_1213, 85),
    RUNITE_AXE(BarType.RUNITE, SmithingType.TYPE_AXE, Items.RUNE_HATCHET_1359, 86),
    RUNITE_MACE(BarType.RUNITE, SmithingType.TYPE_MACE, Items.RUNE_MACE_1432, 87),
    RUNITE_MEDIUM_HELM(BarType.RUNITE, SmithingType.TYPE_MEDIUM_HELM, Items.RUNE_MED_HELM_1147, 88),
    RUNITE_BOLT(BarType.RUNITE, SmithingType.TYPE_CROSSBOW_BOLT, Items.RUNITE_BOLTS_UNF_9381, 88),
    RUNITE_SWORD(BarType.RUNITE, SmithingType.TYPE_SWORD, Items.RUNE_SWORD_1289, 89),
    RUNITE_DART_TIPS(BarType.RUNITE, SmithingType.TYPE_DART_TIP, Items.RUNE_DART_TIP_824, 89),
    RUNITE_NAILS(BarType.RUNITE, SmithingType.TYPE_NAIL, Items.RUNE_NAILS_4824, 89),
    RUNITE_ARROW_TIPS(BarType.RUNITE, SmithingType.TYPE_ARROW_TIP, Items.RUNE_ARROWTIPS_44, 90),
    RUNITE_SCIMITAR(BarType.RUNITE, SmithingType.TYPE_SCIMITAR, Items.RUNE_SCIMITAR_1333, 90),
    RUNITE_LIMBS(BarType.RUNITE, SmithingType.TYPE_CROSSBOW_LIMB, Items.RUNITE_LIMBS_9431, 91),
    RUNITE_LONGSWORD(BarType.RUNITE, SmithingType.TYPE_LONGSWORD, Items.RUNE_LONGSWORD_1303, 91),
    RUNITE_KNIFE(BarType.RUNITE, SmithingType.TYPE_THROWING_KNIFE, Items.RUNE_KNIFE_868, 92),
    RUNITE_FULL_HELM(BarType.RUNITE, SmithingType.TYPE_FULL_HELM, Items.RUNE_FULL_HELM_1163, 92),
    RUNITE_SQUARE_SHIELD(BarType.RUNITE, SmithingType.TYPE_SQUARE_SHIELD, Items.RUNE_SQ_SHIELD_1185, 93),
    RUNITE_WAR_HAMMER(BarType.RUNITE, SmithingType.TYPE_WARHAMMER, Items.RUNE_WARHAMMER_1347, 94),
    RUNITE_BATTLEAXE(BarType.RUNITE, SmithingType.TYPE_BATTLE_AXE, Items.RUNE_BATTLEAXE_1373, 95),
    RUNITE_CHAIN_BODY(BarType.RUNITE, SmithingType.TYPE_CHAINBODY, Items.RUNE_CHAINBODY_1113, 96),
    RUNITE_KITE_SHIELD(BarType.RUNITE, SmithingType.TYPE_KITE_SHIELD, Items.RUNE_KITESHIELD_1201, 97),
    RUNITE_CLAWS(BarType.RUNITE, SmithingType.TYPE_CLAWS, Items.RUNE_CLAWS_3101, 98),
    RUNITE_TWO_HANDED_SWORD(BarType.RUNITE, SmithingType.TYPE_TWO_HAND_SWORD, Items.RUNE_2H_SWORD_1319, 99),
    RUNITE_PLATE_SKIRT(BarType.RUNITE, SmithingType.TYPE_PLATE_SKIRT, Items.RUNE_PLATESKIRT_1093, 99),
    RUNITE_PLATE_LEGS(BarType.RUNITE, SmithingType.TYPE_PLATELEG, Items.RUNE_PLATELEGS_1079, 99),
    RUNITE_PLATE_BODY(BarType.RUNITE, SmithingType.TYPE_PLATEBODY, Items.RUNE_PLATEBODY_1127, 99),
    RUNITE_PICKAXE(BarType.RUNITE, SmithingType.TYPE_PICKAXE, Items.RUNE_PICKAXE_1275, 90),
    ;

    companion object {
        /**
         * Maps product item ids to their [Bars].
         */
        private val definitions = values()
        private val barItemProduct = definitions.reversed().associateBy { it.product }
        private val barsByType = definitions.groupBy { it.barType }
        private val itemsByButton by lazy {
            barsByType.mapValues { (_, bars) ->
                buildMap<Int, Int> {
                    for (bar in bars) {
                        for (button in bar.smithingType.button) {
                            if (button !in this) put(button, bar.product)
                        }
                    }
                }
            }
        }

        /**
         * @return the [Bars] for the given product item id, or `null` if not found.
         */
        fun forId(item: Int): Bars? = barItemProduct[item]

        /**
         * @return all [Bars] of the specified [BarType].
         */
        fun getBars(type: BarType): List<Bars> = barsByType[type].orEmpty()

        /**
         * @return the product item ID for a button and bar type, or -1 if none.
         */
        fun getItemId(buttonId: Int, type: BarType): Int = itemsByButton[type]?.get(buttonId) ?: -1
    }
}

/**
 * @author 'Vexia (original SmithingPulse)
 */
internal class SmithingTask(
    player: Player,
    private val item: Item?,
    private val bar: Bars,
    private var amount: Int,
) : SkillingTask<Item>(player, item, cycleTicks = 4, strength = QueueStrength.WEAK) {

    override fun nextCycleTicks(): Int {
        return if (player.achievementDiaryManager.armour >= 1 && RandomFunction.random(10) == 0) 3 else 4
    }

    override fun canStart(): Boolean {
        amount = amount.coerceAtMost(amountInInventory(player, bar.barType.barType) / bar.smithingType.required)

        if (!inInventory(player, Items.HAMMER_2347, 1)) {
            sendDialogue(player, "You need a hammer to work the metal with.")
            return false
        }

        if (item?.id != Items.BRONZE_DAGGER_1205 &&
            !getAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false)
        ) {
            sendChatboxMessage(player, "You cannot make this on Tutorial Island.")
            return false
        }

        if (!isQuestComplete(player, Quests.THE_TOURIST_TRAP.questName) && bar.smithingType == SmithingType.TYPE_DART_TIP) {
            sendDialogue(player, "You need to complete Tourist Trap to smith dart tips.")
            return false
        }

        if (!isQuestComplete(player, Quests.DEATH_PLATEAU.questName) && bar.smithingType == SmithingType.TYPE_CLAWS) {
            sendDialogue(player, "You need to complete Death Plateau to smith claws.")
            return false
        }

        if (!isQuestComplete(player, Quests.THE_KNIGHTS_SWORD.questName) && bar.smithingType == SmithingType.TYPE_Crossbow_Bolt) {
            sendDialogue(player, "You need to complete Knights' Sword to smith bolts.")
            return false
        }

        if (!isQuestComplete(player, Quests.THE_KNIGHTS_SWORD.questName) && bar.smithingType == SmithingType.TYPE_Crossbow_Limb) {
            sendDialogue(player, "You need to complete Knights' Sword to smith limb.")
            return false
        }

        if (getDynLevel(player, Skills.SMITHING) < bar.level) {
            sendMessage(
                player,
                "You need a Smithing level of ${bar.level} to make a ${getItemName(bar.product)}."
            )
            return false
        }

        if (!inInventory(player, bar.barType.barType, bar.smithingType.required)) {
            sendMessage(
                player,
                "You don't have enough ${
                    getItemName(bar.barType.barType).lowercase()
                }s to make a ${
                    bar.smithingType.name
                        .replace("TYPE_", "")
                        .replace("_", " ")
                        .lowercase()
                }."
            )
            return false
        }

        return amount > 0
    }

    override fun playAnimation() {
        animate(player, Animations.HUMAN_SMITHING_898)
    }

    override fun canContinue(): Boolean {
        return amount > 0 &&
                inInventory(player, Items.HAMMER_2347, 1) &&
                getDynLevel(player, Skills.SMITHING) >= bar.level &&
                inInventory(player, bar.barType.barType, bar.smithingType.required)
    }

    override fun process(): Boolean {
        val product = Item(bar.product, bar.smithingType.productAmount)
        val produced = inventoryTransaction(player) {
            removeItem(bar.barType.barType, bar.smithingType.required) && addItem(product)
        }
        if (!produced) return true
        if (bar == Bars.RUNITE_LIMBS && product.id == Items.RUNITE_LIMBS_9431) {
            ArdougneAchievementDiary.makeRuneCrossbowFromScratch(player, product.id)
        }

        player.dispatch(ResourceProducedEvent(product.id, bar.smithingType.productAmount, player, bar.barType.barType))
        rewardXP(player, Skills.SMITHING, bar.barType.experience * bar.smithingType.required)

        val message = if (
            StringUtils.isPlusN(getItemName(bar.product).lowercase())
        ) "an" else "a"

        sendMessage(
            player,
            "You hammer the ${
                bar.barType.barName.lowercase().replace("smithing", "")
            }and make $message ${getItemName(bar.product).lowercase()}."
        )

        if (bar == Bars.BLURITE_CROSSBOW_LIMBS &&
            withinDistance(player, Location(3000, 3145, 0), 10)
        ) {
            finishDiaryTask(player, DiaryType.FALADOR, 1, 9)
        }

        amount--
        return amount < 1
    }
}
