package content.global.skill.cooking.brewing

import content.global.skill.cooking.cookables.Brewing
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.system.timer.PersistTimer

/**
 * The timer for regular brewing operations.
 * @author Bishop
 */
const val brewCycleTime = Brewing.CYCLE_TICKS

class BrewGrowth : PersistTimer(100, "cooking:brewing", isSoft = true) {
    private val fermentingVatMap = HashMap<Int, FermentingVat>()
    private var restorePending = false
    lateinit var player: Player

    override fun onRegister(entity: Entity) {
        player = (entity as? Player)!!
    }

    override fun getInitialRunDelay(): Int = 1

    override fun save(root: JsonObject, entity: Entity) {
        player = (entity as? Player)!!

        val vats = JsonArray()

        for ((key, vat) in fermentingVatMap.entries.toList()) {

            if (!restorePending) vat.syncPreparation()
            if (!vat.isVatEmpty()) {
                val v = JsonObject()

                v.addProperty("brew-ordinal", key)
                v.addProperty("brew-stuff", vat.theStuff)
                v.addProperty("brewing-nextBrew", vat.nextBrew)
                v.addProperty("brewing-stage", vat.stage.ordinal)

                // nullable enum
                if (vat.brewingItem != null) {
                    v.addProperty("brewing-item", vat.brewingItem?.ordinal)
                }

                vats.add(v)
            }
        }

        root.add("brewing", vats)
    }

    override fun parse(root: JsonObject, entity: Entity) {
        player = (entity as? Player)!!

        val data = root.getAsJsonArray("brewing") ?: return
        restorePending = true

        for (element in data) {
            val v = element.asJsonObject

            val vatOrdinal = v.get("brew-ordinal").asInt
            val vatStuff = v.get("brew-stuff").asBoolean
            val vatNextBrew = v.get("brewing-nextBrew").asLong
            val vatStage = BrewingStage.values()[v.get("brewing-stage").asInt]

            val vatItem = if (v.has("brewing-item") && !v.get("brewing-item").isJsonNull) {
                val idx = v.get("brewing-item").asInt
                BrewProduct.forOrdinalOrNull(idx)
            } else null

            if (fermentingVatMap[vatOrdinal] == null) {
                val brewingVat = BrewingVat.values()[vatOrdinal]
                val fermentingVat = FermentingVat(player, brewingVat, vatStuff, vatNextBrew, vatStage, vatItem)
                fermentingVatMap[vatOrdinal] = fermentingVat
            }
        }
    }

    fun getVat(brewingVat: BrewingVat, addVat: Boolean = true): FermentingVat {
        val now = System.currentTimeMillis()
        restoreSavedVats(now)
        val vat = fermentingVatMap[brewingVat.ordinal] ?: FermentingVat(player, brewingVat).also {
            if (addVat) fermentingVatMap[brewingVat.ordinal] = it
        }
        vat.syncPreparation()
        vat.advanceDue(now)
        return vat
    }

    /**
     * Restores saved vat displays and advances elapsed fermentation after player data is loaded.
     * Returns true when the pending restoration has been performed.
     */
    private fun restoreSavedVats(now: Long): Boolean {
        if (!restorePending) return false
        for (vat in fermentingVatMap.values) {
            if (!vat.isVatEmpty()) vat.updateVat()
        }
        restorePending = false
        advanceDueVats(now)
        return true
    }

    private fun advanceDueVats(now: Long) {
        val iterator = fermentingVatMap.values.iterator()
        while (iterator.hasNext()) {
            val vat = iterator.next()
            vat.syncPreparation()
            vat.advanceDue(now)
            if (vat.isVatEmpty() && vat.isBarrelEmpty()) iterator.remove()
        }
    }

    override fun run(entity: Entity): Boolean {
        player = entity as Player
        val now = System.currentTimeMillis()
        if (!restoreSavedVats(now)) advanceDueVats(now)
        return fermentingVatMap.isNotEmpty()
    }

    fun getVats(): MutableCollection<FermentingVat> {
        restoreSavedVats(System.currentTimeMillis())
        return fermentingVatMap.values
    }
}
