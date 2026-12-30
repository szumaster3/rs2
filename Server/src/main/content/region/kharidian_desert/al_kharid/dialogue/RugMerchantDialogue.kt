package content.region.kharidian_desert.al_kharid.dialogue

import content.data.GameAttributes
import content.data.Quests
import core.api.*
import core.game.container.impl.EquipmentContainer
import core.game.node.entity.combat.DeathTask
import core.game.dialogue.Dialogue
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.plugin.Initializable
import core.tools.colorize
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds
import shared.consts.Vars

/**
 * The dialogue plugin used for the rug merchant.
 * @author Vexia
 * @author Ported to Kotlin by oftheshire
 */
@Initializable
class RugMerchantDialogue(player: Player? = null) : Dialogue(player) {

    private lateinit var current: RugDestination
    private var destinations = emptyArray<RugDestination>()

    override fun open(vararg args: Any?): Boolean {
        npc = args.firstOrNull() as? NPC ?: return false
        current = RugDestination.forId(npc.id) ?: return false
        if (args.size >= 2) {
            sendDestinations()
        } else {
            player("Hello.")
        }
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        when (stage) {
            0 -> npc("Greetings, desert traveller. Do you require the services", "of Ali Morrisane's flying carpet fleet?").also { stage++ }
            1 -> options("Yes, please.", "No thanks.").also { stage++ }
            2 -> when (buttonId) {
                1 -> player("Yes, please.").also { stage = 10 }
                2 -> player("Actually, I've changed my mind.").also { stage = 20 }
            }
            8 -> options("Yes.", "No.").also { stage++ }
            9 -> when (buttonId) {
                1 -> player("Yes, please.").also { stage = 12 }
                2 -> end()
            }
            10 -> sendDestinations()
            11 -> destinations.getOrNull(buttonId - 1)?.let { buyTravel(it) }
            12 -> destinations.singleOrNull()?.let { buyTravel(it) }
            20 -> end()
        }
        return true
    }

    private fun sendDestinations() {
        destinations = getDestination(current.npcId)
        if (destinations.size == 1) {
            npc("Travel back to ${destinations[0].displayName}?")
            stage = 8
        } else {
            interpreter.sendOptions("Where do you wish to travel?", *destinations.map { it.displayName }.toTypedArray())
            stage = 11
        }
    }

    private fun buyTravel(destination: RugDestination) {
        val actualPrice = if (inEquipment(player, Items.RING_OF_CHAROS_4202) || inEquipment(player, Items.RING_OF_CHAROS_A_6465)) 100 else 200
        if (!inInventory(player, Items.COINS_995, actualPrice)) {
            npc("A travel on one of my rugs costs $actualPrice gold coins.")
            stage = 20
            return
        }
        end()
        when (destination) {
            RugDestination.UZER -> if (!hasRequirement(player, Quests.THE_GOLEM.questName)) return
            RugDestination.BEDABIN_CAMP -> if (!hasRequirement(player, Quests.THE_TOURIST_TRAP.questName)) return
            RugDestination.SOPHANEM -> if (!hasRequirement(player, Quests.ICTHLARINS_LITTLE_HELPER.questName)) return
            else -> Unit
        }
        if (player.equipment.get(EquipmentContainer.SLOT_WEAPON) != null) {
            sendMessage(player, colorize("%RYou must unequip all your weapons before you can fly on a carpet."))
            return
        }
        if (player.locks.isMovementLocked() || player.locks.isInteractionLocked()) return
        if (removeItem(player, Item(Items.COINS_995, actualPrice))) {
            destination.travel(current, player)
        }
    }

    override fun newInstance(player: Player?): Dialogue = RugMerchantDialogue(player)

    override fun getIds(): IntArray = RugDestination.values().map { it.npcId }.toIntArray()

