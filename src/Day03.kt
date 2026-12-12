object Day03 {
    private fun solve(input: List<String>, couldBeSecondCorner: (first: YX, second: YX) -> Boolean): Int {
        val field = input.map { line -> line.map { it == '#' } }
        val trees = field.withIndex().flatMap { (y, line) ->
            line.withIndex().filter { (_, value) -> value }.map { (x, _) -> YX(y, x) }
        }.toSet()

        return trees.sumOf { first ->
            val paired = trees.filter { second -> couldBeSecondCorner(first, second) }
            paired.count { (y2, x2) ->
                val (y1, x1) = first

                val dy = y2 - y1
                val dx = x2 - x1
                val y3 = y2 + dx
                val x3 = x2 - dy
                val y4 = y1 + dx
                val x4 = x1 - dy

                YX(y3, x3) in trees && YX(y4, x4) in trees
            }
        }
    }

    private fun part1(input: List<String>): Int {
        return solve(input) { (y1, x1), (y2, x2) -> y2 == y1 && x2 > x1 }
    }

    private fun part2(input: List<String>): Int {
        return solve(input) { (y1, x1), (y2, x2) -> y2 >= y1 && x2 > x1 }
    }

    fun main() {
        val input = readInput("Day03")
        val testInput = readInput("Day03_test")
        checkAnswer(part1(testInput), 2)
        println(part1(input))

        val testInput2 = readInput("Day03_test2")
        checkAnswer(part2(testInput2), 6)
        println(part2(input))
    }
}

fun main() = Day03.main()

