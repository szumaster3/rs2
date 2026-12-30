package content.global.activity.shooting_star

import content.data.skill.SkillingTool
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.node.scenery.Scenery
import core.game.world.GameWorld

/**
 * Handles mining stardust from shooting stars.
 */
class ShootingStarMiningTask(
    player: Player,
    node: Scenery?,
    val star: ShootingStar,
) : SkillingTask<Scenery>(
    player = player,
    node = node ?: star.starScenery,
    cycleTicks = 4,
    persist = true,
    processDelay = 3,
    resetAnimation = true,
    interactionRange = 1,
) {
    private var tool: SkillingTool? = null
    private var registered = false

    override fun onSubmitted() {
        if (!star.isDiscovered && !player.isArtificial && star.isSpawned && isTargetValid()) {
            discoverStar(getStatLevel(player, Skills.MINING))
        }
    }

    override fun canStart(): Boolean = true

    override fun isTargetValid(): Boolean = node === star.starScenery && super.isTargetValid()

    override fun canContinue(): Boolean {
        if (!star.isSpawned || !star.starScenery.isActive || !finishedMoving(player)) return false

        if (getStatLevel(player, Skills.MINING) < star.miningLevel) {
            sendDialogue(player, "You need a Mining level of at least ${star.miningLevel} in order to mine this layer.")
            return false
        }

        tool = SkillingTool.getPickaxe(player)
        if (tool == null) {
            sendMessage(player, "You do not have a pickaxe to use.")
            return false
        }

        if (freeSlots(player) < 1 && !inInventory(player, ShootingStarPlugin.STAR_DUST, 1)) {
            sendDialogue(player, "Your inventory is too full to hold any more stardust.")
            return false
        }

        return true
    }

    override fun onStart() {
        if (!player.isArtificial) {
            registered = true
            star.notifyNewPlayer(player)
        }
        sendMessage(player, "You swing your pickaxe at the rock.")
    }

    override fun playAnimation() {
        val pickaxe = tool ?: return
        if (animationFinished(player)) animate(player, pickaxe.animation)
    }

    override fun process(): Boolean {
        val pickaxe = tool ?: return true
        if (!checkReward(pickaxe)) return false

        if (player.isArtificial) {
            star.decDust()
            return !star.isSpawned || !isTargetValid()
        }

        if (GameWorld.settings?.isDevMode == true) {
            star.dustLeft = 1
        }

        val bonusXp = getAttribute(player, "shooting-star:bonus-xp", 0).toDouble()
        var xp = star.level.exp.toDouble()

        if (bonusXp > 0) {
            val delta = minOf(bonusXp, xp)
            player.incrementAttribute("/save:shooting-star:bonus-xp", (-delta).toInt())
            xp += delta

            if (getAttribute(player, "shooting-star:bonus-xp", 0) <= 0) {
                sendMessage(player, "You have obtained all of your bonus xp from the star.")
            }
        }

        rewardXP(player, Skills.MINING, xp)
        if (ShootingStarPlugin.getStarDust(player) < 200) {
            addItem(player, ShootingStarPlugin.STAR_DUST, 1)
        }

        star.decDust()
        return !star.isSpawned || !star.starScenery.isActive || !isTargetValid()
    }

    override fun onStop(cancelled: Boolean) {
        if (registered) {
            registered = false
            star.notifyPlayerLeave(player)
        }
        tool = null
    }

    /**
     * Awards the discovery bonus to the first player to discover the star.
     */
    private fun discoverStar(miningLevel: Int) {
        val bonusXp = 75 * miningLevel
        player.incrementAttribute("/save:shooting-star:bonus-xp", bonusXp)

        sendNews("${player.username} is the discoverer of the crashed star near ${star.location}!")

        val totalXp = player.skills.experienceMultiplier *
            getAttribute(player, "shooting-star:bonus-xp", 0).toDouble()
        sendMessage(player, "You have $totalXp bonus xp towards mining stardust.")

        ShootingStarPlugin.submitScoreBoard(player)
        star.isDiscovered = true
        ShootingStarPlugin.getStoreFile().addProperty("isDiscovered", true)
    }

    /**
     * Determines whether the mining attempt produces stardust.
     */
    private fun checkReward(tool: SkillingTool): Boolean {
        val skill = Skills.MINING
        val level = 1 + player.skills.getLevel(skill) + player.familiarManager.getBoost(skill)
        val hostRatio = Math.random() * (100.0 * star.level.rate)
        val clientRatio = Math.random() * ((level - star.miningLevel) * (1.0 + tool.ratio))
        return hostRatio < clientRatio
    }
}
