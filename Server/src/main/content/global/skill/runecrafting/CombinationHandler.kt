package content.global.skill.runecrafting

import content.global.skill.runecrafting.item.Rune
import content.global.skill.runecrafting.item.Talisman
import core.game.node.entity.combat.spell.CombinationRune
import core.game.node.entity.combat.spell.Runes
import core.game.interaction.NodeUsageEvent
import core.game.interaction.UseWithHandler
import core.game.node.scenery.Scenery
import core.plugin.Plugin

/**
 * Handles the combination of talismans and runes.
 * @author Vexia (original CombinationRunePlugin)
 */
class CombinationHandler :
    UseWithHandler(
        Talisman.AIR.item,
        Talisman.WATER.item,
        Talisman.EARTH.item,
        Talisman.FIRE.item,
        Rune.WATER.rune.id,
        Rune.EARTH.rune.id,
        Rune.AIR.rune.id,
        Rune.FIRE.rune.id
    ) {

    override fun newInstance(arg: Any?): Plugin<Any> {
        for (altar in Altar.values()) {
            addHandler(altar.scenery, OBJECT_TYPE, this)
        }
        return this
    }

    override fun handle(event: NodeUsageEvent): Boolean {
        val player = event.player
        val altar = Altar.forScenery(event.usedWith as Scenery)!!
        val item = event.usedItem
        val otherRune = if (item.name.contains("talisman", ignoreCase = true)) {
            Talisman.forItem(item)?.name?.let { Rune.forName(it) }
        } else {
            Rune.forItem(item)
        } ?: return false
        val first = altar.rune?.let { Runes.forId(it.rune.id) } ?: return false
        val second = Runes.forId(otherRune.rune.id) ?: return false
        val combo = CombinationRune.forCrafting(first, second) ?: return false
        player.pulseManager.run(RunecraftPulse(player, event.usedItem, altar, true, combo))
        return true
    }
}
