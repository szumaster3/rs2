package content.global.skill.gather.woodcutting

import content.data.skill.SkillingTool

enum class WoodcuttingRates(private val rates: Map<SkillingTool, Pair<Int, Int>>) {
    NORMAL(mapOf(
        SkillingTool.BRONZE_AXE to (64 to 200),
        SkillingTool.IRON_AXE to (96 to 300),
        SkillingTool.STEEL_AXE to (128 to 400),
        SkillingTool.BLACK_AXE to (144 to 450),
        SkillingTool.MITHRIL_AXE to (160 to 500),
        SkillingTool.ADAMANT_AXE to (192 to 600),
        SkillingTool.RUNE_AXE to (224 to 700)
    )),
    BURNT(mapOf(
        SkillingTool.BRONZE_AXE to (64 to 200),
        SkillingTool.IRON_AXE to (96 to 300),
        SkillingTool.STEEL_AXE to (128 to 400),
        SkillingTool.BLACK_AXE to (144 to 450),
        SkillingTool.MITHRIL_AXE to (160 to 500),
        SkillingTool.ADAMANT_AXE to (192 to 600),
        SkillingTool.RUNE_AXE to (224 to 700)
    )),
    ACHEY(mapOf(
        SkillingTool.BRONZE_AXE to (64 to 200),
        SkillingTool.IRON_AXE to (96 to 300),
        SkillingTool.STEEL_AXE to (128 to 400),
        SkillingTool.BLACK_AXE to (144 to 450),
        SkillingTool.MITHRIL_AXE to (160 to 500),
        SkillingTool.ADAMANT_AXE to (192 to 600),
        SkillingTool.RUNE_AXE to (224 to 700)
    )),
    OAK(mapOf(
        SkillingTool.BRONZE_AXE to (32 to 100),
        SkillingTool.IRON_AXE to (48 to 150),
        SkillingTool.STEEL_AXE to (64 to 200),
        SkillingTool.BLACK_AXE to (72 to 225),
        SkillingTool.MITHRIL_AXE to (80 to 250),
        SkillingTool.ADAMANT_AXE to (96 to 300),
        SkillingTool.RUNE_AXE to (112 to 350)
    )),
    WILLOW(mapOf(
        SkillingTool.BRONZE_AXE to (16 to 50),
        SkillingTool.IRON_AXE to (24 to 75),
        SkillingTool.STEEL_AXE to (32 to 100),
        SkillingTool.BLACK_AXE to (36 to 112),
        SkillingTool.MITHRIL_AXE to (40 to 125),
        SkillingTool.ADAMANT_AXE to (48 to 150),
        SkillingTool.RUNE_AXE to (56 to 175)
    )),
    MAPLE(mapOf(
        SkillingTool.BRONZE_AXE to (8 to 25),
        SkillingTool.IRON_AXE to (12 to 37),
        SkillingTool.STEEL_AXE to (16 to 50),
        SkillingTool.BLACK_AXE to (18 to 56),
        SkillingTool.MITHRIL_AXE to (20 to 62),
        SkillingTool.ADAMANT_AXE to (24 to 75),
        SkillingTool.RUNE_AXE to (28 to 87)
    )),
    YEW(mapOf(
        SkillingTool.BRONZE_AXE to (4 to 12),
        SkillingTool.IRON_AXE to (6 to 19),
        SkillingTool.STEEL_AXE to (8 to 25),
        SkillingTool.BLACK_AXE to (9 to 28),
        SkillingTool.MITHRIL_AXE to (10 to 31),
        SkillingTool.ADAMANT_AXE to (12 to 37),
        SkillingTool.RUNE_AXE to (14 to 44)
    )),
    MAGIC(mapOf(
        SkillingTool.BRONZE_AXE to (2 to 6),
        SkillingTool.IRON_AXE to (3 to 9),
        SkillingTool.STEEL_AXE to (4 to 12),
        SkillingTool.BLACK_AXE to (5 to 13),
        SkillingTool.MITHRIL_AXE to (5 to 15),
        SkillingTool.ADAMANT_AXE to (6 to 18),
        SkillingTool.RUNE_AXE to (7 to 21)
    )),
    HOLLOW(mapOf(
        SkillingTool.BRONZE_AXE to (18 to 26),
        SkillingTool.IRON_AXE to (28 to 40),
        SkillingTool.STEEL_AXE to (36 to 54),
        SkillingTool.BLACK_AXE to (42 to 57),
        SkillingTool.MITHRIL_AXE to (46 to 68),
        SkillingTool.ADAMANT_AXE to (59 to 81),
        SkillingTool.RUNE_AXE to (64 to 94)
    ));

    fun forTool(tool: SkillingTool): Pair<Int, Int>? = rates[tool]
}

