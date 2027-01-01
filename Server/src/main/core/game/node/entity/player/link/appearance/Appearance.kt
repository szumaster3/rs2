package core.game.node.entity.player.link.appearance

import content.global.activity.circus.CircusActivityPlugin
import core.cache.def.impl.DataMap
import core.cache.def.impl.NPCDefinition
import core.cache.def.impl.Struct
import core.game.container.impl.EquipmentContainer
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.impl.Animator.Priority
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.system.config.ItemConfigParser
import core.game.world.update.flag.context.Animation
import com.google.gson.JsonObject
import shared.consts.Animations
import shared.consts.Items
import shared.consts.NPCs

/**
 * Stores player appearance and prepares the appearance block.
 *
 * @author Emperor
 * @author Vexia
 */
class Appearance(val player: Player) {
    val animationCache = AppearanceCache.ANIMATIONS.copyOf()
    val bodyParts = IntArray(12)
    var appearanceCache: Array<BodyPart> = Gender.MALE.generateCache()
        private set
    var gender: Gender = Gender.MALE
        set(value) {
            field = value
            appearanceCache = value.generateCache()
        }
    private var transformation = -1
    var npcId: Int = -1
        private set
    private var renderAnimationId = DEFAULT_BAS
    var isRidingMinecart = false
    var isHideShield = false
    var skullIcon = -1
    var headIcon = -1

    val isMale: Boolean get() = gender == Gender.MALE
    val isNpc: Boolean get() = npcId != -1
    val hair: BodyPart get() = appearanceCache[AppearanceCache.HAIR]
    val beard: BodyPart get() = appearanceCache[AppearanceCache.FACIAL_HAIR]
    val torso: BodyPart get() = appearanceCache[AppearanceCache.TORSO]
    val arms: BodyPart get() = appearanceCache[AppearanceCache.ARMS]
    val wrists: BodyPart get() = appearanceCache[AppearanceCache.WRISTS]
    val skin: BodyPart get() = wrists
    val legs: BodyPart get() = appearanceCache[AppearanceCache.LEGS]
    val feet: BodyPart get() = appearanceCache[AppearanceCache.FEET]

    /**
     * Restores the persisted seven-part appearance without changing its storage format.
     */
    fun parse(appearance: JsonObject) {
        gender = gender.asByte(appearance.get("gender").asString.toByte())
        val parts = appearance.getAsJsonArray("appearance_cache")
        for (i in appearanceCache.indices) appearanceCache[i].parse(parts.get(i).asJsonObject)
    }

    /**
     * Applies or removes an NPC appearance and its combat properties.
     */
    fun transformNPC(id: Int) {
        transformation = id
        setAnimations()
        if (id == -1) {
            player.setSize(1)
            val anims = player.equipment.get(EquipmentContainer.SLOT_WEAPON)?.definition
                ?.getConfiguration(ItemConfigParser.ATTACK_ANIMS, WeaponInterface.DEFAULT_ANIMS)
                ?: WeaponInterface.DEFAULT_ANIMS
            val index = player.settings.attackStyleIndex.takeIf { it in anims.indices } ?: 0
            player.properties.attackAnimation = anims[index]
            player.properties.defenceAnimation = Animation(Animations.HUMAN_BLUNT_DEF_404)
            player.properties.deathAnimation = Animation(Animations.HUMAN_THROWING_WEAPON_9055, Priority.HIGH)
        } else {
            val def = NPCDefinition.forId(id)
            player.setSize(def.size)
            def.getCombatAnimation(0)?.let { player.properties.attackAnimation = it }
            def.getCombatAnimation(3)?.let { player.properties.defenceAnimation = it }
            def.getCombatAnimation(4)?.let { player.properties.deathAnimation = it }
        }
        sync()
    }

    /**
     * Selects the base animation set independently of legacy sequence configuration.
     */
    fun setAnimations() {
        npcId = if (transformation != -1) transformation else when (player.equipment.getAsId(EquipmentContainer.SLOT_HAT)) {
            Items.BEDSHEET_4284 -> NPCs.AHOY_GHOST_DISGUISE_1707
            Items.BEDSHEET_4285 -> NPCs.AHOY_GHOST_DISGUISE_GREEN_1708
            else -> -1
        }
        if (!isNpc) {
            val weapon = player.equipment.get(EquipmentContainer.SLOT_WEAPON)
            isRidingMinecart = false
            val def = weapon?.definition
            setDefaultAnimations()
            if (def != null) {
                renderAnimationId = def.renderAnimationId
                standAnimation = def.getConfiguration(ItemConfigParser.STAND_ANIM, 0x328)
                standTurnAnimation = def.getConfiguration(ItemConfigParser.STAND_TURN_ANIM, 0x337)
                walkAnimation = def.getConfiguration(ItemConfigParser.WALK_ANIM, 0x333)
                runAnimation = def.getConfiguration(ItemConfigParser.RUN_ANIM, 0x338)
                turn180 = def.getConfiguration(ItemConfigParser.TURN180_ANIM, 0x334)
                turn90cw = def.getConfiguration(ItemConfigParser.TURN90CW_ANIM, 0x335)
                turn90ccw = def.getConfiguration(ItemConfigParser.TURN90CCW_ANIM, 0x336)
                if (weapon?.id == Items.GNOMECOPTER_12842) setCopterSequences()
            }
        } else {
            val def = NPCDefinition.forId(npcId)
            renderAnimationId = def.renderAnimationId
            standAnimation = def.standAnimation
            val turn = def.turnAnimation.takeIf { it > 0 } ?: def.walkAnimation
            standTurnAnimation = turn
            walkAnimation = def.walkAnimation
            runAnimation = def.walkAnimation
            turn180 = def.turn180Animation.takeIf { it > 0 } ?: turn
            turn90cw = def.turnCWAnimation.takeIf { it > 0 } ?: turn
            turn90ccw = def.turnCCWAnimation.takeIf { it > 0 } ?: turn
        }
    }

