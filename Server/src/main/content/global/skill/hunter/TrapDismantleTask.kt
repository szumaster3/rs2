package content.global.skill.hunter

import core.api.lock
import core.api.playAudio
import core.api.sendMessage
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import shared.consts.Sounds
import core.game.world.GameWorld

/**
 * @author Vexia
 */
class TrapDismantleTask(player: Player, node: Scenery, wrapper: TrapWrapper) : SkillingTask<Scenery>(
    player, node,
    cycleTicks = (wrapper.type.settings.dismantleAnimation.definition.durationTicks + 1).coerceAtLeast(1),
    processDelay = wrapper.type.settings.dismantleAnimation.definition.durationTicks.coerceAtLeast(0),
    resetAnimation = true,
    interactionRange = null,
) {

    val wrapper: TrapWrapper = wrapper
    val trap: Traps = wrapper.type

    private var reserved = false
    private var busyUntil = 0
    private var previousExpiry = 0
    private var previousBusyUntil = 0
    private var reservedExpiry = 0
    private val instance: HunterManager = HunterManager.getInstance(player)

    override fun onStart() {
        val duration = trap.settings.dismantleAnimation.definition.durationTicks + 1
        previousExpiry = wrapper.ticks
        previousBusyUntil = wrapper.busyTicks
        reservedExpiry = maxOf(previousExpiry + duration, GameWorld.ticks + duration + 1)
        wrapper.ticks = reservedExpiry
        wrapper.busyTicks = duration + 1
        busyUntil = wrapper.busyTicks
        reserved = true
        when (trap) {
                Traps.BIRD_SNARE -> {
                    lock(player, 5)
                    playAudio(player, Sounds.HUNTING_DISMANTLE_2632, 50)
                }

                Traps.BOX_TRAP -> {
                    lock(player, 4)
                    playAudio(player, Sounds.HUNTING_DISMANTLE_2632, 50)
                }

                Traps.NET_TRAP -> {
                    lock(player, 5)
                    playAudio(player, Sounds.HUNTING_DISMANTLE_2632, 20)
                }

                Traps.RABBIT_SNARE, Traps.DEAD_FALL -> {
                    lock(player, 4)
                    playAudio(player, Sounds.HUNTING_DISMANTLE_2632, 80)
                }

                Traps.IMP_BOX -> {}
        }
    }

    override fun canContinue(): Boolean {
        if (!instance.isOwner(node) || instance.getWrapper(node) !== wrapper) {
            sendMessage(player, "This isn't your trap!")
            return false
        }
        val itemCount = wrapper.items.size + (if (wrapper.type.settings.isObjectTrap) 0 else 1)
        val difference = itemCount - player.inventory.freeSlots()
        if (player.inventory.freeSlots() < itemCount) {
            player.packetDispatch.sendMessage(
                "You don't have enough inventory space. You need " + difference + " more free slot" +
                        (if (difference > 1) "s" else "") +
                        ".",
            )
            return false
        }
        return true
    }

    override fun canStart(): Boolean = true

    override fun playAnimation() {
        player.animator.forceAnimation(trap.settings.dismantleAnimation)
    }

    override fun process(): Boolean {
        if (wrapper.type.settings.clear(wrapper, 1)) {
            instance.deregister(wrapper)
            if (wrapper.isCaught) {
                player.getSkills().addExperience(Skills.HUNTER, wrapper.reward.experience, true)
            }
            player.packetDispatch.sendMessage("You dismantle the trap.")
        }
        return true
    }

    override fun onStop(cancelled: Boolean) {
        if (reserved && wrapper.busyTicks == busyUntil) {
            wrapper.busyTicks = if (cancelled) (previousBusyUntil - GameWorld.ticks).coerceAtLeast(0) else 0
            if (cancelled && wrapper.ticks == reservedExpiry) wrapper.ticks = previousExpiry
        }
    }
}
