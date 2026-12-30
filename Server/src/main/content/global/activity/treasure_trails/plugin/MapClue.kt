package content.global.activity.treasure_trails.plugin

import content.global.activity.treasure_trails.ClueLevel
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.plugin.Plugin
import shared.consts.Items
import shared.consts.Scenery

/**
 * Represents the emote clues.
 * @author Vexia
 */
class MapClue : MapClueScroll {

    /**
     * Instantiates a new Map clue plugin.
     */
    @JvmOverloads
    constructor(name: String? = null, clueId: Int = -1, level: ClueLevel? = null, interfaceId: Int = -1, location: Location? = null) : super(name, clueId, level, interfaceId, location, 0)

    /**
     * Instantiates a new Map clue plugin.
     *
     * @param name        the name
     * @param clueId      the clue id
     * @param level       the level
     * @param interfaceId the interface id
     * @param location    the location
     * @param object      the object
     * @param borders     the borders
     */
    constructor(name: String, clueId: Int, level: ClueLevel, interfaceId: Int, location: Location?, `object`: Int, vararg borders: ZoneBorders?) : super(name, clueId, level, interfaceId, location, `object`, *borders.filterNotNull().toTypedArray())

    @Throws(Throwable::class)
    override fun newInstance(arg: Any?): Plugin<Any> {
        register(MapClue("falador-statue", Items.CLUE_SCROLL_2790, ClueLevel.EASY, 337, Location.create(2970, 3415, 0)))
        register(MapClue("wilderness", Items.CLUE_SCROLL_2799, ClueLevel.HARD, 338, Location.create(3021, 3911, 0)))
        register(MapClue("legends-guild", Items.CLUE_SCROLL_2797, ClueLevel.HARD, 339, Location.create(2723, 3338, 0)))
        register(MapClue("miscellania-dig", Items.CLUE_SCROLL_2776, ClueLevel.MEDIUM, 340, Location.create(2536, 3865, 0)))
        register(MapClue("abandoned-mine", Items.CLUE_SCROLL_2803, ClueLevel.MEDIUM, 341, Location.create(3434, 3266, 0)))
        register(MapClue("khazard-altar", Items.CLUE_SCROLL_2793, ClueLevel.MEDIUM, 342, Location.create(2455, 3230, 0)))
        register(MapClue("light-house", Items.CLUE_SCROLL_2794, ClueLevel.MEDIUM, 343, Location.create(2578, 3597, 0)))
        register(MapClue("north-seers", Items.CLUE_SCROLL_2796, ClueLevel.MEDIUM, 344, Location.create(2666, 3562, 0)))
        register(MapClue("champion's-guild", Items.CLUE_SCROLL_2788, ClueLevel.EASY, 346, Location.create(3166, 3360, 0)))
        register(MapClue("varrock-mine", Items.CLUE_SCROLL_2792, ClueLevel.EASY, 347, Location.create(3289, 3373, 0)))
        register(MapClue("draynor", Items.CLUE_SCROLL_2801, ClueLevel.MEDIUM, 348, Location.create(3092, 3227, 0)))
        register(MapClue("ranging_guild", Items.CLUE_SCROLL_3526, ClueLevel.MEDIUM, 349, Location.create(2702, 3429, 0)))
        register(MapClue("varrock-lumberyard", Items.CLUE_SCROLL_3528, ClueLevel.HARD, 350, Location.create(3309, 3503, 0), Scenery.CRATE_2620, ZoneBorders(3308, 3502, 3310, 3504)))
        register(MapClue("falador-stone", Items.CLUE_SCROLL_2786, ClueLevel.EASY, 351, Location.create(3043, 3399, 0)))
        register(MapClue("crafting-guild-dig", Items.CLUE_SCROLL_2778, ClueLevel.MEDIUM, 352, Location.create(2906, 3294, 0)))
        register(MapClue("yanille", Items.CLUE_SCROLL_2783, ClueLevel.HARD, 353, Location.create(2616, 3077, 0)))
        register(MapClue("mcgrubber", Items.CLUE_SCROLL_2785, ClueLevel.EASY, 354, Location.create(2611, 3481, 0)))
        register(MapClue("mc-grubber-crate", Items.CLUE_SCROLL_2743, ClueLevel.MEDIUM, 355, Location.create(2658, 3488, 0), Scenery.CRATE_357, ZoneBorders(2657, 3487, 2660, 3489)))
        register(MapClue("wizard-tower-dig", Items.CLUE_SCROLL_2745, ClueLevel.EASY, 356, Location.create(3110, 3152, 0)))
        register(MapClue("west-ardy", Items.CLUE_SCROLL_2782, ClueLevel.HARD, 357, Location.create(2488, 3308, 0)))
        register(MapClue("goblin-crate", Items.CLUE_SCROLL_2774, ClueLevel.HARD, 358, Location.create(2457, 3182, 0), Scenery.CRATE_18506, ZoneBorders(2456, 3181, 2458, 3183)))
        register(MapClue("wildy-crate", Items.CLUE_SCROLL_2773, ClueLevel.HARD, 359, Location.create(3026, 3628, 0), Scenery.CRATE_354, ZoneBorders(3025, 3627, 3027, 3629)))
        register(MapClue("east-dig", Items.CLUE_SCROLL_2805, ClueLevel.EASY, 360, Location.create(2651, 3231, 0)))
        register(MapClue("ardy-crate", Items.CLUE_SCROLL_2747, ClueLevel.MEDIUM, 361, Location.create(2565, 3248, 0), Scenery.CRATE_354, ZoneBorders(2564, 3247, 2566, 3249)))
        register(MapClue("rimmington", Items.CLUE_SCROLL_2780, ClueLevel.MEDIUM, 362, Location.create(2924, 3209, 0)))
        return this
    }
}
