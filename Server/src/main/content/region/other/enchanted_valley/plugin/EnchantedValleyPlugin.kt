package content.region.other.enchanted_valley.plugin

import content.data.Quests
import content.data.skill.SkillingTool
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.Entity
import core.game.node.entity.impl.Animator
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import shared.consts.*

/**
 * Handles interactions around the Enchanted Valley region.
 */
class EnchantedValleyPlugin : InteractionListener {

    override fun defineListeners() {

        /*
         * Handles spawn of River troll.
         */

        on(ENCHANTED_V_FISH, IntType.NPC, "lure", "bait") { player, node ->
            val option = getUsedOption(player)

            if (option == "bait" && !inInventory(player, Items.FISHING_ROD_307)) {
                sendDialogue(player, "You need a net to bait these fish.")
                return@on true
            }

            if (option == "lure" && !inInventory(player, Items.SMALL_FISHING_NET_303)) {
                sendDialogue(player, "You need a small net to catch these fish.")
                return@on true
            }

            if (player.getAttribute<Boolean>("enchanted_valley_npc") == true) {
                sendMessage(player, "You already have a creature spawned.")
                return@on true
            }

            sendMessage(player, "You cast out your net...")

            if (player.viewport.region?.id == 12102) {
                val npc = EnchantedValleyNPC(NPCs.MACRO_RIVERTROLLGUARDIAN_8646, node.location, player)
                npc.init()
            } else sendMessage(player, "Nothing interesting happens.")

            return@on true
        }

        /*
         * Handles spawn of Rock golem.
         */

        on(ENCHANTED_V_ROCK, IntType.SCENERY, "mine", "prospect") { player, _ ->
            val tool = SkillingTool.getPickaxe(player)
            if (tool == null) {
                sendDialogueLines(
                    player,
                    "You need a pickaxe to mine this rock. You do not have a pickaxe",
                    "which you have the Mining level to use."
                )
                return@on true
            }

            if (getUsedOption(player) != "prospect") {
                sendMessage(player, "You swing your pickaxe at the rock.")
                player.animate(Animation(tool.animation))
            }
            else
                sendMessage(player, "You examine the rock for ores...")

            if (!inBorders(player, 3023, 4491, 3029, 4494)) {
                sendMessage(player, "Nothing interesting happens.")
                return@on true
            }

            if (player.getAttribute<Boolean>("enchanted_valley_npc") == true) {
                sendMessage(player, "You already have a creature spawned.")
                return@on true
            }

            val npc = EnchantedValleyNPC(NPCs.MACRO_GOLEMGUARDIAN_8648, player.location, player)
            npc.init()
            return@on true
        }

        /*
         * Handles spawn of Tree spirit.
         */

        on(ENCHANTED_V_TREE, IntType.SCENERY, "chop-down") { player, _ ->
            val tool = SkillingTool.getAxe(player)
            if (tool == null) {
                sendDialogue(player, "You lack an axe which you have the Woodcutting level to use.")
                return@on true
            }

            sendMessage(player, "You swing your axe at the tree.")
            player.animate(Animation(tool.animation))

            if (player.getAttribute<Boolean>("enchanted_valley_npc") == true) {
                sendMessage(player, "You already have a creature spawned.")
                return@on true
            }

            val npc = EnchantedValleyNPC(NPCs.TREE_SPIRIT_4470, player.location, player)
            npc.init()
            return@on true
        }
    }

    companion object {
        /**
         * The scenery used for spawning tree spirit.
         */
        private const val ENCHANTED_V_TREE = Scenery.TREE_16265

        /**
         * The scenery used for spawning rock golem.
         */
        private const val ENCHANTED_V_ROCK = Scenery.ROCKS_42366

        /**
         * The fishing spot used for spawning a River troll.
         */
        private const val ENCHANTED_V_FISH = NPCs.MACRO_RIVERTROLLGUARDIAN_FISHINGSPOT_8647
    }

    /**
     * Represents an Enchanted Valley NPC.
     *
     * @param id The NPC id.
     * @param spawnLoc The initial spawn location.
     * @property p The player responsible for spawning this NPC.
     */
    class EnchantedValleyNPC(id: Int, spawnLoc: Location? = null, private val p: Player) : AbstractNPC(id, spawnLoc) {

        override fun init() {
            if (p.getAttribute<Boolean>("enchanted_valley_npc") != true) {
                p.setAttribute("enchanted_valley_npc", true)

                p.logoutListeners["enchanted_valley_npc"] = { pl ->
                    if (isActive) clear()
                    pl.removeAttribute("enchanted_valley_npc")
                }

                location = location ?: Location.getRandomLocation(p.location, 1, true)
                isRespawn = false
                isAggressive = true

                initSpawn()
                super.init()
            }
        }

        /**
         * Performs the spawn effects and initiates combat with the owner.
         */
        private fun initSpawn() {
            when (id) {
                NPCs.MACRO_RIVERTROLLGUARDIAN_8646 -> {
                    visualize(this, -1, shared.consts.Graphics.WATERSPLASH_1_68)
                    p.animate(Animation(Animations.HUMAN_STUMBLE_BACK_CONTINUOUS_1441, Animator.Priority.HIGH))
                    forceMove(p, p.location, p.location.transform(0, -1, 0), 0, 60, Direction.NORTH)
                    sendChat(this, if (hasRequirement(p, Quests.SWAN_SONG.questName, false))
                        "You killed da Sea Troll Queen - you die now!"
                    else "Fishies be mine, leave dem fishies!")
                }

                NPCs.MACRO_GOLEMGUARDIAN_8648 -> {
                    visualize(this, -1, shared.consts.Graphics.SMOKEPUFF_2_86)
                    sendChat(this, "Gerroff da rock!")
                }

                NPCs.TREE_SPIRIT_4470 -> {
                    visualize(this, -1, Graphics(shared.consts.Graphics.ENTANGLE_IMPACT_1_179, 100))
                    sendChat(this, "Leave these woods and never return!")
                }
            }

            this.moveStep()
            attack(p)
        }

        override fun finalizeDeath(killer: Entity) {
            super.finalizeDeath(killer)
            if (killer is Player) {
                p.removeAttribute("enchanted_valley_npc")
            }
        }

        override fun construct(id: Int, location: Location, vararg objects: Any?): AbstractNPC =
            EnchantedValleyNPC(id, location, p)

        override fun getIds(): IntArray = intArrayOf(id)
    }
}
