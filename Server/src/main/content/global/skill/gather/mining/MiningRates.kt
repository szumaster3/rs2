package content.global.skill.gather.mining

import content.global.skill.gather.SkillUtils

enum class MiningRates(val low: Int, val high: Int) {
    RUNE_ESSENCE_TABLE(256, 256),
    CLAY_ROCK_TABLE(128, 400),
    COPPER_ROCK_TABLE(128, 400),
    TIN_ROCK_TABLE(128, 400),
    IRON_ROCK_TABLE(96, 350),
    COAL_ROCK_TABLE(16, 100),
    GOLD_ROCK_TABLE(7, 75),
    SILVER_ROCK_TABLE(25, 200),
    MITHRIL_ROCK_TABLE(5, 50),
    ADAMANTITE_ROCK_TABLE(2, 25),
    RUNITE_ROCK_TABLE(1, 18),
    BLURITE_ROCK(95, 350),
    GEM_ROCK(28, 70),
    DESERTRESCUE_ROCK(128, 400),
    LIMESTONE_ROCK3(95, 310),
    LIMESTONE_ROCK2(95, 310),
    LIMESTONE_ROCK1(95, 310),
    MAGIC_STONE(200, 375),
    GRANITE_5KG(6, 64),
    GRANITE_2KG(8, 75),
    GRANITE_500G(16, 100),
    SANDSTONE_10KG(4, 50),
    SANDSTONE_5KG(8, 75),
    SANDSTONE_2KG(16, 100),
    SANDSTONE_1KG(25, 200);

    fun success(level: Int, multiplier: Int = 1): Boolean =
        SkillUtils.statRandom(level, low * multiplier, high * multiplier)
}
