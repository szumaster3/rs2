package content.region.asgarnia.burthorpe.warriors_guild.plugin

import core.api.teleport
import core.api.clearLogoutListener
import core.api.registerLogoutListener
import core.api.removeAttribute
import core.api.setAttribute
import core.game.container.impl.EquipmentContainer
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueInterpreter
import core.game.global.action.DoorActionHandler.handleAutowalkDoor
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.GroundItemManager
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.game.global.action.DoorActionHandler.getSecondDoor
import core.game.world.map.zone.MapZone
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.ZoneBuilder
import core.game.world.map.zone.ZoneRestriction
import core.plugin.ClassScanner.definePlugin
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs

/**
 * @author Emperor (original CyclopesRoom)
 * @author Emperor (original CyclopesRoom.KamfreenaDial)
 */
@Initializable
class CyclopesRoomPlugin :
    MapZone("wg cyclopes", true, ZoneRestriction.RANDOM_EVENTS, ZoneRestriction.CANNON),
    Plugin<Any> {
    override fun leave(e: Entity, logout: Boolean): Boolean {
        if (e is Player) {
            leave(e)
            if (logout && inEnclosure(e.location)) {
                e.setLocation(Location.create(2846, 3540, 2))
            }
        }
        return super.leave(e, logout)
    }

    override fun death(e: Entity, killer: Entity): Boolean {
        if (killer is Player && e is NPC && (e.getId() == NPCs.WARGUILD_CYCLOPS2_4292 || e.getId() == NPCs.WARGUILD_CYCLOPS1_4291)) {
            val session = killer.getAttribute<CyclopesSession>(SESSION) ?: return false
            if (inEnclosure(killer.location) && RandomFunction.randomize(50) == 10) {
                GroundItemManager.create(Item(session.defender), e.getLocation(), killer)
            }
        }
        return false
    }

    override fun configure() {
        super.register(ZoneBorders(2838, 3534, 2876, 3556, 2))
    }

    override fun newInstance(arg: Any?): Plugin<Any> {
        ZoneBuilder.configure(this)
        definePlugin(KamfreenaCyclopsRoomDialogue())
        return this
    }

    override fun fireEvent(identifier: String, vararg args: Any): Any? = null

    private class KamfreenaCyclopsRoomDialogue : Dialogue {
        private var defenderId = 0

        constructor() : super()
        constructor(player: Player?) : super(player)

        override fun newInstance(player: Player?): Dialogue = KamfreenaCyclopsRoomDialogue(player)

        override fun open(vararg args: Any?): Boolean {
            defenderId = args[0] as Int
            if (defenderId == -1) {
                npc(NPCs.WARGUILD_KAMFREENA_4289, "Well, since you haven't shown me a defender to prove", "your prowess as a warrior,")
            } else {
                npc(NPCs.WARGUILD_KAMFREENA_4289, "Ahh I see that you have one of the defenders already!", "Well done.")
            }
            return true
        }

        override fun handle(interfaceId: Int, buttonId: Int): Boolean {
            when (stage) {
                0 -> {
                    setAttribute(player, SHOWN, defenderId)
                    if (defenderId == DEFENDERS.size - 1) {
                        npc(
                            NPCs.WARGUILD_KAMFREENA_4289,
                            "I'll release some cyclopes which might drop the same",
                            "rune defender for you as there isn't any higher! Have",
                            "fun in there.",
                        )
                    } else if (defenderId == -1) {
                        npc(
                            NPCs.WARGUILD_KAMFREENA_4289,
                            "I'll release some cyclopes which might drop bronze",
                            "defenders for you to start off with, unless you show me",
                            "another. Have fun in there.",
                        )
                    } else {
                        npc(
                            NPCs.WARGUILD_KAMFREENA_4289,
                            "I'll release some cyclopes which might drop the next",
                            "defender for you. Have fun in there.",
                        )
                    }
                    stage = 1
                }

                1 -> end()
            }
            return true
        }

        override fun getIds(): IntArray = intArrayOf(DialogueInterpreter.getDialogueKey("defender entry"))
    }

    companion object {
        private const val ENTRY_MINIMUM = 100
        private const val FEE = 10
        private const val SESSION = "wg:cyclopes-session"
        private const val SHOWN = "wg:shown-defender"
        internal val DEFENDERS = intArrayOf(
            Items.BRONZE_DEFENDER_8844, Items.IRON_DEFENDER_8845, Items.STEEL_DEFENDER_8846,
            Items.BLACK_DEFENDER_8847, Items.MITHRIL_DEFENDER_8848, Items.ADAMANT_DEFENDER_8849, Items.RUNE_DEFENDER_8850,
        )
        private val EXIT = Location.create(2846, 3540, 2)

        internal fun inEnclosure(loc: Location) = loc.z == 2 && loc.x in 2838..2876 &&
            loc.y in 3534..3556 && (loc.x >= 2847 || loc.y >= 3543)

        internal fun nextDefender(tier: Int) = DEFENDERS[(tier + 1).coerceIn(0, DEFENDERS.lastIndex)]

        internal fun useDoor(player: Player, door: Scenery): Boolean {
            // The animator room on the ground floor uses the same pair of doors.
            if (door.location.z != 2) {
                handleAutowalkDoor(player, door)
                return true
            }
            val entering = player.location.x < 2847
            if (entering && !player.inventory.contains(Items.WARRIOR_GUILD_TOKEN_8851, ENTRY_MINIMUM)) {
                player.dialogueInterpreter.sendItemMessage(
                    Item(Items.WARRIOR_GUILD_TOKEN_8851, ENTRY_MINIMUM),
                    "You need at least 100 Warrior Guild Tokens to enter", "the cyclopes enclosure.",
                )
                return true
            }
            val tier = getDefenderIndex(player)
            if (entering && player.getAttribute(SHOWN, -2) != tier) {
                player.dialogueInterpreter.open(DialogueInterpreter.getDialogueKey("defender entry"), tier)
                return true
            }
            val destination = Location.create(if (entering) 2847 else 2846, door.location.y, 2)
            val other = getSecondDoor(door)
            handleAutowalkDoor(player, door, destination, other, door.id, other?.id ?: -1) {
                if (entering) startSession(player, tier) else leave(player)
            }
            return true
        }

        internal fun showDefender(player: Player) {
            player.dialogueInterpreter.open(DialogueInterpreter.getDialogueKey("defender entry"), getDefenderIndex(player))
        }

        private fun getDefenderIndex(player: Player): Int {
            var index = -1
            for (i in DEFENDERS.indices.reversed()) {
                val id = DEFENDERS[i]
                if (player.equipment.getAsId(EquipmentContainer.SLOT_SHIELD) == id ||
                    player.inventory.contains(id, 1)
                ) {
                    index = i
                    break
                }
            }
            return index
        }

        private fun startSession(player: Player, tier: Int) {
            removeAttribute(player, SHOWN)
            if (!player.inventory.contains(Items.WARRIOR_GUILD_TOKEN_8851, ENTRY_MINIMUM) ||
                !player.inventory.remove(Item(Items.WARRIOR_GUILD_TOKEN_8851, FEE))) {
                teleport(player, EXIT)
                return
            }
            player.sendMessage("10 tokens are taken as you enter the room.")
            val session = CyclopesSession(player, nextDefender(tier))
            setAttribute(player, SESSION, session)
            Pulser.submit(session)
            registerLogoutListener(player, "cyclopes") { it.location = EXIT }
        }

        private fun leave(player: Player) {
            player.getAttribute<CyclopesSession>(SESSION)?.stop()
            removeAttribute(player, SESSION)
            removeAttribute(player, SHOWN)
            clearLogoutListener(player, "cyclopes")
        }
    }

    private class CyclopesSession(private val adventurer: Player, val defender: Int) : Pulse(100, adventurer) {
        override fun pulse(): Boolean {
            if (adventurer.getAttribute<CyclopesSession>(SESSION) !== this) return true
            if (!adventurer.isActive || !inEnclosure(adventurer.location)) {
                leave(adventurer)
                return true
            }
            val fee = Item(Items.WARRIOR_GUILD_TOKEN_8851, FEE)
            if (!adventurer.inventory.containsItem(fee) || !adventurer.inventory.remove(fee)) {
                leave(adventurer)
                adventurer.pulseManager.clear()
                teleport(adventurer, EXIT)
                adventurer.sendMessage("Kamfreena escorts you out. Please leave as soon as you run out of tokens.")
                return true
            }
            adventurer.sendMessage("10 of your tokens crumble away.")
            return false
        }
    }
}
