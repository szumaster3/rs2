package core.game.node.entity.skill

import content.data.GameAttributes
import core.api.*
import core.cache.def.impl.DataMap
import core.game.global.Skillcape
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.emote.Emotes
import core.game.world.GameWorld
import core.game.world.update.flag.context.Graphics
import core.tools.DARK_RED
import shared.consts.Components
import shared.consts.Sounds
import shared.consts.Vars
import shared.consts.Graphics as Graphic

/**
 * Handles skill level-up logic for players.
 *
 * Manages:
 *  - Displaying level-up messages and graphics
 *  - Playing jingles and sounds for level-ups
 *  - Handling skill, combat, and total level milestones
 *  - Flashing skill icons in the stats tab
 *  - Awarding skillcapes and emotes
 * @author Emperor
 */
object LevelUp {

    /**
     * Bitmask used for flashing icons per skill level-up.
     */
    private val FLASH_ICONS = intArrayOf(
        1, 4, 2, 64, 8, 16, 32, 32768, 131072, 2048,
        16384, 65536, 1024, 8192, 4096, 256, 128, 512,
        524288, 1048576, 262144, 4194304, 2097152, 8388608, 16777216
    )

    /**
     * Native skill-guide identifiers keyed by server skill index (enum 681).
     */
    private val skillGuideIds: Map<Int, Int> by lazy {
        DataMap.get(681).dataStore.entries.associate { (guideId, stat) -> (stat as Int) to guideId }
    }

    /**
     * Combat and total level milestone thresholds in native enum order.
     */
    private val combatMilestones by lazy { DataMap.get(1473).indexedIntValues() }
    private val totalMilestones by lazy { DataMap.get(1475).indexedIntValues() }

    // Varp 1230 layout, as decoded by varbits 4727–4731 and 5395.
    private const val COMBAT_UNLOCK = 1
    private const val COMBAT_MILESTONE = 1 shl 1
    private const val TOTAL_MILESTONE = 1 shl 2
    private const val GUIDE_SHIFT = 3
    private const val COMBAT_SHIFT = 23
    private const val TOTAL_SHIFT = 27
    private const val COMBAT_INDEX_MASK = 0xF shl COMBAT_SHIFT
    private const val TOTAL_INDEX_MASK = 0x1F shl TOTAL_SHIFT

    /**
     * Range of fireworks graphics used for milestone celebration visuals.
     */
    private val GRAPHIC = Graphic.LEVEL_UP_FIREWORK_PROJ_1_1630..Graphic.UBER_FIREWORK_SPOTANIM_1637

    /**
     * Called when a player levels up a skill.
     *
     * @param player The player who leveled up.
     * @param slot The skill id that leveled up.
     * @param amount The number of levels gained.
     * @param previousCombatLevel The combat level before the skill advancement.
     */
    @JvmStatic
    @JvmOverloads
    fun levelup(player: Player, slot: Int, amount: Int, previousCombatLevel: Int = player.properties.combatLevel) {
        val tutorialComplete = getAttribute(player, GameAttributes.TUTORIAL_COMPLETE, false)
        if (!tutorialComplete && player.getSkills().getStaticLevel(slot) >= 3 && !player.isArtificial) {

            sendMessage(
                player,
                "<col=000080>You've now reached the highest skill level that you can achieve during the tutorial. " +
                        "Once you finish the tutorial, you can advance this skill even further!"
            )
        }

        if (!tutorialComplete) {
            return
        }

        Graphics.send(Graphics(shared.consts.Graphics.LEVELUP_ANIM_199, 100), player.location)
        playJingle(player, getSkillJingle(player, slot))

        val guideId = skillGuideIds[slot] ?: return
        val level = player.skills.getStaticLevel(slot)
        val advancement = handleMilestones(player, slot, amount, previousCombatLevel, guideId)
        setAttribute(player, "/save:levelup:advance:$slot", advancement)
        setVarp(player, Vars.VARP_STATS_TAB_1230, advancement)

        val skillName = Skills.SKILL_NAME[slot]
        val title = advancementTitle(guideId, level)
        sendMessage(player, "$title You have reached level $level.")

        if (slot == Skills.PRAYER) {
            player.getSkills().incrementPrayerPoints(1.0)
        }

        if (getStatLevel(player, slot) == 99 && !player.isArtificial) {
            Skillcape.trim(player)
            if (!hasEmote(player, Emotes.SKILLCAPE)) {
                unlockEmote(player, 39)
            }
            sendMessage(player, core.tools.RED + "Well done! You've achieved the highest possible level in this skill!")
            Graphics.send(Graphics(GRAPHIC.random(), 100, 50), player.location)
        }

        if (player.skills.totalLevel == 2376) {
            Graphics.send(Graphics(GRAPHIC.random(), 100, 50), player.location)
            sendMessage(player, DARK_RED + "Congratulations! You've reached the maximum Total level possible!")
        }

        setAttribute(player, "/save:levelup:$slot", true)
        sendFlashingIcons(player, slot)
        if (player.interfaceManager.chatbox?.id == Components.GAME_INTERFACE_740) {
            sendString(player, "<col=00008B>Congratulations, ${title.replaceFirstChar { it.lowercase() }}", Components.GAME_INTERFACE_740, 0)
            sendString(player, "Your $skillName level is now $level.", Components.GAME_INTERFACE_740, 1)
        }
    }