    /**
     * Applies a legacy BAS override; null restores the equipment-dependent set.
     */
    fun setAnimations(anim: Animation?) {
        if (anim == null) setAnimations() else renderAnimationId = anim.id
        sync()
    }

    /**
     * Applies a native base animation set identifier.
     */
    fun setRenderAnimation(basId: Int) {
        renderAnimationId = basId
        sync()
    }

    /**
     * Queues an appearance mask for the next update.
     */
    fun sync() = player.updateAppearance()

    /**
     * Copies appearance values without sharing mutable body parts.
     */
    fun copy(appearance: Appearance) {
        if (appearance === this) return
        gender = appearance.gender
        for (i in appearanceCache.indices) {
            val part = appearance.appearanceCache[i]
            appearanceCache[i] = BodyPart(part.look, part.color)
        }
        appearance.animationCache.copyInto(animationCache)
        renderAnimationId = appearance.renderAnimationId
    }

    /**
     * Encodes an equipment index using the native equipment discriminator.
     */
    fun drawItem(part: Int, item: Item) {
        val equipId = item.definition.equipId
        bodyParts[part] = if (equipId in 0 until 0x7fff) equipId + 0x8000 else 0
    }

    /**
     * Encodes an identity kit, excluding the legacy absent-kit sentinel.
     */
    fun drawClothes(part: Int, clothesId: Int) {
        bodyParts[part] = if (clothesId != 1000 && clothesId in 0 until 0x7f00) clothesId + 0x100 else 0
    }

    /**
     * Clears a wire appearance slot.
     */
    fun clearBodyPart(part: Int) {
        bodyParts[part] = 0
    }

    /**
     * Selects the covered hairstyle using native item and hairstyle parameters.
     */
    fun flagHatClipping(item: Item? = player.equipment.get(EquipmentContainer.SLOT_HAT)) {
        val hat = item?.definition ?: return
        val variant = when {
            hat.getParam(624, 0) != 0 -> 1
            hat.getParam(625, 0) != 0 -> 2
            else -> 0
        }
        if (variant == 0) {
            drawClothes(8, hair.look)
            return
        }
        val styles = if (isMale) maleHair else femaleHair
        drawClothes(8, styles[hair.look]?.get(variant) ?: hair.look)
    }

    /**
     * Resolves the twelve appearance slots from equipment and identity kits.
     */
    fun prepareBodyData(player: Player) {
        if (player.renderInfo.preparedAppearance()) return
        player.renderInfo.setPreparedAppearance(true)
        val equipment = player.equipment
        val acrobat = CircusActivityPlugin.wearsAcrobatCostume(player)
        val performanceWeapon = CircusActivityPlugin.performanceWeapon(player)
        val costume = if (isMale) 13677 else 13681
        val chest = if (acrobat) Item(costume) else equipment.get(EquipmentContainer.SLOT_CHEST)
        val shield = if (acrobat || performanceWeapon != null) null else equipment.get(EquipmentContainer.SLOT_SHIELD)
        val equippedLegs = if (acrobat) Item(costume + 1) else equipment.get(EquipmentContainer.SLOT_LEGS)
        val hat = if (acrobat) Item(costume + 3) else equipment.get(EquipmentContainer.SLOT_HAT)
        val hands = if (acrobat) null else equipment.get(EquipmentContainer.SLOT_HANDS)
        val equippedFeet = if (acrobat) Item(costume + 2) else equipment.get(EquipmentContainer.SLOT_FEET)
        val cape = if (acrobat) null else equipment.get(EquipmentContainer.SLOT_CAPE)
        val amulet = if (acrobat) null else equipment.get(EquipmentContainer.SLOT_AMULET)
        val weapon = if (acrobat) null else performanceWeapon ?: equipment.get(EquipmentContainer.SLOT_WEAPON)
        val castleWarsHood = cape?.id == Items.HOODED_CLOAK_4041 || cape?.id == Items.HOODED_CLOAK_4042
        fun draw(slot: Int, item: Item?, fallback: Int = -1) {
            if (item != null) drawItem(slot, item) else drawClothes(slot, fallback)
        }
        draw(0, hat)
        draw(1, cape)
        draw(2, amulet)
        if (isRidingMinecart) {
            clearBodyPart(5)
            drawClothes(3, if (isMale) 82 else 83)
        } else {
            draw(3, weapon)
            if (isHideShield) clearBodyPart(5) else draw(5, shield)
        }
        draw(4, chest, torso.look)
        if (chest?.definition?.getConfiguration(ItemConfigParser.REMOVE_SLEEVES, false) == true) clearBodyPart(6)
        else drawClothes(6, arms.look)
        draw(7, equippedLegs, legs.look)
        if (hat?.definition?.getConfiguration(ItemConfigParser.REMOVE_HEAD, false) == true || castleWarsHood) {
            clearBodyPart(8)
        } else {
            drawClothes(8, hair.look)
            if (hat != null) flagHatClipping(hat)
        }
        draw(9, hands, wrists.look)
        draw(10, equippedFeet, feet.look)
        if (!isMale || hat?.definition?.getConfiguration(ItemConfigParser.REMOVE_BEARD, false) == true) clearBodyPart(11)
        else drawClothes(11, beard.look)
    }

