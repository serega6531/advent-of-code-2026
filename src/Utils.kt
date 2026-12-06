import kotlin.io.path.Path
import kotlin.io.path.readText

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String) = readEntireInput(name).lines()

fun readEntireInput(name: String) = Path("src/$name.txt").readText()

fun List<Int>.product() = this.reduce { acc, i -> acc * i }

fun <T> checkAnswer(actual: T, expected: T) {
    check(actual == expected) { "Expected $expected, but got $actual" }
}

operator fun <T> List<List<T>>.get(yx: YX): T {
    return this[yx.y][yx.x]
}

fun <T : Any> List<List<T>>.getOrNull(yx: YX): T? {
    return if (yx.isInside(this.size - 1, this[0].size - 1)) get(yx) else null
}

data class YX(val y: Int, val x: Int) {
    override fun toString(): String = "($y, $x)"

    fun isInside(maxY: Int, maxX: Int): Boolean {
        return y in 0..maxY && x in 0..maxX
    }
}

enum class Color {
    RED, ORANGE, YELLOW, GREEN, BLUE, VIOLET;

    companion object {
        fun parse(c: Char) = when (c) {
            'r' -> RED
            'o' -> ORANGE
            'y' -> YELLOW
            'g' -> GREEN
            'b' -> BLUE
            'v' -> VIOLET
            else -> throw IllegalArgumentException("Invalid color: $c")
        }
    }
}