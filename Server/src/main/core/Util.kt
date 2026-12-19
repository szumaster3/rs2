package core

import java.util.*
import kotlin.math.max
import kotlin.math.min

object Util {
    fun capitalize(name: String?): String? {
        if (!name.isNullOrEmpty()) {
            val chars = name.toCharArray()
            chars[0] = chars[0].uppercaseChar()
            return String(chars)
        } else {
            return name
        }
    }
    fun enumToString(name: String): String? {
        var name = name
        name = name.lowercase(Locale.getDefault())
        name = name.replace("_".toRegex(), " ")
        return capitalize(name)
    }
    fun clamp(input: Double, min: Double, max: Double): Double {
        return max(min(input, max), min)
    }
}
