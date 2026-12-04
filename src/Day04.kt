fun main() {
    fun testInstructionLength(barcode: List<Color?>, length: Int): Boolean {
        val requirements: MutableList<Color?> = MutableList(length) { null }
        barcode.forEachIndexed { index, color ->
            if (color != null) {
                val slot = index % length
                val current = requirements[slot]

                if (current != null && current != color) {
                    return false
                }

                requirements[slot] = color
            }
        }

        return true
    }

    fun minInstructions(barcode: List<Color?>): Int {
        return (1..<barcode.size).find { testInstructionLength(barcode, it) } ?: barcode.size
    }

    fun part1(input: List<String>): Int {
        return input.map { line -> line.map(Char::toNullableColor) }
            .sumOf { minInstructions(it) }
    }

    fun part2(input: List<String>): Int {
        return minInstructions(input.flatMap { line -> line.map(Char::toNullableColor) })
    }

    val input = readInput("Day04")
    val testInput = readInput("Day04_test")
    checkAnswer(part1(testInput), 16)
    println(part1(input))

    val testInput2 = readInput("Day04_test2")
    checkAnswer(part2(testInput2), 16)
    println(part2(input))
}

private fun Char.toNullableColor() = if (this != '?') Color.parse(this) else null