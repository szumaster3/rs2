package content.global.skill.hunter

import content.data.Quests
import core.api.*
import core.game.container.impl.EquipmentContainer
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.GameWorld
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.tools.RandomFunction
import core.tools.StringUtils
import kotlin.random.Random
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds

/**
 * Handles catching hunter NPCs using nets.
 * @author Vexia
 */
class ButterflyNetPlugin : InteractionListener {
    override fun defineListeners() {
        val ids = BNetTypes.values().flatMap { it.node.npcs.toList() }.toIntArray()
        on(ids, IntType.NPC, "catch") { player, node ->
            val npc = node.asNpc()
            val type = BNetTypes.forNpc(npc) ?: return@on false
            type.handle(player, npc)
            true
        }
    }
}

/**
 * Represents the Butterfly net types.
 * @author Bishop
 */
enum class BNetTypes(
    val node: BNetNode,
) {
    RUBY_HARVEST(
        BNetNode(
            intArrayOf(NPCs.BUTTERFLY_RUBY_5085),
            intArrayOf(15, 80, 75),
            doubleArrayOf(24.0, 300.0, 50.0),
            arrayOf(
                Graphics(shared.consts.Graphics.HUNTING_BUTTERFLY_OUT_JAR_4_913),
                Graphics(shared.consts.Graphics.HUNTING_BUTTERFLY_OUT_JAR_8_917),
            ),
            Item(Items.RUBY_HARVEST_10020),
        ),
    ),
    SAPPHIRE_GLACIALIS(
        BNetNode(
            intArrayOf(NPCs.BUTTERFLY_GLACIALIS_5084),
            intArrayOf(25, 85, 80),
            doubleArrayOf(34.0, 400.0, 70.0),
            arrayOf(
                Graphics(shared.consts.Graphics.HUNTING_BUTTERFLY_OUT_JAR_3_912),
                Graphics(shared.consts.Graphics.HUNTING_BUTTERFLY_OUT_JAR_7_916),
            ),
            Item(Items.SAPPHIRE_GLACIALIS_10018),
        ),
    ),
    SNOWY_KNIGHT(
        BNetNode(
            intArrayOf(NPCs.BUTTERFLY_SNOWY_5083),
            intArrayOf(35, 90, 85),
            doubleArrayOf(44.0, 500.0, 100.0),
            arrayOf(
                Graphics(shared.consts.Graphics.HUNTING_BUTTERFLY_OUT_JAR_2_911),
                Graphics(shared.consts.Graphics.HUNTING_BUTTERFLY_OUT_JAR_6_915),
            ),
            Item(Items.SNOWY_KNIGHT_10016),
        ),
    ),
    BLACK_WARLOCK(
        BNetNode(
            intArrayOf(NPCs.BUTTERFLY_WARLOCK_5082),
            intArrayOf(45, 95, 90),
            doubleArrayOf(54.0, 650.0, 125.0),
            arrayOf(
                Graphics(shared.consts.Graphics.HUNTING_BUTTERFLY_OUT_JAR_1_910),
                Graphics(shared.consts.Graphics.HUNTING_BUTTERFLY_OUT_JAR_5_914),
            ),
            Item(Items.BLACK_WARLOCK_10014),
        ),
    ),
    BABY_IMPLING(
        ImplingNode(
            intArrayOf(NPCs.II_IMPLING_TYPE_1_1028, NPCs.II_IMPLING_TYPE_1_MAZE_6055),
            17,
            20.0,
            18.0,
            Item(Items.BABY_IMPLING_JAR_11238),
        ),
    ),
    YOUNG_IMPLING(
        ImplingNode(
            intArrayOf(NPCs.II_IMPLING_TYPE_2_1029, NPCs.II_IMPLING_TYPE_2_MAZE_6056),
            22,
            22.0,
            20.0,
            Item(Items.YOUNG_IMPLING_JAR_11240),
        ),
    ),
    GOURMET_IMPLING(
        ImplingNode(
            intArrayOf(NPCs.II_IMPLING_TYPE_3_1030, NPCs.II_IMPLING_TYPE_3_MAZE_6057),
            28,
            24.0,
            22.0,
            Item(Items.GOURM_IMPLING_JAR_11242),
        ),
    ),
    EARTH_IMPLING(
        ImplingNode(
            intArrayOf(NPCs.II_IMPLING_TYPE_4_1031, NPCs.II_IMPLING_TYPE_4_MAZE_6058),
            36,
            27.0,
            25.0,
            Item(Items.EARTH_IMPLING_JAR_11244),
        ),
    ),
    ESSENCE_IMPLING(
        ImplingNode(
            intArrayOf(NPCs.II_IMPLING_TYPE_5_1032, NPCs.II_IMPLING_TYPE_5_MAZE_6059),
            42,
            29.0,
            27.0,
            Item(Items.ESS_IMPLING_JAR_11246),
        ),
    ),
    ECLECTIC_IMPLING(
        ImplingNode(
            intArrayOf(NPCs.II_IMPLING_TYPE_6_1033, NPCs.II_IMPLING_TYPE_6_MAZE_6060),
            50,
            32.0,
            30.0,
            Item(Items.ECLECTIC_IMPLING_JAR_11248),
        ),
    ),
    NATURE_IMPLING(
        ImplingNode(
            intArrayOf(NPCs.II_IMPLING_TYPE_7_1034, NPCs.II_IMPLING_TYPE_7_MAZE_6061),
            58,
            36.0,
            34.0,
            Item(Items.NATURE_IMPLING_JAR_11250),
        ),
    ),
    MAGPIE_IMPLING(
        ImplingNode(
            intArrayOf(NPCs.II_IMPLING_TYPE_8_1035, NPCs.II_IMPLING_TYPE_8_MAZE_6062),
            65,
            216.0,
            44.0,
            Item(Items.MAGPIE_IMPLING_JAR_11252),
            500,
        ),
    ),
    NINJA_IMPLING(
        ImplingNode(
            intArrayOf(NPCs.II_IMPLING_TYPE_9_6053, NPCs.II_IMPLING_TYPE_9_MAZE_6063),
            74,
            240.0,
            50.0,
            Item(Items.NINJA_IMPLING_JAR_11254),
            2000,
        ),
    ),
    PIRATE_IMPLING(
        ImplingNode(
            intArrayOf(NPCs.II_IMPLING_TYPE_11_7845, NPCs.II_IMPLING_TYPE_11_MAZE_7846),
            76,
            270.0,
            57.0,
            Item(Items.PIRATE_IMPLING_JAR_13337),
            2500,
        ),
        /*  Trouble brewing.
         */
    ),
    DRAGON_IMPLING(
        ImplingNode(
            intArrayOf(NPCs.II_IMPLING_TYPE_10_6054, NPCs.II_IMPLING_TYPE_10_MAZE_6064),
            83,
            300.0,
            65.0,
            Item(Items.DRAGON_IMPLING_JAR_11256),
            3000,
        ),
    ), ;

    fun handle(player: Player, npc: NPC) {
        BNetTask(player, npc, node).start()
    }

    companion object {
        private val types = values()
        private val implings = mutableListOf<ImplingNode>()

        /**
         * Returns the first [ImplingNode] matching the players inventory, or null.
         */
        @JvmStatic
        fun getImpling(player: Player): ImplingNode? =
            implings.firstOrNull { player.inventory.containsItem(it.reward) }

        /**
         * Returns the [BNetTypes] matching the given NPC, or null.
         */
        @JvmStatic
        fun forNpc(npc: NPC): BNetTypes? =
            types.firstOrNull { type -> type.node.npcs.contains(npc.id) }

        /**
         * Returns the [BNetNode] matching the given item, or null.
         */
        @JvmStatic
        fun forItem(item: Item): BNetNode? =
            types.firstOrNull { type -> type.node.reward.id == item.id }?.node

        /**
         * Returns all [ImplingNodes].
         */
        fun getImplings(): List<ImplingNode> = implings

        init {
            implings.addAll(types.mapNotNull { type -> type.node as? ImplingNode })
        }
    }
}

