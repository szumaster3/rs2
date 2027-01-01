package content.global.skill.gather.woodcutting

import content.data.GameAttributes
import content.data.Quests
import content.data.skill.SkillingTool
import content.data.tables.BirdNestDropTable
import content.global.activity.evil_tree.WoodcuttingBonus
import content.global.skill.farming.patch.FarmingPatch
import content.global.skill.firemaking.Log
import content.global.skill.gather.ROLL
import content.global.skill.gather.SkillUtils
import content.global.skill.gather.delayAttempt
import content.global.skill.gather.readyToGather
import content.global.skill.gather.rewardGatheringXP
import content.region.islands.tutorial_island.plugin.TutorialStage
import core.api.*
import core.game.event.ResourceProducedEvent
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.Node
import core.game.node.entity.impl.Projectile
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.RegionManager
import core.tools.RandomFunction
import shared.consts.*

class WoodcuttingPlugin : InteractionListener {
    override fun defineListeners() {
        defineInteraction(
            IntType.SCENERY,
            WoodcuttingNode.chopIds,
            "chop-down", "chop", "chop down", "cut down",
            persistent = true,
            allowedDistance = -1,
            handler = Woodcutting::handle,
        )
    }
}

internal object Woodcutting {
    const val INTERVAL = 3

    fun handle(player: Player, node: Node, state: Int): Boolean {
        if (!finishedMoving(player)) return restartScript(player)
        val resource = WoodcuttingNode.forId(node.id) ?: return clearScripts(player)
        val tool = getUsableAxe(player, resource, node) ?: return clearScripts(player)
        val ready = readyToGather(player, state, { INTERVAL }) {
            start(player, resource)
            swing(player, node.asScenery(), resource, tool)
        }
        if (!ready) return false
        if (chop(player, node.asScenery(), resource, tool)) return clearScripts(player)
        if (state >= ROLL) {
            if (resource.reward > 0 && freeSlots(player) == 0 && !WoodcuttingBonus.active(player, resource)) return clearScripts(player)
            swing(player, node.asScenery(), resource, tool)
        }
        return delayAttempt(player, INTERVAL)
    }

    private val LumberjackLeifTreeLocation = Location(2546, 3869, 0)
    private val woodcuttingSounds = intArrayOf(Sounds.WOODCUTTING_HIT_3037, Sounds.WOODCUTTING_HIT_3038, Sounds.WOODCUTTING_HIT_3039, Sounds.WOODCUTTING_HIT_3040, Sounds.WOODCUTTING_HIT_3041, Sounds.WOODCUTTING_HIT_3042)

    fun getUsableAxe(player: Player, resource: WoodcuttingNode, node: Node): SkillingTool? {
        if (resource == WoodcuttingNode.STANDARD_TREE_10 && !getAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false)) {
            val stage = getAttribute(player, GameAttributes.TUTORIAL_STAGE, -1)
            if (stage < 4 || stage == 39) {
                sendNPCDialogue(player, NPCs.SURVIVAL_EXPERT_943, "I admire your enthusiasm, but let's first have a quick chat.")
                return null
            }
        }
        if (resource.isIvy && GameWorld.settings?.isMembers == false) {
            sendMessage(player, "You need to be on a members' world to chop ivy.")
            return null
        }
        if (resource.type == Tree.DREAM && !hasRequirement(player, Quests.LUNAR_DIPLOMACY.questName)) return null
        val target = if (resource.isIvy) "ivy" else "this tree"
        val usableAxe = SkillingTool.getAxe(player)
        if (usableAxe == null && !SkillingTool.hasAxe(player)) {
            sendMessage(player, "You need a hatchet to chop $target.")
            return null
        }

        if (getDynLevel(player, Skills.WOODCUTTING) < resource.level) {
            sendMessage(player, "You need a Woodcutting level of ${resource.level} to chop $target.")
            return null
        }

        if (usableAxe == null) {
            sendMessage(player, "You do not have a hatchet that you have the Woodcutting level to use.")
            return null
        }

        if (resource.type == Tree.MAPLE && node.location == LumberjackLeifTreeLocation) {
            sendMessage(player, "Lumberjack Leif is already chopping that down.")
            return null
        }

        val regionId = player.location.regionId
        if (regionId == 10300 || regionId == 10044) {
            val npc = if (regionId == 10300) NPCs.MISC_ETC_CARPENTER_3916 else NPCs.MISC_LUMBERJACK_1395
            sendNPCDialogue(player, npc, "Hey! You're not allowed to chop those!")
            return null
        }

        if (resource.reward > 0 && freeSlots(player) < 1 && node.isActive && !WoodcuttingBonus.active(player, resource)) {
            val resourceName = getItemName(resource.reward).lowercase()
            sendMessage(player, "Your inventory is too full to hold any more $resourceName.")
            return null
        }

