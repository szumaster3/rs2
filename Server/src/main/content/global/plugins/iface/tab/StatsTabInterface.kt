package content.global.plugins.iface.tab

import core.api.*
import core.game.interaction.InterfaceListener
import core.game.interaction.InterfaceOperation
import core.game.node.entity.player.Player
import core.game.node.entity.skill.LevelUp
import core.game.node.entity.skill.Skills
import shared.consts.Components
import shared.consts.Vars

/**
 * Represents the plugin used to handle the skilling tab.
 * @author Vexia, Splinter
 */
class StatsTabInterface : InterfaceListener {
    override fun defineInterfaceListeners() {
        onNative(Components.STATS_320) { player, _, operation, buttonID, slot, _ ->
            if (slot != -1) return@onNative false
            val config = skillMap[buttonID] ?: return@onNative false
            if (operation == InterfaceOperation.OP2) {
                ObjectiveInterface.promptSkill(player, config)
                return@onNative true
            }
            if (operation != InterfaceOperation.OP1) return@onNative false
            setAttribute(player, "skillMenu", config.configID)

            if (getAttribute(player, "levelup:${config.skillID}", false)) {
                removeAttributes(player, "levelup:${config.skillID}")
                LevelUp.sendFlashingIcons(player, -1)
                setVarp(player, Vars.VARP_STATS_TAB_1230, ADVANCE_CONFIGS[config.skillID])
                openInterface(player, Components.STATS_TAB_741)
            } else {
                openSkillGuide(player, config.configID)
            }
            true
        }

        onNative(Components.SKILL_GUIDE_V2_499) { player, _, operation, buttonID, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1 || buttonID !in 10..25) return@onNative false
            setVarbit(player, Vars.VARBIT_SKILL_MENU_BUTTON_3289, buttonID - 10)
            true
        }

        onNative(Components.STATS_TAB_741, 10) { player, _, operation, _, slot, _ ->
            if (operation != InterfaceOperation.OP1 || slot != -1) return@onNative false
            val config = getAttribute(player, "skillMenu", -1)
            if (config > 0) openSkillGuide(player, config)
            true
        }
    }

    private fun openSkillGuide(player: Player, config: Int) {
        // Varp 965 carries the skill in bits 0–9 and the subsection in bits 10–14.
        setVarp(player, Vars.VARP_ADVANCED_CONFIG_965, config)
        openInterface(player, Components.SKILL_GUIDE_V2_499)
    }

    companion object {
        val skillMap = HashMap<Int, SkillConfig>()
        val ADVANCE_CONFIGS =
            intArrayOf(9, 40, 17, 49, 25, 57, 33, 641, 659, 664, 121, 649, 89, 114, 107, 72, 64, 80, 673, 680, 99, 698, 689, 705)

        init {
            for (skill in SkillConfig.values()) {
                skillMap[skill.buttonID] = skill
            }
        }

        enum class SkillConfig(val buttonID: Int, val configID: Int, val skillID: Int) {
            ATTACK(123, 1, Skills.ATTACK),
            STRENGTH(124, 2, Skills.STRENGTH),
            DEFENCE(125, 5, Skills.DEFENCE),
            RANGE(126, 3, Skills.RANGE),
            PRAYER(127, 7, Skills.PRAYER),
            MAGIC(128, 4, Skills.MAGIC),
            RUNECRAFT(129, 12, Skills.RUNECRAFTING),
            HITPOINTS(131, 6, Skills.HITPOINTS),
            AGILITY(132, 8, Skills.AGILITY),
            HERBLORE(133, 9, Skills.HERBLORE),
            THIEVING(134, 10, Skills.THIEVING),
            CRAFTING(135, 11, Skills.CRAFTING),
            FLETCHING(136, 19, Skills.FLETCHING),
            SLAYER(137, 20, Skills.SLAYER),
            MINING(139, 13, Skills.MINING),
            SMITHING(140, 14, Skills.SMITHING),
            FISHING(141, 15, Skills.FISHING),
            COOKING(142, 16, Skills.COOKING),
            FIREMAKING(143, 17, Skills.FIREMAKING),
            WOODCUTTING(144, 18, Skills.WOODCUTTING),
            FARMING(145, 21, Skills.FARMING),
            CONSTRUCTION(130, 22, Skills.CONSTRUCTION),
            HUNTER(138, 23, Skills.HUNTER),
            SUMMONING(146, 24, Skills.SUMMONING),
        }
    }
}