    /**
     * Returns the native advancement heading (enum 1477 and script 973).
     */
    private fun advancementTitle(guideId: Int, level: Int): String = when {
        guideId == 9 && level == 3 -> "You've just advanced 2 Herblore levels!"
        guideId == 24 && level == 4 -> "You've just advanced 3 Summoning levels!"
        else -> DataMap.get(1477).getString(guideId).orEmpty()
    }

    /**
     * Encodes milestone notifications for the native advancement interface.
     *
     * The client builds the unlock list from its skill definitions and current
     * base levels. The server supplies only the skill and milestone flags.
     * Pending milestones are retained independently for each flashing skill.
     */
    private fun handleMilestones(player: Player, slot: Int, amount: Int, previousCombatLevel: Int, guideId: Int): Int {
        var value = getAttribute(player, "levelup:advance:$slot", guideId shl GUIDE_SHIFT)
        val combatLevel = player.properties.combatLevel
        val combatSkill = slot == Skills.ATTACK || slot == Skills.STRENGTH || slot == Skills.DEFENCE ||
            slot == Skills.RANGE || slot == Skills.MAGIC || slot == Skills.HITPOINTS ||
            slot == Skills.PRAYER || slot == Skills.SUMMONING

        if (combatSkill && combatLevel > previousCombatLevel) {
            value = value or COMBAT_UNLOCK
            val index = combatMilestones.indexOfLast { it > previousCombatLevel && it <= combatLevel }
            if (index >= 0) {
                value = (value and COMBAT_INDEX_MASK.inv()) or COMBAT_MILESTONE or (index shl COMBAT_SHIFT)
                player.skills.combatMilestone = index
                val maximum = if (GameWorld.settings!!.isMembers) 138 else 126
                if (previousCombatLevel < maximum && combatLevel >= maximum) {
                    Graphics.send(Graphics(GRAPHIC.random(), 100, 50), player.location)
                    val message = if (maximum == 126) {
                        "Congratulations! Your Combat level is now 126 - the highest possible Combat level on free worlds!"
                    } else {
                        "Congratulations! Your Combat level is now 138! You've achieved the highest Combat level possible!"
                    }
                    sendMessage(player, message)
                }
            }
        }

        val totalLevel = player.skills.totalLevel
        val index = totalMilestones.indexOfLast { it > totalLevel - amount && it <= totalLevel }
        if (index >= 0) {
            value = (value and TOTAL_INDEX_MASK.inv()) or TOTAL_MILESTONE or (index shl TOTAL_SHIFT)
            player.skills.skillMilestone = index
            playAudio(player, Sounds.FIREWORK_2396, 1)
            Graphics.send(Graphics(GRAPHIC.random(), 100, 50), player.location)
            sendMessage(player, DARK_RED + "Well done! You've reached the total level ${totalMilestones[index]} milestone!")
        }
        return value
    }

    /**
     * Opens interface 741 using the saved advancement state for the selected skill.
     *
     * Script 973 populates the heading, icon, milestones and skill unlocks from
     * varp 1230 and the client's native cache data. Legacy flashing icons without
     * a saved advancement state still open the current skill's unlock list.
     */
    fun openAdvancement(player: Player, slot: Int) {
        val guideId = skillGuideIds[slot] ?: return
        val value = getAttribute(player, "levelup:advance:$slot", guideId shl GUIDE_SHIFT)
        removeAttributes(player, "levelup:$slot", "levelup:advance:$slot")
        sendFlashingIcons(player, -1)
        setVarp(player, Vars.VARP_STATS_TAB_1230, value)
        openInterface(player, Components.STATS_TAB_741)
    }

    /**
     * Sends flashing icons in the stats tab and opens the level-up interface when the chatbox is free.
     *
     * @param player The player.
     * @param slot The skill slot that was leveled.
     */
    @JvmStatic
    fun sendFlashingIcons(player: Player, slot: Int) {
        var value = 0
        for (i in Skills.SKILL_NAME.indices) {
            if (player.getAttribute("levelup:$i", false)) {
                value = value or FLASH_ICONS[i]
            }
        }
        if (slot > -1) {
            val guideId = skillGuideIds[slot] ?: return
            value = value or (guideId shl 26)
            if (!player.interfaceManager.hasChatbox() && player.dialogueInterpreter.dialogue == null) {
                openChatbox(player, Components.GAME_INTERFACE_740)
            }
        }
        setVarp(player, Vars.VARP_IFACE_SKILL_FLASH_ICONS_1179, value)
    }
}
