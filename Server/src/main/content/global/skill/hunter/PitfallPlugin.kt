package content.global.skill.hunter

import core.api.*
import core.game.event.ResourceProducedEvent
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.impl.Animator
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.tools.RandomFunction
import core.tools.ticksToCycles
import kotlin.math.ceil
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds

class PitfallPlugin : InteractionListener {
    override fun defineListeners() {

        setDest(IntType.SCENERY, PIT_SCENERY_IDS.toIntArray(), "trap", "jump", "dismantle") { player, node ->
            getBestJumpSpot(player.location, node as Scenery)
        }

        on(shared.consts.Scenery.PIT_19227, IntType.SCENERY, "trap") { player, node ->
            val pit = node as Scenery
            val definition = PitfallDefinition.pitVarps[pit.location] ?: return@on true
            if (getVarbit(player, definition.varbitId) != 0) return@on true
            val hunterLevel = getStatLevel(player, Skills.HUNTER)

            val required = PitfallDefinition.HUNTER_REQS.getValue(definition.beastId)
            if (hunterLevel < required) {
                sendMessage(player, "You need a Hunter level of $required to set a pitfall trap.")
                return@on true
            }

            val manager = HunterManager.getInstance(player)
            val maxTraps = manager.maximumTraps
            if (manager.traps.size + manager.pits.size >= maxTraps) {
                sendMessage(player, "You can't set up more than $maxTraps pitfall traps at your hunter level.")
                return@on true
            }

            if (!inInventory(player, KNIFE_ITEM_ID) || !removeItem(player, LOG_ITEM_ID)) {
                sendMessage(player, "You need some logs and a knife to set a pitfall trap.")
                return@on true
            }

            val reservation = HunterManager.PitReservation(pit.location)
            manager.pits[definition.varbitId] = reservation
            setPitState(player, pit.location, 1)
            playAudio(player, Sounds.HUNTING_PLACEBRANCHES_2639)

            submitWorldPulse(object : Pulse(201, player) {
                override fun pulse(): Boolean {
                    if (manager.pits[definition.varbitId] !== reservation) return true
                    manager.pits.remove(definition.varbitId)
                    setPitState(player, pit.location, 0)
                    sendMessage(player, "A pitfall trap has collapsed.")
                    return true
                }
            })
            return@on true
        }

        on(shared.consts.Scenery.SPIKED_PIT_19228, IntType.SCENERY, "jump") { player, node ->
            val pit = node as Scenery
            if (!isArmed(player, pit)) return@on true
            val src = player.location
            val dir = PitfallDefinition.pitJumpSpots(pit.location)?.get(src) ?: return@on true
            val dst = src.transform(dir, 3)

            val approach = ticksToCycles(ceil(player.location.getDistance(src)).toInt())
            val travel = ticksToCycles(ceil(src.getDistance(dst) / 1.6).toInt())
            forceMove(player, src, dst, approach, travel, dir, Animations.HUMAN_JUMP_HURDLE_1603)
            playAudio(player, Sounds.HUNTING_JUMP_2635)

            val target = getAttribute<Entity?>(player, "pitfall_npc", null)
            if (target != null && target.isActive && target.getAttribute("pitfall:owner", "") == player.username) {
                handlePitfallNpcJump(player, target, pit, src, dst, dir)
            }
            return@on true
        }

        on(shared.consts.Scenery.SPIKED_PIT_19228, IntType.SCENERY, "dismantle") { player, node ->
            if (isArmed(player, node as Scenery)) dismantlePit(player, node)
            return@on true
        }

        handleDismantlePit(shared.consts.Scenery.COLLAPSED_TRAP_19232, Items.LARUPIA_FUR_10095, Items.TATTY_LARUPIA_FUR_10093, "larupia", 180.0)
        handleDismantlePit(shared.consts.Scenery.COLLAPSED_TRAP_19231, Items.GRAAHK_FUR_10099, Items.TATTY_GRAAHK_FUR_10097, "graahk", 240.0)
        handleDismantlePit(shared.consts.Scenery.COLLAPSED_TRAP_19233, Items.KYATT_FUR_10103, Items.TATTY_KYATT_FUR_10101, "kyatt", 300.0)

        on(PitfallDefinition.BEAST_IDS, IntType.NPC, "tease") { player, node ->
            val npc = node as Entity
            val req = PitfallDefinition.HUNTER_REQS[npc.id] ?: return@on true

            if (getStatLevel(player, Skills.HUNTER) < req) {
                sendMessage(player, "You need a Hunter level of $req to hunt ${npc.name.lowercase()}s.")
                return@on true
            }
            if (!inInventory(player, TEASING_STICK_ITEM_ID) && !inEquipment(player, TEASING_STICK_ITEM_ID)) {
                sendMessage(player, "You need a teasing stick to hunt ${npc.name.lowercase()}s.")
                return@on true
            }

            npc.attack(player)
            playAudio(player, Sounds.HUNTING_TEASE_FELINE_2651)

            setAttribute(npc, "pitfall:owner", player.username)

            setAttribute(player, "pitfall_npc", npc)
            return@on true
        }
    }

