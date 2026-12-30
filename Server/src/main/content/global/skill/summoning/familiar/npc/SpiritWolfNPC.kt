package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.api.playAudio
import core.api.sendMessage
import core.game.activity.CutscenePlugin
import content.region.asgarnia.taverley.quest.wolf_whistle.plugin.SummoningTrainingRoom.FluffyCutscene.FluffyDialogue
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.impl.Projectile
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.path.Pathfinder
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Sounds
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Emperor
 */
@Initializable
class SpiritWolfNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_WOLF_6829) :
    Familiar(owner, id, 600, Items.SPIRIT_WOLF_POUCH_12047, 3, WeaponInterface.STYLE_ACCURATE) {
    private var cutscene: CutscenePlugin? = null

    init {
        if (owner != null) {
            cutscene = owner.getAttribute<Any>("in-cutscene", null) as? CutscenePlugin
        }
    }

    override fun construct(owner: Player, id: Int): Familiar {
        return SpiritWolfNPC(owner, id)
    }

    override fun init() {
        super.init()
        if (cutscene != null) {
            properties.teleportLocation = cutscene!!.base.transform(44, 52, 1)
            faceLocation(cutscene!!.base.transform(42, 53, 1))
            owner.getAttribute<FluffyDialogue?>("wolf-dial", null)?.onWolfSummoned()
        }
    }

    override fun startFollowing() {
        if (cutscene != null) {
            return
        }
        super.startFollowing()
    }

    override fun call(): Boolean {
        if (cutscene != null) {
            return true
        }
        return super.call()
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        if (special.node !is NPC) {
            sendMessage(owner, "You can only target monsters with this special move.")
            return false
        }
        val npc = special.node as NPC
        if (npc.walkRadius > 20) {
            sendMessage(owner, "This monster won't get intimidated by your familiar.")
            return false
        }
        if (cutscene != null) {
            if (npc.id != 6990) {
                sendMessage(owner, "You can't do this right now.")
                return false
            }
            owner.getAttribute<FluffyDialogue?>("wolf-dial", null)?.executeHowl()
            return false
        }
        if (!canAttack(npc)) {
            return false
        }
        visualizeSpecialMove()
        playAudio(owner, Sounds.WOLF_HOWL2_4265)
        faceTemporary(npc, owner, 2)
        super.visualize(Animation.create(Animations.LORE_WOLF_SPECIAL_8293), Graphics(Gfx.LORE_WOLF_HOWL_SPOT_1_1334, 96))
        Projectile.magic(this, npc, 1333, 40, 36, 50, 5).send()
        val origin = Location.create(location)
        Pulser.submit(object : Pulse(2, this, npc) {
            override fun pulse(): Boolean {
                if (!canResolveSpecialTarget(npc, origin, combatStyle)) return true
                npc.faceTemporary(this@SpiritWolfNPC, 2)
                val destination = npc.location.transform(Direction.getLogicalDirection(location, npc.location), 3)
                val path = Pathfinder.find(npc, destination)
                path.walk(npc)
                return true
            }
        })
        return true
    }

    override fun getSpawnLocation(): Location {
        if (cutscene != null) {
            return cutscene!!.base.transform(44, 52, 1)
        }
        return super.getSpawnLocation()
    }

    override fun getIds(): IntArray {
        return intArrayOf(NPCs.LORE_WOLF_6829, NPCs.LORE_WOLF_COMBAT_6830)
    }
}