    /**
     * A destination for a rug.
     */
    enum class RugDestination(val npcId: Int, val location: Location, val displayName: String, private vararg val locData: Location) {
        SHANTAY_PASS(NPCs.RUG_MERCHANT_2291, Location.create(3308, 3110, 0), "Shantay Pass"),
        BEDABIN_CAMP(NPCs.RUG_MERCHANT_2292, Location.create(3180, 3045, 0), "Bedabin Camp", Location.create(3305, 3107, 0), Location.create(3299, 3107, 0), Location.create(3285, 3088, 0), Location.create(3285, 3073, 0), Location.create(3268, 3073, 0), Location.create(3263, 3068, 0), Location.create(3246, 3068, 0), Location.create(3246, 3057, 0), Location.create(3232, 3057, 0), Location.create(3215, 3057, 0), Location.create(3200, 3057, 0), Location.create(3179, 3057, 0), Location.create(3179, 3047, 0), Location.create(3180, 3045, 0)),
        NORTH_POLLNIVNEACH(NPCs.RUG_MERCHANT_2294, Location.create(3349, 3003, 0), "North Pollnivneach", Location(3308, 3096, 0), Location(3308, 3079, 0), Location(3308, 3066, 0), Location(3311, 3057, 0), Location(3319, 3042, 0), Location(3332, 3033, 0), Location(3341, 3020, 0), Location(3350, 3009, 0), Location(3351, 3003, 0), Location(3349, 3003, 0)),
        UZER(NPCs.RUG_MERCHANT_2293, Location.create(3469, 3113, 0), "Uzer", Location.create(3308, 3105, 0), Location.create(3325, 3105, 0), Location.create(3332, 3105, 0), Location.create(3332, 3080, 0), Location.create(3341, 3080, 0), Location.create(3341, 3082, 0), Location.create(3358, 3082, 0), Location.create(3370, 3082, 0), Location.create(3382, 3082, 0), Location.create(3396, 3082, 0), Location.create(3432, 3082, 0), Location.create(3432, 3093, 0), Location.create(3440, 3093, 0), Location.create(3454, 3107, 0), Location.create(3469, 3107, 0), Location.create(3469, 3113, 0)),
        NARDAH(NPCs.RUG_MERCHANT_2296, Location.create(3401, 2916, 0), "Nardah", Location(3351, 2942, 0), Location(3350, 2936, 0), Location(3362, 2936, 0), Location(3380, 2928, 0), Location(3392, 2920, 0), Location(3397, 2916, 0), Location(3401, 2916, 0)),
        SOPHANEM(NPCs.RUG_MERCHANT_2298, Location.create(3285, 2813, 0), "Sophanem", Location.create(3351, 2934, 0), Location.create(3351, 2928, 0), Location.create(3351, 2919, 0), Location.create(3346, 2902, 0), Location.create(3339, 2884, 0), Location.create(3328, 2877, 0), Location.create(3328, 2862, 0), Location.create(3328, 2845, 0), Location.create(3318, 2838, 0), Location.create(3307, 2828, 0), Location.create(3292, 2817, 0), Location.create(3285, 2818, 0), Location.create(3285, 2813, 0)),
        SOUTH_POLLNIVNEACH(NPCs.RUG_MERCHANT_3020, Location.create(3351, 2942, 0), "South Pollnivneach");