    private fun isArmed(player: Player, pit: Scenery): Boolean {
        val def = PitfallDefinition.pitVarps[pit.location] ?: return false
        return HunterManager.getInstance(player).pits[def.varbitId]?.location == pit.location && getVarbit(player, def.varbitId) == 1
    }

    private fun getBestJumpSpot(src: Location, pit: Scenery): Location {
        val locs = PitfallDefinition.pitJumpSpots(pit.location)
        return locs?.keys?.minByOrNull { src.getDistance(it) } ?: pit.location
    }

    private fun handlePitfallNpcJump(player: Player, npc: Entity, pit: Scenery, src: Location, dst: Location, dir: Direction) {
        if (npc.location.getDistance(src) >= 3.0) return
        val definition = PitfallDefinition.pitVarps[pit.location] ?: return
        if (npc.id != definition.beastId) return

        val lastPit = npc.getAttribute<Location>("last_pit_loc")
        if (lastPit == pit.location) {
            sendMessage(player, "The ${npc.name.lowercase()} won't jump the same pit twice in a row.")
            return
        }

        val chance = RandomFunction.getSkillSuccessChance(50.0, 100.0, player.skills.getLevel(Skills.HUNTER) + getFamiliarBoost(player, Skills.HUNTER))
        if (RandomFunction.random(0.0, 100.0) < chance) {
            teleport(npc, pit.location)
            removeAttribute(npc, "last_pit_loc")
            playAudio(player, Sounds.HUNTING_PITFALL_COLLAPSE_2638, 0, 1, pit.location, 10)
            playAudio(player, Sounds.PANTHER_DEATH_667, 50, 1, pit.location, 10)
            npc.startDeath(null)
            removeAttribute(player, "pitfall_npc")
            removeAttribute(npc, "pitfall:owner")
            HunterManager.getInstance(player).pits.remove(definition.varbitId)
            setPitState(player, pit.location, 3)
        } else {
            val npcDest = dst.transform(dir, if (dir == Direction.SOUTH || dir == Direction.WEST) 1 else 0)
            teleport(npc, npcDest)
            animate(npc, Animation(Animations.HUNTER_BIGCAT_LEAP_PROJ1_5232, Animator.Priority.HIGH))
            playAudio(player, Sounds.HUNTING_BIGCAT_JUMP_2619, 0, 1, pit.location, 10)
            npc.attack(player)
            setAttribute(npc, "last_pit_loc", pit.location)
        }
    }

    private fun dismantlePit(player: Player, pit: Scenery) {
        playAudio(player, Sounds.HUNTING_TAKEBRANCHES_2649)
        val definition = PitfallDefinition.pitVarps[pit.location] ?: return
        HunterManager.getInstance(player).pits.remove(definition.varbitId)
        setPitState(player, pit.location, 0)
        sendMessage(player, "You dismantled the pitfall trap.")
    }

    private fun handleDismantlePit(pitId: Int, goodFur: Int, badFur: Int, name: String, xp: Double) {
        on(pitId, IntType.SCENERY, "dismantle") { player, node ->
            if (!lootCorpse(player, node as Scenery, xp, goodFur, badFur)) return@on true
            sendMessage(player, "You've caught a $name!")
            if (pitId == shared.consts.Scenery.COLLAPSED_TRAP_19231)
                finishDiaryTask(player, DiaryType.KARAMJA, 1, 13)

            return@on true
        }
    }

