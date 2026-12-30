package content.global.plugin.iface

import content.region.islands.tutorial_island.plugin.CharacterDesign
import core.api.*
import core.cache.def.impl.DataMap
import core.cache.def.impl.Struct
import core.game.component.Component
import core.game.dialogue.DialogueFile
import core.game.dialogue.Chathead
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.appearance.Gender
import core.game.node.item.Item
import core.tools.Log
import shared.consts.Components
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Vars

/**
 * Handles the player kit interfaces
 * @author Emperor, Vexia, Ceikry
 */
class AppearanceInterface : InterfaceListener {
    override fun defineInterfaceListeners() {

        /*
         * Start appearance changer.
         */

        onOpen(APPEARANCE_INTERFACE_ID) { player, _ ->
            if (player.interfaceManager.isResizable) openOverlay(player, Components.TOTAL_BLACKNESS_333)
            return@onOpen true
        }

        /*
         * Hairdresser.
         */

        onOpen(HAIRDRESSER_INTERFACE_ID) { player, component ->
            openHairdresserShop(player, component)
            true
        }
        onNative(HAIRDRESSER_INTERFACE_ID) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1) return@onNative false
            if (slot == -1) {
                val tab = HAIR_TABS.firstOrNull { it.button == button }
                if (tab != null && (tab != HairTab.BEARD || player.isMale)) {
                    setAttribute(player, HAIRDRESSER_TAB, tab)
                    showHairSelection(player, tab)
                    return@onNative true
                }
                if (button != 8) return@onNative false
                pay(player, HAIRDRESSER_INTERFACE_ID)
                return@onNative true
            }
            if (button == HAIRDRESSER_PALETTE) return@onNative selectHairColour(player, slot)
            val tab = getAttribute(player, HAIRDRESSER_TAB, HairTab.HAIR)
            val styles = tab.styles(player)
            // script2358 creates one set of icons followed by their labels.
            if (button != tab.list || slot !in 0 until styles.size * 2) return@onNative false
            val value = styles[slot % styles.size] as? Int ?: return@onNative false
            val look = tab.look(value) ?: return@onNative false
            when (tab) {
                HairTab.HAIR -> updateHairLook(player, look)
                HairTab.BEARD -> updateBeardLook(player, look)
            }
            refreshAppearance(player)
            showHairSelection(player, tab)
            true
        }
        onClose(HAIRDRESSER_INTERFACE_ID) { player, _ ->
            closeHairdresserShop(player)
            true
        }

        /*
         * Makeover (gender + skin).
         */

        onOpen(MAKEOVER_MAGE_INTERFACE_ID) { player, component ->
            openMakeoverShop(player, component)
            return@onOpen true
        }

        onNative(MAKEOVER_MAGE_INTERFACE_ID) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            // interface_205 passes these gender and colour values to the makeover CS2 hooks.
            when (button) {
                14, 16 -> updateGender(player, Gender.MALE)
                15, 17 -> updateGender(player, Gender.FEMALE)
                20 -> updateSkin(player, 7)
                in 21..27 -> updateSkin(player, button - 21)
                MAKEOVER_CONFIRM_COMPONENT_ID -> makeoverPay(player)
                else -> return@onNative false
            }
            true
        }

        /*
         * Clothes.
         */

        onOpen(THESSALIA_INTERFACE_ID) { player, component ->
            openClothesShop(player, component)
            true
        }
        onNative(THESSALIA_INTERFACE_ID) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1) return@onNative false
            if (slot == -1) {
                val tab = BODY_PARTS.firstOrNull { it.tab == button }
                if (tab != null) {
                    setAttribute(player, PLAYER_KIT_TYPE_ATTRIBUTE, tab)
                    showClothesColour(player, tab)
                    return@onNative true
                }
                if (button != 87) return@onNative false
                pay(player, THESSALIA_INTERFACE_ID)
                return@onNative true
            }
            val part = getAttribute(player, PLAYER_KIT_TYPE_ATTRIBUTE, BodyPart.TORSO)
            when (button) {
                part.styleComponent -> selectClothesStyle(player, part, slot)
                TAILOR_PALETTE -> selectClothesColour(player, part, slot)
                else -> false
            }
        }
        onClose(THESSALIA_INTERFACE_ID) { player, _ -> closeClothesShop(player) }

        /*
         * Shoe store.
         */

        onOpen(YRSA_SHOE_STORE_INTERFACE_ID) { player, c ->
            c.setUncloseEvent { p, _ ->
                closeShoeShop(p)
                true
            }
            openShoeShop(player, c)
            return@onOpen true
        }
        onNative(YRSA_SHOE_STORE_INTERFACE_ID, YRSA_PALETTE) { player, _, operation, _, slot, _ ->
            val colours = YRSA_COLOR_BUTTONS_COMPONENT_IDS
            // script345 creates the swatches first and their text labels immediately after them.
            if (operation != InterfaceOperation.OP1 || slot !in 0 until colours.size * 2) return@onNative false
            val selection = slot % colours.size
            setVarc(player, YRSA_COLOUR_VARC, selection)
            updateFeetColor(player, colours[selection])
            refreshAppearance(player)
            true
        }
        onNative(YRSA_SHOE_STORE_INTERFACE_ID, 86) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            shoePay(player)
            true
        }

        onOpen(REINALD_BRACELETS_INTERFACE_ID) { player, component ->
            setAttribute(player, PLAYER_KIT_WRIST_SAVE_ATTRIBUTE, player.appearance.wrists.look)
            setAttribute(player, REINALD_TAB, WristTab.SILVER)
            player.toggleWardrobe(true)
            component.setUncloseEvent { p, _ ->
                closeBraceShop(p)
                true
            }
            runTask(player, 1) {
                if (player.interfaceManager.opened !== component) return@runTask
                val options = IfaceSettingsBuilder().enableOption(0).build()
                for (tab in WRIST_TABS) {
                    val count = tab.styles(player).size
                    if (count > 0) sendIfaceSettings(player, options, tab.list, component.id, 0, count * 2 - 1)
                }
                showWristSelection(player, getAttribute(player, REINALD_TAB, WristTab.SILVER))
                if (player.houseManager.isInHouse(player)) sendString(player, "Free", component.id, 91)
            }
            true
        }
        onNative(REINALD_BRACELETS_INTERFACE_ID) { player, _, operation, button, slot, _ ->
            if (operation != InterfaceOperation.OP1) return@onNative false
            if (slot == -1) {
                val tab = WRIST_TABS.firstOrNull { it.button == button }
                if (tab != null) {
                    setAttribute(player, REINALD_TAB, tab)
                    showWristSelection(player, tab)
                    return@onNative true
                }
                if (button != 90) return@onNative false
                pay(player, REINALD_BRACELETS_INTERFACE_ID)
                return@onNative true
            }
            val tab = getAttribute(player, REINALD_TAB, WristTab.SILVER)
            val styles = tab.styles(player)
            // Scripts 327 and 328 place the labels after the model children.
            if (button != tab.list || slot !in 0 until styles.size * 2) return@onNative false
            val look = styles[slot % styles.size] as? Int ?: return@onNative false
            updateWristsLook(player, look)
            refreshAppearance(player)
            showWristSelection(player, tab)
            true
        }
    }

    companion object {
        private val HAIR_TABS = HairTab.values()
        private val BODY_PARTS = BodyPart.values()
        private val WRIST_TABS = WristTab.values()
        /* ╔════════════════════════════════════════════╗
         * ║ GLOBAL ATTRIBUTES                          ║
         * ╚════════════════════════════════════════════╝ */
        val PLAYER_KIT_PAID_ATTRIBUTE = "player_kit:paid"
        val PLAYER_KIT_TYPE_ATTRIBUTE = "player_kit:type"
        val PLAYER_KIT_GENDER_SAVE_ATTRIBUTE = "player_kit:gender"
        @Deprecated("Use PLAYER_KIT_GENDER_SAVE_ATTRIBUTE instead.")
        val PLAYER_KIT_GENDER_SAVE_ATTIBUTE = PLAYER_KIT_GENDER_SAVE_ATTRIBUTE
        val PLAYER_KIT_SKIN_COLOR_SAVE_ATTRIBUTE = "player_kit:skin-color"
        val PLAYER_KIT_WRIST_SAVE_ATTRIBUTE = "player_kit:wrists"
        val PLAYER_KIT_HAIR_SAVE_ATTRIBUTE = "player_kit:hair"
        val PLAYER_KIT_HAIR_COLOR_SAVE_ATTRIBUTE = "player_kit:hair-color"
        val PLAYER_KIT_BEARD_SAVE_ATTRIBUTE = "player_kit:beard"
        private const val HAIRDRESSER_TAB = "player_kit:hair-tab"
        val PLAYER_KIT_TORSO_SAVE_ATTRIBUTE = "player_kit:torso"
        val PLAYER_KIT_TORSO_COLOR_SAVE_ATTRIBUTE = "player_kit:torso-color"
        val PLAYER_KIT_ARMS_SAVE_ATTRIBUTE = "player_kit:arms"
        val PLAYER_KIT_ARMS_COLOR_SAVE_ATTRIBUTE = "player_kit:arms-color"
        val PLAYER_KIT_LEGS_SAVE_ATTRIBUTE = "player_kit:legs"
        val PLAYER_KIT_LEGS_COLOR_SAVE_ATTRIBUTE = "player_kit:legs-color"
        val PLAYER_KIT_FEET_SAVE_ATTRIBUTE = "player_kit:feet"

        /* ╔════════════════════════════════════════════╗
         * ║ INTERFACE IDS                              ║
         * ╚════════════════════════════════════════════╝ */
        const val APPEARANCE_INTERFACE_ID           = CharacterDesign.INTERFACE_ID // All.
        const val YRSA_SHOE_STORE_INTERFACE_ID      = 728 // player_kit_feet
        const val MAKEOVER_MAGE_INTERFACE_ID        = Components.MAKEOVER_MAGE_205 // Skin & gender appearance.
        const val REINALD_BRACELETS_INTERFACE_ID = 725
        private const val REINALD_TAB = "player_kit:wrist-tab"
        const val THESSALIA_INTERFACE_ID = 729 // player_kit_tailor
        private const val TAILOR_PALETTE = 79
        private const val TAILOR_PALETTE_ENUM = 2347
        private const val TAILOR_COLOUR_VARC = 777
        const val HAIRDRESSER_INTERFACE_ID = 309
        private const val HAIRDRESSER_PALETTE = 4

        /* ╔════════════════════════════════════════════╗
         * ║ PRICES                                     ║
         * ╚════════════════════════════════════════════╝ */
        val WRISTS_CHANGE_PRICE = Item(Items.COINS_995, 500)
        val FEET_CHANGE_PRICE   = Item(Items.COINS_995, 500)
        val CLOTHES_PRICE       = Item(Items.COINS_995, 2000)
        val HAIR_CHANGE_PRICE   = Item(Items.COINS_995, 2000)
        val MAKEOVER_PRICE      = Item(Items.COINS_995, 3000)
        val MAKEOVER_VOUCHER    = Item(Items.MAKEOVER_VOUCHER_5606, 1)

        /* ╔════════════════════════════════════════════╗
         * ║ YRSA SHOE STORE INTERFACE COMPONENT IDS    ║
         * ╚════════════════════════════════════════════╝ */
        private const val YRSA_PALETTE = 84
        private const val YRSA_COLOUR_VARC = 782
        val YRSA_COLOR_BUTTONS_COMPONENT_IDS    = intArrayOf(0, 1, 2, 3, 4, 5)

        /* ╔════════════════════════════════════════════╗
         * ║ MAKEOVER MAGE INTERFACE COMPONENT IDS      ║
         * ╚════════════════════════════════════════════╝ */
        const val MAKEOVER_CONFIRM_COMPONENT_ID = 36
        private const val MAKEOVER_GENDER_VARBIT = 6098
        private const val MAKEOVER_COLOUR_VARBIT = 6099

        /* ╔════════════════════════════════════════════╗
         * ║ THESSALIA CLOTHES INTERFACE COMPONENT IDS  ║
         * ╚════════════════════════════════════════════╝ */
        val legColors by lazy { DataMap.get(CharacterDesign.LEG_PALETTE_ENUM).indexedIntValues() }
        val torsoColors by lazy { DataMap.get(CharacterDesign.TORSO_PALETTE_ENUM).indexedIntValues() }

        /* ╔════════════════════════════════════════════╗
         * ║ HAIRDRESSER INTERFACE COMPONENT IDS        ║
         * ╚════════════════════════════════════════════╝ */
        val HAIR_COLORS                 = intArrayOf(20, 19, 10, 18, 4, 5, 15, 7, 0, 6, 21, 9, 22, 17, 8, 16, 11, 24, 23, 3, 2, 1, 14, 13, 12)

        /* ╔════════════════════════════════════════════╗
         * ║ APPEARANCE INTERFACE COMPONENT IDS         ║
         * ╚════════════════════════════════════════════╝ */
        val SKIN_COLORS = intArrayOf(7, 6, 5, 4, 3, 2, 1, 0)
        val COLOR_MAPPINGS = listOf(
            Triple(0, HAIR_COLORS, 100..124),
            Triple(2, torsoColors, 189..217),
            Triple(5, legColors, 248..276),
            Triple(6, YRSA_COLOR_BUTTONS_COMPONENT_IDS, 307..312),
            Triple(4, SKIN_COLORS, 151..158)
        )

        val MALE_LOOK_IDS = arrayOf(
            // head component ids.
            intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 91, 92, 93, 94, 95, 96, 97, 261, 262, 263, 264, 265, 266, 267, 268),
            // jaw component ids.
            intArrayOf(10, 11, 12, 13, 14, 15, 16, 17, 98, 99, 100, 101, 102, 103, 104, 305, 306, 307, 308),
            // torso component ids.
            intArrayOf(18, 19, 20, 21, 22, 23, 24, 25, 111, 112, 113, 114, 115, 116),
            // arms component ids.
            intArrayOf(26, 27, 28, 29, 30, 31, 105, 106, 107, 108, 109, 110),
            // hand component ids.
            intArrayOf(33, 34, 84, 117, 118, 119, 120, 121, 122, 123, 124, 125, 126),
            // legs component ids.
            intArrayOf(36, 37, 38, 39, 40, 85, 86, 87, 88, 89, 90),
            // feet component ids.
            intArrayOf(42, 43)
        )

        val FEMALE_LOOK_IDS = arrayOf(
            // head component ids.
            intArrayOf(45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 135, 136, 137, 138, 139, 140, 141, 142, 143, 144, 145, 146, 269, 270, 271, 272, 273, 274, 275, 276, 277, 278, 279, 280),
            // jaw component ids.
            intArrayOf(1000),
            // torso component ids.
            intArrayOf(56, 57, 58, 59, 60, 153, 154, 155, 156, 157, 158),
            // arms component ids.
            intArrayOf(61, 62, 63, 64, 65, 147, 148, 149, 150, 151, 152),
            // hand component ids.
            intArrayOf(67, 68, 127, 159, 160, 161, 162, 163, 164, 165, 166, 167, 168),
            // legs component ids.
            intArrayOf(70, 71, 72, 73, 74, 75, 76, 77, 128, 129, 130, 131, 132, 133, 134),
            // feet component ids.
            intArrayOf(79, 80)
        )


        private fun openHairdresserShop(player: Player, component: Component) {
            player.toggleWardrobe(true)
            setAttribute(player, PLAYER_KIT_HAIR_SAVE_ATTRIBUTE, player.appearance.hair.look)
            setAttribute(player, PLAYER_KIT_BEARD_SAVE_ATTRIBUTE, player.appearance.beard.look)
            setAttribute(player, PLAYER_KIT_HAIR_COLOR_SAVE_ATTRIBUTE, player.appearance.hair.color)
            setAttribute(player, HAIRDRESSER_TAB, HairTab.HAIR)
            component.afterOpen = {
                sendPlayerOnInterface(player, component.id, 18)
                val options = IfaceSettingsBuilder().enableOption(0).build()
                for (tab in HAIR_TABS) {
                    if (tab == HairTab.BEARD && !player.isMale) continue
                    val count = tab.styles(player).size
                    if (count > 0) sendIfaceSettings(player, options, tab.list, component.id, 0, count * 2 - 1)
                }
                // script2367 adds the selectable graphics after the colour rectangles.
                val count = DataMap.get(2343).dataStore.size
                if (count > 0) sendIfaceSettings(player, options, HAIRDRESSER_PALETTE, component.id, count, count * 2 - 1)
                showHairSelection(player, getAttribute(player, HAIRDRESSER_TAB, HairTab.HAIR))
                showHairColour(player)
                if (player.houseManager.isInHouse(player)) sendString(player, "Free", component.id, 9)
            }
            refreshAppearance(player)
        }

        private fun selectHairColour(player: Player, slot: Int): Boolean {
            val count = DataMap.get(2343).dataStore.size
            if (slot !in count until count * 2) return false
            val colour = DataMap.get(2345).dataStore[slot - count] as? Int ?: return false
            updateHairColor(player, colour)
            refreshAppearance(player)
            showHairColour(player)
            return true
        }

        private fun showHairColour(player: Player) {
            val colour = player.appearance.hair.color
            val selection = DataMap.get(2345).dataStore.entries.firstOrNull { it.value == colour }?.key ?: 0
            setVarc(player, Vars.VARC_HAIRDRESSER_PALETTE_SELECTION_777, selection)
            player.packetDispatch.sendRunScript(2370, "I", (HAIRDRESSER_INTERFACE_ID shl 16) or HAIRDRESSER_PALETTE)
        }

        private fun showHairSelection(player: Player, tab: HairTab) {
            val look = if (tab == HairTab.HAIR) player.appearance.hair.look else player.appearance.beard.look
            val selected = tab.styles(player).entries.firstOrNull { (_, value) ->
                value is Int && tab.look(value) == look
            }?.key ?: 0
            setVarc(player, tab.varc, selected)
            player.packetDispatch.sendRunScript(tab.refreshScript, "I", (HAIRDRESSER_INTERFACE_ID shl 16) or tab.list)
        }

        private enum class HairTab(val button: Int, val list: Int, val varc: Int, val refreshScript: Int) {
            HAIR(16, 7, 774, 2359),
            BEARD(15, 6, 775, 2360);

            fun styles(player: Player) = DataMap.get(
                when {
                    this == BEARD -> 703
                    player.isMale -> 2338
                    else -> 2341
                }
            ).dataStore

            // script2740 reads the uncovered hairstyle from the structs used by script2358.
            fun look(value: Int): Int? =
                if (this == BEARD) value else Struct.get(value).dataStore[788] as? Int
        }

        /**
         * Closes the hairdresser shop.
         */
        private fun closeHairdresserShop(player: Player) {
            player.toggleWardrobe(false)
            playJingle(player, 266)
            val paid = getAttribute(player, PLAYER_KIT_PAID_ATTRIBUTE, false)
            if (!paid) {
                updateHairLook(player, getAttribute(player, PLAYER_KIT_HAIR_SAVE_ATTRIBUTE, 0))
                updateHairColor(player, getAttribute(player, PLAYER_KIT_HAIR_COLOR_SAVE_ATTRIBUTE, 0))
                val beard = getAttribute(player, PLAYER_KIT_BEARD_SAVE_ATTRIBUTE, -1)
                if (beard != -1) updateBeardLook(player, beard)
                refreshAppearance(player)
            }
            removeAttribute(player, PLAYER_KIT_PAID_ATTRIBUTE)
            removeAttribute(player, HAIRDRESSER_TAB)
            removeAttribute(player, PLAYER_KIT_HAIR_SAVE_ATTRIBUTE)
            removeAttribute(player, PLAYER_KIT_HAIR_COLOR_SAVE_ATTRIBUTE)
            removeAttribute(player, PLAYER_KIT_BEARD_SAVE_ATTRIBUTE)
        }

        /**
         * Closes the bracelet shop.
         */
        private fun closeBraceShop(player: Player) {
            val original = getAttribute(player, PLAYER_KIT_WRIST_SAVE_ATTRIBUTE, defaultBraceletAppearance(player))
            if (!getAttribute(player, PLAYER_KIT_PAID_ATTRIBUTE, false)) {
                updateWristsLook(player, original)
                refreshAppearance(player)
            }
            removeAttribute(player, PLAYER_KIT_PAID_ATTRIBUTE)
            removeAttribute(player, PLAYER_KIT_WRIST_SAVE_ATTRIBUTE)
            removeAttribute(player, REINALD_TAB)
            player.toggleWardrobe(false)
            playJingle(player, 266)
        }

        /**
         * Return the default wrists based on players gender.
         */
        private fun defaultBraceletAppearance(player: Player) = if (player.isMale) 34 else 68

        /**
         * Opens the makeover mage interface.
         */
        private fun openMakeoverShop(player: Player, component: Component) {
            if (inInventory(player, Items.MAKEOVER_VOUCHER_5606)) {
                sendString(player, "USE MAKEOVER VOUCHER", component.id, MAKEOVER_CONFIRM_COMPONENT_ID)
            }
            // makeover_headsetup creates the previews. The resynch hooks read these two varbits.
            updateGender(player, player.appearance.gender)
            updateSkin(player, player.appearance.skin.color)
            player.toggleWardrobe(true)
            component.setUncloseEvent { p, _ ->
                p.toggleWardrobe(false)

                val paid = getAttribute(p, PLAYER_KIT_PAID_ATTRIBUTE, false)

                if (paid) {
                    val newColor = getAttribute(p, PLAYER_KIT_SKIN_COLOR_SAVE_ATTRIBUTE, -1)
                    val newGender = getAttribute(p, PLAYER_KIT_GENDER_SAVE_ATTRIBUTE, -1)
                    if (newGender > -1) mapAppearance(p, Gender.values()[newGender])
                    if (newColor > -1) updateSkinColor(p, newColor)
                    refreshAppearance(p)
                }
                removeAttribute(p, PLAYER_KIT_PAID_ATTRIBUTE)
                removeAttribute(p, PLAYER_KIT_SKIN_COLOR_SAVE_ATTRIBUTE)
                removeAttribute(p, PLAYER_KIT_GENDER_SAVE_ATTRIBUTE)
                true
            }
        }

        /**
         * Opens clothes shop interface.
         */
        private fun openClothesShop(player: Player, component: Component) {
            setAttribute(player, PLAYER_KIT_TORSO_SAVE_ATTRIBUTE, player.appearance.torso.look)
            setAttribute(player, PLAYER_KIT_TORSO_COLOR_SAVE_ATTRIBUTE, player.appearance.torso.color)
            setAttribute(player, PLAYER_KIT_ARMS_SAVE_ATTRIBUTE, player.appearance.arms.look)
            setAttribute(player, PLAYER_KIT_ARMS_COLOR_SAVE_ATTRIBUTE, player.appearance.arms.color)
            setAttribute(player, PLAYER_KIT_LEGS_SAVE_ATTRIBUTE, player.appearance.legs.look)
            setAttribute(player, PLAYER_KIT_LEGS_COLOR_SAVE_ATTRIBUTE, player.appearance.legs.color)
            setAttribute(player, PLAYER_KIT_TYPE_ATTRIBUTE, BodyPart.TORSO)
            player.toggleWardrobe(true)

            component.afterOpen = {
                val mask = IfaceSettingsBuilder().enableOption(0).build()
                for (part in BODY_PARTS) {
                    val styles = part.styles(player)
                    val style = when (part) {
                        BodyPart.TORSO -> player.appearance.torso.look
                        BodyPart.ARMS -> player.appearance.arms.look
                        BodyPart.LEGS -> player.appearance.legs.look
                    }
                    val index = styles.entries.firstOrNull { it.value == style }?.key ?: 0
                    setVarc(player, part.styleVarc, index)
                    sendIfaceSettings(player, mask, part.styleComponent, component.id, 0, styles.size * 2 - 1)
                }
                // script2367 creates the colour rectangles first and the Select overlays second.
                val colours = DataMap.get(TAILOR_PALETTE_ENUM).dataStore.size
                sendIfaceSettings(player, mask, TAILOR_PALETTE, component.id, colours, colours * 2 - 1)
                showClothesColour(player, BodyPart.TORSO)
                player.packetDispatch.sendRunScript(333, "")
                player.packetDispatch.sendRunScript(2370, "I", (component.id shl 16) or TAILOR_PALETTE)
                if (player.houseManager.isInHouse(player)) sendString(player, "Free", component.id, 88)
            }
        }

        private fun selectClothesStyle(player: Player, part: BodyPart, slot: Int): Boolean {
            val styles = part.styles(player)
            // script339 lays out the same style indices once for the icons and again for the labels.
            if (slot !in 0 until styles.size * 2) return false
            val index = slot % styles.size
            val look = styles[index] as? Int ?: return false
            when (part) {
                BodyPart.TORSO -> updateTorsoLook(player, look)
                BodyPart.ARMS -> updateArmsLook(player, look)
                BodyPart.LEGS -> updateLegsLook(player, look)
            }
            setVarc(player, part.styleVarc, index)
            refreshAppearance(player)
            return true
        }

        private fun selectClothesColour(player: Player, part: BodyPart, slot: Int): Boolean {
            val count = DataMap.get(TAILOR_PALETTE_ENUM).dataStore.size
            if (slot !in count until count * 2) return false
            val index = slot - count
            val colour = DataMap.get(if (part == BodyPart.LEGS) 2351 else 2349).dataStore[index] as? Int
                ?: return false
            if (part == BodyPart.LEGS) updateLegsColor(player, colour) else updateTorsoColor(player, colour)
            setVarc(player, TAILOR_COLOUR_VARC, index)
            refreshAppearance(player)
            return true
        }

        private fun showClothesColour(player: Player, part: BodyPart) {
            val legs = part == BodyPart.LEGS
            val colour = if (legs) player.appearance.legs.color else player.appearance.torso.color
            val index = DataMap.get(if (legs) 2352 else 2350).dataStore[colour] as? Int ?: 0
            setVarc(player, TAILOR_COLOUR_VARC, index)
        }

        /**
         * Closes clothes shop.
         */
        private fun closeClothesShop(player: Player): Boolean {
            player.toggleWardrobe(false)
            removeAttribute(player, PLAYER_KIT_TYPE_ATTRIBUTE)
            playJingle(player, 266)

            if (!getAttribute(player, PLAYER_KIT_PAID_ATTRIBUTE, false)) {
                updateTorsoLook(player, getAttribute(player, PLAYER_KIT_TORSO_SAVE_ATTRIBUTE, 0))
                updateTorsoColor(player, getAttribute(player, PLAYER_KIT_TORSO_COLOR_SAVE_ATTRIBUTE, 0))
                updateArmsLook(player, getAttribute(player, PLAYER_KIT_ARMS_SAVE_ATTRIBUTE, 0))
                updateArmsColor(player, getAttribute(player, PLAYER_KIT_ARMS_COLOR_SAVE_ATTRIBUTE, 0))
                updateLegsLook(player, getAttribute(player, PLAYER_KIT_LEGS_SAVE_ATTRIBUTE, 0))
                updateLegsColor(player, getAttribute(player, PLAYER_KIT_LEGS_COLOR_SAVE_ATTRIBUTE, 0))
                refreshAppearance(player)
            } else if (!player.houseManager.isInHouse(player)) {
                runTask(player, 2) { sendNPCDialogue(player, NPCs.THESSALIA_548, "A marvellous choice. You look splendid!") }
            }

            removeAttribute(player, PLAYER_KIT_PAID_ATTRIBUTE)
            removeAttribute(player, PLAYER_KIT_TORSO_SAVE_ATTRIBUTE)
            removeAttribute(player, PLAYER_KIT_TORSO_COLOR_SAVE_ATTRIBUTE)
            removeAttribute(player, PLAYER_KIT_ARMS_SAVE_ATTRIBUTE)
            removeAttribute(player, PLAYER_KIT_ARMS_COLOR_SAVE_ATTRIBUTE)
            removeAttribute(player, PLAYER_KIT_LEGS_SAVE_ATTRIBUTE)
            removeAttribute(player, PLAYER_KIT_LEGS_COLOR_SAVE_ATTRIBUTE)
            return true
        }

        /**
         * Opens Yrsa shoe store.
         */
        private fun openShoeShop(player: Player, component: Component) {
            val original = player.appearance.feet.color
            player.toggleWardrobe(true)
            setAttribute(player, PLAYER_KIT_FEET_SAVE_ATTRIBUTE, original)
            val selected = YRSA_COLOR_BUTTONS_COMPONENT_IDS.indexOf(original).coerceAtLeast(0)
            runTask(player, 1) {
                if (player.interfaceManager.opened !== component) return@runTask
                setVarc(player, YRSA_COLOUR_VARC, selected)
                // script346 initializes the radio selection and model, even if the Varc already matches.
                player.packetDispatch.sendRunScript(346, "I", (component.id shl 16) or YRSA_PALETTE)
                val options = IfaceSettingsBuilder().enableOption(0).build()
                sendIfaceSettings(player, options, YRSA_PALETTE, component.id, 0, YRSA_COLOR_BUTTONS_COMPONENT_IDS.size * 2 - 1)
                if (player.houseManager.isInHouse(player)) sendString(player, "Free", component.id, 87)
            }
            refreshAppearance(player)
        }

        /**
         * Closes Yrsa shoe store.
         */
        private fun closeShoeShop(player: Player) {
            player.toggleWardrobe(false)
            playJingle(player, 266)
            if (!getAttribute(player, PLAYER_KIT_PAID_ATTRIBUTE, false)) {
                val original = getAttribute(player, PLAYER_KIT_FEET_SAVE_ATTRIBUTE, player.appearance.feet.color)
                updateFeetColor(player, original)
                refreshAppearance(player)
            }

            removeAttribute(player, PLAYER_KIT_PAID_ATTRIBUTE)
            removeAttribute(player, PLAYER_KIT_FEET_SAVE_ATTRIBUTE)
            refreshAppearance(player)
        }

        // script336 chooses the identity-kit enum for each 578 gender and clothing tab.
        private enum class BodyPart(
            val tab: Int,
            val styleComponent: Int,
            val styleVarc: Int,
            private val maleEnum: Int,
            private val femaleEnum: Int,
        ) {
            TORSO(91, 81, 779, 690, 1591),
            ARMS(92, 83, 780, 711, 693),
            LEGS(93, 85, 781, 1586, 1607);

            fun styles(player: Player) = DataMap.get(if (player.appearance.isMale) maleEnum else femaleEnum).dataStore
        }

        private fun showWristSelection(player: Player, tab: WristTab) {
            val look = player.appearance.wrists.look
            val selected = tab.styles(player).entries.firstOrNull { it.value == look }?.key ?: 0
            setVarc(player, tab.varc, selected)
            val hash = (REINALD_BRACELETS_INTERFACE_ID shl 16) or tab.list
            player.packetDispatch.sendRunScript(tab.refreshScript, "I", hash)
        }

        private enum class WristTab(
            val button: Int,
            val list: Int,
            val varc: Int,
            val refreshScript: Int,
            private val maleEnum: Int,
            private val femaleEnum: Int,
        ) {
            SILVER(87, 85, 785, 329, 2357, 2367),
            GOLD(88, 86, 784, 330, 2355, 2365);

            fun styles(player: Player) = DataMap.get(if (player.isMale) maleEnum else femaleEnum).dataStore
        }

        private fun updateGender(player: Player, gender: Gender) {
            setAttribute(player, PLAYER_KIT_GENDER_SAVE_ATTRIBUTE, gender.ordinal)
            setVarbit(player, MAKEOVER_GENDER_VARBIT, if (gender == Gender.MALE) 0 else 1)
        }

        /**
         * Updates the skin color.
         *
         * @param player The player.
         * @param colour The colour index passed to makeover_colour.
         */
        private fun updateSkin(player: Player, colour: Int) {
            setAttribute(player, PLAYER_KIT_SKIN_COLOR_SAVE_ATTRIBUTE, colour)
            setVarbit(player, MAKEOVER_COLOUR_VARBIT, colour)
        }

        /**
         * Saves previous appearance for makeover mage.
         *
         * @param player The player.
         * @param newGender The gender.
         */
        private fun mapAppearance(player: Player, newGender: Gender) {
            val appearance = player.appearance
            val oldGender = appearance.gender
            if (oldGender == newGender) return

            val oldCache = appearance.appearanceCache.map { it.look to it.color }
            appearance.gender = newGender

            val src = if (oldGender == Gender.MALE) MALE_LOOK_IDS else FEMALE_LOOK_IDS
            val dst = if (newGender == Gender.MALE) MALE_LOOK_IDS else FEMALE_LOOK_IDS

            val newCache = appearance.appearanceCache
            for (i in newCache.indices) {
                val (look, col) = oldCache.getOrNull(i) ?: continue
                val s = src.getOrNull(i)
                val d = dst.getOrNull(i)
                if (s == null || d == null || s.isEmpty() || d.isEmpty()) continue
                val idx = s.indexOf(look)
                val mapped = if (idx != -1 && idx < d.size) d[idx] else d.first()
                newCache[i].changeLook(mapped)
                newCache[i].changeColor(col)
            }
            appearance.sync()
        }

        /**
         * Processes payment for hair, arm guards, and clothes update.
         *
         * @param player The player.
         * @param shop The interface id.
         */
        private fun pay(player: Player, shop: Int) {
            val changed =
                when (shop) {
                    HAIRDRESSER_INTERFACE_ID -> {
                        val hair = getAttribute(player, PLAYER_KIT_HAIR_SAVE_ATTRIBUTE, -1)
                        val hairColor = getAttribute(player, PLAYER_KIT_HAIR_COLOR_SAVE_ATTRIBUTE, -1)
                        val beard = getAttribute(player, PLAYER_KIT_BEARD_SAVE_ATTRIBUTE, -1)
                        hair != player.appearance.hair.look ||
                                hairColor != player.appearance.hair.color ||
                                beard != player.appearance.beard.look
                    }

                    REINALD_BRACELETS_INTERFACE_ID -> {
                        val original =
                            getAttribute(player, PLAYER_KIT_WRIST_SAVE_ATTRIBUTE, defaultBraceletAppearance(player))
                        original != player.appearance.wrists.look
                    }

                    THESSALIA_INTERFACE_ID -> {
                        val torso = getAttribute(player, PLAYER_KIT_TORSO_SAVE_ATTRIBUTE, -1)
                        val arms = getAttribute(player, PLAYER_KIT_ARMS_SAVE_ATTRIBUTE, -1)
                        val legs = getAttribute(player, PLAYER_KIT_LEGS_SAVE_ATTRIBUTE, -1)
                        torso != player.appearance.torso.look ||
                                arms != player.appearance.arms.look ||
                                legs != player.appearance.legs.look ||
                                getAttribute(player, PLAYER_KIT_TORSO_COLOR_SAVE_ATTRIBUTE, -1) != player.appearance.torso.color ||
                                getAttribute(player, PLAYER_KIT_LEGS_COLOR_SAVE_ATTRIBUTE, -1) != player.appearance.legs.color
                    }
                    else -> {
                        log(this.javaClass, Log.WARN, "Invalid shop =[$shop].")
                        return
                    }
                }

            if (!changed) {
                sendMessage(player, "You must select an option first.")
                return
            }

            val price =
                when (shop) {
                    HAIRDRESSER_INTERFACE_ID -> HAIR_CHANGE_PRICE

                    REINALD_BRACELETS_INTERFACE_ID -> WRISTS_CHANGE_PRICE
                    THESSALIA_INTERFACE_ID -> CLOTHES_PRICE
                    else -> 0
                }

            val inHouse = player.houseManager.isInHouse(player)
            if (!inHouse && !removeItem(player, price)) {
                val message =
                    when (shop) {
                        THESSALIA_INTERFACE_ID -> "You need 2,000 gold coins to change your clothes."

                        REINALD_BRACELETS_INTERFACE_ID -> "You need 500 gold coins to change your armguards."
                        HAIRDRESSER_INTERFACE_ID -> "You need 2,000 gold coins to change your hairstyle."
                        else -> "You cannot afford this."
                    }
                sendMessage(player, message)
                return
            }

            setAttribute(player, PLAYER_KIT_PAID_ATTRIBUTE, true)
            closeInterface(player)
        }

        /**
         * Processes payment for feet update.
         *
         * @param player The player.
         */
        private fun shoePay(player: Player) {
            val originalColor = getAttribute(player, PLAYER_KIT_FEET_SAVE_ATTRIBUTE, player.appearance.feet.color)

            if (originalColor == player.appearance.feet.color) {
                closeInterface(player)
                return
            }
            if (!player.houseManager.isInHouse(player)) {
                if (!removeItem(player, FEET_CHANGE_PRICE)) {
                    sendMessage(player, "You need 500 gold coins to change your shoes.")
                    return
                }
            }

            setAttribute(player, PLAYER_KIT_PAID_ATTRIBUTE, true)
            closeInterface(player)
            openDialogue(player, EndDialogue())
        }

        /**
         * Processes payment for gender and skin update.
         *
         * @param player The player.
         */
        private fun makeoverPay(player: Player) {
            val oldGender = player.appearance.gender
            val oldSkin = player.appearance.skin.color

            val newSkin = getAttribute(player, PLAYER_KIT_SKIN_COLOR_SAVE_ATTRIBUTE, oldSkin)
            val newGender = Gender.values()[player.getAttribute(PLAYER_KIT_GENDER_SAVE_ATTRIBUTE, oldGender.ordinal)]

            if (newSkin == oldSkin && newGender == oldGender) {
                sendMessage(player, "You must select an option first.")
                closeInterface(player)
                return
            }

            val currency =
                if (inInventory(player, Items.MAKEOVER_VOUCHER_5606)) {
                    MAKEOVER_VOUCHER
                } else {
                    MAKEOVER_PRICE
                }

            if (!removeItem(player, currency)) {
                sendMessage(player, "You cannot afford this.")
                closeInterface(player)
                return
            }

            setAttribute(player, PLAYER_KIT_PAID_ATTRIBUTE, true)
            closeInterface(player)

            val npc = findNPC(NPCs.MAKEOVER_MAGE_FEMALE_2676)
            if (npc != null && oldGender != newGender) {

                when {
                    oldGender == Gender.MALE && newGender == Gender.FEMALE -> {
                        sendChat(npc, "Ooh!")
                        npc.transform(NPCs.MAKEOVER_MAGE_FEMALE_2676)
                    }
                    oldGender == Gender.FEMALE && newGender == Gender.MALE -> {
                        sendChat(npc, "Aha!")
                        npc.transform(NPCs.MAKEOVER_MAGE_599)
                    }
                }

                queueScript(player, 5, QueueStrength.SOFT) {
                    npc.reTransform()
                    return@queueScript stopExecuting(player)
                }
            }
        }

        /**
         * Shoe store dialogue after purchase.
         */
        class EndDialogue : DialogueFile() {
            override fun handle(componentID: Int, buttonID: Int) {
                when (stage) {
                    0 -> npc(NPCs.YRSA_1301, Chathead.FRIENDLY, "I think they suit you.").also { stage++ }
                    1 -> player(Chathead.HAPPY, "Thanks!").also { stage++ }
                    2 -> end()
                }
            }
        }
    }
}
