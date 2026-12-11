package core.game.node.entity.player.link.appearance

/**
 * Provides the default body parts for each gender.
 * @author 'Vexia
 */
enum class Gender(val appearanceCache: Array<BodyPart>) {
    MALE(arrayOf(BodyPart(0), BodyPart(10), BodyPart(18), BodyPart(26), BodyPart(33), BodyPart(36), BodyPart(42))),
    FEMALE(arrayOf(BodyPart(45), BodyPart(1000), BodyPart(56), BodyPart(61), BodyPart(68), BodyPart(70), BodyPart(79)));

    fun generateCache(): Array<BodyPart> = Array(appearanceCache.size) { i -> BodyPart(appearanceCache[i].look) }

    fun toByte(): Byte = if (this === MALE) 0 else 1

    fun asByte(value: Byte): Gender = if (value.toInt() == 0) MALE else FEMALE
}