        fun travel(current: RugDestination, player: Player) {
            val locs = if (this == SHANTAY_PASS || this == SOUTH_POLLNIVNEACH) {
                current.locData.reversed() + location
            } else {
                locData.toList()
            }
            val origin = Location.create(player.location)
            val previousImpactDeadline = player.impactHandler.disabledTicks
            val previousRandomLock = getAttribute(player, GameAttributes.RE_LOCK, false)
            player.lock()
            player.walkingQueue.reset()
            setVarp(player, Vars.VARP_MAGIC_CARPET_TRAVEL_STATE_499, 0)
            setAttribute(player, GameAttributes.RE_LOCK, true)
            player.impactHandler.disabledTicks = maxOf(previousImpactDeadline, GameWorld.ticks + MAX_TRAVEL_TICKS)
            player.equipment.replace(Item(Items.MAGIC_CARPET_5614), EquipmentContainer.SLOT_WEAPON)
            player.appearance.setRenderAnimation(MAGIC_CARPET_BAS)
            removeAllTabs(player)
            player.interfaceManager.setLogoutButtonHidden(true)
            playAudio(player, Sounds.CARPET_RISE_1196)
            playJingle(player, 132)

            val travel = object : Pulse(1, player) {
                private var count = 0
                private var boarding = 0
                private var index = 0
                private var arrived = false
                private var cleaned = false

                private fun walkTo(target: Location) {
                    player.walkingQueue.reset()
                    player.walkingQueue.addPath(target.x, target.y, false)
                }

                fun finishTravel(logout: Boolean = false) {
                    if (cleaned) return
                    cleaned = true
                    if (!arrived) {
                        player.walkingQueue.reset()
                        if (logout) {
                            player.location = origin
                        } else if (player.isPlaying && !DeathTask.isDead(player) && !player.isTeleporting && player.location.z == origin.z) {
                            teleport(player, origin)
                        }
                    }
                    if (player.equipment.get(EquipmentContainer.SLOT_WEAPON)?.id == Items.MAGIC_CARPET_5614) {
                        player.equipment.replace(null, EquipmentContainer.SLOT_WEAPON)
                    }
                    player.appearance.setAnimations()
                    refreshAppearance(player)
                    player.impactHandler.disabledTicks = previousImpactDeadline
                    if (previousRandomLock) setAttribute(player, GameAttributes.RE_LOCK, true)
                    else removeAttribute(player, GameAttributes.RE_LOCK)
                    player.unlock()
                    setVarp(player, Vars.VARP_MAGIC_CARPET_TRAVEL_STATE_499, 0)
                    if (!logout) clearLogoutListener(player, LOGOUT_KEY)
                    if (player.isPlaying && !logout) {
                        restoreTabs(player)
                        player.interfaceManager.setLogoutButtonHidden(false)
                        animate(player, -1, true)
                        if (arrived) {
                            playAudio(player, Sounds.CARPET_DESCEND_1195)
                            animate(player, Animations.MAGIC_CARPET_DISMOUNT_331, true)
                        }
                        player.interfaceManager.openDefaultTabs()
                    }
                }

                override fun pulse(): Boolean {
                    if (!player.isPlaying) return true
                    if (cleaned) {
                        if (arrived && !player.isTeleporting && player.location == location) player.moveStep()
                        return true
                    }
                    if (DeathTask.isDead(player) || player.isTeleporting || player.location.z != origin.z || ++count >= MAX_TRAVEL_TICKS) return true
                    when (boarding) {
                        0 -> {
                            player.faceLocation(current.location)
                            boarding++
                        }
                        1 -> {
                            walkTo(current.location)
                            boarding++
                        }
                        2 -> {
                            if (player.location != current.location) return !player.walkingQueue.hasSteps()
                            player.faceLocation(location)
                            boarding++
                        }
                        3 -> {
                            setVarp(player, Vars.VARP_MAGIC_CARPET_TRAVEL_STATE_499, 1)
                            boarding++
                        }
                        else -> {
                            if (index > 0 && player.location != locs[index - 1]) return !player.walkingQueue.hasSteps()
                            if (index == locs.size) {
                                arrived = true
                                finishTravel()
                                return false
                            }
                            walkTo(locs[index++])
                        }
                    }
                    return false
                }

                override fun stop() {
                    super.stop()
                    finishTravel(!player.isPlaying)
                }
            }
            registerLogoutListener(player, LOGOUT_KEY) { travel.finishTravel(true) }
            GameWorld.Pulser.submit(travel)
        }

        companion object {
            fun forId(id: Int): RugDestination? = values().firstOrNull { it.npcId == id }
        }
    }

    companion object {
        private const val MAGIC_CARPET_BAS = 191
        private const val MAX_TRAVEL_TICKS = 900
        private const val LOGOUT_KEY = "magic-carpet"

        fun getDestination(npcId: Int): Array<RugDestination> = when (npcId) {
            NPCs.RUG_MERCHANT_2291 -> arrayOf(RugDestination.UZER, RugDestination.BEDABIN_CAMP, RugDestination.NORTH_POLLNIVNEACH)
            NPCs.RUG_MERCHANT_2292, NPCs.RUG_MERCHANT_2293, NPCs.RUG_MERCHANT_2294 -> arrayOf(RugDestination.SHANTAY_PASS)
            NPCs.RUG_MERCHANT_3020 -> arrayOf(RugDestination.NARDAH, RugDestination.SOPHANEM)
            else -> arrayOf(RugDestination.SOUTH_POLLNIVNEACH)
        }
    }
}
