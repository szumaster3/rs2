package content.global.skill.summoning.familiar.dialogue

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.RemoteViewer
import core.game.dialogue.Dialogue
import core.game.dialogue.DialogueInterpreter
import core.game.node.entity.player.Player
import core.plugin.Initializable

/**
 * The Remote view dialogue.
 * @author Vexia
 */
@Initializable
class RemoteViewDialogue : Dialogue {
    private var familiar: Familiar? = null

    override fun newInstance(player: Player?): Dialogue = RemoteViewDialogue(player)

    constructor()
    constructor(player: Player?) : super(player)

    override fun open(vararg args: Any?): Boolean {
        familiar = args[0] as Familiar
        options("North", "East", "South", "West", "Straight up")
        return true
    }

    override fun handle(interfaceId: Int, buttonId: Int): Boolean {
        end()
        val type = RemoteViewer.ViewType.values().getOrNull(buttonId - 1) ?: return true
        val current = familiar ?: return true
        if (!current.isActive || player!!.familiarManager.familiar !== current) return true
        RemoteViewer.create(player, current, current.viewAnimation, type).startViewing()
        return true
    }

    override fun getIds(): IntArray = intArrayOf(DialogueInterpreter.getDialogueKey(RemoteViewer.DIALOGUE_NAME))
}
