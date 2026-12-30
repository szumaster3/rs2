package content.region.misthalin.lumbridge.quest.restless_ghost

import content.data.Quests

import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.skill.Skills
import core.plugin.Initializable
import shared.consts.Components
import shared.consts.Items
import shared.consts.Vars

/**
 * @author Vexia
 */
@Initializable
class RestlessGhost : Quest(Quests.THE_RESTLESS_GHOST) {
    /**
     * Native quest progress used by the quest list and objective map elements.
     */
    override fun getConfig(player: Player, stage: Int): IntArray = intArrayOf(
        107, when {
            stage <= 0 -> 0
            stage >= 100 -> 5
            else -> (stage / 10).coerceIn(1, 4)
        }
    )

    override fun drawJournal(
        player: Player,
        stage: Int,
    ) {
        super.drawJournal(player, stage)
        var line = 11

        when (stage) {
            0 -> {
                line(player, "I can start this quest by speaking to !!Father Aereck?? in the", line++)
                line(player, "!!church?? east of !!Lumbridge Castle??.", line++)
            }
            10 -> {
                line(player, "I can start this quest by speaking to Father Aereck in the", line++, true)
                line(player, "church east of Lumbridge Castle, in the centre of Lumbridge.", line++, true)
                line++
                line(player, "I should find !!Father Urhney??, who is an expert on !!ghosts??.", line++)
                line(player, "He lives in a !!shack?? in the south of !!Lumbridge Swamp??,", line++)
                line(player, "near the coastline.", line++)
            }
            20 -> {
                line(player, "I should find Father Urhney, who is an expert on ghosts.", line++, true)
                line(player, "He lives in a shack in the south of Lumbridge Swamp,", line++, true)
                line(player, "near the coastline.", line++, true)
                line++
                line(player, "I should talk to the !!ghost?? in the coffin south of Lumbridge", line++)
                line(player, "church to find out why it is haunting the !!graveyard??, near", line++)
                line(player, "the coastline. I must make sure to wear my ghostspeak", line++)
                line(player, "amulet when doing so.", line++)
            }
            30 -> {
                line(player, "I should talk to the ghost in the coffin south of Lumbridge", line++, true)
                line(player, "church to find out why it is haunting the graveyard.", line++, true)
                line(player, "I must make sure to wear my ghostspeak amulet when doing so.", line++, true)
                line++
                line(player, "I should go and search the !!mining spot?? on the coast", line++)
                line(player, "!!south of Lumbridge?? for the !!ghost's skull??.", line++)
            }
            40 -> {
                line(player, "I should take the !!skull?? back to the !!ghost?? in the graveyard", line++)
                line(player, "south of Lumbridge church so it can rest in peace.", line++)
            }
            100 -> {
                line(player, "I should go and search the Mining spot south of Lumbridge", line++, true)
                line(player, "for the ghost's skull.", line++, true)
                line++
                line(player, "I should take the skull back to the ghost so it can rest", line++, true)
                line(player, "in peace.", line++, true)
                line++
                line(player, "<col=FF0000>QUEST COMPLETE!</col>", line++)
                if (!getAttribute(player, BONES_CLAIMED, true)) {
                    line++
                    line(player, "If I return to the !!priest??, maybe he'll give me !!more rewards??...", line++)
                }
            }
        }
        limitScrolling(player, line, stage == 0)
    }

    override fun finish(player: Player) {
        super.finish(player)
        drawReward(player, Items.MUDDY_SKULL_553)
        drawReward(player, "1 Quest Point", 10)
        drawReward(player, "125 Prayer XP", 11)
        drawReward(player, "5 Ancient bones", 12)
        sendString(player, "You have completed ${Quests.THE_RESTLESS_GHOST.questName}!", Components.QUESTSCROLL_VER3_277, 4)
        rewardXP(player, Skills.PRAYER, 125.0)
        setAttribute(player, "/save:$BONES_CLAIMED", false)
        removeAttribute(player, CUTSCENE_PENDING)
        closeChatBox(player)
        setVarp(player, Vars.VARP_RESTLESS_GHOST_728, 31, true)
        removeAttribute(player, "restless-ghost:urhney")
    }

    companion object {
        const val BONES_CLAIMED = "restless-ghost:bones-claimed"
        const val CUTSCENE_PENDING = "restless-ghost:cutscene-pending"
        const val GRAVESTONE_EXPLAINED = "restless-ghost:gravestone-explained"
    }

    override fun newInstance(`object`: Any?): Quest = this
}
