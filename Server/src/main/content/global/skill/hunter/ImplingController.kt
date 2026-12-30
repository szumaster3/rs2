package content.global.skill.hunter

import content.global.skill.magic.spells.ModernSpells
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.combat.CombatStyle
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.SpellBookManager
import core.game.node.entity.player.link.SpellBookManager.SpellBook
import core.game.node.entity.player.link.audio.Audio
import core.game.node.entity.player.link.quest.QuestJournal
import core.game.node.item.Item
import core.game.system.command.Privilege
import core.game.world.map.Location
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.CollisionStrategyProvider
import core.tools.Log
import core.tools.RandomFunction
import core.tools.secondsToTicks
import kotlin.math.ceil
import kotlin.math.min
import shared.consts.Components
import shared.consts.Graphics
import shared.consts.NPCs
import shared.consts.Sounds

class ImplingController : TickListener, Commands {

    override fun tick() {
        if (--nextCycle > getTicksBeforeNextCycleToDespawn()) {
            return
        }
        if (activeImplings.size > 0) {
            clearSomeImplings(min(activeImplings.size, implingsClearedPerTick))
            return
        }
        generateSpawners()
        nextCycle = secondsToTicks(60 * 30)
    }

    override fun defineCommands() {
        define(
            name = "implings",
            privilege = Privilege.ADMIN,
            usage = "::implings",
            description = "Lists the currently active implings/spawners",
        ) { player, _ ->
            openInterface(player, Components.QUESTJOURNAL_SCROLL_275)
            QuestJournal.clear(player, "Implings")
            for ((index, impling) in activeImplings.withIndex()) {
                var text = "This shouldn't be here -> ${impling.id}"
                if (impling.id < 1028) {
                    val table = ImplingSpawner.forId(impling.id)
                    if (table != null) {
                        text = table.name
                    }
                } else {
                    text = impling.name
                }
                QuestJournal.writeRow(player, index, "$text -> ${impling.location}")
            }
            QuestJournal.finish(player)
        }
    }

    companion object {

        /**
         * Number of implings to clear per server tick.
         */
        val implingsClearedPerTick = 5

        /**
         * Ticks until the next despawn cycle.
         */
        var nextCycle = 0

        /**
         * List of currently active impling NPCs in the world.
         */
        var activeImplings = ArrayList<NPC>()

        /**
         * Clears a specific number of active implings from the world.
         *
         * @param amount the number of implings to clear
         */
        fun clearSomeImplings(amount: Int) {
            for (i in 0 until amount) {
                val impling = activeImplings.removeAt(0)
                poofClear(impling)
            }
        }

        /**
         * Generates spawner NPCs for all impling spawn locations.
         */
        fun generateSpawners() {
            val typeLocations = ImplingSpawnLocations.values()
            for (set in typeLocations) {
                val locations = set.locations
                val type = set.type
                locations.forEach { generateSpawnersAt(it, type) }
            }
        }

        /**
         * Generates impling spawners at a specific location.
         *
         * @param location the location to spawn implings
         * @param type the type of impling to spawn
         */
        fun generateSpawnersAt(location: Location, type: ImplingSpawnTypes) {
            for (i in 0 until type.spawnRolls) {
                val spawner = type.table.roll() ?: continue
                if (spawner == ImplingSpawner.NULL) continue
                val npc = NPC.create(spawner.npcId, location)
                npc.init()
                activeImplings.add(npc)
            }
        }

        /**
         * Calculates how many ticks are remaining before the next despawn cycle.
         *
         * @return number of ticks until the next cycle
         */
        fun getTicksBeforeNextCycleToDespawn(): Int =
            ceil(activeImplings.size / implingsClearedPerTick.toDouble()).toInt()

        /**
         * Deregisters an impling from the active list and optionally despawns it.
         *
         * @param impling the NPC to deregister
         * @param graceful if true, perform a special poof despawn effect; otherwise, remove normally
         * @return always returns true after deregistration
         */
        fun deregister(impling: NPC, graceful: Boolean = false): Boolean {
            activeImplings.remove(impling)
            if (graceful) {
                poofClear(impling)
            } else {
                impling.clear()
            }
            return true
        }
    }

}

class ImplingNPC : NPCBehavior(*Implings.getIds()) {

    override fun onCreation(self: NPC) {
        self.isWalks = true
        self.isNeverWalks = false
    }

    override fun tick(self: NPC): Boolean {
        if (RandomFunction.roll(10)) {
            sendChat(self, "Tee-hee!")
        }
        return true
    }

