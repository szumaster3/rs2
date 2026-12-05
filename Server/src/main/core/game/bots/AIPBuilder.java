package core.game.bots;

import core.game.node.entity.skill.Skills;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.link.appearance.Gender;
import core.game.node.item.Item;
import core.game.world.map.Location;
import core.tools.RandomFunction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import shared.consts.Items;

/**
 * Used for "building" artificial intelligent players.
 * @author Emperor
 */
public final class AIPBuilder {

	/**
	 * Creates a new artificial intelligent player.
	 * @return The AIPlayer object.
	 */
	public static AIPlayer create(Location l) {
		return new AIPlayer(l);
	}

	/**
	 * Makes an artificial intelligent copy of the player.
	 * @param player The player.
	 * @return The artificial intelligent player with the same name, stats,
	 * items, etc.
	 */
	public static AIPlayer copy(Player player) {
		return copy(player, player.getLocation());
	}

	/**
	 * Makes an artificial intelligent copy of the player.
	 * @param player The player.
	 * @param l The location the AIP should spawn on.
	 * @return The artificial intelligent player with the same name, stats,
	 * items, etc.
	 */
	public static AIPlayer copy(Player player, Location l) {
		AIPlayer p = new AIPlayer(l);
		p.getSkills().copy(player.getSkills());
		p.getInventory().copy(player.getInventory());
		p.getEquipment().copy(player.getEquipment());
		p.getBank().copy(player.getBank());
		p.getAppearance().copy(player.getAppearance());
		p.setController(player);
		return p;
	}
	
	public static void RandomAfkPlayer(Location loc)
	{
		final AIPlayer bot = new AIPlayer(loc);
		bot.getAppearance().setGender(RandomFunction.random(3) == 1 ? Gender.FEMALE : Gender.MALE);


		
		bot.getSkills().setStaticLevel(Skills.MAGIC, RandomFunction.getRandom(99));
		bot.getSkills().setStaticLevel(Skills.DEFENCE, RandomFunction.getRandom(99));
		bot.getSkills().setStaticLevel(Skills.ATTACK, RandomFunction.getRandom(99));
		bot.getSkills().setStaticLevel(Skills.STRENGTH, RandomFunction.getRandom(99));
		bot.getSkills().setStaticLevel(Skills.RANGE, RandomFunction.getRandom(99));
		bot.getSkills().setStaticLevel(Skills.HITPOINTS, RandomFunction.getRandom(99));
	
		bot.getSkills().updateCombatLevel();
		bot.getAppearance().sync();
		
		//set orientation?
	}
	
	public static void immersiveSpawns()
	{
		//Edge
		RandomAfkPlayer(new Location(3094, 3491));
		RandomAfkPlayer(new Location(3094, 3493));
		RandomAfkPlayer(new Location(3092, 3497));
		
		//GE
		RandomAfkPlayer(new Location(3160, 3492));
		RandomAfkPlayer(new Location(3161, 3491));
		RandomAfkPlayer(new Location(3165, 3483));
		RandomAfkPlayer(new Location(3168, 3485));
		RandomAfkPlayer(new Location(3165, 3485));
		RandomAfkPlayer(new Location(3164, 3493));
		
		//Varrock Ge bank
		RandomAfkPlayer(new Location(3189, 3439));
		
		// Lunar Island Bank
		RandomAfkPlayer(new Location(2099, 3918));
	}

