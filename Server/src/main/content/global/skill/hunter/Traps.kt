package content.global.skill.hunter

import content.data.Quests
import content.global.skill.hunter.NetTrapSetting.NetTrap
import core.api.getStatLevel
import core.api.hasRequirement
import core.api.inEquipment
import core.api.sendMessage
import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.world.GameWorld.settings
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Animations
import shared.consts.Items

/**
 * Enum representing all hunter traps in the game.
 *
 * Each trap type holds its configuration [TrapSetting] and associated trap nodes [TrapNode].
 * @author Vexia
 */
enum class Traps(@JvmField val settings: TrapSetting, vararg nodes: TrapNode) {

    BIRD_SNARE(
        TrapSetting(10006, intArrayOf(19175), intArrayOf(Items.TANSYMUM_12576), "lay", 19174, Animation.create(Animations.HUMAN_LAYTRAP_5208), Animation.create(Animations.HUMAN_HUNTING_DISMANTLE_NET_5207), 1),
        TrapNode(intArrayOf(5073), 1, 34.0, intArrayOf(19179, 19180), arrayOf(Item(Items.RED_FEATHER_10088, 8), Item(Items.RAW_BIRD_MEAT_9978), Item(Items.BONES_526))),
        TrapNode(intArrayOf(5075), 5, 48.0, intArrayOf(19183, 19184), arrayOf(Item(Items.YELLOW_FEATHER_10090, 8), Item(Items.RAW_BIRD_MEAT_9978), Item(Items.BONES_526))),
        TrapNode(intArrayOf(5076), 9, 61.0, intArrayOf(19185, 19186), arrayOf(Item(Items.ORANGE_FEATHER_10091, 8), Item(Items.RAW_BIRD_MEAT_9978), Item(Items.BONES_526))),
        TrapNode(intArrayOf(5074), 11, 64.7, intArrayOf(19181, 19182), arrayOf(Item(Items.BLUE_FEATHER_10089, 8), Item(Items.RAW_BIRD_MEAT_9978), Item(Items.BONES_526))),
        TrapNode(intArrayOf(5072), 19, 95.2, intArrayOf(19177, 19178), arrayOf(Item(Items.STRIPY_FEATHER_10087, 8), Item(Items.RAW_BIRD_MEAT_9978), Item(Items.BONES_526))),
        TrapNode(intArrayOf(7031), 39, 167.0, intArrayOf(28931, 28930), arrayOf(Item(Items.WIMPY_FEATHER_11525, 8), Item(Items.RAW_BIRD_MEAT_9978), Item(Items.BONES_526)), lure = HunterLure.TANSYMUM),
    ),

