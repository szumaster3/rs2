package content.region.kandarin.port_khazard.quest.fight_arena

import content.data.GameAttributes
import content.data.Quests
import content.region.kandarin.port_khazard.quest.fight_arena.plugin.FightArenaPlugin

import core.api.addItemOrDrop
import core.api.getAttribute
import core.api.getVarbit
import core.api.hasAnItem
import core.api.inBank
import core.api.inInventory
import core.api.isQuestComplete
import core.api.removeAttribute
import core.api.rewardXP
import core.api.sendItemZoomOnInterface
import core.api.setAttribute
import core.api.setVarbit
import core.api.submitWorldPulse
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.skill.Skills
import core.game.system.task.Pulse
import core.plugin.Initializable
import shared.consts.Components
import shared.consts.Items
import shared.consts.Vars

@Initializable
class FightArena : Quest(Quests.FIGHT_ARENA) {
    companion object {
        // loc_41498 shares varp 1355 with the lazy guard.
        const val ARMOUR_STAND = 5626
        const val SERVILS = 6163
        const val GENERAL = 6164
        const val OGRE_RELEASED = 6165
        const val SCORPION_RELEASED = 6166
        const val BOUNCER_RELEASED = 6167
        const val JEREMY_SCENE = 6172
        const val JUSTIN_SCENE = 6173
        const val FULL = 1
        const val BODY_MISSING = 2
        const val HELMET_MISSING = 3
        const val EMPTY = 4
        private const val STAND_STATE = "fight-arena:stand"

        fun borrowArmour(player: Player, state: Int) {
            setAttribute(player, STAND_STATE, state)
            setVarbit(player, ARMOUR_STAND, state, true)
            submitWorldPulse(object : Pulse(10, player) {
                override fun pulse(): Boolean {
                    if (getAttribute(player, STAND_STATE, FULL) == state) {
                        removeAttribute(player, STAND_STATE)
                        setVarbit(player, ARMOUR_STAND, FULL, true)
                    }
                    return true
                }
            })
        }
    }

    override fun updateVarps(player: Player) {
        val stage = getStage(player)
        val state = if (stage > 0) getAttribute(player, STAND_STATE, FULL) else 0
        if (state == 0) removeAttribute(player, STAND_STATE)
        if (getVarbit(player, ARMOUR_STAND) != state) setVarbit(player, ARMOUR_STAND, state, true)

        val rescued = stage >= 72 || (stage == 68 && getVarbit(player, SERVILS) == 1)
        syncMorph(player, SERVILS, if (stage >= 100) 2 else if (rescued) 1 else 0)
        syncMorph(player, GENERAL, if (stage in 97..99) 1 else 0)
        syncMorph(player, OGRE_RELEASED, if (rescued) 1 else 0)
        syncMorph(player, SCORPION_RELEASED, if (stage >= 88) 1 else 0)
        if (stage != 89) syncMorph(player, BOUNCER_RELEASED, if (stage >= 91) 1 else 0)
        // After the theft the player needs Talk-to to request replacement keys.
        if (stage in 68..99) syncMorph(player, Vars.VARBIT_QUEST_FIGHT_ARENA_LAZY_GUARD_STATE_5627, 3)
    }

    private fun syncMorph(player: Player, id: Int, value: Int) {
        if (getVarbit(player, id) != value) setVarbit(player, id, value, true)
    }

    override fun reset(player: Player) {
        FightArenaPlugin.clearFight(player)
        removeAttribute(player, STAND_STATE)
        removeAttribute(player, GameAttributes.FIGHT_ARENA_OPTIONAL_KILL)
        setVarbit(player, ARMOUR_STAND, 0, true)
        setVarbit(player, Vars.VARBIT_QUEST_FIGHT_ARENA_LAZY_GUARD_STATE_5627, 0, true)
        for (id in SERVILS..BOUNCER_RELEASED) syncMorph(player, id, 0)
    }

