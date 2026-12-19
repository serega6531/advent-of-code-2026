object Day02 {
    private fun distanceToNext(current: Color, next: Color): Int {
        val pos1 = current.ordinal
        val pos2 = if (pos1 < next.ordinal) next.ordinal else Color.entries.size + next.ordinal

        return pos2 - pos1
    }

    private fun part1(input: String): Int {
        val program = input.map { Color.parse(it) }
        return listOf(Color.RED, *program.toTypedArray())
            .zipWithNext()
            .sumOf { (first, second) -> distanceToNext(first, second) }
    }

    private fun part2(input: String): Int {
        fun longestPath(current: Color, remainingCommands: Map<Color, Int>): Int {
            if (remainingCommands.isEmpty()) return 0

            val distances = remainingCommands.keys.associateWith { distanceToNext(current, it) }
            val [next, distance] = distances.maxBy { it.value }
            return distance + longestPath(next, remainingCommands.removeOne(next))
        }

        val remainingCommands = input.map { Color.parse(it) }
            .groupingBy { it }
            .eachCount()

        return longestPath(Color.RED, remainingCommands)
    }

    fun main() {
        val input = readEntireInput("Day02")
        checkAnswer(part1("roygbv"), 11)
        checkAnswer(part1("vbgyor"), 30)
        checkAnswer(part1("vvvvvv"), 35)
        println(part1(input))

        checkAnswer(part2("rybryb"), 32)
        checkAnswer(part2("vrvbvg"), 33)
        checkAnswer(part2("groovyyoyo"), 55)
        checkAnswer(part2("roygbvroygbvroygbv"), 103)
        println(part2(input))
    }

    private fun <T> Map<T, Int>.removeOne(key: T): Map<T, Int> = this.toMutableMap().apply {
        val current = this.getValue(key)
        if (current == 1) {
            this.remove(key)
        } else {
            this[key] = current - 1
        }
    }
}

fun main() = Day02.main()

