package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import content.global.skill.summoning.familiar.Forager
import core.api.produceGroundItem
import core.api.sendMessage
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.plugin.Plugin
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Aero (original MacawNPC)
 * @author Vexia (original MacawNPC)
 * @author Vexia (original MacawNPC.MacawDialogue)
 */
@Initializable
class MacawFamiliar(owner: Player? = null, id: Int = NPCs.LORE_MACAW_6851) : Forager(owner, id, 3100, Items.MACAW_POUCH_12071, 12, *HERBS_IDS) {
    private var specialDelay = 0

    override fun construct(owner: Player, id: Int): Familiar = MacawFamiliar(owner, id)

    override fun newInstance(`object`: Any?): Plugin<Any> = super.newInstance(`object`)

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_MACAW_6851, NPCs.LORE_MACAW_RANGED_VIEW_6852)

    override fun specialMove(special: FamiliarSpecial): Boolean {
        if (specialDelay > GameWorld.ticks) {
            sendMessage(owner, "The macaw is too tired to fly for herbs. Try again shortly.")
            return false
        }

        val randomHerb = HERBS_IDS.random()
        animate(Animation.create(Animations.LORE_MACAW_FLY_AWAY_8013))
        graphics(Graphics.create(Gfx.LORE_HERBCALL_DROP_1321), 2)

        val origin = Location.create(location)

        GameWorld.Pulser.submit(object : Pulse(5, this) {
            override fun pulse(): Boolean {
                if (isCurrentFamiliar && !isInvisible &&
                    location.withinDistance(origin, 15) &&
                    location.withinDistance(owner.location, 15)
                ) {
                    produceGroundItem(owner, randomHerb.id, 1, location)
                }
                return true
            }
        })

        specialDelay = GameWorld.ticks + 100
        return true
    }

    companion object {
        private val HERBS_IDS =
            arrayOf(
                Item(Items.GRIMY_GUAM_199),
                Item(Items.GRIMY_RANARR_207),
                Item(Items.GRIMY_MARRENTILL_201),
                Item(Items.GRIMY_AVANTOE_211),
                Item(Items.GRIMY_IRIT_209),
                Item(Items.GRIMY_TARROMIN_203),
                Item(Items.GRIMY_HARRALANDER_205),
                Item(Items.GRIMY_KWUARM_213),
                Item(Items.GRIMY_DWARF_WEED_217),
                Item(Items.GRIMY_CADANTINE_215),
                Item(Items.GRIMY_LANTADYME_2485),
            )
    }
}
