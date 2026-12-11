package content.global.skill.farming.compost

import content.global.skill.farming.timers.Compost
import core.api.getOrStartTimer
import core.cache.def.impl.SceneryDefinition
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery

enum class CompostBins(
    val varbit: Int,
) {
    FALADOR_COMPOST(740),
    CATHERBY_COMPOST(741),
    PORT_PHAS_COMPOST(742),
    ARDOUGNE_COMPOST(743);

    companion object {
        @JvmField
        val bins = values().associateBy { it.varbit }

        @JvmStatic
        fun forObject(obj: Scenery): CompostBins? = bins[obj.morphDefinition.varbitID]

        @JvmStatic
        fun forObjectID(id: Int): CompostBins? {
            return bins[SceneryDefinition.findMorphVarbit(id, bins.keys)]
        }
    }

    fun getBinForPlayer(player: Player): CompostBin {
        val bins = getOrStartTimer<Compost>(player)
        return bins.getBin(this)
    }
}