	private List<Item> ITEMS = new ArrayList<>(Arrays.asList(new Item(Items.ORANGE_GOBLIN_MAIL_286), //Orange goblin mail

            new Item(Items.BLUE_GOBLIN_MAIL_287), //Blue goblin mail

            new Item(Items.GOBLIN_MAIL_288), //Goblin mail

            new Item(Items.PRIEST_GOWN_426), //Priest gown

            new Item(Items.PRIEST_GOWN_428), //Priest gown

            new Item(Items.PICKAXE_HANDLE_466), //Pickaxe handle

            new Item(Items.HATCHET_HANDLE_492), //Picture

            new Item(Items.MONKS_ROBE_542), //Monk's robe

            new Item(Items.MONKS_ROBE_544), //Monk's robe

            new Item(Items.SHADE_ROBE_546), //Shade robe

            new Item(Items.SHADE_ROBE_548), //Shade robe

            new Item(Items.GHOSTSPEAK_AMULET_552), //Ghostspeak amulet

            new Item(Items.WIZARD_ROBE_577), //Wizard robe

            new Item(Items.WIZARD_HAT_579), //Wizard hat

            new Item(Items.BLACK_ROBE_581), //Black robe

            new Item(Items.PICTURE_599), //Picture

            new Item(Items.BLURITE_SWORD_667), //Blurite sword

            new Item(Items.PICTURE_713), //Picture

            new Item(Items.PICTURE_762), //Picture

            new Item(Items.PICTURE_764), //Picture

            new Item(Items.PICTURE_766), //Picture

            new Item(Items.PHOENIX_CROSSBOW_767), //Phoenix crossbow

            new Item(Items.PICTURE_770), //Picture

            new Item(Items.CROSSBOW_837), //Crossbow

            new Item(Items.LONGBOW_839), //Longbow

            new Item(Items.SHORTBOW_841), //Shortbow

            new Item(Items.OAK_SHORTBOW_843), //Oak shortbow

            new Item(Items.OAK_LONGBOW_845), //Oak longbow

            new Item(Items.WILLOW_LONGBOW_847), //Willow longbow

            new Item(Items.WILLOW_SHORTBOW_849), //Willow shortbow

            new Item(Items.MAPLE_LONGBOW_851), //Maple longbow

            new Item(Items.MAPLE_SHORTBOW_853), //Maple shortbow

            new Item(Items.BRONZE_BOLTS_877), //Bronze bolts

            new Item(Items.BRONZE_ARROW_882), //Bronze arrow

            new Item(Items.IRON_ARROW_884), //Iron arrow

            new Item(Items.STEEL_ARROW_886), //Steel arrow

            new Item(Items.MITHRIL_ARROW_888), //Mithril arrow

            new Item(Items.ADAMANT_ARROW_890), //Adamant arrow

            new Item(Items.WHITE_APRON_1005), //White apron

            new Item(Items.CAPE_1007), //Cape

            new Item(Items.BRASS_NECKLACE_1009), //Brass necklace

            new Item(Items.BLUE_SKIRT_1011), //Blue skirt

            new Item(Items.PINK_SKIRT_1013), //Pink skirt

            new Item(Items.BLACK_SKIRT_1015), //Black skirt

            new Item(Items.WIZARD_HAT_1017), //Wizard hat

            new Item(Items.CAPE_1019), //Cape

            new Item(Items.CAPE_1021), //Cape

            new Item(Items.CAPE_1023), //Cape

            new Item(Items.CAPE_1027), //Cape

            new Item(Items.CAPE_1029), //Cape

            new Item(Items.CAPE_1031), //Cape

            new Item(Items.BUNNY_EARS_1037), //Bunny ears

            new Item(Items.RED_PARTYHAT_1038), //Red partyhat

            new Item(Items.YELLOW_PARTYHAT_1040), //Yellow partyhat

            new Item(Items.BLUE_PARTYHAT_1042), //Blue partyhat

            new Item(Items.GREEN_PARTYHAT_1044), //Green partyhat

            new Item(Items.PURPLE_PARTYHAT_1046), //Purple partyhat

            new Item(Items.WHITE_PARTYHAT_1048), //White partyhat

            new Item(Items.SANTA_HAT_1050), //Santa hat

            new Item(Items.GREEN_HWEEN_MASK_1053), //Green h'ween mask

            new Item(Items.BLUE_HWEEN_MASK_1055), //Blue h'ween mask

            new Item(Items.RED_HWEEN_MASK_1057), //Red h'ween mask

            new Item(Items.LEATHER_GLOVES_1059), //Leather gloves

            new Item(Items.LEATHER_BOOTS_1061), //Leather boots

            new Item(Items.LEATHER_VAMBRACES_1063), //Leather vambraces

            new Item(Items.GREEN_DHIDE_VAMBRACES_1065), //Green d'hide vamb

            new Item(Items.IRON_PLATELEGS_1067), //Iron platelegs

            new Item(Items.STEEL_PLATELEGS_1069), //Steel platelegs

            new Item(Items.MITHRIL_PLATELEGS_1071), //Mithril platelegs

            new Item(Items.ADAMANT_PLATELEGS_1073), //Adamant platelegs

            new Item(Items.BRONZE_PLATELEGS_1075), //Bronze platelegs

            new Item(Items.BLACK_PLATELEGS_1077), //Black platelegs

            new Item(Items.RUNE_PLATELEGS_1079), //Rune platelegs

            new Item(Items.IRON_PLATESKIRT_1081), //Iron plateskirt

            new Item(Items.STEEL_PLATESKIRT_1083), //Steel plateskirt

            new Item(Items.MITHRIL_PLATESKIRT_1085), //Mithril plateskirt

            new Item(Items.BRONZE_PLATESKIRT_1087), //Bronze plateskirt

            new Item(Items.BLACK_PLATESKIRT_1089), //Black plateskirt

            new Item(Items.ADAMANT_PLATESKIRT_1091), //Adamant plateskirt

            new Item(Items.RUNE_PLATESKIRT_1093), //Rune plateskirt

            new Item(Items.LEATHER_CHAPS_1095), //Leather chaps

            new Item(Items.STUDDED_CHAPS_1097), //Studded chaps

            new Item(Items.GREEN_DHIDE_CHAPS_1099), //Green d'hide chaps

            new Item(Items.IRON_CHAINBODY_1101), //Iron chainbody

            new Item(Items.BRONZE_CHAINBODY_1103), //Bronze chainbody

            new Item(Items.STEEL_CHAINBODY_1105), //Steel chainbody

            new Item(Items.BLACK_CHAINBODY_1107), //Black chainbody

            new Item(Items.MITHRIL_CHAINBODY_1109), //Mithril chainbody

            new Item(Items.ADAMANT_CHAINBODY_1111), //Adamant chainbody

            new Item(Items.RUNE_CHAINBODY_1113), //Rune chainbody

            new Item(Items.IRON_PLATEBODY_1115), //Iron platebody

            new Item(Items.BRONZE_PLATEBODY_1117), //Bronze platebody

            new Item(Items.STEEL_PLATEBODY_1119), //Steel platebody

            new Item(Items.MITHRIL_PLATEBODY_1121), //Mithril platebody

            new Item(Items.ADAMANT_PLATEBODY_1123), //Adamant platebody

            new Item(Items.BLACK_PLATEBODY_1125), //Black platebody

            new Item(Items.RUNE_PLATEBODY_1127), //Rune platebody

            new Item(Items.LEATHER_BODY_1129), //Leather body

            new Item(Items.HARDLEATHER_BODY_1131), //Hardleather body

            new Item(Items.STUDDED_BODY_1133), //Studded body

            new Item(Items.GREEN_DHIDE_BODY_1135), //Green d'hide body

            new Item(Items.IRON_MED_HELM_1137), //Iron med helm

            new Item(Items.BRONZE_MED_HELM_1139), //Bronze med helm

            new Item(Items.STEEL_MED_HELM_1141), //Steel med helm

            new Item(Items.MITHRIL_MED_HELM_1143), //Mithril med helm

            new Item(Items.ADAMANT_MED_HELM_1145), //Adamant med helm

            new Item(Items.RUNE_MED_HELM_1147), //Rune med helm

            new Item(Items.BLACK_MED_HELM_1151), //Black med helm

            new Item(Items.IRON_FULL_HELM_1153), //Iron full helm

            new Item(Items.BRONZE_FULL_HELM_1155), //Bronze full helm

            new Item(Items.STEEL_FULL_HELM_1157), //Steel full helm

            new Item(Items.MITHRIL_FULL_HELM_1159), //Mithril full helm

            new Item(Items.ADAMANT_FULL_HELM_1161), //Adamant full helm

            new Item(Items.RUNE_FULL_HELM_1163), //Rune full helm

            new Item(Items.BLACK_FULL_HELM_1165), //Black full helm

            new Item(Items.LEATHER_COWL_1167), //Leather cowl

            new Item(Items.COIF_1169), //Coif

            new Item(Items.WOODEN_SHIELD_1171), //Wooden shield

            new Item(Items.BRONZE_SQ_SHIELD_1173), //Bronze sq shield

            new Item(Items.IRON_SQ_SHIELD_1175), //Iron sq shield

            new Item(Items.STEEL_SQ_SHIELD_1177), //Steel sq shield

            new Item(Items.BLACK_SQ_SHIELD_1179), //Black sq shield

            new Item(Items.MITHRIL_SQ_SHIELD_1181), //Mithril sq shield

            new Item(Items.ADAMANT_SQ_SHIELD_1183), //Adamant sq shield

            new Item(Items.RUNE_SQ_SHIELD_1185), //Rune sq shield

            new Item(Items.BRONZE_KITESHIELD_1189), //Bronze kiteshield

            new Item(Items.IRON_KITESHIELD_1191), //Iron kiteshield

            new Item(Items.STEEL_KITESHIELD_1193), //Steel kiteshield

            new Item(Items.BLACK_KITESHIELD_1195), //Black kiteshield

            new Item(Items.MITHRIL_KITESHIELD_1197), //Mithril kiteshield

            new Item(Items.ADAMANT_KITESHIELD_1199), //Adamant kiteshield

            new Item(Items.RUNE_KITESHIELD_1201), //Rune kiteshield

            new Item(Items.IRON_DAGGER_1203), //Iron dagger

            new Item(Items.BRONZE_DAGGER_1205), //Bronze dagger

            new Item(Items.STEEL_DAGGER_1207), //Steel dagger

            new Item(Items.MITHRIL_DAGGER_1209), //Mithril dagger

            new Item(Items.ADAMANT_DAGGER_1211), //Adamant dagger

            new Item(Items.RUNE_DAGGER_1213), //Rune dagger

            new Item(Items.BLACK_DAGGER_1217), //Black dagger

            new Item(Items.BRONZE_PICKAXE_1265), //Bronze pickaxe

            new Item(Items.IRON_PICKAXE_1267), //Iron pickaxe

            new Item(Items.STEEL_PICKAXE_1269), //Steel pickaxe

            new Item(Items.ADAMANT_PICKAXE_1271), //Adamant pickaxe

            new Item(Items.MITHRIL_PICKAXE_1273), //Mithril pickaxe

            new Item(Items.RUNE_PICKAXE_1275), //Rune pickaxe

            new Item(Items.BRONZE_SWORD_1277), //Bronze sword

            new Item(Items.IRON_SWORD_1279), //Iron sword

            new Item(Items.STEEL_SWORD_1281), //Steel sword

            new Item(Items.BLACK_SWORD_1283), //Black sword

            new Item(Items.MITHRIL_SWORD_1285), //Mithril sword

            new Item(Items.ADAMANT_SWORD_1287), //Adamant sword

            new Item(Items.RUNE_SWORD_1289), //Rune sword

            new Item(Items.BRONZE_LONGSWORD_1291), //Bronze longsword

            new Item(Items.IRON_LONGSWORD_1293), //Iron longsword

            new Item(Items.STEEL_LONGSWORD_1295), //Steel longsword

            new Item(Items.BLACK_LONGSWORD_1297), //Black longsword

            new Item(Items.MITHRIL_LONGSWORD_1299), //Mithril longsword

            new Item(Items.ADAMANT_LONGSWORD_1301), //Adamant longsword

            new Item(Items.RUNE_LONGSWORD_1303), //Rune longsword

            new Item(Items.BRONZE_2H_SWORD_1307), //Bronze 2h sword

            new Item(Items.IRON_2H_SWORD_1309), //Iron 2h sword

            new Item(Items.STEEL_2H_SWORD_1311), //Steel 2h sword

            new Item(Items.BLACK_2H_SWORD_1313), //Black 2h sword

            new Item(Items.MITHRIL_2H_SWORD_1315), //Mithril 2h sword

            new Item(Items.ADAMANT_2H_SWORD_1317), //Adamant 2h sword

            new Item(Items.RUNE_2H_SWORD_1319), //Rune 2h sword

            new Item(Items.BRONZE_SCIMITAR_1321), //Bronze scimitar

            new Item(Items.IRON_SCIMITAR_1323), //Iron scimitar

            new Item(Items.STEEL_SCIMITAR_1325), //Steel scimitar

            new Item(Items.BLACK_SCIMITAR_1327), //Black scimitar

            new Item(Items.MITHRIL_SCIMITAR_1329), //Mithril scimitar

            new Item(Items.ADAMANT_SCIMITAR_1331), //Adamant scimitar

            new Item(Items.RUNE_SCIMITAR_1333), //Rune scimitar

            new Item(Items.IRON_WARHAMMER_1335), //Iron warhammer

            new Item(Items.BRONZE_WARHAMMER_1337), //Bronze warhammer

            new Item(Items.STEEL_WARHAMMER_1339), //Steel warhammer

            new Item(Items.BLACK_WARHAMMER_1341), //Black warhammer

            new Item(Items.MITHRIL_WARHAMMER_1343), //Mithril warhammer

            new Item(Items.ADAMANT_WARHAMMER_1345), //Adamant warhammer

            new Item(Items.RUNE_WARHAMMER_1347), //Rune warhammer

            new Item(Items.IRON_HATCHET_1349), //Iron axe

            new Item(Items.BRONZE_HATCHET_1351), //Bronze axe

            new Item(Items.STEEL_HATCHET_1353), //Steel axe

            new Item(Items.MITHRIL_HATCHET_1355), //Mithril axe

            new Item(Items.ADAMANT_HATCHET_1357), //Adamant axe

            new Item(Items.RUNE_HATCHET_1359), //Rune axe

            new Item(Items.BLACK_HATCHET_1361), //Black axe

            new Item(Items.IRON_BATTLEAXE_1363), //Iron battleaxe

            new Item(Items.STEEL_BATTLEAXE_1365), //Steel battleaxe

            new Item(Items.BLACK_BATTLEAXE_1367), //Black battleaxe

            new Item(Items.MITHRIL_BATTLEAXE_1369), //Mithril battleaxe

            new Item(Items.ADAMANT_BATTLEAXE_1371), //Adamant battleaxe

            new Item(Items.RUNE_BATTLEAXE_1373), //Rune battleaxe

            new Item(Items.BRONZE_BATTLEAXE_1375), //Bronze battleaxe

            new Item(Items.STAFF_1379), //Staff

            new Item(Items.STAFF_OF_AIR_1381), //Staff of air

            new Item(Items.STAFF_OF_WATER_1383), //Staff of water

            new Item(Items.STAFF_OF_EARTH_1385), //Staff of earth

            new Item(Items.STAFF_OF_FIRE_1387), //Staff of fire

            new Item(Items.MAGIC_STAFF_1389), //Magic staff

            new Item(Items.SCYTHE_1419), //Scythe

            new Item(Items.IRON_MACE_1420), //Iron mace

            new Item(Items.BRONZE_MACE_1422), //Bronze mace

            new Item(Items.STEEL_MACE_1424), //Steel mace

            new Item(Items.BLACK_MACE_1426), //Black mace

            new Item(Items.MITHRIL_MACE_1428), //Mithril mace

            new Item(Items.ADAMANT_MACE_1430), //Adamant mace

            new Item(Items.RUNE_MACE_1432), //Rune mace

            new Item(Items.AMULET_OF_ACCURACY_1478), //Amulet of accuracy

            new Item(Items.ANTI_DRAGON_SHIELD_1540), //Anti-dragon shield

            new Item(Items.PICTURE_1589), //Picture

            new Item(Items.GOLD_RING_1635), //Gold ring

            new Item(Items.SAPPHIRE_RING_1637), //Sapphire ring

            new Item(Items.EMERALD_RING_1639), //Emerald ring

            new Item(Items.RUBY_RING_1641), //Ruby ring

            new Item(Items.DIAMOND_RING_1643), //Diamond ring

            new Item(Items.GOLD_NECKLACE_1654), //Gold necklace

            new Item(Items.SAPPHIRE_NECKLACE_1656), //Sapphire necklace

            new Item(Items.EMERALD_NECKLACE_1658), //Emerald necklace

            new Item(Items.RUBY_NECKLACE_1660), //Ruby necklace

            new Item(Items.DIAMOND_NECKLACE_1662), //Diamond necklace

            new Item(Items.GOLD_AMULET_1692), //Gold amulet

            new Item(Items.SAPPHIRE_AMULET_1694), //Sapphire amulet

            new Item(Items.EMERALD_AMULET_1696), //Emerald amulet

            new Item(Items.RUBY_AMULET_1698), //Ruby amulet

            new Item(Items.DIAMOND_AMULET_1700), //Diamond amulet

            new Item(Items.UNBLESSED_SYMBOL_1716), //Unblessed symbol

            new Item(Items.HOLY_SYMBOL_1718), //Holy symbol

            new Item(Items.AMULET_OF_STRENGTH_1725), //Amulet of strength

            new Item(Items.AMULET_OF_MAGIC_1727), //Amulet of magic

            new Item(Items.AMULET_OF_DEFENCE_1729), //Amulet of defence

            new Item(Items.AMULET_OF_POWER_1731), //Amulet of power

            new Item(Items.BROWN_APRON_1757), //Brown apron

            new Item(Items.CHEFS_HAT_1949), //Chef's hat

            new Item(Items.SILVERLIGHT_2402), //Silverlight

            new Item(Items.PICTURE_2420), //Picture

            new Item(Items.BLUE_PARTYHAT_2422), //Blue partyhat

            new Item(Items.PICTURE_2425), //Picture

            new Item(Items.PICTURE_2480), //Picture

            new Item(Items.PICTURE_2512), //Picture

            new Item(Items.DRAGON_CHAINBODY_2513), //Dragon chainbody

            new Item(Items.BLACK_PLATEBODY_T_2583), //Black platebody (t)

            new Item(Items.BLACK_PLATELEGS_T_2585), //Black platelegs (t)

            new Item(Items.BLACK_FULL_HELM_T_2587), //Black full helm(t)

            new Item(Items.BLACK_KITESHIELD_T_2589), //Black kiteshield (t)

            new Item(Items.BLACK_PLATEBODY_G_2591), //Black platebody (g)

            new Item(Items.BLACK_PLATELEGS_G_2593), //Black platelegs (g)

            new Item(Items.BLACK_FULL_HELM_G_2595), //Black full helm(g)

            new Item(Items.BLACK_KITESHIELD_G_2597), //Black kiteshield (g)

            new Item(Items.ADAM_PLATEBODY_T_2599), //Adam platebody (t)

            new Item(Items.ADAM_PLATELEGS_T_2601), //Adam platelegs (t)

            new Item(Items.ADAM_KITESHIELD_T_2603), //Adam kiteshield (t)

            new Item(Items.ADAM_FULL_HELM_T_2605), //Adam full helm(t)

            new Item(Items.ADAM_PLATEBODY_G_2607), //Adam platebody (g)

            new Item(Items.ADAM_PLATELEGS_G_2609), //Adam platelegs (g)

            new Item(Items.ADAM_KITESHIELD_G_2611), //Adam kiteshield (g)

            new Item(Items.ADAM_FULL_HELM_G_2613), //Adam full helm(g)

            new Item(Items.RUNE_PLATEBODY_G_2615), //Rune platebody (g)

            new Item(Items.RUNE_PLATELEGS_G_2617), //Rune platelegs (g)

            new Item(Items.RUNE_FULL_HELM_G_2619), //Rune full helm(g)

            new Item(Items.RUNE_KITESHIELD_G_2621), //Rune kiteshield (g)

            new Item(Items.RUNE_PLATEBODY_T_2623), //Rune platebody (t)

            new Item(Items.RUNE_PLATELEGS_T_2625), //Rune platelegs (t)

            new Item(Items.RUNE_FULL_HELM_T_2627), //Rune full helm (t)

            new Item(Items.RUNE_KITESHIELD_T_2629), //Rune kiteshield (t)

            new Item(Items.ZAMORAK_PLATEBODY_2653), //Zamorak platebody

            new Item(Items.ZAMORAK_PLATELEGS_2655), //Zamorak platelegs

            new Item(Items.ZAMORAK_FULL_HELM_2657), //Zamorak full helm

            new Item(Items.ZAMORAK_KITESHIELD_2659), //Zamorak kiteshield

            new Item(Items.SARADOMIN_PLATEBODY_2661), //Saradomin platebody

            new Item(Items.SARADOMIN_PLATELEGS_2663), //Saradomin platelegs

            new Item(Items.SARADOMIN_FULL_HELM_2665), //Saradomin full helm

            new Item(Items.SARADOMIN_KITESHIELD_2667), //Saradomin kiteshield

            new Item(Items.GUTHIX_PLATEBODY_2669), //Guthix platebody

            new Item(Items.GUTHIX_PLATELEGS_2671), //Guthix platelegs

            new Item(Items.GUTHIX_FULL_HELM_2673), //Guthix full helm

            new Item(Items.GUTHIX_KITESHIELD_2675), //Guthix kiteshield

            new Item(Items.GLOVES_2902), //Gloves

            new Item(Items.GLOVES_2912), //Gloves

            new Item(Items.GLOVES_2922), //Gloves

            new Item(Items.GLOVES_2932), //Gloves

            new Item(Items.GLOVES_2942), //Gloves

            new Item(Items.MIME_MASK_3057), //Mime mask

            new Item(Items.MIME_TOP_3058), //Mime top

            new Item(Items.MIME_LEGS_3059), //Mime legs

            new Item(Items.MIME_GLOVES_3060), //Mime gloves

            new Item(Items.MIME_BOOTS_3061), //Mime boots

            new Item(Items.BLACK_PLATESKIRT_T_3472), //Black plateskirt (t)

            new Item(Items.BLACK_PLATESKIRT_G_3473), //Black plateskirt (g)

            new Item(Items.ADAM_PLATESKIRT_T_3474), //Adam plateskirt (t)

            new Item(Items.ADAM_PLATESKIRT_G_3475), //Adam plateskirt (g)

            new Item(Items.RUNE_PLATESKIRT_G_3476), //Rune plateskirt (g)

            new Item(Items.RUNE_PLATESKIRT_T_3477), //Rune plateskirt (t)

            new Item(Items.ZAMORAK_PLATESKIRT_3478), //Zamorak plateskirt

            new Item(Items.SARADOMIN_PLATESKIRT_3479), //Saradomin plateskirt

            new Item(Items.GUTHIX_PLATESKIRT_3480), //Guthix plateskirt

            new Item(Items.PICTURE_3667), //Picture

            new Item(Items.PICTURE_4000), //Picture

            new Item(Items.PICTURE_4076), //Picture

            new Item(Items.ABYSSAL_WHIP_4178), //Abyssal whip

            new Item(Items.DRAGON_PLATELEGS_4180), //Dragon platelegs

            new Item(Items.TEAM_1_CAPE_4315), //Team-1 cape

            new Item(Items.TEAM_2_CAPE_4317), //Team-2 cape

            new Item(Items.TEAM_3_CAPE_4319), //Team-3 cape

            new Item(Items.TEAM_4_CAPE_4321), //Team-4 cape

            new Item(Items.TEAM_5_CAPE_4323), //Team-5 cape

            new Item(Items.TEAM_6_CAPE_4325), //Team-6 cape

            new Item(Items.TEAM_7_CAPE_4327), //Team-7 cape

            new Item(Items.TEAM_8_CAPE_4329), //Team-8 cape

            new Item(Items.TEAM_9_CAPE_4331), //Team-9 cape

            new Item(Items.TEAM_10_CAPE_4333), //Team-10 cape

            new Item(Items.TEAM_11_CAPE_4335), //Team-11 cape

            new Item(Items.TEAM_12_CAPE_4337), //Team-12 cape

            new Item(Items.TEAM_13_CAPE_4339), //Team-13 cape

            new Item(Items.TEAM_14_CAPE_4341), //Team-14 cape

            new Item(Items.TEAM_15_CAPE_4343), //Team-15 cape

            new Item(Items.TEAM_16_CAPE_4345), //Team-16 cape

            new Item(Items.TEAM_17_CAPE_4347), //Team-17 cape

            new Item(Items.TEAM_18_CAPE_4349), //Team-18 cape

            new Item(Items.TEAM_19_CAPE_4351), //Team-19 cape

            new Item(Items.TEAM_20_CAPE_4353), //Team-20 cape

            new Item(Items.TEAM_21_CAPE_4355), //Team-21 cape

            new Item(Items.TEAM_22_CAPE_4357), //Team-22 cape

            new Item(Items.TEAM_23_CAPE_4359), //Team-23 cape

            new Item(Items.TEAM_24_CAPE_4361), //Team-24 cape

            new Item(Items.TEAM_25_CAPE_4363), //Team-25 cape

            new Item(Items.TEAM_26_CAPE_4365), //Team-26 cape

            new Item(Items.TEAM_27_CAPE_4367), //Team-27 cape

            new Item(Items.TEAM_28_CAPE_4369), //Team-28 cape

            new Item(Items.TEAM_29_CAPE_4371), //Team-29 cape

            new Item(Items.TEAM_30_CAPE_4373), //Team-30 cape

            new Item(Items.TEAM_31_CAPE_4375), //Team-31 cape

            new Item(Items.TEAM_32_CAPE_4377), //Team-32 cape

            new Item(Items.TEAM_33_CAPE_4379), //Team-33 cape

            new Item(Items.TEAM_34_CAPE_4381), //Team-34 cape

            new Item(Items.TEAM_35_CAPE_4383), //Team-35 cape

            new Item(Items.TEAM_36_CAPE_4385), //Team-36 cape

            new Item(Items.TEAM_37_CAPE_4387), //Team-37 cape

            new Item(Items.TEAM_38_CAPE_4389), //Team-38 cape

            new Item(Items.TEAM_39_CAPE_4391), //Team-39 cape

            new Item(Items.TEAM_40_CAPE_4393), //Team-40 cape

            new Item(Items.TEAM_41_CAPE_4395), //Team-41 cape

            new Item(Items.TEAM_42_CAPE_4397), //Team-42 cape

            new Item(Items.TEAM_43_CAPE_4399), //Team-43 cape

            new Item(Items.TEAM_44_CAPE_4401), //Team-44 cape

            new Item(Items.TEAM_45_CAPE_4403), //Team-45 cape

            new Item(Items.TEAM_46_CAPE_4405), //Team-46 cape

            new Item(Items.TEAM_47_CAPE_4407), //Team-47 cape

            new Item(Items.TEAM_48_CAPE_4409), //Team-48 cape

            new Item(Items.TEAM_49_CAPE_4411), //Team-49 cape

            new Item(Items.TEAM_50_CAPE_4413), //Team-50 cape

            new Item(Items.BASKET_OF_EGGS_4565), //Basket of eggs

            new Item(Items.RUBBER_CHICKEN_4566), //Rubber chicken

            new Item(Items.TIARA_5525), //Tiara

            new Item(Items.AIR_TIARA_5527), //Air tiara

            new Item(Items.MIND_TIARA_5529), //Mind tiara

            new Item(Items.WATER_TIARA_5531), //Water tiara

            new Item(Items.BODY_TIARA_5533), //Body tiara

            new Item(Items.EARTH_TIARA_5535), //Earth tiara

            new Item(Items.FIRE_TIARA_5537), //Fire tiara

            new Item(Items.LEDERHOSEN_TOP_6180), //Lederhosen top

            new Item(Items.LEDERHOSEN_SHORTS_6181), //Lederhosen shorts

            new Item(Items.LEDERHOSEN_HAT_6182), //Lederhosen hat

            new Item(Items.PRINCE_TUNIC_6184), //Prince tunic

            new Item(Items.PRINCE_LEGGINGS_6185), //Prince leggings

            new Item(Items.PRINCESS_BLOUSE_6186), //Princess blouse

            new Item(Items.PRINCESS_SKIRT_6187), //Princess skirt

            new Item(Items.FROG_MASK_6188), //Frog mask

            new Item(Items.PICTURE_6201), //Picture

            new Item(Items.PICTURE_6203), //Picture

            new Item(Items.PICTURE_6205), //Picture

            new Item(Items.PICTURE_6207), //Picture

            new Item(Items.MANSPEAK_AMULET_6208), //Man speak amulet

            new Item(Items.PICTURE_6210), //Picture

            new Item(Items.PICTURE_6381), //Picture

            new Item(Items.CAMO_TOP_6654), //Camo top

            new Item(Items.CAMO_BOTTOMS_6655), //Camo bottoms

            new Item(Items.CAMO_HELMET_6656), //Camo helmet

            new Item(Items.CAMO_HELMET_6659), //Camo helmet

            new Item(Items.BOBBLE_HAT_6856), //Bobble hat

            new Item(Items.BOBBLE_SCARF_6857), //Bobble scarf

            new Item(Items.JESTER_HAT_6858), //Jester hat

            new Item(Items.JESTER_SCARF_6859), //Jester scarf

            new Item(Items.TRI_JESTER_HAT_6860), //Tri-jester hat

            new Item(Items.TRI_JESTER_SCARF_6861), //Tri-jester scarf

            new Item(Items.WOOLLY_HAT_6862), //Woolly hat

            new Item(Items.WOOLLY_SCARF_6863), //Woolly scarf

            new Item(Items.MARIONETTE_HANDLE_6864), //Marionette handle

            new Item(Items.DRAGON_MED_HELM_6967), //Dragon med helm

            new Item(Items.BLACK_SHIELD_H1_7332), //Black shield(h1)

            new Item(Items.ADAMANT_SHIELD_H1_7334), //Adamant shield(h1)

            new Item(Items.RUNE_SHIELD_H1_7336), //Rune shield(h1)

            new Item(Items.BLACK_SHIELD_H2_7338), //Black shield(h2)

            new Item(Items.ADAMANT_SHIELD_H2_7340), //Adamant shield(h2)

            new Item(Items.RUNE_SHIELD_H2_7342), //Rune shield(h2)

            new Item(Items.BLACK_SHIELD_H3_7344), //Black shield(h3)

            new Item(Items.ADAMANT_SHIELD_H3_7346), //Adamant shield(h3)

            new Item(Items.RUNE_SHIELD_H3_7348), //Rune shield(h3)

            new Item(Items.BLACK_SHIELD_H4_7350), //Black shield(h4)

            new Item(Items.ADAMANT_SHIELD_H4_7352), //Adamant shield(h4)

            new Item(Items.RUNE_SHIELD_H4_7354), //Rune shield(h4)

            new Item(Items.BLACK_SHIELD_H5_7356), //Black shield(h5)

            new Item(Items.ADAMANT_SHIELD_H5_7358), //Adamant shield(h5)

            new Item(Items.RUNE_SHIELD_H5_7360), //Rune shield(h5)

            new Item(Items.STUDDED_BODY_G_7362), //Studded body (g)

            new Item(Items.STUDDED_BODY_T_7364), //Studded body (t)

            new Item(Items.STUDDED_CHAPS_G_7366), //Studded chaps (g)

            new Item(Items.STUDDED_CHAPS_T_7368), //Studded chaps (t)

            new Item(Items.DHIDE_BODY_G_7370), //D'hide body(g)

            new Item(Items.DHIDE_BODY_T_7372), //D'hide body (t)

            new Item(Items.DHIDE_CHAPS_G_7378), //D'hide chaps (g)

            new Item(Items.DHIDE_CHAPS_T_7380), //D'hide chaps (t)

            new Item(Items.BLUE_SKIRT_G_7386), //Blue skirt (g)

            new Item(Items.BLUE_SKIRT_T_7388), //Blue skirt (t)

            new Item(Items.WIZARD_ROBE_G_7390), //Wizard robe (g)

            new Item(Items.WIZARD_ROBE_T_7392), //Wizard robe (t)

            new Item(Items.WIZARD_HAT_G_7394), //Wizard hat (g)

            new Item(Items.WIZARD_HAT_T_7396), //Wizard hat (t)

            new Item(Items.PADDLE_7414), //Paddle

            new Item(Items.ZOMBIE_SHIRT_7592), //Zombie shirt

            new Item(Items.ZOMBIE_TROUSERS_7593), //Zombie trousers

            new Item(Items.ZOMBIE_MASK_7594), //Zombie mask

            new Item(Items.ZOMBIE_GLOVES_7595), //Zombie gloves

            new Item(Items.ZOMBIE_BOOTS_7596), //Zombie boots

            new Item(Items.PICTURE_7672), //Picture

            new Item(Items.PERFECT_7674), //Perfect

            new Item(Items.YIN_YANG_AMULET_7803), //Yin yang amulet

            new Item(Items.EASTER_RING_7927), //Easter ring

            new Item(Items.FANCY_BOOTS_9005), //Fancy boots

            new Item(Items.FIGHTING_BOOTS_9006), //Fighting boots

            new Item(Items.SKULL_SCEPTRE_9013), //Skull sceptre

            new Item(Items.RED_GOBLIN_MAIL_9054), //Red goblin mail

            new Item(Items.YELLOW_GOBLIN_MAIL_9056), //Yellow goblin mail

            new Item(Items.GREEN_GOBLIN_MAIL_9057), //Green goblin mail

            new Item(Items.PURPLE_GOBLIN_MAIL_9058), //Purple goblin mail

            new Item(Items.PINK_GOBLIN_MAIL_9059), //Pink goblin mail

            new Item(Items.TORCH_9665), //Torch

            new Item(Items.STICK_9702), //Stick

            new Item(Items.TRAINING_SWORD_9703), //Training sword

            new Item(Items.TRAINING_SHIELD_9704), //Training shield

            new Item(Items.TRAINING_BOW_9705), //Training bow

            new Item(Items.TRAINING_ARROWS_9706), //Training arrows

            new Item(Items.GHOST_BUSTER_500_9906), //Ghost buster 500

            new Item(Items.GHOST_BUSTER_500_9907), //Ghost buster 500

            new Item(Items.GHOST_BUSTER_500_9908), //Ghost buster 500

            new Item(Items.GHOST_BUSTER_500_9909), //Ghost buster 500

            new Item(Items.GHOST_BUSTER_500_9910), //Ghost buster 500

            new Item(Items.GHOST_BUSTER_500_9911), //Ghost buster 500

            new Item(Items.JACK_LANTERN_MASK_9920), //Jack lantern mask

            new Item(Items.SKELETON_BOOTS_9921), //Skeleton boots

            new Item(Items.SKELETON_GLOVES_9922), //Skeleton gloves

            new Item(Items.SKELETON_LEGGINGS_9923), //Skeleton leggings

            new Item(Items.SKELETON_SHIRT_9924), //Skeleton shirt

            new Item(Items.SKELETON_MASK_9925), //Skeleton mask

            new Item(Items.WILLOW_COMP_BOW_10280), //Willow comp bow

            new Item(Items.RUNE_HELM_H1_10286), //Rune helm (h1)

            new Item(Items.RUNE_HELM_H2_10288), //Rune helm (h2)

            new Item(Items.RUNE_HELM_H3_10290), //Rune helm (h3)

            new Item(Items.RUNE_HELM_H4_10292), //Rune helm (h4)

            new Item(Items.RUNE_HELM_H5_10294), //Rune helm (h5)

            new Item(Items.ADAMANT_HELM_H1_10296), //Adamant helm (h1)

            new Item(Items.ADAMANT_HELM_H2_10298), //Adamant helm (h2)

            new Item(Items.ADAMANT_HELM_H3_10300), //Adamant helm (h3)

            new Item(Items.ADAMANT_HELM_H4_10302), //Adamant helm (h4)

            new Item(Items.ADAMANT_HELM_H5_10304), //Adamant helm (h5)

            new Item(Items.BLACK_HELM_H1_10306), //Black helm (h1)

            new Item(Items.BLACK_HELM_H2_10308), //Black helm (h2)

            new Item(Items.BLACK_HELM_H3_10310), //Black helm (h3)

            new Item(Items.BLACK_HELM_H4_10312), //Black helm (h4)

            new Item(Items.BLACK_HELM_H5_10314), //Black helm (h5)

            new Item(Items.STRENGTH_AMULET_T_10364), //Strength amulet(t)

            new Item(Items.AMULET_OF_MAGIC_T_10366), //Amulet of magic(t)

            new Item(Items.SNOWBALL_10501), //Snowball

            new Item(Items.REINDEER_HAT_10507), //Reindeer hat

            new Item(Items.PICTURE_10567), //Picture

            new Item(Items.PICTURE_10569), //Picture

            new Item(Items.PICTURE_10571), //Picture

            new Item(Items.PICTURE_10573), //Picture

            new Item(Items.PICTURE_10575), //Picture

            new Item(Items.PICTURE_10577), //Picture

            new Item(Items.PICTURE_10579), //Picture

            new Item(Items.MIME_MASK_10629), //Mime mask

            new Item(Items.PRINCESS_BLOUSE_10630), //Princess blouse

            new Item(Items.ZOMBIE_SHIRT_10631), //Zombie shirt

            new Item(Items.CAMO_TOP_10632), //Camo top

            new Item(Items.LEDERHOSEN_TOP_10633), //Lederhosen top

            new Item(Items.SHADE_ROBE_10634), //Shade robe

            new Item(Items.BLACK_SHIELD_H1_10665), //Black shield(h1)

            new Item(Items.ADAMANT_SHIELD_H1_10666), //Adamant shield(h1)

            new Item(Items.RUNE_SHIELD_H1_10667), //Rune shield(h1)

            new Item(Items.BLACK_SHIELD_H2_10668), //Black shield(h2)

            new Item(Items.ADAMANT_SHIELD_H2_10669), //Adamant shield(h2)

            new Item(Items.RUNE_SHIELD_H2_10670), //Rune shield(h2)

            new Item(Items.BLACK_SHIELD_H3_10671), //Black shield(h3)

            new Item(Items.ADAMANT_SHIELD_H3_10672), //Adamant shield(h3)

            new Item(Items.RUNE_SHIELD_H3_10673), //Rune shield(h3)

            new Item(Items.BLACK_SHIELD_H4_10674), //Black shield(h4)

            new Item(Items.ADAMANT_SHIELD_H4_10675), //Adamant shield(h4)

            new Item(Items.RUNE_SHIELD_H4_10676), //Rune shield(h4)

            new Item(Items.BLACK_SHIELD_H5_10677), //Black shield(h5)

            new Item(Items.ADAMANT_SHIELD_H5_10678), //Adamant shield(h5)

            new Item(Items.RUNE_SHIELD_H5_10679), //Rune shield(h5)

            new Item(Items.STUDDED_BODY_G_10680), //Studded body (g)

            new Item(Items.STUDDED_BODY_T_10681), //Studded body (t)

            new Item(Items.DHIDE_BODY_G_10682), //D'hide body(g)

            new Item(Items.DHIDE_BODY_T_10683), //D'hide body (t)

            new Item(Items.WIZARD_ROBE_G_10686), //Wizard robe (g)

            new Item(Items.WIZARD_ROBE_T_10687), //Wizard robe (t)

            new Item(Items.BLACK_PLATEBODY_T_10690), //Black platebody (t)

            new Item(Items.BLACK_PLATEBODY_G_10691), //Black platebody (g)

            new Item(Items.ADAM_PLATEBODY_T_10697), //Adam platebody (t)

            new Item(Items.ADAM_PLATEBODY_G_10698), //Adam platebody (g)

            new Item(Items.BLACK_HELM_H1_10699), //Black helm (h1)

            new Item(Items.BLACK_HELM_H2_10700), //Black helm (h2)

            new Item(Items.BLACK_HELM_H3_10701), //Black helm (h3)

            new Item(Items.BLACK_HELM_H4_10702), //Black helm (h4)

            new Item(Items.BLACK_HELM_H5_10703), //Black helm (h5)

            new Item(Items.RUNE_HELM_H1_10704), //Rune helm (h1)

            new Item(Items.RUNE_HELM_H2_10705), //Rune helm (h2)

            new Item(Items.RUNE_HELM_H3_10706), //Rune helm (h3)

            new Item(Items.RUNE_HELM_H4_10707), //Rune helm (h4)

            new Item(Items.RUNE_HELM_H5_10708), //Rune helm (h5)

            new Item(Items.ADAMANT_HELM_H1_10709), //Adamant helm (h1)

            new Item(Items.ADAMANT_HELM_H2_10710), //Adamant helm (h2)

            new Item(Items.ADAMANT_HELM_H3_10711), //Adamant helm (h3)

            new Item(Items.ADAMANT_HELM_H4_10712), //Adamant helm (h4)

            new Item(Items.ADAMANT_HELM_H5_10713), //Adamant helm (h5)

            new Item(Items.STRENGTH_AMULET_T_10736), //Strength amulet(t)

            new Item(Items.AMULET_OF_MAGIC_T_10738), //Amulet of magic(t)

            new Item(Items.ZAMORAK_PLATEBODY_10776), //Zamorak platebody

            new Item(Items.SARADOMIN_PLATE_10778), //Saradomin plate

            new Item(Items.GUTHIX_PLATEBODY_10780), //Guthix platebody

            new Item(Items.RUNE_PLATEBODY_G_10798), //Rune platebody (g)

            new Item(Items.RUNE_PLATEBODY_T_10800), //Rune platebody (t)

            new Item(Items.CHICKEN_FEET_11019), //Chicken feet

            new Item(Items.CHICKEN_WINGS_11020), //Chicken wings

            new Item(Items.CHICKEN_HEAD_11021), //Chicken head

            new Item(Items.CHICKEN_LEGS_11022), //Chicken legs

            new Item(Items.PHOENIX_CROSSBOW_11165), //Phoenix crossbow

            new Item(Items.PHOENIX_CROSSBOW_11167), //Phoenix crossbow

            new Item(Items.GRIM_REAPER_HOOD_11789), //Grim reaper hood

            new Item(Items.GRIM_REAPER_HOOD_11790), //Grim reaper hood

            new Item(Items.SNOWBALL_11951), //Snowball

            new Item(Items.SAFETY_GLOVES_12629), //Safety gloves

            new Item(Items.CHOCATRICE_CAPE_12634), //Chocatrice cape

            new Item(Items.CHOCATRICE_CAPE_12645), //Chocatrice cape

            new Item(Items.TOY_KITE_12844), //Toy kite

            new Item(Items.STONE_OF_POWER_12845), //Stone of power

            new Item(Items.STONE_OF_POWER_12846), //Stone of power

            new Item(Items.STONE_OF_POWER_12847), //Stone of power

            new Item(Items.STONE_OF_POWER_12848), //Stone of power

            new Item(Items.STONE_OF_POWER_12849), //Stone of power

            new Item(Items.SWORDFISH_GLOVES_12860), //Swordfish gloves

            new Item(Items.AIR_RUNECRAFTING_GLOVES_12863), //Air runecrafting gloves

            new Item(Items.WATER_RUNECRAFTING_GLOVES_12864), //Water runecrafting gloves

            new Item(Items.EARTH_RUNECRAFTING_GLOVES_12865), //Earth runecrafting gloves

            new Item(Items.DRUIDIC_MAGE_HOOD_100_12887), //Druidic mage hood 100

            new Item(Items.DRUIDIC_MAGE_HOOD_80_12888), //Druidic mage hood 80

            new Item(Items.DRUIDIC_MAGE_HOOD_60_12889), //Druidic mage hood 60

            new Item(Items.DRUIDIC_MAGE_HOOD_40_12890), //Druidic mage hood 40

            new Item(Items.DRUIDIC_MAGE_HOOD_20_12891), //Druidic mage hood 20

            new Item(Items.DRUIDIC_MAGE_HOOD_0_12892), //Druidic mage hood 0

            new Item(Items.DRUIDIC_MAGE_TOP_100_12894), //Druidic mage top 100

            new Item(Items.DRUIDIC_MAGE_TOP_80_12895), //Druidic mage top 80

            new Item(Items.DRUIDIC_MAGE_TOP_60_12896), //Druidic mage top 60

            new Item(Items.DRUIDIC_MAGE_TOP_40_12897), //Druidic mage top 40

            new Item(Items.DRUIDIC_MAGE_TOP_20_12898), //Druidic mage top 20

            new Item(Items.DRUIDIC_MAGE_TOP_0_12899), //Druidic mage top 0

            new Item(Items.DRUIDIC_MAGE_BOTTOM_100_12901), //Druidic mage bottom 100

            new Item(Items.DRUIDIC_MAGE_BOTTOM_80_12902), //Druidic mage bottom 80

            new Item(Items.DRUIDIC_MAGE_BOTTOM_60_12903), //Druidic mage bottom 60

            new Item(Items.DRUIDIC_MAGE_BOTTOM_40_12904), //Druidic mage bottom 40

            new Item(Items.DRUIDIC_MAGE_BOTTOM_20_12905), //Druidic mage bottom 20

            new Item(Items.DRUIDIC_MAGE_BOTTOM_0_12906), //Druidic mage bottom 0

            new Item(Items.ADAMANT_SPIKESHIELD_100_12908), //Adamant spikeshield 100

            new Item(Items.ADAMANT_SPIKESHIELD_80_12909), //Adamant spikeshield 80

            new Item(Items.ADAMANT_SPIKESHIELD_60_12910), //Adamant spikeshield 60

            new Item(Items.ADAMANT_SPIKESHIELD_40_12911), //Adamant spikeshield 40

            new Item(Items.ADAMANT_SPIKESHIELD_20_12912), //Adamant spikeshield 20

            new Item(Items.ADAMANT_SPIKESHIELD_0_12913), //Adamant spikeshield 0

            new Item(Items.ADAMANT_BERSERKER_SHIELD_100_12915), //Adamant berserker shield 100

            new Item(Items.ADAMANT_BERSERKER_SHIELD_80_12916), //Adamant berserker shield 80

            new Item(Items.ADAMANT_BERSERKER_SHIELD_60_12917), //Adamant berserker shield 60

            new Item(Items.ADAMANT_BERSERKER_SHIELD_40_12918), //Adamant berserker shield 40

            new Item(Items.ADAMANT_BERSERKER_SHIELD_20_12919), //Adamant berserker shield 20

            new Item(Items.ADAMANT_BERSERKER_SHIELD_0_12920), //Adamant berserker shield 0

            new Item(Items.RUNE_SPIKESHIELD_100_12922), //Rune spikeshield 100

            new Item(Items.RUNE_SPIKESHIELD_80_12923), //Rune spikeshield 80

            new Item(Items.RUNE_SPIKESHIELD_60_12924), //Rune spikeshield 60

            new Item(Items.RUNE_SPIKESHIELD_40_12925), //Rune spikeshield 40

            new Item(Items.RUNE_SPIKESHIELD_20_12926), //Rune spikeshield 20

            new Item(Items.RUNE_SPIKESHIELD_0_12927), //Rune spikeshield 0

            new Item(Items.RUNE_BERSERKER_SHIELD_100_12929), //Rune berserker shield 100

            new Item(Items.RUNE_BERSERKER_SHIELD_80_12930), //Rune berserker shield 80

            new Item(Items.RUNE_BERSERKER_SHIELD_60_12931), //Rune berserker shield 60

            new Item(Items.RUNE_BERSERKER_SHIELD_40_12932), //Rune berserker shield 40

            new Item(Items.RUNE_BERSERKER_SHIELD_20_12933), //Rune berserker shield 20

            new Item(Items.RUNE_BERSERKER_SHIELD_0_12934), //Rune berserker shield 0

            new Item(Items.GREEN_DHIDE_COIF_100_12936), //Green d'hide coif 100

            new Item(Items.GREEN_DHIDE_COIF_80_12937), //Green d'hide coif 80

            new Item(Items.GREEN_DHIDE_COIF_60_12938), //Green d'hide coif 60

            new Item(Items.GREEN_DHIDE_COIF_40_12939), //Green d'hide coif 40

            new Item(Items.GREEN_DHIDE_COIF_20_12940), //Green d'hide coif 20

            new Item(Items.GREEN_DHIDE_COIF_0_12941), //Green d'hide coif 0

            new Item(Items.COMBAT_HOOD_100_12964), //Combat hood 100

            new Item(Items.COMBAT_HOOD_80_12965), //Combat hood 80

            new Item(Items.COMBAT_HOOD_60_12966), //Combat hood 60

            new Item(Items.COMBAT_HOOD_40_12967), //Combat hood 40

            new Item(Items.COMBAT_HOOD_20_12968), //Combat hood 20

            new Item(Items.COMBAT_HOOD_0_12969), //Combat hood 0

            new Item(Items.COMBAT_ROBE_TOP_100_12971), //Combat robe top 100

            new Item(Items.COMBAT_ROBE_TOP_80_12972), //Combat robe top 80

            new Item(Items.COMBAT_ROBE_TOP_60_12973), //Combat robe top 60

            new Item(Items.COMBAT_ROBE_TOP_40_12974), //Combat robe top 40

            new Item(Items.COMBAT_ROBE_TOP_20_12975), //Combat robe top 20

            new Item(Items.COMBAT_ROBE_TOP_0_12976), //Combat robe top 0

            new Item(Items.COMBAT_ROBE_BOTTOM_100_12978), //Combat robe bottom 100

            new Item(Items.COMBAT_ROBE_BOTTOM_80_12979), //Combat robe bottom 80

            new Item(Items.COMBAT_ROBE_BOTTOM_60_12980), //Combat robe bottom 60

            new Item(Items.COMBAT_ROBE_BOTTOM_40_12981), //Combat robe bottom 40

            new Item(Items.COMBAT_ROBE_BOTTOM_20_12982), //Combat robe bottom 20

            new Item(Items.COMBAT_ROBE_BOTTOM_0_12983), //Combat robe bottom 0

            new Item(Items.BRONZE_GAUNTLETS_12985), //Bronze gauntlets

            new Item(Items.WORN_OUT_BRONZE_GAUNTLETS_12986), //Worn-out bronze gauntlets

            new Item(Items.IRON_GAUNTLETS_12988), //Iron gauntlets

            new Item(Items.WORN_OUT_IRON_GAUNTLETS_12989), //Worn-out iron gauntlets

            new Item(Items.STEEL_GAUNTLETS_12991), //Steel gauntlets

            new Item(Items.WORN_OUT_STEEL_GAUNTLETS_12992), //Worn-out steel gauntlets

            new Item(Items.BLACK_GAUNTLETS_12994), //Black gauntlets

            new Item(Items.WORN_OUT_BLACK_GAUNTLETS_12995), //Worn-out black gauntlets

            new Item(Items.MITHRIL_GAUNTLETS_12997), //Mithril gauntlets

            new Item(Items.WORN_OUT_MITHRIL_GAUNTLETS_12998), //Worn-out mithril gauntlets

            new Item(Items.ADAMANT_GAUNTLETS_13000), //Adamant gauntlets

            new Item(Items.WORN_OUT_ADAMANT_GAUNTLETS_13001), //Worn-out adamant gauntlets

            new Item(Items.RUNE_GAUNTLETS_13003), //Rune gauntlets

            new Item(Items.WORN_OUT_RUNE_GAUNTLETS_13004), //Worn-out rune gauntlets

            new Item(Items.RUNE_HATCHET_13469), //Rune axe

            new Item(Items.RUNE_BATTLEAXE_13471), //Rune battleaxe

            new Item(Items.RUNE_WARHAMMER_13473), //Rune warhammer

            new Item(Items.RUNE_LONGSWORD_13474), //Rune longsword

            new Item(Items.RUNE_SCIMITAR_13476), //Rune scimitar

            new Item(Items.RUNE_PICKAXE_13480), //Rune pickaxe

            new Item(Items.RUNE_PLATEBODY_13482), //Rune platebody

            new Item(Items.GREEN_DHIDE_BODY_13483), //Green d'hide body

            new Item(Items.RUNE_PLATELEGS_13487), //Rune platelegs

            new Item(Items.RUNE_PLATESKIRT_13489), //Rune plateskirt

            new Item(Items.GREEN_DHIDE_CHAPS_13491), //Green d'hide chaps

            new Item(Items.RUNE_FULL_HELM_13496), //Rune full helm

            new Item(Items.GREEN_DHIDE_VAMBRACES_13497), //Green d'hide vamb

            new Item(Items.RUNE_KITESHIELD_13507), //Rune kiteshield

            new Item(Items.MAPLE_LONGBOW_13523), //Maple longbow

            new Item(Items.MAPLE_SHORTBOW_13524), //Maple shortbow

            new Item(Items.RED_PARTYHAT_13531), //Red partyhat

            new Item(Items.YELLOW_PARTYHAT_13532), //Yellow partyhat

            new Item(Items.BLUE_PARTYHAT_13533), //Blue partyhat

            new Item(Items.GREEN_PARTYHAT_13534), //Green partyhat

            new Item(Items.PURPLE_PARTYHAT_13535), //Purple partyhat

            new Item(Items.WHITE_PARTYHAT_13536), //White partyhat

            new Item(Items.SANTA_HAT_13537), //Santa hat

            new Item(Items.GREEN_HWEEN_MASK_13538), //Green h'ween mask

            new Item(Items.BLUE_HWEEN_MASK_13539), //Blue h'ween mask

            new Item(Items.RED_HWEEN_MASK_13540), //Red h'ween mask

            new Item(Items.WILLOW_COMP_BOW_13541), //Willow comp bow

            new Item(Items.EXPLORERS_RING_1_13560), //Explorer's ring 1

            new Item(Items.EXPLORERS_RING_2_13561), //Explorer's ring 2

            new Item(Items.EXPLORERS_RING_3_13562), //Explorer's ring 3

            new Item(Items.RUNECRAFTER_HAT_13613), //Runecrafter hat

            new Item(Items.RUNECRAFTER_ROBE_13614), //Runecrafter robe

            new Item(Items.RUNECRAFTER_HAT_13615), //Runecrafter hat

            new Item(Items.RUNECRAFTER_HAT_13616), //Runecrafter hat

            new Item(Items.RUNECRAFTER_SKIRT_13617), //Runecrafter skirt

            new Item(Items.RUNECRAFTER_GLOVES_13618), //Runecrafter gloves

            new Item(Items.RUNECRAFTER_ROBE_13619), //Runecrafter robe

            new Item(Items.RUNECRAFTER_HAT_13620), //Runecrafter hat

            new Item(Items.RUNECRAFTER_HAT_13621), //Runecrafter hat

            new Item(Items.RUNECRAFTER_SKIRT_13622), //Runecrafter skirt

            new Item(Items.RUNECRAFTER_GLOVES_13623), //Runecrafter gloves

            new Item(Items.RUNECRAFTER_ROBE_13624), //Runecrafter robe

            new Item(Items.RUNECRAFTER_HAT_13625), //Runecrafter hat

            new Item(Items.RUNECRAFTER_HAT_13626), //Runecrafter hat

            new Item(Items.RUNECRAFTER_SKIRT_13627), //Runecrafter skirt

            new Item(Items.RUNECRAFTER_GLOVES_13628), //Runecrafter gloves

            new Item(Items.AIR_TALISMAN_STAFF_13630), //Air talisman staff

            new Item(Items.MIND_TALISMAN_STAFF_13631), //Mind talisman staff

            new Item(Items.WATER_TALISMAN_STAFF_13632), //Water talisman staff

            new Item(Items.EARTH_TALISMAN_STAFF_13633), //Earth talisman staff

            new Item(Items.FIRE_TALISMAN_STAFF_13634), //Fire talisman staff

            new Item(Items.BODY_TALISMAN_STAFF_13635), //Body talisman staff

            new Item(Items.YELLOW_ATTRACTOR_13643), //Yellow attractor

            new Item(Items.YELLOW_REPELLER_13644), //Yellow repeller

            new Item(Items.GREEN_ATTRACTOR_13645), //Green attractor

            new Item(Items.GREEN_REPELLER_13646), //Green repeller

            new Item(Items.RUNECRAFTER_HAT_13657), //Runecrafter hat

            new Item(Items.RUNECRAFTER_HAT_13658), //Runecrafter hat

            new Item(Items.RUNE_DAGGER_13765), //Rune dagger

            new Item(Items.RUNE_SWORD_13777), //Rune sword

            new Item(Items.RUNE_2H_SWORD_13778), //Rune 2h sword

            new Item(Items.RUNE_MACE_13780), //Rune mace

            new Item(Items.RUNE_CHAINBODY_13781), //Rune chainbody

            new Item(Items.RUNE_MED_HELM_13783), //Rune med helm

            new Item(Items.RUNE_SQ_SHIELD_13787), //Rune sq shield

            new Item(Items.RUNE_PLATEBODY_G_13800), //Rune platebody (g)

            new Item(Items.RUNE_PLATELEGS_G_13801), //Rune platelegs (g)

            new Item(Items.RUNE_PLATESKIRT_G_13802), //Rune plateskirt (g)

            new Item(Items.RUNE_FULL_HELM_G_13803), //Rune full helm(g)

            new Item(Items.RUNE_KITESHIELD_G_13804), //Rune kiteshield (g)

            new Item(Items.RUNE_PLATEBODY_T_13805), //Rune platebody (t)

            new Item(Items.RUNE_PLATELEGS_T_13806), //Rune platelegs (t)

            new Item(Items.RUNE_PLATESKIRT_T_13807), //Rune plateskirt (t)

            new Item(Items.RUNE_FULL_HELM_T_13808), //Rune full helm (t)

            new Item(Items.RUNE_KITESHIELD_T_13809), //Rune kiteshield (t)

            new Item(Items.ZAMORAK_PLATEBODY_13820), //Zamorak platebody

            new Item(Items.ZAMORAK_PLATELEGS_13821), //Zamorak platelegs

            new Item(Items.ZAMORAK_PLATESKIRT_13822), //Zamorak plateskirt

            new Item(Items.ZAMORAK_FULL_HELM_13823), //Zamorak full helm

            new Item(Items.ZAMORAK_KITESHIELD_13824), //Zamorak kiteshield

            new Item(Items.SARADOMIN_PLATEBODY_13825), //Saradomin platebody

            new Item(Items.SARADOMIN_PLATELEGS_13826), //Saradomin platelegs

            new Item(Items.SARADOMIN_PLATESKIRT_13827), //Saradomin plateskirt

            new Item(Items.SARADOMIN_FULL_HELM_13828), //Saradomin full helm

            new Item(Items.SARADOMIN_KITESHIELD_13829), //Saradomin kiteshield

            new Item(Items.GUTHIX_PLATEBODY_13830), //Guthix platebody

            new Item(Items.GUTHIX_PLATELEGS_13831), //Guthix platelegs

            new Item(Items.GUTHIX_PLATESKIRT_13832), //Guthix plateskirt

            new Item(Items.GUTHIX_FULL_HELM_13833), //Guthix full helm

            new Item(Items.GUTHIX_KITESHIELD_13834), //Guthix kiteshield

            new Item(Items.CORRUPT_DRAGON_CHAINBODY_13958), //Corrupt dragon chainbody

            new Item(Items.CORRUPT_DRAGON_CHAINBODY_DEG_13960), //Corrupt dragon chainbody (deg)

            new Item(Items.CORRUPT_DRAGON_MED_HELM_13961), //Corrupt dragon med helm

            new Item(Items.CORRUPT_DRAGON_MED_HELM_DEG_13963), //Corrupt dragon med helm (deg)

            new Item(Items.CORRUPT_DRAGON_SQ_SHIELD_13964), //Corrupt dragon sq shield

            new Item(Items.CORRUPT_DRAGON_SQ_SHIELD_DEG_13966), //Corrupt dragon sq shield (deg)

            new Item(Items.CORRUPT_DRAGON_PLATESKIRT_13967), //Corrupt dragon plateskirt

            new Item(Items.CORRUPT_DRAGON_PLATESKIRT_DEG_13969), //Corrupt dragon plateskirt (deg)

            new Item(Items.CORRUPT_DRAGON_PLATELEGS_13970), //Corrupt dragon platelegs

            new Item(Items.CORRUPT_DRAGON_PLATELEGS_DEG_13972), //Corrupt dragon platelegs (deg)

            new Item(Items.CORRUPT_DRAGON_BATTLEAXE_13973), //Corrupt dragon battleaxe

            new Item(Items.C_DRAGON_BATTLEAXE_DEG_13975), //C. dragon battleaxe (deg)

            new Item(Items.CORRUPT_DRAGON_DAGGER_13976), //Corrupt dragon dagger

            new Item(Items.C_DRAGON_DAGGER_DEG_13978), //C. dragon dagger (deg)

            new Item(Items.CORRUPT_DRAGON_SCIMITAR_13979), //Corrupt dragon scimitar

            new Item(Items.C_DRAGON_SCIMITAR_DEG_13981), //C. dragon scimitar (deg)

            new Item(Items.CORRUPT_DRAGON_LONGSWORD_13982), //Corrupt dragon longsword

            new Item(Items.C_DRAGON_LONGSWORD_DEG_13984), //C. dragon longsword (deg)

            new Item(Items.CORRUPT_DRAGON_MACE_13985), //Corrupt dragon mace

            new Item(Items.CORRUPT_DRAGON_MACE_DEG_13987), //Corrupt dragon mace (deg)

            new Item(Items.CORRUPT_DRAGON_SPEAR_13988), //Corrupt dragon spear

            new Item(Items.CORRUPT_DRAGON_SPEAR_DEG_13990), //Corrupt dragon spear (deg)

            new Item(Items.BROOMSTICK_14057), //Broomstick

            new Item(Items.WARLOCK_TOP_14076), //Warlock top

            new Item(Items.WARLOCK_LEGS_14077), //Warlock legs

            new Item(Items.WITCH_TOP_14078), //Witch top

            new Item(Items.WITCH_SKIRT_14079), //Witch skirt

            new Item(Items.WITCH_CLOAK_14080), //Witch cloak

            new Item(Items.WARLOCK_CLOAK_14081), //Warlock cloak

            new Item(Items.WITCH_TOP_14086), //Witch top

            new Item(Items.WITCH_SKIRT_14087), //Witch skirt

            new Item(Items.WITCH_CLOAK_14088), //Witch cloak

            new Item(Items.SANTA_COSTUME_TOP_14595), //Santa costume top

            new Item(Items.ICE_AMULET_14596), //Ice amulet

            new Item(Items.ICE_AMULET_14599), //Ice amulet

            new Item(Items.SANTA_COSTUME_TOP_14600), //Santa costume top

            new Item(Items.SANTA_COSTUME_TOP_14601), //Santa costume top

            new Item(Items.SANTA_COSTUME_GLOVES_14602), //Santa costume gloves

            new Item(Items.SANTA_COSTUME_LEGS_14603), //Santa costume legs

            new Item(Items.SANTA_COSTUME_LEGS_14604), //Santa costume legs

            new Item(Items.SANTA_COSTUME_BOOTS_14605) //Santa costume boots
            ));
}