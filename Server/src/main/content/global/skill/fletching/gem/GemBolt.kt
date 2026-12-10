package content.global.skill.fletching.gem

import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Items

/**
 * Represents the gem bolt data.
 */
enum class GemBolt(val base: Int, val gem: Int, val tip: Int, val boltTipId: Int, val level: Int, val xp: Double, val animation: Animation) {
    OPAL(Items.BRONZE_BOLTS_877, Items.OPAL_1609, Items.OPAL_BOLT_TIPS_45, Items.OPAL_BOLTS_879, 11, 1.6, Animation(Animations.HUMAN_OPALCUTTING_890)),
    JADE(Items.BLURITE_BOLTS_9139, Items.JADE_1611, Items.JADE_BOLT_TIPS_9187, Items.JADE_BOLTS_9335, 26, 2.4, Animation(Animations.HUMAN_JADECUTTING_891)),
    PEARL(Items.IRON_BOLTS_9140, Items.OYSTER_PEARL_411, Items.PEARL_BOLT_TIPS_46, Items.PEARL_BOLTS_880, 41, 3.2, Animation(Animations.XBOWS_FLETCHING_PEARL_4470)),
    PEARLS(Items.IRON_BOLTS_9140, Items.OYSTER_PEARLS_413, Items.PEARL_BOLT_TIPS_46, Items.PEARL_BOLTS_880, 41, 3.2, Animation(Animations.XBOWS_FLETCHING_PEARL_4470)),
    RED_TOPAZ(Items.STEEL_BOLTS_9141, Items.RED_TOPAZ_1613, Items.TOPAZ_BOLT_TIPS_9188, Items.TOPAZ_BOLTS_9336, 48, 3.9, Animation(Animations.HUMAN_REDTOPAZCUTTING_892)),
    SAPPHIRE(Items.MITHRIL_BOLTS_9142, Items.SAPPHIRE_1607, Items.SAPPHIRE_BOLT_TIPS_9189, Items.SAPPHIRE_BOLTS_9337, 56, 4.7, Animation(Animations.HUMAN_SAPPHIRECUTTING_888)),
    EMERALD(Items.MITHRIL_BOLTS_9142, Items.EMERALD_1605, Items.EMERALD_BOLT_TIPS_9190, Items.EMERALD_BOLTS_9338, 58, 5.5, Animation(Animations.HUMAN_EMERALDCUTTING_889)),
    RUBY(Items.ADAMANT_BOLTS_9143, Items.RUBY_1603, Items.RUBY_BOLT_TIPS_9191, Items.RUBY_BOLTS_9339, 63, 6.3, Animation(Animations.HUMAN_RUBYCUTTING_887)),
    DIAMOND(Items.ADAMANT_BOLTS_9143, Items.DIAMOND_1601, Items.DIAMOND_BOLT_TIPS_9192, Items.DIAMOND_BOLTS_9340, 65, 7.0, Animation(Animations.HUMAN_DIAMONDCUTTING_886)),
    DRAGONSTONE(Items.RUNITE_BOLTS_9144, Items.DRAGONSTONE_1615, Items.DRAGON_BOLT_TIPS_9193, Items.DRAGON_BOLTS_9341, 71, 8.2, Animation(Animations.HUMAN_DRAGONSTONECUTTING_885)),
    ONYX(Items.RUNITE_BOLTS_9144, Items.ONYX_6573, Items.ONYX_BOLT_TIPS_9194, Items.ONYX_BOLTS_9342, 73, 9.4, Animation(Animations.HUMAN_ONYXCUTTING_2717));

    companion object {
        val values = enumValues<GemBolt>()
        val product = values.associateBy { it.base }
        val gemToBolt = values.associateBy { it.gem }

        private val byId = HashMap<Int, GemBolt>().apply {
            for (bolt in GemBolt.values()) {
                putIfAbsent(bolt.base, bolt)
                putIfAbsent(bolt.tip, bolt)
            }
        }

        @JvmStatic
        fun forId(id: Int): GemBolt? = byId[id]
    }
}

/**
 * Gems that can be cut and attached to bolts.
 */
internal val BOLT_GEM_IDS      = intArrayOf(
    Items.OYSTER_PEARL_411, Items.OYSTER_PEARLS_413, Items.OPAL_1609, Items.JADE_1611,
    Items.RED_TOPAZ_1613, Items.SAPPHIRE_1607, Items.EMERALD_1605, Items.RUBY_1603,
    Items.DIAMOND_1601, Items.DRAGONSTONE_1615, Items.ONYX_6573
)

/**
 * Bolt bases that can be gem-tipped.
 */
internal val GEM_BOLT_IDS      = GemBolt.values().map(GemBolt::base).toIntArray()

/**
 * Gem bolt tips.
 */
internal val GEM_BOLT_TIPS_IDS = GemBolt.values().map(GemBolt::tip).toIntArray()