    override fun onRespawn(self: NPC) {
        if (!isPuroImpling(self)) {
            log(this::class.java, Log.ERR, "Non-puro impling has respawned!")
        }
        playGlobalAudio(self.location, Sounds.II_IMPLING_SPAWN_3722, 1, 0, Audio.defaultAudioRadius)
        sendGraphics(Graphics.II_SMOKEPUFF_ANIM_1119, self.properties.teleportLocation ?: self.location)
    }

    override fun canBeAttackedBy(self: NPC, attacker: Entity, style: CombatStyle, shouldSendMessage: Boolean): Boolean {
        if (attacker !is Player) return false

        if (style != CombatStyle.MAGIC) {
            if (shouldSendMessage) {
                sendMessage(attacker, "You can't do that.")
            }
            return false
        }

        val spellBook = attacker.spellBookManager.spellBook
        if (spellBook != SpellBookManager.SpellBook.MODERN.interfaceId) {
            if (shouldSendMessage) {
                sendMessage(attacker, "The impling is too fast for that.")
            }
            return false
        }

        val spell = attacker.properties.spell ?: return false
        val spellId = spell.spellId
        if (spell.book != SpellBook.MODERN || (spellId != ModernSpells.BIND && spellId != ModernSpells.SNARE && spellId != ModernSpells.ENTANGLE)) {
            if (shouldSendMessage) {
                sendMessage(attacker, "The impling is immune to that magic.")
            }
            return false
        }

        return true
    }

    override fun onDeathFinished(self: NPC, killer: Entity) {
        if (!isPuroImpling(self)) {
            ImplingController.deregister(self)
        } else if (self.originalId != self.id) {
            self.reTransform()

            self.behavior = forId(self.id)
        }
    }

    override fun onDropTableRolled(self: NPC, killer: Entity, drops: ArrayList<Item>) {
        drops.clear()
    }

    override fun getClippingSupplier(self: NPC): ClipMaskSupplier =
        CollisionStrategyProvider.Impling

    private fun isPuroImpling(self: NPC): Boolean =
        self.id in intArrayOf(
            NPCs.II_IMPLING_TYPE_1_MAZE_6055,
            NPCs.II_IMPLING_TYPE_3_MAZE_6057,
            NPCs.II_IMPLING_TYPE_4_MAZE_6058,
            NPCs.II_IMPLING_TYPE_5_MAZE_6059,
            NPCs.II_IMPLING_TYPE_6_MAZE_6060,
            NPCs.II_IMPLING_TYPE_9_MAZE_6063,
            NPCs.II_IMPLING_TYPE_10_MAZE_6064,
            NPCs.II_IMPLING_TYPE_7_MAZE_6061,
            NPCs.II_IMPLING_TYPE_11_MAZE_7846
        )
}

class ImplingSpawnerBehavior : NPCBehavior(*ImplingSpawner.getIds()) {

    override fun onCreation(self: NPC) {
        val isPuro = isPuroSpawner(self)
        val delay = if (isPuro) 120 else 180
        setAttribute(self, "transformTime", getWorldTicks() + secondsToTicks(delay))
        self.setRespawnTicks(3)
        self.isRespawn = isPuro
        self.walkRadius = if (isPuro) 20 else 100
        self.isWalks = true
        self.isNeverWalks = false
        self.isInvisible = true
    }

    override fun onRespawn(self: NPC) {
        if (!isPuroSpawner(self)) {
            log(this::class.java, Log.ERR, "Non-puro spawner has respawned!")
        }
        this.onCreation(self)
    }

    override fun tick(self: NPC): Boolean {
        var transformTime = getAttribute(self, "transformTime", 0)
        if (transformTime != 0 && transformTime <= getWorldTicks()) {
            val table = ImplingSpawner.forId(self.id)?.table ?: return ImplingController.deregister(self)
            val impling = table.roll() ?: return ImplingController.deregister(self)
            val targetId = if (isPuroSpawner(self)) impling.puroId else impling.npcId
            self.transform(targetId)
            self.behavior = forId(self.id)
            self.isInvisible = false
            removeAttribute(self, "transformTime")
            sendGraphics(1119, self.location)
        }
        return true
    }

    override fun getClippingSupplier(self: NPC): ClipMaskSupplier =
        CollisionStrategyProvider.Impling

    private fun isPuroSpawner(self: NPC): Boolean = self.id > 6000
}
