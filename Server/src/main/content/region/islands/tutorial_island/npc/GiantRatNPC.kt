package content.region.islands.tutorial_island.npc

import content.data.Quests

import content.data.GameAttributes
import core.api.getAttribute
import core.api.hasStarted
import core.api.produceGroundItem
import core.api.sendNPCDialogue
import core.game.dialogue.Chathead
import core.game.node.entity.Entity
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs

@Initializable
class GiantRatNPC : AbstractNPC {

    constructor() : super(0, null) {
        this.isAggressive = false
    }

    private constructor(id: Int, location: Location) : super(id, location, true)

    override fun init() {
        super.init()
        if (id != NPCs.NEWBIEGIANTRAT_950) return
        isAggressive = false
        getSkills().setLevel(Skills.HITPOINTS, 3)
        getSkills().setStaticLevel(Skills.HITPOINTS, 3)
        getSkills().lifepoints = 3
    }

    override fun construct(id: Int, location: Location, vararg objects: Any, ): AbstractNPC = GiantRatNPC(id, location)

    override fun finalizeDeath(killer: Entity) {
        super.finalizeDeath(killer)
        removeAttribute("tutorial:killing-style")

        if (killer !is Player) {
            return
        }

        if (hasStarted(killer, Quests.WITCHS_POTION.questName)) {
            produceGroundItem(killer, Items.RATS_TAIL_300, 1, getLocation())
        }

        if (id == NPCs.NEWBIEGIANTRAT_950 &&
            !getAttribute(killer, GameAttributes.TUTORIAL_COMPLETE, false) &&
            getAttribute(killer, GameAttributes.TUTORIAL_STAGE, -1) < 50) {
            sendNPCDialogue(
                killer,
                NPCs.NEWBIE_COMBAT_INSTRUCTOR_944,
                "I admire your thirst for violence! Let's have a chat before you kill another one, though, eh?",
                Chathead.ANNOYED,
            )
        }
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.GIANTRAT_86, NPCs.NEWBIEGIANTRAT_950)
}
