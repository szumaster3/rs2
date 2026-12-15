package content.global.skill.agility.shortcuts.listeners.swinging

import content.global.skill.agility.AgilityHandler
import content.global.skill.agility.shortcuts.data.TreeSwing
import content.global.skill.agility.shortcuts.forceMoveShortcut
import content.global.skill.agility.shortcuts.hasShortcutLevel
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.skill.Skills
import core.game.node.scenery.SceneryBuilder
import core.game.world.GameWorld
import core.game.world.update.flag.context.Animation
import shared.consts.Animations
import shared.consts.Items
import shared.consts.Scenery
import shared.consts.Sounds

/**
 * Handles fixed and player-tied rope swings.
 */
class TreeSwingListener : InteractionListener {
    override fun defineListeners() {
        onUseWith(IntType.SCENERY, Items.ROPE_954, Scenery.BRANCH_2326) { player, rope, target ->
            val branch = target.asScenery()
            if (!branch.isActive) return@onUseWith true

            if (!inInventory(player, Items.ROPE_954, 1)) {
                sendMessage(player, "You need a rope to do that.")
                return@onUseWith true
            }

            if (getStatLevel(player, Skills.AGILITY) < 10) {
                sendDialogue(player, "You need an Agility level of 10 to negotiate this obstacle.")
                return@onUseWith true
            }

            if (!removeItem(player, rope.asItem())) return@onUseWith true
            if (!SceneryBuilder.replace(branch, branch.transform(Scenery.ROPESWING_2325))) {
                addItemOrDrop(player, Items.ROPE_954)
                return@onUseWith true
            }
            playGlobalAudio(player.location, Sounds.TIGHTROPE_2495)
            animate(player, Animations.HUMAN_THROWROPE_UP_775, true)
            sendMessage(player, "You tie the rope to the tree...")
            return@onUseWith true
        }

        for (swing in TreeSwing.values()) {
            on(swing.id, IntType.SCENERY, "swing-on") { player, node ->
                val mossGiant = swing == TreeSwing.MOSS_WEST || swing == TreeSwing.MOSS_EAST
                if (mossGiant && !hasShortcutLevel(player, 10)) return@on true
                if (!player.location.withinDistance(node.location, swing.reach)) {
                    sendMessage(player, if (mossGiant) "You can't reach that." else "You cannot do that from here.")
                    return@on true
                }
                if (AgilityHandler.delay > GameWorld.ticks) {
                    sendMessage(player, "The rope is being used.")
                    return@on true
                }

                if (mossGiant) {
                    playAudio(player, Sounds.SWING_ACROSS_2494)
                } else {
                    faceLocation(player, swing.end)
                    playGlobalAudio(player.location, Sounds.SWING_ACROSS_2494, 1)
                }
                animateScenery(player, node.asScenery(), 497, true)
                AgilityHandler.delay = GameWorld.ticks + 2
                forceMoveShortcut(player, player.location, swing.end, Animation(Animations.FEVER_PLAYER_ROPE_SWING_LAND_SUCCESS_3130)) {
                    if (swing.experience > 0.0) player.skills.addExperience(Skills.AGILITY, swing.experience, true)
                    sendMessage(player, "You skillfully swing across.")
                    AgilityHandler.setObstacleFlag(player, 0)
                    if (mossGiant) finishDiaryTask(player, DiaryType.KARAMJA, 0, 1)
                }

                return@on true
            }
        }
    }

    override fun defineDestinationOverrides() {
        for (swing in TreeSwing.values()) {
            setDest(IntType.SCENERY, intArrayOf(swing.id), "swing-on") { _, _ -> swing.start }
        }
    }
}