    BOX_TRAP(
        TrapSetting(10008, intArrayOf(19187), intArrayOf(Items.BANANA_1963, Items.LAVENDER_12572, Items.RAW_BEEF_2132, 1869, 9996, Items.PAPAYA_FRUIT_5972, Items.RAW_PAWYA_MEAT_12535), "lay", 19192, Animation.create(Animations.HUMAN_LAYTRAP_5208), Animation(Animations.HUMAN_HUNTING_DISMANTLE_NET_5207), 27),
        object : BoxTrapNode(intArrayOf(5081), 27, 115.2, arrayOf(Item(Items.FERRET_10092)), 1) {
            override fun canCatch(wrapper: TrapWrapper, npc: NPC): Boolean =
                super.canCatch(wrapper, npc) && hasRequirement(wrapper.player, Quests.EAGLES_PEAK.questName, false)
        },
        BoxTrapNode(intArrayOf(6917), 27, 100.0, arrayOf(Item(Items.BABY_GECKO_12488)), 10),
        BoxTrapNode(intArrayOf(7285), 27, 100.0, arrayOf(Item(Items.BABY_GECKO_12738)), 10),
        BoxTrapNode(intArrayOf(7286), 27, 100.0, arrayOf(Item(Items.BABY_GECKO_12739)), 10),
        BoxTrapNode(intArrayOf(7287), 27, 100.0, arrayOf(Item(Items.BABY_GECKO_12740)), 10),
        BoxTrapNode(intArrayOf(7288), 27, 100.0, arrayOf(Item(Items.BABY_GECKO_12741)), 10),
        BoxTrapNode(intArrayOf(6944), 27, 100.0, arrayOf(Item(Items.BABY_MONKEY_12496)), 95, Items.BANANA_1963),
        BoxTrapNode(intArrayOf(7228), 27, 100.0, arrayOf(Item(Items.BABY_MONKEY_12682)), 95, Items.BANANA_1963),
        BoxTrapNode(intArrayOf(7229), 27, 100.0, arrayOf(Item(Items.BABY_MONKEY_12684)), 95, Items.BANANA_1963),
        BoxTrapNode(intArrayOf(7230), 27, 100.0, arrayOf(Item(Items.BABY_MONKEY_12686)), 95, Items.BANANA_1963),
        BoxTrapNode(intArrayOf(7231), 27, 100.0, arrayOf(Item(Items.BABY_MONKEY_12688)), 95, Items.BANANA_1963),
        BoxTrapNode(intArrayOf(7232), 27, 100.0, arrayOf(Item(Items.BABY_MONKEY_12690)), 95, Items.BANANA_1963),
        BoxTrapNode(intArrayOf(7233), 27, 100.0, arrayOf(Item(Items.BABY_MONKEY_12692)), 95, Items.BANANA_1963),
        BoxTrapNode(intArrayOf(7234), 27, 100.0, arrayOf(Item(Items.BABY_MONKEY_12694)), 95, Items.BANANA_1963),
        BoxTrapNode(intArrayOf(7235), 27, 100.0, arrayOf(Item(Items.BABY_MONKEY_12696)), 95, Items.BANANA_1963),
        BoxTrapNode(intArrayOf(7236), 27, 100.0, arrayOf(Item(Items.BABY_MONKEY_12698)), 95, Items.BANANA_1963),
        TrapNode(intArrayOf(7021), 48, 205.0, intArrayOf(19188, 19189), arrayOf(Item(Items.BABY_PLATYPUS_12551)), summoningLevel = 10, lure = HunterLure.LAVENDER),
        TrapNode(intArrayOf(7022), 48, 205.0, intArrayOf(19188, 19189), arrayOf(Item(Items.BABY_PLATYPUS_12552)), summoningLevel = 10, lure = HunterLure.LAVENDER),
        TrapNode(intArrayOf(7023), 48, 205.0, intArrayOf(19188, 19189), arrayOf(Item(Items.BABY_PLATYPUS_12553)), summoningLevel = 10, lure = HunterLure.LAVENDER),
        BoxTrapNode(intArrayOf(5079), 53, 198.0, arrayOf(Item(Items.CHINCHOMPA_10033, 1)), 1),
        BoxTrapNode(intArrayOf(5428, 5430, 5449, 5450, 5451), 56, 150.0, arrayOf(Item(14832)), 1),
        BoxTrapNode(intArrayOf(5080), 63, 265.0, arrayOf(Item(Items.RED_CHINCHOMPA_10034, 1)), 1),
        BoxTrapNode(intArrayOf(7012), 66, 400.0, arrayOf(Item(Items.RAW_PAWYA_MEAT_12535), Item(Items.BONES_526)), 1, Items.PAPAYA_FRUIT_5972),
        object : BoxTrapNode(intArrayOf(7010, 7011), 77, 1100.0, arrayOf(Item(Items.GRENWALL_SPIKES_12539), Item(Items.BONES_526)), 1, Items.RAW_PAWYA_MEAT_12535) {
            override fun rollRewards() = arrayOf(
                Item(Items.GRENWALL_SPIKES_12539, RandomFunction.randomInclusive(18, 21)),
                Item(Items.BONES_526),
            )
        },
    ),

    RABBIT_SNARE(
        TrapSetting(10031, intArrayOf(19333), intArrayOf(), "lay", 19334, Animation.create(Animations.HUMAN_LAYTRAP_5208), Animation.create(Animations.HUMAN_HUNTING_DISMANTLE_NET_5207), 27),
        TrapNode(intArrayOf(), 27, 144.0, intArrayOf(19335, 19336), arrayOf(Item(Items.BONES_526), Item(Items.RAW_RABBIT_3226), Item(10134))),
    ),

    IMP_BOX(
        MagicBoxSetting(),
        TrapNode(intArrayOf(708, 709, 1531), 71, 450.0, intArrayOf(-1, 19226), arrayOf(Item(Items.IMP_IN_A_BOX_2_10027))),
    ),

    DEAD_FALL(
        DeadfallSetting(),
        TrapNode(intArrayOf(5089), 23, 128.0, intArrayOf(19213, 19214, 19218), arrayOf(Item(Items.KEBBIT_CLAWS_10113), Item(Items.BONES_526))),
        TrapNode(intArrayOf(5088), 33, 168.0, intArrayOf(19211, 19212, 19217), arrayOf(Item(Items.BARB_TAIL_HARPOON_10129), Item(Items.BONES_526))),
        TrapNode(intArrayOf(5086), 37, 204.0, intArrayOf(19207, 19208, 19215), arrayOf(Item(Items.KEBBIT_SPIKE_10105), Item(Items.BONES_526))),
        TrapNode(intArrayOf(7039), 44, 200.0, intArrayOf(28939, 28940, 28941), arrayOf(Item(Items.DISEASED_KEBBIT_FUR_12567), Item(Items.BONES_526)), lure = HunterLure.FEVER_GRASS),
        TrapNode(intArrayOf(5087), 51, 200.0, intArrayOf(19209, 19210, 19216), arrayOf(Item(Items.KEBBIT_TEETH_10109), Item(Items.BONES_526))),
    ),

