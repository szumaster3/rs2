package content.global.skill.summoning.familiar.npc

import content.data.consumables.Consumables
import content.global.skill.cooking.CookableItems
import content.global.skill.gather.fishing.Fish
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.summoning.familiar.FamiliarSpecial
import core.game.interaction.NodeUsageEvent
import core.game.interaction.UseWithHandler
import core.game.node.entity.combat.DeathTask
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.impl.Projectile
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.world.GameWorld
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import core.plugin.Initializable
import core.plugin.Plugin
import core.tools.RandomFunction
import shared.consts.Items
import shared.consts.NPCs
import shared.consts.Animations
import shared.consts.Graphics as Gfx

/**
 * @author Aero
 * @author Vexia
 */
@Initializable
class BunyipNPC : Familiar {

    companion object {
        private val FISH = intArrayOf(Items.RAW_SHRIMPS_317, Items.RAW_SARDINE_327, Items.RAW_KARAMBWANJI_3150, Items.RAW_HERRING_345, Items.RAW_ANCHOVIES_321, Items.RAW_MACKEREL_353, Items.RAW_TROUT_335, Items.RAW_COD_341, Items.RAW_PIKE_349, Items.SLIMY_EEL_3379, Items.RAW_SALMON_331, Items.FROG_SPAWN_5004, Items.RAW_TUNA_359, Items.RAW_RAINBOW_FISH_10138, Items.RAW_CAVE_EEL_5001, Items.RAW_LOBSTER_377, Items.RAW_BASS_363, Items.RAW_SWORDFISH_371, Items.RAW_LAVA_EEL_2148, Items.RAW_MONKFISH_7944, Items.RAW_KARAMBWAN_3142, Items.RAW_SHARK_383, Items.RAW_SEA_TURTLE_395, Items.RAW_MANTA_RAY_389, Items.RAW_CRAYFISH_13435, Items.RAW_GIANT_CARP_338)
    }

    private var lastHeal: Int = 0

    constructor() : this(null, NPCs.LORE_BUNYIP_6813)

    constructor(owner: Player?, id: Int) : super(owner, id, 4400, Items.BUNYIP_POUCH_12029, 3, WeaponInterface.STYLE_ACCURATE) {
        setLastHeal()
    }

    override fun construct(owner: Player?, id: Int): Familiar = BunyipNPC(owner, id)

    override fun handleFamiliarTick() {
        if (GameWorld.ticks < lastHeal) return
        setLastHeal()
        val player = owner ?: return
        if (isInvisible || !player.isActive || DeathTask.isDead(player) || player.skills.lifepoints <= 0) return
        if (player.skills.lifepoints < player.skills.maximumLifepoints) {
            player.graphics(Graphics.create(Gfx.LORE_SPINNER_HEAL_SPOT_1507), 1)
            player.skills.heal(2)
        }
    }

    override fun isPoisonImmune(): Boolean = true

    private fun setLastHeal() {
        lastHeal = GameWorld.ticks + 25
    }

    override fun specialMove(special: FamiliarSpecial): Boolean {
        val player = owner ?: return false
        val item = special.item ?: return false
        val cooking = CookableItems.forId(item.id)
        val consumable = cooking?.let { Consumables.getConsumableById(it.cooked)?.consumable }
        if (Fish.forItem(item) == null || item.id !in FISH || cooking == null || consumable == null) {
            player.sendMessage("You can't use this special on an object like that.")
            return false
        }
        if (player.skills.getLevel(Skills.COOKING) < cooking.level) {
            player.sendMessage("You need a Cooking level of at least ${cooking.level} in order to do that.")
            return false
        }
        val healing = consumable.getHealthEffectValue(player)
        if (healing <= 0 || !player.inventory.remove(Item(item.id, 1))) return false
        animate(Animation.create(Animations.LORE_BUNYIP_SPECIAL_7747))
        graphics(Graphics.create(Gfx.LORE_BUNYIP_SPECIAL_SPOTANIM_1481))
        player.skills.heal(healing)
        return true
    }

    override fun visualizeSpecialMove() {
        owner?.visualize(Animation.create(Animations.LORE_HUMAN_ANIMAL_SPECIAL_7660), Graphics.create(Gfx.LORE_HUMAN_ANIMAL_SPECIAL_SPOT_1316))
    }

    override fun configureFamiliar() {
        val handler = object : UseWithHandler(*FISH) {
            override fun newInstance(arg: Any?): Plugin<Any> = this

            override fun handle(event: NodeUsageEvent): Boolean {
                val player = event.player
                val familiar = event.usedWith as? BunyipNPC ?: return false
                if (!player.familiarManager.isOwner(familiar) || !familiar.isActive || familiar.isInvisible) return true
                val item = event.usedItem ?: return false
                val cooking = CookableItems.forId(item.id) ?: return false
                val consumable = Consumables.getConsumableById(cooking.cooked)?.consumable ?: return false
                val healing = consumable.getHealthEffectValue(player)
                if (healing <= 0) return false
                val runes = Item(Items.WATER_RUNE_555, RandomFunction.random(1, healing))
                if (!player.inventory.remove(Item(item.id, 1))) return false
                player.lock(1)
                player.animate(Animation.create(Animations.HUMAN_CHINCHOMPA_ATTACK_2779))
                Projectile.create(player, familiar, 1435).send()
                player.inventory.add(runes)
                player.sendMessage("The bunyip transmutes the fish into some water runes.")
                return true
            }
        }
        for (id in ids) UseWithHandler.addHandler(id, UseWithHandler.NPC_TYPE, handler)
    }

    override fun getIds(): IntArray = intArrayOf(NPCs.LORE_BUNYIP_6813, NPCs.LORE_BUNYIP_COMBAT_6814)
}
