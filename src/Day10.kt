object Day10 {
    private fun parseRegion(input: String): Region {
        return input.lines().map { line -> line.map { Tile.parse(it) } }
    }

    private fun parseRegions(input: String): List<Region> {
        return input.split("\n\n").map { region -> parseRegion(region) }
    }

    private fun part1(input: String): Long {
        fun findShortestPath(region: Region, start: YX): Long {
            val queue = ArrayDeque<YX>()
            val distances = mutableMapOf(start to 0L)

            queue.add(start)
            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                val currentDistance = distances.getValue(current)

                if (region[current] == Tile.SHELTER) {
                    return currentDistance
                }

                DirectionOffset.cardinals
                    .map { current + it }
                    .filter { it.isInside(region) }
                    .filter { region[it] != Tile.CRYSTAL }
                    .filter { !distances.containsKey(it) }
                    .forEach {
                        val distance = currentDistance + 1
                        distances[it] = distance
                        queue.add(it)
                    }
            }

            throw IllegalStateException("No path found")
        }

        fun processRegion(region: Region): Long {
            val robots = region.indices().filter { region[it] == Tile.ROBOT }
            return robots.sumOf { findShortestPath(region, it) }
        }

        val regions = parseRegions(input)
        return regions.productOf { processRegion(it) }
    }

    private fun part2(input: String): Long = TODO()

    fun main() {
        val input = readEntireInput("Day10")
        val testInput = readEntireInput("Day10_test")
        checkAnswer(part1(testInput), 48384L)
        println(part1(input))

        checkAnswer(part2(testInput), 21 * 16 * 34)
        println(part2(input))
    }

    private typealias Region = List<List<Tile>>

    private enum class Tile {
        PATH, CRYSTAL, ROBOT, SHELTER;

        companion object {
            fun parse(c: Char) = when (c) {
                '.' -> PATH
                '#' -> CRYSTAL
                '@' -> ROBOT
                'S' -> SHELTER
                else -> throw IllegalArgumentException("Invalid tile: $c")
            }
        }
    }

}

fun main() = Day10.main()