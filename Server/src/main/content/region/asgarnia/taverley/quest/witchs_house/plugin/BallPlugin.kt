package content.region.asgarnia.taverley.quest.witchs_house.plugin

import content.data.Quests
import content.global.skill.magic.spells.modern.TelekineticGrabSpell
import content.region.asgarnia.taverley.quest.witchs_house.npc.WitchExperimentNPC
import core.api.inInventory
import core.api.isQuestComplete
import core.api.sendMessage
import core.game.interaction.MovementPulse
import core.game.interaction.Option
import core.game.interaction.PluginInteraction
import core.game.interaction.PluginInteractionManager
import core.game.node.entity.combat.spell.SpellBlocks.register
import core.game.node.entity.impl.PulseType
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Items

/**
 * Represents interaction with Ball.
 * @author Ethan Kyle Millard (March 25, 2020, 8:28 PM)
 */
@Initializable
class BallPlugin : PluginInteraction() {
    @Throws(Throwable::class)
    override fun newInstance(arg: Any?): Plugin<Any> {
        register(TelekineticGrabSpell.SPELL_ID, Item(Items.BALL_2407))
        setIds(intArrayOf(Items.BALL_2407))
        PluginInteractionManager.register(this, PluginInteractionManager.InteractionType.ITEM)
        return this
    }

    override fun handle(
        player: Player,
        item: Item,
        option: Option,
    ): Boolean {
        if (!option.name.equals("take", ignoreCase = true)) return false
        if (isQuestComplete(player, Quests.WITCHS_HOUSE.questName)) return false
        if (player.getAttribute("witchs_house:experiment_killed", false) && !inInventory(player, Items.BALL_2407)) {
            return false
        }
        player.pulseManager.run(
            object : MovementPulse(player, item.location.transform(0, -1, 0)) {
                override fun pulse(): Boolean {
                    handleBall(player)
                    return true
                }
            },
            PulseType.STANDARD,
        )
        return true
    }

    fun handleBall(player: Player) {
        if (player.getAttribute<Boolean>("witchs_house:experiment_killed", false)) {
            if (inInventory(player, Items.BALL_2407)) {
                sendMessage(player, "You already have the ball.")
            }
        } else {
            if (player.getAttribute("witchs-experiment:npc_spawned", false)) {
                sendMessage(player, "Finish fighting the experiment first!")
                return
            }
            val skillsToDecrease =
                intArrayOf(Skills.DEFENCE, Skills.ATTACK, Skills.STRENGTH, Skills.RANGE, Skills.MAGIC)
            for (skill in skillsToDecrease) {
                val level = player.getSkills().getLevel(skill)
                player.getSkills().setLevel(skill, (level - 5).coerceAtLeast(1))
            }
            player.packetDispatch.sendMessage(
                "<col=ff0000>The experiment glares at you, and you feel yourself weaken.</col>",
            )
            WitchExperimentNPC(
                player.getAttribute("witchs_house:experiment_id", 897),
                Location.create(2936, 3463, 0),
                player,
            ).init()
            player.setAttribute("witchs-experiment:npc_spawned", true)
        }
    }

    override fun fireEvent(
        identifier: String,
        vararg args: Any,
    ): Any? = null
}
