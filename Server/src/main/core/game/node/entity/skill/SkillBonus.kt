package core.game.node.entity.skill

/**
 * Stores a skill modifier and its flat bonus.
 * @author Emperor
 */
class SkillBonus @JvmOverloads constructor(
    val skillId: Int,
    val bonus: Double,
    val baseBonus: Int = 0,
)
