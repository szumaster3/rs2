package content.global.skill.summoning

import content.global.skill.summoning.SummoningCreator.FIRST_RECIPE
import content.global.skill.summoning.SummoningCreator.ICONS_PER_RECIPE
import content.global.skill.summoning.SummoningCreator.INTERFACE
import content.global.skill.summoning.SummoningCreator.ITEM_ICON_OFFSET
import content.global.skill.summoning.SummoningCreator.LAST_RECIPE
import content.global.skill.summoning.SummoningCreator.MODE_ATTRIBUTE
import content.global.skill.summoning.SummoningCreator.POUCH_ENUM
import content.global.skill.summoning.SummoningCreator.POUCH_GRID
import content.global.skill.summoning.SummoningCreator.POUCH_PREVIEW_ENUM
import content.global.skill.summoning.SummoningCreator.SCROLL_ENUM
import content.global.skill.summoning.SummoningCreator.SCROLL_GRID
import content.global.skill.summoning.SummoningCreator.SCROLL_PREVIEW_ENUM
import content.global.skill.summoning.SummoningCreator.SCROLL_POUCH_ENUM
import core.api.*
import core.cache.def.impl.DataMap
import core.game.dialogue.InputType
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation.*

class SummoningInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onClose(INTERFACE) { player, _ ->
            removeAttribute(player, MODE_ATTRIBUTE)
            true
        }

        onNative(INTERFACE) { player, _, operation, button, child, itemId ->
            val pouch = player.getAttribute<Boolean?>(MODE_ATTRIBUTE) ?: return@onNative false
            if (child == -1 && operation == OP1) {
                if ((pouch && button == 20) || (!pouch && button == 22)) {
                    SummoningCreator.configure(player, !pouch)
                    return@onNative true
                }
                return@onNative false
            }
            if (button != (if (pouch) POUCH_GRID else SCROLL_GRID)) return@onNative false

            // script759 and script765 create five children per recipe, with menu ops on the third.
            val offset = child - ITEM_ICON_OFFSET
            if (offset < 0 || offset % ICONS_PER_RECIPE != 0) return@onNative false
            val recipe = FIRST_RECIPE + offset / ICONS_PER_RECIPE
            if (recipe !in FIRST_RECIPE..LAST_RECIPE) return@onNative false
            val result = DataMap.get(if (pouch) POUCH_ENUM else SCROLL_ENUM).dataStore[recipe] as? Int
                ?: return@onNative false
            val preview = DataMap.get(if (pouch) POUCH_PREVIEW_ENUM else SCROLL_PREVIEW_ENUM).dataStore[recipe] as? Int
            if (itemId != result && itemId != preview) return@onNative false
            val product = if (pouch) {
                SummoningPouch.get(result)
            } else {
                val source = DataMap.get(SCROLL_POUCH_ENUM).dataStore[recipe] as? Int
                    ?: return@onNative false
                SummoningScroll.forPouch(source)?.takeIf { it.itemId == result }
            } ?: return@onNative false

            when (operation) {
                OP1 -> SummoningCreator.create(player, 1, product)
                OP2 -> SummoningCreator.create(player, 5, product)
                OP3 -> SummoningCreator.create(player, 10, product)
                OP4 -> SummoningCreator.create(player, 28, product)
                OP5 -> sendInputDialogue(player, InputType.AMOUNT, "Enter the amount:") { value ->
                    val amount = value as? Int ?: return@sendInputDialogue
                    if (amount > 0 && player.interfaceManager.hasMainComponent(INTERFACE) &&
                        player.getAttribute<Boolean?>(MODE_ATTRIBUTE) == pouch) {
                        SummoningCreator.create(player, amount, product)
                    }
                }
                OP6 -> sendMessage(player, itemDefinition(result).examine)
                OP7 -> if (product is SummoningPouch) SummoningCreator.list(player, product) else return@onNative false
                else -> return@onNative false
            }
            true
        }
    }
}
