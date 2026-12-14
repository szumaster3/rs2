package content.global.activity.eviltree

import content.data.skill.SkillingTool
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.dialogue.FaceAnim
import core.game.dialogue.Topic
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.system.command.Privilege
import core.tools.END_DIALOGUE
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs
import kotlin.random.Random

class EvilTreePlugin : LoginListener, TickListener, InteractionListener, Commands {
    override fun login(player: Player) = EvilTreeRewards.login(player)
    override fun tick() = EvilTree.tick()

    override fun defineCommands() {
        define("toeviltree", Privilege.ADMIN, "::toeviltree", "Teleports to the current evil tree.") { player, _ ->
            val loc = EvilTree.adminLocation()
            if (loc == null) sendMessage(player, EvilTree.report()) else teleport(player, loc)
        }
    }

    override fun defineListeners() {
        on(EvilTreeType.growth, IntType.SCENERY, "nurture") { player, node ->
            val event = EvilTree.target(node.asScenery()) ?: return@on true
            if (getDynLevel(player, Skills.FARMING) < event.type.farming) {
                sendMessage(player, "You need level ${event.type.farming} Farming to nurture this sapling.")
            } else event.nurture(player)
            return@on true
        }

        on(EvilTreeType.trunks + EvilTreeType.roots, IntType.SCENERY, "chop") { player, node ->
            val target = node.asScenery()
            EvilTree.target(target)?.let { EvilTreeTask(player, target, it).start() }
            return@on true
        }

        on(EvilTreeType.trunks, IntType.SCENERY, "inspect") { player, node ->
            EvilTree.target(node.asScenery())?.inspect(player)
            return@on true
        }

        on(EvilTreeType.trunks, IntType.SCENERY, "light fire") { player, node ->
            EvilTree.target(node.asScenery())?.light(player)
            return@on true
        }

        onUseWith(IntType.SCENERY, intArrayOf(Items.TINDERBOX_590, Items.EVIL_TREE_KINDLING_14666), *EvilTreeType.trunks) { player, _, target ->
            EvilTree.target(target.asScenery())?.light(player)
            return@onUseWith true
        }

        on(EvilTreeType.values().map { it.fallen }.toIntArray(), IntType.SCENERY, "take-rewards") { player, node ->
            EvilTree.target(node.asScenery())?.let { EvilTreeRewards.claim(player, it.id) }
            return@on true
        }

        on(intArrayOf(NPCs.EVILTREE_LEPRECHAUN_RUN_419, NPCs.EVILTREE_LEPRECHAUN_418), IntType.NPC, "talk-to") { player, node ->
            openDialogue(player, EvilTreeDialogue(), node.asNpc())
            return@on true
        }
    }
}

internal class EvilTreeTask(player: Player, private val target: Scenery, private val event: EvilTreeEvent) :
    SkillingTask<Scenery>(player, target, cycleTicks = 4, processDelay = 2, resetAnimation = true, interactionRange = 1) {
    private var animation = -1
    private var ratio = 0.0
    private var clay = false

    override fun canStart() = canContinue() && event.join(player)

    override fun onStart() = event.startCutting(player)

    override fun canContinue(): Boolean {
        if (player.isArtificial && event.helperTarget(player) !== target) return false
        if (!event.owns(target) || isStunned(player) || !finishedMoving(player)) return false
        if (getDynLevel(player, Skills.WOODCUTTING) < event.type.level) {
            sendMessage(player, "You need level ${event.type.level} Woodcutting to chop this tree.")
            return false
        }
        val tool = SkillingTool.getAxe(player)
        clay = inEquipmentOrInventory(player, Items.SACRED_CLAY_HATCHET_14108)
        ratio = if (clay) 0.65 else tool?.ratio ?: 0.1
        animation = when {
            clay -> Animations.JARO_PLAYER_WOODCUTTING_SC_REWARD_AXE_3326
            tool != null -> tool.animation
            event.isRoot(target) && machetes.any { inEquipmentOrInventory(player, it) } ->
                Animations.TBW_CLEANUP_PLAYER_PREPARE_WOOD_2389
            else -> {
                sendMessage(player, "You need a hatchet you can use.")
                return false
            }
        }
        return true
    }

    override fun playAnimation() {
        if (animationFinished(player)) animate(player, animation)
    }

    override fun process(): Boolean {
        if (Random.nextDouble() > 0.5 + ratio / 2) return false
        return event.chop(player, target, if (clay) 2.0 else 1.0)
    }

    companion object {
        private val machetes = intArrayOf(Items.MACHETE_975, Items.OPAL_MACHETE_6313,
            Items.JADE_MACHETE_6315, Items.RED_TOPAZ_MACHETE_6317)
    }
}

internal class EvilTreeDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        when (stage) {
            0 -> {
                npc(FaceAnim.FRIENDLY, "Ah, a helping hand! What can I do for ya?")
                stage = 1
            }
            1 -> showTopics(
                Topic("How do I fight an evil tree?", 2, true),
                Topic("Can I have some tools?", 4, true),
                Topic("Sell all my kindling for 25 coins each.", 5, true),
                Topic("Claim an evil tree reward.", 6, true),
                Topic("Never mind.", END_DIALOGUE, true),
            )
            2 -> {
                npc(FaceAnim.FRIENDLY, "Nurture the sapling to help it grow, then take",
                    "a hatchet to the trunk. Chop the roots for kindling",
                    "and use a tinderbox to light fires at the base.")
                stage = 3
            }
            3 -> {
                npc(FaceAnim.FRIENDLY, "You can help with two trees a day, including",
                    "saplings. Inspecting a tree won't count. When it",
                    "falls, search the trunk for your reward.")
                stage = 1
            }
            4 -> {
                val missing = listOf(Items.BRONZE_HATCHET_1351, Items.TINDERBOX_590)
                    .filterNot { inEquipmentOrInventory(p, it) }
                val reply = when {
                    missing.isEmpty() -> "You've already got a bronze hatchet and a tinderbox."
                    freeSlots(p) < missing.size -> "Make room in your pack for the tools, then ask me again."
                    else -> {
                        for (item in missing) addItem(p, item)
                        "Here ya go! Have " + missing.joinToString(" and ") { "a " + getItemName(it).lowercase() } + "."
                    }
                }
                npcl(FaceAnim.FRIENDLY, reply)
                stage = 1
            }
            5 -> {
                npcl(FaceAnim.FRIENDLY, EvilTreeRewards.sell(p))
                stage = 1
            }
            6 -> {
                val speaker = npc?.id ?: NPCs.EVILTREE_LEPRECHAUN_418
                end()
                EvilTreeRewards.claim(p, speaker = speaker)
            }
            else -> end()
        }
    }
}