/**
 * Defines the net, jar and rewards for catching a butterfly or impling.
 * @author Vexia
 */
open class BNetNode(
    val npcs: IntArray,
    val levels: IntArray,
    val experiences: DoubleArray,
    val graphics: Array<Graphics>,
    val reward: Item,
) {
    val level get() = levels.first()
    open val jar = Item(Items.BUTTERFLY_JAR_10012)

    fun reward(player: Player): Boolean {
        val added = inventoryTransaction(player) {
            removeItem(jar.id) && addItem(reward.id)
        }
        if (added) player.skills.addExperience(Skills.HUNTER, getExperience(player), true)
        return added
    }

    open fun message(player: Player) {
        sendMessage(player, "You manage to catch the butterfly.")
    }

    fun hasJar(player: Player) = player.inventory.containsItem(jar)

    fun hasWeapon(player: Player): Boolean =
        player.equipment[EquipmentContainer.SLOT_WEAPON] != null && !hasNet(player)

    fun hasNet(player: Player): Boolean = when (player.equipment[EquipmentContainer.SLOT_WEAPON]?.id) {
        Items.BUTTERFLY_NET_10010, Items.MAGIC_BUTTERFLY_NET_11259 -> true
        else -> false
    }

    open fun getExperience(player: Player): Double = experiences.first()
}

/**
 * Represents an impling NPC node in the Hunter skill.
 * @author Vexia
 */
