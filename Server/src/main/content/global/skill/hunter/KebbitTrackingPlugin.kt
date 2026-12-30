package content.global.skill.hunter

import core.cache.def.impl.SceneryDefinition
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery

/**
 * Common Kebbit East Hunter plugin.
 */
@Initializable
class CommonKebbitEast : HunterTracking() {

    init {
        trailLimit = 3
        attribute = "hunter:tracking:commontrail"
        indexAttribute = "hunter:tracking:commonIndex"
        rewards = arrayOf(
            Item(Items.COMMON_KEBBIT_FUR_10121),
            Item(Items.BONES_526),
            Item(Items.RAW_BEAST_MEAT_9986)
        )
        catchingKebbitAnimation = Animation(Animations.HUNTING_NOOSE_WOOD_5259)
        requiredLevel = 3
        experience = 36.0

        initialMap = hashMapOf(
            19439 to arrayListOf(
                TrailDefinition(2974, TrailType.LINKING, false, Location.create(2354, 3595, 0), Location.create(2360, 3602, 0)),
                TrailDefinition(2975, TrailType.LINKING, false, Location.create(2354, 3595, 0), Location.create(2355, 3601, 0)),
                TrailDefinition(2976, TrailType.LINKING, false, Location.create(2354, 3594, 0), Location.create(2349, 3604, 0))
            ),
            19440 to arrayListOf(
                TrailDefinition(2980, TrailType.LINKING, true, Location.create(2361, 3611, 0), Location.create(2360, 3602, 0)),
                TrailDefinition(2981, TrailType.LINKING, true, Location.create(2360, 3612, 0), Location.create(2357, 3607, 0))
            )
        )

        linkingTrails = arrayListOf(
            TrailDefinition(2982, TrailType.LINKING, false, Location.create(2357, 3607, 0), Location.create(2354, 3609, 0), Location.create(2355, 3608, 0)),
            TrailDefinition(2983, TrailType.LINKING, false, Location.create(2354, 3609, 0), Location.create(2349, 3604, 0), Location.create(2351, 3608, 0)),
            TrailDefinition(2977, TrailType.LINKING, false, Location.create(2360, 3602, 0), Location.create(2355, 3601, 0), Location.create(2358, 3599, 0)),
            TrailDefinition(2978, TrailType.LINKING, false, Location.create(2355, 3601, 0), Location.create(2349, 3604, 0), Location.create(2352, 3603, 0)),
            TrailDefinition(2979, TrailType.LINKING, false, Location.create(2360, 3602, 0), Location.create(2357, 3607, 0), Location.create(2358, 3603, 0))
        )
    }

    override fun newInstance(arg: Any?): Plugin<Any> {
        addExtraTrails()

        val inspectScenery = listOf(
            Scenery.PLANT_19356, Scenery.PLANT_19357, Scenery.PLANT_19358, Scenery.PLANT_19359, Scenery.PLANT_19360,
            Scenery.PLANT_19361, Scenery.PLANT_19362, Scenery.PLANT_19363, Scenery.PLANT_19364, Scenery.PLANT_19365,
            Scenery.PLANT_19372, Scenery.PLANT_19373, Scenery.PLANT_19374, Scenery.PLANT_19375, Scenery.PLANT_19376,
            Scenery.PLANT_19377, Scenery.PLANT_19378, Scenery.PLANT_19379, Scenery.PLANT_19380,
            Scenery.BURROW_19439, Scenery.BURROW_19440
        )

        inspectScenery.forEach { id -> SceneryDefinition.forId(id).handlers["option:inspect"] = this }

        val actionScenery = listOf(
            Scenery.BUSH_19428
        )

        actionScenery.forEach {
            val def = SceneryDefinition.forId(it)
            def.handlers["option:attack"] = this
            def.handlers["option:search"] = this
        }

        return this
    }
}

/**
 * Polar Kebbit Hunter plugin, configuring trails, rewards and interactions.
 */
@Initializable
class PolarKebbitHunting : HunterTracking() {

    init {
        catchingKebbitAnimation = Animation(Animations.HUNTING_NOOSE_POLAR_5256)
        trailLimit = 3
        attribute = "hunter:tracking:polartrail"
        indexAttribute = "hunter:tracking:polarindex"
        rewards = arrayOf(
            Item(Items.RAW_BEAST_MEAT_9986),
            Item(Items.POLAR_KEBBIT_FUR_10117),
            Item(Items.BONES_526)
        )
        tunnelEntrances = arrayOf(
            Location.create(2711, 3819, 1),
            Location.create(2714, 3821, 1),
            Location.create(2718, 3829, 1),
            Location.create(2721, 3827, 1),
            Location.create(2718, 3832, 1),
            Location.create(2715, 3820, 1)
        )
        initialMap = hashMapOf(
            19640 to arrayListOf(
                TrailDefinition(3061, TrailType.TUNNEL, false, Location.create(2712, 3831, 1), Location.create(2718, 3832, 1)),
                TrailDefinition(3060, TrailType.LINKING, true, Location.create(2712, 3831, 1), Location.create(2716, 3827, 1), Location.create(2713, 3827, 1)),
                TrailDefinition(3057, TrailType.LINKING, false, Location.create(2712, 3831, 1), Location.create(2708, 3819, 1), Location.create(2708, 3825, 1))
            ),
            19641 to arrayListOf(
                TrailDefinition(3053, TrailType.LINKING, true, Location.create(2718, 3820, 1), Location.create(2708, 3819, 1), Location.create(2712, 3815, 1)),
                TrailDefinition(3055, TrailType.TUNNEL, false, Location.create(2718, 3820, 1), Location.create(2715, 3820, 1)),
                TrailDefinition(3056, TrailType.TUNNEL, false, Location.create(2718, 3820, 1), Location.create(2721, 3827, 1))
            )
        )
        linkingTrails = arrayListOf(
            TrailDefinition(3058, TrailType.LINKING, true, Location.create(2714, 3821, 1), Location.create(2716, 3827, 1)),
            TrailDefinition(3059, TrailType.TUNNEL, true, Location.create(2716, 3827, 1), Location.create(2718, 3829, 1)),
            TrailDefinition(3054, TrailType.TUNNEL, false, Location.create(2708, 3819, 1), Location.create(2711, 3819, 1))
        )
        experience = 30.0
        requiredLevel = 1
    }

    override fun newInstance(arg: Any?): Plugin<Any> {
        addExtraTrails()

        val sceneryIds = listOf(
            Scenery.HOLE_19640, Scenery.HOLE_19641,
            Scenery.HOLLOW_LOG_36688, Scenery.HOLLOW_LOG_36689, Scenery.HOLLOW_LOG_36690,
            Scenery.TUNNEL_19419, Scenery.TUNNEL_19420, Scenery.TUNNEL_19421, Scenery.TUNNEL_19423, Scenery.TUNNEL_19424, Scenery.TUNNEL_19426,
            Scenery.SNOW_DRIFT_19435
        )

        sceneryIds.forEach { id ->
            val def = SceneryDefinition.forId(id)
            def.handlers["option:inspect"] = this
            def.handlers["option:search"] = this
            def.handlers["option:attack"] = this
        }

        return this
    }
}
