package content.global.activity.eviltree

import content.data.skill.SkillingTool
import core.api.*
import core.game.dialogue.DialogueFile
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.system.command.Privilege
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

        on(NPCs.EVILTREE_LEPRECHAUN_418, IntType.NPC, "talk-to") { player, _ ->
            openDialogue(player, EvilTreeDialogue())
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

    override fun onStop(cancelled: Boolean) = event.stopCutting(player)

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

private class EvilTreeDialogue : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        val p = player ?: return
        if (stage == 0) {
            options("How do I fight an evil tree?", "Can I have some tools?",
                "Sell all my kindling for 25 coins each.", "Claim an evil tree reward.", "Never mind.")
            stage = 1
            return
        }
        end()
        when (buttonID) {
            1 -> sendDialogue(p, "Nurture the sapling, then chop the tree or cut its roots for kindling. Light fires with a tinderbox. You can help with two trees a day, including saplings.")
            2 -> {
                for (item in intArrayOf(Items.BRONZE_HATCHET_1351, Items.TINDERBOX_590)) {
                    if (inEquipmentOrInventory(p, item)) continue
                    if (!addItem(p, item)) {
                        sendMessage(p, "You'll need more inventory space.")
                        break
                    }
                }
            }
            3 -> EvilTreeRewards.sell(p)
            4 -> EvilTreeRewards.claim(p)
        }
    }
}
