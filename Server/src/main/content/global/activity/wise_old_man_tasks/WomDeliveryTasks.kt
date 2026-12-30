package content.global.activity.wise_old_man_tasks

import content.data.Quests
import core.api.getAttribute
import core.api.getStatLevel
import core.api.isQuestComplete
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import shared.consts.Items
import shared.consts.NPCs

enum class WomDeliveryTasks(
    val itemId: Int,
    val hint: String,
    val minAmount: Int = 3,
    val maxAmount: Int = 15,
    val hard: Boolean = false,
    val skill: Int? = null,
    val level: Int = 1,
    val npcId: Int = NPCs.WISE_OLD_MAN_2253,
) {
    ANCHOVIES(Items.ANCHOVIES_319, "Fish with a small net, then cook your catch.", skill = Skills.FISHING, level = 15),
    ORACLE_BEER(Items.BEER_1917, "Try the pub in Port Sarim.", 5, 5),
    BEER_GLASS(Items.BEER_GLASS_1919, "Blow molten glass into a beer glass."),
    HIGH_PRIEST_BONES(Items.BONES_526, "Look for bones left by chickens.", 3, 7),
    HIGH_PRIEST_BRONZE_ARROW(Items.BRONZE_ARROW_882, "Fit bronze arrowtips to headless arrows.", 4, 4),
    BRONZE_BAR(Items.BRONZE_BAR_2349, "Smelt copper and tin together in a furnace."),
    ORACLE_BRONZE_DAGGER(Items.BRONZE_DAGGER_1205, "Use a hammer and bars of metal at an anvil.", 11, 11),
    BRONZE_HATCHET(Items.BRONZE_HATCHET_1351, "Use a hammer and bars of metal at an anvil.", 15, 15),
    BRONZE_MACE(Items.BRONZE_MACE_1422, "Use a hammer and bars of metal at an anvil.", skill = Skills.SMITHING, level = 2),
    BRONZE_MED_HELM(Items.BRONZE_MED_HELM_1139, "Use a hammer and bars of metal at an anvil.", skill = Skills.SMITHING, level = 3),
    BRONZE_SPEAR(Items.BRONZE_SPEAR_1237, "Try a spear shop or a barbarian anvil.", skill = Skills.SMITHING, level = 5),
    HIGH_PRIEST_BRONZE_SHORTSWORD(Items.BRONZE_SWORD_1277, "Use a hammer and bars of metal at an anvil.", 15, 15, skill = Skills.SMITHING, level = 4),
    CADAVA_BERRIES(Items.CADAVA_BERRIES_753, "Look for bushes south of Varrock."),
    COOKED_CHICKEN(Items.COOKED_CHICKEN_2140, "Cook raw chicken on a fire or range."),
    HIGH_PRIEST_MEAT(Items.COOKED_MEAT_2142, "Cook raw meat on a fire or range.", 13, 13),
    COPPER_ORE(Items.COPPER_ORE_436, "Mine copper rocks south of Varrock."),
    COWHIDE(Items.COWHIDE_1739, "Try the cow field near Lumbridge."),
    EGG(Items.EGG_1944, "Look in the chicken pens near Lumbridge."),
    FEATHER(Items.FEATHER_314, "Try a fishing shop or a chicken pen."),
    IRON_BAR(Items.IRON_BAR_2351, "Smelt iron ore in a furnace.", skill = Skills.SMITHING, level = 15),
    IRON_MACE(Items.IRON_MACE_1420, "Use a hammer and bars of metal at an anvil.", skill = Skills.SMITHING, level = 17),
    HIGH_PRIEST_IRON_ORE(Items.IRON_ORE_440, "Mine iron rocks south of Varrock.", 5, 5, skill = Skills.MINING, level = 15),
    HIGH_PRIEST_SOFT_LEATHER(Items.LEATHER_1741, "Take cowhides to a tanner and ask for soft leather.", 6, 6),
    LEATHER_GLOVES(Items.LEATHER_GLOVES_1059, "Use a needle and thread on soft leather."),
    HIGH_PRIEST_LOGS(Items.LOGS_1511, "Chop ordinary trees with a hatchet.", 5, 5),
    MOLTEN_GLASS(Items.MOLTEN_GLASS_1775, "Use soda ash and a bucket of sand at a furnace."),
    HIGH_PRIEST_POTATO(Items.POTATO_1942, "Try the potato fields near Lumbridge.", 10, 10),
    RAW_RAT_MEAT(Items.RAW_RAT_MEAT_2134, "Hunt giant rats for their meat."),
    RUNE_ESSENCE(Items.RUNE_ESSENCE_1436, "Ask Aubury in Varrock to teleport you to the essence mine. Pure essence will do too."),
    SHRIMPS(Items.SHRIMPS_315, "Fish with a small net, then cook your catch."),
    SILK(Items.SILK_950, "Try the silk trader in Al Kharid."),
    SOFT_CLAY(Items.SOFT_CLAY_1761, "Mix clay with water."),
    TIN_ORE(Items.TIN_ORE_438, "Mine tin rocks south of Varrock."),
    HIGH_PRIEST_GRAIN(Items.GRAIN_1947, "Pick some wheat in a field.", 3, 3),
    BALL_OF_WOOL(Items.BALL_OF_WOOL_1759, "Spin wool on a spinning wheel.", hard = true),
    HIGH_PRIEST_BOW_STRING(Items.BOW_STRING_1777, "Spin flax on a spinning wheel.", 5, 5, hard = true, skill = Skills.CRAFTING, level = 10),
    BREAD(Items.BREAD_2309, "Mix flour and water into bread dough and bake it on a range.", hard = true),
    HIGH_PRIEST_BRONZE_ARROWTIPS(Items.BRONZE_ARROWTIPS_39, "Use a hammer and bars of metal at an anvil.", 15, 15, hard = true, skill = Skills.SMITHING, level = 5),
    BRONZE_KNIFE(Items.BRONZE_KNIFE_864, "Use a hammer and bars of metal at an anvil.", hard = true, skill = Skills.SMITHING, level = 7),
    HIGH_PRIEST_BRONZE_WARHAMMER(Items.BRONZE_WARHAMMER_1337, "Use a hammer and bars of metal at an anvil.", 6, 6, hard = true, skill = Skills.SMITHING, level = 9),
    HIGH_PRIEST_BRONZE_WIRE(Items.BRONZE_WIRE_1794, "Use a hammer and bars of metal at an anvil.", 13, 13, hard = true, skill = Skills.SMITHING, level = 4),
    HEADLESS_ARROW(Items.HEADLESS_ARROW_53, "Add feathers to arrow shafts.", hard = true),
    IRON_ARROWTIPS(Items.IRON_ARROWTIPS_40, "Use a hammer and bars of metal at an anvil.", hard = true, skill = Skills.SMITHING, level = 20),
    IRON_KNIFE(Items.IRON_KNIFE_863, "Use a hammer and bars of metal at an anvil.", hard = true, skill = Skills.SMITHING, level = 22),
    IRON_WARHAMMER(Items.IRON_WARHAMMER_1335, "Use a hammer and bars of metal at an anvil.", hard = true, skill = Skills.SMITHING, level = 24),
    LEATHER_BOOTS(Items.LEATHER_BOOTS_1061, "Use a needle and thread on soft leather.", hard = true, skill = Skills.CRAFTING, level = 7),
    LEATHER_COWL(Items.LEATHER_COWL_1167, "Use a needle and thread on soft leather.", hard = true, skill = Skills.CRAFTING, level = 9),
    ORACLE_UNFIRED_PIE_DISH(Items.UNFIRED_PIE_DISH_1789, "Shape soft clay on a potter's wheel. Don't fire it.", 4, 6, hard = true, skill = Skills.CRAFTING, level = 7),
    POT_OF_FLOUR(Items.POT_OF_FLOUR_1933, "Take grain to a windmill and collect the flour in a pot.", hard = true),
    UNFIRED_POT(Items.UNFIRED_POT_1787, "Shape soft clay on a potter's wheel. Don't fire it.", 3, 3, hard = true),
    SWAMP_PASTE(Items.SWAMP_PASTE_1941, "Mix swamp tar with flour and heat the mixture over a fire.", hard = true),

    HIGH_PRIEST_MESSAGE("the High Priest on Entrana", NPCs.HIGH_PRIEST_OF_ENTRANA_216),
    ORACLE_MESSAGE("the Oracle on Ice Mountain", NPCs.ORACLE_746),
    FATHER_LAWRENCE_MESSAGE("Fr Lawrence in Varrock church", NPCs.FATHER_LAWRENCE_640),
    ABBOT_LANGLEY_MESSAGE("Abbot Langley at the monastery near Edgeville", NPCs.ABBOT_LANGLEY_801),
    THURGO_MESSAGE("Thurgo, south of Port Sarim", NPCs.THURGO_604),
    FATHER_AERECK_MESSAGE("Fr Aereck in Lumbridge church", NPCs.FATHER_AERECK_456),
    RELDO_MESSAGE("Reldo in Varrock Palace library", NPCs.RELDO_WITHBOOK_2660);

    constructor(address: String, recipient: Int) : this(Items.OLD_MANS_MESSAGE_5506, address, 1, 1, npcId = recipient)

    val isLetter get() = itemId == Items.OLD_MANS_MESSAGE_5506

    fun addressedTo(id: Int) = isLetter && (npcId == id || (this == RELDO_MESSAGE && id == NPCs.RELDO_NORMAL_2661))

    fun accepts(id: Int) = !isLetter && (id == itemId || (itemId == Items.RUNE_ESSENCE_1436 && id == Items.PURE_ESSENCE_7936))

    fun eligible(player: Player): Boolean =
        (skill == null || getStatLevel(player, skill) >= level) &&
                (itemId != Items.RUNE_ESSENCE_1436 || isQuestComplete(player, Quests.RUNE_MYSTERIES.questName))

    companion object {
        private val byName = values().associateBy { it.name }

        fun current(player: Player): WomDeliveryTasks? {
            if (!getAttribute(player, "wom-start", false)) return null
            return byName[getAttribute(player, "wom-task", "")]
        }
    }
}