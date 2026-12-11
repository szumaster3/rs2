package content.global.skill.hunter.bnet

import content.data.Quests

import core.api.*
import core.game.container.impl.EquipmentContainer
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillingTask
import core.game.node.entity.skill.Skills
import core.game.world.GameWorld
import core.game.world.update.flag.context.Animation
import core.tools.RandomFunction
import core.tools.StringUtils
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds
import kotlin.random.Random
import shared.consts.Animations

/**
 * @author Vexia
 */
class BNetTask(player: Player, node: NPC, private val type: BNetNode) : SkillingTask<NPC>(player, node, cycleTicks = 2, processDelay = 1, interactionRange = null) {

    private var success = false
    private var attempted = false
    private var began = false

    fun updateLumbridgeImplingTask(player: Player): Boolean = player.zoneMonitor.isInZone("puro puro")

    override fun canContinue(): Boolean {
        if (getStatLevel(player, Skills.HUNTER) < type.level) {
            sendMessage(player, "You need a Hunter level of at least " + type.level + " in order to do that.")
            return false
        }
        if (!hasRequirement(player, Quests.ROCKING_OUT.questName, false) &&
            (node!!.asNpc().id == NPCs.II_IMPLING_TYPE_11_7845 || node.asNpc().id == NPCs.II_IMPLING_TYPE_11_MAZE_7846)
        ) {
            sendMessage(player, "You can't catch pirate implings until you have completed Rocking Out.")
            return false
        }
        if (type.hasWeapon(player)) {
            sendMessage(player, "Your hands need to be free.")
            return false
        } else if (!type.hasNet(player)) {
            sendMessage(player, "You need to be wielding a butterfly net to catch " + (if (type is ImplingNode) "implings" else "butterflies") + ".")
            return false
        } else if (!type.hasJar(player)) {
            sendMessage(player, "You need to have a" + (if (StringUtils.isPlusN(type.jar!!.name)) "n" else "") + " " + type.jar!!.name.lowercase() + ".",)
            return false
        }
        return !node!!.isInvisible && !DeathTask.isDead(node)
    }

    override fun canStart(): Boolean = true

    override fun playAnimation() {
        animate(player, ANIMATION)
        playAudio(player, Sounds.HUNTING_BUTTERFLYNET_2623)
    }

    override fun process(): Boolean {
        attempted = true
        if (node!!.isInvisible || DeathTask.isDead(node)) {
            return true
        }
        if (node.getAttribute("dead", 0) > GameWorld.ticks) {
            sendMessage(player, "Ooops! It's gone.")
            return true
        }
        if ((isSuccessful.also { success = it })) {
            node.finalizeDeath(player)
            type.reward(player, node)
            node.setAttribute("dead", GameWorld.ticks + 10)
            if (type == BNetTypes.ECLECTIC_IMPLING.node || type == BNetTypes.ESSENCE_IMPLING.node) {
                updateLumbridgeImplingTask(player)
            }
        } else {
            node.moveStep()
        }
        return true
    }

    override fun onStart() {
        began = true
        node!!.setAttribute("looting", GameWorld.ticks + (ANIMATION.duration + 1))
        player.lock(ANIMATION.duration)
        type.message(player, 0, false)
    }

    override fun onStop(cancelled: Boolean) {
        if (began && attempted && !cancelled) type.message(player, 1, success)
    }

    private val isSuccessful: Boolean
        get() {
            var huntingLevel = player.getSkills().getLevel(Skills.HUNTER) + getFamiliarBoost(player, Skills.HUNTER)
            val level = type.level
            if (type.hasNet(player)) {
                val net = player.equipment[EquipmentContainer.SLOT_WEAPON]
                if (net != null && net.id == Items.MAGIC_BUTTERFLY_NET_11259) {
                    huntingLevel += 5
                }
            } else {
                huntingLevel = (huntingLevel * 0.5).toInt()
            }
            val currentLevel = RandomFunction.random(huntingLevel) + 1
            val ratio = currentLevel.toDouble() / (Random.nextInt(level + 5) + 1)
            return Math.round(ratio * huntingLevel) >= level
        }

    companion object {
        private val ANIMATION = Animation(Animations.GODWARS2_DIVE_PLAYER_6999)
    }
}
