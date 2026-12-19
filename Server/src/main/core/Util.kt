package core

import java.util.*
import kotlin.math.max
import kotlin.math.min

object Util {
    private val numberNames = arrayOf(
        "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
        "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen",
        "seventeen", "eighteen", "nineteen"
    )
    private val tensNames = arrayOf(
        "", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"
    )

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

    fun convert(number: Int): String = convertNumberToWords(number)

    fun convertNumberToWords(number: Int): String = convertNumber(number.toLong())

    private fun convertNumber(number: Long): String = when {
        number < 0 -> "minus ${convertNumber(-number)}"
        number < 20 -> numberNames[number.toInt()]
        number < 100 -> combine(number, 10, tensNames[(number / 10).toInt()])
        number < 1_000 -> combine(number, 100, "hundred")
        number < 1_000_000 -> combine(number, 1_000, "thousand")
        number < 1_000_000_000 -> combine(number, 1_000_000, "million")
        else -> combine(number, 1_000_000_000, "billion")
    }

    /**
     * Combines a number group with its remaining value.
     */
    private fun combine(number: Long, divisor: Long, name: String): String {
        val prefix = if (divisor == 10L) name else "${convertNumber(number / divisor)} $name"
        val remainder = number % divisor
        return if (remainder == 0L) prefix else "$prefix ${convertNumber(remainder)}"
    }
}
