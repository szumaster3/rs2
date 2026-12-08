package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.gather.woodcutting.WoodcuttingNode
import content.global.skill.summoning.familiar.FamiliarSpecial
import content.global.skill.summoning.familiar.Forager
import core.api.sendMessages
import core.api.walkTo
import core.game.node.entity.player.Player
import core.game.node.entity.skill.SkillBonus
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.item.GroundItemManager
import core.game.node.scenery.Scenery
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Direction
import core.game.world.update.flag.context.Animation
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs
import kotlin.math.floor
import shared.consts.Animations

/**
 * @author Vexia
 * @author Aero
 */
@Initializable
class BeaverNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_BEAVER_6808) :
    Forager(owner, id, 2700, Items.BEAVER_POUCH_12021, 3, *ITEMS) {
    private var multiChop = false

    init {
        boosts.add(SkillBonus(Skills.WOODCUTTING, 2.0))
    }

    override fun construct(owner: Player, id: Int): Familiar {
        return BeaverNPC(owner, id)
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        if (multiChop) return false
        val `object` = special.node as? Scenery ?: return false
        val tree = WoodcuttingNode.forId(`object`.id)
        if (tree == null || tree.isFarming || tree.reward !in CHOP_LOGS) {
            sendMessages(
                owner,
                "This scroll only works on naturally growing, oak, willow, arctic pine",
                "teak, mahogany, maple, yew, and magic trees."
            )
            return false
        }
        if (!`object`.location.withinDistance(getLocation(), 5)) {
            sendMessages(
                owner, "The beaver is a little too far from the tree for the scroll to work - stand", "closer."
            )
            return false
        }
        val dir = Direction.getLogicalDirection(getLocation(), `object`.location)
        if (!walkTo(this, `object`.location.transform(dir), near = true)) return false
        val ticks = 2 + floor(owner.location.getDistance(`object`.location.transform(dir)) * 0.5).toInt()
        owner.lock(ticks)
        multiChop = true
        pulseManager.clear()
        Pulser.submit(object : Pulse(ticks, owner, this) {
            private var chopping = false
            private var counter = 0
            private var received = 0

            override fun pulse(): Boolean {
                if (!isCurrentFamiliar || isInvisible || !`object`.isActive || !location.withinDistance(`object`.location, 3)) return true
                if (!chopping) {
                    chopping = true
                    delay = 1
                    lock(11)
                    owner.lock(11)
                    faceLocation(`object`.location)
                    animate(Animation.create(Animations.LORE_BEAVER_MULTICHOP_7722))
                    return false
                }
                if (++counter > 3 && received < 3 && RandomFunction.random(12) < 4) {
                    val item = Item(tree.reward)
                    if (!owner.inventory.add(item)) GroundItemManager.create(item, owner.location, owner)
                    received++
                }
                return counter >= 11 || received >= 3
            }

            override fun stop() {
                multiChop = false
                super.stop()
            }
        })
        return true
    }

    override fun startFollowing() {
        if (multiChop) {
            return
        }
        super.startFollowing()
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_BEAVER_6808)
    }

    companion object {
        private val ITEMS = arrayOf(
            Item(Items.LOGS_1511),
            Item(Items.ACHEY_TREE_LOGS_2862),
            Item(Items.OAK_LOGS_1521),
            Item(Items.WILLOW_LOGS_1519),
            Item(Items.TEAK_LOGS_6333),
            Item(Items.ARCTIC_PINE_LOGS_10810),
            Item(Items.MAPLE_LOGS_1517),
            Item(Items.MAHOGANY_LOGS_6332),
            Item(Items.EUCALYPTUS_LOGS_12581),
            Item(Items.PLANK_960),
            Item(Items.OAK_PLANK_8778)
        )

        private val CHOP_LOGS = setOf(Items.LOGS_1511, Items.OAK_LOGS_1521, Items.WILLOW_LOGS_1519,
            Items.MAPLE_LOGS_1517, Items.TEAK_LOGS_6333, Items.MAHOGANY_LOGS_6332,
            Items.ARCTIC_PINE_LOGS_10810, Items.EUCALYPTUS_LOGS_12581, Items.YEW_LOGS_1515, Items.MAGIC_LOGS_1513)
    }
}
