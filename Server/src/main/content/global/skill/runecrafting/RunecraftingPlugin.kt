package content.global.skill.runecrafting

import content.data.Quests
import content.minigame.greatorbproject.GOPSession

import content.global.skill.runecrafting.item.RunePouchPlugin
import content.global.skill.runecrafting.item.Talisman
import content.global.travel.EssenceTeleport.home
import content.global.travel.EssenceTeleport.teleport
import core.api.*
import core.cache.def.impl.ItemDefinition
import core.cache.def.impl.NPCDefinition
import core.cache.def.impl.SceneryDefinition
import core.game.global.action.ClimbActionHandler
import core.game.interaction.OptionHandler
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.Rights
import core.game.node.entity.player.link.TeleportManager
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.plugin.ClassScanner.definePlugin
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Components
import shared.consts.NPCs
import shared.consts.Scenery
import shared.consts.Animations

/**
 * @author Vexia
 */
@Initializable
class RunecraftingPlugin : OptionHandler() {

    override fun newInstance(arg: Any?): Plugin<Any?> {
        addNodes()
        definePlugin(RunePouchPlugin())
        definePlugin(CombinationHandler())
        SceneryDefinition.forId(Scenery.PORTAL_2492).handlers["option:enter"] = this
        NPCDefinition.forId(NPCs.AUBURY_553).handlers["option:teleport"] = this
        NPCDefinition.forId(NPCs.CROMPERTY_2328).handlers["option:teleport"] = this
        SceneryDefinition.forId(Scenery.LADDER_26849).handlers["option:climb"] = this
        SceneryDefinition.forId(Scenery.LADDER_26850).handlers["option:climb"] = this
        SceneryDefinition.forId(Scenery.CRACK_26844).handlers["option:squeeze-through"] = this
        SceneryDefinition.forId(Scenery.CRACK_26845).handlers["option:squeeze-through"] = this
        return this
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        if (!isQuestComplete(player, Quests.RUNE_MYSTERIES.questName) && player.details.rights !== Rights.ADMINISTRATOR) {
            sendMessage(player, "You need to finish the Rune Mysteries Quest in order to do this.")
            return true
        }
        when (node.id) {
            2492 -> {
                home(player, node)
                sendMessage(player, "You step through the portal...")
                return true
            }

            26844, 26845 -> {
                val location = if (node.id == 26845) Location(3309, 4820, 0) else Location(3311, 4817, 0)
                lock(player, 4)
                openOverlay(player, Components.EADGAR_FADE_TO_BLACK_115)
                setMinimapState(player, 2)
                queueScript(player, 4, QueueStrength.SOFT) {
                    setMinimapState(player, 0)
                    teleport(player, location)
                    closeInterface(player)
                    closeOverlay(player)
                    return@queueScript stopExecuting(player)
                }
                return true
            }

            553, 2328, 844 -> {
                teleport((node as NPC), player)
                return true
            }
        }
        when (option) {
            "enter" -> {
                val altar = Altar.forScenery(node.asScenery())
                val session = GOPSession.active
                if (session != null && player in session.participants) {
                    session.removePlayer(player)
                    return true
                }
                teleport(player, altar!!.ruin!!.base, TeleportManager.TeleportType.INSTANT)
            }

            "craft-rune" -> {
                if (node.location == Location(3151, 3484)) {
                    sendMessage(player, "You can only craft Astral runes on Lunar Isle.")
                    return true
                }
                val a = Altar.forScenery((node.asScenery()))
                if (a == Altar.ASTRAL) {
                    if (!hasRequirement(player, Quests.LUNAR_DIPLOMACY.questName)) return false
                }
                player.pulseManager.run(RunecraftPulse(player, null, a!!, false, null))
            }

            "locate" -> {
                val talisman = Talisman.forItem((node.asItem()))
                talisman!!.locate(player)
            }

            "climb" -> {
                when (node.id) {
                    26849 -> ClimbActionHandler.climb(player, Animation(Animations.HUMAN_PICKUPFLOOR_827), Location(3271, 4861, 0))
                    26850 -> ClimbActionHandler.climb(player, Animation(Animations.HUMAN_REACHFORLADDER_828), Location(2452, 3230, 0))
                }
            }
        }
        return true
    }

    private fun addNodes() {
        for (altar in Altar.values()) {
            SceneryDefinition.forId(altar.scenery).handlers["option:craft-rune"] = this
            if (altar.exit != 0) SceneryDefinition.forId(altar.exit).handlers["option:enter"] = this
        }
        for (talisman in Talisman.values()) {
            ItemDefinition.forId(talisman.item).handlers["option:locate"] = this
        }
    }

    override fun isWalk(): Boolean = false

    override fun isWalk(player: Player, node: Node): Boolean = node !is Item
}
