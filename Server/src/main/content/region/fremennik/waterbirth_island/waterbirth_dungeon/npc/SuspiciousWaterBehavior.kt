package content.region.fremennik.waterbirth_island.waterbirth_dungeon.npc

import core.api.playAudio
import core.api.sendGraphics
import core.api.stopWalk
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.skill.Skills
import core.game.world.GameWorld
import core.game.world.map.RegionManager
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.CollisionStrategyProvider
import shared.consts.Graphics
import shared.consts.NPCs
import shared.consts.Sounds

class SuspiciousWaterBehavior : NPCBehavior(NPCs.DAGANNOTH_WATER_CREATURE_1X1_INVISIBLE3_2895) {

    companion object {
        private const val ATTR_TRIGGERED = "suspicious_water:triggered"

        private val SPINOLYPS = intArrayOf(
            NPCs.SPINOLYP_2894,
            NPCs.SPINOLYP_2896
        )
    }

    override fun onCreation(self: NPC) {
        self.attributes.remove(ATTR_TRIGGERED)
        self.setWalks(true)
        self.isNeverWalks = false
    }

    override fun getClippingSupplier(self: NPC): ClipMaskSupplier =
        CollisionStrategyProvider.water

    override fun tick(self: NPC): Boolean {
        if (self.attributes[ATTR_TRIGGERED] == true) {
            return false
        }

        if (GameWorld.ticks < self.getAttribute("spinolyp:surface-at", 0)) return true
        val players = RegionManager.getLocalPlayers(self.location, 4)
        if (players.isEmpty()) {
            return true
        }

        val target = players.first()
        self.attributes[ATTR_TRIGGERED] = true

        stopWalk(self)
        sendGraphics(Graphics.WATERSPLASH_1_68, self.location)
        playAudio(target, Sounds.WATERSPLASH_2496)

        val spinolypId = SPINOLYPS.random()


        val origin = self.location.transform(0, 0, 0)
        val health = self.getAttribute("spinolyp:health", 75)
        val retreated = self.getAttribute("spinolyp:retreated", false)
        self.clear()

        val spinolyp = SpinolypNPC(spinolypId, origin)
        spinolyp.init()
        spinolyp.skills.setLevel(Skills.HITPOINTS, health.coerceIn(1, spinolyp.skills.maximumLifepoints))
        spinolyp.setAttribute("spinolyp:retreated", retreated)
        spinolyp.isAggressive = true
        spinolyp.aggressiveHandler.selectTarget()

        return false
    }
}
