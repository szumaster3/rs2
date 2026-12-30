package content.global.skill.magic

import core.game.node.entity.combat.spell.CombinationRune
import core.game.node.entity.combat.spell.MagicStaff
import core.game.node.entity.combat.spell.Runes
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import shared.consts.Components

/**
 * Utility for handling spell casting.
 */
object SpellUtils {

    @JvmStatic
    fun usingStaff(player: Player, rune: Int): Boolean {
        val weapon = player.equipment[3] ?: return false
        val staff = MagicStaff.forId(rune) ?: return false
        return staff.staves.any { weapon.id == it }
    }

    @JvmStatic
    fun hasRune(player: Player, rune: Item): Boolean {
        @Suppress("UNCHECKED_CAST")
        val current = (player.getAttribute<Any>("spell:runes") as? List<Item>).orEmpty()
        val pending = ArrayList<Item?>(current)
        if (!hasRune(player, rune, pending, false)) return false
        player.setAttribute("spell:runes", pending.filterNotNull())
        return true
    }

    @JvmStatic
    fun hasRune(player: Player, item: Item, toRemove: MutableList<Item?>, message: Boolean): Boolean {
        val existingRunes = toRemove.filterNotNull()
        val previousCost = runeCost(player, existingRunes.toTypedArray(), message = false) ?: emptyList()

        val candidateRunes = ArrayList<Item?>(existingRunes.size + 1)
        candidateRunes.addAll(existingRunes)
        candidateRunes.add(item)

        val nextCost = runeCost(player, candidateRunes.toTypedArray(), message) ?: return false

        val previousById = previousCost.associateBy({ it.id }, { it.amount })
        val delta = nextCost.mapNotNull { next ->
            val prevAmount = previousById[next.id] ?: 0
            val diff = next.amount - prevAmount
            if (diff > 0) Item(next.id, diff) else null
        }

        toRemove.addAll(delta)
        return true
    }

    internal fun runeCost(player: Player, runes: Array<out Item?>, message: Boolean): List<Item>? =
        runeCost(player, runes, message, emptyMap())

    private fun runeCost(
        player: Player,
        runes: Array<out Item?>,
        message: Boolean,
        reserved: Map<Int, Long>
    ): List<Item>? {
        val required = linkedMapOf<Int, Long>()
        for (rune in runes) {
            if (rune == null || rune.amount <= 0) return null
            if (usingStaff(player, rune.id)) continue
            required[rune.id] = (required[rune.id] ?: 0L) + rune.amount
        }

        fun available(id: Int): Long =
            (player.inventory.getAmount(id).toLong() - (reserved[id] ?: 0L)).coerceAtLeast(0L)

        val cost = linkedMapOf<Int, Long>()
        val missing = linkedMapOf<Int, Long>()
        // Reserve explicitly requested items before using any combination runes.
        for ((id, amount) in required) {
            val taken = minOf(amount, available(id))
            if (taken > 0) cost[id] = taken
            if (taken < amount) missing[id] = amount - taken
        }

        val combinations = linkedMapOf<Int, Long>()
        val shortages = mutableListOf<String>()
        for ((id, amount) in missing) {
            var remaining = amount
            val eligible = Runes.forId(id)?.let { CombinationRune.eligibleFor(it) }.orEmpty()

            // A combination rune paid for this cast supplies each of its elements once.
            for (rune in eligible) {
                remaining -= minOf(remaining, combinations[rune.id] ?: 0L)
            }
            for (rune in eligible) {
                if (remaining == 0L) break
                val used = combinations[rune.id] ?: 0L
                val free = (available(rune.id) - (cost[rune.id] ?: 0L) - used).coerceAtLeast(0L)
                val taken = minOf(remaining, free)
                if (taken > 0) combinations[rune.id] = used + taken
                remaining -= taken
            }
            if (remaining > 0) {
                val name = Item(id).name.lowercase()
                shortages.add("$remaining $name${if (remaining == 1L) "" else "s"}")
            }
        }

        if (shortages.isNotEmpty()) {
            if (message) {
                val text = when (shortages.size) {
                    1 -> shortages.first()
                    else -> shortages.dropLast(1).joinToString(", ") + " and " + shortages.last()
                }

                player.packetDispatch.sendMessage("You need $text to cast this spell.")
            }
            return null
        }

        for ((id, amount) in combinations) {
            cost[id] = (cost[id] ?: 0L) + amount
        }
        return cost.map { (id, amount) ->
            val safeAmount = amount.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            Item(id, safeAmount)
        }
    }

    /**
     * Checks if an NPC is attackable.
     */
    @JvmStatic
    fun isAttackable(npc: NPC): Boolean = npc.definition.hasAction("attack")

    @JvmStatic
    fun getBookNameFromInterface(id: Int): String =
        when (id) {
            Components.MAGIC_192 -> "modern"
            Components.MAGIC_ZAROS_193 -> "ancient"
            Components.MAGIC_LUNAR_430 -> "lunar"
            else -> "none"
        }
}