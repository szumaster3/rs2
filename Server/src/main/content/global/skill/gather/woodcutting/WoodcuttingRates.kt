package content.global.skill.gather.woodcutting

import content.data.skill.SkillingTool

// Level 1 and 99 thresholds, from bronze through dragon.
enum class WoodcuttingRates(private vararg val rates: Pair<Int, Int>) {
    NORMAL(64 to 200, 96 to 300, 128 to 400, 144 to 450, 160 to 500, 192 to 600, 224 to 700, 240 to 750),
    BURNT(64 to 200, 96 to 300, 128 to 400, 144 to 450, 160 to 500, 192 to 600, 224 to 700, 240 to 750),
    ACHEY(64 to 200, 96 to 300, 128 to 400, 144 to 450, 160 to 500, 192 to 600, 224 to 700, 240 to 750),
    OAK(32 to 100, 48 to 150, 64 to 200, 72 to 225, 80 to 250, 96 to 300, 112 to 350, 120 to 375),
    WILLOW(16 to 50, 24 to 75, 32 to 100, 36 to 112, 40 to 125, 48 to 150, 56 to 175, 60 to 189),
    MAPLE(8 to 25, 12 to 37, 16 to 50, 18 to 56, 20 to 62, 24 to 75, 28 to 87, 30 to 91),
    YEW(4 to 12, 6 to 19, 8 to 25, 9 to 28, 10 to 31, 12 to 37, 14 to 44, 15 to 49),
    MAGIC(2 to 6, 3 to 9, 4 to 12, 5 to 13, 5 to 15, 6 to 18, 7 to 21, 6 to 24),
    HOLLOW(18 to 26, 28 to 40, 36 to 54, 42 to 57, 46 to 68, 59 to 81, 64 to 94, 70 to 115),
    TEAK(15 to 46, 23 to 70, 31 to 94, 35 to 109, 39 to 124, 47 to 148, 55 to 172, 59 to 187),
    MAHOGANY(8 to 25, 12 to 38, 16 to 51, 18 to 60, 20 to 69, 24 to 82, 28 to 95, 30 to 104),
    ARCTIC_PINE(6 to 30, 8 to 44, 10 to 58, 11 to 65, 12 to 72, 14 to 86, 16 to 100, 17 to 107),
    EUCALYPTUS(5 to 16, 8 to 25, 11 to 34, 12 to 38, 13 to 42, 16 to 51, 19 to 60, 20 to 64),
    IVY(7 to 11, 9 to 17, 11 to 23, 13 to 25, 15 to 27, 17 to 33, 19 to 39, 21 to 41);

    fun forTool(tool: SkillingTool): Pair<Int, Int>? = when (tool) {
        SkillingTool.BRONZE_AXE -> rates[0]
        SkillingTool.IRON_AXE -> rates[1]
        SkillingTool.STEEL_AXE -> rates[2]
        SkillingTool.BLACK_AXE -> rates[3]
        SkillingTool.MITHRIL_AXE -> rates[4]
        SkillingTool.ADAMANT_AXE -> rates[5]
        SkillingTool.RUNE_AXE, SkillingTool.SACRED_CLAY_AXE, SkillingTool.VOLATILE_CLAY_AXE -> rates[6]
        SkillingTool.DRAGON_AXE, SkillingTool.INFERNO_ADZE -> rates[7]
        else -> null
    }
}
