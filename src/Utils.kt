import kotlin.io.path.Path
import kotlin.io.path.readText

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String) = readEntireInput(name).lines()

fun readEntireInput(name: String) = Path("src/$name.txt").readText()

fun List<Int>.product() = this.reduce { acc, i -> acc * i }

fun checkAnswer(actual: Int, expected: Int) {
    check(actual == expected) { "Expected $expected, but got $actual" }
}