    private fun lootCorpse(player: Player, pit: Scenery, xp: Double, goodFur: Int, badFur: Int): Boolean {
        val definition = PitfallDefinition.pitVarps[pit.location] ?: return false
        if (getVarbit(player, definition.varbitId) != 3 || definition.caughtId != pit.id) return false
        if (freeSlots(player) < 2) {
            sendMessage(player, "You don't have enough inventory space. You need 2 more free slots.")
            return false
        }

        setPitState(player, pit.location, 0)
        rewardXP(player, Skills.HUNTER, xp)
        addItemOrDrop(player, Items.BIG_BONES_532)
        playAudio(player, Sounds.HUNTING_TAKEBRANCHES_2649)

        val chance = RandomFunction.getSkillSuccessChance(50.0, 100.0, getStatLevel(player, Skills.HUNTER))
        val furItem = if (RandomFunction.random(0.0, 100.0) < chance) goodFur else badFur
        addItemOrDrop(player, furItem)
        player.dispatch(ResourceProducedEvent(furItem, 1, pit))
        return true
    }

    private fun setPitState(player: Player, loc: Location, state: Int) {
        val pit = PitfallDefinition.pitVarps[loc] ?: return
        setVarbit(player, pit.varbitId, state)
    }

    companion object {
        private const val KNIFE_ITEM_ID = Items.KNIFE_946
        private const val TEASING_STICK_ITEM_ID = Items.TEASING_STICK_10029
        private const val LOG_ITEM_ID = Items.LOGS_1511
        private val PIT_SCENERY_IDS = listOf(
            shared.consts.Scenery.PIT_19227,
            shared.consts.Scenery.SPIKED_PIT_19228,
            shared.consts.Scenery.COLLAPSED_TRAP_19231,
            shared.consts.Scenery.COLLAPSED_TRAP_19232,
            shared.consts.Scenery.COLLAPSED_TRAP_19233,
        )

    }
}

/**
 * Defines the Pitfall traps for Hunter skill, including NPC IDs, requirements,
 * pit locations, varbits, jump spots, and helper methods for handling pitfalls.
 */
object PitfallDefinition {

    /**
     * NPC ids for Spined Larupia.
     */
    val LARUPIA_IDS = intArrayOf(NPCs.SPINED_LARUPIA_5104)

    /**
     * NPC ids for Horned Graahk.
     */
    val GRAAHK_IDS = intArrayOf(NPCs.HORNED_GRAAHK_5105)

    /**
     * NPC IDs for Sabre-Toothed Kyatt.
     */
    val KYATT_IDS = intArrayOf(NPCs.SABRE_TOOTHED_KYATT_5103)

    /**
     * Represents all beasts caught in pitfalls.
     */
    val BEAST_IDS = intArrayOf(*LARUPIA_IDS, *GRAAHK_IDS, *KYATT_IDS)

    /**
     * Required Hunter levels for each type of beast.
     */
    val HUNTER_REQS = mapOf(
        NPCs.SPINED_LARUPIA_5104 to 31,
        NPCs.HORNED_GRAAHK_5105 to 41,
        NPCs.SABRE_TOOTHED_KYATT_5103 to 55,
    )

    /**
     * Represents a single pit.
     *
     * @property varbitId the varbit id associated with the pit
     * @property horizontal whether the pit is horizontal (true) or vertical (false)
     */
    data class Pit(val varbitId: Int, val horizontal: Boolean) {
        val beastId = when (varbitId) {
            in 2958..2963 -> NPCs.SABRE_TOOTHED_KYATT_5103
            in 2964..2968 -> NPCs.SPINED_LARUPIA_5104
            in 2969..2973 -> NPCs.HORNED_GRAAHK_5105
            else -> error("Unknown pit varbit $varbitId")
        }
        val caughtId = when (beastId) {
            NPCs.SABRE_TOOTHED_KYATT_5103 -> shared.consts.Scenery.COLLAPSED_TRAP_19233
            NPCs.SPINED_LARUPIA_5104 -> shared.consts.Scenery.COLLAPSED_TRAP_19232
            else -> shared.consts.Scenery.COLLAPSED_TRAP_19231
        }
    }