    NET_TRAP(
        NetTrapSetting(),
        TrapNode(intArrayOf(5117), 29, 152.0, intArrayOf(), arrayOf(Item(Items.SWAMP_LIZARD_10149))),
        TrapNode(intArrayOf(5114), 47, 224.0, intArrayOf(), arrayOf(Item(Items.ORANGE_SALAMANDER_10146))),
        TrapNode(intArrayOf(6921), 29, 152.0, intArrayOf(), arrayOf(Item(Items.BABY_SQUIRREL_12490)), Items.NUTS_12130, 60),
        TrapNode(intArrayOf(7309), 29, 152.0, intArrayOf(), arrayOf(Item(Items.BABY_SQUIRREL_12754)), Items.NUTS_12130, 60),
        TrapNode(intArrayOf(7310), 29, 152.0, intArrayOf(), arrayOf(Item(Items.BABY_SQUIRREL_12756)), Items.NUTS_12130, 60),
        TrapNode(intArrayOf(7311), 29, 152.0, intArrayOf(), arrayOf(Item(Items.BABY_SQUIRREL_12758)), Items.NUTS_12130, 60),
        TrapNode(intArrayOf(7312), 29, 152.0, intArrayOf(), arrayOf(Item(Items.BABY_SQUIRREL_12760)), Items.NUTS_12130, 60),
        TrapNode(intArrayOf(5115), 59, 272.0, intArrayOf(), arrayOf(Item(Items.RED_SALAMANDER_10147))),
        TrapNode(intArrayOf(5116), 67, 304.0, intArrayOf(), arrayOf(Item(Items.BLACK_SALAMANDER_10148))),
    );

    /**
     * List of all hooks currently created for this trap instance
     */
    private val hooks: MutableList<TrapHook> = ArrayList(5)

    /**
     * Array of trap nodes associated with this trap
     */
    @JvmField
    val nodes: Array<out TrapNode> = nodes

    /**
     * Creates a trap in the world for the player.
     *
     * @param player the player creating the trap
     * @param node the node object representing the trap location
     */
    fun create(player: Player, node: Node) {
        TrapCreateTask(player, node, this).start()
    }

    /**
     * Dismantles a trap if the player is the owner.
     *
     * @param player the player dismantling the trap
     * @param scenery the scenery object representing the trap
     */
    fun dismantle(player: Player, scenery: Scenery) {
        val wrapper = HunterManager.getInstance(player).getWrapper(scenery)
        if (wrapper == null) {
            sendMessage(player, "This isn't your trap!")
            return
        }
        player.faceLocation(scenery.location)
        TrapDismantleTask(player, scenery, wrapper).start()
    }

    /**
     * Investigates a trap.
     *
     * @param player the player investigating
     * @param scenery the trap scenery
     */
    fun investigate(player: Player, scenery: Scenery) {
        settings.investigate(player, scenery)
    }

    /**
     * Attempts to catch an NPC using this trap.
     *
     * @param wrapper the trap wrapper
     * @param npc the NPC to catch
     */
    fun catchNpc(wrapper: TrapWrapper, npc: NPC) {
        val trapNode = forNpc(npc.id)
        if (trapNode == null || !trapNode.canCatch(wrapper, npc) || !settings.canCatch(wrapper, npc)) return
        settings.catchNpc(wrapper, trapNode, npc)
    }

    /**
     * Adds a hook to the trap.
     *
     * @param wrapper the trap wrapper
     * @return the created [TrapHook]
     */
    fun addHook(wrapper: TrapWrapper): TrapHook {
        val hook = settings.createHook(wrapper)
        hooks.add(hook)
        return hook
    }

    /**
     * Gets the trap node corresponding to the given NPC.
     *
     * @param id the NPC id to check
     * @return the associated [TrapNode] or null if none match
     */
    fun forNpc(id: Int): TrapNode? = nodes.firstOrNull { id in it.npcIds }

    /**
     * Gets the trap wrapper associated with a specific hook location.
     *
     * @param location the location of the hook
     * @return the [TrapWrapper] or null if none found
     */
    fun getByHook(location: Location): TrapWrapper? {
        for (hook in hooks) if (hook.isHooked(location)) return hook.wrapper
        return null
    }