    override fun drawJournal(
        player: Player,
        stage: Int,
    ) {
        super.drawJournal(player, stage)
        var line = 11
        if (stage == 0) {
            line(player, "I can start this quest by speaking to !!Lady Servil?? just", line++)
            line(player, "!!North-West?? of the !!Khazard Port??.", line++)
            line += 1
            line(player, "I must be able to defeat a !!level 137?? enemy.", line++)
            limitScrolling(player, line, true)
            return
        }
        val hasArmour = stage >= 20 || (hasAnItem(player, Items.KHAZARD_HELMET_74).container != null &&
            hasAnItem(player, Items.KHAZARD_ARMOUR_75).container != null)
        val guard = getVarbit(player, Vars.VARBIT_QUEST_FIGHT_ARENA_LAZY_GUARD_STATE_5627)
        val asleep = stage >= 68 || guard == 2
        val freedJeremy = stage >= 72 || (stage == 68 && getVarbit(player, SERVILS) == 1)
        val missingKeys = when {
            stage !in 68..91 || inInventory(player, Items.KHAZARD_CELL_KEYS_76) -> null
            inBank(player, Items.KHAZARD_CELL_KEYS_76) -> "I should retrieve my !!cell keys?? from the bank."
            else -> "I should ask the !!lazy guard?? for spare keys."
        }

        line(player, "I encountered a distraught Lady Servil, who said that her son and", line++, true)
        line(player, "husband had been kidnapped by the !!evil General Khazard??,", line++, true)
        line(player, "and were being forced to fight in his !!fight arena??.", line++, true)
        line++
        line(player, "I headed to the arena to try and find !!Lady Servil's son?? and !!husband??.", line++, stage >= 20)
        if (hasArmour) {
            line++
            line(player, "I found some !!Khazard armour?? in the armoury, on the north-east", line++, true)
            line(player, "edge of town.", line++, true)
        }
        if (stage >= 20) {
            line++
            line(player, "I used it to disguise myself as a guard so I could look around.", line++, true)
        }
        if (stage >= 40) {
            line++
            line(player, "I found Lady Servil's son, !!Jeremy Servil??, in one of the !!prison cells??.", line++, true)
            line(player, "He told me that a bald, fat, !!lazy guard??", line++, true)
            line(player, "with a goatee was in charge of the keys.", line++, true)
        }
        if (stage >= 50) {
            line++
            line(player, "I found the guard Jeremy mentioned.", line++, true)
            line(player, "He said that he'd like a drink, but too much !!Khali brew??", line++, true)
            line(player, "would make him fall asleep.", line++, true)
        }
        if (asleep) {
            line++
            line(player, "I plied the !!lazy guard?? with some !!Khali brew?? and he passed out.", line++, true)
        }
        if (stage >= 68) line(player, "I was able to get !!his keys??.", line++, true)
        if (freedJeremy) {
            line++
            line(player, "I found and !!freed Jeremy??, who told me that !!his father??", line++, true)
            line(player, "had been taken to fight in the !!fight arena??.", line++, true)
            line(player, "We went there to save him.", line++, true)
        }
        if (stage >= 72) {
            line++
            line(player, "I had to fight a !!large ogre?? to stop it killing !!Sir Servil??.", line++, true)
        }
        if (stage >= 88) {
            line(player, "When I'd defeated it, !!General Khazard?? had locked me up.", line++, true)
            line(player, "I spoke to Hengrad in the cells.", line++, true)
        }
        if (stage >= 91) {
            line++
            line(player, "I was led to the !!fight arena?? and forced to", line++, true)
            line(player, "fight a !!Colossal Scorpion??, followed by", line++, true)
            line(player, "!!Khazard's monstrous?? pet dog called !!Bouncer??.", line++, true)
        } else if (stage >= 89) {
            line(player, "I defeated the scorpion.", line++, true)
        }
        if (stage >= 97) {
            line++
            line(player, "!!General Khazard?? released the !!Servils??,", line++, true)
            line(player, "but he was so angry that I'd killed", line++, true)
            line(player, "!!Bouncer?? that he came to fight me himself.", line++, true)
        }
        if (stage >= 98 && getAttribute(player, GameAttributes.FIGHT_ARENA_OPTIONAL_KILL, false)) {
            line(player, "I defeated General Khazard.", line++, true)
        }
        line++

        when {
            stage < 20 && !hasArmour -> {
                line(player, "I need a !!Khazard helmet?? and !!Khazard armour??.", line++)
                line(player, "I should search the !!armoury?? north-east of the arena.", line++)
            }
            stage < 20 -> line(player, "I should wear both pieces and enter the !!prison??.", line++)
            stage < 40 -> line(player, "I need to find !!Jeremy Servil?? in the prison cells.", line++)
            stage < 50 -> line(player, "I should speak to the !!lazy guard?? about the keys.", line++)
            stage < 68 && asleep -> line(player, "I can now !!steal the keys?? from the guard's table.", line++)
            stage < 68 && guard == 1 -> line(player, "I should finish talking to the !!lazy guard??.", line++)
            stage < 68 && inInventory(player, Items.KHALI_BREW_77) ->
                line(player, "I should give the !!Khali brew?? to the lazy guard.", line++)
            stage < 68 && inBank(player, Items.KHALI_BREW_77) ->
                line(player, "I should retrieve my !!Khali brew?? from the bank.", line++)
            stage < 68 -> line(player, "I need to buy !!Khali brew?? from the !!barman??.", line++)
            stage < 72 && !freedJeremy && missingKeys != null -> line(player, missingKeys, line++)
            stage < 72 && !freedJeremy -> line(player, "I should use the !!cell keys?? on Jeremy's cell door.", line++)
            stage < 72 -> line(player, "I must defeat the !!ogre?? to save Sir Servil.", line++)
            stage < 88 -> {
                line(player, "I should speak to !!General Khazard?? in the arena,", line++)
                line(player, "then to !!Hengrad?? in the cells.", line++)
            }
            stage == 88 -> line(player, "I must defeat the !!scorpion?? in the arena.", line++)
            stage == 89 && getVarbit(player, BOUNCER_RELEASED) == 0 ->
                line(player, "I should talk to !!Jeremy Servil?? in the arena.", line++)
            stage < 91 -> line(player, "I must face General Khazard's dog, !!Bouncer??.", line++)
            stage < 97 -> line(player, "I should speak to !!General Khazard?? about the Servils.", line++)
            stage < 100 -> line(player, "I should return to !!Lady Servil?? for my reward.", line++)
            else -> {
                line(player, "I escaped from the arena and returned to Lady Servil", line++, true)
                line(player, "She thanked me profusely and rewarded me for my help.", line++, true)
                line++
                line(player, "<col=FF0000>QUEST COMPLETE!", line, false)
            }
        }
        if ((stage == 68 && freedJeremy) || stage in 72..91) {
            line++
            if (missingKeys != null) line(player, missingKeys, line++)
            line(player, "If I leave, I can use the !!keys?? on Jeremy's cell door", line++)
            line(player, "to return to the fight.", line++)
        }
        limitScrolling(player, line, true)
    }

    override fun finish(player: Player) {
        if (isQuestComplete(player, Quests.FIGHT_ARENA.questName)) return
        FightArenaPlugin.clearFight(player)
        super.finish(player)
        var ln = 10
        sendItemZoomOnInterface(player, Components.QUESTSCROLL_VER3_277, 5, Items.COINS_6964, 230)
        drawReward(player, "2 Quest Points", ln++)
        drawReward(player, "1000 gold coins", ln++)
        drawReward(player, "12,175 Attack XP", ln++)
        drawReward(player, "2,175 Thieving XP", ln)

        rewardXP(player, Skills.ATTACK, 12175.0)
        rewardXP(player, Skills.THIEVING, 2175.0)
        addItemOrDrop(player, Items.COINS_995, 1000)
    }

    override fun newInstance(`object`: Any?): Quest = this
}