    /**
     * Mapping of pit locations to their definitions.
     */
    val pitVarps = hashMapOf(
        Location.create(2565, 2888) to Pit(2967, true),
        Location.create(2573, 2885) to Pit(2968, false),
        Location.create(2556, 2893) to Pit(2964, false),
        Location.create(2552, 2904) to Pit(2966, true),
        Location.create(2543, 2908) to Pit(2965, false),
        Location.create(2538, 2899) to Pit(2966, true),
        Location.create(2700, 3795) to Pit(2958, true),
        Location.create(2700, 3785) to Pit(2959, false),
        Location.create(2706, 3789) to Pit(2960, false),
        Location.create(2730, 3791) to Pit(2961, true),
        Location.create(2737, 3784) to Pit(2962, true),
        Location.create(2730, 3780) to Pit(2963, false),
        Location.create(2766, 3010) to Pit(2969, false),
        Location.create(2762, 3005) to Pit(2970, false),
        Location.create(2771, 3004) to Pit(2971, true),
        Location.create(2777, 3001) to Pit(2972, false),
        Location.create(2784, 3001) to Pit(2973, true)
    )

    /**
     * Predefined jump spots near pits for easier navigation.
     *
     * The first map key is the pit location, and the inner map links surrounding
     * locations to the direction the player should jump.
     */
    val pitJumpSpots = hashMapOf(
        Location.create(2766, 3010) to hashMapOf(
            Location.create(2766, 3009) to Direction.NORTH,
            Location.create(2767, 3009) to Direction.NORTH,
            Location.create(2766, 3012) to Direction.SOUTH,
            Location.create(2767, 3012) to Direction.SOUTH
        ),
        Location.create(2762, 3005) to hashMapOf(
            Location.create(2762, 3004) to Direction.NORTH,
            Location.create(2763, 3004) to Direction.NORTH,
            Location.create(2762, 3007) to Direction.SOUTH,
            Location.create(2763, 3007) to Direction.SOUTH
        ),
        Location.create(2771, 3004) to hashMapOf(
            Location.create(2770, 3004) to Direction.EAST,
            Location.create(2770, 3005) to Direction.EAST,
            Location.create(2773, 3004) to Direction.WEST,
            Location.create(2773, 3005) to Direction.WEST
        ),
        Location.create(2777, 3001) to hashMapOf(
            Location.create(2777, 3000) to Direction.NORTH,
            Location.create(2778, 3000) to Direction.NORTH,
            Location.create(2777, 3003) to Direction.SOUTH,
            Location.create(2778, 3003) to Direction.SOUTH
        ),
        Location.create(2784, 3001) to hashMapOf(
            Location.create(2783, 3002) to Direction.EAST,
            Location.create(2783, 3001) to Direction.EAST,
            Location.create(2786, 3002) to Direction.WEST,
            Location.create(2786, 3001) to Direction.WEST
        )
    )

    /**
     * Returns possible jump spots for a given pit location.
     *
     * @param loc the pit location
     * @return a map of surrounding locations and the direction to jump,
     *         or null if the location is not a pit
     */
    fun pitJumpSpots(loc: Location): HashMap<Location, Direction>? {
        val pit = pitVarps[loc] ?: return null
        return if (pit.horizontal) {
            hashMapOf(
                loc.transform(-1, 0, 0) to Direction.EAST,
                loc.transform(-1, 1, 0) to Direction.EAST,
                loc.transform(2, 0, 0) to Direction.WEST,
                loc.transform(2, 1, 0) to Direction.WEST
            )
        } else {
            hashMapOf(
                loc.transform(0, -1, 0) to Direction.NORTH,
                loc.transform(1, -1, 0) to Direction.NORTH,
                loc.transform(0, 2, 0) to Direction.SOUTH,
                loc.transform(1, 2, 0) to Direction.SOUTH
            )
        }
    }
}

@Initializable
class PitfallNPC : AbstractNPC {

    constructor() : super(NPCs.HORNED_GRAAHK_5105, null, true)
    private constructor(id: Int, location: Location) : super(id, location)

    override fun construct(id: Int, location: Location, vararg objects: Any?): AbstractNPC = PitfallNPC(id, location)

    init {
        walkRadius = 22
    }

    override fun getIds(): IntArray = PitfallDefinition.BEAST_IDS

    override fun isAttackable(entity: Entity, style: CombatStyle, message: Boolean): Boolean = false

    override fun isIgnoreAttackRestrictions(victim: Entity): Boolean = victim is Player
}