    /**
     * @return list of all hooks currently active
     */
    fun getHooks(): List<TrapHook> = hooks

    fun removeHook(hook: TrapHook) = hooks.remove(hook)

    companion object {
        /**
         * Gets the trap associated with a world node.
         *
         * @param node the node to check
         * @return the [Traps] instance or null if none match
         */
        @JvmStatic
        fun forNode(node: Node): Traps? {
            for (trap in values()) {
                if (node.id in trap.settings.nodeIds) return trap
                if (node.id in trap.settings.objectIds) return trap
                for (n in trap.nodes) if (node.id in n.objectIds) return trap
                if (trap.settings.failId == node.id) return trap
                if (trap == NET_TRAP) {
                    for (net in NetTrap.values()) {
                        if (node.id == net.original || node.id == net.failed || node.id == net.net || node.id == net.bent || node.id == net.caught) return trap
                    }
                }
            }
            return null
        }

    }
}

/**
 * Represents a single trap node configuration.
 *
 * @property npcIds array of npc ids this trap node can catch
 * @property level required Hunter level to use this trap node
 * @property experience experience gained when catching an NPC
 * @property objectIds array of object ids representing this trap in the world (e.g., trap, trap fail)
 * @property rewards base rewards for a successful catch
 * @property bait required bait, or null when bait is optional
 * @property summoningLevel minimum Summoning level for pet catches
 * @property lure smouldering herb required for Oo'glog creatures
 * @author Vexia
 */
open class TrapNode(
    val npcIds: IntArray,
    @JvmField val level: Int,
    val experience: Double,
    val objectIds: IntArray,
    @JvmField val rewards: Array<Item>,
    private val bait: Int? = null,
    private val summoningLevel: Int = 1,
    private val lure: HunterLure? = null,
) {
    /**
     * Rolls the loot once when the trap catches its prey.
     */
    open fun rollRewards(): Array<Item> = rewards

    /**
     * Determines whether the given NPC can be caught by this trap node.
     *
     * @param wrapper the trap wrapper instance holding the trap state
     * @param npc the NPC to attempt to catch
     * @return true if the NPC can be caught, false otherwise
     */
    open fun canCatch(wrapper: TrapWrapper, npc: NPC): Boolean {
        val player = wrapper.player

        // NPC cannot be caught if the trap is busy, already caught, or failed
        if (wrapper.isCaught || wrapper.isBusy || wrapper.isFailed) {
            return false
        }

        if (bait != null && wrapper.baitId != bait) return false
        if (getStatLevel(player, Skills.SUMMONING) < summoningLevel) return false
        if (lure != null && (!inEquipment(player, lure.burning) ||
                !hasRequirement(player, Quests.AS_A_FIRST_RESORT.questName, false))) return false

        // Player must have required Hunter level and NPC must be visible
        return player.skills.getStaticLevel(Skills.HUNTER) >= level && !npc.isInvisible
    }

    /**
     * Gets the initial object id representing this trap node in the world.
     */
    val transformId: Int
        get() = objectIds[0]

    /**
     * Returns the occupied trap id after the capture animation.
     */
    val finalId: Int
        get() = objectIds[1]
}

/**
 * @author Vexia
 */
open class BoxTrapNode(
    npcIds: IntArray, level: Int, experience: Double, rewards: Array<Item>,
    summoningLevel: Int, bait: Int? = null,
) : TrapNode(npcIds, level, experience, intArrayOf(19188, 19189), rewards, bait, summoningLevel)

/**
 * Represents a hook for a trap that can catch NPCs at specific locations.
 *
 * @property wrapper the trap wrapper associated with this hook
 * @property locations possible locations where the trap can be triggered
 * @author Vexia
 */
class TrapHook(val wrapper: TrapWrapper, val locations: Array<Location>) {

    /**
     * Randomly determines a location where the trap succeeds based on chance.
     *
     * @return a random location from [locations] if the trap succeeds, null otherwise
     */
    val chanceLocation: Location?
        get() {
            val chance = wrapper.chanceRate
            val roll = RandomFunction.random(99)
            val successChance = (if (settings!!.isDevMode) 100.0 else 55.0) + chance
            if (successChance > roll) {
                return RandomFunction.getRandomElement(locations)
            }
            return null
        }

    /**
     * Checks if a given location is part of this trap hook.
     *
     * @param location the location to check
     * @return true if the location is in [locations], false otherwise
     */
    fun isHooked(location: Location): Boolean {
        for (l in locations) {
            if (l == location) {
                return true
            }
        }
        return false
    }
}
