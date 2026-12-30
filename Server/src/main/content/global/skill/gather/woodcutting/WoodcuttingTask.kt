package content.global.skill.gather.woodcutting

import content.global.activity.evil_tree.WoodcuttingBonus
import content.data.tables.BirdNestDropTable
import content.data.skill.SkillingTool
import content.data.skill.SkillingTool.Companion.getAxe
import content.global.skill.farming.patch.FarmingPatch.Companion.forObject
import core.api.*
import core.cache.def.impl.ItemDefinition.Companion.forId
import core.game.dialogue.Chathead
import core.game.event.ResourceProducedEvent
import core.game.node.entity.impl.Projectile
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.node.entity.skill.SkillingTask
import core.game.world.map.Location
import core.game.world.map.RegionManager.getLocalPlayers
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds
import java.util.*
import java.util.stream.Collectors

/**
 * Handles woodcutting actions started by quest and item interactions.
 *
 * @author Ceikry
 * @author ceik (original WoodcuttingSkillPulse)
 */
class WoodcuttingTask(player: Player, private val tree: Scenery) : SkillingTask<Scenery>(
    player, tree,
    cycleTicks = 4,
    processDelay = 3,
    resetAnimation = true,
    interactionRange = 1,
) {

    private val woodcuttingSounds = intArrayOf(
        Sounds.WOODCUTTING_HIT_3038,
        Sounds.WOODCUTTING_HIT_3039,
        Sounds.WOODCUTTING_HIT_3040,
        Sounds.WOODCUTTING_HIT_3041,
        Sounds.WOODCUTTING_HIT_3042
    )

    private var resource: WoodcuttingNode? = null
    override fun canStart(): Boolean {
        resource = WoodcuttingNode.forId(tree.id)
        return resource != null
    }

    override fun onStart() {
        sendMessage(player, "You swing your hatchet at the tree.")
    }

    override fun canContinue(): Boolean {
        if (getStatLevel(player, Skills.WOODCUTTING) < resource!!.level) {
            sendMessage(player, "You need a Woodcutting level of " + resource!!.level + " to chop this tree.")
            return false
        }
        if (getAxe(player) == null) {
            sendMessage(player, "You do not have an axe to use.")
            return false
        }
        if (freeSlots(player) < 1 && !WoodcuttingBonus.active(player, resource!!)) {
            sendDialogue(player, "Your inventory is too full to hold any more " + forId(resource!!.reward).name.lowercase(Locale.getDefault()) + ".")
            return false
        }
        return true
    }

    override fun playAnimation() {
        WoodcuttingBonus.swing(player, tree.location)
        if (!player.animator.isAnimating) {
            player.animate(SkillingTool.getAxe(player)?.let { Animation(it.animation) })

            val playersAroundMe = getLocalPlayers(player, 2)
                .stream()
                .filter { p: Player -> p.username != player.username }
                .collect(Collectors.toList())

            val soundIndex = RandomFunction.random(0, woodcuttingSounds.size)

            for (p in playersAroundMe) {
                playAudio(p!!, woodcuttingSounds[soundIndex])
            }
        }
    }


    override fun process(): Boolean {
        playAnimation()
        if (tree.id == shared.consts.Scenery.TREE_10041) {
            sendNPCDialogue(
                player,
                NPCs.WOM_BANKGUARD_2574,
                if (RandomFunction.random(2) == 1) "You'll blow my cover! I'm meant to be hidden!" else "Will you stop that?",
                Chathead.FURIOUS
            )
            return true
        }
        if (!checkReward(getAxe(player)!!)) {
            return false
        }

        // 20% chance to auto burn logs when using "inferno adze" item
        if (getAxe(player)!!.id == Items.INFERNO_ADZE_13661 && RandomFunction.random(100) < 25) {
            sendMessage(player, "You chop some logs. The heat of the inferno adze incinerates them.")
            Projectile.create(player, null, 1776, 35, 30, 20, 25)
                .transform(player, Location(player.location.x + 2, player.location.y), true, 25, 25).send()
            rewardXP(player, Skills.WOODCUTTING, resource!!.experience)
            rewardXP(player, Skills.FIREMAKING, resource!!.experience)
            return rollDepletion()
        }

        // Actual reward calculations
        var reward = resource!!.reward
        var rewardAmount = 0
        if (reward > 0) {
            reward = calculateReward(reward) // Calculate rewards
            rewardAmount = calculateRewardAmount(reward) // Calculate amount

            val enchanted = WoodcuttingBonus.active(player, resource!!)
            val banked = enchanted && freeSlots(player) < 1
            if (banked && !WoodcuttingBonus.bank(player, reward, rewardAmount)) return true
            val experience = calculateExperience(resource!!.reward, rewardAmount)

            rewardXP(player, Skills.WOODCUTTING, experience)

            // Send the message for the resource reward, and in the case of the dramen tree, authentically abort the chopping action
            if (resource == WoodcuttingNode.DRAMEN_TREE) {
                sendMessage(player, "You cut a branch from the Dramen tree.")
            } else {
                sendMessage(player, "You get some " + forId(reward).name.lowercase(Locale.getDefault()) + ".")
            }

            if(resource == WoodcuttingNode.SWAYING_TREE) {
                sendMessage(player, "You cut a branch from the strangely musical tree.")
            }

            // Reward
            if (!banked) addItem(player, reward, rewardAmount)
            if (enchanted && RandomFunction.roll(141)) BirdNestDropTable.drop(player)
            player.dispatch(ResourceProducedEvent(reward, rewardAmount, tree, -1))
        }

        val depleted = rollDepletion()
        return depleted || resource == WoodcuttingNode.DRAMEN_TREE || resource == WoodcuttingNode.SWAYING_TREE
    }

    private fun rollDepletion(): Boolean {
        if (WoodcuttingBonus.preserve(player, resource!!, tree.location)) return false
        // transform to depleted version
        // OSRS and RS3 Wikis both agree: All trees present in 2009 are a 1/8 fell chance, aside from normal trees/dead trees which are 100%
        // OSRS: https://oldschool.runescape.wiki/w/Woodcutting scroll down to the mechanics section
        // RS3 : https://runescape.wiki/w/Woodcutting scroll down to the mechanics section, and expand the tree felling chances table
        if (resource!!.respawnRate > 0) {
            if (RandomFunction.roll(8) || resource!!.identifier.toInt() == 1 || resource!!.identifier.toInt() == 2 || resource!!.identifier.toInt() == 3 || resource!!.identifier.toInt() == 6) {
                if (resource!!.isFarming) {
                    val fPatch = forObject(tree.asScenery())
                    if (fPatch != null) {
                        val patch = fPatch.getPatchFor(player, true)
                        patch.setCurrentState(patch.getCurrentState() + 1)
                    }
                    return true
                }
                if (resource!!.emptyId > -1) {
                    SceneryBuilder.replace(tree, tree.transform(resource!!.emptyId), resource!!.respawnDuration)
                } else {
                    SceneryBuilder.replace(tree, tree.transform(0), resource!!.respawnDuration)
                }
                tree.isActive = false

                playAudio(player, Sounds.TREE_FALLING_2734)
                return true
            }
        }
        return false
    }

    private fun calculateRewardAmount(reward: Int): Int {
        var amount = 1

        // 3239: Hollow tree (bark) 10% chance of obtaining
        if (reward == Items.BARK_3239 && RandomFunction.random(100) >= 10) {
            amount = 0
        }

        // Seers' headbands grant one additional normal log, if there is room.
        if (reward == Items.LOGS_1511 && player.achievementDiaryManager.headband >= 0 && freeSlots(player) >= 2) {
            amount = 2
        }

        return amount
    }

    private fun calculateExperience(reward: Int, amount: Int): Double {
        var amount = amount
        var experience = resource!!.experience

        if (player.location.regionId == 10300) {
            return 1.0
        }

        // Bark
        if (reward == Items.BARK_3239) {
            // If we receive the item, give the full experience points otherwise give the base amount
            if (amount >= 1) {
                experience = 275.2
            } else {
                amount = 1
            }
        }

        if (reward == Items.MAPLE_LOGS_1517 && player.achievementDiaryManager.headband >= 1) {
            experience *= 1.10
        }

        return experience * if (reward == Items.LOGS_1511) 1 else amount
    }

    private fun calculateReward(reward: Int): Int {
        return reward
    }

    /**
     * Checks if the player gets rewarded.
     *
     * @return `True` if so.
     */
    private fun checkReward(tool: SkillingTool): Boolean {
        val skill = Skills.WOODCUTTING
        val level = player.getSkills().getLevel(skill) + player.familiarManager.getBoost(skill)
        val hostRatio = RandomFunction.randomDouble(100.0)
        val lowMod = if (tool == SkillingTool.BLACK_AXE) resource!!.tierModLow / 2 else resource!!.tierModLow
        val low = resource!!.baseLow + (tool.ordinal * lowMod)
        val highMod = if (tool == SkillingTool.BLACK_AXE) resource!!.tierModHigh / 2 else resource!!.tierModHigh
        val high = resource!!.baseHigh + (tool.ordinal * highMod)
        val clientRatio = RandomFunction.getSkillSuccessChance(low, high, level)
        return hostRatio < clientRatio
    }
}
