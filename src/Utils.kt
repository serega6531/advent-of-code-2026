import kotlin.io.path.Path
import kotlin.io.path.readText

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String) = readEntireInput(name).lines()

fun readEntireInput(name: String) = Path("src/$name.txt").readText()

fun List<Int>.product() = this.reduce { acc, i -> acc * i }

fun <T> List<T>.productOf(function: (T) -> Long): Long = this.fold(1) { acc, value -> acc * function(value) }

fun <T> checkAnswer(actual: T, expected: T) {
    check(actual == expected) { "Expected $expected, but got $actual" }
}

operator fun <T> List<List<T>>.get(yx: YX): T {
    return this[yx.y][yx.x]
}

fun <T : Any> List<List<T>>.getOrNull(yx: YX): T? {
    return if (yx.isInside(this.size - 1, this[0].size - 1)) get(yx) else null
}

fun <T> List<List<T>>.with(yx: YX, newValue: T): List<List<T>> {
    return this.mapIndexed { y, row ->
        row.mapIndexed { x, current ->
            if (YX(y, x) == yx) newValue else current
        }
    }
}

fun <T> List<List<T>>.with(newValues: Map<YX, T>): List<List<T>> {
    return this.mapIndexed { y, row ->
        row.mapIndexed { x, current ->
            newValues[YX(y, x)] ?: current
        }
    }
}

fun <T> List<List<T>>.indices(): List<YX> {
    return indices.flatMap { y ->
        this[y].indices.map { x ->
            YX(y, x)
        }
    }
}

data class YX(val y: Int, val x: Int) {
    override fun toString(): String = "($y, $x)"

    operator fun plus(dir: DirectionOffset): YX {
        return YX(this.y + dir.dy, this.x + dir.dx)
    }

    fun isInside(maxY: Int, maxX: Int): Boolean {
        return y in 0..maxY && x in 0..maxX
    }

    fun <T> isInside(field: List<List<T>>): Boolean {
        return isInside(field.size - 1, field[0].size - 1)
    }
}

data class DirectionOffset(val dy: Int, val dx: Int) {
    companion object {
        val UP = DirectionOffset(-1, 0)
        val DOWN = DirectionOffset(1, 0)
        val LEFT = DirectionOffset(0, -1)
        val RIGHT = DirectionOffset(0, 1)

        val cardinals = listOf(
            DirectionOffset(-1, 0),
            DirectionOffset(0, 1),
            DirectionOffset(1, 0),
            DirectionOffset(0, -1)
        )
    }

    fun negate(): DirectionOffset = DirectionOffset(-dy, -dx)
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