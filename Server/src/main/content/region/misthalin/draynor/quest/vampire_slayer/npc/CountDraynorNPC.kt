package content.region.misthalin.draynor.quest.vampire_slayer.npc

import content.data.Quests
import core.api.inInventory
import core.api.sendMessage
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.map.Location
import core.tools.RandomFunction
import shared.consts.Items

/**
 * Handles Count Draynor's combat and quest completion during Vampire Slayer.
 * @author 'Vexia (original VampireSlayerNPC)
 */
class CountDraynorNPC : NPCBehavior(SPAWN_ID, ALTERNATE_ID) {

    override fun onCreation(self: NPC) {
        self.skills.updateHitpoints(40)
        self.skills.setStaticLevel(Skills.HITPOINTS, 40)
        self.skills.setLevel(Skills.HITPOINTS, 40)
        self.faceLocation(Location.create(3078, 9770, 0))
    }

    override fun tick(self: NPC): Boolean {
        val player = self.getAttribute<Player?>("player", null) ?: return true
        if (player.location.getDistance(self.location) >= 16) {
            self.clear()
            return false
        }

        val combat = self.properties.combatPulse
        if (!self.getAttribute("vs-emerging", false) && !combat.isAttacking && !self.animator.isAnimating) {
            combat.attack(player)
        }

        val playerCombat = player.properties.combatPulse
        if (playerCombat.isAttacking && playerCombat.getVictim() == self) {
            if (player.location in CANDLE_LOCATIONS) {
                player.sendChat(FORCE_CHAT[RandomFunction.random(FORCE_CHAT.size)])
                sendMessage(player, "The candles burn your feet!")
            }
            if (!hasStakeAndHammer(player)) {
                self.skills.heal(10)
            }
            if (RandomFunction.random(7) == 2) {
                val limit = if (inInventory(player, Items.GARLIC_1550)) 2 else 12
                self.skills.heal(RandomFunction.random(1, limit))
            }
        }
        return true
    }

    override fun beforeDamageReceived(self: NPC, attacker: Entity, state: BattleState) {
        if (attacker is Player && !hasStakeAndHammer(attacker)) {
            if (state.estimatedHit > -1) {
                state.estimatedHit = 0
            }
            if (state.secondaryHit > -1) {
                state.secondaryHit = 0
            }
        }
    }

    override fun afterDamageReceived(self: NPC, attacker: Entity, state: BattleState) {
        if (attacker is Player && !hasStakeAndHammer(attacker)) {
            self.skills.heal(10)
        }
    }

    override fun getXpMultiplier(self: NPC, attacker: Entity): Double = 0.1


    override fun canBeAttackedBy(self: NPC, attacker: Entity, style: CombatStyle, shouldSendMessage: Boolean): Boolean {
        return attacker is Player && self.getAttribute<Player?>("player", null) == attacker
    }

    override fun onDeathStarted(self: NPC, killer: Entity) {
        self.isRespawn = false
    }

    override fun onDeathFinished(self: NPC, killer: Entity) {
        if (killer !is Player) return
        if (self.getAttribute<Player?>("player", null) != killer) return
        val quest = killer.questRepository.getQuest(Quests.VAMPIRE_SLAYER.questName) ?: return
        if (quest.getStage(killer) != 30) return
        if (inInventory(killer, Items.HAMMER_2347) && killer.inventory.remove(Item(Items.STAKE_1549))) {
            quest.finish(killer)
            sendMessage(killer, "You hammer the stake into the vampire's chest!")
        } else {
            sendMessage(killer, "You're unable to push the stake far enough in!")
        }
    }

    private fun hasStakeAndHammer(player: Player): Boolean =
        inInventory(player, Items.HAMMER_2347) && inInventory(player, Items.STAKE_1549)

    companion object {
        const val SPAWN_ID = 9356
        private const val ALTERNATE_ID = 9357

        private val CANDLE_LOCATIONS = arrayOf(
            Location.create(3076, 9772, 0),
            Location.create(3079, 9772, 0),
            Location.create(3075, 9778, 0),
            Location.create(3080, 9778, 0),
        )

        private val FORCE_CHAT = arrayOf("Eeek!", "Oooch!", "Gah!", "Ow!")
    }
}
