package content.global.skill.fletching.bolt

import shared.consts.Items

/**
 * Represents types of bolts.
 */
enum class Bolt(val unfinished: Int, val boltId: Int, val level: Int, val xp: Double) {
    BRONZE_BOLT(Items.BRONZE_BOLTS_UNF_9375, Items.BRONZE_BOLTS_877, 9, 0.5),
    BLURITE_BOLT(Items.BLURITE_BOLTS_UNF_9376, Items.BLURITE_BOLTS_9139, 24, 1.0),
    IRON_BOLT(Items.IRON_BOLTS_UNF_9377, Items.IRON_BOLTS_9140, 39, 1.5),
    SILVER_BOLT(Items.SILVER_BOLTS_UNF_9382, Items.SILVER_BOLTS_9145, 43, 2.5),
    STEEL_BOLT(Items.STEEL_BOLTS_UNF_9378, Items.STEEL_BOLTS_9141, 46, 3.5),
    MITHRIL_BOLT(Items.MITHRIL_BOLTS_UNF_9379, Items.MITHRIL_BOLTS_9142, 54, 5.0),
    BROAD_BOLT(Items.UNFINISHED_BROAD_BOLTS_13279, Items.BROAD_TIPPED_BOLTS_13280, 55, 3.0),
    ADAMANT_BOLT(Items.ADAMANT_BOLTS_UNF_9380, Items.ADAMANT_BOLTS_9143, 61, 7.0),
    RUNITE_BOLT(Items.RUNITE_BOLTS_UNF_9381, Items.RUNITE_BOLTS_9144, 69, 10.0),
    ;

    companion object {
        val product = enumValues<Bolt>().associateBy { it.unfinished }
    }
}

/**
 * Unfinished bolts.
 */
internal val UNF_BOLTS         = Bolt.values().map(Bolt::unfinished).toIntArray()
