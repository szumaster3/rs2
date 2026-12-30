package content.region.asgarnia.taverley.quest.witchs_house.npc

import core.api.setAttribute
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.game.world.map.RegionManager.getLocalPlayers
import core.plugin.Initializable

/**
 * Represents Witch's experiments NPCs.
 * @author Ethan Kyle Millard (March 25, 2020, 8:28 PM)
 */
@Initializable
class WitchExperimentNPC : AbstractNPC {

    var type: ExperimentType? = null
    private var commenced = false
    var p: Player? = null

    constructor() : super(0, null)

    internal constructor(id: Int, location: Location?, player: Player?) : super(id, location) {
        this.isWalks = true
        this.isRespawn = false
        this.type = ExperimentType.forId(id)
        p = player
    }

    override fun handleTickActions() {
        super.handleTickActions()
        val owner = p
        if (owner == null || !owner.isActive || !getLocalPlayers(this).contains(owner)) {
            clear()
            return
        }
        if (!commenced && !properties.combatPulse.isAttacking) {
            properties.combatPulse.attack(owner)
        }
    }

    override fun startDeath(killer: Entity) {
        if (commenced) return
        val owner = p
        val experiment = type
        if (killer == owner && owner != null && experiment != null) {
            commenced = true
            experiment.transform(this, owner)
            return
        }
        super.startDeath(killer)
    }

    override fun clear() {
        p?.removeAttribute("witchs-experiment:npc_spawned")
        super.clear()
    }

    override fun isAttackable(
        entity: Entity,
        style: CombatStyle,
        message: Boolean,
    ): Boolean = p == entity

    override fun canSelectTarget(target: Entity): Boolean {
        if (target is Player) {
            return target == this.p
        }
        return true
    }

    override fun construct(
        id: Int,
        location: Location,
        vararg objects: Any,
    ): AbstractNPC = WitchExperimentNPC(id, location, null)

    override fun getIds(): IntArray = intArrayOf(897, 898, 899, 900)

    fun setCommenced(commenced: Boolean) {
        this.commenced = commenced
    }

    enum class ExperimentType(
        val id: Int,
        vararg message: String,
    ) {
        FIRST(897, ""),
        SECOND(
            898,
            "The shapeshifter's body begins to deform!",
            "The shapeshifter turns into a spider!",
        ),
        THIRD(899, "The shapeshifter's body begins to twist!", "The shapeshifter turns into a bear!"),
        FOURTH(
            900,
            "The shapeshifter's body pulses!",
            "The shapeshifter turns into a wolf!",
        ),
        END(-1, ""), ;

        private val message: Array<String> = message as Array<String>

        /**
         * Transforms the new npc.
         */
        fun transform(
            npc: WitchExperimentNPC,
            player: Player,
        ) {
            val newType = next()
            npc.lock()
            npc.pulseManager.clear()
            npc.walkingQueue.reset()
            Pulser.submit(
                object : Pulse(1, npc, player) {
                    var counter: Int = 0

                    override fun pulse(): Boolean {
                        when (++counter) {
                            1 -> {
                                if (newType == END) {
                                    setAttribute(player, "/save:witchs_house:experiment_killed", true)
                                    player.sendMessage("You finally kill the shapeshifter once and for all.")
                                    npc.clear()
                                    return true
                                }
                                npc.animator.reset()
                                npc.type = newType
                                npc.transform(newType.id)
                                npc.fullRestore()
                                setAttribute(player, "/save:witchs_house:experiment_id", newType.id)
                                npc.impactHandler.disabledTicks = 1
                                npc.setCommenced(false)
                                npc.unlock()
                                npc.properties.combatPulse.attack(player)
                                newType.getMessage()?.forEach { player.sendMessage(it) }
                                return true
                            }
                        }
                        return false
                    }
                },
            )
        }

        fun next(): ExperimentType = experimentTypes[ordinal + 1]

        fun getMessage(): Array<String>? = message

        companion object {
            fun forId(id: Int): ExperimentType? {
                for (type in values()) {
                    if (type.id == id) {
                        return type
                    }
                }
                return null
            }

            private val experimentTypes = values()
        }
    }
}
