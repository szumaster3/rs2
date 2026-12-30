package content.region.islands.tutorial_island.plugin

import core.api.*
import core.cache.def.impl.DataMap
import core.cache.def.impl.Struct
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.appearance.Gender
import shared.consts.Vars
import kotlin.random.Random

/**
 * Handles the Character Design interface and customization logic.
 *
 * @author Emperor, Vexia
 */
object CharacterDesign {

    const val INTERFACE_ID = 900
    const val CONFIRM = 81
    private const val PRESET = 27
    private const val SYNC_CATEGORY_SCRIPT = 2732
    private const val LOOK_VARC_BASE = 1008
    private const val COLOUR_VARC_BASE = 1015
    private val FEET_COLORS = intArrayOf(0, 1, 2, 3, 4, 5)
    private val categories = intArrayOf(33, 37, 41, 45, 49, 53, 57, 61)
    private const val UNCOVERED_HAIR_PARAM = 788
    internal const val TORSO_PALETTE_ENUM = 2349
    internal const val LEG_PALETTE_ENUM = 2351

    // CS2 2739 selects the identity-kit enums by appearance category and gender.
    private val maleKits by lazy {
        arrayOf(
            hairKits(2338),
            enumValues(703), enumValues(690), enumValues(711),
            enumValues(749), enumValues(1586), enumValues(1136)
        )
    }
    private val femaleKits by lazy {
        arrayOf(
            hairKits(2341), intArrayOf(),
            enumValues(1591), enumValues(693), enumValues(751),
            enumValues(1607), enumValues(1137)
        )
    }
    private val palette by lazy {
        arrayOf(
            enumValues(748), enumValues(2345), intArrayOf(), enumValues(TORSO_PALETTE_ENUM),
            intArrayOf(), intArrayOf(), enumValues(LEG_PALETTE_ENUM), FEET_COLORS
        )
    }

    private fun enumValues(id: Int): IntArray = DataMap.get(id).indexedIntValues()

    // CS2 2740 looks up the uncovered hair kit in each hairstyle struct.
    private fun hairKits(enumId: Int): IntArray = enumValues(enumId).map { structId ->
        Struct.get(structId).getInt(UNCOVERED_HAIR_PARAM)
    }.toIntArray()
    private val colorParts = intArrayOf(4, 0, -1, 2, -1, -1, 5, 6)
    private val varcColorParts = intArrayOf(0, 2, 5, 6, 4)

    @JvmStatic
    fun open(player: Player) {
        if (player.interfaceManager.hasMainComponent(INTERFACE_ID)) return
        player.unlock()
        removeAttribute(player, "char-design:accepted")
        val design = core.game.component.Component(INTERFACE_ID)
        design.definition!!.type = core.game.component.InterfaceType.DEFAULT
        design.definition.isWalkable = false
        val component = player.interfaceManager.openModalPane(design) ?: return
        component.setUncloseEvent { p, _ -> p.getAttribute("char-design:accepted", false) }
        setAttribute(player, "char-design:category", 0)
        setVarbit(player, Vars.VARBIT_CHARACTER_DESIGN_CATEGORY_6501, 0)
        for (button in categories + intArrayOf(15, 20, PRESET, CONFIRM)) {
            sendIfaceSettings(player, 2, button, INTERFACE_ID, -1, -1)
        }
        val maxKits = maxOf(maleKits.maxOf { it.size }, femaleKits.maxOf { it.size })
        sendIfaceSettings(player, 2, 66, INTERFACE_ID, 0, maxKits * 3 - 1)
        sendIfaceSettings(player, 2, 73, INTERFACE_ID, 0, palette.maxOf { it.size } * 2 - 1)
        syncDesign(player)
        refreshAppearance(player)
    }

    /**
     * Synchronizes the selected identity kits and colours with the client.
     */
    private fun syncDesign(player: Player) {
        val parts = player.appearance.appearanceCache
        for (i in parts.indices) setVarc(player, LOOK_VARC_BASE + i, parts[i].look)
        for ((i, part) in varcColorParts.withIndex()) {
            setVarc(player, COLOUR_VARC_BASE + i, parts[part].color)
        }
    }

    /**
     * Selects the skin category after replacing the current appearance.
     */
    private fun resetCategory(player: Player) {
        setAttribute(player, "char-design:category", 0)
        setVarbit(player, Vars.VARBIT_CHARACTER_DESIGN_CATEGORY_6501, 0)
        runcs2(player, SYNC_CATEGORY_SCRIPT)
    }

    @JvmStatic
    fun handleButtons(player: Player, buttonId: Int, slot: Int): Boolean {
        val category = getAttribute(player, "char-design:category", 0)
        val parts = player.appearance.appearanceCache
        when (buttonId) {
            15, 20 -> {
                val gender = if (buttonId == 15) Gender.MALE else Gender.FEMALE
                if (player.appearance.gender == gender) return true
                player.appearance.changeGender(gender)
                syncDesign(player)
                resetCategory(player)
            }
            PRESET -> {
                if (slot != -1) return false
                randomizeParts(player, head = true, body = true)
                syncDesign(player)
                resetCategory(player)
                refreshAppearance(player)
            }
            in categories -> {
                val next = categories.indexOf(buttonId)
                if (next != category) {
                    setAttribute(player, "char-design:category", next)
                    setVarbit(player, Vars.VARBIT_CHARACTER_DESIGN_CATEGORY_6501, next)
                }
            }
            66 -> {
                if (category !in 1..7 || slot < 0 || slot % 3 != 2) return false
                val kits = if (player.appearance.isMale) maleKits else femaleKits
                val index = category - 1
                val look = kits[index].getOrNull(slot / 3) ?: return false
                if (parts[index].look != look) {
                    parts[index].changeLook(look)
                    setVarc(player, LOOK_VARC_BASE + index, look)
                }
            }
            73 -> {
                if (category !in colorParts.indices || slot < 0 || slot % 2 != 1) return false
                val part = colorParts[category]
                if (part < 0) return false
                val color = palette[category].getOrNull(slot / 2) ?: return false
                if (parts[part].color != color) {
                    parts[part].changeColor(color)
                    setVarc(player, COLOUR_VARC_BASE + varcColorParts.indexOf(part), color)
                }
            }
            CONFIRM -> {
                setAttribute(player, "char-design:accepted", true)
                if (!player.interfaceManager.close()) {
                    removeAttribute(player, "char-design:accepted")
                    return false
                }
                refreshAppearance(player)
            }
            else -> return false
        }
        return true
    }

    @JvmStatic
    fun randomize(player: Player, head: Boolean) {
        randomizeParts(player, head = head, body = !head)
        refreshAppearance(player)
    }

    private fun randomizeParts(player: Player, head: Boolean, body: Boolean) {
        val appearance = player.appearance
        val parts = appearance.appearanceCache
        val kits = if (appearance.isMale) maleKits else femaleKits

        for (index in kits.indices) {
            if (index < 2 && !head || index >= 2 && !body) continue
            val choices = kits[index]
            if (choices.isNotEmpty()) {
                parts[index].changeLook(choices[Random.nextInt(choices.size)])
            }
        }

        for (category in colorParts.indices) {
            val part = colorParts[category]
            if (part < 0) continue
            val isHeadColour = category == 0 || category == 1
            if (isHeadColour && !head || !isHeadColour && !body) continue
            val colours = palette[category]
            if (colours.isNotEmpty()) {
                parts[part].changeColor(colours[Random.nextInt(colours.size)])
            }
        }
    }
}