    /**
     * Returns the validated appearance color indices in client order.
     */
    fun getAppearanceColors(): IntArray = intArrayOf(
        hair.color.takeIf { it in 0..24 } ?: 0,
        torso.color.takeIf { it in 0..28 } ?: 0,
        legs.color.takeIf { it in 0..28 } ?: 0,
        feet.color.takeIf { it in 0..5 } ?: 0,
        skin.color.takeIf { it in 0..7 } ?: 0,
    )

    /**
     * Enables or clears the minecart model and native BAS override.
     */
    fun rideCart(ride: Boolean) {
        if (ride) renderAnimationId = MINECART_BAS else setAnimations()
        isRidingMinecart = ride
        sync()
    }

    private fun setCopterSequences() {
        standAnimation = 8964
        walkAnimation = 8961
        runAnimation = 8963
        turn180 = 8963
        turn90ccw = 8963
        turn90cw = 8963
        standTurnAnimation = 8963
    }

    // Legacy sequence accessors are retained for existing content; only BAS is transmitted.
    var standAnimation: Int
        get() = animationCache[0]
        set(value) { animationCache[0] = value }
    var standTurnAnimation: Int
        get() = animationCache[1]
        set(value) { animationCache[1] = value }
    var walkAnimation: Int
        get() = animationCache[2]
        set(value) { animationCache[2] = value }
    var turn180: Int
        get() = animationCache[3]
        set(value) { animationCache[3] = value }
    var turn90cw: Int
        get() = animationCache[4]
        set(value) { animationCache[4] = value }
    var turn90ccw: Int
        get() = animationCache[5]
        set(value) { animationCache[5] = value }
    var runAnimation: Int
        get() = animationCache[6]
        set(value) { animationCache[6] = value }

    val renderAnimation: Int
        get() = if (player.settings.isResting) player.settings.restingBas
        else player.getAttribute("render-anim-override", renderAnimationId)

    /**
     * Restores the default human base animation set and legacy sequences.
     */
    fun setDefaultAnimations() {
        AppearanceCache.ANIMATIONS.copyInto(animationCache)
        renderAnimationId = DEFAULT_BAS
    }

    /**
     * Changes gender and queues the new appearance.
     */
    fun changeGender(gender: Gender) {
        this.gender = gender
        sync()
    }

    /**
     * Defines persisted body-part indices and legacy sequence defaults.
     *
     * @author Vexia
     */
    class AppearanceCache {
        companion object {
            @JvmField val ANIMATIONS = intArrayOf(0x328, 0x337, 0x333, 0x334, 0x335, 0x336, 0x338)
            const val HAIR = 0
            const val FACIAL_HAIR = 1
            const val TORSO = 2
            const val ARMS = 3
            const val WRISTS = 4
            const val LEGS = 5
            const val FEET = 6
            const val HAIR_COLOR = 0
            const val TORSO_COLOR = 1
            const val LEG_COLOR = 2
            const val FEET_COLOR = 3
            const val SKIN_COLOR = 4
            const val WALK_ANIM = 0x333
        }
    }

    companion object {
        private const val DEFAULT_BAS = 1426
        private const val MINECART_BAS = 211
        private val maleHair by lazy { hairVariants(2338) }
        private val femaleHair by lazy { hairVariants(2341) }

        private fun hairVariants(enumId: Int): Map<Int, IntArray> {
            val result = HashMap<Int, IntArray>()
            for (structId in DataMap.get(enumId).dataStore.values) {
                val struct = Struct.get(structId as? Int ?: continue)
                val uncovered = struct.getParam(788, -1)
                if (uncovered < 0) continue
                result[uncovered] = intArrayOf(uncovered, struct.getParam(790, uncovered), struct.getParam(791, uncovered))
            }
            return result
        }
    }
}
