import kotlin.io.path.Path
import kotlin.io.path.readText

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String) = Path("src/$name.txt").readText().trim().lines()

/**
 * Converts string to md5 hash.
 */
fun List<Int>.product() = this.reduce { acc, i -> acc * i }


fun checkAnswer(actual: Int, expected: Int) {
    check(actual == expected) { "Expected $expected, but got $actual" }
}