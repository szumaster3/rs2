package content.global.skill.summoning.familiar.npc

import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.api.inBorders
import core.api.sendMessage
import core.game.node.entity.Entity
import core.game.node.entity.combat.ImpactHandler.HitsplatType
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.node.item.GroundItem
import core.game.node.item.GroundItemManager
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.RegionManager
import core.game.world.map.Location
import core.game.world.map.RegionManager.getLocalEntitys
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * Represents the Phoenix NPC (09.01.2009).
 */
@Initializable
class PhoenixNPC @JvmOverloads constructor(owner: Player? = null, id: Int = NPCs.LORE_PHOENIX_8575) :
    Familiar(owner, id, 3000, Items.PHOENIX_POUCH_14623, 5, WeaponInterface.STYLE_CAST) {

    override fun construct(owner: Player, id: Int): Familiar = PhoenixNPC(owner, id)

    private var randomDelay = GameWorld.ticks + 100

    public override fun handleFamiliarTick() {
        super.handleFamiliarTick()
        val player = owner ?: return
        if (randomDelay < GameWorld.ticks && RandomFunction.random(25) == 5) {
            sendChat(FAMILIAR_DIALOGUE.random())
            randomDelay = GameWorld.ticks + RandomFunction.random(30, 60)
        }
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val player = owner ?: return false
        val node = special.node ?: return false

        val inDuelArenaBorders = inBorders(player, 3325, 3198, 3404, 3279)
        if (inDuelArenaBorders) {
            sendMessage(player, "You can't do that right now.")
            return false
        }

        val ashes = node as? GroundItem ?: return false
        val destination = Location.create(ashes.location)
        if (ashes.id != Items.ASHES_592 || ashes.isRemoved || !location.withinDistance(destination, 8)
            || !player.location.withinDistance(destination, 15) || !RegionManager.isTeleportPermitted(destination)
            || GroundItemManager.get(Items.ASHES_592, destination, player) !== ashes) return false

        val missingHealth = (skills.maximumLifepoints - skills.lifepoints).coerceAtLeast(0)
        ashes.isRemoved = true
        GroundItemManager.destroy(ashes)
        visualize(Animation.create(Animations.PHOENIX_FAMILIAR_DEATH_11108), Graphics(Gfx.PHOENIX_FAMILIAR_DEATH_SPOT_1984))
        lock(4)
        GameWorld.Pulser.submit(object : Pulse(4, this, player) {
            override fun pulse(): Boolean {
                if (!isCurrentFamiliar || isInvisible || !player.location.withinDistance(destination, 15)
                    || !RegionManager.isTeleportPermitted(destination)) return true
                teleport(destination)
                skills.heal(skills.maximumLifepoints)
                visualize(Animation.create(Animations.PHOENIX_FAMILIAR_REBIRTH_11104), Graphics(Gfx.PHOENIX_FAMILIAR_REBORN_SPOT_1983))
                sendMessage(player, "The Phoenix rises from the ashes!")
                if (!properties.isMultiZone || !isOwnerAttackable) return true
                var remaining = (49L * missingHealth / skills.maximumLifepoints.coerceAtLeast(1)).toInt().coerceIn(0, 49)
                for (target in getLocalEntitys(destination, 2).filter {
                    kotlin.math.abs(it.location.x - destination.x) <= 1 && kotlin.math.abs(it.location.y - destination.y) <= 1 &&
                        it.location.z == destination.z && it.properties.isMultiZone && canCombatSpecial(it, false)
                }.take(5)) {
                    if (remaining <= 0) break
                    val damage = RandomFunction.random(remaining + 1)
                    target.impactHandler.manualHit(this@PhoenixNPC, damage, HitsplatType.NORMAL)
                    remaining -= damage
                }
                return true
            }
        })

        return true
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_PHOENIX_8575, NPCs.LORE_PHOENIX_COMBAT_8576)

    companion object {
        private val FAMILIAR_DIALOGUE = listOf("Skrooooooooou!", "Skreeeeeeeeeeee!")
    }
}