class ImplingNode(
    npcs: IntArray,
    level: Int,
    exp: Double,
    puroExp: Double,
    reward: Item,
    val respawnTime: Int = 16,
) : BNetNode(npcs, intArrayOf(level), doubleArrayOf(exp, puroExp), emptyArray(), reward) {
    override val jar = Item(Items.IMPLING_JAR_11260)

    override fun message(player: Player) {
        sendMessage(player, "You manage to catch the impling and squeeze it into a jar.")
    }

    override fun getExperience(player: Player): Double =
        if (player.zoneMonitor.isInZone("puro puro")) experiences[1] else super.getExperience(player)

    fun isBroken(player: Player): Boolean {
        val strength = (player.skills.getLevel(Skills.STRENGTH) * 2).coerceAtLeast(1)
        val roll = core.tools.RandomFunction.random(strength) + 1
        val ratio = roll.toDouble() / kotlin.random.Random.nextInt(1, level + 6)
        return Math.round(ratio * strength) < level
    }
}

/**
 * @author Vexia
 */
class BNetTask(player: Player, node: NPC, private val type: BNetNode) : SkillingTask<NPC>(player, node, cycleTicks = 2, processDelay = 1, interactionRange = 1) {

    private var success = false
    private var attempted = false
    private var began = false

    override fun canContinue(): Boolean {
        if (getStatLevel(player, Skills.HUNTER) < type.level) {
            sendMessage(player, "You need a Hunter level of at least " + type.level + " in order to do that.")
            return false
        }
        if (!hasRequirement(player, Quests.ROCKING_OUT.questName, false) &&
            (node!!.asNpc().id == NPCs.II_IMPLING_TYPE_11_7845 || node.asNpc().id == NPCs.II_IMPLING_TYPE_11_MAZE_7846)
        ) {
            sendMessage(player, "You can't catch pirate implings until you have completed Rocking Out.")
            return false
        }
        if (type.hasWeapon(player)) {
            sendMessage(player, "Your hands need to be free.")
            return false
        } else if (!type.hasNet(player)) {
            sendMessage(player, "You need to be wielding a butterfly net to catch " + (if (type is ImplingNode) "implings" else "butterflies") + ".")
            return false
        } else if (!type.hasJar(player)) {
            sendMessage(player, "You need to have a" + (if (StringUtils.isPlusN(type.jar.name)) "n" else "") + " " + type.jar.name.lowercase() + ".",)
            return false
        }
        return !node!!.isInvisible && !DeathTask.isDead(node)
    }

    override fun canStart(): Boolean = true

    override fun playAnimation() {
        animate(player, netAnimation)
        playAudio(player, Sounds.HUNTING_BUTTERFLYNET_2623)
    }

    override fun process(): Boolean {
        attempted = true
        if (node!!.isInvisible || DeathTask.isDead(node)) {
            return true
        }
        if (node.getAttribute("dead", 0) > GameWorld.ticks) {
            sendMessage(player, "Ooops! It's gone.")
            return true
        }
        success = isSuccessful
        if (success) {
            if (!type.reward(player)) {
                success = false
                return true
            }
            node.setAttribute("dead", GameWorld.ticks + 10)
            node.finalizeDeath(player)
        } else {
            node.moveStep()
        }
        return true
    }

    override fun onStart() {
        began = true
        node!!.setAttribute("looting", GameWorld.ticks + (netAnimation.definition.durationTicks + 1))
        player.lock(netAnimation.definition.durationTicks)
    }

    override fun onStop(cancelled: Boolean) {
        if (began && attempted && !cancelled && success) type.message(player)
    }

    private val isSuccessful: Boolean
        get() {
            var huntingLevel = player.getSkills().getLevel(Skills.HUNTER) + getFamiliarBoost(player, Skills.HUNTER)
            val level = type.level
            if (type.hasNet(player)) {
                val net = player.equipment[EquipmentContainer.SLOT_WEAPON]
                if (net != null && net.id == Items.MAGIC_BUTTERFLY_NET_11259) {
                    huntingLevel += 5
                }
            } else {
                huntingLevel = (huntingLevel * 0.5).toInt()
            }
            val currentLevel = RandomFunction.random(huntingLevel) + 1
            val ratio = currentLevel.toDouble() / (Random.nextInt(level + 5) + 1)
            return Math.round(ratio * huntingLevel) >= level
        }

    private val netAnimation = if (player.equipment[EquipmentContainer.SLOT_WEAPON]?.id == Items.MAGIC_BUTTERFLY_NET_11259) {
        Animation(Animations.II_HUMAN_NET_THROW_6605)
    } else {
        Animation(Animations.II_HUMAN_NET_THROW_OLDNET_6606)
    }
}
