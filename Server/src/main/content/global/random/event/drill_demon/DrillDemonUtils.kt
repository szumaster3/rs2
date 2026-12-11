package content.global.random.event.drill_demon

import content.data.GameAttributes
import content.data.RandomEvent
import content.global.random.event.CostumeReward
import core.api.*
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.TeleportManager
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.game.world.update.flag.context.Animation
import shared.consts.*

/**
 * Utils for Drill demon random event.
 * @author Ceikry (March 18, 2021)
 */
object DrillDemonUtils {
    val DD_SIGN_VARP = Vars.VARP_RE_DRILL_DEMON_SIGN_531
    val DD_SIGN_RUN = 0
    val DD_SIGN_SITUP = 1
    val DD_SIGN_PUSHUP = 2
    val DD_SIGN_JUMP = 3
    val DD_AREA = ZoneBorders(3158, 4817, 3168, 4823)
    val DD_NPC = NPCs.SERGEANT_DAMIEN_2790

    @JvmStatic
    fun teleport(player: Player) {
        setAttribute(player, RandomEvent.save(), player.location)
        teleport(player, Location.create(3163, 4819, 0), TeleportManager.TeleportType.NORMAL)
        removeAllTabs(player)
        player.interfaceManager.setLogoutButtonHidden(true)
    }

    @JvmStatic
    fun changeSignsAndAssignTask(player: Player) {
        setVarp(player, DD_SIGN_VARP, 0)
        val tempList = arrayListOf(DD_SIGN_RUN, DD_SIGN_JUMP, DD_SIGN_PUSHUP, DD_SIGN_SITUP).shuffled().toMutableList()
        val tempOffsetList = arrayListOf(
            Vars.VARBIT_RE_DRILL_DEMON_SIGN_RUN_1335,
            Vars.VARBIT_RE_DRILL_DEMON_SIGN_SITUP_1336,
            Vars.VARBIT_RE_DRILL_DEMON_SIGN_PUSHUP_1337,
            Vars.VARBIT_RE_DRILL_DEMON_SIGN_JUMP_1338
        ).shuffled().toMutableList()
        val task = tempList.random()
        val taskOffset = tempOffsetList.random()

        setAttribute(player, GameAttributes.DRILL_TASK, task)
        setAttribute(player, GameAttributes.DRILL_OFFSET, taskOffset)

        tempList.remove(task)
        tempOffsetList.remove(taskOffset)

        setVarbit(player, taskOffset, task + 1, true)
        for (i in 0 until tempList.size) {
            setVarbit(player, tempOffsetList[i], tempList[i] + 1, true)
        }
    }

    @JvmStatic
    fun getVarbitForId(id: Int): Int =
        when (id) {
            Scenery.EXERCISE_MAT_10076 -> Vars.VARBIT_RE_DRILL_DEMON_SIGN_RUN_1335
            Scenery.EXERCISE_MAT_10077 -> Vars.VARBIT_RE_DRILL_DEMON_SIGN_SITUP_1336
            Scenery.EXERCISE_MAT_10078 -> Vars.VARBIT_RE_DRILL_DEMON_SIGN_PUSHUP_1337
            Scenery.EXERCISE_MAT_10079 -> Vars.VARBIT_RE_DRILL_DEMON_SIGN_JUMP_1338
            else -> 0
        }

    @JvmStatic
    fun getMatTask(
        id: Int,
        player: Player,
    ): Int {
        val varbit = getVarbitForId(id)
        return if (varbit == 0) -1 else getVarbit(player, varbit) - 1
    }

    /**
     * Restores a valid sign layout when resuming an event with an outdated configuration.
     */
    fun restoreSigns(player: Player) {
        val task = getAttribute(player, GameAttributes.DRILL_TASK, -1)
        if (task !in DD_SIGN_RUN..DD_SIGN_JUMP) return
        val offset = getAttribute(player, GameAttributes.DRILL_OFFSET, -1)
        val signs = intArrayOf(
            Vars.VARBIT_RE_DRILL_DEMON_SIGN_RUN_1335,
            Vars.VARBIT_RE_DRILL_DEMON_SIGN_SITUP_1336,
            Vars.VARBIT_RE_DRILL_DEMON_SIGN_PUSHUP_1337,
            Vars.VARBIT_RE_DRILL_DEMON_SIGN_JUMP_1338,
        )
        if (offset !in signs || signs.map { getVarbit(player, it) }.toSet() != setOf(1, 2, 3, 4) ||
            getVarbit(player, offset) != task + 1
        ) {
            changeSignsAndAssignTask(player)
        }
    }

    @JvmStatic
    fun cleanup(player: Player) {
        player.locks.unlockTeleport()
        unlock(player)
        teleport(
            player,
            getAttribute(player, RandomEvent.save(), Location.create(3222, 3218, 0)),
            TeleportManager.TeleportType.NORMAL,
        )
        removeAttribute(player, RandomEvent.save())
        removeAttribute(player, GameAttributes.DRILL_TASK)
        removeAttribute(player, GameAttributes.DRILL_OFFSET)
        removeAttribute(player, GameAttributes.DRILL_COUNTER)
        player.interfaceManager.openDefaultTabs()
        player.interfaceManager.setLogoutButtonHidden(false)
    }

    @JvmStatic
    fun animationForTask(task: Int): Animation =
        when (task) {
            DD_SIGN_SITUP -> Animation(Animations.SITUPS_5_2763)
            DD_SIGN_PUSHUP -> Animation(Animations.PUSHUPS_5_2762)
            DD_SIGN_JUMP -> Animation(Animations.STARJUMP_5_2761)
            DD_SIGN_RUN -> Animation(Animations.RUN_ON_SPOT_2764)
            else -> Animation(-1)
        }

    @JvmStatic
    fun reward(player: Player) {
        queueScript(player, 2, QueueStrength.SOFT) {
            val hasHat = CostumeReward.hasEarned(player, Items.CAMO_HELMET_6656)
            val hasShirt = CostumeReward.hasEarned(player, Items.CAMO_TOP_6654)
            val hasPants = CostumeReward.hasEarned(player, Items.CAMO_BOTTOMS_6655)
            when {
                !hasHat -> CostumeReward.earn(player, Items.CAMO_HELMET_6656)
                !hasShirt -> CostumeReward.earn(player, Items.CAMO_TOP_6654)
                !hasPants -> CostumeReward.earn(player, Items.CAMO_BOTTOMS_6655)
                else -> addItemOrDrop(player, Items.COINS_995, 500)
            }
            return@queueScript stopExecuting(player)
        }
    }
}
