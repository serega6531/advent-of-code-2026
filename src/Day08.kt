fun main() {
    fun step(number: Int, seed: String): String {
        val copy = seed.substring(number - 1, 2 * number - 1)
        return seed + copy.reversed()
    }

    fun parseInput(input: String): Input {
        val match = Regex(
                """
                Seed: ([a-z]+)
                Password start: (\d+)
                Password length: (\d+)
            """.trimIndent()
        ).matchEntire(input)

        return checkNotNull(match).destructured.let { (seed, start, length) ->
            Input(seed, start.toInt(), length.toInt())
        }
    }

    fun part1(input: String): String {
        val parsedInput = parseInput(input)
        val seq = generateSequence(StepState(1, parsedInput.seed)) { StepState(it.number + 1, step(it.number, it.seed)) }
        val expanded = seq.first { (_, value) -> value.length >= parsedInput.start + parsedInput.length }.seed
        return expanded.substring(parsedInput.start - 1, parsedInput.start + parsedInput.length - 1)
    }

    fun part2(input: String): String {
        TODO()
    }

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

private data class StepState(
    val number: Int,
    val seed: String
)