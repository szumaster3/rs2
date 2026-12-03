package content.global.random.event

import core.api.addItem
import core.api.getAttribute
import core.api.getVarbit
import core.api.hasAnItem
import core.api.removeAttribute
import core.api.sendMessage
import core.api.setAttribute
import core.api.setVarbit
import core.game.node.entity.player.Player
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import shared.consts.Items

/**
 * https://runescape.wiki/w/Costume_points?oldid=2064072
 */
enum class CostumeReward(val varbit: Int, val cap: Int, private vararg val items: Int) {
    MIME(5903, 5, Items.MIME_MASK_3057, Items.MIME_TOP_3058, Items.MIME_LEGS_3059, Items.MIME_BOOTS_3061, Items.MIME_GLOVES_3060),
    FROG(5904, 3, Items.FROG_MASK_6188, Items.PRINCESS_BLOUSE_6186, Items.PRINCESS_SKIRT_6187, Items.PRINCE_TUNIC_6184, Items.PRINCE_LEGGINGS_6185),
    ZOMBIE(5905, 5, Items.ZOMBIE_SHIRT_7592, Items.ZOMBIE_TROUSERS_7593, Items.ZOMBIE_GLOVES_7595, Items.ZOMBIE_BOOTS_7596, Items.ZOMBIE_MASK_7594),
    CAMOUFLAGE(5906, 3, Items.CAMO_TOP_6654, Items.CAMO_BOTTOMS_6655, Items.CAMO_HELMET_6656),
    LEDERHOSEN(5907, 3, Items.LEDERHOSEN_TOP_6180, Items.LEDERHOSEN_HAT_6182, Items.LEDERHOSEN_SHORTS_6181);

    private val pointKey get() = "/save:random-event:costume-points:$varbit"
    private val legacyPointKey get() = "/save:random-event:costume-points:$varbit"

    fun points(player: Player): Int =
        getAttribute(player, pointKey, getAttribute(player, legacyPointKey, maxOf(getVarbit(player, varbit), items.count { isPending(player, it) }))).coerceIn(0, cap)

    fun setPoints(player: Player, points: Int) {
        val value = points.coerceIn(0, cap)
        setAttribute(player, pointKey, value)
        removeAttribute(player, legacyPointKey)
        for (item in items) removeAttribute(player, key(item))
        setVarbit(player, varbit, value, true)
    }

    fun itemAt(slot: Int): Int? = if (slot / 10 == ordinal) items.getOrNull(slot % 10 - 1) else null

    fun sync(player: Player) = setPoints(player, points(player))

    fun claim(player: Player, item: Int) {
        if (item !in items) return
        val points = points(player)
        when {
            this == FROG && ((player.isMale && item in Items.PRINCESS_BLOUSE_6186..Items.PRINCESS_SKIRT_6187) || (!player.isMale && item in Items.PRINCE_TUNIC_6184..Items.PRINCE_LEGGINGS_6185)) ->
                sendMessage(player, "You'd look a bit silly wearing that.")
            points == 0 -> sendMessage(player, "You don't have any points for this outfit.")
            ownsPiece(player, item) -> sendMessage(player, "You already have this costume piece.")
            !addItem(player, item) -> sendMessage(player, "You'll need an empty inventory slot first.")
            else -> setPoints(player, points - 1)
        }
    }

    private fun ownsPiece(player: Player, item: Int): Boolean {
        val other = when (item) {
            Items.PRINCE_TUNIC_6184 -> Items.PRINCESS_BLOUSE_6186
            Items.PRINCE_LEGGINGS_6185 -> Items.PRINCESS_SKIRT_6187
            Items.PRINCESS_BLOUSE_6186 -> Items.PRINCE_TUNIC_6184
            Items.PRINCESS_SKIRT_6187 -> Items.PRINCE_LEGGINGS_6185
            else -> item
        }
        return hasAnItem(player, item, other).container != null
    }

    fun giveGift(player: Player) {
        val gift = Item(Items.RANDOM_EVENT_GIFT_6183, 1, varbit)
        if (!player.inventory.add(gift)) GroundItemManager.create(gift, player)
    }

    companion object {
        fun fromGift(item: Item): CostumeReward? =
            if (item.id == Items.RANDOM_EVENT_GIFT_6183 || item.id == Items.RANDOM_EVENT_GIFT_14664)
                values().firstOrNull { it.varbit == item.charge } ?: FROG.takeIf { item.charge == 1000 && item.id == Items.RANDOM_EVENT_GIFT_6183 }
            else null

        fun hasEarned(player: Player, item: Int): Boolean =
            isPending(player, item) || hasAnItem(player, item).container != null

        fun earn(player: Player, vararg items: Int) {
            values().firstOrNull { reward -> items.firstOrNull() in reward.items.toList() }?.giveGift(player)
        }

        private fun isPending(player: Player, item: Int): Boolean = getAttribute(player, key(item), false)

        private fun key(item: Int): String = "/save:random-event:costume:$item"
    }
}
