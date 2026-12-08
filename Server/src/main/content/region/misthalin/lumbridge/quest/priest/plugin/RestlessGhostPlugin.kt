package content.region.misthalin.lumbridge.quest.priest.plugin

import content.data.Quests

import content.region.misthalin.lumbridge.quest.priest.cutscene.RestlessGhostCutscene
import content.region.misthalin.lumbridge.quest.priest.npc.RestlessGhostNPC
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import shared.consts.*

/**
 * @author 'Vexia
 * @author 'Vexia (original RestlessGhostPlugin.RestlessGhostNPC)
 */
class RestlessGhostPlugin : InteractionListener {
    override fun defineListeners() {

        /*
         * Handles interaction with coffin.
         */

        on(COFFIN_IDS, IntType.SCENERY, "open", "close", "search") { player, node ->
            val option = getUsedOption(player)
            val obj = node.asScenery()

            if (GHOST == null) {
                GHOST = RestlessGhostNPC(NPCs.GHOSTX_457, Location.create(3250, 3195, 0))
                GHOST!!.init()
                GHOST!!.isInvisible = true
            }

            when (option) {
                "open", "close" -> toggleCoffin(player, obj)
                "search" ->
                    when (node.id) {
                        Scenery.COFFIN_2145 -> toggleCoffin(player, obj)
                        Scenery.COFFIN_15052 ->
                            sendMessage(
                                player,
                                "You search the coffin and find some human remains.",
                            )

                        Scenery.COFFIN_15053 -> sendDialogue(player, "There's a nice and complete skeleton in here!")
                        Scenery.ALTAR_15050 -> searchAltar(player, obj)
                        Scenery.ALTAR_15051 -> {
                            if (!isQuestComplete(player, Quests.THE_RESTLESS_GHOST.questName) &&
                                !inBank(player, Items.MUDDY_SKULL_553) &&
                                !inInventory(player, Items.MUDDY_SKULL_553)
                            ) {
                                sendMessage(player, "You find another skull.")
                                addItem(player, Items.MUDDY_SKULL_553)
                            }
                            setQuestStageNonmonotonic(player, 27, 40)
                        }
                    }
            }
            return@on true
        }

        /*
         * Handles using skull on restless ghost.
         */

        onUseWith(IntType.NPC, Items.MUDDY_SKULL_553, NPCs.GHOSTX_457) { player, _, _ ->
            sendDialogue(player, "I can't give it to him. It goes right through him.")
            return@onUseWith true
        }

        /*
         * Handles using skull on coffin.
         */

        onUseWith(IntType.SCENERY, Items.MUDDY_SKULL_553, *COFFIN_IDS) { player, _, with ->
            val coffin = with.asScenery().id
            if (coffin == Scenery.COFFIN_2145) {
                sendDialogue(player, "Maybe I should open it first.")
                return@onUseWith true
            }

            if (isQuestComplete(player, Quests.THE_RESTLESS_GHOST.questName)) {
                sendMessage(player, "You have already put the skull in the coffin.")
                return@onUseWith true
            }

            if (removeItem(player, Item(Items.MUDDY_SKULL_553, 1))) {
                setVarbit(player, Vars.VARBIT_RESTLESS_GHOST_PUT_SKULL_2129, 1, true)
                animate(player, Animations.HUMAN_LOCKEDCHEST_537)
                playAudio(player, Sounds.RG_PLACE_SKULL_1744)
                sendMessage(player, "You put the skull in the coffin.")
                RestlessGhostCutscene(player).start(true)
            }
            return@onUseWith true
        }
    }

    /**
     * Handles interaction with coffin.
     */
    private fun toggleCoffin(player: Player, n: Node) {
        val coffin = n.asScenery()
        val closedCoffin = n.id == Scenery.COFFIN_2145

        lock(player, 2)

        animate(
            entity = player,
            anim =
                if (closedCoffin) {
                    Animation(Animations.HUMAN_OPENCHEST_536)
                } else {
                    Animation(Animations.HUMAN_CLOSECHEST_535)
                },
        )

        if (closedCoffin) {
            playAudio(player, Sounds.COFFIN_CLOSE_53)
        } else {
            playAudio(player, Sounds.OPEN_HEAVY_54)
        }

        replaceScenery(
            toReplace = coffin,
            with = if (closedCoffin) Scenery.COFFIN_15061 else Scenery.COFFIN_2145,
            forTicks = -1,
        )

        sendMessage(
            player = player,
            message = "You " + (if (closedCoffin) "open" else "close") + " the coffin.",
        )

        if (coffin.id == Scenery.COFFIN_2145 && !isQuestComplete(player, Quests.THE_RESTLESS_GHOST.questName)) {
            playAudio(player, Sounds.RG_GHOST_APPROACH_1743, 1)
            if (GHOST!!.isInvisible) {
                val destination = Location.create(3250, 3192, 0)
                spawnProjectile(
                    source = destination,
                    dest = destination.transform(0, 3, 0),
                    projectile = Graphics.RESTLESS_GHOST_TRAVEL_668,
                    startHeight = 30,
                    endHeight = 42,
                    delay = 0,
                    speed = 30,
                    angle = 0,
                )
            }
            sendGhost()
        }
    }

    /**
     * Handles searching an altar for skull
     * and triggers [spawnSkeleton].
     */
    private fun searchAltar(player: Player, n: Node) {
        if (getQuestStage(player, Quests.THE_RESTLESS_GHOST.questName) != 30) {
            sendMessage(player, "You search the altar and find nothing.")
            return
        }
        if (n.asScenery().id != Scenery.ALTAR_15051) {
            addItemOrDrop(player, Items.MUDDY_SKULL_553)
            setVarp(player, Vars.VARP_RESTLESS_GHOST_728, 5, true)
            queueScript(player, 1, QueueStrength.NORMAL) {
                setQuestStage(player, Quests.THE_RESTLESS_GHOST.questName, 40)
                sendMessage(player, "The skeleton in the corner suddenly comes to life!")
                spawnSkeleton(player)
                return@queueScript stopExecuting(player)
            }
        }
    }

    /**
     * Handles the ghost visible temporarily.
     */
    private fun sendGhost() {
        if (!GHOST!!.isInvisible) {
            return
        }

        GHOST!!.isInvisible = false

        Pulser.submit(
            object : Pulse(100, GHOST) {
                override fun pulse(): Boolean {
                    GHOST!!.isInvisible = true
                    return true
                }
            },
        )
    }

    /**
     * Spawns a skeleton NPC.
     */
    private fun spawnSkeleton(player: Player) {
        val skeleton = RestlessGhostNPC(NPCs.SKULL_SKELETON_459, Location.create(3120, 9568, 0))
        skeleton.isWalks = false
        skeleton.isRespawn = false
        skeleton.setAttribute("player", player)
        skeleton.init()
        playAudio(player, Sounds.RG_SKELETON_AWAKE_1746)
        skeleton.properties.combatPulse.style = CombatStyle.MELEE
        skeleton.properties.combatPulse.attack(player)
    }

    companion object {
        val COFFIN_IDS =
            intArrayOf(
                Scenery.COFFIN_2145,
                Scenery.ALTAR_15050,
                Scenery.ALTAR_15051,
                Scenery.COFFIN_15052,
                Scenery.COFFIN_15053,
                Scenery.COFFIN_15061,
            )
        var GHOST: RestlessGhostNPC? = null
    }
}
