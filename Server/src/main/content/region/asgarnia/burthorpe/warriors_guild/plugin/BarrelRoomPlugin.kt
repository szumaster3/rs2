package content.region.asgarnia.burthorpe.warriors_guild.plugin

import core.api.playAudio
import core.api.getVarp
import core.api.setAttribute
import core.game.node.entity.skill.Skills
import core.api.setVarp
import core.cache.def.impl.SceneryDefinition
import core.game.container.impl.EquipmentContainer
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.Entity
import core.game.node.entity.combat.ImpactHandler.HitsplatType
import core.game.node.entity.lock.Lock
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.zone.MapZone
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneBuilder
import core.game.world.repository.Repository
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.ClassScanner
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.RandomFunction
import shared.consts.NPCs
import shared.consts.Sounds
import shared.consts.Animations
import shared.consts.Vars

/**
 * Handles the Barrel room.
 * @author Emperor
 */
@Initializable
class BarrelRoomPlugin : MapZone("wg barrel", true), Plugin<Any> {

    override fun configure() {
        super.register(ZoneBorders(2861, 3536, 2877, 3543, 1))
    }

    @Throws(Throwable::class)
    override fun newInstance(arg: Any?): Plugin<Any> {
        ZoneBuilder.configure(this)
        pulse.stop()

        ClassScanner.definePlugin(object : OptionHandler() {
            @Throws(Throwable::class)
            override fun newInstance(arg: Any?): Plugin<Any> {
                SceneryDefinition.forId(15668).handlers["option:pick-up"] = this
                return this
            }

            override fun handle(player: Player, node: Node, option: String): Boolean {
                if (player.settings.runEnergy < 5) {
                    player.dialogueInterpreter.sendDialogue("You're too exhausted to continue. Take a break.")
                    return true
                }

                val helmId = player.equipment.getAsId(EquipmentContainer.SLOT_HAT)
                val currentBarrel = player.getAttribute("barrel_count", 0)

                if (player.equipment.get(EquipmentContainer.SLOT_WEAPON) != null ||
                    player.equipment.get(EquipmentContainer.SLOT_SHIELD) != null ||
                    player.equipment.get(EquipmentContainer.SLOT_HANDS) != null ||
                    helmId != currentBarrel
                ) {
                    player.dialogueInterpreter.sendDialogue("To balance kegs you will need your head and hands free!")
                    return true
                }

                val barrel = node as Scenery
                val count = if (currentBarrel == 0) 0 else currentBarrel - 8859
                val mask = getVarp(player, Vars.VARP_WARRIORS_GUILD_BARREL_ROOM_STATE_793)
                val bit = kegBit(barrel.location.x, barrel.location.y)
                if (count !in 0..4 || bit == 0 || mask and bit != 0) return true
                val barrelId = 8860 + count
                player.lock(5)
                player.animate(Animation.create(Animations.BALANCE_PICKUP_4180))
                GameWorld.Pulser.submit(object : Pulse(3, player) {
                    override fun pulse(): Boolean {
                        if (player.location.z != 1 || player.location.x !in 2861..2877 || player.location.y !in 3536..3543 ||
                            player.equipment.getAsId(EquipmentContainer.SLOT_HAT) != currentBarrel ||
                            getVarp(player, Vars.VARP_WARRIORS_GUILD_BARREL_ROOM_STATE_793) != mask) return true
                        val lock = Lock("You're too busy balancing barrels to do that!")
                        lock.lock(120)
                        player.locks.equipmentLock = lock
                        player.sendMessage("You pick up the keg and balance it on your head carefully.")
                        Repository.findNPC(NPCs.JIMMY_4298)?.sendChat(
                            if (count == 4) "Wow! That equalsh my record!"
                            else "Ya got no chance o' beatin' me ${player.name}!"
                        )
                        player.equipment.replace(Item(barrelId), EquipmentContainer.SLOT_HAT)
                        player.appearance.setRenderAnimation(442)

                        player.setAttribute("barrel_count", barrelId)
                        setVarp(player, Vars.VARP_WARRIORS_GUILD_BARREL_ROOM_STATE_793, mask or bit)
                        setAttribute(player, "/save:wg:keg-tokens", player.getAttribute("wg:keg-tokens", 0) + 2)
                        if (RandomFunction.randomize(5) == 0) player.skills.addExperience(Skills.STRENGTH, count + 1.0)

                        if (!players.contains(player)) {
                            player.walkingQueue.isRunDisabled = true
                            players.add(player)

                            if (!pulse.isRunning) {
                                pulse.restart()
                                pulse.start()
                                GameWorld.Pulser.submit(pulse)
                            }
                        }
                        return true
                    }
                })
                return true
            }
        })
        return this
    }

    override fun fireEvent(identifier: String, vararg args: Any?): Any? = null

    override fun leave(e: Entity, logout: Boolean): Boolean {
        if (e is Player && e.getAttribute("barrel_count", 0) > 0) {
            players.remove(e)
            removeBarrels(e)
        }
        return super.leave(e, logout)
    }

    companion object {
        // Cache 578 maps each keg to one bit of varp 793 (varbits 2252..2256).
        internal fun kegBit(x: Int, y: Int): Int = when (x to y) {
            2870 to 3542 -> 1
            2867 to 3536 -> 2
            2871 to 3536 -> 4
            2877 to 3540 -> 8
            2866 to 3539 -> 16
            else -> 0
        }

        /**
         * Barrel sound effects.
         */
        private fun getBarrelAudio(barrels: Int): Int {
            return when (barrels) {
                0,1 -> Sounds.WARGUILD_DROP_BARRELS_1920
                2 -> Sounds.WARGUILD_DROP_BARRELS_1_1921
                3 -> Sounds.WARGUILD_DROP_BARRELS_2_1922
                else -> Sounds.WARGUILD_DROP_BARRELS_1920
            }
        }

        /**
         * The players list.
         */
        private val players: MutableList<Player> = mutableListOf()

        /**
         * The pulse.
         */
        private val pulse: Pulse = object : Pulse(5) {
            override fun pulse(): Boolean {
                if (players.isEmpty()) {
                    return true
                }
                val it = players.iterator()
                while (it.hasNext()) {
                    val player = it.next()
                    player.settings.updateRunEnergy(5.0)

                    if (player.locks.isMovementLocked()) continue

                    val barrels = player.getAttribute("barrel_count", 8860) - 8859
                    val chance = (player.settings.runEnergy - (5 * barrels)).toInt()

                    if (RandomFunction.randomize(100) > chance) {
                        removeBarrels(player)
                        player.sendChat("Ouch!")
                        player.packetDispatch.sendMessage("Some of the barrels hit you on their way to the floor.")
                        player.impactHandler.manualHit(player, 1 + RandomFunction.randomize(minOf(4, barrels)), HitsplatType.NORMAL)
                        player.visualize(Animation.create(Animations.WARGUILD_PARRY_DEFEND_4177), Graphics.create(689 - barrels))
                        playAudio(player, getBarrelAudio(barrels))
                        it.remove()
                        continue
                    }
                }
                return false
            }
        }

        /**
         * Removes the barrels from the player's head.
         * @param player The player.
         */
        private fun removeBarrels(player: Player) {
            player.locks.equipmentLock?.unlock()
            player.removeAttribute("barrel_count")
            player.walkingQueue.isRunDisabled = false
            player.equipment.replace(null, EquipmentContainer.SLOT_HAT)

            player.appearance.setAnimations(null)
            setVarp(player, Vars.VARP_WARRIORS_GUILD_BARREL_ROOM_STATE_793, 0)
        }
    }
}
