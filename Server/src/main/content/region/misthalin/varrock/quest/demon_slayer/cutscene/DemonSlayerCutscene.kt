package content.region.misthalin.varrock.quest.demon_slayer.cutscene

import content.data.Quests

import core.api.*
import core.game.activity.ActivityManager
import core.game.node.entity.Entity
import core.game.node.entity.player.Player
import core.game.world.map.zone.ZoneBorders
import shared.consts.Items

/**
 * @author Vexia
 * @author 'Vexia (original DemonSlayerCutscene.DarkWizardNPC)
 * @author 'Vexia (original DemonSlayerCutscene.DelrithNPC)
 * @author 'Vexia (original DemonSlayerCutscene.DelrithDialoguePlugin)
 * @author 'Vexia (original DemonSlayerCutscene.DenathDialogue)
 */
class DemonSlayerCutscene : MapArea {
    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(ZoneBorders(3222, 3364, 3234, 3375))

    override fun areaEnter(entity: Entity) {
        if (entity !is Player) return

        val alreadyInCutscene = getAttribute(entity, "demon-slayer:cutscene", false)
        val hasSilverlight = inInventory(entity, Items.SILVERLIGHT_2402) || inEquipment(entity, Items.SILVERLIGHT_2402)

        if (getQuestStage(entity, Quests.DEMON_SLAYER.questName) == 30 && !alreadyInCutscene && hasSilverlight) {
            setAttribute(entity, "demon-slayer:cutscene", true)
            ActivityManager.start(entity, "Demon Slayer Cutscene", false)
        }
    }
}
