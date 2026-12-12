object Day01 {
    private fun topEntries(
        input: List<String>,
        comparator: Comparator<Map.Entry<Int, Int>>,
    ): Int =
        input
            .map { it.toInt() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedWith(comparator)
            .take(3)
            .map { it.key }
            .product()

    private fun part1(input: List<String>): Int = topEntries(input, compareByDescending { it.value })

    private fun part2(input: List<String>): Int = topEntries(input, compareBy { it.value })

    fun main() {
        val input = readInput("Day01")
        val testInput = readInput("Day01_test")
        checkAnswer(part1(testInput), 186276)
        println(part1(input))

        checkAnswer(part2(testInput), 193050)
        println(part2(input))
    }
}

fun main() = Day01.main()