        return if (node.isActive) usableAxe else null
    }

    fun start(player: Player, resource: WoodcuttingNode) {
        sendMessage(player, if (resource.isIvy) "You swing your hatchet at the ivy." else "You swing your hatchet at the tree.")
    }

    fun swing(player: Player, node: Scenery, resource: WoodcuttingNode, tool: SkillingTool) {
        WoodcuttingBonus.swing(player, node.location)
        if (player.animator.isAnimating) return
        animate(player, if (resource.isIvy) tool.ivyAnimation else tool.animation)
        val sound = woodcuttingSounds.random()
        for (other in RegionManager.getLocalPlayers(player, 2)) {
            if (other !== player) playAudio(other, sound)
        }
    }

    fun chop(player: Player, node: Scenery, resource: WoodcuttingNode, tool: SkillingTool): Boolean {
        if (node.id == shared.consts.Scenery.TREE_10041) {
            sendNPCDialogue(player, NPCs.WOM_BANKGUARD_2574, if (RandomFunction.roll(2)) "You'll blow my cover! I'm meant to be hidden!" else "Will you stop that?")
            return true
        }
        if (!SkillUtils.checkWoodcuttingReward(player, resource, tool)) return false

        val reward = when (resource.type) {
            Tree.TEAK -> if (RandomFunction.roll(50))/*2%*/ Items.SPECIAL_TEAK_LOG_15289 else resource.reward
            Tree.MAHOGANY -> if (RandomFunction.roll(50))/*2%*/ Items.SPECIAL_MAHOGANY_LOG_15290 else resource.reward
            else -> resource.reward
        }
        val bonus = WoodcuttingBonus.active(player, resource)
        val bark = reward == Items.BARK_3239
        val hasItem = reward > 0 && (!bark || RandomFunction.roll(10))
        val fire = if (tool == SkillingTool.INFERNO_ADZE && hasItem) Log.forId(reward) else null
        val xp = when {
            bark && hasItem -> 357.7
            reward == Items.MAPLE_LOGS_1517 && player.achievementDiaryManager.headband >= 1 -> resource.experience * 1.1
            else -> resource.experience
        }
        if (fire != null && RandomFunction.random(100) < 30) {
            sendMessage(player, "You chop some logs. The heat of the inferno adze incinerates them.")
            Projectile.create(player, null, 1776, 35, 30, 20, 25)
                .transform(player, player.location.transform(2, 0, 0), true, 25, 25).send()
            rewardXP(player, Skills.FIREMAKING, fire.xp)
        } else if (hasItem) {
            val amount = if (reward == Items.LOGS_1511 && player.achievementDiaryManager.headband >= 0 && freeSlots(player) >= 2) 2 else 1
            if (bonus && freeSlots(player) == 0) {
                if (!WoodcuttingBonus.bank(player, reward, amount)) return true
            } else if (!addItem(player, reward, amount)) return true
            player.dispatch(ResourceProducedEvent(reward, amount, node, -1))

            when {
                !getAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false) -> {
                    sendItemOverlayDialogue(player, reward, "You get some logs.")
                    TutorialStage.load(player, getAttribute(player, GameAttributes.TUTORIAL_STAGE, 0))
                }
                resource.type == Tree.DRAMEN -> sendMessage(player, "You cut a branch from the Dramen tree.")
                resource.type == Tree.SWAYING -> sendMessage(player, "You cut a branch from the strangely musical tree.")
                resource.type == Tree.JUNGLE_TREE -> {
                    sendMessage(player, "You get some wood.")
                    val target = node.location.transform(0, if (player.location.y > node.location.y) -1 else 1, 0)
                    forceMove(player, player.location, target, 0, 60, null, Animations.HUMAN_WALK_F_819) {
                        sendMessage(player, "You hack your way through the tree.")
                        sendMessage(player, "You move deeper into the jungle.")
                    }
                }
                reward == Items.SPECIAL_TEAK_LOG_15289 -> sendMessage(player, "You cut down a special teak log with an interesting grain pattern.")
                reward == Items.SPECIAL_MAHOGANY_LOG_15290 -> sendMessage(player, "You cut down a special mahogany log with an interesting grain pattern.")
                else -> sendMessage(player, "You get some ${getItemName(reward).lowercase()}.")
            }
        }
        if (resource.isIvy) sendMessage(player, "You successfully chop away some ivy.")
        rewardGatheringXP(player, Skills.WOODCUTTING, tool, xp)
        if (resource.type == Tree.DRAMEN || resource.type == Tree.SWAYING) return true
        if ((resource.isIvy || resource.reward > 0) && resource.type != Tree.DREAM && RandomFunction.roll(if (bonus) 141 else 282)) {
            BirdNestDropTable.drop(player)
        }

        if (WoodcuttingBonus.preserve(player, resource, node.location)) return false
        when (resource.type) {
            Tree.NORMAL, Tree.DEAD, Tree.EVERGREEN, Tree.BURNT, Tree.JUNGLE_TREE, Tree.ACHEY, Tree.FARM_OAK, Tree.DREAM, Tree.ROOTS -> Unit
            else -> if (!RandomFunction.roll(8)) return false
        }
        if (resource.isFarming) {
            val patch = FarmingPatch.forObject(node)?.getPatchFor(player) ?: return true
            patch.setCurrentState(patch.getCurrentState() + 1)
        } else {
            replaceScenery(node, resource.emptyId, resource.respawnDuration)
            if (resource.reward > 0) playAudio(player, Sounds.TREE_FALLING_2734)
        }
        return true
    }
}
