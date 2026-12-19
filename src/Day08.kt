import kotlin.math.ceil
import kotlin.math.sqrt

object Day08 {
    private fun parseInput(input: String): Input {
        val match = Regex(
            """
                Seed: ([a-z]+)
                Password start: (\d+)
                Password length: (\d+)
            """.trimIndent()
        ).matchEntire(input)

        return checkNotNull(match).destructured.let { [seed, start, length] ->
            Input(seed, start.toInt(), length.toInt())
        }
    }

    private fun stepNumberBySeedMinLength(length: Long, seedLength: Int): Long {
        // seed_length + number*(number-1)/2 >= length
        // number^2 - number - 2 * (length - seed_length) >= 0
        val discriminant = 1 + 8 * (length - seedLength)
        val number = (-1 + sqrt(discriminant.toDouble())) / 2
        return ceil(number).toLong()
    }

    private fun lengthByStepNumber(stepNumber: Long, seedLength: Int): Long {
        return stepNumber * (stepNumber - 1) / 2 + seedLength
    }

    private fun charAt(index: Long, seed: String): Char {
        if (index < seed.length) {
            return seed[index.toInt()]
        }

        val stepNumber = stepNumberBySeedMinLength(index + 1, seed.length)
        val lengthBefore = lengthByStepNumber(stepNumber, seed.length)
        val indexInStep = index - lengthBefore
        val copiedFrom = stepNumber * 2 - 2 - indexInStep
        return charAt(copiedFrom, seed)
    }

    private fun solve(input: String, startOffset: Long): String {
        val parsedInput = parseInput(input)
        val newStart = parsedInput.start + startOffset - 1
        return (newStart..<(newStart + parsedInput.length)).map { charAt(it, parsedInput.seed) }.joinToString("")
    }

    private fun part1(input: String): String {
        return solve(input, 0)
    }

    private fun part2(input: String): String {
        return solve(input, 100000000000000)
    }

    fun main() {
        val input = readEntireInput("Day08")
        val testInput = readEntireInput("Day08_test")
        checkAnswer(part1(testInput), "dceacbed")
        println(part1(input))

        checkAnswer(part2(testInput), "edebcaac")
        println(part2(input))
    }

    private data class Input(
        val seed: String,
        val start: Int,
        val length: Int
    )
}

fun main() = Day08.main()

