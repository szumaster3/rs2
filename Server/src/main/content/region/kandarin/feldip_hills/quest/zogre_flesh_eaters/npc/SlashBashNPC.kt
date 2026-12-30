package content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.npc

import core.game.node.entity.player.link.SpellBookManager.SpellBook
import content.global.skill.magic.spells.ModernSpells
import content.region.kandarin.feldip_hills.quest.zogre_flesh_eaters.plugin.ZogreUtils
import core.api.*
import core.game.node.entity.Entity
import core.game.node.entity.combat.BattleState
import core.game.node.entity.npc.AbstractNPC
import core.game.node.entity.player.Player
import core.game.system.task.Pulse
import core.game.world.GameWorld
import core.game.world.map.Location
import core.plugin.Initializable
import core.tools.RandomFunction
import shared.consts.Graphics
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Vars

@Initializable
class SlashBashNPC(id: Int = 0, location: Location? = null, private val owner: Player? = null) : AbstractNPC(id, location) {

    private var despawnTime = 0

    override fun construct(id: Int, location: Location, vararg objects: Any): AbstractNPC =
        SlashBashNPC(id, location)

    override fun getIds(): IntArray = intArrayOf(NPCs.ZOGRE_SLASH_BASH_2060)

    override fun handleTickActions() {
        super.handleTickActions()
        val p = owner ?: return
        if (p.location.getDistance(location) > 10 || !p.isActive || despawnTime++ > 1030) {
            removeAttribute(p, ZogreUtils.SLASH_BASH_ACTIVE)
            clearLogoutListener(p, "slash-bash")
            clearHintIcon(p)
            poofClear(this)
        }
    }

    override fun checkImpact(state: BattleState) {
        super.checkImpact(state)
        if (state.attacker !is Player) return

        val modifier = when {
            ZogreUtils.isBrutalArrowShot(state) -> 0.5
            state.spell?.book == SpellBook.MODERN && state.spell?.spellId == ModernSpells.CRUMBLE_UNDEAD -> 0.5
            else -> 0.25
        }

        state.estimatedHit = (state.estimatedHit * modifier).toInt()
        if (state.secondaryHit > 0)
            state.secondaryHit = (state.secondaryHit * modifier).toInt()
    }

    override fun finalizeDeath(killer: Entity?) {
        owner?.let {
            removeAttribute(it, ZogreUtils.SLASH_BASH_ACTIVE)
            clearLogoutListener(it, "slash-bash")
            clearHintIcon(it)
        }
        val player = killer as? Player ?: return super.finalizeDeath(killer)
        if ((owner != null && owner != player) || getVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487) !in 8..12) {
            super.finalizeDeath(killer)
            clear()
            return
        }

        produceGroundItem(player, OGRE_ARTIFACT, 1, location)
        produceGroundItem(player, Items.OURG_BONES_4834, RandomFunction.random(1, 3), location)
        produceGroundItem(player, Items.ZOGRE_BONES_4812, RandomFunction.random(1, 2), location)

        setVarbit(player, Vars.VARBIT_QUEST_ZORGE_FLESH_EATERS_PROGRESS_487, 12, true)
        removeAttribute(player, ZogreUtils.SLASH_BASH_ACTIVE)
        clearHintIcon(player)

        super.finalizeDeath(killer)
        clear()
    }

    companion object {
        private const val OGRE_ARTIFACT = Items.OGRE_ARTEFACT_4818

        @JvmStatic
        fun spawnSlashBash(player: Player) {
            val boss = SlashBashNPC(NPCs.ZOGRE_SLASH_BASH_2060, null, player).apply {
                location = Location.getRandomLocation(Location.create(2480, 9445, 0), 2, true)
                isWalks = true
                isNeverWalks = false
                isAggressive = true
                isRespawn = false
            }

            var spawned = false
            registerLogoutListener(player, "slash-bash") {
                removeAttribute(player, ZogreUtils.SLASH_BASH_ACTIVE)
                if (spawned) boss.clear()
            }
            setAttribute(player, ZogreUtils.SLASH_BASH_ACTIVE, true)

            val spawnGraphics = core.game.world.update.flag.context.Graphics(Graphics.SMOKEPUFF_2_86)
            GameWorld.Pulser.submit(object : Pulse(2, boss) {
                override fun pulse(): Boolean {
                    if (!player.isActive || !getAttribute(player, ZogreUtils.SLASH_BASH_ACTIVE, false)) return true
                    visualize(boss, -1, spawnGraphics)
                    boss.init()
                    spawned = true
                    registerHintIcon(player, boss)
                    sendMessage(player, "Something stirs behind you!")
                    boss.attack(player)
                    return true
                }
            })
        }
    }
}
