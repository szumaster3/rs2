package content.minigame.barrows

/**
 * Represents the available Barrows puzzles and their model sequences and answers.
 * @author Kris (30/11/2018)
 */
internal enum class BarrowsPuzzleType(val answer: Int, val sequence: IntArray, val options: IntArray) {
    ARROWS(        6713, intArrayOf(6716, 6717, 6718), intArrayOf(6713, 6714, 6715)),
    SQUARES(       6719, intArrayOf(6722, 6723, 6724), intArrayOf(6719, 6720, 6721)),
    SQUARES_OFFSET(6725, intArrayOf(6728, 6729, 6730), intArrayOf(6725, 6726, 6727)),
    SHAPES(        6731, intArrayOf(6734, 6735, 6736), intArrayOf(6731, 6732, 6733)),
}
