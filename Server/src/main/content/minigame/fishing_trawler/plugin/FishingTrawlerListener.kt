package content.minigame.fishing_trawler.plugin

import core.api.*
import core.game.activity.ActivityManager
import core.game.dialogue.Dialogue
import core.game.dialogue.Chathead
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery

/**
 * @author Ceikry
 */
class FishingTrawlerInteractionHandler : InteractionListener {
    private val entrancePlank = Scenery.GANGPLANK_2178
    private val exitPlank = Scenery.GANGPLANK_2179
    private val leakId = Scenery.LEAK_2167
    private val netIDs = intArrayOf(Scenery.TRAWLER_NET_2164, Scenery.TRAWLER_NET_2165, 2172, 2173)
    private val rewardNet = Scenery.TRAWLER_NET_2166
    private val barrelIDs = intArrayOf(Scenery.BARREL_2159, Scenery.BARREL_2160, 2161)
    private val bailingBucket = Items.BAILING_BUCKET_583
    private val fullBailBucket = Items.BAILING_BUCKET_585

    override fun defineListeners() {
        on(entrancePlank, IntType.SCENERY, "cross") { player, _ ->
            if (getStatLevel(player, Skills.FISHING) < 15) {
                sendDialogue(player, "You need to be at least level 15 fishing to play.")
                return@on true
            }
            if (TrawlerLoot.hasPendingCatch(player)) {
                sendMessage(player, "Collect your catch before starting another trip.")
                return@on true
            }
            val trawler = ActivityManager.getActivity("fishing trawler") as FishingTrawlerActivity
            if (trawler.isAtSea()) {
                sendMessage(player, "The trawler is already out at sea.")
                return@on true
            }
            player.properties.teleportLocation = Location.create(2672, 3170, 1)
            trawler.addPlayer(player)
            return@on true
        }

        on(exitPlank, IntType.SCENERY, "cross") { player, _ ->
            player.properties.teleportLocation = Location.create(2676, 3170, 0)
            (ActivityManager.getActivity("fishing trawler") as FishingTrawlerActivity).removePlayer(player)
            val session: FishingTrawlerSession? = player.getAttribute("ft-session", null)
            session?.removePlayer(player)
            return@on true
        }

        on(leakId, IntType.SCENERY, "fill") { player, node ->
            val session: FishingTrawlerSession? = player.getAttribute("ft-session", null)
            if (session == null || !session.isActive || player !in session.players) return@on false
            player.lock()
            player.pulseManager.run(
                object : Pulse() {
                    var counter = 0

                    override fun pulse(): Boolean {
                        when (counter++) {
                            0 -> player.animator.animate(Animation(Animations.HUMAN_PICKUPFLOOR_827)).also { player.lock() }
                            1 ->
                                session
                                    .repairHole(player, node.asScenery())
                                    .also {
                                        player.unlock()
                                    }

                            2 -> return true
                        }
                        return false
                    }
                },
            )
            return@on true
        }

        on(netIDs, IntType.SCENERY, "inspect") { player, _ ->
            val session = player.getAttribute<FishingTrawlerSession?>("ft-session", null)
            if (session == null || !session.isActive) {
                sendDialogue(player, "The net is in perfect condition.")
                return@on true
            }
            if (player.isArtificial) {
                session.repairNet(player)
            } else {
                player.dialogueInterpreter.open(18237583)
            }
            return@on true
        }

        on(rewardNet, IntType.SCENERY, "inspect") { player, _ ->
            if (!TrawlerLoot.hasPendingCatch(player)) {
                sendPlayerDialogue(player, "I'd better not go stealing other people's fish.", Chathead.HALF_GUILTY)
                return@on true
            }
            animate(player, Animations.HUMAN_PICKUPFLOOR_827, true)
            FishingTrawlerContainer(player).open()
            return@on true
        }

        on(barrelIDs, IntType.SCENERY, "climb-on") { player, _ ->
            val session = player.getAttribute<FishingTrawlerSession?>("ft-session", null)
            if (session == null || !session.boatSank || player !in session.players) return@on false
            player.properties.teleportLocation = Location.create(2672, 3222, 0)
            sendDialogueLines(
                player,
                "You climb onto the floating barrel and begin to kick your way to the",
                "shore.",
                "You make it to the shore tired and weary.",
            )
            session.removePlayer(player)
            return@on true
        }

        on(fullBailBucket, IntType.ITEM, "empty") { player, node ->
            player.lock()
            player.pulseManager.run(
                object : Pulse() {
                    var counter = 0

                    override fun pulse(): Boolean {
                        when (counter++) {
                            0 -> player.animator.animate(Animation(Animations.HUMAN_THROW_BUCKET_2450))
                            1 -> {
                                if (player.inventory.remove(node.asItem())) {
                                    player.inventory.add(Item(Items.BAILING_BUCKET_583))
                                }
                                player.unlock()
                                return true
                            }
                        }
                        return false
                    }
                },
            )
            return@on true
        }

        on(bailingBucket, IntType.ITEM, "bail-with") { player, node ->
            val session: FishingTrawlerSession? = player.getAttribute("ft-session", null)
            session ?: return@on false
            if (!session.isActive || player !in session.players) {
                sendMessage(player, "I don't really need to bail yet.")
                return@on true
            }
            if (player.location.z > 0) {
                player.sendMessage("You can't scoop water out up here.")
                return@on true
            }
            player.lock()
            player.pulseManager.run(
                object : Pulse() {
                    var counter = 0

                    override fun pulse(): Boolean {
                        when (counter++) {
                            0 -> player.animator.animate(Animation(Animations.QUEST_AHOY_HUMAN_FILLING_BUCKET_4471))
                            1 ->
                                if (session.isActive && player in session.players && player.location.z == 0 && player.inventory.remove(node.asItem())) {
                                    if (session.waterAmount > 0) {
                                        session.waterAmount -= 20
                                        if (session.waterAmount < 0) session.waterAmount = 0
                                        player.inventory.add(Item(Items.BAILING_BUCKET_585))
                                    } else {
                                        player.sendMessage("There's no water to remove.")
                                        player.inventory.add(node.asItem())
                                    }
                                }

                            2 -> player.unlock().also { return true }
                        }
                        return false
                    }
                },
            )
            return@on true
        }
    }
}

@Initializable
class NetRepairDialogue(
    player: Player? = null,
) : Dialogue(player) {
    var session: FishingTrawlerSession? = null

    override fun newInstance(player: Player?): Dialogue = NetRepairDialogue(player)

    override fun open(vararg args: Any?): Boolean {
        session = player.getAttribute("ft-session", null)
        val current = session ?: return false
        if (!current.isActive) return false
        if (current.netRipped) {
            sendDialogue(player, "The net is ripped and needs repair.")
            stage = 10
        } else {
            sendDialogue(player, "The net is in perfect condition")
            stage = 0
        }
        return true
    }

    override fun handle(
        interfaceId: Int,
        buttonId: Int,
    ): Boolean {
        val current = session ?: return false
        if (!current.isActive || player !in current.players) {
            end()
            return true
        }
        when (stage++) {
            0 -> end()
            10 -> options("Repair the net?", "Yes", "No")
            11 ->
                when (buttonId) {
                    1 -> {
                        end()
                        current.repairNet(player)
                    }

                    else -> end()
                }

            12 -> end()
        }

        return true
    }

    override fun getIds(): IntArray = intArrayOf(18237583)
}
